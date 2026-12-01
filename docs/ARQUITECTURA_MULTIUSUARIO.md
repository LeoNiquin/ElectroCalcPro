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
- La APK usa Firebase Authentication para iniciar sesión con correo y contraseña.
- La aplicación consulta el documento de miembro antes de permitir el acceso.
- El panel de administración permite crear cuentas de trabajador mediante una segunda instancia de Firebase Auth, sin cerrar la sesión del administrador.
- El administrador puede activar/bloquear trabajadores y cambiar permisos por módulo.
- La configuración Android de Firebase está en `app/google-services.json`.
- La primera cuenta administradora debe aprovisionarse una sola vez desde Firebase Console, siguiendo los pasos siguientes.
- Los registros de los módulos existentes todavía deben migrarse del almacenamiento local a Firestore para completar la sincronización y consulta centralizada entre teléfonos.

## Límites funcionales
ElectroCalcPro se limita a documentación, inventario, inspecciones, mantenimiento, reportes y trazabilidad. No implementa cálculos operativos ni control/activación de circuitos de iniciación.


## Preparación inicial obligatoria del administrador
1. En Firebase Console, abre el proyecto `electrocalcpro-4d5c6`.
2. En Authentication > Sign-in method, habilita Email/Password.
3. En Authentication > Users, crea tu usuario administrador con tu correo y una contraseña segura. No compartas la contraseña con nadie.
4. Copia el UID que Firebase asigna a ese usuario.
5. Crea la base de datos Firestore en modo producción.
6. Publica las reglas del archivo `firestore.rules`.
7. En Firestore crea la colección/documento `organizations/electrocalcpro/members/{TU_UID}` con estos campos:
   - `displayName`: tu nombre.
   - `email`: el mismo correo creado en Authentication.
   - `role`: `admin`.
   - `active`: `true`.
   - `modules`: mapa con `calculadora`, `voladuras`, `sistemas`, `inventario`, `seguridad`, `informes` y `historial`, todos en `true`.
8. Abre ElectroCalcPro e inicia sesión con ese correo y contraseña. Aparecerá el módulo Administración.

No crees el documento de administrador desde la APK ni permitas registros públicos. La primera asignación de rol administrador debe hacerse desde Firebase Console, fuera del dispositivo del trabajador.
