# Documento de Ambientes — DentVision · Módulo Pacientes (Android)

## 1. Descripción

Aplicación Android nativa que implementa el módulo **Pacientes** de DentVision:
Login → Listado de pacientes → Formulario (crear/editar), con persistencia local
en SQLite mediante **Room**.

## 2. Versiones utilizadas

| Componente                     | Versión                          |
|---------------------------------|-----------------------------------|
| JDK                              | 21 (Temurin / Oracle OpenJDK 21.0.11) — compatible con JDK 17+ |
| Gradle                           | 8.9 (Gradle Wrapper incluido en el repo) |
| Android Gradle Plugin (AGP)      | 8.6.0                              |
| Kotlin                           | 1.9.24                             |
| compileSdk / targetSdk           | 35 (Android 15)                    |
| minSdk                           | 24 (Android 7.0)                   |
| Bytecode Java (source/target)    | 17                                  |
| Room                              | 2.6.1                              |
| Navigation Component              | 2.8.0                              |
| Android Studio recomendado        | Koala / Ladybug (2024.1+) o superior, compatible con AGP 8.6 |

El repositorio incluye el **Gradle Wrapper** (`gradlew` / `gradlew.bat`), por lo
que **no es necesario instalar Gradle manualmente**: el wrapper descarga la
versión 8.9 automáticamente en la primera ejecución.

## 3. Requisitos previos

1. **JDK 17 o superior** instalado y accesible (`JAVA_HOME` configurado).
2. **Android SDK** instalado, con al menos:
   - `platforms;android-35`
   - `build-tools;34.0.0` (o superior)
   - `platform-tools`
   - Puede instalarse vía Android Studio (SDK Manager) o `sdkmanager` de las
     *cmdline-tools*.
3. Variable de entorno `ANDROID_HOME` (o `ANDROID_SDK_ROOT`) apuntando al SDK,
   **o** un archivo `local.properties` en la raíz del proyecto con:
   ```
   sdk.dir=C\:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
   ```
   (`local.properties` está en `.gitignore` porque es específico de cada
   máquina; cada desarrollador debe crear el suyo).
4. Conexión a internet la primera vez, para que Gradle descargue las
   dependencias (Room, Navigation, AndroidX, etc.) desde Google Maven y Maven
   Central.

## 4. Cómo compilar el proyecto

### Opción A — Android Studio
1. Abrir Android Studio → **Open** → seleccionar la carpeta raíz del
   repositorio (`DentVisionPacientes`).
2. Esperar a que finalice el *Gradle Sync* (descarga dependencias
   automáticamente).
3. Ejecutar la app con el botón **Run ▶** sobre un emulador o dispositivo
   físico con Android 7.0 (API 24) o superior.

### Opción B — Línea de comandos (Gradle Wrapper)

Desde la raíz del proyecto:

```bash
# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

Para compilar y correr las pruebas unitarias en un solo paso:

```bash
./gradlew assembleDebug testDebugUnitTest
```

## 5. Cómo generar el APK

### Debug (para pruebas, sin firma de producción)

```bash
./gradlew assembleDebug
```

El APK resultante queda en:

```
app/build/outputs/apk/debug/app-debug.apk
```

Se instala directamente en un emulador o dispositivo con:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Release (opcional, requiere firma propia)

```bash
./gradlew assembleRelease
```

El proyecto no incluye un `signingConfig` de producción (por seguridad, las
claves de firma no se versionan). Para generar un release firmado, configurar
un `keystore` propio en `app/build.gradle` bajo `signingConfigs` antes de
ejecutar `assembleRelease`. Para efectos de esta entrega académica, el APK
**debug** es suficiente para instalar y probar el módulo.

También puede generarse desde Android Studio:
**Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## 6. Estructura relevante del proyecto

```
app/src/main/java/com/dentvision/pacientes/
├── MainActivity.kt              # Host de navegación (NavHostFragment)
├── data/                        # Entidad Room, DAO, base de datos, repositorio
├── ui/login/                    # Pantalla 1: Login
├── ui/list/                     # Pantalla 2: Listado de pacientes
├── ui/form/                     # Pantalla 3: Formulario crear/editar
└── util/                        # SessionManager, Validators, Event

app/src/main/res/navigation/nav_graph.xml   # Grafo de navegación (3 pantallas)
app/src/test/                                # Pruebas unitarias (JUnit)
app/src/androidTest/                         # Pruebas instrumentadas (Room + Espresso)
docs/                                        # Este documento y el plan de pruebas
```

## 7. Notas del entorno de desarrollo usado en esta entrega

El build de verificación de este proyecto se ejecutó en Windows con:
JDK 21.0.11, Android SDK con `platforms;android-35` y `build-tools;37.0.0`
instalados localmente, sin emulador configurado en la máquina de desarrollo
(por lo que las pruebas instrumentadas de UI se documentan como plan manual en
[`PRUEBAS.md`](PRUEBAS.md) en lugar de ejecución automática en CI). Las
pruebas unitarias (`ValidatorsTest`) sí se ejecutan en JVM pura y no requieren
emulador.
