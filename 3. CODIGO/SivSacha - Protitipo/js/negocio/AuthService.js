/* ==========================================================================
   SIV-SACHA · Capa de NEGOCIO
   AuthService.js
   --------------------------------------------------------------------------
   Registro de clientes (RF003) e inicio/cierre de sesión con roles (RF004).
   Toda la persistencia se delega en StorageAdapter (capa de datos).
   ========================================================================== */

(function (global) {
  'use strict';

  class AuthService {
    constructor(storage) {
      this.storage = storage;
      this.CLAVE_USUARIOS = 'usuarios';
      this.CLAVE_SESION = 'sesion';
    }

    /**
     * Registra un cliente nuevo.
     * @param {{nombres:string, apellidos:string, correo:string, password:string}} datos
     * @returns {{ok:boolean, mensaje:string, usuario?:object, errores:Array}}
     */
    registrarUsuario(datos) {
      const d = datos || {};
      const nombres = String(d.nombres || '').trim();
      const apellidos = String(d.apellidos || '').trim();
      const correo = String(d.correo || '').trim().toLowerCase();
      const password = String(d.password || '');
      const errores = [];

      if (nombres.length < 2) {
        errores.push({ campo: 'nombres', mensaje: 'Ingresa tus nombres (mínimo 2 caracteres).' });
      }
      if (apellidos.length < 2) {
        errores.push({ campo: 'apellidos', mensaje: 'Ingresa tus apellidos (mínimo 2 caracteres).' });
      }
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(correo)) {
        errores.push({ campo: 'correo', mensaje: 'Ingresa un correo electrónico válido.' });
      }
      if (password.length < 6) {
        errores.push({ campo: 'password', mensaje: 'La contraseña debe tener al menos 6 caracteres.' });
      }

      if (errores.length) {
        return { ok: false, mensaje: errores[0].mensaje, errores: errores };
      }

      const usuarios = this._leerUsuarios();
      const existe = usuarios.some((usuario) => usuario.correo.toLowerCase() === correo);
      if (existe) {
        return {
          ok: false,
          mensaje: 'Ya existe una cuenta registrada con ese correo.',
          errores: [{ campo: 'correo', mensaje: 'Este correo ya está registrado.' }]
        };
      }

      const usuario = new Usuario({
        id: 'usr_' + Date.now().toString(36) + Math.random().toString(36).slice(2, 6),
        nombres: nombres,
        apellidos: apellidos,
        correo: correo,
        password: password,
        rol: 'cliente'
      });

      usuarios.push(usuario);
      this._guardarUsuarios(usuarios);

      return {
        ok: true,
        mensaje: '¡Cuenta creada con éxito! Ya puedes iniciar sesión.',
        usuario: this._publico(usuario),
        errores: []
      };
    }

    /**
     * Valida credenciales y crea la sesión.
     * @returns {{ok:boolean, mensaje:string, usuario?:object, errores:Array}}
     */
    login(correoIngresado, passwordIngresada) {
      const correo = String(correoIngresado || '').trim().toLowerCase();
      const password = String(passwordIngresada || '');
      const errores = [];

      if (!correo) {
        errores.push({ campo: 'correo', mensaje: 'El correo es obligatorio.' });
      }
      if (!password) {
        errores.push({ campo: 'password', mensaje: 'La contraseña es obligatoria.' });
      }
      if (errores.length) {
        return { ok: false, mensaje: errores[0].mensaje, errores: errores };
      }

      const usuario = this._leerUsuarios().find(
        (item) => item.correo.toLowerCase() === correo && item.password === password
      );

      if (!usuario) {
        return {
          ok: false,
          mensaje: 'Correo o contraseña incorrectos. Verifica tus datos.',
          errores: []
        };
      }

      this.storage.guardar(this.CLAVE_SESION, {
        usuarioId: usuario.id,
        iniciadaEn: new Date().toISOString()
      });

      return {
        ok: true,
        mensaje: 'Bienvenido(a), ' + usuario.nombres + '.',
        usuario: this._publico(usuario),
        errores: []
      };
    }

    /** Elimina la sesión activa. */
    logout() {
      this.storage.eliminar(this.CLAVE_SESION);
    }

    /** Devuelve una instancia de Sesion o null si no hay sesión válida. */
    obtenerSesionActual() {
      const guardada = this.storage.obtener(this.CLAVE_SESION);
      if (!guardada || !guardada.usuarioId) return null;

      const usuario = this._leerUsuarios().find((item) => item.id === guardada.usuarioId);
      if (!usuario) {
        // La sesión apunta a un usuario que ya no existe.
        this.storage.eliminar(this.CLAVE_SESION);
        return null;
      }

      return new Sesion({ usuario: usuario, iniciadaEn: guardada.iniciadaEn });
    }

    /** true solo si hay sesión activa con rol administrador. */
    esAdmin() {
      const sesion = this.obtenerSesionActual();
      return Boolean(sesion && sesion.usuario.esAdmin());
    }

    _leerUsuarios() {
      const guardados = this.storage.obtener(this.CLAVE_USUARIOS);
      if (!Array.isArray(guardados)) return [];
      return guardados.map((item) => new Usuario(item));
    }

    _guardarUsuarios(usuarios) {
      this.storage.guardar(
        this.CLAVE_USUARIOS,
        usuarios.map((usuario) => usuario.toJSON())
      );
    }

    /** Datos seguros para la presentación (sin contraseña). */
    _publico(usuario) {
      return {
        id: usuario.id,
        nombres: usuario.nombres,
        apellidos: usuario.apellidos,
        correo: usuario.correo,
        rol: usuario.rol,
        nombreCompleto: usuario.nombreCompleto,
        iniciales: usuario.iniciales
      };
    }
  }

  // Instancia única (singleton) que consume la capa de presentación.
  const authService = new AuthService(global.storageAdapter);

  global.AuthService = AuthService;
  global.authService = authService;
})(window);
