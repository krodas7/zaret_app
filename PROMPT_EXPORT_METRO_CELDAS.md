# Prompt para Exportación de Reportes Metro Celdas

## Contexto

Tengo un programa que genera PDFs exportando reportes desde Firebase. Actualmente funciona para **Instalación Nokia RAN** y necesito replicarlo para **Instalación Nokia Metro Celdas**.

## Instrucciones

Replica todos los archivos y funcionalidades del programa de exportación de RAN, pero ahora para Metro Celdas, aplicando los siguientes cambios:

---

## 🔄 CAMBIOS PRINCIPALES

### 1. Colección de Firestore

**ANTES (RAN):**
- Colección: `InstalacionesRanSetar`

**AHORA (Metro Celdas):**
- Colección: `InstalacionesNokiaMetroCeldas`

---

## 📋 MAPEO DE DATOS GENERALES

Los siguientes campos se mantienen igual (mismo nombre en Firestore):
- `nombre`
- `region`
- `latitud`
- `longitud`
- `tipoSitio`
- `tipoTorre`
- `equipmentType`
- `siteModel`
- `vendor` (siempre será "NOKIA")
- `fecha`
- `comentarioEnergia`

**CAMBIOS EN DATOS GENERALES:**

| Campo RAN (Antes) | Campo Metro Celdas (Ahora) | Nota |
|-------------------|---------------------------|------|
| `alturaAntenas` | `alturaAntena` | Singular, no plural |
| `azimuthS1` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| `azimuthS2` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| `azimuthS3` | ❌ **ELIMINAR** | No existe en Metro Celdas |

**IMPORTANTE:** En el PDF, elimina las secciones/posiciones donde se mostraban los campos `azimuthS1`, `azimuthS2`, `azimuthS3`. Si había una sección de "Información Técnica" con estos campos, solo deja `alturaAntena`.

---

## 🔧 MAPEO DE EQUIPOS TÉCNICOS

**ANTES (RAN):** 10 equipos técnicos
- `sector1` → {descripcion, modelo, serial}
- `sector2` → {descripcion, modelo, serial}
- `sector3` → {descripcion, modelo, serial}
- `sfpS11` → {descripcion, modelo, serial}
- `sfpS12` → {descripcion, modelo, serial}
- `sfpS21` → {descripcion, modelo, serial}
- `sfpS22` → {descripcion, modelo, serial}
- `sfpS31` → {descripcion, modelo, serial}
- `sfpS32` → {descripcion, modelo, serial}
- `FPFH` → {descripcion, modelo, serial}

**AHORA (Metro Celdas):** 6 equipos técnicos
- `Antena` → {descripcion, modelo, serial}
- `Radio5g` → {descripcion, modelo, serial}
- `Radio4g` → {descripcion, modelo, serial}
- `FPFH` → {descripcion, modelo, serial}
- `COM` → {descripcion, modelo, serial}
- `BATERIA` → {descripcion, modelo, serial}

**INSTRUCCIONES:**
- Reduce la sección de equipos técnicos de 10 a 6 equipos
- Reemplaza los nombres de los equipos según el mapeo anterior
- Mantén la misma estructura de datos (descripcion, modelo, serial)
- **Respetar las coordenadas del PDF:** Si los equipos estaban en posiciones específicas, ajusta el layout para que los 6 equipos queden bien distribuidos, pero mantén las coordenadas base del área de equipos técnicos

---

## 📸 MAPEO DE FOTOGRAFÍAS

**ANTES (RAN):** 43 fotografías
**AHORA (Metro Celdas):** 25 fotografías

### Mapeo Detallado de Fotografías:

| # | RAN (Antes) | Metro Celdas (Ahora) | Nota |
|---|-------------|---------------------|------|
| 1 | `TorreCompleta` | `PosteCompleto` | Cambio de nombre |
| 2 | `Mapa` | `Mapa` | ✅ Mismo nombre |
| 3 | `Gabinete` | `GabineteAbierto` | Cambio de nombre |
| 4 | `FijacionGabinete` | `GabineteCerrado` | Cambio de nombre |
| 5 | `Tarjeta` | `SitioGeneral` | Cambio de nombre |
| 6 | `Reservas` | `OrganizadoCablesInterno` | Cambio de nombre |
| 7 | `RecorridoCables` | `RecorridoCables` | ✅ Mismo nombre |
| 8 | `TierraOvp` | `AntenaPoste` | Cambio de nombre |
| 9 | `Ovp` | `AntenaZoom` | Cambio de nombre |
| 10 | `EtiquetaEnergia1` | `JumpersConexion1` | Cambio de nombre |
| 11 | `EtiquetaEnergia2` | `JumpersConexion2` | Cambio de nombre |
| 12 | `Braker` | `ConexionAC` | Cambio de nombre |
| 13 | `EtiquetaBreaker` | `GeneralAC` | Cambio de nombre |
| 14 | `EtiquetaFOODF` | `Bateria` | Cambio de nombre |
| 15 | `EtiquetaFOSFD10` | `Radio5G` | Cambio de nombre |
| 16 | `ClampsVertical` | `RadioLTE` | Cambio de nombre |
| 17 | `ClampsHorizontal` | `COM` | Cambio de nombre |
| 18 | `EscalerillaClamps` | `DistribuidorDC` | Cambio de nombre |
| 19 | `ColoresTierra` | `EtiquetaEnergia` | Cambio de nombre |
| 20 | `ColresFPFH` | `Braker` | Cambio de nombre |
| 21 | `ColoresFibras` | `EtiquetaBreaker` | Cambio de nombre |
| 22 | `FijacionS1` | `EtiquetaFODF` | Cambio de nombre |
| 23 | `Fijacion2S1` | `EtiquetaFO2` | Cambio de nombre |
| 24 | `FijacionFPFH` | `TierraFisica` | Cambio de nombre |
| 25 | `BrujulaS1` | `SitioLimpio` | Cambio de nombre |
| 26 | `TierraFPFH` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 27 | `ConexionesFPFH` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 28 | `ConexionesAntenaS1` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 29 | `InclinometroS1` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 30 | `Distanciometro` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 31 | `FijacionS2` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 32 | `Fijacion2S2` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 33 | `BrujulaS2` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 34 | `TierraS2` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 35 | `ConexionesAntenaS2` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 36 | `InclinometroS2` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 37 | `FijacionS3` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 38 | `Fijacion2S3` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 39 | `BrujulaS3` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 40 | `TierraS3` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 41 | `ConexionesAntenaS3` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 42 | `InclinometroS3` | ❌ **ELIMINAR** | No existe en Metro Celdas |
| 43 | `SitioLimpio` | ✅ Ya mapeado arriba (#25) | Mismo nombre |

**INSTRUCCIONES PARA FOTOGRAFÍAS:**
- Reemplaza los nombres de las fotografías según el mapeo de la tabla
- **ELIMINA** las 18 fotografías que no existen en Metro Celdas (las marcadas con ❌)
- **RESPETA LAS COORDENADAS:** Si una fotografía estaba en una posición específica del PDF, la nueva fotografía que la reemplaza debe ir en la misma posición/coordenada
- Si había una sección de "Sector 1", "Sector 2", "Sector 3" en el PDF, elimina esas secciones completamente
- Ajusta el layout para que las 25 fotografías queden bien distribuidas, pero mantén las coordenadas base de las primeras 25 posiciones

---

## 📊 ESTRUCTURA DE DATOS EN FIRESTORE

### Estructura del Documento (igual en ambos):

```json
{
  "nombre": "string",
  "region": "string",
  "latitud": "string",
  "longitud": "string",
  "tipoSitio": "string",
  "tipoTorre": "string",
  "equipmentType": "string",
  "siteModel": "string",
  "vendor": "string",
  "fecha": "string",
  "alturaAntena": "string",  // Nota: singular en Metro Celdas
  "comentarioEnergia": "string",
  "fotos": {
    "PosteCompleto": "url",
    "Mapa": "url",
    // ... resto de fotos
  },
  "Antena": {
    "descripcion": "string",
    "modelo": "string",
    "serial": "string"
  },
  "Radio5g": { ... },
  // ... resto de equipos
}
```

---

## ✅ CHECKLIST DE CAMBIOS

- [ ] Cambiar colección de `InstalacionesRanSetar` a `InstalacionesNokiaMetroCeldas`
- [ ] Cambiar campo `alturaAntenas` a `alturaAntena` (singular)
- [ ] Eliminar campos `azimuthS1`, `azimuthS2`, `azimuthS3` del PDF
- [ ] Reducir equipos técnicos de 10 a 6
- [ ] Reemplazar nombres de equipos según mapeo
- [ ] Reemplazar nombres de fotografías según mapeo (25 fotos)
- [ ] Eliminar 18 fotografías que no existen en Metro Celdas
- [ ] Eliminar secciones de "Sector 1", "Sector 2", "Sector 3" del PDF
- [ ] **MANTENER las coordenadas/posiciones del PDF existente** para las fotografías que se mapean
- [ ] Ajustar layout para que quede bien distribuido con menos elementos

---

## 🎯 RESULTADO ESPERADO

El programa debe generar PDFs idénticos en estructura y diseño al de RAN, pero:
- Con datos de la colección `InstalacionesNokiaMetroCeldas`
- Con los nombres de campos y fotografías actualizados según el mapeo
- Sin las secciones/fotografías que no existen en Metro Celdas
- Manteniendo las mismas coordenadas y posiciones para las fotografías que se mapean

---

**¿Tienes alguna duda sobre el mapeo o los cambios requeridos?**

