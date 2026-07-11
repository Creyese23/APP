# DentVision — Módulo Pacientes (Android)

Aplicación Android nativa del módulo **Pacientes** de DentVision: Login,
Listado y Formulario (crear/editar), con persistencia local en Room
(SQLite).

- Documento de ambientes, versiones y cómo compilar/generar el APK:
  [`docs/AMBIENTES.md`](docs/AMBIENTES.md)
- Plan de pruebas (caso válido, inválido y de datos límite):
  [`docs/PRUEBAS.md`](docs/PRUEBAS.md)

## Inicio rápido

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Credenciales de acceso (demo local, sin backend):

```
Usuario:    admin
Contraseña: admin123
```
