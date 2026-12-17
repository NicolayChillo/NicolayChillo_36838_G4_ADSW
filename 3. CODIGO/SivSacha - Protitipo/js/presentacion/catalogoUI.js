/* ==========================================================================
   SIV-SACHA · Capa de PRESENTACIÓN
   catalogoUI.js
   --------------------------------------------------------------------------
   Lista los productos del catálogo consumiendo ProductService. No incluye
   buscador ni filtros: únicamente la cuadrícula de tarjetas del Sprint 1.
   ========================================================================== */

(function (global) {
  'use strict';

  const grid = document.getElementById('grid-productos');
  if (!grid) return;

  const contador = document.getElementById('contador-productos');
  const productos = global.productService.listarProductos();

  if (contador) {
    contador.textContent =
      productos.length + (productos.length === 1 ? ' producto disponible' : ' productos disponibles');
  }

  if (!productos.length) {
    const vacio = document.createElement('div');
    vacio.className = 'estado-vacio';
    vacio.innerHTML =
      '<span class="estado-vacio__icono" aria-hidden="true">🌿</span>' +
      '<h2>Catálogo vacío</h2>' +
      '<p>Aún no hay productos registrados. Un administrador puede agregarlos desde el Panel Admin.</p>';
    grid.appendChild(vacio);
    return;
  }

  const fragmento = document.createDocumentFragment();
  productos.forEach(function (producto) {
    fragmento.appendChild(crearTarjeta(producto));
  });
  grid.appendChild(fragmento);

  /** Construye la tarjeta de un producto con nodos seguros (sin innerHTML de datos). */
  function crearTarjeta(producto) {
    const articulo = document.createElement('article');
    articulo.className = 'tarjeta-producto';

    /* Imagen y etiqueta de categoría */
    const media = document.createElement('div');
    media.className = 'tarjeta-producto__media';

    const imagen = document.createElement('img');
    imagen.src = producto.imagenUrl;
    imagen.alt = 'Imagen de ' + producto.nombre;
    imagen.loading = 'lazy';
    imagen.addEventListener('error', function () {
      imagen.style.display = 'none';
    });

    const categoria = document.createElement('span');
    categoria.className = 'etiqueta-categoria';
    categoria.textContent = producto.categoria;

    media.appendChild(imagen);
    media.appendChild(categoria);

    /* Cuerpo */
    const cuerpo = document.createElement('div');
    cuerpo.className = 'tarjeta-producto__cuerpo';

    const nombre = document.createElement('h3');
    nombre.className = 'tarjeta-producto__nombre';
    nombre.textContent = producto.nombre;

    const descripcion = document.createElement('p');
    descripcion.className = 'tarjeta-producto__descripcion';
    descripcion.textContent = producto.descripcion;

    const ingredientes = document.createElement('p');
    ingredientes.className = 'tarjeta-producto__ingredientes';
    const etiquetaIngredientes = document.createElement('strong');
    etiquetaIngredientes.textContent = 'Ingredientes: ';
    ingredientes.appendChild(etiquetaIngredientes);
    ingredientes.appendChild(document.createTextNode(producto.ingredientesBreves));

    /* Pie: precio y stock */
    const pie = document.createElement('div');
    pie.className = 'tarjeta-producto__pie';

    const precio = document.createElement('span');
    precio.className = 'precio';
    precio.textContent = producto.precioFormateado;

    const stock = document.createElement('span');
    stock.className = 'stock ' + claseStock(producto.stock);
    stock.textContent = producto.stock > 0 ? 'Stock: ' + producto.stock : 'Agotado';

    pie.appendChild(precio);
    pie.appendChild(stock);

    cuerpo.appendChild(nombre);
    cuerpo.appendChild(descripcion);
    cuerpo.appendChild(ingredientes);
    cuerpo.appendChild(pie);

    articulo.appendChild(media);
    articulo.appendChild(cuerpo);
    return articulo;
  }

  /** Devuelve la clase visual según el nivel de stock. */
  function claseStock(stock) {
    if (stock <= 0) return 'stock--agotado';
    if (stock <= 5) return 'stock--bajo';
    return 'stock--ok';
  }
})(window);
