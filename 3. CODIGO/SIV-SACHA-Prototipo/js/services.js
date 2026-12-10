/* ==========================================================================
   SIV-SACHA - Sistema de Información y Ventas
   services.js - Capa de servicios del prototipo.

   PREPARACIÓN PARA PATRONES DE DISEÑO (aún sin implementar formalmente):
   ---------------------------------------------------------------------
   * PROXY: las vistas (HTML + app.js) NUNCA leen o escriben el carrito o los
     pedidos directamente. Siempre pasan por ProductService / OrderService.
     En el futuro, un Proxy podrá interceptar estas llamadas y añadir caché,
     control de permisos o sincronización con un backend.
   * BRIDGE: los servicios de contacto y almacenamiento trabajan contra
     interfaces genéricas (`enviarMensaje(texto)` y `guardar(clave, datos)`),
     no contra WhatsApp o localStorage de forma directa. Basta con inyectar
     otra implementación (CanalCorreo, AlmacenAPI, etc.) para cambiar de canal
     o de base de datos sin tocar las vistas ni la lógica de negocio.
   ========================================================================== */

(function (global) {
  'use strict';

  /* ========================================================================
     1. ALMACENAMIENTO (implementación del "implementor" del Bridge)
     ====================================================================== */

  /**
   * AlmacenLocal: implementación concreta sobre localStorage.
   * Interfaz genérica: guardar / obtener / eliminar.
   * Mañana podría reemplazarse por AlmacenAPI (fetch a un backend) sin
   * cambiar los servicios que la consumen.
   */
  class AlmacenLocal {
    constructor(prefijo) {
      this.prefijo = prefijo || 'sivsacha_';
    }

    /** Guarda cualquier dato serializable. Devuelve true si tuvo éxito. */
    guardar(clave, datos) {
      try {
        localStorage.setItem(this.prefijo + clave, JSON.stringify(datos));
        return true;
      } catch (error) {
        console.error('[AlmacenLocal] No se pudo guardar:', clave, error);
        return false;
      }
    }

    /** Recupera un dato o devuelve `porDefecto` si no existe / está corrupto. */
    obtener(clave, porDefecto) {
      const valorPorDefecto = porDefecto === undefined ? null : porDefecto;
      try {
        const bruto = localStorage.getItem(this.prefijo + clave);
        if (bruto === null) return valorPorDefecto;
        return JSON.parse(bruto);
      } catch (error) {
        console.warn('[AlmacenLocal] Dato corrupto, se usa el valor por defecto:', clave);
        return valorPorDefecto;
      }
    }

    eliminar(clave) {
      localStorage.removeItem(this.prefijo + clave);
    }
  }

  /* ========================================================================
     2. AUTENTICACIÓN
     ====================================================================== */

  class AuthService {
    constructor(almacen) {
      this.almacen = almacen;
      this.CLAVE_USUARIOS = 'usuarios';
      this.CLAVE_SESION = 'sesion';
    }

    /**
     * Registra un usuario nuevo.
     * NOTA ACADÉMICA: en producción la contraseña jamás se guarda en texto
     * plano; debería hashearse en el backend (bcrypt/argon2).
     */
    registrarse(datos) {
      const nombres = String((datos && datos.nombres) || '').trim();
      const apellidos = String((datos && datos.apellidos) || '').trim();
      const correo = String((datos && datos.correo) || '').trim().toLowerCase();
      const contrasena = String((datos && datos.contrasena) || '');
      const errores = [];

      if (nombres.length < 2) {
        errores.push({ campo: 'nombres', mensaje: 'Ingresa tus nombres (mínimo 2 caracteres).' });
      }
      if (apellidos.length < 2) {
        errores.push({ campo: 'apellidos', mensaje: 'Ingresa tus apellidos (mínimo 2 caracteres).' });
      }
      if (!this._correoValido(correo)) {
        errores.push({ campo: 'correo', mensaje: 'Ingresa un correo electrónico válido.' });
      }
      if (contrasena.length < 6) {
        errores.push({ campo: 'contrasena', mensaje: 'La contraseña debe tener al menos 6 caracteres.' });
      }

      if (errores.length) {
        return { ok: false, mensaje: errores[0].mensaje, errores };
      }

      const usuarios = this._usuarios();
      if (usuarios.some((usuario) => usuario.correo === correo)) {
        return {
          ok: false,
          mensaje: 'Ya existe una cuenta registrada con ese correo.',
          errores: [{ campo: 'correo', mensaje: 'Este correo ya está registrado.' }]
        };
      }

      const usuario = {
        id: 'usr_' + Date.now().toString(36) + Math.random().toString(36).slice(2, 6),
        nombres,
        apellidos,
        correo,
        contrasena,
        creadoEn: new Date().toISOString()
      };

      usuarios.push(usuario);
      this.almacen.guardar(this.CLAVE_USUARIOS, usuarios);
      this.almacen.guardar(this.CLAVE_SESION, usuario.id);

      return {
        ok: true,
        mensaje: '¡Bienvenido(a), ' + nombres + '! Tu cuenta fue creada.',
        usuario: this._publico(usuario)
      };
    }

    /** Inicia sesión validando correo y contraseña contra localStorage. */
    iniciarSesion(correoIngresado, contrasenaIngresada) {
      const correo = String(correoIngresado || '').trim().toLowerCase();
      const contrasena = String(contrasenaIngresada || '');

      if (!correo || !contrasena) {
        return {
          ok: false,
          mensaje: 'Completa tu correo y contraseña.',
          errores: [
            { campo: !correo ? 'correo' : 'contrasena', mensaje: 'Este campo es obligatorio.' }
          ]
        };
      }

      const usuario = this._usuarios().find(
        (item) => item.correo === correo && item.contrasena === contrasena
      );

      if (!usuario) {
        return {
          ok: false,
          mensaje: 'Correo o contraseña incorrectos.',
          errores: []
        };
      }

      this.almacen.guardar(this.CLAVE_SESION, usuario.id);
      return {
        ok: true,
        mensaje: '¡Hola de nuevo, ' + usuario.nombres + '!',
        usuario: this._publico(usuario)
      };
    }

    cerrarSesion() {
      this.almacen.eliminar(this.CLAVE_SESION);
    }

    /** Devuelve el usuario de la sesión activa (sin contraseña) o null. */
    sesionActual() {
      const id = this.almacen.obtener(this.CLAVE_SESION, null);
      if (!id) return null;

      const usuario = this._usuarios().find((item) => item.id === id);
      if (!usuario) {
        this.almacen.eliminar(this.CLAVE_SESION);
        return null;
      }
      return this._publico(usuario);
    }

    _usuarios() {
      const guardados = this.almacen.obtener(this.CLAVE_USUARIOS, []);
      return Array.isArray(guardados) ? guardados : [];
    }

    _publico(usuario) {
      return {
        id: usuario.id,
        nombres: usuario.nombres,
        apellidos: usuario.apellidos,
        correo: usuario.correo,
        nombreCompleto: (usuario.nombres + ' ' + usuario.apellidos).trim()
      };
    }

    _correoValido(correo) {
      return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(correo);
    }
  }

  /* ========================================================================
     3. PRODUCTOS
     ====================================================================== */

  class ProductService {
    constructor(catalogo, almacen) {
      this.catalogo = Array.isArray(catalogo) ? catalogo : [];
      this.almacen = almacen;
      this.CLAVE_STOCK = 'stock';
    }

    /** Catálogo completo con el stock actualizado (según ventas guardadas). */
    todos() {
      return this.catalogo.map((producto) => this._conStock(producto));
    }

    /** Búsqueda en tiempo real por nombre o categoría (REQ001). */
    buscar(texto) {
      const termino = this._normalizar(texto);
      const productos = this.todos();
      if (!termino) return productos;

      return productos.filter((producto) => {
        const campos = [producto.nombre, producto.categoria];
        return campos.some((campo) => this._normalizar(campo).includes(termino));
      });
    }

    obtenerPorId(id) {
      const producto = this.catalogo.find((item) => item.id === id);
      return producto ? this._conStock(producto) : null;
    }

    categorias() {
      const unicas = [];
      this.catalogo.forEach((producto) => {
        if (!unicas.includes(producto.categoria)) unicas.push(producto.categoria);
      });
      return unicas;
    }

    relacionados(id, limite) {
      const maximo = limite || 3;
      const base = this.obtenerPorId(id);
      if (!base) return [];

      const mismaCategoria = this.todos().filter(
        (producto) => producto.id !== id && producto.categoria === base.categoria
      );
      const otros = this.todos().filter(
        (producto) => producto.id !== id && producto.categoria !== base.categoria
      );
      return mismaCategoria.concat(otros).slice(0, maximo);
    }

    /** Stock disponible = stock base del catálogo menos unidades ya vendidas. */
    stockDisponible(id) {
      const producto = this.catalogo.find((item) => item.id === id);
      if (!producto) return 0;
      const ventas = this._ventas();
      return Math.max(0, Number(producto.stock) - Number(ventas[id] || 0));
    }

    /** Descuenta stock cuando se confirma un pedido (persistido en localStorage). */
    descontarStock(id, cantidad) {
      const producto = this.catalogo.find((item) => item.id === id);
      if (!producto) return;

      const ventas = this._ventas();
      ventas[id] = Number(ventas[id] || 0) + Number(cantidad || 0);
      this.almacen.guardar(this.CLAVE_STOCK, ventas);
    }

    _conStock(producto) {
      return Object.assign({}, producto, { stock: this.stockDisponible(producto.id) });
    }

    _ventas() {
      const ventas = this.almacen.obtener(this.CLAVE_STOCK, {});
      return ventas && typeof ventas === 'object' ? ventas : {};
    }

    _normalizar(valor) {
      return String(valor || '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
        .trim();
    }
  }

  /* ========================================================================
     4. PEDIDOS Y CARRITO
     ====================================================================== */

  class OrderService {
    constructor(almacen, productService, config) {
      this.almacen = almacen;
      this.productService = productService;
      this.config = config;
      this.CLAVE_CARRITO = 'carrito';
      this.CLAVE_PEDIDOS = 'pedidos';
      this.METODOS_PAGO = ['transferencia', 'contra-entrega', 'tarjeta'];
    }

    /** Carrito enriquecido con los datos actuales de cada producto. */
    obtenerCarrito() {
      const guardado = this.almacen.obtener(this.CLAVE_CARRITO, []);
      const lista = Array.isArray(guardado) ? guardado : [];
      const items = [];
      let huboCambios = false;

      lista.forEach((item) => {
        const producto = this.productService.obtenerPorId(item.productoId);
        if (!producto || producto.stock <= 0) {
          huboCambios = true;
          return;
        }

        const cantidad = Math.max(0, Math.min(Number(item.cantidad) || 0, producto.stock));
        if (cantidad <= 0) {
          huboCambios = true;
          return;
        }
        if (cantidad !== item.cantidad) huboCambios = true;

        items.push({ productoId: producto.id, cantidad, producto });
      });

      if (huboCambios) this._guardarCarrito(items);
      return items;
    }

    /**
     * Añade unidades al carrito validando que no se supere el stock.
     * La vista nunca escribe el carrito: solo llama a este método.
     */
    agregar(productoId, cantidadDeseada) {
      const cantidad = Math.floor(Number(cantidadDeseada));
      if (!Number.isFinite(cantidad) || cantidad < 1) {
        return { ok: false, mensaje: 'Selecciona una cantidad válida.' };
      }

      const producto = this.productService.obtenerPorId(productoId);
      if (!producto) {
        return { ok: false, mensaje: 'El producto ya no está disponible.' };
      }
      if (producto.stock <= 0) {
        return { ok: false, mensaje: 'Este producto está agotado por el momento.' };
      }

      const items = this.obtenerCarrito();
      const existente = items.find((item) => item.productoId === productoId);
      const cantidadTotal = (existente ? existente.cantidad : 0) + cantidad;

      if (cantidadTotal > producto.stock) {
        return {
          ok: false,
          mensaje: 'Solo quedan ' + producto.stock + ' unidades de ' + producto.nombre + '.'
        };
      }

      if (existente) {
        existente.cantidad = cantidadTotal;
      } else {
        items.push({ productoId: productoId, cantidad: cantidad, producto: producto });
      }

      this._guardarCarrito(items);
      return {
        ok: true,
        mensaje: producto.nombre + ' se agregó al carrito.',
        cantidad: cantidad
      };
    }

    actualizarCantidad(productoId, nuevaCantidad) {
      const cantidad = Math.floor(Number(nuevaCantidad));

      if (!Number.isFinite(cantidad) || cantidad < 0) {
        return { ok: false, mensaje: 'La cantidad no es válida.' };
      }
      if (cantidad === 0) return this.eliminar(productoId);

      const producto = this.productService.obtenerPorId(productoId);
      if (!producto) return { ok: false, mensaje: 'El producto ya no está disponible.' };

      if (cantidad > producto.stock) {
        return {
          ok: false,
          mensaje: 'Solo quedan ' + producto.stock + ' unidades disponibles.'
        };
      }

      const items = this.obtenerCarrito();
      const item = items.find((elemento) => elemento.productoId === productoId);
      if (!item) return { ok: false, mensaje: 'El producto no está en el carrito.' };

      item.cantidad = cantidad;
      this._guardarCarrito(items);
      return { ok: true, mensaje: 'Carrito actualizado.' };
    }

    eliminar(productoId) {
      const items = this.obtenerCarrito().filter((item) => item.productoId !== productoId);
      this._guardarCarrito(items);
      return { ok: true, mensaje: 'Producto eliminado del carrito.' };
    }

    vaciar() {
      this.almacen.guardar(this.CLAVE_CARRITO, []);
    }

    /** Calcula subtotal, IVA (15%) y total del carrito actual. */
    calcularTotales(itemsRecibidos) {
      const items = Array.isArray(itemsRecibidos) ? itemsRecibidos : this.obtenerCarrito();
      let subtotal = 0;
      let cantidad = 0;

      items.forEach((item) => {
        const precio = Number(item.producto.precio) || 0;
        const unidades = Number(item.cantidad) || 0;
        subtotal += precio * unidades;
        cantidad += unidades;
      });

      subtotal = this._redondear(subtotal);
      const iva = this._redondear(subtotal * Number(this.config.iva || 0));

      return {
        items: items,
        cantidad: cantidad,
        subtotal: subtotal,
        iva: iva,
        total: this._redondear(subtotal + iva)
      };
    }

    /** Valida los datos obligatorios del comprador. */
    validarCliente(datos) {
      const d = datos || {};
      const errores = [];
      const texto = (valor) => String(valor || '').trim();

      if (texto(d.nombres).length < 2) {
        errores.push({ campo: 'nombres', mensaje: 'Ingresa tus nombres completos.' });
      }
      if (texto(d.apellidos).length < 2) {
        errores.push({ campo: 'apellidos', mensaje: 'Ingresa tus apellidos completos.' });
      }
      if (!/^\d{10}$/.test(texto(d.cedula))) {
        errores.push({ campo: 'cedula', mensaje: 'La cédula debe tener exactamente 10 dígitos.' });
      }
      if (!/^09\d{8}$/.test(texto(d.celular))) {
        errores.push({
          campo: 'celular',
          mensaje: 'Ingresa un celular de 10 dígitos que comience con 09.'
        });
      }
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(texto(d.correo))) {
        errores.push({ campo: 'correo', mensaje: 'Ingresa un correo electrónico válido.' });
      }
      if (texto(d.ciudad).length < 2) {
        errores.push({ campo: 'ciudad', mensaje: 'Indica la ciudad de entrega.' });
      }
      if (texto(d.direccion).length < 8) {
        errores.push({ campo: 'direccion', mensaje: 'Ingresa una dirección de entrega completa.' });
      }
      if (texto(d.referencias).length < 5) {
        errores.push({
          campo: 'referencias',
          mensaje: 'Agrega una referencia que ayude a ubicar tu domicilio.'
        });
      }
      if (!this.METODOS_PAGO.includes(texto(d.metodoPago))) {
        errores.push({ campo: 'metodoPago', mensaje: 'Selecciona un método de pago.' });
      }

      return errores;
    }

    /**
     * Confirma el pedido: valida datos y stock, guarda en localStorage,
     * descuenta stock y vacía el carrito.
     */
    crearPedido(datosCliente, usuario) {
      if (!usuario) {
        return {
          ok: false,
          mensaje: 'Debes iniciar sesión para confirmar tu pedido.',
          errores: []
        };
      }

      const errores = this.validarCliente(datosCliente);
      if (errores.length) {
        return { ok: false, mensaje: errores[0].mensaje, errores: errores };
      }

      const items = this.obtenerCarrito();
      if (!items.length) {
        return { ok: false, mensaje: 'Tu carrito está vacío.', errores: [] };
      }

      for (const item of items) {
        if (item.cantidad > item.producto.stock) {
          return {
            ok: false,
            mensaje: 'El stock de ' + item.producto.nombre + ' cambió. Actualiza tu carrito.',
            errores: []
          };
        }
      }

      const totales = this.calcularTotales(items);
      const ahora = new Date();
      const pedidos = this._pedidos();
      const anio = ahora.getFullYear();
      let secuencia = pedidos.filter((p) => String(p.numero).indexOf('-') !== -1).length + 1;
      let numero = 'SS-' + anio + '-' + String(secuencia).padStart(4, '0');

      while (pedidos.some((pedido) => pedido.numero === numero)) {
        secuencia += 1;
        numero = 'SS-' + anio + '-' + String(secuencia).padStart(4, '0');
      }

      const cliente = {
        nombres: String(datosCliente.nombres || '').trim(),
        apellidos: String(datosCliente.apellidos || '').trim(),
        cedula: String(datosCliente.cedula || '').trim(),
        celular: String(datosCliente.celular || '').trim(),
        correo: String(datosCliente.correo || '').trim().toLowerCase(),
        ciudad: String(datosCliente.ciudad || '').trim(),
        direccion: String(datosCliente.direccion || '').trim(),
        referencias: String(datosCliente.referencias || '').trim()
      };

      const pedido = {
        id: 'ped_' + ahora.getTime().toString(36),
        numero: numero,
        usuarioId: usuario.id,
        cliente: cliente,
        items: items.map((item) => ({
          productoId: item.producto.id,
          nombre: item.producto.nombre,
          categoria: item.producto.categoria,
          precio: Number(item.producto.precio),
          cantidad: item.cantidad,
          subtotal: this._redondear(item.producto.precio * item.cantidad)
        })),
        subtotal: totales.subtotal,
        iva: totales.iva,
        total: totales.total,
        metodoPago: String(datosCliente.metodoPago || '').trim(),
        estado: 'Registrado',
        fecha: ahora.toISOString()
      };

      pedidos.push(pedido);
      this.almacen.guardar(this.CLAVE_PEDIDOS, pedidos);

      items.forEach((item) => {
        this.productService.descontarStock(item.productoId, item.cantidad);
      });
      this.vaciar();

      return { ok: true, mensaje: 'Pedido registrado correctamente.', pedido: pedido };
    }

    /** Historial del cliente, ordenado del más reciente al más antiguo. */
    pedidosDeUsuario(usuarioId) {
      return this._pedidos()
        .filter((pedido) => pedido.usuarioId === usuarioId)
        .sort((a, b) => new Date(b.fecha) - new Date(a.fecha));
    }

    obtenerPedidoDeUsuario(numero, usuarioId) {
      return this._pedidos().find(
        (pedido) => pedido.numero === numero && pedido.usuarioId === usuarioId
      ) || null;
    }

    _pedidos() {
      const guardados = this.almacen.obtener(this.CLAVE_PEDIDOS, []);
      return Array.isArray(guardados) ? guardados : [];
    }

    _guardarCarrito(items) {
      const simple = items.map((item) => ({
        productoId: item.productoId,
        cantidad: item.cantidad
      }));
      this.almacen.guardar(this.CLAVE_CARRITO, simple);
    }

    _redondear(valor) {
      return Math.round((Number(valor) + Number.EPSILON) * 100) / 100;
    }
  }

  /* ========================================================================
     5. CONTACTO (Bridge)
     ====================================================================== */

  /** Implementación concreta del canal WhatsApp. */
  class CanalWhatsApp {
    constructor(numero, mensajeBase) {
      this.numero = String(numero || '').replace(/\D/g, '');
      this.mensajeBase = mensajeBase || 'Hola, deseo información sobre productos SIV-SACHA';
    }

    urlMensaje(texto) {
      const mensaje = String(texto || '').trim() || this.mensajeBase;
      return 'https://wa.me/' + this.numero + '?text=' + encodeURIComponent(mensaje);
    }

    enviarMensaje(texto) {
      const url = this.urlMensaje(texto);
      const ventana = window.open(url, '_blank', 'noopener');
      return { ok: true, canal: 'whatsapp', url: url, bloqueado: !ventana };
    }
  }

  /** Canal alternativo de ejemplo: útil para probar el desacoplamiento. */
  class CanalConsola {
    enviarMensaje(texto) {
      console.info('[CanalConsola] Mensaje enviado:', texto);
      return { ok: true, canal: 'consola', url: null, bloqueado: false };
    }
  }

  /**
   * ContactService: la vista solo llama a `enviarMensaje(texto)` o a los
   * métodos de negocio. El canal (WhatsApp, correo, consola) se inyecta.
   */
  class ContactService {
    constructor(canal) {
      this.canal = canal;
    }

    enviarMensaje(texto) {
      return this.canal.enviarMensaje(texto);
    }

    /** Devuelve una URL directa si el canal la soporta (para usar en enlaces). */
    enlace(texto) {
      return typeof this.canal.urlMensaje === 'function' ? this.canal.urlMensaje(texto) : '#';
    }

    mensajeProducto(producto) {
      return 'Hola, deseo información sobre ' + producto.nombre +
        ' (' + producto.categoria + ') de SIV-SACHA. Precio: $' +
        Number(producto.precio).toFixed(2) + '.';
    }

    consultarProducto(producto) {
      return this.enviarMensaje(this.mensajeProducto(producto));
    }

    consultarGeneral() {
      return this.enviarMensaje('Hola, deseo información sobre productos SIV-SACHA.');
    }

    /** Envía el detalle completo de un pedido por el canal configurado. */
    enviarPedido(pedido) {
      const lineas = pedido.items.map((item) => {
        return '• ' + item.cantidad + ' × ' + item.nombre + ' — $' +
          (Number(item.precio) * item.cantidad).toFixed(2);
      });

      const mensaje = [
        'Hola, soy ' + pedido.cliente.nombres + ' ' + pedido.cliente.apellidos + '.',
        'Registré el pedido ' + pedido.numero + ' en SIV-SACHA:',
        '',
        lineas.join('\n'),
        '',
        'Subtotal: $' + Number(pedido.subtotal).toFixed(2),
        'IVA (15%): $' + Number(pedido.iva).toFixed(2),
        'Total: $' + Number(pedido.total).toFixed(2),
        '',
        'Entrega: ' + pedido.cliente.direccion + ', ' + pedido.cliente.ciudad,
        'Referencias: ' + pedido.cliente.referencias,
        'Cédula: ' + pedido.cliente.cedula + ' · Celular: ' + pedido.cliente.celular
      ].join('\n');

      return this.enviarMensaje(mensaje);
    }
  }

  /* ========================================================================
     6. COMPOSICIÓN E INYECCIÓN DE DEPENDENCIAS
     ====================================================================== */

  const almacen = new AlmacenLocal('sivsacha_');
  const authService = new AuthService(almacen);
  const productService = new ProductService(
    typeof CATALOGO !== 'undefined' ? CATALOGO : [],
    almacen
  );
  const orderService = new OrderService(almacen, productService, CONFIG);
  const contactService = new ContactService(
    new CanalWhatsApp(CONFIG.whatsapp.numero, CONFIG.whatsapp.mensajeBase)
  );

  global.SIV = {
    almacen: almacen,
    authService: authService,
    productService: productService,
    orderService: orderService,
    contactService: contactService,
    config: CONFIG,
    // Clases expuestas para estudio y para futuras implementaciones/patrones.
    clases: {
      AlmacenLocal: AlmacenLocal,
      AuthService: AuthService,
      ProductService: ProductService,
      OrderService: OrderService,
      ContactService: ContactService,
      CanalWhatsApp: CanalWhatsApp,
      CanalConsola: CanalConsola
    }
  };
})(window);
