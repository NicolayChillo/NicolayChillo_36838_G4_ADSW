/* ==========================================================================
   SIV-SACHA · Capa de DATOS
   StorageAdapter.js
   --------------------------------------------------------------------------
   Encapsula el acceso a localStorage. Ninguna otra capa debe llamar a
   localStorage directamente: todas las operaciones pasan por esta clase.

   Métodos públicos:
     guardar(clave, valor)  -> serializa y guarda.
     obtener(clave)         -> recupera y deserializa (null si no existe).
     eliminar(clave)        -> borra la clave indicada.
   ========================================================================== */

(function (global) {
  'use strict';

  class StorageAdapter {
    /**
     * @param {string} prefijo Prefijo aplicado a todas las claves para evitar
     *                         colisiones con otros proyectos del navegador.
     */
    constructor(prefijo) {
      this.prefijo = typeof prefijo === 'string' && prefijo ? prefijo : 'sivsacha_';
    }

    /** Guarda cualquier valor serializable. Devuelve true si tuvo éxito. */
    guardar(clave, valor) {
      try {
        const serializado = JSON.stringify(valor);
        localStorage.setItem(this.prefijo + clave, serializado);
        return true;
      } catch (error) {
        console.error('[StorageAdapter] No se pudo guardar "' + clave + '":', error);
        return false;
      }
    }

    /** Recupera un valor. Devuelve null si la clave no existe o está corrupta. */
    obtener(clave) {
      try {
        const bruto = localStorage.getItem(this.prefijo + clave);
        if (bruto === null) return null;
        return JSON.parse(bruto);
      } catch (error) {
        console.warn('[StorageAdapter] Dato corrupto en "' + clave + '". Se ignora.');
        return null;
      }
    }

    /** Elimina una clave del almacenamiento. */
    eliminar(clave) {
      localStorage.removeItem(this.prefijo + clave);
    }
  }

  global.StorageAdapter = StorageAdapter;
})(window);
