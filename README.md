# AlertaVecinal

Plataforma de reporte ciudadano geolocalizado para Android. Los vecinos reportan incidencias urbanas (baches, alumbrado, basura, fugas de agua, seguridad) con foto y ubicación GPS, las confirman entre todos y les dan seguimiento en tiempo real: **Pendiente → En revisión → Resuelto**.

Proyecto integrador de la Unidad 4 (Persistencia de datos) de Desarrollo de Aplicaciones Móviles.

| | |
|---|---|
| Plataforma | Android nativo, Kotlin 2.1, Jetpack Compose (Material 3) |
| Arquitectura | Clean Architecture: `presentation`, `domain`, `data`, `di` |
| Persistencia en la nube | Firebase Auth, Cloud Firestore y Cloud Storage |
| Persistencia local | Room (caché y cola sin conexión) y Jetpack DataStore (ajustes) |
| Inyección de dependencias | Dagger Hilt |
| Mapas y sensores | Maps Compose, FusedLocationProviderClient, cámara del sistema |

## Funciones

- **Autenticación**: registro e inicio de sesión con correo y contraseña (Firebase Auth). La sesión se mantiene al cerrar la app.
- **Mapa en línea y sin conexión**: marcadores con color por estado y letra por categoría, círculo con tu radio de búsqueda, filtros por categoría y búsqueda por título. Sin internet, el mapa muestra los reportes guardados en Room.
- **Nuevo reporte**: título, descripción, categoría, coordenadas GPS automáticas y foto de la cámara o de la galería. La foto se comprime a máximo 1280 px y JPEG al 75 % antes de subirla a Cloud Storage.
- **Cola sin conexión**: si no hay internet, el reporte se guarda en Room y se envía solo cuando vuelve la conexión.
- **Editar y eliminar**: el autor puede corregir título, descripción y categoría mientras el reporte está Pendiente, y eliminarlo en cualquier estado (se borran el documento y la foto).
- **Validación comunitaria**: un voto por usuario y por reporte, nunca sobre el propio. Al llegar a 5 confirmaciones el reporte pasa a **En revisión**, y el autor lo puede marcar como **Resuelto**.
- **Ajustes con DataStore**: radio en km (1 a 10), categorías visibles, mostrar u ocultar reportes resueltos y tema (sistema, claro u oscuro).
- **Mapa sin saturar**: los reportes resueltos se ocultan del mapa y la lista, salvo que se activen en Ajustes.

## Arquitectura

```mermaid
flowchart TB
    subgraph presentation["presentation (Compose + ViewModels)"]
        UI["Pantallas: Login, Mapa, Nuevo reporte, Detalle, Ajustes"]
        VM["ViewModels<br/>UiState / UiEvent sellados"]
        UI -->|acciones| VM
        VM -->|StateFlow| UI
    end

    subgraph domain["domain (Kotlin puro)"]
        UC["Casos de uso<br/>CreateReport, GetNearbyIncidents,<br/>ConfirmIncident, UpdateIncidentStatus…"]
        M["Modelos<br/>IncidentReport, UserPreferences, GeoLocation"]
        I["Interfaces<br/>IncidentRepository, AuthRepository,<br/>PreferencesRepository, LocationTracker, NetworkMonitor"]
        UC --> I
        UC --> M
    end

    subgraph data["data (implementaciones)"]
        R["IncidentRepositoryImpl<br/>(Room = fuente única de verdad)"]
        FS["FirestoreIncidentDataSource<br/>Firestore + GeoFire"]
        SB["FirebaseStorageDataSource<br/>fotos en Cloud Storage"]
        ROOM["Room: IncidentEntity / IncidentDao"]
        DS["DataStore: PreferencesRepositoryImpl"]
        LOC["FusedLocationTracker"]
        MAP["Mappers: Dto ↔ Entity → Dominio"]
        R --> FS
        R --> SB
        R --> ROOM
        R --> MAP
    end

    subgraph di["di (Hilt)"]
        MODS["CloudModule, DatabaseModule,<br/>LocationModule, RepositoryModule, UseCaseModule"]
    end

    VM --> UC
    R -. implementa .-> I
    DS -. implementa .-> I
    LOC -. implementa .-> I
    MODS -. construye y vincula .-> data
    MODS -. provee .-> UC
```

**Regla de dependencia:** `presentation → domain ← data`. El paquete `domain` no importa nada de `android.*`, Firebase, Room ni Hilt. Por eso los casos de uso se crean en `di/UseCaseModule.kt` y no llevan `@Inject`.

**Flujo de datos (persistencia híbrida):**

1. El repositorio escucha Firestore en tiempo real y guarda cada cambio en Room.
2. La UI siempre lee de Room, así que funciona igual con o sin conexión.
3. Los reportes nuevos se guardan primero en Room con `pendingSync = true` y después se suben: la foto a Cloud Storage y el documento a Firestore.
4. `ReportSyncManager` envía la cola cada vez que vuelve la conexión.

**Consultas por cercanía:** Firestore no filtra por distancia. Cada reporte guarda su `geohash`, y con GeoFire el círculo se divide en rangos de geohash que se consultan en paralelo. El filtro fino por distancia (Haversine) lo aplica el caso de uso `GetNearbyIncidentsUseCase`.

## Estructura

```
app/src/main/java/com/nattwoo/alertavecinal/
├── domain/
│   ├── model/          IncidentReport, UserPreferences, GeoLocation, reglas y errores
│   ├── repository/     Contratos de repositorios
│   ├── location/       LocationTracker (interfaz)
│   ├── network/        NetworkMonitor (interfaz)
│   └── usecase/        Un caso de uso por archivo
├── data/
│   ├── remote/         FirestoreIncidentDataSource, FirebaseStorageDataSource + DTO
│   ├── local/          Room (entity, dao, AppDatabase) + DataStore (prefs)
│   ├── mapper/         toDomain(), toEntity(), toDto()
│   ├── repository/     IncidentRepositoryImpl, AuthRepositoryImpl
│   ├── location/       FusedLocationTracker
│   ├── network/        ConnectivityNetworkMonitor
│   ├── image/          ImageCompressor
│   └── sync/           ReportSyncManager
├── di/                 Módulos de Hilt
└── presentation/
    ├── theme/          Paleta retro pastel, tipografías, tema claro/oscuro
    ├── components/     Ventanas, botones, chips y campos con estilo retro
    ├── navigation/     Rutas y NavHost
    ├── login/ map/ newreport/ detail/ settings/
    └── util/           Etiquetas en español y marcadores del mapa
```

## Configuración

### 1. Firebase

1. Crea un proyecto en la [consola de Firebase](https://console.firebase.google.com/).
2. Agrega una app Android con el paquete `com.nattwoo.alertavecinal`.
3. Descarga `google-services.json` y colócalo en `app/google-services.json`. Está en `.gitignore`, así que no se sube al repositorio.
4. En **Authentication → Sign-in method**, activa **Correo electrónico/contraseña**.
5. Crea **Cloud Firestore**: edición **Standard**, ID `(default)` y modo producción. En **Reglas**, pega `firestore.rules` y publica.

### 2. Cloud Storage (fotos de evidencia)

Desde octubre de 2024, Cloud Storage for Firebase requiere el plan **Blaze** (pago por uso). La cuota gratuita se mantiene, y con las fotos comprimidas un proyecto escolar queda muy por debajo de ella.

1. En Firebase, cambia el proyecto al plan **Blaze**.
2. En Google Cloud → **Facturación → Presupuestos y alertas**, crea un presupuesto de $1 USD con alertas.
3. En Firebase → **Storage → Comenzar**, elige una ubicación en EE. UU. y modo producción.
4. En **Storage → Reglas**, pega el contenido de `storage.rules` y publica.

### 3. Google Maps

1. En [Google Cloud Console](https://console.cloud.google.com/), activa **Maps SDK for Android** en el mismo proyecto.
2. Crea una clave de API. Se recomienda restringirla a apps Android con tu SHA-1.
3. Agrega la clave a `local.properties`, en la raíz del proyecto:

   ```properties
   MAPS_API_KEY=tu_clave_de_maps
   ```

   Hay un ejemplo en `local.properties.example`.

### 4. Compilar y ejecutar

Abre la carpeta en Android Studio (Ladybug o más nuevo), espera a que sincronice Gradle y ejecuta la configuración **app**. Requiere Android 8.0 (API 26) o superior.

En el emulador, puedes fijar una ubicación desde **Extended controls → Location**.

## Seguridad

- **Firestore** (`firestore.rules`): solo usuarios con sesión leen y escriben. Al crear un reporte se valida que el autor sea quien tiene la sesión iniciada. Solo el autor puede editarlo (mientras está Pendiente) o eliminarlo. Cada usuario puede votar una sola vez, nunca sobre su propio reporte, y el estado solo avanza.
- **Cloud Storage** (`storage.rules`): cada usuario solo puede escribir en su propia carpeta `incidents/{uid}/`, solo imágenes y de máximo 2 MB. Para leer hace falta haber iniciado sesión.

## Pruebas unitarias

```bash
./gradlew testDebugUnitTest
```

| Prueba | Qué valida |
|---|---|
| `CreateReportUseCaseTest` | Validación del borrador, texto limpio, cola sin conexión y sesión requerida |
| `UpdateReportUseCaseTest` | Solo el autor edita, solo en Pendiente, con las mismas reglas de texto que al crear |
| `DeleteReportUseCaseTest` | Solo el autor elimina, en cualquier estado |
| `ConfirmIncidentUseCaseTest` | Un voto por usuario, sin votar el propio reporte, sin votar reportes resueltos |
| `GetNearbyIncidentsUseCaseTest` | Filtro por radio (Haversine), categorías ocultas, resueltos ocultos por defecto, filtro del mapa y orden por distancia |
| `SettingsViewModelTest` | Estado combinado, límites del radio, persistencia de categorías y tema, evento de cerrar sesión |

Las pruebas usan repositorios falsos en memoria (`fakes/Fakes.kt`), sin Firebase ni Room.

## Guion para la demostración

1. **Reporte con foto**: inicia sesión → **Reportar** → toma una foto → llena los datos → **Publicar reporte**.
2. **Tiempo real**: abre la app en un segundo dispositivo o emulador con otra cuenta. El marcador aparece de inmediato. Desde ahí, confirma el reporte.
3. **Modo avión**: activa el modo avión. El mapa muestra el aviso "Sin conexión" con los reportes guardados, y los ajustes siguen funcionando. Crea un reporte: queda en cola. Al desactivar el modo avión se envía solo.
4. **Pruebas**: ejecuta `./gradlew testDebugUnitTest` o haz clic derecho en `app/src/test` → **Run Tests**.
