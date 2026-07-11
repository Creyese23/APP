# Plan de Pruebas — Módulo Pacientes

Este documento describe las pruebas mínimas exigidas para el módulo: un caso
**válido**, un caso **inválido** y un caso con **datos límite**, tanto a nivel
de pantalla (manual, con capturas) como a nivel de código (automatizadas).

## 1. Pruebas automatizadas (ejecutables sin dispositivo)

`app/src/test/java/com/dentvision/pacientes/util/ValidatorsTest.kt` contiene
20 pruebas unitarias JUnit sobre las reglas de validación del formulario,
organizadas exactamente en los 3 tipos pedidos:

| Tipo de caso | Ejemplos incluidos |
|---|---|
| Válido | nombre correcto, cédula numérica válida, teléfono válido, fecha de nacimiento pasada, email vacío (opcional) y email con formato correcto |
| Inválido | nombre vacío, cédula con letras, teléfono con letras, fecha con formato incorrecto (`1990-05-15`), fecha de nacimiento futura, email mal formado |
| Datos límite | nombre de 3 caracteres (mínimo permitido) y de 2 (rechazado), nombre de 80 caracteres (máximo) y de 81 (rechazado), cédula de 6 dígitos (mínimo) y de 5 (rechazada), teléfono de 15 dígitos (máximo) y de 16 (rechazado), fecha de nacimiento = hoy (límite superior aceptado) |

Ejecutar con:

```bash
./gradlew testDebugUnitTest
```

Reporte HTML generado en `app/build/reports/tests/testDebugUnitTest/index.html`.

También existe `app/src/androidTest/java/.../PacienteDaoTest.kt` con pruebas
instrumentadas del DAO de Room (insertar/obtener, eliminar, detectar cédula
duplicada) usando una base de datos en memoria. Requieren un emulador o
dispositivo conectado:

```bash
./gradlew connectedAndroidTest
```

## 2. Pruebas manuales de pantalla (evidenciar con capturas o video)

Para cada caso, instalar el APK debug (`app/build/outputs/apk/debug/app-debug.apk`)
en un emulador/dispositivo con Android 7.0+ e iniciar sesión con
`admin` / `admin123`.

### Caso 1 — Válido: registrar un paciente completo

1. En el Listado, tocar el botón **+**.
2. Completar:
   - Nombre: `María Fernanda López`
   - Cédula: `1098765432`
   - Fecha de nacimiento: `22/08/1992`
   - Teléfono: `3105557788`
   - Email: `maria.lopez@correo.com`
3. Tocar **Guardar**.
4. **Resultado esperado:** mensaje "Paciente guardado correctamente", regreso
   automático al Listado y la nueva paciente visible en la lista.
5. Capturar pantalla del formulario lleno y del listado con el registro nuevo.

### Caso 2 — Inválido: datos incompletos / mal formados

1. Tocar **+** para un nuevo paciente.
2. Dejar **Nombre** vacío, escribir cédula con letras (`10AB56`), y una fecha
   con formato incorrecto (`1992-08-22`).
3. Tocar **Guardar**.
4. **Resultado esperado:** la app NO navega ni guarda nada; cada campo
   inválido muestra su mensaje de error específico ("Este campo es
   obligatorio", "La cédula solo debe contener números", "Use el formato
   dd/MM/aaaa").
5. Capturar pantalla mostrando los mensajes de error visibles.

### Caso 3 — Datos límite: longitudes en el borde permitido

1. Tocar **+** para un nuevo paciente.
2. Nombre con exactamente 3 caracteres (`Ana`) — mínimo permitido.
3. Cédula con exactamente 15 dígitos (`123456789012345`) — máximo permitido.
4. Teléfono con exactamente 7 dígitos (`3001122`) — mínimo permitido.
5. Fecha de nacimiento = fecha de hoy (límite superior no futuro).
6. Tocar **Guardar**.
7. **Resultado esperado:** se guarda exitosamente porque todos los valores
   están dentro del rango permitido (inclusive en los bordes).
8. Repetir con un dígito menos en teléfono (`300112`, 6 dígitos) para
   confirmar que **sí** se rechaza por estar fuera del límite mínimo (7).
9. Capturar ambas pantallas (aceptado en el borde / rechazado justo debajo
   del borde).

## 3. Registro de evidencias

Las capturas/video de los 3 casos anteriores deben adjuntarse en la carpeta
`docs/evidencias/` (no incluida en este repositorio base) o en el medio que
indique el docente, referenciando el número de caso (1, 2 o 3) en el nombre
del archivo.

> Nota: en el entorno de desarrollo usado para construir este proyecto no se
> configuró un emulador Android (solo se validó la compilación y las pruebas
> unitarias por línea de comandos), por lo que las capturas de los 3 casos
> manuales deben tomarse por quien ejecute la app en un emulador/dispositivo
> real siguiendo los pasos exactos descritos arriba.
