// login.js: inicio de sesion y registro

// Si ya hay sesion, ir directo al panel
if (sesion.token()) window.location.href = "view/panel.html";

document.getElementById("api-url").textContent = API_URL;

// Cambiar entre las pestañas "Iniciar sesion" y "Registrarse"
document.querySelectorAll(".tab").forEach(tab => {
    tab.addEventListener("click", () => {
        document.querySelectorAll(".tab").forEach(t => t.classList.remove("active"));
        tab.classList.add("active");
        document.querySelectorAll(".auth-card form").forEach(f => f.classList.add("hidden"));
        document.getElementById(tab.dataset.form).classList.remove("hidden");
    });
});

// POST /auth/login  ->  { token, username, rol }
document.getElementById("form-login").addEventListener("submit", async (e) => {
    e.preventDefault();
    const datos = Object.fromEntries(new FormData(e.target));
    try {
        const respuesta = await api("/auth/login", { method: "POST", body: datos });
        sesion.guardar(respuesta);
        window.location.href = "view/panel.html";
    } catch (error) {
        mostrarMensaje(error.message, "error");
    }
});

// POST /auth/register  ->  crea un EMPLEADO
document.getElementById("form-registro").addEventListener("submit", async (e) => {
    e.preventDefault();
    const datos = Object.fromEntries(new FormData(e.target));
    try {
        const usuario = await api("/auth/register", { method: "POST", body: datos });
        mostrarMensaje("Usuario '" + usuario.username + "' creado como " + usuario.rol + ". Ya puedes iniciar sesión.");
        e.target.reset();
        document.querySelector('[data-form="form-login"]').click();
        document.querySelector('#form-login [name="username"]').value = usuario.username;
    } catch (error) {
        mostrarMensaje(error.message, "error");
    }
});
