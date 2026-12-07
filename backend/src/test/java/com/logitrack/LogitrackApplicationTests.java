package com.logitrack;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Pruebas de punta a punta: levantan la app completa (Tomcat + seguridad + H2)
 * y le hacen peticiones HTTP reales, como lo haria Postman o el frontend.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LogitrackApplicationTests {

    @LocalServerPort
    int port;

    @Autowired
    JsonMapper json;

    private final HttpClient http = HttpClient.newHttpClient();

    record Respuesta(int status, JsonNode body) {
    }

    private Respuesta enviar(String metodo, String ruta, String token, String cuerpo) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create("http://localhost:" + port + ruta))
                .header("Content-Type", "application/json")
                .method(metodo, cuerpo == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(cuerpo));
        if (token != null) b.header("Authorization", "Bearer " + token);
        HttpResponse<String> r = http.send(b.build(), HttpResponse.BodyHandlers.ofString());
        JsonNode body = r.body() == null || r.body().isBlank() ? null : json.readTree(r.body());
        return new Respuesta(r.statusCode(), body);
    }

    private String login(String user, String pass) throws Exception {
        Respuesta r = enviar("POST", "/auth/login", null,
                "{\"username\":\"" + user + "\",\"password\":\"" + pass + "\"}");
        assertEquals(200, r.status());
        return r.body().get("token").asString();
    }

    @Test
    void loginCorrectoEIncorrecto() throws Exception {
        Respuesta ok = enviar("POST", "/auth/login", null, "{\"username\":\"admin\",\"password\":\"admin123\"}");
        assertEquals(200, ok.status());
        assertEquals("ADMIN", ok.body().get("rol").asString());
        assertTrue(ok.body().get("token").asString().split("\\.").length == 3);

        Respuesta mal = enviar("POST", "/auth/login", null, "{\"username\":\"admin\",\"password\":\"malo\"}");
        assertEquals(401, mal.status());
        assertEquals("INVALID_CREDENTIALS", mal.body().get("errorCode").asString());
    }

    @Test
    void rutasProtegidasYRoles() throws Exception {
        //Sin token -> 401 en JSON
        Respuesta sinToken = enviar("GET", "/bodegas", null, null);
        assertEquals(401, sinToken.status());
        assertEquals("UNAUTHORIZED", sinToken.body().get("errorCode").asString());

        //Token inventado -> 401
        assertEquals(401, enviar("GET", "/productos", "abc.def.ghi", null).status());

        String empleado = login("empleado", "empleado123");
        //EMPLEADO puede consultar
        assertEquals(200, enviar("GET", "/bodegas", empleado, null).status());
        //EMPLEADO no puede crear bodegas ni ver auditorias -> 403
        Respuesta prohibido = enviar("POST", "/bodegas", empleado,
                "{\"nombre\":\"X Bodega\",\"ubicacion\":\"Cali\",\"capacidad\":10,\"encargado\":\"Pepe\"}");
        assertEquals(403, prohibido.status());
        assertEquals(403, enviar("GET", "/auditorias", empleado, null).status());
    }

    @Test
    void registroDeUsuarios() throws Exception {
        Respuesta r = enviar("POST", "/auth/register", null, "{\"username\":\"maria\",\"password\":\"maria123\"}");
        assertEquals(201, r.status());
        assertEquals("EMPLEADO", r.body().get("rol").asString());
        //Repetido -> 400
        assertEquals(400, enviar("POST", "/auth/register", null,
                "{\"username\":\"maria\",\"password\":\"maria123\"}").status());
        //Crear ADMIN sin ser ADMIN -> 403
        assertEquals(403, enviar("POST", "/auth/register", null,
                "{\"username\":\"hacker\",\"password\":\"hacker123\",\"rol\":\"ADMIN\"}").status());
        //Un ADMIN si puede crear otro ADMIN
        String admin = login("admin", "admin123");
        assertEquals(201, enviar("POST", "/auth/register", admin,
                "{\"username\":\"jefe\",\"password\":\"jefe1234\",\"rol\":\"ADMIN\"}").status());
        login("maria", "maria123");
    }

    @Test
    void crudBodegaConValidacionesYAuditoria() throws Exception {
        String admin = login("admin", "admin123");

        //Validaciones -> 400 con el detalle de cada campo
        Respuesta invalida = enviar("POST", "/bodegas", admin, "{\"nombre\":\"\",\"capacidad\":0}");
        assertEquals(400, invalida.status());
        assertTrue(invalida.body().get("errors").has("capacidad"));
        assertTrue(invalida.body().get("errors").has("nombre"));

        //JSON mal formado -> 400
        assertEquals(400, enviar("POST", "/bodegas", admin, "{nombre:").status());

        Respuesta creada = enviar("POST", "/bodegas", admin,
                "{\"nombre\":\"Bodega Sur Cali\",\"ubicacion\":\"Cali - Acopi\",\"capacidad\":800,\"encargado\":\"Sofia Diaz\"}");
        assertEquals(201, creada.status());
        long id = creada.body().get("id").asLong();

        Respuesta actualizada = enviar("PUT", "/bodegas/" + id, admin,
                "{\"nombre\":\"Bodega Sur Cali\",\"ubicacion\":\"Cali - Acopi\",\"capacidad\":900,\"encargado\":\"Sofia Diaz\"}");
        assertEquals(200, actualizada.status());
        assertEquals(900, actualizada.body().get("capacidad").asInt());

        assertEquals(204, enviar("DELETE", "/bodegas/" + id, admin, null).status());
        assertEquals(404, enviar("GET", "/bodegas/" + id, admin, null).status());

        //La auditoria se lleno sola: INSERT, UPDATE y DELETE de esa bodega, hechos por admin
        JsonNode auditorias = enviar("GET", "/auditorias?entidad=Bodega", admin, null).body();
        int insert = 0, update = 0, delete = 0;
        for (JsonNode a : auditorias) {
            if (a.get("entidadId").asLong() != id) continue;
            assertEquals("admin", a.get("usuario").asString());
            switch (a.get("operacion").asString()) {
                case "INSERT" -> { insert++; assertTrue(a.get("valoresAnteriores").isNull()); }
                case "UPDATE" -> {
                    update++;
                    assertTrue(a.get("valoresAnteriores").asString().contains("\"capacidad\":800"));
                    assertTrue(a.get("valoresNuevos").asString().contains("\"capacidad\":900"));
                }
                case "DELETE" -> { delete++; assertTrue(a.get("valoresNuevos").isNull()); }
            }
        }
        assertEquals(1, insert);
        assertEquals(1, update);
        assertEquals(1, delete);

        //Filtro por usuario y operacion
        for (JsonNode a : enviar("GET", "/auditorias?usuario=admin&operacion=UPDATE", admin, null).body()) {
            assertEquals("admin", a.get("usuario").asString());
            assertEquals("UPDATE", a.get("operacion").asString());
        }

        //Ruta inexistente -> 404 / bodega con historial no se borra -> 400
        assertEquals(404, enviar("GET", "/no-existe", admin, null).status());
        assertEquals(400, enviar("DELETE", "/bodegas/1", admin, null).status());
    }

    @Test
    void movimientosActualizanStock() throws Exception {
        String admin = login("admin", "admin123");
        String empleado = login("empleado", "empleado123");

        //Producto nuevo empieza en stock 0
        Respuesta prod = enviar("POST", "/productos", admin,
                "{\"nombre\":\"Teclado mecanico\",\"categoria\":\"Tecnologia\",\"precio\":250000}");
        assertEquals(201, prod.status());
        long pid = prod.body().get("id").asLong();
        assertEquals(0, prod.body().get("stock").asInt());

        //ENTRADA de 20 a la bodega 1 (la registra el empleado)
        Respuesta entrada = enviar("POST", "/movimientos", empleado,
                "{\"tipo\":\"ENTRADA\",\"bodegaDestinoId\":1,\"detalles\":[{\"productoId\":" + pid + ",\"cantidad\":20}]}");
        assertEquals(201, entrada.status());
        assertEquals("empleado", entrada.body().get("usuario").asString());
        assertEquals(20, enviar("GET", "/productos/" + pid, admin, null).body().get("stock").asInt());

        //TRANSFERENCIA de 5 de la bodega 1 a la 3: el total no cambia
        Respuesta transf = enviar("POST", "/movimientos", empleado,
                "{\"tipo\":\"TRANSFERENCIA\",\"bodegaOrigenId\":1,\"bodegaDestinoId\":3,"
                        + "\"detalles\":[{\"productoId\":" + pid + ",\"cantidad\":5}]}");
        assertEquals(201, transf.status());
        assertEquals(20, enviar("GET", "/productos/" + pid, admin, null).body().get("stock").asInt());
        boolean enBodega3 = false;
        for (JsonNode i : enviar("GET", "/bodegas/3/inventario", admin, null).body())
            if (i.get("productoId").asLong() == pid) enBodega3 = i.get("cantidad").asInt() == 5;
        assertTrue(enBodega3);

        //SALIDA de 15 de la bodega 1 -> queda en 5, y aparece en stock bajo
        assertEquals(201, enviar("POST", "/movimientos", empleado,
                "{\"tipo\":\"SALIDA\",\"bodegaOrigenId\":1,\"detalles\":[{\"productoId\":" + pid + ",\"cantidad\":15}]}").status());
        assertEquals(5, enviar("GET", "/productos/" + pid, admin, null).body().get("stock").asInt());
        boolean enStockBajo = false;
        for (JsonNode p : enviar("GET", "/productos/stock-bajo", admin, null).body())
            if (p.get("id").asLong() == pid) enStockBajo = true;
        assertTrue(enStockBajo);

        //SALIDA sin stock suficiente -> 400 y no cambia nada
        Respuesta sinStock = enviar("POST", "/movimientos", empleado,
                "{\"tipo\":\"SALIDA\",\"bodegaOrigenId\":1,\"detalles\":[{\"productoId\":" + pid + ",\"cantidad\":999}]}");
        assertEquals(400, sinStock.status());
        assertTrue(sinStock.body().get("message").asString().contains("Stock insuficiente"));
        assertEquals(5, enviar("GET", "/productos/" + pid, admin, null).body().get("stock").asInt());

        //Reglas: ENTRADA sin destino, tipo inexistente, bodega inexistente
        assertEquals(400, enviar("POST", "/movimientos", empleado,
                "{\"tipo\":\"ENTRADA\",\"detalles\":[{\"productoId\":1,\"cantidad\":1}]}").status());
        assertEquals(400, enviar("POST", "/movimientos", empleado,
                "{\"tipo\":\"REGALO\",\"bodegaDestinoId\":1,\"detalles\":[{\"productoId\":1,\"cantidad\":1}]}").status());
        assertEquals(404, enviar("POST", "/movimientos", empleado,
                "{\"tipo\":\"ENTRADA\",\"bodegaDestinoId\":99,\"detalles\":[{\"productoId\":1,\"cantidad\":1}]}").status());
        //Bodega llena (capacidad de la bodega 3 es 2000)
        assertEquals(400, enviar("POST", "/movimientos", empleado,
                "{\"tipo\":\"ENTRADA\",\"bodegaDestinoId\":3,\"detalles\":[{\"productoId\":1,\"cantidad\":5000}]}").status());

        //El cambio de stock del producto quedo auditado como UPDATE hecho por empleado
        boolean auditado = false;
        for (JsonNode a : enviar("GET", "/auditorias?usuario=empleado&operacion=UPDATE", admin, null).body())
            if (a.get("entidad").asString().equals("Producto") && a.get("entidadId").asLong() == pid) auditado = true;
        assertTrue(auditado);

        //No se puede borrar un producto que ya tiene movimientos
        assertEquals(400, enviar("DELETE", "/productos/" + pid, admin, null).status());
    }

    @Test
    void consultasYReportes() throws Exception {
        String token = login("empleado", "empleado123");

        //Noviembre 2026: los 5 movimientos de data.sql de ese mes
        Respuesta nov = enviar("GET", "/movimientos/rango?inicio=2026-11-01&fin=2026-11-30", token, null);
        assertEquals(200, nov.status());
        assertEquals(5, nov.body().size());

        assertEquals(400, enviar("GET", "/movimientos/rango?inicio=2026-12-31&fin=2026-12-01", token, null).status());
        assertEquals(400, enviar("GET", "/movimientos/rango?inicio=ayer&fin=2026-12-01", token, null).status());
        assertEquals(400, enviar("GET", "/movimientos/rango?inicio=2026-12-01", token, null).status());

        Respuesta reporte = enviar("GET", "/reportes/resumen", token, null);
        assertEquals(200, reporte.status());
        assertTrue(reporte.body().get("stockPorBodega").size() >= 3);
        assertTrue(reporte.body().get("productosMasMovidos").size() > 0);
        assertEquals(400, enviar("GET", "/reportes/resumen?top=0", token, null).status());

        //Swagger es libre
        assertEquals(200, enviar("GET", "/v3/api-docs", null, null).status());
    }
}
