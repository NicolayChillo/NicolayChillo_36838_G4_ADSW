/* ==========================================================================
   SIV-SACHA · Capa de PRESENTACIÓN
   adminUI.js
   --------------------------------------------------------------------------
   Panel de administración (RF011):
     - Protege el acceso: solo sesiones con rol 'admin'.
     - Permite registrar productos nuevos.
     - Muestra el inventario y permite actualizar el stock de cada producto.
   ========================================================================== */

(function (global) {
  'use strict';

  /* -----------------------------------------------------------------------
     Control de acceso
     -------------------------------------------------------------------- */
  const sesion = global.authService.obtenerSesionActual();
  if (!sesion || !sesion.esAdmin()) {
    try {
      sessionStorage.setItem(
        'sivsacha_aviso',
        'Acceso restringido: debes iniciar sesión con una cuenta de administrador.'
      );
    } catch (error) {
      // Si sessionStorage no está disponible, se redirige sin aviso.
    }
    window.location.replace('login.html');
    return;
  }

  const form = document.getElementById('form-producto');
  const cuerpoTabla = document.getElementById('cuerpo-inventario');
  const mensaje = document.getElementById('mensaje-admin');
  if (!form || !cuerpoTabla || !mensaje) return;

  const statProductos = document.getElementById('stat-productos');
  const statStock = document.getElementById('stat-stock');
  const statAgotados = document.getElementById('stat-agotados');

  /* -----------------------------------------------------------------------
     Mensajes y errores
     -------------------------------------------------------------------- */
  function mostrarMensaje(texto, tipo) {
    mensaje.hidden = false;
    mensaje.className = 'mensaje ' + (tipo === 'exito' ? 'mensaje--exito' : 'mensaje--error');
    mensaje.textContent = texto;
  }

  function limpiarErrores() {
    form.querySelectorAll('.campo--invalido').forEach(function (campo) {
      campo.classList.remove('campo--invalido');
    });
    form.querySelectorAll('[aria-invalid="true"]').forEach(function (input) {
      input.removeAttribute('aria-invalid');
    });
  }

  function marcarErrores(errores) {
    let primero = null;
    (errores || []).forEach(function (error) {
      const input = form.querySelector('[name="' + error.campo + '"]');
      if (!input) return;
      input.setAttribute('aria-invalid', 'true');
      const contenedor = input.closest('.campo');
      if (contenedor) contenedor.classList.add('campo--invalido');
      if (!primero) primero = input;
    });
    if (primero) primero.focus();
  }

  form.querySelectorAll('input, select, textarea').forEach(function (campo) {
    campo.addEventListener('input', function () {
      campo.removeAttribute('aria-invalid');
      const contenedor = campo.closest('.campo');
      if (contenedor) contenedor.classList.remove('campo--invalido');
    });
  });

  /* -----------------------------------------------------------------------
     Registro de productos
     -------------------------------------------------------------------- */
  form.addEventListener('submit', function (evento) {
    evento.preventDefault();
    limpiarErrores();

    const resultado = global.productService.crearProducto({
      nombre: form.elements.nombre.value,
      categoria: form.elements.categoria.value,
      precio: form.elements.precio.value,
      stock: form.elements.stock.value,
      ingredientes: form.elements.ingredientes.value,
      descripcion: form.elements.descripcion.value,
      imagenUrl: form.elements.imagenUrl.value
    });

    if (!resultado.ok) {
      mostrarMensaje(resultado.mensaje, 'error');
      marcarErrores(resultado.errores);
      return;
    }

    form.reset();
    renderizarInventario();
    mostrarMensaje(resultado.mensaje, 'exito');
    form.elements.nombre.focus();
  });

  /* -----------------------------------------------------------------------
     Inventario
     -------------------------------------------------------------------- */
  function renderizarInventario() {
    const productos = global.productService.listarProductos();
    cuerpoTabla.innerHTML = '';

    if (!productos.length) {
      const fila = document.createElement('tr');
      const celda = document.createElement('td');
      celda.colSpan = 5;
      celda.className = 'tabla-vacia';
      celda.textContent = 'No hay productos registrados todavía.';
      fila.appendChild(celda);
      cuerpoTabla.appendChild(fila);
    } else {
      const fragmento = document.createDocumentFragment();
      productos.forEach(function (producto) {
        fragmento.appendChild(crearFila(producto));
      });
      cuerpoTabla.appendChild(fragmento);
    }

    actualizarEstadisticas(productos);
  }

  function crearFila(producto) {
    const fila = document.createElement('tr');
    fila.dataset.id = producto.id;

    /* Producto: miniatura + nombre */
    const celdaProducto = document.createElement('td');
    const ficha = document.createElement('div');
    ficha.className = 'tabla-producto';

    const miniatura = document.createElement('img');
    miniatura.className = 'tabla-producto__img';
    miniatura.src = producto.imagenUrl;
    miniatura.alt = '';
    miniatura.addEventListener('error', function () {
      miniatura.style.visibility = 'hidden';
    });

    const nombre = document.createElement('span');
    nombre.className = 'tabla-producto__nombre';
    nombre.textContent = producto.nombre;

    ficha.appendChild(miniatura);
    ficha.appendChild(nombre);
    celdaProducto.appendChild(ficha);

    /* Categoría */
    const celdaCategoria = document.createElement('td');
    const categoria = document.createElement('span');
    categoria.className = 'etiqueta-categoria etiqueta-categoria--tabla';
    categoria.textContent = producto.categoria;
    celdaCategoria.appendChild(categoria);

    /* Precio */
    const celdaPrecio = document.createElement('td');
    celdaPrecio.className = 'celda-precio';
    celdaPrecio.textContent = producto.precioFormateado;

    /* Stock editable */
    const celdaStock = document.createElement('td');
    const control = document.createElement('div');
    control.className = 'control-stock';

    const input = document.createElement('input');
    input.type = 'number';
    input.min = '0';
    input.step = '1';
    input.value = String(producto.stock);
    input.className = 'input-stock';
    input.setAttribute('aria-label', 'Stock de ' + producto.nombre);

    const boton = document.createElement('button');
    boton.type = 'button';
    boton.className = 'btn btn--secundario btn--xs';
    boton.textContent = 'Actualizar';
    boton.addEventListener('click', function () {
      const resultado = global.productService.actualizarStock(producto.id, input.value);
      if (!resultado.ok) {
        input.classList.add('input-stock--error');
        mostrarMensaje(resultado.mensaje, 'error');
        input.focus();
        return;
      }
      input.classList.remove('input-stock--error');
      renderizarInventario();
      mostrarMensaje(resultado.mensaje, 'exito');
    });

    input.addEventListener('input', function () {
      input.classList.remove('input-stock--error');
    });

    control.appendChild(input);
    control.appendChild(boton);
    celdaStock.appendChild(control);

    /* Estado */
    const celdaEstado = document.createElement('td');
    const estado = document.createElement('span');
    estado.className = 'stock ' + claseStock(producto.stock);
    estado.textContent = producto.stock > 0 ? (producto.stock <= 5 ? 'Stock bajo' : 'Disponible') : 'Agotado';
    celdaEstado.appendChild(estado);

    fila.appendChild(celdaProducto);
    fila.appendChild(celdaCategoria);
    fila.appendChild(celdaPrecio);
    fila.appendChild(celdaStock);
    fila.appendChild(celdaEstado);

    return fila;
  }

  function actualizarEstadisticas(productos) {
    const stockTotal = productos.reduce(function (suma, producto) {
      return suma + producto.stock;
    }, 0);
    const agotados = productos.filter(function (producto) {
      return producto.stock === 0;
    }).length;

    if (statProductos) statProductos.textContent = String(productos.length);
    if (statStock) statStock.textContent = String(stockTotal);
    if (statAgotados) statAgotados.textContent = String(agotados);
  }

  function claseStock(stock) {
    if (stock <= 0) return 'stock--agotado';
    if (stock <= 5) return 'stock--bajo';
    return 'stock--ok';
  }

  renderizarInventario();
  form.elements.nombre.focus();
})(window);
