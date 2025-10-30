# 🔍 Debug: Error al Transferir Fondos

## Paso 1: Ver los Logs en Logcat

He agregado logs detallados. Sigue estos pasos:

1. **Abre Android Studio**
2. **Ejecuta la app** en tu dispositivo/emulador
3. **Abre Logcat** (parte inferior de Android Studio)
4. En el filtro, escribe: `System.out`
5. Intenta hacer una transferencia
6. **Busca estos mensajes:**
   - 💰 DEBUG: Iniciando depósito...
   - 📤 DEBUG: Subiendo comprobante...
   - ❌ DEBUG: Error...

---

## Paso 2: Identifica el Error Exacto

### ¿Dónde falla?

Busca el mensaje de error y compáralo con estos casos:

#### A) Error en subir comprobante (Storage)
```
❌ DEBUG: Error al subir imagen: User does not have permission
```

**Solución:**
1. Ve a Firebase Console → **Storage**
2. Haz clic en **Rules**
3. Asegúrate que las reglas sean:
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
4. Haz clic en **Publish**
5. **IMPORTANTE:** Espera 1-2 minutos para que se propaguen las reglas
6. Intenta de nuevo

#### B) Error en Firestore
```
❌ DEBUG: Error en depósito: PERMISSION_DENIED
```

**Solución:**
1. Ve a Firebase Console → **Firestore Database**
2. Haz clic en **Rules**
3. Asegúrate que las reglas sean:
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
4. Haz clic en **Publish**
5. Espera 1-2 minutos
6. Intenta de nuevo

#### C) Error de autenticación
```
❌ DEBUG: Error: User not authenticated
```

**Solución:**
1. Cierra sesión en la app
2. Vuelve a iniciar sesión
3. Intenta de nuevo

---

## Paso 3: Verificar Storage en Firebase Console

1. Ve a Firebase Console → **Storage**
2. Haz clic en **Get Started** si no está habilitado
3. Acepta las reglas por defecto
4. Haz clic en **Done**
5. Luego configura las reglas como se indica arriba

---

## Paso 4: Verificar que el archivo de imagen es válido

Asegúrate de que:
- ✅ Seleccionaste una imagen válida
- ✅ El tamaño de la imagen no es muy grande (< 10MB)
- ✅ La app tiene permisos para leer archivos

---

## Paso 5: Limpiar caché de Firebase

A veces Firebase guarda reglas en caché. Para forzar actualización:

1. **Desinstala la app** completamente del dispositivo/emulador
2. En Android Studio: `Build → Clean Project`
3. Espera a que termine
4. `Build → Rebuild Project`
5. Vuelve a instalar y ejecutar la app

---

## Paso 6: Verificar reglas una vez más

### Firestore Rules - Copia esto exactamente:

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

### Storage Rules - Copia esto exactamente:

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

---

## Paso 7: Ver el Log Completo

En Logcat, filtra por `DEBUG` y copia TODO el log que aparezca desde que presionas "Realizar Depósito" hasta que aparece el error.

Ejemplo de lo que deberías ver:

```
💰 DEBUG: Iniciando depósito de $200.0 para María González
📤 DEBUG: Subiendo comprobante...
📤 DEBUG: Ruta de subida: receipt/abc123/xyz789/receipt.jpg
📤 DEBUG: URI del archivo: content://media/...
📤 DEBUG: Referencia creada, subiendo archivo...
❌ DEBUG: Error al subir imagen: User does not have permission to access this object
```

---

## ⚠️ IMPORTANTE: Espera después de publicar reglas

Cuando publiques las reglas en Firebase:
1. Haz clic en **Publish**
2. **Espera 1-2 minutos** (las reglas tardan en propagarse)
3. **Cierra la app completamente** en el dispositivo
4. **Vuelve a abrir la app**
5. Intenta de nuevo

---

## 🆘 Si nada funciona

Copia y envía:
1. El **log completo** de Logcat cuando intentas transferir
2. Captura de pantalla de tus **Firestore Rules** en Firebase Console
3. Captura de pantalla de tus **Storage Rules** en Firebase Console

Con esa información podré ayudarte específicamente.

---

## Checklist Final

- [ ] Storage está habilitado en Firebase Console
- [ ] Reglas de Storage están en modo permisivo (`allow read, write: if true`)
- [ ] Reglas publicadas (botón Publish presionado)
- [ ] Esperaste 1-2 minutos después de publicar
- [ ] App cerrada y vuelta a abrir
- [ ] Estás iniciado sesión en la app
- [ ] La imagen seleccionada es válida
- [ ] Revisaste los logs en Logcat





