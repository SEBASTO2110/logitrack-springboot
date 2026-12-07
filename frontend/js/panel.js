// panel.js: consume los endpoints de bodegas, productos, movimientos, auditorias y reportes

// Sin token no se puede estar aqui
if (!sesion.token()) window.location.href = "../index.html";

const formatoPesos = new Intl.NumberFormat("es-CO", { style: "currency", currency: "COP", maximumFractionDigits: 0 });
const formatoFecha = (f) => f ? new Date(f).toLocaleString("es-CO", { dateStyle: "medium", timeStyle: "short" }) : "";
const vacio = (texto) => `<p class="empty">${texto}</p>`;

let bodegasCache = [];
let productosCache = [];

/* ===================== SESION Y NAVEGACION ===================== */

function iniciarPanel() {
    document.getElementById("user-name").textContent = sesion.username();
    const tagRol = document.getElementById("user-rol");
    tagRol.textContent = sesion.rol();
    if (sesion.esAdmin()) tagRol.classList.add("tag-admin");

    const payload = sesion.payload();
    if (payload && payload.exp) {
        document.getElementById("user-exp").textContent =
            new Date(payload.exp * 1000).toLocaleTimeString("es-CO", { timeStyle: "short" });
    }

    // Lo que solo puede hacer un ADMIN no se muestra a un EMPLEADO
    if (!sesion.esAdmin()) document.querySelectorAll(".admin-only").forEach(el => el.remove());

    document.getElementById("btn-salir").addEventListener("click", () => {
        sesion.cerrar();
        window.location.href = "../index.html";
    });

    document.querySelectorAll(".nav-item").forEach(btn =>
        btn.addEventListener("click", () => mostrarSeccion(btn.dataset.section)));

    document.querySelector('[data-refresh="resumen"]').addEventListener("click", cargarResumen);
    mostrarSeccion("resumen");
}

function mostrarSeccion(id) {
    document.querySelectorAll(".section").forEach(s => s.classList.add("hidden"));
    document.getElementById(id).classList.remove("hidden");
    document.querySelectorAll(".nav-item").forEach(b => b.classList.toggle("active", b.dataset.section === id));
    const cargar = { resumen: cargarResumen, bodegas: cargarBodegas, productos: () => cargarProductos(),
        movimientos: prepararMovimientos, auditoria: cargarAuditoria };
    cargar[id]().catch(e => mostrarMensaje(e.message, "error"));
}

function tabla(columnas, filas) {
    return `<div class="table-wrap"><table><thead><tr>${columnas.map(c => `<th>${c}</th>`).join("")}</tr></thead>
            <tbody>${filas.join("")}</tbody></table></div>`;
}

/* ===================== RESUMEN (GET /reportes/resumen) ===================== */

async function cargarResumen() {
    const [r, bajos] = await Promise.all([api("/reportes/resumen"), api("/productos/stock-bajo")]);

    document.getElementById("kpis").innerHTML = [
        ["Bodegas", r.totalBodegas], ["Productos", r.totalProductos],
        ["Movimientos", r.totalMovimientos], ["Stock bajo", r.productosConStockBajo]
    ].map(([t, v], i) => `<div class="kpi ${i === 3 && v > 0 ? "kpi-warn" : ""}"><span>${t}</span><strong>${v}</strong></div>`).join("");

    document.getElementById("stock-bodegas").innerHTML = r.stockPorBodega.length ? r.stockPorBodega.map(b => {
        const pct = Math.min(100, Math.round((b.stockTotal / b.capacidad) * 100));
        return `<div class="bar-row">
                  <div class="bar-label"><span>${esc(b.bodega)}</span><span class="muted">${b.stockTotal} / ${b.capacidad} u.</span></div>
                  <div class="bar"><div style="width:${pct}%"></div></div>
                </div>`;
    }).join("") : vacio("No hay bodegas");

    document.getElementById("mas-movidos").innerHTML = r.productosMasMovidos.length
        ? tabla(["#", "Producto", "Unidades movidas", "Movimientos"], r.productosMasMovidos.map((p, i) =>
            `<tr><td>${i + 1}</td><td>${esc(p.producto)}</td><td>${p.unidadesMovidas}</td><td>${p.cantidadMovimientos}</td></tr>`))
        : vacio("Aún no hay movimientos");

    document.getElementById("stock-bajo").innerHTML = bajos.length
        ? tabla(["Producto", "Categoría", "Stock"], bajos.map(p =>
            `<tr><td>${esc(p.nombre)}</td><td>${esc(p.categoria)}</td><td><span class="tag tag-warn">${p.stock}</span></td></tr>`))
        : vacio("Ningún producto tiene stock bajo");
}

/* ===================== BODEGAS (/bodegas) ===================== */

async function cargarBodegas() {
    bodegasCache = await api("/bodegas");
    const admin = sesion.esAdmin();
    document.getElementById("tabla-bodegas").innerHTML = bodegasCache.length
        ? tabla(["Id", "Nombre", "Ubicación", "Capacidad", "Encargado", ""], bodegasCache.map(b =>
            `<tr><td>${b.id}</td><td>${esc(b.nombre)}</td><td>${esc(b.ubicacion)}</td><td>${b.capacidad}</td><td>${esc(b.encargado)}</td>
             <td class="row-actions">
               <button class="btn btn-sm" data-inventario="${b.id}">Inventario</button>
               ${admin ? `<button class="btn btn-sm" data-editar-bodega="${b.id}">Editar</button>
                          <button class="btn btn-sm btn-danger" data-eliminar-bodega="${b.id}">Eliminar</button>` : ""}
             </td></tr>`))
        : vacio("No hay bodegas registradas");
}

// GET /bodegas/{id}/inventario
async function verInventario(id) {
    const bodega = bodegasCache.find(b => b.id === id);
    const items = await api(`/bodegas/${id}/inventario`);
    document.getElementById("card-inventario").classList.remove("hidden");
    document.getElementById("titulo-inventario").textContent = "Inventario de " + bodega.nombre;
    document.getElementById("tabla-inventario").innerHTML = items.length
        ? tabla(["Producto", "Categoría", "Cantidad"], items.map(i =>
            `<tr><td>${esc(i.producto)}</td><td>${esc(i.categoria)}</td><td>${i.cantidad}</td></tr>`))
        : vacio("La bodega está vacía");
}

document.getElementById("tabla-bodegas").addEventListener("click", async (e) => {
    const d = e.target.dataset;
    try {
        if (d.inventario) await verInventario(Number(d.inventario));
        if (d.editarBodega) {
            const b = bodegasCache.find(x => x.id === Number(d.editarBodega));
            const form = document.getElementById("form-bodega");
            ["id", "nombre", "ubicacion", "capacidad", "encargado"].forEach(c => form.elements[c].value = b[c]);
            document.getElementById("titulo-form-bodega").textContent = "Editar bodega #" + b.id;
            form.scrollIntoView({ behavior: "smooth" });
        }
        if (d.eliminarBodega && confirm("¿Eliminar la bodega #" + d.eliminarBodega + "?")) {
            await api(`/bodegas/${d.eliminarBodega}`, { method: "DELETE" });
            mostrarMensaje("Bodega eliminada");
            await cargarBodegas();
        }
    } catch (error) {
        mostrarMensaje(error.message, "error");
    }
});

const formBodega = document.getElementById("form-bodega");
if (formBodega) {
    formBodega.addEventListener("submit", async (e) => {
        e.preventDefault();
        const datos = Object.fromEntries(new FormData(formBodega));
        const id = datos.id;
        delete datos.id;
        datos.capacidad = Number(datos.capacidad);
        try {
            // Con id -> PUT (editar). Sin id -> POST (crear)
            await api(id ? `/bodegas/${id}` : "/bodegas", { method: id ? "PUT" : "POST", body: datos });
            mostrarMensaje(id ? "Bodega actualizada" : "Bodega creada");
            formBodega.reset();
            await cargarBodegas();
        } catch (error) {
            mostrarMensaje(error.message, "error");
        }
    });
    formBodega.addEventListener("reset", () => {
        formBodega.elements.id.value = "";
        document.getElementById("titulo-form-bodega").textContent = "Nueva bodega";
    });
}

/* ===================== PRODUCTOS (/productos) ===================== */

async function cargarProductos(ruta = "/productos") {
    productosCache = await api(ruta);
    const admin = sesion.esAdmin();
    document.getElementById("tabla-productos").innerHTML = productosCache.length
        ? tabla(["Id", "Nombre", "Categoría", "Stock", "Precio", ""], productosCache.map(p =>
            `<tr><td>${p.id}</td><td>${esc(p.nombre)}</td><td>${esc(p.categoria)}</td>
             <td>${p.stock < 10 ? `<span class="tag tag-warn">${p.stock}</span>` : p.stock}</td>
             <td>${formatoPesos.format(p.precio)}</td>
             <td class="row-actions">${admin ? `<button class="btn btn-sm" data-editar-producto="${p.id}">Editar</button>
                 <button class="btn btn-sm btn-danger" data-eliminar-producto="${p.id}">Eliminar</button>` : ""}</td></tr>`))
        : vacio("No hay productos para mostrar");
}

document.getElementById("btn-filtrar-productos").addEventListener("click", () => {
    const categoria = document.getElementById("filtro-categoria").value.trim();
    cargarProductos(categoria ? "/productos?categoria=" + encodeURIComponent(categoria) : "/productos")
        .catch(e => mostrarMensaje(e.message, "error"));
});
// GET /productos/stock-bajo
document.getElementById("btn-stock-bajo").addEventListener("click", () =>
    cargarProductos("/productos/stock-bajo").catch(e => mostrarMensaje(e.message, "error")));

document.getElementById("tabla-productos").addEventListener("click", async (e) => {
    const d = e.target.dataset;
    try {
        if (d.editarProducto) {
            const p = productosCache.find(x => x.id === Number(d.editarProducto));
            const form = document.getElementById("form-producto");
            ["id", "nombre", "categoria", "precio"].forEach(c => form.elements[c].value = p[c]);
            document.getElementById("titulo-form-producto").textContent = "Editar producto #" + p.id;
            form.scrollIntoView({ behavior: "smooth" });
        }
        if (d.eliminarProducto && confirm("¿Eliminar el producto #" + d.eliminarProducto + "?")) {
            await api(`/productos/${d.eliminarProducto}`, { method: "DELETE" });
            mostrarMensaje("Producto eliminado");
            await cargarProductos();
        }
    } catch (error) {
        mostrarMensaje(error.message, "error");
    }
});

const formProducto = document.getElementById("form-producto");
if (formProducto) {
    formProducto.addEventListener("submit", async (e) => {
        e.preventDefault();
        const datos = Object.fromEntries(new FormData(formProducto));
        const id = datos.id;
        delete datos.id;
        datos.precio = Number(datos.precio);
        try {
            await api(id ? `/productos/${id}` : "/productos", { method: id ? "PUT" : "POST", body: datos });
            mostrarMensaje(id ? "Producto actualizado" : "Producto creado con stock 0");
            formProducto.reset();
            await cargarProductos();
        } catch (error) {
            mostrarMensaje(error.message, "error");
        }
    });
    formProducto.addEventListener("reset", () => {
        formProducto.elements.id.value = "";
        document.getElementById("titulo-form-producto").textContent = "Nuevo producto";
    });
}

/* ===================== MOVIMIENTOS (/movimientos) ===================== */

async function prepararMovimientos() {
    [bodegasCache, productosCache] = await Promise.all([api("/bodegas"), api("/productos")]);
    document.querySelectorAll(".select-bodegas").forEach(sel => {
        sel.innerHTML = bodegasCache.map(b => `<option value="${b.id}">${esc(b.nombre)}</option>`).join("");
    });
    document.getElementById("detalles").innerHTML = "";
    agregarDetalle();
    ajustarBodegasPorTipo();
    await cargarMovimientos();
}

// Una fila de detalle = producto + cantidad
function agregarDetalle() {
    const fila = document.createElement("div");
    fila.className = "form-row detalle";
    fila.innerHTML = `
        <label>Producto <select name="productoId">${productosCache.map(p =>
            `<option value="${p.id}">${esc(p.nombre)} (stock total ${p.stock})</option>`).join("")}</select></label>
        <label>Cantidad <input name="cantidad" type="number" min="1" value="1" required></label>
        <button type="button" class="btn btn-ghost btn-sm quitar" title="Quitar">✕</button>`;
    fila.querySelector(".quitar").addEventListener("click", () => {
        if (document.querySelectorAll(".detalle").length > 1) fila.remove();
    });
    document.getElementById("detalles").appendChild(fila);
}

// ENTRADA: solo destino. SALIDA: solo origen. TRANSFERENCIA: ambos
function ajustarBodegasPorTipo() {
    const tipo = document.getElementById("mov-tipo").value;
    document.getElementById("lbl-origen").classList.toggle("hidden", tipo === "ENTRADA");
    document.getElementById("lbl-destino").classList.toggle("hidden", tipo === "SALIDA");
}

document.getElementById("mov-tipo").addEventListener("change", ajustarBodegasPorTipo);
document.getElementById("btn-agregar-detalle").addEventListener("click", agregarDetalle);

document.getElementById("form-movimiento").addEventListener("submit", async (e) => {
    e.preventDefault();
    const form = e.target;
    const tipo = form.elements.tipo.value;
    const body = {
        tipo,
        bodegaOrigenId: tipo === "ENTRADA" ? null : Number(form.elements.bodegaOrigenId.value),
        bodegaDestinoId: tipo === "SALIDA" ? null : Number(form.elements.bodegaDestinoId.value),
        detalles: [...document.querySelectorAll(".detalle")].map(f => ({
            productoId: Number(f.querySelector('[name="productoId"]').value),
            cantidad: Number(f.querySelector('[name="cantidad"]').value)
        }))
    };
    try {
        const mov = await api("/movimientos", { method: "POST", body });
        mostrarMensaje(`Movimiento #${mov.id} (${mov.tipo}) registrado: ${mov.totalUnidades} unidades`);
        await prepararMovimientos();
    } catch (error) {
        mostrarMensaje(error.message, "error");
    }
});

async function cargarMovimientos(ruta = "/movimientos") {
    const movimientos = await api(ruta);
    const ruta_ = (m) => m.tipo === "ENTRADA" ? `→ ${esc(m.bodegaDestino)}`
        : m.tipo === "SALIDA" ? `${esc(m.bodegaOrigen)} →` : `${esc(m.bodegaOrigen)} → ${esc(m.bodegaDestino)}`;
    document.getElementById("tabla-movimientos").innerHTML = movimientos.length
        ? tabla(["#", "Fecha", "Tipo", "Bodegas", "Productos", "Unidades", "Responsable"], movimientos.map(m =>
            `<tr><td>${m.id}</td><td>${formatoFecha(m.fecha)}</td>
             <td><span class="tag tag-${m.tipo.toLowerCase()}">${m.tipo}</span></td>
             <td>${ruta_(m)}</td>
             <td class="small">${m.detalles.map(d => `${esc(d.producto)} ×${d.cantidad}`).join("<br>")}</td>
             <td>${m.totalUnidades}</td><td>${esc(m.usuario)}</td></tr>`))
        : vacio("No hay movimientos en ese rango");
}

// GET /movimientos/rango?inicio=...&fin=...
document.getElementById("btn-rango").addEventListener("click", () => {
    const inicio = document.getElementById("rango-inicio").value;
    const fin = document.getElementById("rango-fin").value;
    if (!inicio || !fin) return mostrarMensaje("Selecciona las dos fechas", "error");
    cargarMovimientos(`/movimientos/rango?inicio=${inicio}&fin=${fin}`).catch(e => mostrarMensaje(e.message, "error"));
});
document.getElementById("btn-todos-mov").addEventListener("click", () =>
    cargarMovimientos().catch(e => mostrarMensaje(e.message, "error")));

/* ===================== AUDITORIA (/auditorias, solo ADMIN) ===================== */

function bonitoJson(texto) {
    if (!texto) return `<span class="muted">—</span>`;
    try {
        return Object.entries(JSON.parse(texto))
            .map(([k, v]) => `<div><span class="muted">${esc(k)}:</span> ${esc(v)}</div>`).join("");
    } catch {
        return esc(texto);
    }
}

async function cargarAuditoria() {
    if (!sesion.esAdmin()) return;
    const params = new URLSearchParams();
    const usuario = document.getElementById("aud-usuario").value.trim();
    const operacion = document.getElementById("aud-operacion").value;
    if (usuario) params.set("usuario", usuario);
    if (operacion) params.set("operacion", operacion);
    const auditorias = await api("/auditorias" + (params.toString() ? "?" + params : ""));
    document.getElementById("tabla-auditoria").innerHTML = auditorias.length
        ? tabla(["Fecha", "Operación", "Usuario", "Entidad", "Antes", "Después"], auditorias.map(a =>
            `<tr><td>${formatoFecha(a.fecha)}</td>
             <td><span class="tag tag-${a.operacion.toLowerCase()}">${a.operacion}</span></td>
             <td>${esc(a.usuario)}</td><td>${esc(a.entidad)} #${a.entidadId ?? ""}</td>
             <td class="json">${bonitoJson(a.valoresAnteriores)}</td>
             <td class="json">${bonitoJson(a.valoresNuevos)}</td></tr>`))
        : vacio("No hay auditorías con esos filtros");
}

const btnAuditoria = document.getElementById("btn-auditoria");
if (btnAuditoria) btnAuditoria.addEventListener("click", () => cargarAuditoria().catch(e => mostrarMensaje(e.message, "error")));

iniciarPanel();
