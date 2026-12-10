# SIV-SACHA · Prototipo web

Prototipo estático del sistema de información y ventas de **Sacha Amazonic Products**, una marca ficticia de cosmética natural amazónica. Está construido únicamente con **HTML5, CSS3 y JavaScript Vanilla**, sin backend, sin base de datos y sin frameworks.

El objetivo es demostrar el flujo completo de una tienda en línea (catálogo, búsqueda, ficha de producto, registro, carrito, checkout e historial) y dejar preparada una **capa de servicios** para incorporar más adelante los patrones de diseño **Proxy** y **Bridge**.

---

## 1. Cómo abrir el prototipo

1. Descarga o clona la carpeta `SIV-SACHA-Prototipo`.
2. Haz doble clic en **`index.html`**.

No necesita instalación, servidor local ni conexión a internet (excepto para visualizar el mapa de Leaflet, que carga sus recursos desde un CDN).

> Navegadores recomendados: Microsoft Edge, Google Chrome o Firefox en versiones recientes.

### Logo de la marca

Coloca el archivo del logo en:

```
assets/logo.png
```

El HTML ya incluye la etiqueta requerida:

```html
<img src="assets/logo.png" alt="SIV-SACHA" class="logo">
```

El proyecto incluye un logo provisional (`assets/logo.png`) que puede reemplazarse por el logo oficial conservando el mismo nombre y formato.

---

## 2. Estructura del proyecto

```
SIV-SACHA-Prototipo/
├── index.html          Catálogo, búsqueda en tiempo real y filtros
├── producto.html       Ficha detallada de un producto (?id=...)
├── checkout.html       Carrito, datos de entrega y confirmación del pedido
├── historial.html      Historial de pedidos y comprobante imprimible
├── nosotros.html       Misión, visión, historia, valores y mapa de tiendas
├── css/
│   └── styles.css      Diseño responsive completo
├── js/
│   ├── data.js         Catálogo, configuración y generador de imágenes SVG
│   ├── services.js     Capa de servicios (Auth, Product, Order, Contact)
│   └── app.js          Lógica de interfaz, modales, carrito y mapa
└── assets/
    └── logo.png        Logo de la marca (provisional, reemplazable)
```

---

## 3. Flujo de uso

1. **Catálogo (`index.html`)**: busca por nombre o categoría mientras escribes, filtra con los chips y ordena por precio o valoración.
2. **Producto (`producto.html?id=...`)**: consulta ingredientes, beneficios, modo de uso y stock; ajusta la cantidad y agrega al carrito.
3. **Cuenta**: regístrate o inicia sesión desde el botón de la barra superior. La sesión se conserva entre páginas.
4. **Carrito**: se abre como panel lateral. Valida que la cantidad no supere el stock y permite sumar, restar o eliminar productos.
5. **Checkout (`checkout.html`)**: completa cédula, celular, correo, ciudad, dirección y referencias; elige el método de pago. El IVA del **15 %** se calcula automáticamente.
6. **Confirmación**: se genera un número de pedido (`SS-AAAA-0001`), se descuenta el stock y se vacía el carrito.
7. **Historial (`historial.html`)**: consulta tus pedidos, abre el comprobante, imprímelo o envíalo por WhatsApp.

> Para confirmar un pedido y ver el historial es necesario iniciar sesión. El checkout muestra un aviso con acceso directo al registro.

---

## 4. Datos y persistencia

Toda la información se guarda en `localStorage` con el prefijo `sivsacha_`:

| Clave                 | Contenido                                                        |
| --------------------- | ---------------------------------------------------------------- |
| `sivsacha_usuarios`   | Usuarios registrados (nombre, correo y contraseña del prototipo). |
| `sivsacha_sesion`     | Id del usuario con sesión activa.                                |
| `sivsacha_carrito`    | Productos y cantidades del carrito.                              |
| `sivsacha_pedidos`    | Pedidos confirmados con sus totales y datos de entrega.          |
| `sivsacha_stock`      | Unidades vendidas por producto (para descontar el stock).        |

### Reiniciar la demostración

Abre la consola del navegador (F12) en cualquier página y ejecuta:

```js
localStorage.clear();
location.reload();
```

Esto elimina usuarios, sesión, carrito, pedidos y ajustes de stock.

---

## 5. Requerimientos cubiertos

| Código | Requerimiento | Dónde se cumple |
| ------ | ------------- | --------------- |
| REQ001 | Búsqueda de productos en tiempo real por nombre o categoría | `index.html` + `app.js` / `ProductService.buscar` |
| REQ002 | Ficha de producto con imagen, precio, stock, ingredientes y beneficios | `producto.html` |
| REQ003 | Registro de usuarios con validación de datos | Modal de cuenta + `AuthService.registrarse` |
| REQ004 | Inicio y cierre de sesión persistente | Modal de cuenta + `AuthService` |
| REQ005 | Carrito con validación de stock y actualización de cantidades | Panel lateral + `OrderService` |
| REQ006 | Checkout con cédula y celular de 10 dígitos, dirección y referencias | `checkout.html` + `OrderService.validarCliente` |
| REQ007 | Cálculo automático del IVA del 15 % | `OrderService.calcularTotales` |
| REQ008 | Historial de pedidos y comprobante imprimible | `historial.html` + `OrderService.pedidosDeUsuario` |
| REQ009 | Misión, visión, historia y valores de la marca | `nosotros.html` |
| REQ010 | Mapa con 2–3 puntos de venta en Ecuador y WhatsApp flotante | `nosotros.html` + Leaflet; botón flotante en todas las páginas |

### Validaciones principales

- **Cédula**: exactamente 10 dígitos (`/^\d{10}$/`).
- **Celular**: 10 dígitos que comienzan con `09` (`/^09\d{8}$/`).
- **Correo**: formato válido.
- **Dirección**: mínimo 8 caracteres; **referencias**: mínimo 5.
- **Contraseña**: mínimo 6 caracteres.
- **Stock**: el carrito nunca permite superar las unidades disponibles.

---

## 6. Arquitectura y preparación de patrones

Las vistas **no** acceden directamente a `localStorage` ni a WhatsApp. Siempre llaman a la capa de servicios expuesta en `window.SIV`:

```js
SIV.authService.registrarse(datos);
SIV.authService.iniciarSesion(correo, contrasena);
SIV.productService.buscar(texto);
SIV.orderService.agregar(productoId, cantidad);
SIV.orderService.crearPedido(datosCliente, usuario);
SIV.contactService.enviarMensaje(texto);
```

### Preparación para Proxy

`app.js` solo consume `ProductService` y `OrderService`. Un Proxy podrá envolver esos objetos para añadir caché, permisos o sincronización con un backend sin modificar las vistas:

```js
const orderServiceConProxy = new Proxy(SIV.orderService, {
  get(objetivo, propiedad) {
    // Aquí podrían registrarse auditorías, caché o control de acceso.
    return objetivo[propiedad];
  }
});
```

### Preparación para Bridge

El almacenamiento y el contacto trabajan contra interfaces genéricas:

- `AlmacenLocal.guardar(clave, datos)` / `obtener` / `eliminar`
- `CanalWhatsApp.enviarMensaje(texto)` / `CanalConsola.enviarMensaje(texto)`

Cambiar de canal o de almacenamiento solo requiere inyectar otra implementación:

```js
// Ejemplo 1: enviar los mensajes a la consola en lugar de WhatsApp.
SIV.contactService.canal = new SIV.clases.CanalConsola();

// Ejemplo 2: en la composición de services.js, sustituir el almacenamiento
// local por uno remoto sin cambiar los servicios ni las vistas:
//   const almacen = new AlmacenAPI('https://api.sivsacha.com');
//   const authService = new AuthService(almacen);
//   const productService = new ProductService(CATALOGO, almacen);
//   const orderService = new OrderService(almacen, productService, CONFIG);
```

Las clases están expuestas en `SIV.clases` para facilitar el estudio y la extensión del prototipo.

---

## 7. Notas académicas

- Las contraseñas se guardan en texto plano **solo con fines demostrativos**. En producción deben hashearse en el backend (bcrypt/argon2).
- Los pagos son simulados: no se procesa ninguna transacción real.
- El mapa usa **Leaflet 1.9.4** desde unpkg y mosaicos de **Esri World Street Map**; necesita internet. Si el CDN no está disponible, se muestra un mensaje alternativo y el listado de tiendas sigue funcionando.
- El botón flotante de WhatsApp enlaza a `https://wa.me/593999999999?text=...` en todas las páginas.
- El proyecto no incluye backend, base de datos ni frameworks, según lo solicitado.

---

© 2026 SIV-SACHA · Sacha Amazonic Products · Prototipo académico.
