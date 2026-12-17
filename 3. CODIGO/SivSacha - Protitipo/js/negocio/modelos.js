/* ==========================================================================
   SIV-SACHA · Capa de NEGOCIO
   modelos.js
   --------------------------------------------------------------------------
   Modelos de dominio usados por los servicios. Mantienen los datos
   normalizados y exponen pequeños métodos de apoyo para la presentación.
   ========================================================================== */

(function (global) {
  'use strict';

  class Usuario {
    constructor(datos) {
      const d = datos || {};
      this.id = d.id || '';
      this.nombres = d.nombres || '';
      this.apellidos = d.apellidos || '';
      this.correo = d.correo || '';
      this.password = d.password || '';
      this.rol = d.rol === 'admin' ? 'admin' : 'cliente';
      this.creadoEn = d.creadoEn || new Date().toISOString();
    }

    get nombreCompleto() {
      return (this.nombres + ' ' + this.apellidos).trim();
    }

    get iniciales() {
      const primera = this.nombres.charAt(0) || '';
      const segunda = this.apellidos.charAt(0) || '';
      return (primera + segunda).toUpperCase() || 'U';
    }

    esAdmin() {
      return this.rol === 'admin';
    }

    /** Serializa solo los atributos persistibles. */
    toJSON() {
      return {
        id: this.id,
        nombres: this.nombres,
        apellidos: this.apellidos,
        correo: this.correo,
        password: this.password,
        rol: this.rol,
        creadoEn: this.creadoEn
      };
    }
  }

  class Producto {
    constructor(datos) {
      const d = datos || {};
      this.id = d.id || '';
      this.nombre = d.nombre || '';
      this.categoria = d.categoria || '';
      this.precio = Number(d.precio) || 0;
      this.stock = Number.isFinite(Number(d.stock)) ? Math.floor(Number(d.stock)) : 0;
      this.ingredientes = Array.isArray(d.ingredientes)
        ? d.ingredientes.slice()
        : String(d.ingredientes || '')
            .split(',')
            .map((item) => item.trim())
            .filter(Boolean);
      this.descripcion = d.descripcion || '';
      this.imagenUrl = d.imagenUrl || '';
    }

    get precioFormateado() {
      return '$' + this.precio.toFixed(2);
    }

    get disponible() {
      return this.stock > 0;
    }

    /** Texto breve de ingredientes para las tarjetas del catálogo. */
    get ingredientesBreves() {
      if (!this.ingredientes.length) return 'Sin ingredientes registrados';
      const visibles = this.ingredientes.slice(0, 3).join(', ');
      return this.ingredientes.length > 3 ? visibles + '…' : visibles;
    }

    toJSON() {
      return {
        id: this.id,
        nombre: this.nombre,
        categoria: this.categoria,
        precio: this.precio,
        stock: this.stock,
        ingredientes: this.ingredientes,
        descripcion: this.descripcion,
        imagenUrl: this.imagenUrl
      };
    }
  }

  class Sesion {
    constructor(datos) {
      const d = datos || {};
      this.usuario = d.usuario instanceof Usuario ? d.usuario : new Usuario(d.usuario || {});
      this.iniciadaEn = d.iniciadaEn || new Date().toISOString();
    }

    get usuarioId() {
      return this.usuario ? this.usuario.id : null;
    }

    get rol() {
      return this.usuario ? this.usuario.rol : null;
    }

    get nombreCompleto() {
      return this.usuario ? this.usuario.nombreCompleto : '';
    }

    esAdmin() {
      return this.rol === 'admin';
    }
  }

  global.Usuario = Usuario;
  global.Producto = Producto;
  global.Sesion = Sesion;
})(window);
