# Análisis y aplicación de Iterator y Mediator (Moderator) en el CRUD

> Nota de nomenclatura: el enunciado llama **“Moderator”** a este patrón. En el catálogo GoF el nombre canónico es **Mediator (Mediador)**. En el código se usan `MediadorCrud`, `MediadorVentana` y el paquete `presentacion.mediador`; conceptualmente es el mismo patrón: un objeto que centraliza la comunicación entre colegas.

---

## 1. Punto de partida

El CRUD ya tenía MVC + Proxy + Flyweight + Bridge, pero la vista hacía demasiado:

- `VentanaPrincipal` leía los campos, llamaba al control, mostraba diálogos, refrescaba la tabla, actualizaba Flyweight y bitácora, y cambiaba el rol.
- La tabla y los reportes recorrían `List<Estudiante>` con `for-each` o `.stream()`, exponiendo la estructura interna del repositorio.
- Formulario, tabla y paneles estaban acoplados a través de la ventana: cualquier cambio exigía modificar la ventana.

Los dos patrones comportamentales resuelven exactamente esos dos problemas.

---

## 2. Patrón Iterator

### 2.1 Intención
Recorrer los estudiantes de forma secuencial **sin exponer** si están en una `List`, en un arreglo o en una base de datos, y sin duplicar el algoritmo de recorrido en cada vista.

### 2.2 Participantes implementados

| Rol GoF | Clase / interfaz | Responsabilidad |
|---|---|---|
| Iterator | `logica.iterador.IteradorEstudiante` | `tieneSiguiente()`, `siguiente()`, `reiniciar()` |
| ConcreteIterator | `IteradorListaEstudiantes` | Recorrido con cursor + look-ahead y filtro opcional |
| ConcreteIterator | `IteradorTodos`, `IteradorAprobados`, `IteradorPorCarrera`, `IteradorBusqueda` | Criterios concretos de recorrido |
| Aggregate | `logica.iterador.AgregadoEstudiantes` | Fábrica de iteradores |
| ConcreteAggregate | `CatalogoEstudiantes` | Crea iteradores a partir de la fuente actual del repositorio |
| Client | `ControlEstudiante`, `TablaEstudiantes`, `ReporteEstudiantes`, `PanelReporte`, `PanelFlyweight`, consola | Consume `tieneSiguiente()/siguiente()` |

### 2.3 Flujo
1. La vista pide un iterador: `control.iteradorAprobados()`.
2. `ControlEstudiante` delega en `CatalogoEstudiantes`, que consulta el repositorio en ese momento y crea un **snapshot**.
3. El cliente recorre:
   ```java
   while (iterador.tieneSiguiente()) {
       Estudiante e = iterador.siguiente();
       // pintar fila, generar reporte, etc.
   }
   ```
4. Si el repositorio cambia durante el recorrido, el snapshot evita `ConcurrentModificationException` y resultados incoherentes.
5. `reiniciar()` permite volver a recorrer el mismo conjunto.

### 2.4 Decisiones de diseño
- **Snapshot**: el iterador copia la lista recibida. El recorrido es estable aunque se registre o elimine un estudiante mientras se pinta.
- **Look-ahead**: `tieneSiguiente()` busca el próximo elemento que cumpla el filtro y lo deja preparado. Así el filtrado no rompe el contrato `hasNext/next`.
- **Filtro como interfaz funcional**: `FiltroEstudiante` permite crear criterios sin tocar el algoritmo de recorrido.
- **Compatibilidad**: `ControlEstudiante.listarTodos()` y `ReporteEstudiantes.generar(List)` se conservan para no romper código previo, pero la ruta nueva usa iteradores.

### 2.5 Dónde se ve en ejecución
- La tabla tiene filtros **Todos / Aprobados / No aprobados**, **Carrera** y **Buscar**. El mediador elige el iterador concreto.
- La búsqueda es reactiva (filtra mientras se escribe) y busca en ID, nombres, apellidos, email, resultado, promedio, edad, código/nombre/facultad de la carrera. El resultado académico se compara por prefijo para que “Aprobado” no confunda con “No aprobado”.
- Los reportes Bridge reciben un `IteradorEstudiante`, no una `List`.
- La consola (opción 8) recorre explícitamente con `tieneSiguiente()/siguiente()` y demuestra `reiniciar()`.

---

## 3. Patrón Mediator (Moderator)

### 3.1 Intención
Definir un objeto que encapsule cómo interactúan un conjunto de objetos, evitando que se referencien entre sí directamente y centralizando las reglas de coordinación.

### 3.2 Participantes implementados

| Rol GoF | Clase / interfaz | Responsabilidad |
|---|---|---|
| Mediator | `presentacion.mediador.MediadorCrud` | `notificar(origen, evento, datos)` |
| ConcreteMediator | `MediadorVentana` | Ejecuta el CRUD y coordina a todos los colegas |
| Colleague | `presentacion.mediador.ComponenteCrud` | Contrato para publicar eventos |
| ConcreteColleague | `FormularioEstudiantes` | Captura datos y emite `REGISTRAR`, `ACTUALIZAR`, `ELIMINAR`, `LIMPIAR` |
| ConcreteColleague | `TablaEstudiantes` | Emite `SELECCIONAR` y `FILTRAR`; recibe un iterador para pintarse |
| Receiver / UI | `PanelBitacora`, `PanelFlyweight`, `EstadoVista` | Se refrescan o muestran estado cuando el mediador lo decide |

### 3.3 Flujo de una operación
```
Usuario → FormularioEstudiantes
            │  enviar(REGISTRAR)
            ▼
        MediadorVentana ──► ControlEstudiante ──► Proxy ──► Repositorio
            │                     (valida, autoriza, guarda)
            │
            ├──► EstadoVista.mostrarEstado(...)
            ├──► FormularioEstudiantes.limpiar()
            ├──► TablaEstudiantes.mostrar(control.iteradorTodos())
            ├──► PanelFlyweight.actualizar()
            └──► PanelBitacora.refrescar()
```

### 3.4 Qué se eliminó
- El formulario ya no conoce `ControlEstudiante`, ni la tabla, ni los paneles.
- La tabla ya no conoce el formulario; solo publica el `Estudiante` seleccionado.
- `VentanaPrincipal` ya no ejecuta el CRUD ni refresca componentes: solo construye la UI e implementa `EstadoVista`.
- El único punto que conoce a todos es `MediadorVentana`, que es precisamente el costo/beneficio del patrón: se concentra la coordinación para eliminar el acoplamiento en N direcciones.

### 3.5 Interacción con los otros patrones
- **Iterator + Mediator**: el mediador decide *qué* iterador usar; la tabla solo lo consume.
- **Proxy**: cada creación de iterador consulta el repositorio y el Proxy registra el `LISTAR` en la bitácora.
- **Flyweight**: el mediador actualiza el panel que muestra el pool compartido de carreras.
- **Bridge**: los reportes siguen combinando tipo de reporte × formato, ahora alimentados por un iterador.

---

## 4. Archivos principales

### Nuevos
```
src/logica/iterador/
  AgregadoEstudiantes.java
  CatalogoEstudiantes.java
  FiltroEstudiante.java
  IteradorEstudiante.java
  IteradorListaEstudiantes.java
  IteradorTodos.java
  IteradorAprobados.java
  IteradorPorCarrera.java
  IteradorBusqueda.java

src/presentacion/mediador/
  ComponenteCrud.java
  DatosFormulario.java
  EstadoVista.java
  EventoCrud.java
  FormularioEstudiantes.java
  MediadorCrud.java
  MediadorVentana.java
  TablaEstudiantes.java
```

### Modificados
```
src/modelo/Estudiante.java              (esAprobado())
src/logica/ControlEstudiante.java       (fábrica y métodos de iteradores)
src/presentacion/reportes/ReporteEstudiantes.java (generar(IteradorEstudiante))
src/presentacion/PanelReporte.java      (reporte con iterador)
src/presentacion/PanelFlyweight.java    (recorrido con iterador)
src/presentacion/VentanaPrincipal.java  (delega al mediador; implementa EstadoVista)
src/presentacion/PruebaCrudEstudiantes.java (consola con iteradores)
ejecutar_gui.bat                        (compila los nuevos paquetes)
```

---

## 5. Verificación realizada

### 5.1 Compilación
```powershell
javac -encoding UTF-8 -cp "lib/flatlaf-3.5.4.jar;src" -d bin -sourcepath src `
  src/modelo/*.java src/datos/*.java src/logica/*.java `
  src/logica/iterador/*.java src/presentacion/reportes/*.java `
  src/presentacion/mediador/*.java src/presentacion/*.java
```
Resultado: **compilación completa OK**.

### 5.2 Prueba automática ejecutada
Se ejecutó una verificación headless (`VerificacionPatrones`) con 4 estudiantes:

| Verificación | Resultado |
|---|---|
| `iteradorTodos()` recorre 4 | OK |
| `iteradorAprobados()` recorre 2 | OK |
| `iteradorNoAprobados()` recorre 2 | OK |
| `iteradorPorCarrera("SOF")` recorre 2 | OK |
| `iteradorBusqueda("maria")` recorre 1 | OK |
| `reiniciar()` vuelve al inicio | OK |
| Reporte Bridge consume el iterador (`total=4`) | OK |
| Mediador carga la tabla con 4 | OK |
| Mediador aplica filtro aprobados (2) | OK |
| Mediador aplica filtro carrera SOF (2) | OK |
| Mediador aplica búsqueda “pedro” (1) | OK |
| Mediador restaura todos (4) | OK |

### 5.3 Verificación manual recomendada en la GUI
1. Ejecutar `ejecutar_gui.bat` e iniciar como **ADMINISTRADOR**.
2. Registrar 3 estudiantes (al menos uno con promedio < 14 y carreras distintas).
3. En la tabla, probar:
   - Filtro **Aprobados** → solo aprobados.
   - Filtro **No aprobados** → solo reprobados.
   - **Carrera = SOF** → solo de esa carrera.
   - **Buscar** por apellido/nombre/ID/resultado/carrera → coincidencias en vivo mientras se escribe.
   - Probar `Aprobado`, `SOF` y `17.00`: la búsqueda cubre resultado, carrera y promedio.
4. Seleccionar una fila → el formulario se carga (evento `SELECCIONAR` pasa por el mediador).
5. Actualizar un estudiante → la tabla, Flyweight y bitácora se refrescan juntas.
6. Eliminar → confirmación y refresco coordinado.
7. Cambiar rol a **CONSULTA** e intentar registrar/eliminar → el Proxy deniega y la bitácora lo registra.
8. Abrir **Reportes (Bridge)** y generar con un filtro → el reporte usa `iteradorTodos()`.
9. Consola: opción **8 [ITERATOR]** → recorrido explícito y prueba de `reiniciar()`.

---

## 6. Criterios de calidad del diseño

- **SRP**: el formulario captura, la tabla pinta, el mediador coordina, el control valida, el Proxy autoriza/registra, el repositorio almacena.
- **OCP**: se pueden agregar nuevos iteradores (p. ej. `IteradorPorEdad`) sin modificar la tabla ni los reportes.
- **Ley de Demeter**: los colegas no encadenan llamadas a otros colegas; hablan con el mediador.
- **Bajo acoplamiento**: `VentanaPrincipal` ya no orquesta el CRUD; los paneles no se conocen entre sí.
- **Alta cohesión**: cada iterador encapsula un criterio; cada colega encapsula su parte de UI.

### Errores que el diseño evita
- Recorrer la lista real mientras se modifica (snapshot).
- Olvidar avanzar el cursor (look-ahead dentro de `tieneSiguiente()`).
- Duplicar filtros en la vista (un iterador concreto por criterio).
- Que un panel llame directamente a otro y se genere una red de dependencias (mediador).
- Que la lógica de negocio quede en el formulario (el mediador delega en `ControlEstudiante`).
