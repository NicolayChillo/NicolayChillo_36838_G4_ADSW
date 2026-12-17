/* ==========================================================================
   SIV-SACHA · Capa de DATOS
   seedData.js
   --------------------------------------------------------------------------
   Datos semilla del prototipo. Se cargan automáticamente la primera vez que
   se abre la aplicación (o cuando cambia la versión del esquema de datos).

   Usuarios de prueba:
     admin@sivsacha.com   / admin123   (rol admin)
     cliente@sivsacha.com / cliente123 (rol cliente)
   ========================================================================== */

(function (global) {
  'use strict';

  /* -----------------------------------------------------------------------
     Generador de imágenes SVG autocontenidas (data URI).
     Permite mostrar "fotografías" de producto sin depender de internet ni
     de archivos externos. Cuando existan fotos reales, basta con reemplazar
     la propiedad imagenUrl de cada producto.
     -------------------------------------------------------------------- */
  function crearImagenProducto(opciones) {
    const {
      tipo = 'frasco',
      acento = '#1E7E34',
      oscuro = '#14532D',
      fondo = '#EAF4E4',
      linea1 = 'SIV-SACHA',
      linea2 = '100% NATURAL'
    } = opciones || {};

    const envases = {
      frasco: `
        <rect x="270" y="96" width="60" height="24" rx="7" fill="${oscuro}"/>
        <rect x="282" y="118" width="36" height="28" rx="6" fill="${oscuro}"/>
        <rect x="232" y="142" width="136" height="210" rx="30" fill="url(#envase)"/>
        <rect x="248" y="162" width="16" height="150" rx="8" fill="#FFFFFF" opacity="0.24"/>
      `,
      gotero: `
        <rect x="278" y="78" width="44" height="30" rx="6" fill="${oscuro}"/>
        <rect x="286" y="106" width="28" height="18" fill="${oscuro}"/>
        <rect x="252" y="122" width="96" height="220" rx="20" fill="url(#envase)"/>
        <rect x="264" y="142" width="12" height="150" rx="6" fill="#FFFFFF" opacity="0.22"/>
      `,
      tarro: `
        <rect x="218" y="154" width="164" height="34" rx="12" fill="${oscuro}"/>
        <rect x="228" y="184" width="144" height="164" rx="24" fill="url(#envase)"/>
        <rect x="242" y="202" width="14" height="120" rx="7" fill="#FFFFFF" opacity="0.20"/>
      `,
      barra: `
        <rect x="196" y="186" width="208" height="132" rx="30" fill="url(#envase)"/>
        <rect x="196" y="186" width="208" height="30" rx="15" fill="#FFFFFF" opacity="0.16"/>
        <rect x="214" y="200" width="172" height="8" rx="4" fill="#FFFFFF" opacity="0.22"/>
      `,
      tubo: `
        <rect x="282" y="88" width="36" height="28" rx="6" fill="${oscuro}"/>
        <path d="M258 118 h84 l-8 214 a20 20 0 0 1 -20 18 h-28 a20 20 0 0 1 -20 -18 Z" fill="url(#envase)"/>
        <rect x="268" y="136" width="10" height="150" rx="5" fill="#FFFFFF" opacity="0.20"/>
      `,
      bomba: `
        <rect x="292" y="84" width="16" height="44" rx="4" fill="${oscuro}"/>
        <rect x="292" y="80" width="54" height="12" rx="5" fill="${oscuro}"/>
        <rect x="286" y="124" width="28" height="20" fill="${oscuro}"/>
        <rect x="246" y="142" width="108" height="210" rx="26" fill="url(#envase)"/>
        <rect x="260" y="162" width="12" height="150" rx="6" fill="#FFFFFF" opacity="0.22"/>
      `
    };

    const etiquetas = {
      frasco: { x: 248, y: 214, w: 104, h: 104 },
      gotero: { x: 260, y: 206, w: 80, h: 104 },
      tarro: { x: 242, y: 210, w: 116, h: 100 },
      barra: { x: 228, y: 210, w: 144, h: 84 },
      tubo: { x: 260, y: 196, w: 80, h: 112 },
      bomba: { x: 256, y: 212, w: 88, h: 100 }
    };

    const caja = etiquetas[tipo] || etiquetas.frasco;
    const centro = caja.x + caja.w / 2;
    const etiqueta = `
      <rect x="${caja.x}" y="${caja.y}" width="${caja.w}" height="${caja.h}" rx="12" fill="#FFFFFF" opacity="0.95"/>
      <text x="${centro}" y="${caja.y + 26}" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="12" font-weight="700" letter-spacing="1.1" fill="${acento}">${linea1}</text>
      <line x1="${caja.x + 16}" y1="${caja.y + 38}" x2="${caja.x + caja.w - 16}" y2="${caja.y + 38}" stroke="${acento}" stroke-width="1.4" opacity="0.35"/>
      <text x="${centro}" y="${caja.y + 56}" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" letter-spacing="0.7" fill="#6B7280">${linea2}</text>
      <text x="${centro}" y="${caja.y + 74}" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="7" letter-spacing="0.9" fill="${acento}" opacity="0.85">SACHA AMAZONIC</text>
    `;

    const svg = `
      <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 600 450" role="img" aria-label="Producto natural SIV-SACHA">
        <defs>
          <linearGradient id="fondo" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" stop-color="${fondo}"/>
            <stop offset="1" stop-color="#FFFFFF"/>
          </linearGradient>
          <linearGradient id="envase" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" stop-color="${acento}"/>
            <stop offset="1" stop-color="${oscuro}"/>
          </linearGradient>
        </defs>
        <rect width="600" height="450" fill="url(#fondo)"/>
        <circle cx="502" cy="86" r="108" fill="#FFFFFF" opacity="0.42"/>
        <circle cx="92" cy="368" r="92" fill="#FFFFFF" opacity="0.34"/>
        <ellipse cx="118" cy="120" rx="54" ry="22" fill="${acento}" opacity="0.13" transform="rotate(-24 118 120)"/>
        <ellipse cx="484" cy="352" rx="62" ry="24" fill="${acento}" opacity="0.11" transform="rotate(20 484 352)"/>
        ${envases[tipo] || envases.frasco}
        ${etiqueta}
      </svg>
    `;

    return 'data:image/svg+xml;charset=UTF-8,' + encodeURIComponent(svg);
  }

  /* -----------------------------------------------------------------------
     Datos semilla
     -------------------------------------------------------------------- */
  const USUARIOS_SEMILLA = [
    {
      id: 'usr-admin',
      nombres: 'Ana',
      apellidos: 'Torres',
      correo: 'admin@sivsacha.com',
      password: 'admin123',
      rol: 'admin',
      creadoEn: '2026-01-15T09:00:00.000Z'
    },
    {
      id: 'usr-cliente',
      nombres: 'Carlos',
      apellidos: 'Mendoza',
      correo: 'cliente@sivsacha.com',
      password: 'cliente123',
      rol: 'cliente',
      creadoEn: '2026-01-15T09:05:00.000Z'
    }
  ];

  const PRODUCTOS_SEMILLA = [
    {
      id: 'prod-sacha-inchi',
      nombre: 'Aceite de Sacha Inchi',
      categoria: 'Aceites',
      precio: 18.90,
      stock: 25,
      ingredientes: ['Sacha inchi prensado en frío', 'Vitamina E natural', 'Aceite de coco orgánico'],
      descripcion: 'Aceite facial y corporal de rápida absorción, rico en omega 3, 6 y 9. Nutre, equilibra y devuelve la elasticidad a la piel.',
      imagenUrl: crearImagenProducto({
        tipo: 'frasco',
        acento: '#B7791F',
        oscuro: '#8A5A12',
        fondo: '#FBF3E4',
        linea1: 'SACHA INCHI',
        linea2: 'ACEITE · 30 ML'
      })
    },
    {
      id: 'prod-sangre-de-drago',
      nombre: 'Crema Facial de Sangre de Drago',
      categoria: 'Cuidado facial',
      precio: 24.50,
      stock: 18,
      ingredientes: ['Resina de sangre de drago', 'Ácido hialurónico', 'Manteca de copoazú'],
      descripcion: 'Crema reparadora que calma rojeces y refuerza la barrera natural de la piel. Textura ligera de acabado mate.',
      imagenUrl: crearImagenProducto({
        tipo: 'tarro',
        acento: '#9B3A2E',
        oscuro: '#74291F',
        fondo: '#FAEDEA',
        linea1: 'SANGRE DE DRAGO',
        linea2: 'CREMA · 50 G'
      })
    },
    {
      id: 'prod-jabon-cacao',
      nombre: 'Jabón Artesanal de Cacao Amazónico',
      categoria: 'Jabones',
      precio: 6.50,
      stock: 40,
      ingredientes: ['Manteca de cacao', 'Aceite de coco', 'Glicerina vegetal'],
      descripcion: 'Jabón de limpieza suave elaborado con manteca de cacao de la Amazonía. Deja la piel limpia, nutrida y con aroma a chocolate.',
      imagenUrl: crearImagenProducto({
        tipo: 'barra',
        acento: '#7B4B2A',
        oscuro: '#5C351B',
        fondo: '#F7EFE6',
        linea1: 'CACAO',
        linea2: 'JABÓN · 100 G'
      })
    },
    {
      id: 'prod-serum-aguaje',
      nombre: 'Sérum de Aguaje',
      categoria: 'Sérums',
      precio: 27.90,
      stock: 15,
      ingredientes: ['Pulpa de aguaje', 'Vitamina C estabilizada', 'Escualano vegetal'],
      descripcion: 'Sérum iluminador con antioxidantes del aguaje que ayuda a unificar el tono y aportar luminosidad natural.',
      imagenUrl: crearImagenProducto({
        tipo: 'gotero',
        acento: '#C05621',
        oscuro: '#944015',
        fondo: '#FBEFE4',
        linea1: 'AGUAJE',
        linea2: 'SÉRUM · 30 ML'
      })
    },
    {
      id: 'prod-balsamo-copoazu',
      nombre: 'Bálsamo de Copoazú',
      categoria: 'Bálsamos',
      precio: 12.75,
      stock: 30,
      ingredientes: ['Manteca de copoazú', 'Cera de abejas', 'Aceite de almendras'],
      descripcion: 'Bálsamo multipropósito para labios y zonas secas. Protege, suaviza y sella la hidratación durante todo el día.',
      imagenUrl: crearImagenProducto({
        tipo: 'tubo',
        acento: '#B0895A',
        oscuro: '#8A653B',
        fondo: '#F8F2E9',
        linea1: 'COPOAZÚ',
        linea2: 'BÁLSAMO · 15 G'
      })
    },
    {
      id: 'prod-shampoo-guayusa',
      nombre: 'Shampoo de Guayusa',
      categoria: 'Cabello',
      precio: 14.90,
      stock: 22,
      ingredientes: ['Extracto de guayusa', 'Saponina de quinoa', 'Aceite de romero'],
      descripcion: 'Shampoo suave sin sulfatos que limpia el cuero cabelludo y fortalece el cabello con cafeína natural de guayusa.',
      imagenUrl: crearImagenProducto({
        tipo: 'bomba',
        acento: '#1E7E34',
        oscuro: '#14532D',
        fondo: '#EAF4E4',
        linea1: 'GUAYUSA',
        linea2: 'SHAMPOO · 250 ML'
      })
    }
  ];

  /* -----------------------------------------------------------------------
     Inicialización del almacenamiento
     -------------------------------------------------------------------- */
  const VERSION_DATOS = 'sprint1-v1';
  const storage = new StorageAdapter('sivsacha_');

  if (storage.obtener('versionDatos') !== VERSION_DATOS) {
    // Primera ejecución o cambio de esquema: se restaura el estado inicial.
    storage.eliminar('usuarios');
    storage.eliminar('productos');
    storage.eliminar('sesion');
    storage.guardar('usuarios', USUARIOS_SEMILLA);
    storage.guardar('productos', PRODUCTOS_SEMILLA);
    storage.guardar('versionDatos', VERSION_DATOS);
  } else {
    // Salvaguarda: si falta un conjunto de datos, se restaura sin tocar el otro.
    if (storage.obtener('usuarios') === null) {
      storage.guardar('usuarios', USUARIOS_SEMILLA);
    }
    if (storage.obtener('productos') === null) {
      storage.guardar('productos', PRODUCTOS_SEMILLA);
    }
  }

  // Instancia compartida de la capa de datos para los servicios de negocio.
  global.storageAdapter = storage;
})(window);
