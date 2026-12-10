/* ==========================================================================
   SIV-SACHA - Sistema de Información y Ventas
   app.js - Lógica de interfaz: catálogo, sesión, carrito, checkout,
   historial, mapa y contacto.

   IMPORTANTE (preparación del patrón Proxy):
   Este archivo NUNCA modifica localStorage ni el carrito por su cuenta.
   Todas las operaciones pasan por authService, productService, orderService
   y contactService. Las vistas tampoco tocan datos directamente.
   ========================================================================== */

(function () {
  'use strict';

  const { authService, productService, orderService, contactService, config } = window.SIV;

  /* ========================================================================
     UTILIDADES GENERALES
     ====================================================================== */

  const $ = (selector, contexto) => (contexto || document).querySelector(selector);
  const $$ = (selector, contexto) => Array.prototype.slice.call((contexto || document).querySelectorAll(selector));

  function escapar(valor) {
    return String(valor === null || valor === undefined ? '' : valor).replace(/[&<>"']/g, function (caracter) {
      return {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
      }[caracter];
    });
  }

  function dinero(valor) {
    return '$' + Number(valor || 0).toFixed(2);
  }

  function fechaHora(iso) {
    const fecha = new Date(iso);
    if (isNaN(fecha.getTime())) return '';
    return fecha.toLocaleString('es-EC', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  function iniciales(nombres, apellidos) {
    const n = String(nombres || '').trim().charAt(0);
    const a = String(apellidos || '').trim().charAt(0);
    return (n + a).toUpperCase() || 'U';
  }

  function metodoPagoEtiqueta(metodo) {
    const etiquetas = {
      transferencia: 'Transferencia bancaria',
      'contra-entrega': 'Pago contra entrega',
      tarjeta: 'Tarjeta de crédito / débito'
    };
    return etiquetas[metodo] || 'No especificado';
  }

  const ICONO_USUARIO = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="8" r="4"/><path d="M4 21a8 8 0 0 1 16 0"/></svg>';
  const ICONO_FLECHA = '<svg class="icono-chevron" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="m6 9 6 6 6-6"/></svg>';

  /* ========================================================================
     NOTIFICACIONES (toast)
     ====================================================================== */

  function toast(mensaje, tipo) {
    const contenedor = document.getElementById('toasts');
    if (!contenedor) return;

    const clases = {
      exito: '✔',
      error: '!',
      info: 'i'
    };
    const elemento = document.createElement('div');
    elemento.className = 'toast toast--' + (tipo || 'exito');
    elemento.innerHTML = '<span class="toast__icono">' + (clases[tipo] || clases.info) + '</span>' +
      '<p>' + escapar(mensaje) + '</p>';
    contenedor.appendChild(elemento);

    setTimeout(function () {
      elemento.classList.add('toast--saliendo');
      setTimeout(function () {
        if (elemento.parentNode) elemento.parentNode.removeChild(elemento);
      }, 220);
    }, 3600);
  }

  /* ========================================================================
     CAPAS GLOBALES: carrito lateral, modales y toasts
     ====================================================================== */

  function inyectarCapas() {
    if (document.getElementById('overlays')) return;

    const capas = document.createElement('div');
    capas.id = 'overlays';
    capas.innerHTML = `
      <!-- Carrito lateral -->
      <aside class="drawer" id="drawer-carrito" role="dialog" aria-modal="true" aria-labelledby="titulo-carrito" aria-hidden="true">
        <div class="drawer__fondo" data-accion="cerrar-carrito"></div>
        <div class="drawer__panel">
          <header class="drawer__cabecera">
            <div>
              <span class="eyebrow">Tu selección</span>
              <h2 id="titulo-carrito">Carrito <span class="contador-pill" data-carrito-cantidad>0</span></h2>
            </div>
            <button class="btn-cerrar" type="button" data-accion="cerrar-carrito" aria-label="Cerrar carrito">×</button>
          </header>
          <div class="drawer__cuerpo" id="carrito-items"></div>
          <footer class="drawer__pie" id="carrito-pie"></footer>
        </div>
      </aside>

      <!-- Modal de login / registro -->
      <div class="modal" id="modal-cuenta" role="dialog" aria-modal="true" aria-labelledby="titulo-cuenta" aria-hidden="true">
        <div class="modal__fondo" data-accion="cerrar-cuenta"></div>
        <div class="modal__panel modal__panel--angosto">
          <button class="btn-cerrar modal__cerrar" type="button" data-accion="cerrar-cuenta" aria-label="Cerrar">×</button>
          <div class="auth__marca">
            <img src="assets/logo.png" alt="SIV-SACHA" class="logo" onerror="this.style.visibility='hidden'">
            <div>
              <strong>SIV-SACHA</strong>
              <span>Sacha Amazonic Products</span>
            </div>
          </div>
          <h2 id="titulo-cuenta" class="auth__titulo">Bienvenido de nuevo</h2>
          <p class="auth__subtitulo">Accede para completar tus pedidos y ver tu historial.</p>

          <div class="tabs" role="tablist" aria-label="Acceso a la cuenta">
            <button class="tab activo" type="button" role="tab" aria-selected="true" data-vista="login">Iniciar sesión</button>
            <button class="tab" type="button" role="tab" aria-selected="false" data-vista="registro">Crear cuenta</button>
          </div>

          <form id="form-login" class="formulario-auth" novalidate>
            <label class="campo">
              <span>Correo electrónico</span>
              <input type="email" name="correo" autocomplete="email" placeholder="tucorreo@ejemplo.com" required>
            </label>
            <label class="campo">
              <span>Contraseña</span>
              <input type="password" name="contrasena" autocomplete="current-password" placeholder="Mínimo 6 caracteres" required>
            </label>
            <p class="form-error" data-error-login hidden></p>
            <button class="btn btn--primario btn--bloque" type="submit">Ingresar</button>
            <p class="auth__pie">¿Aún no tienes cuenta? <button type="button" class="enlace" data-vista-ir="registro">Regístrate gratis</button></p>
          </form>

          <form id="form-registro" class="formulario-auth oculto" novalidate>
            <div class="grid-2">
              <label class="campo">
                <span>Nombres</span>
                <input type="text" name="nombres" autocomplete="given-name" placeholder="María José" required>
              </label>
              <label class="campo">
                <span>Apellidos</span>
                <input type="text" name="apellidos" autocomplete="family-name" placeholder="Pérez Gómez" required>
              </label>
            </div>
            <label class="campo">
              <span>Correo electrónico</span>
              <input type="email" name="correo" autocomplete="email" placeholder="tucorreo@ejemplo.com" required>
            </label>
            <label class="campo">
              <span>Contraseña</span>
              <input type="password" name="contrasena" autocomplete="new-password" placeholder="Mínimo 6 caracteres" required>
            </label>
            <label class="campo">
              <span>Confirmar contraseña</span>
              <input type="password" name="confirmar" autocomplete="new-password" placeholder="Repite tu contraseña" required>
            </label>
            <p class="form-error" data-error-registro hidden></p>
            <button class="btn btn--primario btn--bloque" type="submit">Crear mi cuenta</button>
            <p class="auth__pie">¿Ya tienes cuenta? <button type="button" class="enlace" data-vista-ir="login">Inicia sesión</button></p>
          </form>
        </div>
      </div>

      <!-- Modal de comprobante imprimible -->
      <div class="modal" id="modal-comprobante" role="dialog" aria-modal="true" aria-label="Comprobante de pedido" aria-hidden="true">
        <div class="modal__fondo" data-accion="cerrar-comprobante"></div>
        <div class="modal__panel modal__panel--comprobante">
          <div class="comprobante__barra no-impresion">
            <strong>Comprobante de pedido</strong>
            <div class="comprobante__acciones">
              <button class="btn btn--primario btn--sm" type="button" data-accion="imprimir">Imprimir</button>
              <button class="btn btn--fantasma btn--sm" type="button" data-accion="cerrar-comprobante">Cerrar</button>
            </div>
          </div>
          <div id="comprobante-contenido" class="comprobante"></div>
        </div>
      </div>

      <div class="toasts" id="toasts" aria-live="polite" aria-atomic="false"></div>
    `;
    document.body.appendChild(capas);
  }

  function actualizarBloqueoScroll() {
    const hayCapa = document.querySelector('.drawer.abierto, .modal.abierto');
    document.body.classList.toggle('sin-scroll', !!hayCapa);
  }

  /* ========================================================================
     CABECERA: usuario y contador del carrito
     ====================================================================== */

  function sincronizarCabecera() {
    const usuario = authService.sesionActual();

    $$('[data-zona-usuario]').forEach(function (zona) {
      if (!usuario) {
        zona.innerHTML = '<button class="btn-cuenta" type="button" data-accion="abrir-cuenta" aria-label="Ingresar a mi cuenta">' +
          ICONO_USUARIO + '<span>Ingresar</span></button>';
        return;
      }

      zona.innerHTML = `
        <div class="menu-usuario">
          <button class="btn-cuenta btn-cuenta--log" type="button" data-accion="menu-usuario" aria-haspopup="true" aria-expanded="false">
            <span class="avatar">${escapar(iniciales(usuario.nombres, usuario.apellidos))}</span>
            <span class="btn-cuenta__nombre">${escapar(usuario.nombres)}</span>
            ${ICONO_FLECHA}
          </button>
          <div class="menu-usuario__panel">
            <div class="menu-usuario__info">
              <strong>${escapar(usuario.nombreCompleto)}</strong>
              <span>${escapar(usuario.correo)}</span>
            </div>
            <a href="historial.html" role="menuitem">Mis pedidos</a>
            <button type="button" role="menuitem" data-accion="cerrar-sesion">Cerrar sesión</button>
          </div>
        </div>`;
    });

    const totales = orderService.calcularTotales();
    $$('[data-contador-carrito]').forEach(function (badge) {
      badge.textContent = totales.cantidad;
      badge.hidden = totales.cantidad === 0;
    });
  }

  function cerrarMenusUsuario() {
    $$('.menu-usuario.abierto').forEach(function (menu) {
      menu.classList.remove('abierto');
      const boton = $('[data-accion="menu-usuario"]', menu);
      if (boton) boton.setAttribute('aria-expanded', 'false');
    });
  }

  /* ========================================================================
     CARRITO: render del panel lateral
     ====================================================================== */

  function renderizarCarrito() {
    const contenedor = document.getElementById('carrito-items');
    const pie = document.getElementById('carrito-pie');
    if (!contenedor || !pie) return;

    const items = orderService.obtenerCarrito();
    const totales = orderService.calcularTotales(items);

    $$('[data-carrito-cantidad]').forEach(function (elemento) {
      elemento.textContent = totales.cantidad;
    });

    if (!items.length) {
      contenedor.innerHTML = `
        <div class="carrito-vacio">
          <div class="carrito-vacio__icono">🛒</div>
          <h3>Tu carrito está vacío</h3>
          <p>Descubre los cosméticos naturales elaborados con ingredientes de la Amazonía.</p>
          <a class="btn btn--primario" href="index.html#catalogo">Explorar catálogo</a>
        </div>`;
      pie.innerHTML = '';
      return;
    }

    contenedor.innerHTML = items.map(function (item) {
      const producto = item.producto;
      const subtotalLinea = producto.precio * item.cantidad;
      const limiteAlcanzado = item.cantidad >= producto.stock;

      return `
        <article class="item-carrito">
          <img class="item-carrito__imagen" src="${producto.imagen}" alt="${escapar(producto.nombre)}">
          <div class="item-carrito__info">
            <a class="item-carrito__nombre" href="producto.html?id=${encodeURIComponent(producto.id)}">${escapar(producto.nombre)}</a>
            <span class="item-carrito__precio">${dinero(producto.precio)} c/u</span>
            <div class="cantidad-control" aria-label="Cantidad de ${escapar(producto.nombre)}">
              <button type="button" data-carrito-accion="restar" data-id="${producto.id}" aria-label="Quitar una unidad">−</button>
              <span>${item.cantidad}</span>
              <button type="button" data-carrito-accion="sumar" data-id="${producto.id}" aria-label="Agregar una unidad" ${limiteAlcanzado ? 'disabled' : ''}>+</button>
            </div>
          </div>
          <div class="item-carrito__lado">
            <button class="item-carrito__eliminar" type="button" data-carrito-accion="eliminar" data-id="${producto.id}" aria-label="Eliminar ${escapar(producto.nombre)}">×</button>
            <strong>${dinero(subtotalLinea)}</strong>
            <small>Stock: ${producto.stock}</small>
          </div>
        </article>`;
    }).join('');

    pie.innerHTML = `
      <div class="drawer__subtotal">
        <span>Subtotal (${totales.cantidad} ${totales.cantidad === 1 ? 'artículo' : 'artículos'})</span>
        <strong>${dinero(totales.subtotal)}</strong>
      </div>
      <p class="drawer__nota">El IVA (15%) se calcula en el checkout. ${totales.subtotal >= config.envioGratisDesde ? 'Tu envío es gratis.' : 'Envío gratis desde ' + dinero(config.envioGratisDesde) + '.'}</p>
      <a class="btn btn--primario btn--bloque" href="checkout.html">Ir a pagar</a>
      <button class="btn btn--fantasma btn--bloque" type="button" data-accion="cerrar-carrito">Seguir comprando</button>`;
  }

  function refrescarCarrito() {
    sincronizarCabecera();
    renderizarCarrito();
    document.dispatchEvent(new CustomEvent('siv:carrito'));
  }

  /** Punto único usado por todas las vistas para agregar productos. */
  function agregarAlCarrito(productoId, cantidad) {
    const resultado = orderService.agregar(productoId, cantidad || 1);
    if (!resultado.ok) {
      toast(resultado.mensaje, 'error');
      return false;
    }
    toast(resultado.mensaje, 'exito');
    refrescarCarrito();
    abrirCarrito();
    return true;
  }

  function accionCarrito(accion, productoId) {
    const items = orderService.obtenerCarrito();
    const item = items.find(function (elemento) {
      return elemento.productoId === productoId;
    });
    if (!item) return;

    if (accion === 'eliminar') {
      orderService.eliminar(productoId);
      toast('Producto eliminado del carrito.', 'info');
    } else if (accion === 'sumar') {
      const resultado = orderService.actualizarCantidad(productoId, item.cantidad + 1);
      if (!resultado.ok) toast(resultado.mensaje, 'error');
    } else if (accion === 'restar') {
      if (item.cantidad <= 1) {
        orderService.eliminar(productoId);
        toast('Producto eliminado del carrito.', 'info');
      } else {
        const resultado = orderService.actualizarCantidad(productoId, item.cantidad - 1);
        if (!resultado.ok) toast(resultado.mensaje, 'error');
      }
    }
    refrescarCarrito();
  }

  function abrirCarrito() {
    const drawer = document.getElementById('drawer-carrito');
    if (!drawer) return;
    renderizarCarrito();
    drawer.classList.add('abierto');
    drawer.setAttribute('aria-hidden', 'false');
    actualizarBloqueoScroll();
    const cerrar = $('.btn-cerrar', drawer);
    if (cerrar) cerrar.focus();
  }

  function cerrarCarrito() {
    const drawer = document.getElementById('drawer-carrito');
    if (!drawer) return;
    drawer.classList.remove('abierto');
    drawer.setAttribute('aria-hidden', 'true');
    actualizarBloqueoScroll();
  }

  /* ========================================================================
     CUENTA: login / registro
     ====================================================================== */

  function abrirCuenta(vista) {
    const modal = document.getElementById('modal-cuenta');
    if (!modal) return;
    modal.classList.add('abierto');
    modal.setAttribute('aria-hidden', 'false');
    cambiarVistaCuenta(vista || 'login');
    actualizarBloqueoScroll();

    setTimeout(function () {
      const primero = $('.formulario-auth:not(.oculto) input', modal);
      if (primero) primero.focus();
    }, 80);
  }

  function cerrarCuenta() {
    const modal = document.getElementById('modal-cuenta');
    if (!modal) return;
    modal.classList.remove('abierto');
    modal.setAttribute('aria-hidden', 'true');
    actualizarBloqueoScroll();
  }

  function cambiarVistaCuenta(vista) {
    const modal = document.getElementById('modal-cuenta');
    if (!modal) return;

    $$('.tab[data-vista]', modal).forEach(function (tab) {
      const activo = tab.dataset.vista === vista;
      tab.classList.toggle('activo', activo);
      tab.setAttribute('aria-selected', activo ? 'true' : 'false');
    });

    const login = document.getElementById('form-login');
    const registro = document.getElementById('form-registro');
    const titulo = $('.auth__titulo', modal);
    const subtitulo = $('.auth__subtitulo', modal);

    if (login) login.classList.toggle('oculto', vista !== 'login');
    if (registro) registro.classList.toggle('oculto', vista !== 'registro');

    if (titulo) titulo.textContent = vista === 'registro' ? 'Crea tu cuenta' : 'Bienvenido de nuevo';
    if (subtitulo) {
      subtitulo.textContent = vista === 'registro'
        ? 'Regístrate para comprar, hacer seguimiento y recibir novedades.'
        : 'Accede para completar tus pedidos y ver tu historial.';
    }

    if (login) limpiarErroresFormulario(login);
    if (registro) limpiarErroresFormulario(registro);
  }

  function limpiarErroresFormulario(formulario) {
    $$('.campo--invalido', formulario).forEach(function (campo) {
      campo.classList.remove('campo--invalido');
    });
    $$('.form-error', formulario).forEach(function (caja) {
      caja.textContent = '';
      caja.hidden = true;
    });
  }

  function marcarErrores(formulario, errores) {
    if (!errores || !errores.length) return;
    let primero = null;
    errores.forEach(function (error) {
      if (!error.campo) return;
      const campo = formulario.elements[error.campo];
      if (campo && campo.classList) {
        const contenedorCampo = campo.closest('.campo');
        (contenedorCampo || campo).classList.add('campo--invalido');
        if (!primero) primero = campo;
      }
    });
    if (primero) primero.focus();
  }

  function manejarLogin(evento) {
    evento.preventDefault();
    const formulario = evento.currentTarget;
    const datos = new FormData(formulario);
    const caja = $('[data-error-login]', formulario);

    limpiarErroresFormulario(formulario);
    const resultado = authService.iniciarSesion(datos.get('correo'), datos.get('contrasena'));

    if (!resultado.ok) {
      if (caja) {
        caja.textContent = resultado.mensaje;
        caja.hidden = false;
      }
      marcarErrores(formulario, resultado.errores);
      toast(resultado.mensaje, 'error');
      return;
    }

    formulario.reset();
    cerrarCuenta();
    sincronizarCabecera();
    document.dispatchEvent(new CustomEvent('siv:sesion', { detail: resultado.usuario }));
    toast(resultado.mensaje, 'exito');
  }

  function manejarRegistro(evento) {
    evento.preventDefault();
    const formulario = evento.currentTarget;
    const datos = new FormData(formulario);
    const caja = $('[data-error-registro]', formulario);

    limpiarErroresFormulario(formulario);

    if (String(datos.get('contrasena') || '') !== String(datos.get('confirmar') || '')) {
      if (caja) {
        caja.textContent = 'Las contraseñas no coinciden.';
        caja.hidden = false;
      }
      const campoContrasena = formulario.elements.contrasena.closest('.campo');
      const campoConfirmar = formulario.elements.confirmar.closest('.campo');
      if (campoContrasena) campoContrasena.classList.add('campo--invalido');
      if (campoConfirmar) campoConfirmar.classList.add('campo--invalido');
      toast('Las contraseñas no coinciden.', 'error');
      return;
    }

    const resultado = authService.registrarse({
      nombres: datos.get('nombres'),
      apellidos: datos.get('apellidos'),
      correo: datos.get('correo'),
      contrasena: datos.get('contrasena')
    });

    if (!resultado.ok) {
      if (caja) {
        caja.textContent = resultado.mensaje;
        caja.hidden = false;
      }
      marcarErrores(formulario, resultado.errores);
      toast(resultado.mensaje, 'error');
      return;
    }

    formulario.reset();
    cerrarCuenta();
    sincronizarCabecera();
    document.dispatchEvent(new CustomEvent('siv:sesion', { detail: resultado.usuario }));
    toast(resultado.mensaje, 'exito');
  }

  function cerrarSesion() {
    authService.cerrarSesion();
    sincronizarCabecera();
    cerrarMenusUsuario();
    document.dispatchEvent(new CustomEvent('siv:sesion', { detail: null }));
    toast('Cerraste sesión. ¡Hasta pronto!', 'info');
  }

  /* ========================================================================
     COMPROBANTE
     ====================================================================== */

  function abrirComprobante(pedido) {
    const contenido = document.getElementById('comprobante-contenido');
    const modal = document.getElementById('modal-comprobante');
    if (!contenido || !modal || !pedido) return;

    contenido.innerHTML = plantillaComprobante(pedido);
    modal.classList.add('abierto');
    modal.setAttribute('aria-hidden', 'false');
    actualizarBloqueoScroll();
  }

  function cerrarComprobante() {
    const modal = document.getElementById('modal-comprobante');
    if (!modal) return;
    modal.classList.remove('abierto');
    modal.setAttribute('aria-hidden', 'true');
    actualizarBloqueoScroll();
  }

  function plantillaComprobante(pedido) {
    const cliente = pedido.cliente;
    const filas = pedido.items.map(function (item) {
      return `<tr>
        <td>${escapar(item.nombre)}<small>${escapar(item.categoria)}</small></td>
        <td class="centrado">${item.cantidad}</td>
        <td class="derecha">${dinero(item.precio)}</td>
        <td class="derecha">${dinero(item.subtotal)}</td>
      </tr>`;
    }).join('');

    return `
      <div class="comprobante__cabecera">
        <div class="comprobante__marca">
          <strong>SIV-SACHA</strong>
          <span>Sacha Amazonic Products</span>
          <small>Sistema de Información y Ventas</small>
        </div>
        <div class="comprobante__numero">
          <span>Comprobante N.°</span>
          <strong>${escapar(pedido.numero)}</strong>
          <small>${fechaHora(pedido.fecha)}</small>
        </div>
      </div>

      <div class="comprobante__empresa">
        <p>RUC ${escapar(config.marca.ruc)} · ${escapar(config.marca.ciudad)}</p>
        <p>${escapar(config.marca.correo)} · +593 99 999 9999</p>
        <p class="comprobante__estado">Estado: <strong>${escapar(pedido.estado)}</strong></p>
      </div>

      <div class="comprobante__cliente">
        <div><span>Cliente</span><strong>${escapar(cliente.nombres + ' ' + cliente.apellidos)}</strong></div>
        <div><span>Cédula</span><strong>${escapar(cliente.cedula)}</strong></div>
        <div><span>Celular</span><strong>${escapar(cliente.celular)}</strong></div>
        <div><span>Correo</span><strong>${escapar(cliente.correo)}</strong></div>
        <div class="comprobante__cliente--ancho"><span>Dirección de entrega</span><strong>${escapar(cliente.direccion)} · ${escapar(cliente.ciudad)}</strong></div>
        <div class="comprobante__cliente--ancho"><span>Referencias</span><strong>${escapar(cliente.referencias)}</strong></div>
      </div>

      <table class="comprobante__tabla">
        <thead>
          <tr>
            <th>Producto</th>
            <th class="centrado">Cant.</th>
            <th class="derecha">P. unit.</th>
            <th class="derecha">Subtotal</th>
          </tr>
        </thead>
        <tbody>${filas}</tbody>
      </table>

      <div class="comprobante__totales">
        <div><span>Subtotal</span><span>${dinero(pedido.subtotal)}</span></div>
        <div><span>IVA (15%)</span><span>${dinero(pedido.iva)}</span></div>
        <div><span>Envío</span><span>Gratis</span></div>
        <div class="comprobante__total"><span>Total</span><strong>${dinero(pedido.total)}</strong></div>
        <div><span>Método de pago</span><span>${metodoPagoEtiqueta(pedido.metodoPago)}</span></div>
      </div>

      <div class="comprobante__pie">
        <p>Gracias por apoyar la cosmética natural amazónica y el comercio justo.</p>
        <p class="comprobante__nota">Documento de demostración generado por el prototipo SIV-SACHA. No tiene validez tributaria.</p>
      </div>`;
  }

  /* ========================================================================
     PÁGINA: CATÁLOGO (index.html)
     ====================================================================== */

  function iniciarHero() {
    const imagen = document.getElementById('imagen-hero');
    if (!imagen) return;
    const destacado = productService.obtenerPorId('serum-sangre-de-drago') || productService.todos()[0];
    if (destacado) {
      imagen.src = destacado.imagen;
      imagen.alt = destacado.nombre + ' — SIV-SACHA';
    }
  }

  function tarjetaProducto(producto) {
    const agotado = producto.stock <= 0;
    const url = 'producto.html?id=' + encodeURIComponent(producto.id);

    return `
      <article class="tarjeta-producto">
        <a class="tarjeta-producto__media" href="${url}" aria-label="Ver detalle de ${escapar(producto.nombre)}">
          <img src="${producto.imagen}" alt="${escapar(producto.nombre)}" loading="lazy">
          ${producto.etiqueta ? '<span class="etiqueta-producto">' + escapar(producto.etiqueta) + '</span>' : ''}
          <span class="stock-chip${agotado ? ' stock-chip--agotado' : ''}">${agotado ? 'Agotado' : 'Stock: ' + producto.stock}</span>
        </a>
        <div class="tarjeta-producto__cuerpo">
          <span class="categoria">${escapar(producto.categoria)}</span>
          <h3><a href="${url}">${escapar(producto.nombre)}</a></h3>
          <p class="tarjeta-producto__desc">${escapar(producto.descripcionCorta)}</p>
          <div class="tarjeta-producto__valoracion">
            <span class="estrellas" aria-hidden="true">★★★★★</span>
            <span>${producto.valoracion.toFixed(1)} · ${producto.resenas} reseñas</span>
          </div>
          <div class="tarjeta-producto__pie">
            <div class="precio"><strong>${dinero(producto.precio)}</strong><small>+ IVA</small></div>
            <button class="btn btn--primario btn--sm" type="button" data-agregar="${producto.id}" ${agotado ? 'disabled' : ''}>
              ${agotado ? 'Agotado' : 'Agregar'}
            </button>
          </div>
        </div>
      </article>`;
  }

  function iniciarCatalogo() {
    const grid = document.getElementById('grid-productos');
    if (!grid) return;

    const entrada = document.getElementById('buscador');
    const limpiar = document.getElementById('limpiar-busqueda');
    const chips = document.getElementById('chips-categorias');
    const orden = document.getElementById('orden-productos');
    const conteo = document.getElementById('conteo-resultados');
    const vacio = document.getElementById('sin-resultados');

    const estado = {
      texto: '',
      categoria: 'Todas',
      orden: 'relevancia'
    };

    const categorias = ['Todas'].concat(productService.categorias());
    if (chips) {
      chips.innerHTML = categorias.map(function (categoria) {
        return '<button type="button" class="chip' + (categoria === 'Todas' ? ' activo' : '') +
          '" data-categoria="' + escapar(categoria) + '">' + escapar(categoria) + '</button>';
      }).join('');
    }

    function obtenerLista() {
      let lista = productService.buscar(estado.texto);

      if (estado.categoria !== 'Todas') {
        lista = lista.filter(function (producto) {
          return producto.categoria === estado.categoria;
        });
      }

      if (estado.orden === 'precio-asc') {
        lista.sort(function (a, b) { return a.precio - b.precio; });
      } else if (estado.orden === 'precio-desc') {
        lista.sort(function (a, b) { return b.precio - a.precio; });
      } else if (estado.orden === 'nombre') {
        lista.sort(function (a, b) { return a.nombre.localeCompare(b.nombre, 'es'); });
      }

      return lista;
    }

    function renderizar() {
      const lista = obtenerLista();
      grid.innerHTML = lista.map(tarjetaProducto).join('');
      grid.hidden = lista.length === 0;
      if (vacio) vacio.hidden = lista.length !== 0;
      if (conteo) {
        conteo.textContent = lista.length + (lista.length === 1 ? ' producto' : ' productos');
      }
      if (limpiar) limpiar.hidden = !entrada.value;
    }

    if (entrada) {
      entrada.addEventListener('input', function () {
        estado.texto = entrada.value;
        renderizar();
      });
    }

    if (limpiar) {
      limpiar.addEventListener('click', function () {
        entrada.value = '';
        estado.texto = '';
        estado.categoria = 'Todas';
        estado.orden = 'relevancia';
        if (orden) orden.value = 'relevancia';
        $$('.chip', chips).forEach(function (chip) {
          chip.classList.toggle('activo', chip.dataset.categoria === 'Todas');
        });
        renderizar();
        entrada.focus();
      });
    }

    if (chips) {
      chips.addEventListener('click', function (evento) {
        const chip = evento.target.closest('[data-categoria]');
        if (!chip) return;
        estado.categoria = chip.dataset.categoria;
        $$('.chip', chips).forEach(function (elemento) {
          elemento.classList.toggle('activo', elemento === chip);
        });
        renderizar();
      });
    }

    if (orden) {
      orden.addEventListener('change', function () {
        estado.orden = orden.value;
        renderizar();
      });
    }

    renderizar();
  }

  /* ========================================================================
     PÁGINA: PRODUCTO (producto.html)
     ====================================================================== */

  function plantillaProducto(producto) {
    const agotado = producto.stock <= 0;
    const ingredientes = producto.ingredientes.map(function (ingrediente) {
      return '<li>' + escapar(ingrediente) + '</li>';
    }).join('');
    const beneficios = producto.beneficios.map(function (beneficio) {
      return '<li>' + escapar(beneficio) + '</li>';
    }).join('');

    return `
      <div class="producto">
        <div class="producto__media">
          <img src="${producto.imagen}" alt="${escapar(producto.nombre)}" class="producto__imagen">
          ${producto.etiqueta ? '<span class="etiqueta-producto">' + escapar(producto.etiqueta) + '</span>' : ''}
          <div class="producto__sello">
            <span aria-hidden="true">🌿</span>
            <div><strong>100% natural</strong><small>Ingredientes amazónicos</small></div>
          </div>
        </div>

        <div class="producto__info">
          <span class="categoria">${escapar(producto.categoria)}</span>
          <h1>${escapar(producto.nombre)}</h1>
          <div class="producto__meta">
            <span class="estrellas" aria-hidden="true">★★★★★</span>
            <span>${producto.valoracion.toFixed(1)} · ${producto.resenas} reseñas</span>
            <span class="separador" aria-hidden="true">|</span>
            <span class="${agotado ? 'stock stock--agotado' : 'stock'}">
              ${agotado ? 'Agotado por el momento' : producto.stock + ' unidades disponibles'}
            </span>
          </div>

          <p class="producto__descripcion">${escapar(producto.descripcion)}</p>

          <div class="producto__precio">
            <strong>${dinero(producto.precio)}</strong>
            <span>+ IVA (15%)</span>
          </div>

          <div class="producto__compra">
            <div class="selector-cantidad">
              <button type="button" data-qty="-1" aria-label="Disminuir cantidad">−</button>
              <input id="cantidad-producto" type="number" value="1" min="1" max="${Math.max(1, producto.stock)}" aria-label="Cantidad">
              <button type="button" data-qty="1" aria-label="Aumentar cantidad" ${agotado ? 'disabled' : ''}>+</button>
            </div>
            <button id="btn-agregar-producto" class="btn btn--primario btn--grande" type="button" ${agotado ? 'disabled' : ''}>
              ${agotado ? 'Producto agotado' : 'Agregar al carrito'}
            </button>
          </div>

          <button id="consulta-producto" class="btn btn--whatsapp btn--bloque" type="button">
            Consultar por WhatsApp
          </button>

          <ul class="producto__datos">
            <li><span aria-hidden="true">🚚</span> Envío gratis en compras desde ${dinero(config.envioGratisDesde)}</li>
            <li><span aria-hidden="true">🌱</span> Fórmula natural, sin parabenos</li>
            <li><span aria-hidden="true">📦</span> ${escapar(producto.presentacion)}</li>
            <li><span aria-hidden="true">📍</span> ${escapar(producto.origen)}</li>
          </ul>
        </div>
      </div>

      <section class="detalle-extra" aria-label="Información detallada del producto">
        <div class="tabs-detalle" role="tablist">
          <button class="tab-detalle activo" type="button" role="tab" aria-selected="true" data-tab="ingredientes">Ingredientes amazónicos</button>
          <button class="tab-detalle" type="button" role="tab" aria-selected="false" data-tab="beneficios">Beneficios</button>
          <button class="tab-detalle" type="button" role="tab" aria-selected="false" data-tab="modo">Modo de uso</button>
        </div>

        <div class="panel-detalle activo" data-panel="ingredientes" role="tabpanel">
          <ul class="lista-detalle lista-detalle--hojas">${ingredientes}</ul>
        </div>
        <div class="panel-detalle" data-panel="beneficios" role="tabpanel">
          <ul class="lista-detalle lista-detalle--check">${beneficios}</ul>
        </div>
        <div class="panel-detalle" data-panel="modo" role="tabpanel">
          <p>${escapar(producto.modoUso)}</p>
          <p class="panel-detalle__nota">Consejo SIV-SACHA: guarda tu producto en un lugar fresco y seco, lejos de la luz directa del sol.</p>
        </div>
      </section>`;
  }

  function iniciarProducto() {
    const contenedor = document.getElementById('producto-detalle');
    if (!contenedor) return;

    const parametros = new URLSearchParams(window.location.search);
    const id = parametros.get('id');
    const producto = id ? productService.obtenerPorId(id) : null;

    if (!producto) {
      contenedor.innerHTML = `
        <div class="estado-vacio estado-vacio--pagina">
          <div class="estado-vacio__icono">🌿</div>
          <h1>Producto no encontrado</h1>
          <p>El producto que buscas no existe o dejó de estar disponible.</p>
          <a class="btn btn--primario" href="index.html#catalogo">Volver al catálogo</a>
        </div>`;
      return;
    }

    document.title = producto.nombre + ' · SIV-SACHA';
    const miga = document.getElementById('miga-producto');
    if (miga) miga.textContent = producto.nombre;

    contenedor.innerHTML = plantillaProducto(producto);

    /* Pestañas de la ficha técnica */
    $$('[data-tab]', contenedor).forEach(function (tab) {
      tab.addEventListener('click', function () {
        $$('[data-tab]', contenedor).forEach(function (elemento) {
          const activo = elemento === tab;
          elemento.classList.toggle('activo', activo);
          elemento.setAttribute('aria-selected', activo ? 'true' : 'false');
        });
        $$('[data-panel]', contenedor).forEach(function (panel) {
          panel.classList.toggle('activo', panel.dataset.panel === tab.dataset.tab);
        });
      });
    });

    /* Selector de cantidad limitado por stock */
    const entradaCantidad = document.getElementById('cantidad-producto');
    const maximo = Math.max(1, producto.stock);

    $$('[data-qty]', contenedor).forEach(function (boton) {
      boton.addEventListener('click', function () {
        let valor = (Math.floor(Number(entradaCantidad.value)) || 1) + Number(boton.dataset.qty);
        valor = Math.max(1, Math.min(valor, maximo));
        entradaCantidad.value = valor;
      });
    });

    if (entradaCantidad) {
      entradaCantidad.addEventListener('change', function () {
        let valor = Math.floor(Number(entradaCantidad.value)) || 1;
        valor = Math.max(1, Math.min(valor, maximo));
        entradaCantidad.value = valor;
      });
    }

    const botonAgregar = document.getElementById('btn-agregar-producto');
    if (botonAgregar && producto.stock > 0) {
      botonAgregar.addEventListener('click', function () {
        const cantidad = Math.max(1, Math.min(Math.floor(Number(entradaCantidad.value)) || 1, producto.stock));
        agregarAlCarrito(producto.id, cantidad);
      });
    }

    const botonConsulta = document.getElementById('consulta-producto');
    if (botonConsulta) {
      botonConsulta.addEventListener('click', function () {
        contactService.consultarProducto(producto);
      });
    }

    /* Productos relacionados */
    const seccionRelacionados = document.getElementById('relacionados');
    const contenedorRelacionados = document.getElementById('relacionados-contenido');
    if (seccionRelacionados && contenedorRelacionados) {
      const lista = productService.relacionados(producto.id, 3);
      if (lista.length) {
        contenedorRelacionados.innerHTML = `
          <div class="seccion__cabecera">
            <div>
              <span class="eyebrow">También te puede gustar</span>
              <h2>Completa tu ritual</h2>
            </div>
          </div>
          <div class="grid-productos">${lista.map(tarjetaProducto).join('')}</div>`;
        seccionRelacionados.hidden = false;
      }
    }
  }

  /* ========================================================================
     PÁGINA: CHECKOUT (checkout.html)
     ====================================================================== */

  function iniciarCheckout() {
    const formulario = document.getElementById('form-checkout');
    if (!formulario) return;

    let pedidoConfirmado = false;
    const contenido = document.getElementById('checkout-contenido');
    const vacio = document.getElementById('checkout-vacio');
    const exito = document.getElementById('checkout-exito');

    function renderizar() {
      if (pedidoConfirmado) return;

      const items = orderService.obtenerCarrito();
      if (!items.length) {
        if (vacio) vacio.hidden = false;
        if (contenido) contenido.hidden = true;
        return;
      }

      if (vacio) vacio.hidden = true;
      if (contenido) contenido.hidden = false;

      const totales = orderService.calcularTotales(items);

      const resumenItems = document.getElementById('resumen-items');
      if (resumenItems) {
        resumenItems.innerHTML = items.map(function (item) {
          return `<div class="resumen-item">
            <img src="${item.producto.imagen}" alt="${escapar(item.producto.nombre)}">
            <div class="resumen-item__texto">
              <strong>${escapar(item.producto.nombre)}</strong>
              <span>${item.cantidad} × ${dinero(item.producto.precio)}</span>
            </div>
            <span class="resumen-item__total">${dinero(item.producto.precio * item.cantidad)}</span>
          </div>`;
        }).join('');
      }

      const resumenTotales = document.getElementById('resumen-totales');
      if (resumenTotales) {
        resumenTotales.innerHTML = `
          <div class="fila-total"><span>Subtotal</span><span>${dinero(totales.subtotal)}</span></div>
          <div class="fila-total"><span>IVA (15%)</span><span>${dinero(totales.iva)}</span></div>
          <div class="fila-total"><span>Envío</span><span class="texto-verde">Gratis</span></div>
          <div class="fila-total fila-total--gran"><span>Total</span><strong>${dinero(totales.total)}</strong></div>`;
      }

      actualizarAvisoSesion();
      prefilandoDatos();
    }

    function actualizarAvisoSesion() {
      const aviso = document.getElementById('aviso-sesion');
      if (!aviso) return;
      const usuario = authService.sesionActual();
      aviso.hidden = !!usuario;
      if (!usuario) {
        aviso.innerHTML = `
          <div class="aviso__texto">
            <strong>Inicia sesión para confirmar tu pedido</strong>
            <span>Así podrás verlo en tu historial y recibir el seguimiento de tu compra.</span>
          </div>
          <button class="btn btn--secundario btn--sm" type="button" data-accion="abrir-cuenta">Iniciar sesión</button>`;
      }
    }

    function prefilandoDatos() {
      const usuario = authService.sesionActual();
      if (!usuario) return;
      const valores = {
        nombres: usuario.nombres,
        apellidos: usuario.apellidos,
        correo: usuario.correo
      };
      Object.keys(valores).forEach(function (campo) {
        const entrada = formulario.elements[campo];
        if (entrada && !entrada.value) entrada.value = valores[campo] || '';
      });
    }

    function limpiarErroresCheckout() {
      $$('.campo--invalido', formulario).forEach(function (campo) {
        campo.classList.remove('campo--invalido');
      });
      const caja = document.getElementById('checkout-errores');
      if (caja) {
        caja.hidden = true;
        caja.innerHTML = '';
      }
    }

    function mostrarErroresCheckout(resultado) {
      const errores = resultado.errores && resultado.errores.length
        ? resultado.errores
        : [{ mensaje: resultado.mensaje }];

      const caja = document.getElementById('checkout-errores');
      if (caja) {
        caja.hidden = false;
        caja.innerHTML = '<strong>Revisa estos datos antes de continuar:</strong><ul>' +
          errores.map(function (error) { return '<li>' + escapar(error.mensaje) + '</li>'; }).join('') +
          '</ul>';
      }

      let primero = null;
      errores.forEach(function (error) {
        if (!error.campo) return;
        const campo = formulario.elements[error.campo];
        if (campo && campo.classList) {
          const contenedorCampo = campo.closest('.campo');
          (contenedorCampo || campo).classList.add('campo--invalido');
          if (!primero) primero = campo;
        }
      });

      if (primero) {
        primero.focus();
        primero.scrollIntoView({ behavior: 'smooth', block: 'center' });
      } else if (caja) {
        caja.scrollIntoView({ behavior: 'smooth', block: 'center' });
      }
    }

    /* Solo dígitos en cédula y celular */
    ['cedula', 'celular'].forEach(function (nombre) {
      const campo = formulario.elements[nombre];
      if (!campo) return;
      campo.addEventListener('input', function () {
        campo.value = campo.value.replace(/\D/g, '').slice(0, 10);
      });
    });

    formulario.addEventListener('input', function (evento) {
      const contenedorCampo = evento.target.closest ? evento.target.closest('.campo') : null;
      if (contenedorCampo) contenedorCampo.classList.remove('campo--invalido');
    });

    formulario.addEventListener('submit', function (evento) {
      evento.preventDefault();
      const usuario = authService.sesionActual();

      if (!usuario) {
        toast('Inicia sesión para confirmar tu pedido.', 'info');
        abrirCuenta('login');
        return;
      }

      limpiarErroresCheckout();
      const datos = {};
      new FormData(formulario).forEach(function (valor, clave) {
        datos[clave] = valor;
      });

      const resultado = orderService.crearPedido(datos, usuario);
      if (!resultado.ok) {
        mostrarErroresCheckout(resultado);
        toast(resultado.mensaje, 'error');
        return;
      }

      pedidoConfirmado = true;
      const pedido = resultado.pedido;

      if (contenido) contenido.hidden = true;
      if (exito) {
        exito.hidden = false;
        exito.innerHTML = `
          <div class="exito__icono" aria-hidden="true">✓</div>
          <span class="eyebrow">Pedido confirmado</span>
          <h2>¡Gracias, ${escapar(pedido.cliente.nombres)}!</h2>
          <p>Tu pedido <strong>${escapar(pedido.numero)}</strong> quedó registrado. Te contactaremos al ${escapar(pedido.cliente.celular)} para coordinar la entrega.</p>

          <div class="exito__datos">
            <div><span>Total</span><strong>${dinero(pedido.total)}</strong></div>
            <div><span>Método de pago</span><strong>${metodoPagoEtiqueta(pedido.metodoPago)}</strong></div>
            <div><span>Ciudad de entrega</span><strong>${escapar(pedido.cliente.ciudad)}</strong></div>
          </div>

          <div class="exito__acciones">
            <a class="btn btn--primario" href="historial.html">Ver mis pedidos</a>
            <button class="btn btn--secundario" type="button" data-wa-pedido>Enviar comprobante por WhatsApp</button>
            <a class="btn btn--fantasma" href="index.html#catalogo">Seguir comprando</a>
          </div>
          <p class="exito__nota">Puedes ver e imprimir tu comprobante desde el historial de pedidos.</p>`;

        const botonWhatsApp = $('[data-wa-pedido]', exito);
        if (botonWhatsApp) {
          botonWhatsApp.addEventListener('click', function () {
            contactService.enviarPedido(pedido);
          });
        }
      }

      refrescarCarrito();
      toast('¡Pedido confirmado! Guardamos tu compra.', 'exito');
      window.scrollTo({ top: 0, behavior: 'smooth' });
    });

    document.addEventListener('siv:carrito', renderizar);
    document.addEventListener('siv:sesion', function () {
      actualizarAvisoSesion();
      prefilandoDatos();
    });

    renderizar();
  }

  /* ========================================================================
     PÁGINA: HISTORIAL (historial.html)
     ====================================================================== */

  function tarjetaPedido(pedido) {
    const resumen = pedido.items.slice(0, 2).map(function (item) {
      return item.cantidad + '× ' + item.nombre;
    }).join(' · ') + (pedido.items.length > 2 ? ' …' : '');

    const unidades = pedido.items.reduce(function (total, item) {
      return total + item.cantidad;
    }, 0);

    return `
      <article class="pedido-card">
        <header class="pedido-card__cabecera">
          <div class="pedido-card__identidad">
            <span class="pedido-card__numero">${escapar(pedido.numero)}</span>
            <span class="chip-estado">${escapar(pedido.estado)}</span>
          </div>
          <span class="pedido-card__fecha">${fechaHora(pedido.fecha)}</span>
        </header>

        <div class="pedido-card__cuerpo">
          <div class="pedido-card__resumen">
            <span>${unidades} ${unidades === 1 ? 'artículo' : 'artículos'} · ${escapar(pedido.cliente.ciudad)}</span>
            <p>${escapar(resumen)}</p>
          </div>
          <div class="pedido-card__total">
            <span>Total</span>
            <strong>${dinero(pedido.total)}</strong>
          </div>
        </div>

        <footer class="pedido-card__pie">
          <button class="btn btn--secundario btn--sm" type="button" data-comprobante="${escapar(pedido.numero)}">
            Ver / imprimir comprobante
          </button>
          <button class="btn btn--fantasma btn--sm" type="button" data-wa-pedido="${escapar(pedido.numero)}">
            Enviar por WhatsApp
          </button>
        </footer>
      </article>`;
  }

  function iniciarHistorial() {
    const lista = document.getElementById('lista-pedidos');
    if (!lista) return;

    function renderizar() {
      const usuario = authService.sesionActual();
      const puerta = document.getElementById('historial-gate');
      const contenido = document.getElementById('historial-contenido');

      if (!usuario) {
        if (puerta) puerta.hidden = false;
        if (contenido) contenido.hidden = true;
        return;
      }

      if (puerta) puerta.hidden = true;
      if (contenido) contenido.hidden = false;

      const pedidos = orderService.pedidosDeUsuario(usuario.id);
      const resumen = document.getElementById('historial-resumen');
      const totalComprado = pedidos.reduce(function (total, pedido) {
        return total + Number(pedido.total || 0);
      }, 0);

      if (resumen) {
        resumen.innerHTML = pedidos.length
          ? `<strong>${pedidos.length}</strong> ${pedidos.length === 1 ? 'pedido realizado' : 'pedidos realizados'} · Total comprado: <strong>${dinero(totalComprado)}</strong>`
          : 'Todavía no tienes pedidos registrados.';
      }

      if (!pedidos.length) {
        lista.innerHTML = `
          <div class="estado-vacio">
            <div class="estado-vacio__icono">🌿</div>
            <h2>Tu historial está vacío</h2>
            <p>Cuando confirmes tu primer pedido, aparecerá aquí con su comprobante imprimible.</p>
            <a class="btn btn--primario" href="index.html#catalogo">Explorar catálogo</a>
          </div>`;
        return;
      }

      lista.innerHTML = pedidos.map(tarjetaPedido).join('');
    }

    lista.addEventListener('click', function (evento) {
      const usuario = authService.sesionActual();
      if (!usuario) return;

      const botonComprobante = evento.target.closest('[data-comprobante]');
      if (botonComprobante) {
        const pedido = orderService.obtenerPedidoDeUsuario(botonComprobante.dataset.comprobante, usuario.id);
        if (pedido) abrirComprobante(pedido);
        return;
      }

      const botonWhatsApp = evento.target.closest('[data-wa-pedido]');
      if (botonWhatsApp) {
        const pedido = orderService.obtenerPedidoDeUsuario(botonWhatsApp.dataset.waPedido, usuario.id);
        if (pedido) contactService.enviarPedido(pedido);
      }
    });

    document.addEventListener('siv:sesion', renderizar);
    renderizar();
  }

  /* ========================================================================
     PÁGINA: NOSOTROS (nosotros.html)
     ====================================================================== */

  function iniciarNosotros() {
    const mapa = document.getElementById('mapa-puntos');
    if (!mapa) return;

    renderizarPuntosVenta();
    iniciarMapa(mapa);
  }

  function renderizarPuntosVenta() {
    const contenedor = document.getElementById('lista-puntos');
    if (!contenedor) return;

    contenedor.innerHTML = config.puntosVenta.map(function (punto, indice) {
      return `
        <article class="punto-venta">
          <span class="punto-venta__numero">0${indice + 1}</span>
          <div class="punto-venta__datos">
            <h3>${escapar(punto.nombre)}</h3>
            <p>${escapar(punto.direccion)} · ${escapar(punto.ciudad)}</p>
            <p class="punto-venta__horario">${escapar(punto.horario)} · ${escapar(punto.telefono)}</p>
          </div>
          <a class="btn btn--fantasma btn--sm" href="https://www.google.com/maps/search/?api=1&query=${punto.lat},${punto.lng}" target="_blank" rel="noopener">Cómo llegar</a>
        </article>`;
    }).join('');
  }

  function iniciarMapa(contenedor) {
    if (typeof L === 'undefined') {
      contenedor.innerHTML = '<div class="mapa-error">No se pudo cargar el mapa interactivo. Verifica tu conexión a internet y recarga la página.</div>';
      return;
    }

    const mapa = L.map(contenedor, { scrollWheelZoom: false }).setView([-1.83, -78.18], 6);

    L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}', {
      maxZoom: 19,
      attribution: 'Tiles &copy; <a href="https://www.esri.com/" target="_blank" rel="noopener">Esri</a> · HERE · Garmin · <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener">OpenStreetMap</a>'
    }).addTo(mapa);

    const icono = L.divIcon({
      className: 'pin-mapa-contenedor',
      html: '<span class="pin-mapa"></span>',
      iconSize: [30, 38],
      iconAnchor: [15, 38],
      popupAnchor: [0, -34]
    });

    config.puntosVenta.forEach(function (punto) {
      L.marker([punto.lat, punto.lng], { icon: icono, title: punto.nombre })
        .addTo(mapa)
        .bindPopup(
          '<div class="popup-tienda">' +
            '<strong>' + escapar(punto.nombre) + '</strong>' +
            '<span>' + escapar(punto.direccion) + '</span>' +
            '<span>' + escapar(punto.ciudad) + ' · ' + escapar(punto.horario) + '</span>' +
            '<a href="https://www.google.com/maps/search/?api=1&query=' + punto.lat + ',' + punto.lng + '" target="_blank" rel="noopener">Cómo llegar</a>' +
          '</div>'
        );
    });

    const limites = L.latLngBounds(config.puntosVenta.map(function (punto) {
      return [punto.lat, punto.lng];
    }));
    mapa.fitBounds(limites, { padding: [50, 50] });

    setTimeout(function () {
      mapa.invalidateSize();
    }, 250);
  }

  /* ========================================================================
     EVENTOS GLOBALES
     ====================================================================== */

  function conectarEventos() {
    document.addEventListener('click', function (evento) {
      if (!evento.target.closest('.menu-usuario')) cerrarMenusUsuario();

      if (!evento.target.closest('#nav-principal') && !evento.target.closest('[data-accion="menu"]')) {
        const nav = document.getElementById('nav-principal');
        const botonMenu = document.querySelector('[data-accion="menu"]');
        if (nav && nav.classList.contains('abierto')) {
          nav.classList.remove('abierto');
          if (botonMenu) botonMenu.setAttribute('aria-expanded', 'false');
        }
      }

      const irAVista = evento.target.closest('[data-vista-ir]');
      if (irAVista) {
        evento.preventDefault();
        abrirCuenta(irAVista.dataset.vistaIr);
        return;
      }

      const agregar = evento.target.closest('[data-agregar]');
      if (agregar) {
        evento.preventDefault();
        agregarAlCarrito(agregar.dataset.agregar, Number(agregar.dataset.cantidad || 1));
        return;
      }

      const accionCarritoElemento = evento.target.closest('[data-carrito-accion]');
      if (accionCarritoElemento) {
        evento.preventDefault();
        accionCarrito(accionCarritoElemento.dataset.carritoAccion, accionCarritoElemento.dataset.id);
        return;
      }

      const objetivo = evento.target.closest('[data-accion]');
      if (!objetivo) return;

      const accion = objetivo.dataset.accion;

      if (accion === 'abrir-cuenta') {
        evento.preventDefault();
        abrirCuenta('login');
      } else if (accion === 'cerrar-cuenta') {
        cerrarCuenta();
      } else if (accion === 'abrir-carrito') {
        evento.preventDefault();
        abrirCarrito();
      } else if (accion === 'cerrar-carrito') {
        cerrarCarrito();
      } else if (accion === 'menu') {
        const nav = document.getElementById('nav-principal');
        if (nav) {
          const abierto = nav.classList.toggle('abierto');
          objetivo.setAttribute('aria-expanded', abierto ? 'true' : 'false');
        }
      } else if (accion === 'menu-usuario') {
        const menu = objetivo.closest('.menu-usuario');
        if (!menu) return;
        const abierto = menu.classList.toggle('abierto');
        objetivo.setAttribute('aria-expanded', abierto ? 'true' : 'false');
      } else if (accion === 'cerrar-sesion') {
        cerrarSesion();
      } else if (accion === 'imprimir') {
        document.body.classList.add('imprimiendo');
        window.print();
        window.setTimeout(function () {
          document.body.classList.remove('imprimiendo');
        }, 900);
      } else if (accion === 'cerrar-comprobante') {
        cerrarComprobante();
      }
    });

    document.addEventListener('keydown', function (evento) {
      if (evento.key !== 'Escape') return;
      cerrarMenusUsuario();
      cerrarCarrito();
      cerrarCuenta();
      cerrarComprobante();
    });

    window.addEventListener('afterprint', function () {
      document.body.classList.remove('imprimiendo');
    });

    const formLogin = document.getElementById('form-login');
    if (formLogin) formLogin.addEventListener('submit', manejarLogin);

    const formRegistro = document.getElementById('form-registro');
    if (formRegistro) formRegistro.addEventListener('submit', manejarRegistro);

    $$('.tab[data-vista]').forEach(function (tab) {
      tab.addEventListener('click', function () {
        cambiarVistaCuenta(tab.dataset.vista);
      });
    });

    /* Navegación móvil: cerrar al elegir un enlace */
    $$('#nav-principal a').forEach(function (enlace) {
      enlace.addEventListener('click', function () {
        const nav = document.getElementById('nav-principal');
        if (nav) nav.classList.remove('abierto');
      });
    });

    /* Sincronización entre pestañas: si el carrito cambia en otra pestaña */
    window.addEventListener('storage', function () {
      sincronizarCabecera();
      renderizarCarrito();
      document.dispatchEvent(new CustomEvent('siv:carrito'));
      document.dispatchEvent(new CustomEvent('siv:sesion'));
    });
  }

  /* ========================================================================
     ARRANQUE
     ====================================================================== */

  function iniciar() {
    inyectarCapas();
    conectarEventos();
    sincronizarCabecera();
    renderizarCarrito();
    iniciarHero();

    const pagina = document.body.dataset.pagina;

    if (pagina === 'catalogo') {
      iniciarCatalogo();
    } else if (pagina === 'producto') {
      iniciarProducto();
    } else if (pagina === 'checkout') {
      iniciarCheckout();
    } else if (pagina === 'historial') {
      iniciarHistorial();
    } else if (pagina === 'nosotros') {
      iniciarNosotros();
    }
  }

  document.addEventListener('DOMContentLoaded', iniciar);
})();
