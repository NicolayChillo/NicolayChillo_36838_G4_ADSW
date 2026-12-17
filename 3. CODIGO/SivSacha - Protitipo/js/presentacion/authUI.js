/* ==========================================================================
   SIV-SACHA · Capa de PRESENTACIÓN
   authUI.js
   --------------------------------------------------------------------------
   Pestañas de Iniciar sesión / Registrarse, validaciones en pantalla y
   redirección por rol (admin -> admin.html, cliente -> index.html).
   ========================================================================== */

(function (global) {
  'use strict';

  const formLogin = document.getElementById('form-login');
  const formRegistro = document.getElementById('form-registro');
  const mensaje = document.getElementById('mensaje-auth');
  if (!formLogin || !formRegistro || !mensaje) return;

  const CLAVE_AVISO = 'sivsacha_aviso';
  let redirigiendo = false;

  /* -----------------------------------------------------------------------
     Pestañas
     -------------------------------------------------------------------- */
  const botonesTab = Array.from(document.querySelectorAll('[data-vista]'));
  const paneles = Array.from(document.querySelectorAll('[data-panel]'));

  botonesTab.forEach(function (boton) {
    boton.addEventListener('click', function () {
      activarVista(boton.dataset.vista);
    });
  });

  function activarVista(vista, limpiarMensaje) {
    botonesTab.forEach(function (boton) {
      const activo = boton.dataset.vista === vista;
      boton.classList.toggle('tab--activo', activo);
      boton.setAttribute('aria-selected', activo ? 'true' : 'false');
      boton.tabIndex = activo ? 0 : -1;
    });

    paneles.forEach(function (panel) {
      panel.hidden = panel.dataset.panel !== vista;
    });

    if (limpiarMensaje !== false) ocultarMensaje();
  }

  /* -----------------------------------------------------------------------
     Mensajes y errores de campo
     -------------------------------------------------------------------- */
  function mostrarMensaje(texto, tipo) {
    mensaje.hidden = false;
    mensaje.className = 'mensaje ' + (tipo === 'exito' ? 'mensaje--exito' : 'mensaje--error');
    mensaje.textContent = texto;
  }

  function ocultarMensaje() {
    mensaje.hidden = true;
    mensaje.textContent = '';
    mensaje.className = 'mensaje';
  }

  function limpiarErrores(form) {
    form.querySelectorAll('.campo--invalido').forEach(function (campo) {
      campo.classList.remove('campo--invalido');
    });
    form.querySelectorAll('[aria-invalid="true"]').forEach(function (input) {
      input.removeAttribute('aria-invalid');
    });
  }

  function marcarErrores(form, errores) {
    (errores || []).forEach(function (error) {
      const input = form.querySelector('[name="' + error.campo + '"]');
      if (!input) return;
      input.setAttribute('aria-invalid', 'true');
      const contenedor = input.closest('.campo');
      if (contenedor) contenedor.classList.add('campo--invalido');
    });
  }

  function prepararLimpiezaErrores(form) {
    form.querySelectorAll('input').forEach(function (input) {
      input.addEventListener('input', function () {
        input.removeAttribute('aria-invalid');
        const contenedor = input.closest('.campo');
        if (contenedor) contenedor.classList.remove('campo--invalido');
      });
    });
  }

  prepararLimpiezaErrores(formLogin);
  prepararLimpiezaErrores(formRegistro);

  /* -----------------------------------------------------------------------
     Aviso proveniente de una redirección (por ejemplo, acceso denegado)
     -------------------------------------------------------------------- */
  let aviso = null;
  try {
    aviso = sessionStorage.getItem(CLAVE_AVISO);
    if (aviso) sessionStorage.removeItem(CLAVE_AVISO);
  } catch (error) {
    aviso = null;
  }
  if (aviso) mostrarMensaje(aviso, 'error');

  /* -----------------------------------------------------------------------
     Inicio de sesión
     -------------------------------------------------------------------- */
  formLogin.addEventListener('submit', function (evento) {
    evento.preventDefault();
    if (redirigiendo) return;

    limpiarErrores(formLogin);
    const correo = formLogin.elements.correo.value;
    const password = formLogin.elements.password.value;
    const resultado = global.authService.login(correo, password);

    if (!resultado.ok) {
      mostrarMensaje(resultado.mensaje, 'error');
      marcarErrores(formLogin, resultado.errores);
      return;
    }

    redirigiendo = true;
    mostrarMensaje(resultado.mensaje + ' Redirigiendo…', 'exito');
    const boton = formLogin.querySelector('button[type="submit"]');
    if (boton) {
      boton.disabled = true;
      boton.textContent = 'Ingresando…';
    }

    const destino = resultado.usuario.rol === 'admin' ? 'admin.html' : 'index.html';
    window.setTimeout(function () {
      window.location.href = destino;
    }, 700);
  });

  /* -----------------------------------------------------------------------
     Registro de clientes
     -------------------------------------------------------------------- */
  formRegistro.addEventListener('submit', function (evento) {
    evento.preventDefault();

    limpiarErrores(formRegistro);
    const resultado = global.authService.registrarUsuario({
      nombres: formRegistro.elements.nombres.value,
      apellidos: formRegistro.elements.apellidos.value,
      correo: formRegistro.elements.correo.value,
      password: formRegistro.elements.password.value
    });

    if (!resultado.ok) {
      mostrarMensaje(resultado.mensaje, 'error');
      marcarErrores(formRegistro, resultado.errores);
      return;
    }

    formRegistro.reset();
    activarVista('login', false);
    formLogin.elements.correo.value = resultado.usuario.correo;
    formLogin.elements.password.value = '';
    mostrarMensaje(resultado.mensaje, 'exito');
    formLogin.elements.password.focus();
  });

  /* -----------------------------------------------------------------------
     Estado inicial
     -------------------------------------------------------------------- */
  activarVista('login', !aviso);
  formLogin.elements.correo.focus();
})(window);
