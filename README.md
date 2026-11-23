# Reserva de espacios - Duoc UC Sede Viña del Mar

App Android para reservar salas, laboratorios y otros espacios de la sede. Está pensada para docentes y administrativos: ven los espacios, revisan el calendario de cada uno, piden una reserva y siguen en qué estado está.

Ahora las reservas se piden por un formulario de Notion, se anotan en Teamup y el resto se coordina por WhatsApp. Con la app la idea es tener todo en un solo lugar.

Proyecto de DSY1105 Desarrollo de Aplicaciones Móviles, sección 007D (Evaluaciones Parciales 2, 3, 4 y 5).

## Integrantes (entrega 2 y 3 )

- Nicolás Olivares
- Exequiel Guzmán
- Víctor Godoy
- Xavier Marín

### Integrante (Última entrega)

- Nicolás Olivares

## Cómo funciona

```
App Android (Kotlin, Compose)  ──Retrofit──►  Microservicio Spring Boot  ──JPA──►  MySQL (db_reservas)
        │                                     puerto 8081, /api/v1
        │
        └──Retrofit──►  API externa Nager.Date (feriados de Chile)
```

- Los datos (usuarios, espacios y reservas) están en el **microservicio** [app-reservas-api](https://github.com/1BAPPMOVILSOLO/app-reservas-api), que los guarda en MySQL. La app los pide con Retrofit y guarda una copia en el teléfono con Room.
- El backend es el que decide: valida los datos, revisa el login y **no deja aprobar dos reservas que se crucen** (responde 409).
- Los **feriados de Chile** vienen de una API externa (Nager.Date) y se marcan en el calendario.

## Qué hace la app

- **Login** solo con correo institucional (`@duoc.cl` o `@profesor.duoc.cl`) y solo para usuarios registrados. Los correos de alumnos (`@duocuc.cl`) no entran. El correo y la contraseña se revisan en el backend: si el usuario no existe dice "Usuario no registrado" y si la contraseña no corresponde, "Contraseña incorrecta".
- Cada campo del login muestra su error con un ícono. "¿Olvidaste tu contraseña?" explica a quién contactar. Mientras espera al backend el botón dice "INGRESANDO..." y no se puede apretar de nuevo.
- La **sesión queda guardada**: si no cerraste sesión, la app parte directo en el inicio.
- **Tres perfiles:** docente, administrativo y administrador. El administrador ve arriba la franja "VISTA ADMINISTRADOR".
- Barra inferior con Inicio, Mis reservas, Espacios, Notificaciones y Menú, con una rayita amarilla bajo la pestaña seleccionada.
- **Inicio:** saludo con el nombre, la foto de perfil (o las iniciales si no tiene) y el rol del usuario, botón a notificaciones, la próxima reserva aprobada con su fecha y los espacios disponibles hoy.
- **Espacios:** lista de salas con buscador y filtro por capacidad. Cada sala abre su **calendario**, con los bloques del día disponibles, pendientes o reservados. Se puede cambiar de día y de mes; los días pasados y los bloques de hoy que ya pasaron no se pueden pedir.
- **Feriados:** en el calendario los feriados salen con el número en rojo, debajo de la fecha dice "Feriado: …" y sus bloques no se pueden reservar. Si la API de feriados no responde, el calendario funciona igual.
- **Solicitar reserva:** al tocar un bloque libre del calendario, se abre con el espacio, la fecha y la hora ya puestos. Se elige la hora de término y el motivo. La reserva se manda al backend, queda Pendiente y aparece en Mis reservas. Si el backend la rechaza (por ejemplo, porque ese horario ya está ocupado), se muestra el motivo y se queda en el formulario.
- **Mis reservas:** separa Pendientes, Aprobadas e Historial. Se puede cancelar una reserva y antes pide confirmar. El día de la reserva aprobada aparece **Registrar ingreso** (queda En uso con la hora) y después **Registrar salida** (queda Finalizada).
- **Notificaciones:** la pestaña muestra las reservas aprobadas o rechazadas. Cuando el docente abre la app y una reserva suya fue aprobada o rechazada, le llega una notificación al teléfono (una vez por reserva). En Android 13 o más, la app pide el permiso de notificaciones al abrirse.
- **Perfil (Menú):** foto de perfil con la **cámara** o desde la **galería** (la foto se achica y se comprime), se guarda en el backend y se ve también en el inicio. Desde el Menú se activa el **modo oscuro**, que queda guardado. Cerrar sesión pide confirmación.
- **Administrador:** su inicio son las solicitudes pendientes, con cuántas hay en lista de espera para el mismo bloque, y botones para aprobar o rechazar. **No deja aprobar dos reservas que se crucen en el mismo espacio y día** (también si una ocupa varios bloques): la app lo avisa y el backend también lo revisa. Puede agregar un **nuevo espacio** con validaciones y foto. La pantalla **Cargar horario** permite elegir un archivo, pero todavía no lo lee (falta procesar el CSV).
- Mientras carga se ve una ruedita. Si no hay conexión con el backend dice "Sin conexión con el servidor" con el botón Reintentar.
- Tema claro y oscuro con los colores del manual de marca de la sede (amarillo Pantone 1235 C y negro). El logo del login y los colores siguen el tema elegido en la app, no el del teléfono.

## Cómo está organizado

Usamos MVVM con repositorios:

- `model/`: `Reserva`, `Espacio` y `Usuario` (también son las tablas de Room) y `Feriado`.
- `data/remote/`: la conexión con Retrofit.
  - `ApiService`: los endpoints del backend.
  - `FeriadosApiService`: el endpoint de la API externa.
  - `RetrofitCliente`: un cliente para cada una (`api` con `http://10.0.2.2:8081/api/v1/` y `feriadosApi` con `https://date.nager.at/api/v3/`).
  - `dto/Dtos.kt`: los DTO, que son la forma del JSON, con `toModel()` y `toDto()`.
- `data/room/`: `AppDatabase` y los DAO de cada tabla (la copia local).
- `data/repository/`: un repository por tabla. Cada uno pide los datos al backend y los copia en Room. `FeriadoRepository` pide los feriados y `SesionRepository` guarda el usuario conectado con SharedPreferences.
- `ui/viewmodel/ReservasViewModel.kt`: las reservas, los espacios y el usuario que inició sesión, con las funciones para agregar, cancelar, aprobar (revisando topes), rechazar y registrar ingreso y salida, y el estado de carga (`CargaUiState` con StateFlow). Recibe los repositories por el constructor.
- `ui/viewmodel/LoginViewModel.kt`: el estado del login con StateFlow, sus validaciones y el login con el backend.
- `ui/viewmodel/CalendarioEspacioViewModel.kt`: los días del mes, el estado de cada bloque y los feriados.
- `ui/viewmodel/`: también los de menú, solicitar reserva y cargar horario.
- `ui/screens/`: las pantallas en Compose.
- `ui/componentes/`: piezas reutilizables:
  - `CampoPassword`: el campo de contraseña.
  - `BarraAdmin`: la franja del administrador.
  - `CuadroFecha`: el cuadrito con el día y el mes.
  - `EstadoCarga`: muestra cargando, error o el contenido.
- `utils/Fechas.kt`: fechas a partir de hoy, bloques horarios, textos como "Hoy" o "Mañana" y `horariosSeCruzan` para los topes.
- `utils/Validaciones.kt`: validaciones del login y del nuevo espacio, separadas de la pantalla.
- `utils/Errores.kt`: convierte los errores de Retrofit en el mensaje que se muestra (el `"ERROR"` que manda el backend, o "Sin conexión con el servidor").
- `utils/Imagenes.kt`: lee las fotos de la galería.
- `navigation/Navigation.kt`: las rutas de la app, algunas con argumentos (espacio, fecha y hora).

## Endpoints del microservicio

Base: `http://localhost:8081/api/v1` (desde el emulador, `http://10.0.2.2:8081/api/v1`). Con el backend arriba, la documentación con Swagger está en `http://localhost:8081/swagger-ui/index.html`.

### Usuarios

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | `/usuarios` | Lista los usuarios (sin contraseña) | 200 |
| GET | `/usuarios/{correo}` | Un usuario | 200, 404 |
| POST | `/usuarios` | Crea un usuario | 201, 400, 409 si el correo ya existe |
| POST | `/usuarios/login` | Revisa correo y contraseña | 200, 404 si no existe, 401 si la contraseña está mal |
| PUT | `/usuarios/{correo}/foto` | Cambia la foto de perfil (Base64) | 200, 404 |

### Espacios

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | `/espacios` | Lista los espacios | 200 |
| GET | `/espacios/{nombre}` | Un espacio | 200, 404 |
| POST | `/espacios` | Crea un espacio | 201, 400, 409 si el nombre ya existe |
| PUT | `/espacios/{nombre}` | Modifica un espacio | 200, 400, 404 |
| DELETE | `/espacios/{nombre}` | Elimina un espacio | 200, 404, 409 si tiene reservas |

### Reservas

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | `/reservas` | Lista las reservas | 200 |
| GET | `/reservas/{id}` | Una reserva | 200, 404 |
| GET | `/reservas/usuario/{correo}` | Las reservas de un usuario | 200, 404 |
| GET | `/reservas/espacio/{nombre}` | Las reservas de un espacio | 200, 404 |
| POST | `/reservas` | Crea una reserva (queda Pendiente) | 201, 400 si la fecha ya pasó o los datos están mal, 409 si el espacio no está disponible o el horario ya está ocupado |
| PUT | `/reservas/{id}` | Cambia la reserva o su estado (aprobar, rechazar, cancelar, ingreso, salida) | 200, 400, 404, 409 si al aprobar se cruza con otra |
| DELETE | `/reservas/{id}` | Elimina la reserva | 200, 404 |

Ejemplo de reserva (`POST /reservas`):

```json
{
  "espacio": "Sala S81",
  "fecha": "24/12/2026",
  "horario": "14:31 - 15:50",
  "motivo": "Ayudantía de inglés",
  "correoUsuario": "nan.bernal@profesor.duoc.cl"
}
```

Los errores llegan como `{"ERROR": "ESE HORARIO YA ESTÁ OCUPADO EN Sala S81"}`. Si falla una validación llega un mensaje por campo, por ejemplo `{"motivo": "EL MOTIVO ES OBLIGATORIO"}`. La app muestra ese mensaje.

## API externa: feriados de Chile

| Método | URL | Qué se usa |
|---|---|---|
| GET | `https://date.nager.at/api/v3/PublicHolidays/{año}/CL` | `date` (la fecha) y `localName` (el nombre en español) |

Es gratis y no necesita clave. La app pide los feriados de este año y del siguiente al abrir el calendario de un espacio.

La diferencia con el microservicio: el microservicio es nuestro (tiene nuestra base de datos y nuestras reglas, y la app crea, modifica y borra en él). La API externa es de otros: solo se leen sus datos.

## Pruebas unitarias

107 pruebas con **JUnit 5** y **MockK**, en `app/src/test/java`. Prueban los ViewModels, los Repositories, los DTO y las funciones de `utils` con repositorios y APIs falsos, sin backend ni teléfono.

Cobertura (JaCoCo):

| Parte | Líneas cubiertas |
|---|---|
| ViewModels | 91 % |
| Repositories | 85 % |
| utils | 90 % |

Para correrlas:

```
gradlew testDebugUnitTest
```

Para el reporte de cobertura:

```
gradlew createDebugUnitTestCoverageReport
```

El reporte queda en `app/build/reports/coverage/test/debug/index.html`. En Android Studio también sirve clic derecho en `app/src/test/java` → *Run with Coverage*.

## Cómo ejecutarla

1. **Levantar el backend** (ver el README de [app-reservas-api](https://github.com/1BAPPMOVILSOLO/app-reservas-api)):
   1. Prender MySQL en XAMPP.
   2. Correr el microservicio. Crea solo la base `db_reservas` con los datos de prueba y queda en el puerto 8081.
2. Clonar este repo:
   ```
   git clone https://github.com/1BAPPMOVILSOLO/app_reservas.git
   ```
3. Abrir la carpeta `app_reservas` en Android Studio y esperar que sincronice Gradle (crea solo el `local.properties` con la ruta del SDK).
4. Usar un **emulador** con Android 7.0 (API 24) o más. La app llega al PC con `10.0.2.2`. En un teléfono de verdad hay que cambiar `BASE_URL` en `RetrofitCliente.kt` por la IP del PC.
5. Darle a Run y aceptar los permisos. En Android 17 la app pide el permiso de **red local**: sin ese permiso no llega al backend.
6. Entrar con uno de los usuarios de prueba. La contraseña de cada uno está en `config/DataInitializer.java` del backend:

| Correo | Perfil |
|---|---|
| `nan.bernal@profesor.duoc.cl` | Docente |
| `agajardo@duoc.cl` | Administrativo |
| `fra.olmos@duoc.cl` | Administrador |

El backend parte con 11 usuarios, 15 espacios y 11 reservas de prueba. Las fechas de las reservas se calculan desde el día en que se crea la base. Para volver a los datos de prueba hay que borrar la base `db_reservas` en phpMyAdmin y volver a correr el backend.

## APK firmado

El APK de release está firmado con una llave propia (`reservaespacios.jks`, alias `reservaespacios`, válida por 25 años) configurada en `signingConfigs` de `app/build.gradle.kts`. La llave y sus contraseñas no se suben al repo: Gradle las lee desde `local.properties`.

Para generarlo:

1. Poner en `local.properties` las líneas `storeFile`, `storePassword`, `keyAlias` y `keyPassword`.
2. Correr:
   ```
   gradlew assembleRelease
   ```
3. El APK queda en `app/build/outputs/apk/release/app-release.apk`.

También se puede generar desde Android Studio con *Build → Generate Signed App Bundle or APK*; ahí queda en `app/release/app-release.apk`.

APK generado:

![APK firmado](docs/capturas/apk-firmado.png)

Llave `.jks`:

![Llave jks](docs/capturas/jks.png)

## Documentos

Requisitos, backlog, mockups y manual de marca: [documentos-caso](https://github.com/1BAPPMOVILSOLO/documentos-caso)
