# Arquitectura multiusuario de ElectroCalcPro

## Decisión funcional
Una única APK Android. Cada persona ingresa con su propio correo y contraseña. Existe una cuenta administradora que puede crear cuentas de trabajadores y activarlas o bloquearlas. Una vez dentro, todos los usuarios activos tienen acceso a todos los módulos; no existen permisos individuales por módulo. No hay anuncios ni pagos por módulos.

## Componentes
- Android: Kotlin + Jetpack Compose.
- Identidad: Firebase Authentication (correo/contraseña).
- Datos compartidos: Cloud Firestore.
- Autorización: reglas de Firestore por organización y estado de la cuenta.
- Auditoría: cada registro conserva UID y fecha de creación.

## Modelo de datos
```
organizations/electrocalcpro/members/{uid}
  displayName, email, role, active, createdAt
organizations/electrocalcpro/records/{recordId}
  module, title, detail, createdBy, createdAt, updatedAt
organizations/electrocalcpro/audit/{eventId}
  actorUid, action, targetUid, createdAt
```

## Alta inicial del administrador
1. Habilitar Email/Password en Firebase Authentication.
2. Crear la cuenta inicial en Authentication > Users.
3. Crear la base de datos Firestore y publicar las reglas de `firestore.rules`.
4. Crear desde Firebase Console el documento `organizations/electrocalcpro/members/{UID}` con:
   - `displayName`: nombre del administrador.
   - `email`: correo de la cuenta Firebase.
   - `role`: `admin`.
   - `active`: `true`.
5. Iniciar sesión en ElectroCalcPro. El panel Administración permite crear cuentas, activarlas y bloquearlas.

No se debe permitir que alguien se convierta en administrador registrándose desde la APK. La primera cuenta administradora se aprovisiona fuera del cliente.

## Configuración Firebase
- Package Android: `com.leoniquin.electrocalcpro`.
- Archivo Android de configuración: `app/google-services.json`.
- No subir claves privadas de cuentas de servicio ni contraseñas al repositorio.

## Estado y limitaciones
- Firebase Authentication permite acceso individual.
- El panel de administración crea cuentas de trabajador, sin cerrar la sesión principal del administrador.
- Todos los miembros activos pueden abrir todos los módulos.
- El administrador puede activar o bloquear cuentas.
- Los registros existentes de algunos módulos todavía usan almacenamiento local; deben migrarse a Firestore para completar la sincronización centralizada entre teléfonos.

## Límites funcionales
El módulo Voladuras es exclusivamente documental. No implementa cálculos operativos ni control o activación de circuitos de iniciación.
