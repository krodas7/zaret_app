# 📅 Sistema de Cierre Mensual

## 🎯 ¿Qué es el Cierre Mensual?

El sistema de cierre mensual permite:
- ✅ **Cerrar cada mes** y generar un resumen
- ✅ **Transferir el balance** (a favor o en contra) al siguiente mes
- ✅ **Ver reportes de meses anteriores**
- ✅ **Exportar PDFs/CSV de cualquier mes pasado**
- ✅ **Mantener histórico completo** de todos los periodos

---

## 🔄 ¿Cómo Funciona?

### **Ejemplo Práctico:**

#### **Mes 1 (Enero 2025):**
- Balance inicial: **$0**
- Depósitos recibidos: **$500**
- Gastos realizados: **$350**
- **Balance final: $150**

#### **Cierre de Mes:**
Al cerrar Enero:
1. Se guarda el resumen del mes
2. Se crea una transacción especial "Balance Inicial" para Febrero
3. El balance de $150 pasa automáticamente a Febrero

#### **Mes 2 (Febrero 2025):**
- Balance inicial: **$150** ⬅️ (arrastrado de Enero)
- Depósitos recibidos: **$300**
- Gastos realizados: **$400**
- **Balance final: $50**

Y así sucesivamente cada mes...

---

## 📱 Cómo Usar el Sistema

### **1️⃣ Acceder a Reportes Mensuales**

Desde la **pantalla principal**:
1. Verás un botón **"Reportes Mensuales y Cierres"**
2. Haz clic para acceder

### **2️⃣ Hacer el Cierre del Mes Actual**

En la pantalla de **Reportes Mensuales**:

1. En la parte superior verás una tarjeta azul:
   ```
   🔒 Cierre de Mes
   Finaliza el periodo actual y transfiere el balance al siguiente mes
   [Cerrar Mes]
   ```

2. Haz clic en **"Cerrar Mes"**

3. Aparecerá un diálogo de confirmación:
   - Muestra tu **balance actual**
   - Explica que el balance se transferirá al siguiente mes
   - Botones: **"Confirmar Cierre"** o **"Cancelar"**

4. Haz clic en **"Confirmar Cierre"**

5. ✅ **El sistema automáticamente:**
   - Calcula total depositado del mes
   - Calcula total gastado del mes
   - Calcula balance final
   - Guarda el cierre en Firestore
   - Crea una transacción "Balance Inicial" para el siguiente mes
   - Transfiere el balance

### **3️⃣ Ver Meses Anteriores**

Después de hacer cierres, verás la lista de **"Periodos Anteriores"**:

Cada tarjeta muestra:
- 📅 **Nombre del mes** (ej: "Enero 2025")
- 📊 **Balance Inicial** y **Balance Final**
- 💰 **Total Depositado** y **Total Gastado**
- 📈 **Cantidad de transacciones**

**Haz clic en cualquier mes** para:
- Ver las transacciones de ese mes específico
- Exportar el reporte de ese mes

### **4️⃣ Exportar Mes Específico**

Para exportar un mes anterior:

1. En la lista de periodos, haz clic en el **ícono 📤** del mes que quieres
2. O haz clic en la tarjeta del mes y luego en el botón exportar
3. Selecciona **CSV** o **PDF**
4. ¡Listo! Se genera el reporte SOLO de ese mes

---

## 📊 ¿Qué se Guarda en cada Cierre?

Cada cierre mensual guarda:

```
📅 Periodo: Enero 2025
💰 Balance Inicial: $0.00
💰 Balance Final: $150.00
💵 Total Depositado: $500.00
💸 Total Gastado: $350.00
📝 Cantidad de Transacciones: 15
🔒 Estado: Cerrado
📆 Fecha de Cierre: 31/01/2025 23:59
```

---

## 🎯 Casos de Uso

### **Caso 1: Balance Positivo (A Favor)**

**Enero:**
- Depositos: $500
- Gastos: $300
- Balance final: **+$200** ✅

**Al cerrar Enero:**
- Se transfieren **$200** a Febrero
- Febrero empieza con $200

### **Caso 2: Balance Negativo (En Contra)**

**Febrero:**
- Balance inicial: $200
- Depositos: $100
- Gastos: $400
- Balance final: **-$100** ⚠️

**Al cerrar Febrero:**
- Se transfieren **-$100** a Marzo
- Marzo empieza con -$100 (deuda)

### **Caso 3: Balance Cero**

**Marzo:**
- Balance inicial: -$100
- Depositos: $300
- Gastos: $200
- Balance final: **$0** 

**Al cerrar Marzo:**
- Se transfieren **$0** a Abril
- Abril empieza en $0

---

## 🔐 Reglas del Sistema

### **1. No se puede cerrar el mismo mes dos veces**
Si intentas cerrar un mes ya cerrado:
```
❌ Error: Este periodo ya fue cerrado el 31/01/2025
```

### **2. Cierre cronológico**
Recomendamos cerrar los meses en orden (Enero, Febrero, Marzo...), pero no es obligatorio.

### **3. Transacciones después del cierre**
Después de cerrar un mes:
- ✅ Puedes seguir viendo las transacciones
- ✅ Puedes exportar el reporte
- ❌ No puedes agregar nuevas transacciones a ese periodo (todas las nuevas van al periodo actual)

### **4. Balance Forward automático**
Al cerrar un mes, se crea automáticamente una transacción especial:
```
Tipo: Balance Inicial (📊)
Monto: $150.00
Descripción: "Balance arrastrado de 2025-01"
Referencia: CIERRE-2025-01
```

Esta transacción aparece como el **primer movimiento del siguiente mes**.

---

## 📂 Estructura en Firestore

### Colección `monthly_periods`:
```json
{
  "id": "userId-2025-01",
  "userId": "abc123",
  "period": "2025-01",
  "openingBalance": 0.0,
  "closingBalance": 150.0,
  "totalDeposits": 500.0,
  "totalExpenses": 350.0,
  "transactionCount": 15,
  "isClosed": true,
  "closedAt": 1706745600000,
  "createdAt": 1706745600000
}
```

### Transacciones con periodo:
```json
{
  "id": "trans123",
  "type": "EXPENSE",
  "userId": "abc123",
  "amount": 40.0,
  "period": "2025-01",  // ← Nuevo campo
  ...
}
```

### Transacción de Balance Forward:
```json
{
  "id": "bal456",
  "type": "BALANCE_FORWARD",  // ← Nuevo tipo
  "userId": "abc123",
  "amount": 150.0,
  "period": "2025-02",
  "description": "Balance arrastrado de 2025-01",
  "invoiceNumber": "CIERRE-2025-01"
}
```

---

## 💡 Recomendaciones

### **¿Cuándo hacer el cierre?**

**Opción 1: Al final del mes calendario**
- El último día del mes
- Ejemplo: 31 de Enero, 28/29 de Febrero, etc.

**Opción 2: Periodo personalizado**
- Cada 15 días
- Cada fin de proyecto
- Según tus necesidades

### **Antes de cerrar:**

✅ **Checklist:**
- [ ] Todas las facturas están registradas
- [ ] Todos los gastos tienen comprobante
- [ ] El balance coincide con lo esperado
- [ ] Exportaste el reporte del mes
- [ ] Guardaste una copia del PDF

### **Después de cerrar:**

1. ✅ Exporta el PDF del mes cerrado (para archivo)
2. ✅ Guarda el archivo en Drive/cloud
3. ✅ Verifica que el balance inicial del nuevo mes sea correcto
4. ✅ Continúa operando normalmente

---

## 📊 Reportes de Meses Anteriores

### **Ver un mes específico:**

1. Ve a **"Reportes Mensuales y Cierres"**
2. En **"Periodos Anteriores"**, verás todos los meses cerrados:
   ```
   📅 Febrero 2025
   Balance Inicial: $150.00
   Balance Final: $50.00
   Depositado: $300 | Gastado: $400
   15 transacciones
   [📤]
   ```

3. **Haz clic en una tarjeta** para ver las transacciones de ese mes
4. **Haz clic en 📤** para exportar el reporte de ese mes

### **Exportar mes anterior:**

El reporte exportado incluirá:
- ✅ SOLO las transacciones de ese mes
- ✅ Balance inicial del mes
- ✅ Balance final del mes
- ✅ Totales del mes
- ✅ Información del periodo

---

## 🎨 Interfaz de Usuario

### **Pantalla de Reportes Mensuales**

```
┌─────────────────────────────────────┐
│ ← Reportes Mensuales                │
├─────────────────────────────────────┤
│                                     │
│  🔒 Cierre de Mes                   │
│  Finaliza el periodo actual...      │
│                    [Cerrar Mes]     │
│                                     │
├─────────────────────────────────────┤
│  Periodos Anteriores                │
│                                     │
│  📅 Febrero 2025             📤     │
│  Balance: $150 → $50                │
│  Depositado: $300 | Gastado: $400   │
│  15 transacciones                   │
│                                     │
│  📅 Enero 2025               📤     │
│  Balance: $0 → $150                 │
│  Depositado: $500 | Gastado: $350   │
│  20 transacciones                   │
│                                     │
└─────────────────────────────────────┘
```

---

## 🔍 Ventajas del Sistema

### **Para el Coordinador:**
1. ✅ **Control mensual** de cada trabajador
2. ✅ **Comparar periodos**: ver si gasta más o menos cada mes
3. ✅ **Auditoría clara**: reportes separados por mes
4. ✅ **Histórico completo**: nunca pierdes información
5. ✅ **Reportes profesionales**: un PDF por mes

### **Para el Trabajador:**
1. ✅ **Claridad**: saber exactamente cuánto gastaste cada mes
2. ✅ **Verificación**: comparar con tus registros personales
3. ✅ **Transparencia**: balance inicial siempre visible
4. ✅ **Comprobantes**: exportar reportes mensuales
5. ✅ **Control**: ver tu historial completo organizado

---

## ⚠️ Importante

### **El cierre NO elimina transacciones**
- Todas las transacciones se mantienen en Firestore
- Solo se marca el periodo como "cerrado"
- Puedes ver el historial completo siempre

### **El cierre es permanente**
- Una vez cerrado, no se puede "abrir" de nuevo
- Asegúrate antes de confirmar

### **Balance en contra (negativo)**
- ✅ El sistema maneja balances negativos
- El siguiente mes empezará con ese balance negativo
- Se mostrará claramente en rojo

---

## 📝 Flujo Completo - Ejemplo Real

### **Enero 2025:**

**Día 5:**
- Coordinador deposita: $200
- Balance: $200

**Día 10:**
- Gasto combustible: $40
- Balance: $160

**Día 15:**
- Gasto hospedaje: $30
- Balance: $130

**Día 20:**
- Coordinador deposita: $100
- Balance: $230

**Día 25:**
- Gasto alimentación: $50
- Balance: $180

**Día 31 (Cierre):**
- Click en "Cerrar Mes"
- ✅ Balance final: **$180**
- ✅ Se crea cierre de Enero
- ✅ Se crea "Balance Inicial $180" para Febrero

---

### **Febrero 2025:**

**Día 1:**
- **Balance inicial automático: $180** 📊
- (transacción de tipo BALANCE_FORWARD)

**Día 5:**
- Gasto transporte: $60
- Balance: $120

**Día 10:**
- Coordinador deposita: $200
- Balance: $320

... y así continúa

---

## 🚀 Empezando a Usar el Sistema

### **Primer Cierre:**

Si es tu primer mes usando la app:

1. **No hagas cierre inmediatamente**
   - Opera normalmente durante todo el mes
   - Registra todos tus movimientos

2. **Al final del mes:**
   - Ve a "Reportes Mensuales y Cierres"
   - Revisa que todo esté correcto
   - Exporta el PDF del mes (para respaldo)
   - Haz clic en "Cerrar Mes"

3. **Siguiente mes:**
   - Verás tu balance inicial
   - Continúa operando normalmente
   - Al final, cierra de nuevo

### **Meses Subsecuentes:**

Cada fin de mes:
1. Exporta PDF del mes actual (opcional pero recomendado)
2. Cierra el mes
3. Verifica que el balance inicial del nuevo mes sea correcto
4. Continúa trabajando

---

## 📊 Ver Reportes de Meses Anteriores

### **Ejemplo: Quieres ver Enero 2025 (estamos en Abril):**

1. Ve a **"Reportes Mensuales y Cierres"**
2. En **"Periodos Anteriores"** verás:
   ```
   📅 Marzo 2025
   📅 Febrero 2025
   📅 Enero 2025  ← Click aquí
   ```
3. Haz clic en **"Enero 2025"**
4. Verás TODAS las transacciones de Enero
5. Haz clic en **📤** para exportar el reporte de Enero

---

## 🎯 Casos de Uso

### **Caso 1: Auditoría Anual**
El coordinador quiere revisar todo el año:
1. Ve a Reportes Mensuales
2. Exporta el PDF de cada mes (Enero, Febrero, Marzo... Diciembre)
3. Tiene 12 PDFs separados, uno por mes
4. Puede compararlos y analizar tendencias

### **Caso 2: Trabajador Solicita Más Fondos**
El trabajador tiene balance bajo:
1. Va a Reportes Mensuales
2. Exporta el PDF del mes actual
3. Se lo envía al coordinador mostrando:
   - Cuánto ha gastado
   - En qué ha gastado
   - Que necesita más fondos

### **Caso 3: Verificación Contable**
Fin de mes, hacer cuadre de caja:
1. Exporta el CSV del mes
2. Ábrelo en Excel
3. Verifica cada transacción con tus facturas físicas
4. Confirma que los totales coincidan
5. Cierra el mes con confianza

### **Caso 4: Historial de Proyecto**
Proyecto duró 6 meses:
1. Exporta los PDFs de los 6 meses
2. Tienes un reporte completo del proyecto
3. Total gastado, categorías, evolución mensual

---

## ⚙️ Configuración Técnica

### **Colección en Firestore:**
- Nombre: `monthly_periods`
- Documentos por usuario: uno por cada mes cerrado
- ID del documento: `{userId}-{periodo}` (ej: `abc123-2025-01`)

### **Campo period en Transactions:**
- Formato: `"2025-01"` (año-mes)
- Se agrega automáticamente a cada transacción
- Permite filtrar por mes

### **Tipo BALANCE_FORWARD:**
- Nuevo tipo de transacción
- Solo se crea automáticamente al cerrar
- Representa el balance arrastrado del mes anterior

---

## 💰 Manejo de Balances Negativos

### **¿Qué pasa si terminas el mes en negativo?**

**Ejemplo:**
- Enero termina con **-$50** (gastaste más de lo depositado)
- Al cerrar Enero:
  - Balance final: -$50
  - Se transfiere a Febrero
- Febrero empieza con **-$50**

**En la app se verá:**
```
📊 Balance Inicial: -$50.00  (en rojo ⚠️)
```

**Solución:**
- El coordinador deposita dinero
- El balance vuelve a positivo

---

## 📈 Estadísticas por Periodo

Cada periodo muestra:

```
┌────────────────────────────┐
│ 📅 Enero 2025              │
│                            │
│ Balance Inicial:  $0.00    │
│ Balance Final:    $150.00  │
│                            │
│ Depositado:  $500.00       │
│ Gastado:     $350.00       │
│                            │
│ 15 transacciones           │
└────────────────────────────┘
```

---

## 🆘 Preguntas Frecuentes

### **¿Puedo cerrar un mes a mitad del mes?**
Sí, puedes cerrar cuando quieras. No tienes que esperar al último día del mes.

### **¿Qué pasa con las transacciones futuras?**
Todas las transacciones futuras irán al periodo actual automáticamente.

### **¿Puedo reabrir un mes cerrado?**
No, el cierre es permanente. Por eso hay confirmación antes de cerrar.

### **¿Puedo modificar transacciones de meses cerrados?**
En la versión actual, no. Los reportes son de solo lectura.

### **¿El cierre afecta el balance actual?**
No, el balance actual permanece igual. Solo se registra el resumen del mes.

### **¿Cuántos meses puedo tener?**
Ilimitados. Puedes tener histórico de años completos.

---

## ✅ Checklist de Cierre Mensual

Antes de cerrar el mes:

- [ ] Todas las facturas del mes están registradas
- [ ] Todos los depósitos están registrados
- [ ] Verificaste el balance actual
- [ ] Exportaste el PDF del mes (respaldo)
- [ ] Confirmaste que los totales son correctos

Después de cerrar:

- [ ] Verificaste que el nuevo mes tiene el balance inicial correcto
- [ ] Guardaste el PDF del mes cerrado
- [ ] El periodo cerrado aparece en "Periodos Anteriores"

---

## 🚀 Próximas Mejoras Sugeridas

- [ ] Cierre automático al fin de mes
- [ ] Notificación recordatoria para cerrar
- [ ] Comparación entre meses (gráficas)
- [ ] Proyección de gastos basada en meses anteriores
- [ ] Exportar múltiples meses en un solo PDF
- [ ] Dashboard con tendencias mensuales

---

**¡El sistema de cierre mensual está completo y listo para usar!** 📅✨

Ahora tienes control total de tus finanzas mes a mes, con histórico completo y reportes profesionales de cada periodo.




