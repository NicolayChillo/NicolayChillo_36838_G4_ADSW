/* ==========================================================================
   SIV-SACHA · Capa de NEGOCIO
   ProductService.js
   --------------------------------------------------------------------------
   Catálogo e inventario (RF011). La presentación nunca modifica localStorage:
   lista, crea productos y actualiza stock a través de este servicio.
   ========================================================================== */

(function (global) {
  'use strict';

  const IMAGEN_POR_DEFECTO = 'data:image/svg+xml;charset=UTF-8,' + encodeURIComponent(`
    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 600 450" role="img" aria-label="Producto SIV-SACHA">
      <defs>
        <linearGradient id="f" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="#EAF4E4"/>
          <stop offset="1" stop-color="#FFFFFF"/>
        </linearGradient>
        <linearGradient id="e" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="#7CB342"/>
          <stop offset="1" stop-color="#1E7E34"/>
        </linearGradient>
      </defs>
      <rect width="600" height="450" fill="url(#f)"/>
      <circle cx="500" cy="90" r="110" fill="#FFFFFF" opacity="0.45"/>
      <circle cx="95" cy="365" r="90" fill="#FFFFFF" opacity="0.35"/>
      <rect x="270" y="96" width="60" height="24" rx="7" fill="#14532D"/>
      <rect x="282" y="118" width="36" height="28" rx="6" fill="#14532D"/>
      <rect x="232" y="142" width="136" height="210" rx="30" fill="url(#e)"/>
      <rect x="248" y="162" width="16" height="150" rx="8" fill="#FFFFFF" opacity="0.22"/>
      <rect x="248" y="214" width="104" height="104" rx="12" fill="#FFFFFF" opacity="0.95"/>
      <text x="300" y="250" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="13" font-weight="700" letter-spacing="1.2" fill="#1E7E34">SIV-SACHA</text>
      <line x1="264" y1="262" x2="336" y2="262" stroke="#1E7E34" stroke-width="1.4" opacity="0.35"/>
      <text x="300" y="282" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#6B7280">COSMÉTICA NATURAL</text>
      <text x="300" y="300" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="7.5" letter-spacing="1" fill="#1E7E34">AMAZONÍA ECUATORIANA</text>
    </svg>
  `);

  class ProductService {
    constructor(storage) {
      this.storage = storage;
      this.CLAVE_PRODUCTOS = 'productos';
    }

    /** Devuelve todos los productos del catálogo como instancias de Producto. */
    listarProductos() {
      const guardados = this.storage.obtener(this.CLAVE_PRODUCTOS);
      if (!Array.isArray(guardados)) return [];
      return guardados.map((item) => new Producto(item));
    }

    /**
     * Registra un producto nuevo en el catálogo.
     * @param {object} datosProducto
     * @returns {{ok:boolean, mensaje:string, producto?:Producto, errores:Array}}
     */
    crearProducto(datosProducto) {
      const d = datosProducto || {};
      const nombre = String(d.nombre || '').trim();
      const categoria = String(d.categoria || '').trim();
      const descripcion = String(d.descripcion || '').trim();
      const precio = Number(d.precio);
      const stock = Number(d.stock);
      const ingredientes = Array.isArray(d.ingredientes)
        ? d.ingredientes.map((item) => String(item).trim()).filter(Boolean)
        : String(d.ingredientes || '')
            .split(',')
            .map((item) => item.trim())
            .filter(Boolean);
      const imagenUrl = String(d.imagenUrl || '').trim();
      const errores = [];

      if (nombre.length < 3) {
        errores.push({ campo: 'nombre', mensaje: 'El nombre debe tener al menos 3 caracteres.' });
      }
      if (!categoria) {
        errores.push({ campo: 'categoria', mensaje: 'Selecciona una categoría.' });
      }
      if (!Number.isFinite(precio) || precio <= 0) {
        errores.push({ campo: 'precio', mensaje: 'Ingresa un precio mayor a 0.' });
      }
      if (!Number.isInteger(stock) || stock < 0) {
        errores.push({ campo: 'stock', mensaje: 'El stock debe ser un número entero mayor o igual a 0.' });
      }
      if (!ingredientes.length) {
        errores.push({ campo: 'ingredientes', mensaje: 'Registra al menos un ingrediente.' });
      }
      if (!descripcion) {
        errores.push({ campo: 'descripcion', mensaje: 'Ingresa una descripción del producto.' });
      }

      if (errores.length) {
        return { ok: false, mensaje: errores[0].mensaje, errores: errores };
      }

      const producto = new Producto({
        id: 'prod_' + Date.now().toString(36) + Math.random().toString(36).slice(2, 6),
        nombre: nombre,
        categoria: categoria,
        precio: precio,
        stock: stock,
        ingredientes: ingredientes,
        descripcion: descripcion,
        imagenUrl: imagenUrl || IMAGEN_POR_DEFECTO
      });

      const productos = this.listarProductos();
      productos.push(producto);
      this._guardarProductos(productos);

      return {
        ok: true,
        mensaje: 'Producto "' + producto.nombre + '" registrado correctamente.',
        producto: producto,
        errores: []
      };
    }

    /**
     * Actualiza el stock de un producto existente.
     * @param {string} id
     * @param {number|string} nuevoStock
     */
    actualizarStock(id, nuevoStock) {
      const stock = Number(nuevoStock);

      if (!Number.isInteger(stock) || stock < 0) {
        return {
          ok: false,
          mensaje: 'El stock debe ser un número entero mayor o igual a 0.',
          errores: [{ campo: 'stock', mensaje: 'Valor de stock inválido.' }]
        };
      }

      const productos = this.listarProductos();
      const producto = productos.find((item) => item.id === id);

      if (!producto) {
        return {
          ok: false,
          mensaje: 'El producto indicado no existe.',
          errores: [{ campo: 'producto', mensaje: 'Producto no encontrado.' }]
        };
      }

      producto.stock = stock;
      this._guardarProductos(productos);

      return {
        ok: true,
        mensaje: 'Stock de "' + producto.nombre + '" actualizado a ' + stock + ' unidades.',
        producto: producto,
        errores: []
      };
    }

    _guardarProductos(productos) {
      this.storage.guardar(
        this.CLAVE_PRODUCTOS,
        productos.map((producto) => producto.toJSON())
      );
    }
  }

  // Instancia única (singleton) que consume la capa de presentación.
  const productService = new ProductService(global.storageAdapter);

  global.ProductService = ProductService;
  global.productService = productService;
})(window);
