# MyContacts.APP

Cliente **Android** de la app **MyContacts**, escrito en **Kotlin + Jetpack Compose (Material 3)**. Permite gestionar contactos en modo offline y sincronizarlos con el backend cuando hay conexion. Incluye acciones rapidas para llamar al contacto o enviarle un mensaje por WhatsApp.

Forma parte del proyecto **MyContacts** junto al backend en el repo hermano [MyContacts.API](https://github.com/) *(TODO: link al repo)*.

## Enlaces del proyecto

- **Video de demo (YouTube):** *TODO: pegar link publico al video*
- **APK:** disponible en la seccion **Releases** de este repo
- **Backend API:** *TODO: link al repo MyContacts.API*

## Features

- **Login / Registro** contra la API (auth basica, sesion persistente en local).
- **CRUD de contactos** (nombre, telefono, correo) 100% funcional en modo offline.
- **Busqueda** en tiempo real por nombre, telefono o correo.
- **Sincronizacion automatica** al recuperar conexion (WorkManager con constraint NETWORK).
  - Push de cambios locales pendientes + pull de cambios del servidor.
  - Estrategia last-write-wins basada en `updatedAt`.
- **Banner de estado** de sincronizacion (Sincronizando / Sincronizado / Error con boton "Reintentar").
- **Accion Llamar** (`ACTION_DIAL`) y **accion WhatsApp** (deep link `https://wa.me/`) en el detalle del contacto.
- **Soft delete** local + propagacion al servidor.

## Stack

- Kotlin 2.0.21, AGP 9.0.1
- Jetpack Compose (BOM 2024.09.00), Material 3
- **Room 2.6** (persistencia offline)
- **Retrofit 2.11** + **kotlinx.serialization** (HTTP + JSON)
- **Hilt 2.52** (DI, con KSP)
- **WorkManager 2.9** + Hilt Work (sync en background)
- **Navigation Compose 2.8**
- Coroutines + Flow
- `minSdk 24`, `targetSdk 36`, `compileSdk 36.1`, Java 11

## Estructura del codigo

```
app/src/main/java/com/example/mycontactsapp/
  MyContactsApp.kt              # @HiltAndroidApp + Configuration.Provider
  MainActivity.kt               # @AndroidEntryPoint, entrada Compose
  data/
    local/                      # Room (entidades, DAOs, AppDatabase)
    remote/                     # Retrofit (APIs, DTOs, ApiConfig)
    repositorio/                # AutenticacionRepositorio, ContactosRepositorio
    mapper/                     # Entity <-> Dominio <-> DTO
    sync/                       # SincronizacionWorker, ProgramadorSincronizacion, SincronizacionRegistro
    di/                         # DatabaseModule, NetworkModule
  dominio/
    modelo/                     # Contacto, Usuario, EstadoSincronizacion
    casouso/                    # RegistrarUsuarioCasoUso, BuscarContactosCasoUso, etc.
  ui/
    navegacion/                 # DestinosApp, NavegacionApp, NavegacionViewModel
    pantalla/
      login/, registro/, lista/, detalle/
    theme/
    util/                       # AccionesContacto (llamar, WhatsApp)
```

## Requisitos

- Android Studio (compatible con AGP 9.0.1)
- JDK 11
- Emulador o dispositivo Android con `minSdk 24`
- **Backend MyContacts.API corriendo y accesible**.
  - Desde el emulador Android usar `http://10.0.2.2:5235` (configurado en `data/remote/ApiConfig.kt`).
  - Desde un dispositivo fisico, cambiar `BASE_URL` a la IP LAN del PC donde corre la API.

## Puesta en marcha

```powershell
.\gradlew.bat assembleDebug            # compila APK debug
.\gradlew.bat installDebug             # instala en emulador/dispositivo
.\gradlew.bat assembleRelease          # APK release (requiere firma, ver seccion Release)
```

Al abrir la app por primera vez:
1. Registrar un usuario nuevo o iniciar sesion con uno de los seeds (`ana/ana123` o `pedro/pedro123`).
2. Agregar contactos con el FAB `+`. Se guardan primero en local y se sincronizan cuando hay red.
3. En el detalle de cada contacto con telefono, aparecen los botones **Llamar** y **WhatsApp**.

## Sincronizacion — como funciona

- Cada contacto tiene un flag local `isPendingSync` que se pone a `true` en cada create/update/delete.
- Los repositorios encolan un `OneTimeWorkRequest` con constraint `NetworkType.CONNECTED` despues de cada cambio; el Worker corre en cuanto haya red.
- El Worker llama al endpoint `POST /contactos/sincronizar` con los pendientes + `MAX(updatedAt)` local como `ultimaSincronizacion`.
- El servidor hace **last-write-wins**: si el cliente tiene un `updatedAt` mas nuevo, gana; caso contrario, el server gana.
- El Worker publica el estado en `SincronizacionRegistro`, que se muestra en el banner de la lista.

## Release — generar APK firmado

El APK release requiere firma. Pasos:

1. **Generar keystore** (solo la primera vez):

   ```powershell
   keytool -genkey -v -keystore mycontacts-release.jks `
     -keyalg RSA -keysize 2048 -validity 10000 `
     -alias mycontacts
   ```

   Guardar `mycontacts-release.jks` en la raiz de `MyContacts.APP/` (esta ignorado por git).

2. **Configurar credenciales**: copiar `keystore.properties.example` como `keystore.properties` (tambien ignorado por git) y llenar `storePassword`, `keyPassword`, `keyAlias` y `storeFile` (por defecto `../mycontacts-release.jks`).

3. **Compilar**:

   ```powershell
   .\gradlew.bat assembleRelease
   ```

   El APK firmado queda en `app/build/outputs/apk/release/app-release.apk`.

4. **Publicar en GitHub Releases**: crear un release nuevo en este repo y adjuntar el APK.

Si `keystore.properties` no existe, `assembleRelease` genera un APK sin firmar (util para pruebas locales pero no instalable en dispositivos sin permisos especiales).

## Licencia

Uso academico.
