/*
 * api.js: configuracion y funcion comun para llamar al backend.
 * Todas las peticiones (menos login y registro) envian:  Authorization: Bearer <token>
 */

// URL del backend. Si se despliega, cambiar aqui.
const API_URL = "http://localhost:8080";

const sesion = {
    guardar(data) {
        localStorage.setItem("token", data.token);
        localStorage.setItem("username", data.username);
        localStorage.setItem("rol", data.rol);
    },
    token: () => localStorage.getItem("token"),
    username: () => localStorage.getItem("username"),
    rol: () => localStorage.getItem("rol"),
    esAdmin: () => localStorage.getItem("rol") === "ADMIN",
    cerrar() {
        localStorage.removeItem("token");
        localStorage.removeItem("username");
        localStorage.removeItem("rol");
    },
    // Lee el payload del JWT (la parte del medio) para saber cuando vence
    payload() {
        const token = localStorage.getItem("token");
        if (!token) return null;
        try {
            const base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
            return JSON.parse(atob(base64));
        } catch {
            return null;
        }
    }
};

/*
 * Llama a la API y devuelve el JSON.
 * Si el backend responde con error, lanza un Error con el mensaje real del backend.
 */
async function api(ruta, { method = "GET", body } = {}) {
    const headers = { "Content-Type": "application/json" };
    const token = sesion.token();
    if (token) headers["Authorization"] = "Bearer " + token;

    let respuesta;
    try {
        respuesta = await fetch(API_URL + ruta, {
            method,
            headers,
            body: body ? JSON.stringify(body) : undefined
        });
    } catch {
        throw new Error("No se pudo conectar con el backend (" + API_URL + "). ¿Está corriendo?");
    }

    // 204 No Content (DELETE): no hay cuerpo que leer
    if (respuesta.status === 204) return null;

    const texto = await respuesta.text();
    const data = texto ? JSON.parse(texto) : null;

    if (!respuesta.ok) {
        // 401 en una ruta protegida = token vencido o invalido -> volver al login
        if (respuesta.status === 401 && token && !ruta.startsWith("/auth")) {
            sesion.cerrar();
            alert("Tu sesión expiró. Inicia sesión de nuevo.");
            window.location.href = location.pathname.includes("/view/") ? "../index.html" : "index.html";
        }
        let mensaje = (data && data.message) || ("Error " + respuesta.status);
        // Errores de validacion: { errors: { campo: "mensaje" } }
        if (data && data.errors) mensaje += ": " + Object.values(data.errors).join(" · ");
        throw new Error(mensaje);
    }
    return data;
}

// Evita que un texto se interprete como HTML (seguridad)
function esc(valor) {
    if (valor === null || valor === undefined) return "";
    return String(valor)
        .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
}

function mostrarMensaje(texto, tipo = "ok") {
    const caja = document.getElementById("mensaje");
    caja.textContent = texto;
    caja.className = "alert alert-" + tipo;
    clearTimeout(mostrarMensaje.timer);
    mostrarMensaje.timer = setTimeout(() => caja.classList.add("hidden"), 5000);
}
