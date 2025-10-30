# Telecom Technologies - App de Gestión de Gastos

Aplicación Android para gestionar gastos de cuadrillas de trabajo con roles de Coordinador y Team Leader.

## 📱 Características

### Para Coordinadores
- ✅ Depositar/transferir dinero a trabajadores
- ✅ Ver historial completo de todas las transacciones
- ✅ Recibir notificaciones cuando el balance de un trabajador está bajo ($30)
- ✅ Adjuntar comprobantes de transferencia

### Para Team Leaders
- ✅ Ver balance actual en tiempo real
- ✅ Registrar gastos con:
  - Tipo de gasto (combustible, hospedaje, alimentación, transporte, etc.)
  - Cantidad
  - Número de factura
  - Foto del comprobante
  - Foto del kilometraje (si es combustible)
- ✅ Ver historial personal de transacciones
- ✅ Balance se actualiza automáticamente

## 🛠️ Stack Tecnológico

- **Lenguaje**: Kotlin
- **UI**: Jetpack Compose
- **Arquitectura**: MVVM con Repository Pattern
- **Navegación**: Navigation Component
- **Backend**: Firebase
  - Authentication (Email/Password)
  - Firestore Database
  - Cloud Storage
  - Cloud Messaging (FCM)
- **Manejo de Imágenes**: Coil
- **Async**: Kotlin Coroutines + Flow

## 📦 Estructura del Proyecto

```
app/src/main/java/com/example/telecomtechnologies/
├── data/
│   ├── model/
│   │   ├── User.kt
│   │   └── Transaction.kt
│   └── repository/
│       ├── AuthRepository.kt
│       ├── UserRepository.kt
│       └── TransactionRepository.kt
├── ui/
│   ├── screen/
│   │   ├── LoginScreen.kt
│   │   ├── HomeScreen.kt
│   │   ├── DepositScreen.kt
│   │   ├── ExpenseScreen.kt
│   │   └── TransactionHistoryScreen.kt
│   ├── viewmodel/
│   │   ├── AuthViewModel.kt
│   │   ├── HomeViewModel.kt
│   │   ├── DepositViewModel.kt
│   │   ├── ExpenseViewModel.kt
│   │   └── TransactionHistoryViewModel.kt
│   └── theme/
├── navigation/
│   └── NavGraph.kt
├── service/
│   ├── MyFirebaseMessagingService.kt
│   └── NotificationHelper.kt
└── MainActivity.kt
```

## 🚀 Configuración

### Prerequisitos

- Android Studio Hedgehog | 2023.1.1 o superior
- JDK 11 o superior
- Cuenta de Firebase

### Pasos de Instalación

1. **Clonar el repositorio**
   ```bash
   git clone <repository-url>
   cd TelecomTechnologies
   ```

2. **Configurar Firebase**
   
   Sigue la guía detallada en [FIREBASE_SETUP.md](FIREBASE_SETUP.md)
   
   En resumen:
   - Crea un proyecto en Firebase Console
   - Descarga `google-services.json` y reemplázalo en `app/`
   - Habilita Authentication, Firestore, Storage y Cloud Messaging

3. **Sincronizar Gradle**
   ```bash
   ./gradlew build
   ```

4. **Ejecutar la aplicación**
   - Conecta un dispositivo Android o inicia un emulador
   - Click en "Run" en Android Studio

## 📝 Uso

### Registro de Usuarios

1. Abre la app
2. Haz clic en "Regístrate"
3. Ingresa:
   - Nombre completo
   - Email
   - Contraseña
   - Rol (Coordinador o Team Leader)
4. Haz clic en "Registrarse"

### Como Coordinador

1. **Depositar Dinero**
   - Ve a la pantalla principal
   - Haz clic en "Depositar"
   - Selecciona el trabajador
   - Ingresa la cantidad
   - Adjunta el comprobante de transferencia
   - Confirma el depósito

2. **Ver Historial**
   - Haz clic en el ícono de historial
   - Ve todas las transacciones de todos los trabajadores

### Como Team Leader

1. **Registrar Gasto**
   - Ve a la pantalla principal
   - Haz clic en "Registrar Gasto"
   - Selecciona el tipo de gasto
   - Ingresa la cantidad
   - Ingresa el número de factura
   - Adjunta la foto de la factura
   - Si es combustible, adjunta foto del kilometraje
   - Confirma el gasto

2. **Ver Balance**
   - Tu balance actual se muestra en la pantalla principal
   - Se actualiza en tiempo real

## 🔒 Seguridad

- Autenticación con Firebase Authentication
- Reglas de seguridad en Firestore para controlar acceso por rol
- Reglas de Storage para proteger archivos
- Tokens FCM almacenados de forma segura
- El archivo `firebase-key.json` está en `.gitignore`

## 📊 Base de Datos

### Colecciones de Firestore

#### users
```json
{
  "id": "string",
  "name": "string",
  "email": "string",
  "role": "COORDINATOR | TEAM_LEADER",
  "balance": "number",
  "fcmToken": "string",
  "createdAt": "timestamp"
}
```

#### transactions
```json
{
  "id": "string",
  "type": "DEPOSIT | EXPENSE",
  "userId": "string",
  "userName": "string",
  "amount": "number",
  "timestamp": "timestamp",
  "receiptUrl": "string",
  "invoiceNumber": "string",
  "expenseType": "FUEL | LODGING | FOOD | TRANSPORT | ...",
  "odometerUrl": "string",
  "description": "string",
  "coordinatorId": "string"
}
```

#### notifications
```json
{
  "title": "string",
  "body": "string",
  "recipientId": "string",
  "timestamp": "timestamp",
  "read": "boolean"
}
```

## 🔧 Dependencias Principales

```kotlin
// Firebase
com.google.firebase:firebase-bom:33.5.1
com.google.firebase:firebase-auth-ktx
com.google.firebase:firebase-firestore-ktx
com.google.firebase:firebase-storage-ktx
com.google.firebase:firebase-messaging-ktx

// Compose
androidx.compose:compose-bom:2024.09.00
androidx.compose.material3:material3

// Navigation
androidx.navigation:navigation-compose:2.7.7

// Coroutines
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3

// Coil (imágenes)
io.coil-kt:coil-compose:2.5.0
```

## 🐛 Solución de Problemas

Ver [FIREBASE_SETUP.md](FIREBASE_SETUP.md) sección "Solución de Problemas"

## 📄 Licencia

Este proyecto es privado y confidencial.

## 👥 Contacto

Para dudas o soporte, contacta al equipo de desarrollo.

---

**Nota**: Este proyecto utiliza Firebase. Asegúrate de configurar correctamente todos los servicios antes de ejecutar la aplicación.





