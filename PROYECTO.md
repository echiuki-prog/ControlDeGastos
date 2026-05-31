# Control de Gastos

## Objetivo
App Android para control de gastos del hogar, compartida entre Esteban y Marina.
Sincronización exclusivamente por WiFi local, sin nube ni internet.

## Usuarios
Fijos, cargados directamente en BD: **Esteban** y **Marina**. Sin pantalla de registro.

## Arquitectura
```
[Teléfonos Android]  ──── WiFi local ────►  [Notebook Esteban (ESTEBAN-CASA)]
                                              ├── ASP.NET Core Web API (.NET 10)
                                              └── SQL Server Express
```

## Stack tecnológico
| Capa | Tecnología |
|---|---|
| App Android | Kotlin + Room (SQLite local) |
| Sync en background | WorkManager (cada 15 min) |
| Backend | ASP.NET Core Web API (.NET 10 / C#) |
| Base de datos central | SQL Server Express |
| IDs | UUID v4 generados en el teléfono |
| IDE Backend | VS Code + C# Dev Kit |
| IDE Android | Android Studio (AGP 8.1, Kotlin 1.9, JDK 17, Gradle 8) |

## Comportamiento offline
- Gastos se guardan localmente (Room) con `sincronizado = false`
- Al detectar WiFi de casa → sincroniza automáticamente en background via WorkManager
- Cada teléfono guarda `ultima_sincronizacion` para sync incremental
- La hora de referencia siempre es la del servidor (nunca la del teléfono)

## Estrategia de sincronización
- **Last Write Wins** basado en `fecha_modificacion`
- **Soft Delete** — registros marcados con `eliminado = true`, nunca borrado físico
- El servidor devuelve solo registros con `fecha_modificacion > ultima_sincronizacion`

## Modelo de datos

### DDL completo
```sql
CREATE TABLE Usuarios (
    Id               UNIQUEIDENTIFIER  NOT NULL PRIMARY KEY,
    Nombre           VARCHAR(100)      NOT NULL
);

CREATE TABLE GruposCategorias (
    Id                  UNIQUEIDENTIFIER  NOT NULL PRIMARY KEY,
    Nombre              VARCHAR(100)      NOT NULL,
    FechaModificacion   DATETIME          NOT NULL,
    Eliminado           BIT               NOT NULL DEFAULT 0
);

CREATE TABLE Categorias (
    Id                  UNIQUEIDENTIFIER  NOT NULL PRIMARY KEY,
    Nombre              VARCHAR(100)      NOT NULL,
    GrupoCategoriaId    UNIQUEIDENTIFIER  NOT NULL REFERENCES GruposCategorias(Id),
    FechaModificacion   DATETIME          NOT NULL,
    Eliminado           BIT               NOT NULL DEFAULT 0
);

CREATE TABLE Gastos (
    Id                  UNIQUEIDENTIFIER  NOT NULL PRIMARY KEY,
    UsuarioId           UNIQUEIDENTIFIER  NOT NULL REFERENCES Usuarios(Id),
    CategoriaId         UNIQUEIDENTIFIER  NOT NULL REFERENCES Categorias(Id),
    Monto               DECIMAL(18,2)     NOT NULL,
    Descripcion         VARCHAR(500)      NULL,
    Fecha               DATETIME          NOT NULL,
    FechaModificacion   DATETIME          NOT NULL,
    Eliminado           BIT               NOT NULL DEFAULT 0
);
```

### Relaciones
```
GruposCategorias ──< Categorias ──< Gastos >── Usuarios
```

### Campo solo en el teléfono (no viaja al servidor)
- `sincronizado` BIT (en Gastos, Categorias y GruposCategorias locales)

## API Endpoints
| Método | URL | Descripción |
|---|---|---|
| POST | /api/sync | Sube cambios locales y baja cambios del servidor |
| GET | /api/sync/inicial | Primera instalación: baja todos los datos |
| GET | /api/usuarios | Lista usuarios |

## Estructura del proyecto backend
```
ControlDeGastos.API/
├── Controllers/   SyncController, UsuariosController
├── Models/        Usuario, GrupoCategoria, Categoria, Gasto
├── DTOs/          SyncRequestDto, SyncResponseDto (con GastoSyncDto, CategoriaSyncDto, GrupoCategoriaSyncDto)
├── Data/          AppDbContext
├── Services/      SyncService
├── appsettings.json
├── Program.cs
└── ControlDeGastos.API.csproj
```

## Estructura del proyecto Android
```
ControlGastosAndroid/
└── app/src/main/java/com/esteban/controldegastos/
    ├── data/
    │   ├── local/
    │   │   ├── entities/   Usuario, GrupoCategoria, Categoria, Gasto
    │   │   ├── dao/        UsuarioDao, GrupoCategoriaDao, CategoriaDao, GastoDao
    │   │   └── AppDatabase.kt
    │   └── remote/
    │       ├── ApiModels.kt   (SyncRequest, SyncResponse, DTOs)
    │       └── ApiService.kt  (Retrofit → http://ESTEBAN-CASA:5000/)
    ├── repository/   GastosRepository.kt
    ├── sync/         SyncWorker.kt
    ├── ui/
    │   ├── main/     SplashFragment, SeleccionUsuarioFragment
    │   └── gastos/   ListaGastosFragment, AgregarGastoFragment, GastoAdapter
    ├── viewmodel/    GastosViewModel.kt
    ├── ControlDeGastosApp.kt
    └── MainActivity.kt
```

## Estado del proyecto

### ✅ Completado
- Arquitectura y modelo de datos
- Backend completo (ASP.NET Core + SQL Server)
- Base de datos creada y con datos iniciales
- App Android: estructura, entidades Room, DAOs, Repository, SyncWorker
- App Android: pantallas Splash, SeleccionUsuario, ListaGastos, AgregarGasto
- Build exitoso en Android Studio

### 🔜 Próximo paso
- Correr la app en emulador o teléfono físico y probar el flujo completo
- Levantar el backend en la notebook y probar la sincronización end-to-end
