# Configuración de Firebase para Telecom Technologies

Esta guía te ayudará a configurar Firebase para la aplicación de gestión de gastos.

## 1. Crear Proyecto en Firebase Console

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Haz clic en "Agregar proyecto"
3. Ingresa el nombre del proyecto: "Telecom Technologies" (o el que prefieras)
4. Habilita Google Analytics si lo deseas (opcional)
5. Haz clic en "Crear proyecto"

## 2. Agregar Aplicación Android

1. En la página principal de tu proyecto, haz clic en el ícono de Android
2. Ingresa el package name: `com.example.telecomtechnologies`
3. (Opcional) Ingresa un nickname para tu app
4. Descarga el archivo `google-services.json`
5. **IMPORTANTE**: Reemplaza el archivo `app/google-services.json` con el que descargaste

## 3. Habilitar Servicios de Firebase

### Authentication

1. En el menú lateral, ve a "Authentication"
2. Haz clic en "Comenzar"
3. En la pestaña "Sign-in method", habilita:
   - **Email/Password**

### Firestore Database

1. En el menú lateral, ve a "Firestore Database"
2. Haz clic en "Crear base de datos"
3. Selecciona el modo:
   - **Modo de prueba** (para desarrollo): permite todas las operaciones por 30 días
   - **Modo de producción** (recomendado después): requiere reglas de seguridad
4. Selecciona la ubicación más cercana a tus usuarios
5. Haz clic en "Habilitar"

### Reglas de Seguridad de Firestore (Producción)

Reemplaza las reglas por defecto con estas:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Users collection
    match /users/{userId} {
      // Allow users to read their own document
      allow read: if request.auth != null && request.auth.uid == userId;
      // Allow users to create their own document on signup
      allow create: if request.auth != null && request.auth.uid == userId;
      // Allow users to update their own document
      allow update: if request.auth != null && request.auth.uid == userId;
      // Coordinators can read all users
      allow read: if request.auth != null && 
                     get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'COORDINATOR';
    }
    
    // Transactions collection
    match /transactions/{transactionId} {
      // Users can read their own transactions
      allow read: if request.auth != null && 
                     resource.data.userId == request.auth.uid;
      // Users can create transactions
      allow create: if request.auth != null;
      // Coordinators can read all transactions
      allow read: if request.auth != null && 
                     get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'COORDINATOR';
    }
    
    // Notifications collection
    match /notifications/{notificationId} {
      // Users can read their own notifications
      allow read: if request.auth != null && 
                     resource.data.recipientId == request.auth.uid;
      // Allow system to create notifications
      allow create: if request.auth != null;
    }
  }
}
```

### Cloud Storage

1. En el menú lateral, ve a "Storage"
2. Haz clic en "Comenzar"
3. Acepta las reglas por defecto para empezar
4. Haz clic en "Listo"

### Reglas de Seguridad de Storage (Producción)

Reemplaza las reglas por defecto con estas:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Only authenticated users can upload
    match /receipt/{userId}/{transactionId}/{fileName} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
    
    match /odometer/{userId}/{transactionId}/{fileName} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

### Cloud Messaging (FCM)

1. En el menú lateral, ve a "Cloud Messaging"
2. La configuración ya está lista automáticamente con el archivo `google-services.json`

## 4. Configuración de Cloud Functions (Opcional - Para Notificaciones Push)

Si deseas enviar notificaciones push reales, necesitarás configurar Cloud Functions:

1. En el menú lateral, ve a "Functions"
2. Haz clic en "Comenzar"
3. Instala Firebase CLI:
   ```bash
   npm install -g firebase-tools
   ```

4. Inicializa Functions en tu proyecto:
   ```bash
   firebase login
   firebase init functions
   ```

5. Crea una función para enviar notificaciones cuando el balance es bajo:

```javascript
const functions = require('firebase-functions');
const admin = require('firebase-admin');
admin.initializeApp();

exports.sendLowBalanceNotification = functions.firestore
    .document('notifications/{notificationId}')
    .onCreate(async (snap, context) => {
        const notification = snap.data();
        
        // Get recipient's FCM token
        const userDoc = await admin.firestore()
            .collection('users')
            .doc(notification.recipientId)
            .get();
        
        const fcmToken = userDoc.data().fcmToken;
        
        if (fcmToken) {
            const message = {
                notification: {
                    title: notification.title,
                    body: notification.body
                },
                token: fcmToken
            };
            
            try {
                await admin.messaging().send(message);
                console.log('Notification sent successfully');
            } catch (error) {
                console.error('Error sending notification:', error);
            }
        }
    });
```

6. Despliega las funciones:
   ```bash
   firebase deploy --only functions
   ```

## 5. Configuración Local

### Archivo google-services.json

El archivo `app/google-services.json` ya tiene un placeholder. **Debes reemplazarlo** con el archivo que descargaste de Firebase Console.

### Archivo firebase-key.json (Opcional)

Este archivo es para la administración del servidor (Cloud Functions, Backend API). Si no usas Cloud Functions, puedes ignorarlo.

Para obtenerlo:
1. Ve a Configuración del proyecto > Cuentas de servicio
2. Haz clic en "Generar nueva clave privada"
3. Descarga el archivo JSON
4. Renómbralo a `firebase-key.json` y colócalo en la raíz del proyecto
5. **NUNCA lo subas a Git** (ya está en .gitignore)

## 6. Verificación

Para verificar que todo está configurado correctamente:

1. Ejecuta la aplicación
2. Crea una cuenta con rol "Team Leader"
3. Crea otra cuenta con rol "Coordinador"
4. Como coordinador, realiza un depósito
5. Como team leader, registra un gasto
6. Verifica que:
   - Las transacciones se guardan en Firestore
   - Las imágenes se suben a Storage
   - El balance se actualiza en tiempo real

## 7. Monitoreo y Debugging

- **Firestore Console**: Puedes ver todas las colecciones y documentos en tiempo real
- **Storage Console**: Puedes ver todas las imágenes subidas
- **Authentication Console**: Puedes ver todos los usuarios registrados
- **Logs**: Los logs de errores aparecen en la consola de Android Studio

## 8. Consideraciones de Producción

Antes de lanzar a producción:

1. ✅ Cambia las reglas de Firestore y Storage a modo producción
2. ✅ Configura Cloud Functions para notificaciones
3. ✅ Habilita Google Analytics para tracking
4. ✅ Configura App Check para seguridad adicional
5. ✅ Revisa los límites de uso de Firebase (Spark plan es gratis pero limitado)
6. ✅ Considera actualizar al plan Blaze si necesitas más recursos

## 9. Solución de Problemas

### Error: google-services.json not found
- Asegúrate de que el archivo está en `app/google-services.json`
- Sincroniza el proyecto con Gradle

### Error: Permission denied en Firestore
- Verifica que las reglas de seguridad permitan la operación
- Asegúrate de que el usuario está autenticado

### Las imágenes no se suben
- Verifica los permisos de Storage
- Asegúrate de que el usuario tiene conexión a internet
- Revisa los logs en Android Studio

### Las notificaciones no llegan
- Verifica que FCM está configurado
- Asegúrate de que el token FCM se guarda en Firestore
- Considera configurar Cloud Functions para envío real

## 10. Recursos Adicionales

- [Documentación de Firebase](https://firebase.google.com/docs)
- [Firebase Android Codelab](https://firebase.google.com/codelabs/firebase-android)
- [Stack Overflow - Firebase Tag](https://stackoverflow.com/questions/tagged/firebase)

