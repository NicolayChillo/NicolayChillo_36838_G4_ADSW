/* ==========================================================================
   SIV-SACHA · Capa de PRESENTACIÓN
   navUI.js
   --------------------------------------------------------------------------
   Renderiza la barra de navegación dinámica según la sesión activa:
     - Visitante: Catálogo + Iniciar sesión.
     - Cliente:   Catálogo + nombre + Cerrar sesión.
     - Admin:     Catálogo + Panel Admin + nombre + Cerrar sesión.
   ========================================================================== */

(function (global) {
  'use strict';

  const header = document.getElementById('header-app');
  if (!header) return;

  const sesion = global.authService.obtenerSesionActual();
  const paginaActual = document.body.dataset.pagina || '';

  header.className = 'header';

  const inner = document.createElement('div');
  inner.className = 'contenedor header__inner';

  /* ----------------------------- Marca ----------------------------- */
  const marca = document.createElement('a');
  marca.className = 'marca';
  marca.href = 'index.html';
  marca.setAttribute('aria-label', 'SIV-SACHA · Inicio');
  marca.innerHTML =
    '<img src="assets/logo.png" alt="SIV-SACHA" class="logo" onerror="this.style.display=\'none\'">' +
    '<span class="marca__texto">' +
    '<strong>SIV-SACHA</strong>' +
    '<small>Sacha Amazonic Products</small>' +
    '</span>';

  /* --------------------------- Navegación -------------------------- */
  const nav = document.createElement('nav');
  nav.className = 'nav';
  nav.setAttribute('aria-label', 'Navegación principal');

  nav.appendChild(
    crearEnlace('Catálogo', 'index.html', paginaActual === 'catalogo')
  );

  if (!sesion) {
    const acceso = crearEnlace('Iniciar sesión', 'login.html', paginaActual === 'login');
    acceso.className = 'btn btn--primario btn--sm';
    nav.appendChild(acceso);
  } else {
    if (sesion.usuario.esAdmin()) {
      nav.appendChild(
        crearEnlace('Panel Admin', 'admin.html', paginaActual === 'admin')
      );
    }

    const usuario = document.createElement('div');
    usuario.className = 'nav__usuario';
    usuario.title = sesion.nombreCompleto + ' · ' + (sesion.esAdmin() ? 'Administrador' : 'Cliente');

    const avatar = document.createElement('span');
    avatar.className = 'avatar';
    avatar.setAttribute('aria-hidden', 'true');
    avatar.textContent = sesion.usuario.iniciales;

    const texto = document.createElement('span');
    texto.className = 'nav__usuario-texto';
    const saludo = document.createElement('small');
    saludo.textContent = sesion.esAdmin() ? 'Administrador' : 'Cliente';
    const nombre = document.createElement('strong');
    nombre.textContent = sesion.usuario.nombres;
    texto.appendChild(saludo);
    texto.appendChild(nombre);

    usuario.appendChild(avatar);
    usuario.appendChild(texto);
    nav.appendChild(usuario);

    const salir = document.createElement('button');
    salir.type = 'button';
    salir.className = 'btn btn--fantasma btn--sm';
    salir.textContent = 'Cerrar sesión';
    salir.addEventListener('click', function () {
      global.authService.logout();
      window.location.href = 'index.html';
    });
    nav.appendChild(salir);
  }

  inner.appendChild(marca);
  inner.appendChild(nav);
  header.appendChild(inner);

  /** Crea un enlace de navegación con estado activo accesible. */
  function crearEnlace(texto, href, activo) {
    const enlace = document.createElement('a');
    enlace.className = 'nav__link' + (activo ? ' nav__link--activo' : '');
    enlace.href = href;
    enlace.textContent = texto;
    if (activo) enlace.setAttribute('aria-current', 'page');
    return enlace;
  }
})(window);
