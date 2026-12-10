/* ==========================================================================
   SIV-SACHA - Sistema de Información y Ventas
   data.js - Catálogo simulado y configuración general.

   Este archivo reemplaza a una base de datos real durante el prototipo.
   Toda la información de productos vive aquí y las vistas la consumen a
   través de ProductService (ver js/services.js). No se debe modificar el
   catálogo directamente desde el HTML.
   ========================================================================== */

/**
 * Genera una "fotografía" vectorial autocontenida (data URI) para cada
 * producto. Así el prototipo funciona sin conexión y sin imágenes externas.
 * Cuando existan fotos reales, basta con reemplazar la propiedad `imagen`
 * de cada producto por la ruta correspondiente (por ejemplo: assets/foto.jpg).
 */
function crearImagenProducto(opciones) {
  const {
    tipo = 'frasco',
    acento = '#1E7E34',
    oscuro = '#166528',
    fondo = '#EAF4E4',
    linea1 = 'SACHA',
    linea2 = '100% NATURAL'
  } = opciones || {};

  const envases = {
    frasco: `
      <rect x="270" y="178" width="60" height="30" rx="9" fill="${oscuro}"/>
      <rect x="282" y="196" width="36" height="36" rx="8" fill="${oscuro}"/>
      <rect x="272" y="224" width="56" height="18" fill="${acento}"/>
      <rect x="238" y="235" width="124" height="205" rx="30" fill="url(#envase)"/>
      <rect x="252" y="254" width="16" height="150" rx="8" fill="#FFFFFF" opacity="0.22"/>
    `,
    tarro: `
      <rect x="228" y="220" width="144" height="40" rx="14" fill="${oscuro}"/>
      <rect x="238" y="252" width="124" height="166" rx="22" fill="url(#envase)"/>
      <rect x="252" y="272" width="14" height="118" rx="7" fill="#FFFFFF" opacity="0.20"/>
    `,
    tubo: `
      <rect x="274" y="176" width="52" height="32" rx="8" fill="${oscuro}"/>
      <path d="M258 208 h84 l-10 214 a22 22 0 0 1 -22 20 h-20 a22 22 0 0 1 -22 -20 Z" fill="url(#envase)"/>
      <rect x="270" y="228" width="12" height="148" rx="6" fill="#FFFFFF" opacity="0.20"/>
    `,
    barra: `
      <rect x="214" y="298" width="172" height="116" rx="30" fill="url(#envase)"/>
      <rect x="214" y="298" width="172" height="30" rx="15" fill="#FFFFFF" opacity="0.16"/>
      <rect x="252" y="314" width="96" height="8" rx="4" fill="#FFFFFF" opacity="0.25"/>
    `
  };

  const etiqueta = tipo === 'barra'
    ? `<rect x="240" y="324" width="120" height="70" rx="14" fill="#FFFFFF" opacity="0.94"/>
       <text x="300" y="350" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="12" font-weight="700" letter-spacing="1.2" fill="${acento}">${linea1}</text>
       <text x="300" y="371" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#6B7280">${linea2}</text>`
    : `<rect x="228" y="300" width="144" height="104" rx="14" fill="#FFFFFF" opacity="0.95"/>
       <text x="300" y="326" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="12" font-weight="700" letter-spacing="1.2" fill="${acento}">${linea1}</text>
       <line x1="252" y1="338" x2="348" y2="338" stroke="${acento}" stroke-width="1.5" opacity="0.35"/>
       <text x="300" y="358" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#6B7280">${linea2}</text>
       <text x="300" y="384" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="8" letter-spacing="1" fill="${acento}">SACHA AMAZONIC</text>`;

  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 600 600" role="img" aria-label="Producto natural SIV-SACHA">
    <defs>
      <linearGradient id="fondo" x1="0" y1="0" x2="1" y2="1">
        <stop offset="0%" stop-color="${fondo}"/>
        <stop offset="100%" stop-color="#FFFFFF"/>
      </linearGradient>
      <linearGradient id="envase" x1="0" y1="0" x2="1" y2="0">
        <stop offset="0%" stop-color="${acento}"/>
        <stop offset="60%" stop-color="${acento}"/>
        <stop offset="100%" stop-color="${oscuro}"/>
      </linearGradient>
    </defs>
    <rect width="600" height="600" fill="url(#fondo)"/>
    <circle cx="498" cy="106" r="132" fill="${acento}" opacity="0.10"/>
    <circle cx="86" cy="496" r="158" fill="#7CB342" opacity="0.12"/>
    <path d="M58 168c58-52 132-42 164 8-58 44-126 36-164-8z" fill="#7CB342" opacity="0.30"/>
    <path d="M474 452c36-58 104-66 144-26-28 58-98 68-144 26z" fill="${acento}" opacity="0.18"/>
    <ellipse cx="300" cy="470" rx="142" ry="24" fill="#1F2A1F" opacity="0.08"/>
    <g transform="translate(300 300) scale(1.3) translate(-300 -300)">
      ${envases[tipo] || envases.frasco}
      ${etiqueta}
    </g>
  </svg>`;

  return 'data:image/svg+xml;charset=UTF-8,' + encodeURIComponent(svg);
}

/* --------------------------------------------------------------------------
   CATÁLOGO DE PRODUCTOS
   6 cosméticos naturales amazónicos de ejemplo.
   -------------------------------------------------------------------------- */
const CATALOGO = [
  {
    id: 'aceite-facial-sacha-inchi',
    nombre: 'Aceite Facial de Sacha Inchi',
    categoria: 'Cuidado Facial',
    precio: 18.90,
    stock: 24,
    etiqueta: 'Más vendido',
    valoracion: 4.8,
    resenas: 46,
    presentacion: 'Frasco de vidrio con gotero · 30 ml',
    origen: 'Semillas de sacha inchi de Napo y Pastaza, Ecuador',
    descripcionCorta: 'Hidratación ligera y antioxidante para una piel luminosa.',
    descripcion: 'Aceite de rápida absorción, prensado en frío a partir de semillas de sacha inchi cultivadas por familias de la Amazonía ecuatoriana. Nutre, calma y ayuda a devolver la elasticidad natural de la piel sin dejar sensación grasa.',
    ingredientes: [
      'Aceite de sacha inchi (Plukenetia volubilis) prensado en frío',
      'Vitamina E natural',
      'Aceite de coco orgánico',
      'Extracto de hoja de guayusa'
    ],
    beneficios: [
      'Hidratación profunda con acabado no graso',
      'Rico en omega 3, 6 y 9 de origen vegetal',
      'Ayuda a reducir la apariencia de líneas finas',
      'Apto para pieles sensibles y mixtas'
    ],
    modoUso: 'Aplica de 3 a 4 gotas sobre el rostro limpio y ligeramente húmedo. Masajea en círculos ascendentes hasta absorber. Usa por la mañana y por la noche. Para el día, complementa siempre con protector solar.',
    imagen: crearImagenProducto({
      tipo: 'frasco',
      acento: '#1E7E34',
      oscuro: '#145C27',
      fondo: '#EAF4E4',
      linea1: 'SACHA INCHI',
      linea2: 'ACEITE FACIAL · 30 ML'
    })
  },
  {
    id: 'jabon-artesanal-copoazu',
    nombre: 'Jabón Artesanal de Copoazú',
    categoria: 'Jabones',
    precio: 6.50,
    stock: 40,
    etiqueta: 'Hecho a mano',
    valoracion: 4.6,
    resenas: 32,
    presentacion: 'Barra artesanal · 100 g',
    origen: 'Manteca de copoazú de la provincia de Pastaza, Ecuador',
    descripcionCorta: 'Limpieza suave y cremosa con manteca de copoazú.',
    descripcion: 'Jabón elaborado en pequeños lotes con manteca de copoazú, un fruto amazónico conocido por su riqueza en grasas nutritivas. Limpia sin resecar y deja la piel suave con un delicado aroma natural a vainilla amazónica.',
    ingredientes: [
      'Manteca de copoazú (Theobroma grandiflorum)',
      'Aceite de coco orgánico',
      'Glicerina vegetal',
      'Aroma natural de vainilla amazónica'
    ],
    beneficios: [
      'Limpieza suave para cuerpo y manos',
      'Ayuda a mantener la hidratación natural de la piel',
      'Espuma cremosa y biodegradable',
      'Elaborado a mano en pequeños lotes'
    ],
    modoUso: 'Humedece el jabón y masajea sobre la piel húmeda hasta obtener espuma. Enjuaga con abundante agua. Déjalo secar en una jabonera con drenaje para prolongar su duración.',
    imagen: crearImagenProducto({
      tipo: 'barra',
      acento: '#6F9F38',
      oscuro: '#557A29',
      fondo: '#F1F7E8',
      linea1: 'COPOAZÚ',
      linea2: 'JABÓN ARTESANAL'
    })
  },
  {
    id: 'crema-corporal-acai',
    nombre: 'Crema Corporal de Açaí',
    categoria: 'Cuidado Corporal',
    precio: 14.75,
    stock: 18,
    etiqueta: '',
    valoracion: 4.7,
    resenas: 28,
    presentacion: 'Pote de 200 g',
    origen: 'Pulpa de açaí de la Amazonía ecuatoriana',
    descripcionCorta: 'Nutrición intensa y aroma envolvente para todo el cuerpo.',
    descripcion: 'Crema de textura rica pero de rápida absorción, formulada con pulpa de açaí, manteca de karité y aceite de almendra. Aporta antioxidantes naturales y deja la piel visiblemente más suave, nutrida y luminosa.',
    ingredientes: [
      'Pulpa de açaí (Euterpe oleracea)',
      'Manteca de karité',
      'Aceite de almendra dulce',
      'Vitamina E natural'
    ],
    beneficios: [
      'Nutrición intensa para pieles secas',
      'Aporta antioxidantes naturales',
      'Mejora la suavidad y elasticidad',
      'Absorción rápida con aroma suave'
    ],
    modoUso: 'Aplica una cantidad generosa sobre la piel limpia y seca, con movimientos circulares hasta absorber. Ideal después del baño. Reaplica en zonas extra secas como codos y rodillas.',
    imagen: crearImagenProducto({
      tipo: 'tarro',
      acento: '#7B3F61',
      oscuro: '#5E2C49',
      fondo: '#F7EEF3',
      linea1: 'AÇAÍ',
      linea2: 'CREMA CORPORAL · 200 G'
    })
  },
  {
    id: 'balsamo-labial-camu-camu',
    nombre: 'Bálsamo Labial de Camu Camu',
    categoria: 'Labiales',
    precio: 4.90,
    stock: 60,
    etiqueta: 'Favorito',
    valoracion: 4.9,
    resenas: 71,
    presentacion: 'Tubo de 8 g',
    origen: 'Camu camu de la Amazonía peruana y ecuatoriana',
    descripcionCorta: 'Protección y brillo natural con vitamina C amazónica.',
    descripcion: 'Bálsamo nutritivo con aceite de camu camu, uno de los frutos con mayor concentración de vitamina C del mundo. Hidrata, protege y ayuda a reparar labios agrietados con un acabado de brillo natural.',
    ingredientes: [
      'Manteca de cacao',
      'Aceite de camu camu (Myrciaria dubia)',
      'Cera de abeja',
      'Vitamina E natural'
    ],
    beneficios: [
      'Hidrata y protege los labios',
      'Ayuda a reparar labios agrietados',
      'Aporta vitamina C y antioxidantes',
      'Brillo natural, sin sensación pegajosa'
    ],
    modoUso: 'Aplica sobre los labios siempre que los sientas secos. Puedes usarlo solo o como base antes del color. Reaplica durante el día, especialmente después de comer o beber.',
    imagen: crearImagenProducto({
      tipo: 'tubo',
      acento: '#C96A2B',
      oscuro: '#A5531F',
      fondo: '#FCF1E8',
      linea1: 'CAMU CAMU',
      linea2: 'BÁLSAMO LABIAL · 8 G'
    })
  },
  {
    id: 'serum-sangre-de-drago',
    nombre: 'Sérum Reparador de Sangre de Drago',
    categoria: 'Sérums',
    precio: 22.50,
    stock: 12,
    etiqueta: 'Nuevo',
    valoracion: 4.8,
    resenas: 39,
    presentacion: 'Frasco gotero · 30 ml',
    origen: 'Resina de sangre de drago de Napo, Ecuador',
    descripcionCorta: 'Calma, regenera y aporta un efecto luminoso inmediato.',
    descripcion: 'Sérum concentrado con resina de sangre de drago, un árbol amazónico utilizado tradicionalmente por comunidades indígenas para calmar y proteger la piel. Se combina con ácido hialurónico y aloe vera para una hidratación ligera y un acabado luminoso.',
    ingredientes: [
      'Resina de sangre de drago (Croton lechleri)',
      'Ácido hialurónico de bajo peso molecular',
      'Gel de aloe vera',
      'Agua floral de rosas'
    ],
    beneficios: [
      'Calma rojeces e irritaciones leves',
      'Ayuda a la regeneración natural de la piel',
      'Efecto luminoso inmediato',
      'Textura ligera, ideal bajo el maquillaje'
    ],
    modoUso: 'Aplica 2 o 3 gotas sobre el rostro limpio, antes de la crema hidratante. Usa por la mañana y por la noche. Evita el contacto directo con los ojos. Si tienes piel muy sensible, realiza una prueba en el antebrazo.',
    imagen: crearImagenProducto({
      tipo: 'frasco',
      acento: '#8E3B2F',
      oscuro: '#6E2B22',
      fondo: '#F8EEEC',
      linea1: 'SANGRE DE DRAGO',
      linea2: 'SÉRUM REPARADOR · 30 ML'
    })
  },
  {
    id: 'mascarilla-arcilla-aguaje',
    nombre: 'Mascarilla de Arcilla y Aguaje',
    categoria: 'Mascarillas',
    precio: 12.30,
    stock: 30,
    etiqueta: '',
    valoracion: 4.5,
    resenas: 22,
    presentacion: 'Pote de 120 g',
    origen: 'Aguaje de la Amazonía ecuatoriana',
    descripcionCorta: 'Purifica, controla el exceso de grasa e ilumina el rostro.',
    descripcion: 'Mascarilla en polvo que combina arcilla blanca con pulpa deshidratada de aguaje, avena y aceite de jojoba. Purifica los poros, ayuda a controlar el exceso de grasa y deja la piel con una sensación fresca y luminosa.',
    ingredientes: [
      'Arcilla blanca',
      'Pulpa de aguaje (Mauritia flexuosa)',
      'Avena molida',
      'Aceite de jojoba'
    ],
    beneficios: [
      'Purifica y descongestiona los poros',
      'Ayuda a controlar el exceso de grasa',
      'Ilumina y suaviza la piel',
      'Aporta minerales y antioxidantes'
    ],
    modoUso: 'Mezcla 2 cucharadas del polvo con agua tibia hasta formar una pasta. Aplica en rostro y cuello evitando ojos y labios. Deja actuar de 10 a 15 minutos y retira con agua tibia. Usa 1 o 2 veces por semana.',
    imagen: crearImagenProducto({
      tipo: 'tarro',
      acento: '#B07A4A',
      oscuro: '#8B5C34',
      fondo: '#F8F1E9',
      linea1: 'AGUAJE',
      linea2: 'MASCARILLA · 120 G'
    })
  }
];

/* --------------------------------------------------------------------------
   CONFIGURACIÓN GENERAL DEL PROTOTIPO
   -------------------------------------------------------------------------- */
const CONFIG = {
  marca: {
    nombre: 'SIV-SACHA',
    empresa: 'Sacha Amazonic Products',
    descripcion: 'Sistema de Información y Ventas',
    ciudad: 'Quito, Ecuador',
    correo: 'hola@sivsacha.com',
    ruc: '1799999999001'
  },
  moneda: 'USD',
  iva: 0.15,
  envioGratisDesde: 50,
  whatsapp: {
    numero: '593999999999',
    mensajeBase: 'Hola, deseo información sobre productos SIV-SACHA'
  },
  puntosVenta: [
    {
      id: 'quito',
      nombre: 'Sacha Store Quito',
      direccion: 'Av. Amazonas N34-120 y Av. Naciones Unidas',
      ciudad: 'Quito',
      horario: 'Lun a sáb · 09:00 - 19:00',
      telefono: '+593 99 999 9999',
      lat: -0.1807,
      lng: -78.4678
    },
    {
      id: 'guayaquil',
      nombre: 'Sacha Store Guayaquil',
      direccion: 'Av. 9 de Octubre 1234, centro',
      ciudad: 'Guayaquil',
      horario: 'Lun a sáb · 10:00 - 20:00',
      telefono: '+593 99 888 8888',
      lat: -2.1709,
      lng: -79.9224
    },
    {
      id: 'cuenca',
      nombre: 'Sacha Store Cuenca',
      direccion: 'Calle Larga 5-45, centro histórico',
      ciudad: 'Cuenca',
      horario: 'Lun a vie · 09:30 - 18:30',
      telefono: '+593 99 777 7777',
      lat: -2.9001,
      lng: -79.0059
    }
  ]
};
