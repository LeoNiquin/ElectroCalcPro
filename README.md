# ElectroCalcPro — Android

Aplicación Android nativa para **gestión documental, inventario, inspecciones y trazabilidad minera** relacionada con sistemas de voladura eléctricos y electrónicos.

## Identidad visual
- Negro grafito, amarillo minero y gris metálico.
- Interfaz moderna con tarjetas elevadas.
- Marca inicial: casco minero estilizado.

## Módulos de la primera versión
- Panel principal
- Registro documental de operaciones
- Identificación y trazabilidad de sistemas
- Inventario de equipos
- Seguridad e inspecciones
- Informes e historial

## Requisitos
- Android Studio
- JDK 17
- Android SDK Platform 35

## Abrir y compilar
1. Clona o descarga este repositorio.
2. Abre la carpeta raíz en Android Studio.
3. Espera la sincronización de Gradle.
4. Ejecuta en un emulador o dispositivo Android.
5. Para crear un APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

El flujo de GitHub Actions compila automáticamente el APK Debug y lo publica como artefacto cuando se suben cambios a `main`.

## Seguridad y alcance
La aplicación está orientada a registros, inventario, inspecciones, permisos y trazabilidad. No implementa cálculos operativos de circuitos de iniciación, conexiones, programación de detonadores ni activación de explosivos.

## Estado
Base inicial de interfaz y navegación. El inicio de sesión todavía es una demostración visual; antes de producción se debe implementar autenticación segura del lado del servidor. No utilizar contraseñas reales en esta versión.
