# 📊 Guía de Exportación de Reportes

## Funcionalidad de Exportación Implementada ✅

La app ahora permite exportar reportes detallados de ingresos y egresos en dos formatos:
- **📄 PDF**: Perfecto para imprimir y presentaciones profesionales
- **📊 CSV**: Ideal para abrir en Excel/Google Sheets y hacer análisis

---

## 🎯 ¿Quién puede exportar qué?

### **Coordinador:**
- ✅ Puede exportar el reporte de **cualquier trabajador**
- ✅ Accede desde la pantalla de "Detalle del Trabajador"
- ✅ Ve todos los ingresos (depósitos) y egresos (gastos) del trabajador seleccionado

### **Team Leader/Trabajador:**
- ✅ Puede exportar **su propio reporte**
- ✅ Accede desde "Historial de Transacciones"
- ✅ Ve todos sus depósitos recibidos y gastos realizados

---

## 📱 Cómo Usar la Exportación

### **Como Coordinador:**

1. **Desde la Pantalla Principal:**
   - Verás la lista de trabajadores
   - Haz clic en el trabajador que quieres revisar

2. **En la Pantalla de Detalle del Trabajador:**
   - Verás el balance actual del trabajador
   - Total depositado vs. gastado
   - Historial completo de transacciones

3. **Exportar el Reporte:**
   - Haz clic en el ícono **📤 Compartir** (arriba a la derecha)
   - Se abrirá un diálogo con 2 opciones:
     - **CSV (Excel)**: Para abrir en Excel/Sheets
     - **PDF**: Para imprimir o compartir como documento

4. **Compartir/Guardar:**
   - Después de generar el reporte, verás opciones para:
     - WhatsApp, Email, Drive, etc.
     - Guardar en el dispositivo
     - Imprimir

### **Como Team Leader:**

1. **Desde la Pantalla Principal:**
   - Haz clic en el ícono **ℹ️ Historial** (arriba a la derecha)

2. **En el Historial de Transacciones:**
   - Verás todas tus transacciones
   - Depósitos recibidos
   - Gastos realizados

3. **Exportar Tu Reporte:**
   - Haz clic en el ícono **📤 Compartir** (arriba a la derecha)
   - Selecciona el formato: CSV o PDF
   - Comparte o guarda tu reporte

---

## 📄 ¿Qué Incluye el Reporte?

### **Información General:**
- 👤 Nombre del trabajador
- 📧 Email
- 📅 Fecha del reporte
- 💰 Balance actual

### **Resumen:**
- **Total Depositado**: Suma de todos los depósitos recibidos
- **Total Gastado**: Suma de todos los gastos realizados
- **Balance Actual**: Diferencia entre depósitos y gastos

### **Detalle de Transacciones:**
Cada transacción incluye:
- 📅 **Fecha y hora**: Cuándo se realizó
- 🏷️ **Tipo**: Depósito o Gasto
- 💵 **Categoría**: Combustible, Hospedaje, Alimentación, etc.
- 💰 **Monto**: Cantidad depositada o gastada
- 🧾 **Número de Factura**: (si aplica)
- 📝 **Descripción**: Detalles adicionales
- 💳 **Balance Después**: Balance resultante después de esa transacción

---

## 📊 Formato CSV (Excel)

### Ventajas:
- ✅ Fácil de abrir en Excel/Google Sheets
- ✅ Permite hacer cálculos y análisis personalizados
- ✅ Crear gráficas
- ✅ Filtrar y ordenar datos
- ✅ Archivo pequeño, fácil de enviar

### Ejemplo de Contenido:
```
Fecha,Tipo,Categoría,Monto,Número de Factura,Descripción,Balance Después
"10/01/2025 10:30","Depósito","N/A","200.0","","","200.0"
"10/01/2025 15:45","Gasto","Combustible","40.0","FAC001","","160.0"
"11/01/2025 09:20","Gasto","Hospedaje","30.0","FAC002","Hotel XYZ","130.0"

RESUMEN
"Total Depositado","200.0"
"Total Gastado","70.0"
"Balance Actual","130.0"
```

---

## 📄 Formato PDF

### Ventajas:
- ✅ Profesional y listo para imprimir
- ✅ Formato fijo, no se puede modificar accidentalmente
- ✅ Ideal para reportes oficiales
- ✅ Fácil de compartir por email
- ✅ Se puede firmar digitalmente

### Contenido:
- **Encabezado**: Título del reporte
- **Información del Trabajador**: Nombre, email, fecha
- **Resumen Ejecutivo**: Totales en recuadros destacados
- **Tabla de Transacciones**: Todas las transacciones en formato tabla
- **Paginación automática**: Si hay muchas transacciones, se generan múltiples páginas

---

## 📂 ¿Dónde se Guardan los Reportes?

Los archivos se guardan temporalmente en:
```
/Android/data/com.example.telecomtechnologies/files/Documents/
```

Nombre del archivo:
```
Reporte_NombreDelTrabajador_20250114_153045.pdf
Reporte_NombreDelTrabajador_20250114_153045.csv
```

**Nota**: Los archivos se pueden mover a cualquier carpeta usando el diálogo de compartir.

---

## 🔄 Casos de Uso

### **1. Auditoría Mensual:**
- Coordinador exporta reporte de cada trabajador al fin de mes
- Formato PDF para archivar
- Formato CSV para análisis en Excel

### **2. Solicitud de Más Fondos:**
- Trabajador exporta su reporte
- Muestra que el balance está bajo
- Envía por WhatsApp o Email al coordinador

### **3. Verificación Personal:**
- Trabajador exporta CSV
- Abre en Excel
- Verifica que todos los gastos están correctos
- Compara con sus facturas físicas

### **4. Reporte de Proyecto:**
- Coordinador exporta PDF de todos los trabajadores
- Presenta cuánto se gastó en total
- Desglose por categorías (combustible, hospedaje, etc.)

---

## 💡 Consejos y Recomendaciones

### **Para Coordinadores:**
1. 📅 Exporta reportes al final de cada semana/mes
2. 💾 Guarda los PDFs como respaldo
3. 📊 Usa los CSV para crear dashboards en Excel
4. 🔍 Revisa transacciones sospechosas o fuera de lo común

### **Para Trabajadores:**
1. 📋 Exporta tu reporte antes de solicitar más fondos
2. ✅ Verifica que todas tus facturas estén registradas
3. 💰 Compara el balance de la app con tus cálculos
4. 🧾 Guarda los reportes como comprobantes

---

## ❓ Preguntas Frecuentes

### **¿Puedo editar el CSV después de exportarlo?**
Sí, puedes abrirlo en Excel/Sheets y hacer cualquier modificación. Sin embargo, la versión en la app permanece sin cambios.

### **¿El PDF se puede imprimir?**
Sí, el PDF está optimizado para impresión en papel tamaño A4.

### **¿Qué pasa si no tengo transacciones?**
El botón de exportar estará deshabilitado hasta que haya al menos una transacción.

### **¿Puedo exportar solo ciertas fechas?**
En la versión actual, se exportan todas las transacciones. Puedes filtrar por fecha después en Excel si usas CSV.

### **¿Los archivos ocupan mucho espacio?**
No, son muy livianos:
- CSV: ~5-20 KB por 100 transacciones
- PDF: ~50-100 KB por página

### **¿Necesito internet para exportar?**
No, la exportación funciona sin internet. Solo necesitas internet para compartir por WhatsApp/Email.

---

## 🚀 Próximas Mejoras (Sugerencias)

Funcionalidades que se podrían agregar en el futuro:
- 📅 Filtrar por rango de fechas
- 📊 Gráficas en el PDF (pastel, barras)
- 📧 Envío automático por email cada mes
- 🔔 Recordatorio para exportar reportes
- 📱 Exportar desde la pantalla principal
- 🎨 Personalizar el diseño del PDF (logo, colores)

---

## ✅ Checklist de Exportación

Antes de compartir un reporte, verifica:
- [ ] Los montos son correctos
- [ ] Todas las transacciones están incluidas
- [ ] Los números de factura están completos
- [ ] El balance final coincide con la app
- [ ] El nombre del archivo es descriptivo
- [ ] El formato es el adecuado (CSV para análisis, PDF para reportes)

---

**¡Listo!** Ahora puedes exportar y compartir reportes detallados de forma profesional. 📊✨


