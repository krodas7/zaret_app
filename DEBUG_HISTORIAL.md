# 🐛 Debug: Historial Vacío

## Problema
El historial de transacciones aparece vacío y no se puede exportar.

---

## 🔍 Pasos para Debuggear

### 1️⃣ **Verificar en Firebase Console**

Esto es LO MÁS IMPORTANTE:

1. Ve a: https://console.firebase.google.com/
2. Abre tu proyecto **"telecom-technologies"**
3. Ve a **"Firestore Database"**
4. Busca la colección **"transactions"**

**¿Qué deberías ver?**
- ✅ Una colección llamada "transactions"
- ✅ Documentos dentro (uno por cada depósito/gasto realizado)
- ✅ Cada documento debe tener estos campos:
  - `id`: ID del documento
  - `userId`: ID del usuario que hizo el gasto O recibió el depósito
  - `userName`: Nombre del usuario
  - `amount`: Cantidad
  - `type`: "DEPOSIT" o "EXPENSE"
  - `timestamp`: Número (milisegundos)
  - `receiptUrl`: URL de la imagen
  - etc.

**Si NO ves la colección "transactions":**
- ❌ Significa que las transacciones NO se están guardando
- ✅ Sigue al paso 2

**Si SÍ ves la colección pero está vacía:**
- ❌ Significa que hubo un error al guardar
- ✅ Ve al paso 3

**Si SÍ ves transacciones:**
- ✅ El problema es en la lectura, ve al paso 4

---

### 2️⃣ **Verificar que las Transacciones se Guarden**

Después de hacer un depósito o gasto:

1. **Abre Logcat** en Android Studio
2. Busca estos mensajes:

**Para Depósito:**
```
💰 DEBUG: Iniciando depósito de $200.0 para María
📤 DEBUG: Subiendo comprobante...
✅ DEBUG: Comprobante subido: https://...
💾 DEBUG: Guardando transacción en Firestore...
✅ DEBUG: Transacción guardada
💵 DEBUG: Actualizando balance del usuario...
✅ DEBUG: Balance actualizado de $0.0 a $200.0
```

**Si NO ves "Transacción guardada":**
- Hay un error al guardar
- Copia el mensaje de error completo

**Si SÍ ves "Transacción guardada":**
- Ve a Firebase Console y confirma que apareció el documento
- Si no aparece, hay un problema con las reglas de Firestore

---

### 3️⃣ **Verificar Reglas de Firestore**

Las reglas deben permitir escribir:

1. Firebase Console → Firestore Database → **Rules**
2. Deben ser:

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

3. Haz clic en **Publish**
4. **ESPERA 1-2 MINUTOS**
5. Intenta hacer un depósito de nuevo

---

### 4️⃣ **Verificar que se Lean las Transacciones**

Si las transacciones SÍ están en Firestore pero NO aparecen en la app:

1. **Abre Logcat**
2. Ve a **Historial de Transacciones**
3. Busca estos mensajes:

```
📊 DEBUG: Buscando transacciones para userId: abc123xyz
📊 DEBUG: Documentos encontrados: 5
📊 DEBUG: Transacciones parseadas: 5
```

**Problema A: "Documentos encontrados: 0"**
- El userId no coincide con el guardado en las transacciones
- Ve al paso 5

**Problema B: "Transacciones parseadas: 0"**
- Error al parsear los documentos
- Verifica que los campos en Firestore tengan los nombres exactos
- Ve al paso 6

---

### 5️⃣ **Verificar userId**

El problema más común es que el userId no coincide.

**En Firebase Console:**

1. Ve a la colección "transactions"
2. Abre cualquier transacción
3. Mira el campo `userId`, por ejemplo: `abc123xyz789`

**En la App:**

1. En Logcat, busca:
```
📊 DEBUG: Buscando transacciones para userId: xyz789abc123
```

**¿Los IDs son diferentes?**
- ❌ Ese es el problema
- ✅ Necesitas identificar por qué se guardó con un userId diferente

**¿Cómo solucionarlo?**

Opción 1: Corregir manualmente en Firebase Console
1. Abre cada transacción
2. Edita el campo `userId`
3. Cambia al userId correcto del usuario

Opción 2: Elimina y vuelve a crear las transacciones

---

### 6️⃣ **Verificar Nombres de Campos**

Los campos en Firestore deben tener estos nombres EXACTOS (case-sensitive):

```
✅ userId (NOT UserId, user_id, userid)
✅ userName (NOT username, UserName)
✅ amount (NOT Amount, AMOUNT)
✅ type (NOT Type, transaction_type)
✅ timestamp (NOT Timestamp, time_stamp)
✅ receiptUrl (NOT receiptURL, receipt_url)
✅ invoiceNumber (NOT invoice_number, InvoiceNumber)
✅ expenseType (NOT expense_type, ExpenseType)
✅ description (NOT Description)
✅ coordinatorId (NOT coordinator_id, CoordinatorId)
✅ odometerUrl (NOT odometer_url, OdometerUrl)
```

Si algún campo tiene otro nombre, cámbialo en Firebase Console.

---

### 7️⃣ **Test Rápido**

Prueba crear una transacción manualmente en Firebase Console:

1. Ve a Firestore Database
2. Abre la colección "transactions" (o créala si no existe)
3. Haz clic en "Add document"
4. ID del documento: (dejar auto-generado)
5. Agrega estos campos:

```
Campo              Tipo        Valor
-----              ----        -----
userId             string      <tu-user-id-aquí>
userName           string      Test User
type               string      EXPENSE
amount             number      50.0
timestamp          number      1705234800000
receiptUrl         string      https://example.com/test.jpg
invoiceNumber      string      TEST001
description        string      Prueba manual
expenseType        string      FUEL
odometerUrl        string      
coordinatorId      string      
```

6. Guarda
7. Ve a la app y verifica si aparece

---

## 🔧 Soluciones Comunes

### **Solución 1: Limpiar caché y reinstalar**

```bash
# En Android Studio
Build → Clean Project
Build → Rebuild Project

# Desinstalar la app del dispositivo/emulador
# Volver a instalar
```

### **Solución 2: Verificar autenticación**

Las transacciones solo se leen si estás autenticado:

1. Cierra sesión
2. Vuelve a iniciar sesión
3. Intenta de nuevo

### **Solución 3: Esperar propagación de reglas**

Si acabas de cambiar las reglas de Firestore:
- Espera 2-3 minutos
- Cierra la app completamente
- Vuelve a abrirla

---

## 📋 Checklist de Verificación

- [ ] Las transacciones aparecen en Firebase Console (colección "transactions")
- [ ] Las reglas de Firestore están en modo permisivo (`allow read, write: if true`)
- [ ] Las reglas fueron publicadas hace más de 2 minutos
- [ ] Los campos tienen los nombres correctos (userId, userName, etc.)
- [ ] El userId en las transacciones coincide con mi userId de usuario
- [ ] Estoy iniciado sesión en la app
- [ ] Logcat muestra "Documentos encontrados: X" con X > 0
- [ ] La app fue reinstalada después de cambiar código

---

## 🆘 Qué Enviar si Nada Funciona

Si después de todo esto sigue sin funcionar, envía:

1. **Captura de pantalla de Firebase Console** mostrando:
   - La colección "transactions"
   - Un documento abierto mostrando todos los campos

2. **Log de Logcat** completo desde que abres "Historial" incluyendo:
   - Todos los mensajes con 📊 DEBUG
   - Todos los mensajes con ❌ DEBUG
   - Cualquier error o excepción

3. **Respuesta a estas preguntas:**
   - ¿Eres coordinador o team leader?
   - ¿Cuántas transacciones has hecho?
   - ¿Aparecen en Firebase Console?
   - ¿Qué mensaje exacto ves en la app? (ej: "No hay transacciones", "Cargando...", etc.)

---

## 💡 Tip: Verificar en Tiempo Real

Mantén abierta la Firebase Console mientras usas la app:

1. Abre Firebase Console → Firestore Database
2. Deja la ventana abierta en la colección "transactions"
3. En la app, haz un depósito o gasto
4. **Actualiza** la página de Firebase Console (F5)
5. Verifica si aparece el nuevo documento

Si NO aparece instantáneamente:
- Hay un error al guardar
- Revisa Logcat para ver el error exacto

---

**Nota**: Con los logs de debug que agregué, ahora podrás ver EXACTAMENTE dónde está fallando. Ejecuta la app, ve al historial, y revisa Logcat para ver los mensajes de debug.





