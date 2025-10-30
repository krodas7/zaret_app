# ⚠️ SOLUCIÓN: "User does not have permission to access this object"

Este error ocurre porque las **reglas de seguridad de Firebase** están bloqueando el acceso.

## 🔧 Solución Rápida (Modo Desarrollo)

Sigue estos pasos para permitir acceso completo mientras desarrollas:

---

## 📝 Paso 1: Configurar Reglas de Firestore

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Abre tu proyecto **"telecom-technologies"**
3. En el menú lateral, haz clic en **"Firestore Database"**
4. Haz clic en la pestaña **"Rules"** (Reglas)
5. **REEMPLAZA** todo el contenido con esto:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

6. Haz clic en **"Publish"** (Publicar)

---

## 📁 Paso 2: Configurar Reglas de Storage

1. En el menú lateral, haz clic en **"Storage"**
2. Haz clic en la pestaña **"Rules"** (Reglas)
3. **REEMPLAZA** todo el contenido con esto:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if true;
    }
  }
}
```

4. Haz clic en **"Publish"** (Publicar)

---

## ✅ Verificación

Después de configurar las reglas:

1. **Cierra completamente la app** en tu dispositivo/emulador
2. **Vuelve a abrir la app**
3. Intenta transferir fondos nuevamente
4. Debería funcionar sin errores

---

## 🎯 ¿Por qué funciona esto?

Las reglas `allow read, write: if true;` permiten **acceso completo** a:
- ✅ Leer datos de Firestore
- ✅ Escribir datos en Firestore
- ✅ Subir imágenes a Storage
- ✅ Descargar imágenes de Storage

**⚠️ IMPORTANTE:** Estas reglas son SOLO para desarrollo. Cuando publiques la app, deberás usar reglas más restrictivas (ver abajo).

---

## 🔒 Reglas para Producción (Futuro)

Cuando la app esté lista para producción, usa estas reglas más seguras:

### Firestore Rules (Producción):

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Users collection
    match /users/{userId} {
      allow read: if request.auth != null && 
                     (request.auth.uid == userId || 
                      get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'COORDINATOR');
      allow create: if request.auth != null && request.auth.uid == userId;
      allow update: if request.auth != null && request.auth.uid == userId;
    }
    
    // Transactions collection
    match /transactions/{transactionId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
    }
    
    // Notifications collection
    match /notifications/{notificationId} {
      allow read: if request.auth != null && resource.data.recipientId == request.auth.uid;
      allow create: if request.auth != null;
    }
  }
}
```

### Storage Rules (Producción):

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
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

---

## 🐛 Otros Errores Relacionados

### "Permission denied" al leer usuarios
→ Verifica que las reglas de Firestore estén publicadas

### "Upload failed" al subir imagen
→ Verifica que las reglas de Storage estén publicadas

### "Network error"
→ Verifica que el dispositivo/emulador tenga internet

---

## 📞 Resumen

1. ✅ Ve a Firebase Console → Firestore → Rules
2. ✅ Pega las reglas de desarrollo (allow read, write: if true)
3. ✅ Publica
4. ✅ Ve a Storage → Rules
5. ✅ Pega las reglas de desarrollo (allow read, write: if true)
6. ✅ Publica
7. ✅ Reinicia la app
8. ✅ ¡Listo! Ya podrás transferir fondos

---

**Nota:** Estos archivos también están en:
- `firestore.rules` - Reglas de Firestore
- `storage.rules` - Reglas de Storage





