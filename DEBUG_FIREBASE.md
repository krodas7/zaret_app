# Guía de Debug - Firebase Authentication

## ❓ Problema: No reconoce credenciales

### 1. ¿Ya creaste una cuenta en la app?

**IMPORTANTE:** Debes REGISTRARTE primero antes de hacer login.

#### Pasos:
1. Abre la app
2. Haz clic en **"¿No tienes cuenta? Regístrate"**
3. Completa el formulario:
   - Nombre completo
   - Email (ej: `coordinador@test.com`)
   - Contraseña (mínimo 6 caracteres)
   - Rol: Selecciona **Coordinador** o **Team Leader**
4. Haz clic en **"Registrarse"**
5. Ahora sí podrás hacer login con esas credenciales

### 2. Verifica Firebase Console

#### A. Authentication debe estar habilitado:

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Selecciona tu proyecto **"telecom-technologies"**
3. En el menú lateral, ve a **"Authentication"**
4. Haz clic en **"Get Started"** (si no lo has hecho)
5. Ve a la pestaña **"Sign-in method"**
6. Asegúrate que **"Email/Password"** esté **ENABLED** (habilitado)

#### B. Firestore Database debe estar creado:

1. En el menú lateral, ve a **"Firestore Database"**
2. Si no existe, haz clic en **"Create database"**
3. Selecciona **"Start in test mode"** (para desarrollo)
4. Selecciona la región más cercana
5. Haz clic en **"Enable"**

#### C. Cloud Storage debe estar habilitado:

1. En el menú lateral, ve a **"Storage"**
2. Si no está habilitado, haz clic en **"Get Started"**
3. Acepta las reglas por defecto
4. Haz clic en **"Done"**

### 3. Errores comunes y soluciones

#### Error: "The email address is badly formatted"
- **Solución:** Usa un email válido (ej: `usuario@ejemplo.com`)

#### Error: "The password is invalid or the user does not have a password"
- **Solución:** Si es tu primer login, primero REGÍSTRATE
- El usuario aún no existe en Firebase

#### Error: "The email address is already in use by another account"
- **Solución:** Ese email ya fue registrado, usa la pantalla de LOGIN (no registro)

#### Error: "Password should be at least 6 characters"
- **Solución:** Usa una contraseña de mínimo 6 caracteres

#### Error: "PERMISSION_DENIED"
- **Solución:** Ve a Firestore Rules y asegúrate de estar en modo test:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.time < timestamp.date(2025, 12, 31);
    }
  }
}
```

### 4. Cómo ver los errores en Android Studio

1. Abre el panel **"Logcat"** en la parte inferior
2. Filtra por: **"FirebaseAuth"** o **"Exception"**
3. Copia el error completo y búscalo

### 5. Verificar que la app se conecte a Firebase

Agrega estos logs temporales en `AuthRepository.kt`:

```kotlin
suspend fun signIn(email: String, password: String): Result<User> {
    return try {
        println("🔐 Intentando login con: $email")
        val result = auth.signInWithEmailAndPassword(email, password).await()
        println("✅ Login exitoso!")
        // ... resto del código
    } catch (e: Exception) {
        println("❌ Error en login: ${e.message}")
        Result.failure(e)
    }
}
```

### 6. Test rápido

Prueba crear una cuenta con estos datos:

**Coordinador:**
- Email: `coordinador@test.com`
- Password: `123456`
- Nombre: `Juan Pérez`
- Rol: `Coordinador`

**Team Leader:**
- Email: `trabajador@test.com`
- Password: `123456`
- Nombre: `María González`
- Rol: `Team Leader`

### 7. Ver usuarios en Firebase Console

Después de registrarte, verifica que el usuario se creó:

1. Ve a **Authentication → Users**
2. Deberías ver tu usuario con el email que registraste
3. También ve a **Firestore Database → users**
4. Deberías ver un documento con el ID del usuario

### 8. Reinstalar la app

Si todo lo anterior falla:

1. Desinstala la app del dispositivo/emulador
2. Limpia el proyecto:
   ```bash
   ./gradlew clean
   ```
3. Vuelve a instalar y prueba

### 9. Verificar conexión a Internet

- El emulador/dispositivo debe tener internet
- Firebase requiere conexión para autenticar

### 10. Package Name correcto

Verifica que el package name coincida:
- En `google-services.json`: `"package_name": "com.example.telecomtechnologies"`
- En `app/build.gradle.kts`: `applicationId = "com.example.telecomtechnologies"`
- Ambos deben ser **idénticos**

---

## 🆘 Si nada funciona

Comparte el error exacto que aparece en Logcat y te ayudaré a resolverlo.





