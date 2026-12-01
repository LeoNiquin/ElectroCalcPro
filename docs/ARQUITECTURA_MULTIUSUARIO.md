# Arquitectura multiusuario de ElectroCalcPro

## Decisión
Una única APK Android con autenticación individual y permisos administrados por una cuenta administradora. La aplicación debe funcionar en varios teléfonos y compartir los datos autorizados.

## Componentes
- Android: Kotlin + Jetpack Compose.
- Identidad: Firebase Authentication (correo/contraseña).
- Datos compartidos: Cloud Firestore.
- Autorización: reglas de Firestore por organización, miembro, rol y módulo.
- Sesión: Firebase mantiene la sesión autenticada; cerrar sesión elimina el acceso local.
- Auditoría: cada registro conserva UID y fecha de creación.

## Roles y módulos
Rol inicial: `admin`. Puede administrar miembros, activar/desactivar cuentas y asignar módulos.
Rol de trabajador: `worker`. Solo puede consultar y crear registros en los módulos habilitados.

Claves de módulo previstas:
- `voladuras`
- `sistemas`
- `inventario`
- `seguridad`
- `informes`
- `historial`

El administrador siempre tiene acceso completo. Los permisos deben validarse en Firestore, no solamente ocultando botones en Android.

## Modelo de datos
```
users/{uid}
  displayName, email, updatedAt

organizations/{orgId}
  members/{uid}
    displayName, email, role, active, modules, createdAt
  records/{recordId}
    module, title, detail, createdBy, createdAt, updatedAt
  audit/{eventId}
    actorUid, action, targetUid, createdAt
```

## Alta inicial del administrador
1. Crear un proyecto Firebase propiedad del responsable de ElectroCalcPro.
2. Registrar la aplicación Android con el package `com.leoniquin.electrocalcpro`.
3. Habilitar Email/Password en Authentication y crear la cuenta inicial.
4. Crear la organización y el documento `members/{uid}` del administrador desde una herramienta confiable (Firebase Console o Admin SDK), con `role: admin`, `active: true` y módulos habilitados.
5. Publicar `firestore.rules` antes de permitir el acceso de trabajadores.

No se debe permitir que una persona se convierta en administradora registrándose desde la APK. La primera cuenta administradora se aprovisiona fuera del cliente.

## Configuración necesaria para completar la conexión Android
Se necesita el archivo `google-services.json` descargado del proyecto Firebase del propietario. No subir claves privadas de cuentas de servicio ni contraseñas al repositorio. El archivo de configuración Android identifica el proyecto; las reglas del servidor son las que protegen los datos.

## Estado de implementación
Esta entrega añade la arquitectura documentada y reglas iniciales de seguridad. La APK existente todavía usa almacenamiento local y aún no está conectada a Firebase. La autenticación compartida, la consola de administración y la sincronización entre teléfonos se implementarán después de configurar el proyecto Firebase y validar las reglas.

## Límites funcionales
ElectroCalcPro se limita a documentación, inventario, inspecciones, mantenimiento, reportes y trazabilidad. No implementa cálculos operativos ni control/activación de circuitos de iniciación.
