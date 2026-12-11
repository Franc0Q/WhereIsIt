# WhereIsIt

**App Android de objetos perdidos y hallados del campus universitario.**

## Descripción

WhereIsIt permite a los estudiantes publicar, buscar y reclamar objetos perdidos o encontrados dentro de la universidad. Cada publicación incluye su categoría, zona del campus y fecha, y la lista se puede filtrar y buscar para ayudar a que cada objeto regrese a su dueño.

## Integrante

- **Francisco José Quirós Alvarado** (proyecto individual)

## Demo en video

[Ver demo de la aplicación]([PEGAR_LINK_DEL_VIDEO_AQUI](https://youtu.be/RMDLrk6I0Tc))

## Tecnologías

- Lenguaje: Kotlin
- IDE: Android Studio
- Interfaz: Views con XML y Material Components
- Base de datos: Room (SQLite) con KSP
- Asincronía: corrutinas y Flow
- Arquitectura: capas `domain`, `data` y `viewmodel`, con un `ViewModel` y un repositorio por interfaz
- Idiomas: inglés (por defecto) y español
- SDK mínimo: 33

## Estado del proyecto

### Funcionalidades completadas

| Requisito del curso | Cómo se cubre en WhereIsIt |
|---|---|
| CRUD | Crear, ver, editar y eliminar publicaciones, todo desde `ItemFormActivity` |
| Base de datos | Las publicaciones se guardan en una base de datos Room y se conservan al cerrar la app |
| Dialog | Confirmación antes de actualizar y antes de eliminar una publicación, y diálogo para pedir el nombre del usuario al iniciar |
| Búsqueda en modo edición | Buscador por título en el formulario: al encontrar una publicación propia, la pantalla pasa a modo edición |
| Lista con filtros | Inicio con búsqueda por texto y filtros por estado, categoría, zona y fecha |
| Mis publicaciones | Lista de las publicaciones del usuario con botones para editar y eliminar |
| Navegación | Botón "Publicar" y barra inferior entre Inicio, Mapa y Mis publicaciones |
| Idiomas | Todos los textos en `strings.xml`, en inglés y español |

### Funcionalidades pendientes

- Mapa con marcadores y selección del lugar en el mapa (por ahora el formulario usa coordenadas por defecto del campus)
- Tomar o elegir una foto con la cámara o la galería
- Pantalla de detalle de la publicación
- Reclamar un objeto (diálogo de reclamo y su almacenamiento)
- Marcar una publicación como entregada
- Mostrar la foto de cada objeto en las listas

## Mockups

Los mockups siguen las guías de Material Design para Android.

### 1. Inicio: lista con filtros

![1792306934950](image/README/1792306934950.png)

### 2. Detalle del objeto

![1792307171252](image/README/1792307171252.png)

### 3. Crear / editar publicación

![1792307155511](image/README/1792307155511.png)

### 4. Mapa con marcadores

![1792309769010](image/README/1792309769010.png)

### 5. Mis publicaciones

![1792307198817](image/README/1792307198817.png)

### 6. Dialog: confirmar eliminación

![1792307224289](image/README/1792307224289.png)

### 7. Dialog: reclamar objeto

![1792307234774](image/README/1792307234774.png)

### 8. Dialog: marcar como entregado

![1792307254137](image/README/1792307254137.png)

### 9. Selector de cámara o galería

![1792307263918](image/README/1792307263918.png)

## Buenas prácticas de UX aplicadas

- Navegación inferior con los tres destinos principales: Inicio, Mapa y Mis publicaciones.
- Botón flotante "Publicar" siempre visible para la acción principal.
- Estados identificados con color y texto (perdido, encontrado, entregado), sin depender solo del color.
- Confirmación mediante dialog en las acciones destructivas.
- Filtros visibles como chips, fáciles de activar con el pulgar.
- Formulario corto con selector "Lo perdí / Lo encontré".

## Posibles mejoras futuras

- Inicio de sesión con correo institucional
- Notificaciones cuando se publique un objeto parecido al que perdiste
- Chat entre quien encontró el objeto y quien lo perdió
- Soporte para varias sedes o universidades

## Flujo de trabajo en el repositorio

- La rama `main` está protegida: no se permiten commits ni push directos.
- Todo avance se entrega mediante Pull Request.
- Cada Pull Request requiere la aprobación de 1 code review (el profesor) antes de hacer merge.
- Los avances se entregan según las asignaciones del profesor.
