# Cambios en la Estructura de Datos - Reporte Enlace Ericsson Tigo

## Contexto

Se realizaron modificaciones importantes en la estructura de guardado de datos en Firebase para el reporte **ReporteEnlaceEricssonTigo**. El sistema ahora soporta múltiples antenas y ODUs de forma dinámica, en lugar de tener campos fijos.

---

## 🔄 CAMBIOS PRINCIPALES

### 1. Nuevos Campos en la Raíz del Documento

**NUEVOS CAMPOS AGREGADOS:**
- `cantidadAntenas` (Integer): Cantidad de antenas seleccionadas (1-4)
- `cantidadOdus` (Integer): Cantidad de ODUs seleccionadas (1-8)

Estos campos se guardan en la raíz del documento y determinan cuántos campos de antenas/ODUs existen en las secciones `SiteATorre` y `SiteBTorre`.

---

## 📋 CAMBIOS EN SECCIÓN SiteATorre y SiteBTorre

### ANTES (Estructura Antigua - Campos Fijos)

Los campos de antenas y ODUs eran **fijos** y **sin numeración**:

```json
{
  "SiteATorre": {
    "lineaVista": "url",
    "etiquetadoAntena": "url",
    "fijacionAntena": "url",           // ❌ SIN número
    "SerieAntena": "url",               // ❌ SIN número
    "conexionOdu": "url",               // ❌ SIN número, minúscula
    "etiquetaRadio": "url",             // ❌ SIN número
    "serieOdu1": "url",                 // ❌ Solo había serieOdu1
    "aterrizajeOdu": "url",             // ❌ SIN número
    "aterrizajeOduPlatina": "url",      // Campo adicional que existía
    "etiquetaCableCoax": "url",
    "groundingKit": "url",
    "barraTierraGroundingKit": "url",
    "verticeAntenaTorre": "url",
    "sitioGeneral": "url"
  }
}
```

**Limitaciones:**
- Solo 1 antena (fijacionAntena, SerieAntena)
- Solo 1 ODU (conexionOdu, etiquetaRadio, serieOdu1, aterrizajeOdu)
- Campos sin numeración

---

### AHORA (Estructura Nueva - Campos Dinámicos)

Los campos ahora son **dinámicos** y **numerados** según la cantidad seleccionada:

```json
{
  "cantidadAntenas": 2,  // NUEVO: Cantidad seleccionada
  "cantidadOdus": 4,     // NUEVO: Cantidad seleccionada
  
  "SiteATorre": {
    "lineaVista": "url",
    "etiquetadoAntena": "url",
    
    // ANTENAS (dinámicas, hasta 4)
    "fijacionAntena1": "url",    // ✅ CON número
    "SerieAntena1": "url",        // ✅ CON número
    "fijacionAntena2": "url",     // ✅ NUEVO: Segunda antena
    "SerieAntena2": "url",        // ✅ NUEVO: Segunda antena
    // ... hasta fijacionAntena4 y SerieAntena4
    
    // ODUs (dinámicas, hasta 8)
    "ConexionOdu1": "url",        // ✅ CON número, mayúscula
    "etiquetaRadio1": "url",      // ✅ CON número
    "serieOdu1": "url",           // ✅ Ya existía, ahora puede haber más
    "aterrizajeOdu1": "url",      // ✅ CON número
    "ConexionOdu2": "url",        // ✅ NUEVO: Segunda ODU
    "etiquetaRadio2": "url",      // ✅ NUEVO: Segunda ODU
    "serieOdu2": "url",           // ✅ NUEVO: Segunda ODU
    "aterrizajeOdu2": "url",      // ✅ NUEVO: Segunda ODU
    // ... hasta ConexionOdu8, etiquetaRadio8, serieOdu8, aterrizajeOdu8
    
    // Campos comunes (sin cambios)
    "etiquetaCableCoax": "url",
    "groundingKit": "url",
    "barraTierraGroundingKit": "url",
    "verticeAntenaTorre": "url",
    "sitioGeneral": "url"
  },
  
  "SiteBTorre": {
    // Misma estructura que SiteATorre
    // ...
  }
}
```

**Mejoras:**
- Hasta 4 antenas (fijacionAntena1-4, SerieAntena1-4)
- Hasta 8 ODUs (ConexionOdu1-8, etiquetaRadio1-8, serieOdu1-8, aterrizajeOdu1-8)
- Campos numerados para identificar cada antena/ODU

---

## 📊 TABLA DE MAPEO COMPLETO

### Campos de Antenas

| Antes (RAN Antiguo) | Ahora (RAN Nuevo) | Nota |
|---------------------|-------------------|------|
| `fijacionAntena` | `fijacionAntena1` | Primera antena (siempre existe) |
| `SerieAntena` | `SerieAntena1` | Primera antena (siempre existe) |
| ❌ No existía | `fijacionAntena2` | Segunda antena (si cantidadAntenas >= 2) |
| ❌ No existía | `SerieAntena2` | Segunda antena (si cantidadAntenas >= 2) |
| ❌ No existía | `fijacionAntena3` | Tercera antena (si cantidadAntenas >= 3) |
| ❌ No existía | `SerieAntena3` | Tercera antena (si cantidadAntenas >= 3) |
| ❌ No existía | `fijacionAntena4` | Cuarta antena (si cantidadAntenas = 4) |
| ❌ No existía | `SerieAntena4` | Cuarta antena (si cantidadAntenas = 4) |

### Campos de ODUs

| Antes (RAN Antiguo) | Ahora (RAN Nuevo) | Nota |
|---------------------|-------------------|------|
| `conexionOdu` | `ConexionOdu1` | Primera ODU (mayúscula, con número) |
| `etiquetaRadio` | `etiquetaRadio1` | Primera ODU (con número) |
| `serieOdu1` | `serieOdu1` | Primera ODU (ya tenía número) |
| `aterrizajeOdu` | `aterrizajeOdu1` | Primera ODU (con número) |
| ❌ No existía | `ConexionOdu2` | Segunda ODU (si cantidadOdus >= 2) |
| ❌ No existía | `etiquetaRadio2` | Segunda ODU (si cantidadOdus >= 2) |
| ❌ No existía | `serieOdu2` | Segunda ODU (si cantidadOdus >= 2) |
| ❌ No existía | `aterrizajeOdu2` | Segunda ODU (si cantidadOdus >= 2) |
| ❌ No existía | `ConexionOdu3` a `ConexionOdu8` | ODUs 3-8 (si cantidadOdus >= 3-8) |
| ❌ No existía | `etiquetaRadio3` a `etiquetaRadio8` | ODUs 3-8 (si cantidadOdus >= 3-8) |
| ❌ No existía | `serieOdu3` a `serieOdu8` | ODUs 3-8 (si cantidadOdus >= 3-8) |
| ❌ No existía | `aterrizajeOdu3` a `aterrizajeOdu8` | ODUs 3-8 (si cantidadOdus >= 3-8) |

### Campos que NO Cambiaron

Estos campos se mantienen **exactamente igual** en ambas estructuras:
- `lineaVista`
- `etiquetadoAntena`
- `etiquetaCableCoax`
- `groundingKit`
- `barraTierraGroundingKit`
- `verticeAntenaTorre`
- `sitioGeneral`
- `aterrizajeOduPlatina` (si existía antes)

---

## 🔍 CAMBIOS EN NOMENCLATURA

### Cambios de Mayúsculas/Minúsculas

| Antes | Ahora | Cambio |
|-------|-------|--------|
| `conexionOdu` | `ConexionOdu1` | Mayúscula en "Conexion" + número |

---

## 📝 ESTRUCTURA DE GUARDADO

### Estructura Antigua (Documento en Firestore)

```json
{
  "DatosGenerales": {
    "SitioA": "string",
    "SitioB": "string"
  },
  "SiteATorre": {
    "fijacionAntena": "url",
    "SerieAntena": "url",
    "conexionOdu": "url",
    "etiquetaRadio": "url",
    "serieOdu1": "url",
    "aterrizajeOdu": "url",
    // ... otros campos
  },
  "SiteBTorre": {
    // Misma estructura
  },
  "Generales": { ... },
  "SiteACapturas": { ... },
  "SiteBCapturas": { ... },
  "SiteAPiso": { ... },
  "SiteBPiso": { ... }
}
```

### Estructura Nueva (Documento en Firestore)

```json
{
  "DatosGenerales": {
    "SitioA": "string",
    "SitioB": "string"
  },
  "cantidadAntenas": 2,  // ⭐ NUEVO
  "cantidadOdus": 4,     // ⭐ NUEVO
  "SiteATorre": {
    "fijacionAntena1": "url",
    "SerieAntena1": "url",
    "fijacionAntena2": "url",
    "SerieAntena2": "url",
    "ConexionOdu1": "url",
    "etiquetaRadio1": "url",
    "serieOdu1": "url",
    "aterrizajeOdu1": "url",
    "ConexionOdu2": "url",
    "etiquetaRadio2": "url",
    "serieOdu2": "url",
    "aterrizajeOdu2": "url",
    // ... hasta cantidadOdus ODUs
    // ... otros campos comunes
  },
  "SiteBTorre": {
    // Misma estructura dinámica
  },
  "Generales": { ... },
  "SiteACapturas": { ... },
  "SiteBCapturas": { ... },
  "SiteAPiso": { ... },
  "SiteBPiso": { ... }
}
```

---

## 🔄 COMPATIBILIDAD HACIA ATRÁS

El sistema actual **mantiene compatibilidad** con reportes antiguos mediante mapeo automático:

- Si encuentra `fijacionAntena` → lo mapea a `fijacionAntena1`
- Si encuentra `SerieAntena` → lo mapea a `SerieAntena1`
- Si encuentra `conexionOdu` → lo mapea a `ConexionOdu1`
- Si encuentra `etiquetaRadio` → lo mapea a `etiquetaRadio1`
- Si encuentra `serieOdu1` → se mantiene igual
- Si encuentra `aterrizajeOdu` → lo mapea a `aterrizajeOdu1`

**IMPORTANTE:** Para el sistema de exportación, debes manejar **ambas estructuras**:
1. **Estructura antigua:** Buscar campos sin número primero
2. **Estructura nueva:** Buscar campos numerados según `cantidadAntenas` y `cantidadOdus`

---

## 📋 INSTRUCCIONES PARA EL SISTEMA DE EXPORTACIÓN

### 1. Leer Campos de Cantidad

**PRIMERO**, lee estos campos de la raíz del documento:
```python
cantidad_antenas = documento.get("cantidadAntenas", 1)  # Default: 1 si no existe
cantidad_odus = documento.get("cantidadOdus", 1)  # Default: 1 si no existe
```

### 2. Leer Campos de Antenas

**Para cada sitio (SiteATorre y SiteBTorre):**

```python
# Intentar leer estructura nueva primero
antenas = []
for i in range(1, cantidad_antenas + 1):
    fijacion = sitio_torre.get(f"fijacionAntena{i}")
    serie = sitio_torre.get(f"SerieAntena{i}")
    if fijacion or serie:
        antenas.append({
            "numero": i,
            "fijacionAntena": fijacion,
            "SerieAntena": serie
        })

# Si no hay antenas numeradas, intentar estructura antigua (compatibilidad)
if not antenas:
    fijacion_antigua = sitio_torre.get("fijacionAntena")
    serie_antigua = sitio_torre.get("SerieAntena")
    if fijacion_antigua or serie_antigua:
        antenas.append({
            "numero": 1,
            "fijacionAntena": fijacion_antigua,
            "SerieAntena": serie_antigua
        })
```

### 3. Leer Campos de ODUs

```python
# Intentar leer estructura nueva primero
odus = []
for i in range(1, cantidad_odus + 1):
    conexion = sitio_torre.get(f"ConexionOdu{i}")
    etiqueta = sitio_torre.get(f"etiquetaRadio{i}")
    serie = sitio_torre.get(f"serieOdu{i}")
    aterrizaje = sitio_torre.get(f"aterrizajeOdu{i}")
    if conexion or etiqueta or serie or aterrizaje:
        odus.append({
            "numero": i,
            "ConexionOdu": conexion,
            "etiquetaRadio": etiqueta,
            "serieOdu": serie,
            "aterrizajeOdu": aterrizaje
        })

# Si no hay ODUs numeradas, intentar estructura antigua (compatibilidad)
if not odus:
    conexion_antigua = sitio_torre.get("conexionOdu")  # minúscula
    etiqueta_antigua = sitio_torre.get("etiquetaRadio")
    serie_antigua = sitio_torre.get("serieOdu1")
    aterrizaje_antigua = sitio_torre.get("aterrizajeOdu")
    if conexion_antigua or etiqueta_antigua or serie_antigua or aterrizaje_antigua:
        odus.append({
            "numero": 1,
            "ConexionOdu": conexion_antigua,  # Nota: convertir a mayúscula si es necesario
            "etiquetaRadio": etiqueta_antigua,
            "serieOdu": serie_antigua,
            "aterrizajeOdu": aterrizaje_antigua
        })
```

### 4. Renderizar en PDF

- **Para Antenas:** Renderiza hasta `cantidad_antenas` antenas (máximo 4)
- **Para ODUs:** Renderiza hasta `cantidad_odus` ODUs (máximo 8)
- **Mantén las coordenadas:** Si antes había 1 antena en posición X, ahora la primera antena va en la misma posición X, y las adicionales en posiciones siguientes
- **Mantén las coordenadas:** Si antes había 1 ODU en posición Y, ahora la primera ODU va en la misma posición Y, y las adicionales en posiciones siguientes

---

## ✅ CHECKLIST DE CAMBIOS PARA EL SISTEMA DE EXPORTACIÓN

- [ ] Leer campo `cantidadAntenas` del documento (default: 1)
- [ ] Leer campo `cantidadOdus` del documento (default: 1)
- [ ] Buscar campos de antenas con numeración: `fijacionAntena1`, `SerieAntena1`, etc.
- [ ] Si no existen campos numerados, buscar campos antiguos: `fijacionAntena`, `SerieAntena`
- [ ] Buscar campos de ODUs con numeración: `ConexionOdu1`, `etiquetaRadio1`, `serieOdu1`, `aterrizajeOdu1`, etc.
- [ ] Si no existen campos numerados, buscar campos antiguos: `conexionOdu`, `etiquetaRadio`, `serieOdu1`, `aterrizajeOdu`
- [ ] Renderizar hasta `cantidadAntenas` antenas en el PDF (máximo 4)
- [ ] Renderizar hasta `cantidadOdus` ODUs en el PDF (máximo 8)
- [ ] Mantener coordenadas del PDF para la primera antena/ODU
- [ ] Ajustar layout para mostrar múltiples antenas/ODUs si existen

---

## 🎯 RESUMEN DE CAMBIOS

| Aspecto | Antes | Ahora |
|---------|-------|-------|
| **Cantidad máxima de antenas** | 1 (fijo) | 4 (configurable) |
| **Cantidad máxima de ODUs** | 1 (fijo) | 8 (configurable) |
| **Nomenclatura antenas** | Sin número | Con número (1-4) |
| **Nomenclatura ODUs** | Sin número (excepto serieOdu1) | Con número (1-8) |
| **Campo conexionOdu** | Minúscula | Mayúscula (ConexionOdu) |
| **Campos de cantidad** | No existían | `cantidadAntenas`, `cantidadOdus` |
| **Estructura** | Fija | Dinámica según cantidad |

---

**¿Tienes alguna duda sobre los cambios o necesitas más detalles sobre algún campo específico?**


