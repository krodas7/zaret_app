# Listado de Datos y Fotografías - Instalación Nokia RAN

Este documento contiene el listado completo de todos los datos y fotografías que solicita el formulario de **Instalación Nokia RAN**.

---

## 📋 DATOS GENERALES (15 campos de texto)

### Información Básica del Sitio
1. **Nombre** - Nombre del sitio
2. **Región** - Región donde se encuentra el sitio
3. **Latitud** - Coordenada de latitud
4. **Longitud** - Coordenada de longitud
5. **Tipo de Sitio** - Tipo de sitio
6. **Tipo de Torre** - Tipo de torre
7. **Tipo de Equipo** - Tipo de equipo instalado
8. **Modelo Sitio** - Modelo del sitio
9. **Vendor** - Proveedor/Fabricante
10. **Fecha** - Fecha de la instalación

### Información Técnica
11. **Altura Antenas** - Altura de las antenas
12. **Azimuth S1** - Azimuth del Sector 1
13. **Azimuth S2** - Azimuth del Sector 2
14. **Azimuth S3** - Azimuth del Sector 3
15. **Comentario Energía** - Comentarios sobre la energía

---

## 🔧 EQUIPOS TÉCNICOS (10 equipos con 3 datos cada uno)

Cada equipo técnico requiere 3 campos:
- **Descripción**
- **Modelo**
- **Serial**

### Lista de Equipos:
1. **Sector 1** (sector1)
2. **Sector 2** (sector2)
3. **Sector 3** (sector3)
4. **SFP S11** (sfpS11)
5. **SFP S12** (sfpS12)
6. **SFP S21** (sfpS21)
7. **SFP S22** (sfpS22)
8. **SFP S31** (sfpS31)
9. **SFP S32** (sfpS32)
10. **FPFH** (FPFH)

**Total de campos de equipos técnicos: 30 campos** (10 equipos × 3 campos cada uno)

---

## 📸 FOTOGRAFÍAS (43 fotografías)

### Fotografías Generales (7 fotos)
1. **TorreCompleta** - Torre completa
2. **Mapa** - Mapa del sitio
3. **Gabinete** - Gabinete
4. **FijacionGabinete** - Fijación del gabinete
5. **Tarjeta** - Tarjeta
6. **Reservas** - Reservas
7. **RecorridoCables** - Recorrido de cables

### Fotografías de Energía y Protección (6 fotos)
8. **TierraOvp** - Tierra OVP
9. **Ovp** - OVP (Overvoltage Protection)
10. **EtiquetaEnergia1** - Etiqueta de energía 1
11. **EtiquetaEnergia2** - Etiqueta de energía 2
12. **Braker** - Breaker
13. **EtiquetaBreaker** - Etiqueta del breaker

### Fotografías de Etiquetado y Fibras (5 fotos)
14. **EtiquetaFOODF** - Etiqueta FOODF  
15. **EtiquetaFOSFD10** - Etiqueta FOSFD10
16. **ColoresTierra** - Colores de tierra
17. **ColresFPFH** - Colores FPFH
18. **ColoresFibras** - Colores de fibras

### Fotografías de Clamps y Escalerilla (3 fotos)
19. **ClampsVertical** - Clamps verticales
20. **ClampsHorizontal** - Clamps horizontales
21. **EscalerillaClamps** - Escalerilla con clamps

### Fotografías Sector 1 (S1) - (8 fotos)
22. **FijacionS1** - Fijación Sector 1
23. **Fijacion2S1** - Fijación 2 Sector 1
24. **FijacionFPFH** - Fijación FPFH
25. **BrujulaS1** - Brújula Sector 1
26. **TierraFPFH** - Tierra FPFH
27. **ConexionesFPFH** - Conexiones FPFH
28. **ConexionesAntenaS1** - Conexiones Antena Sector 1
29. **InclinometroS1** - Inclinómetro Sector 1
30. **Distanciometro** - Distanciómetro

### Fotografías Sector 2 (S2) - (6 fotos)
31. **FijacionS2** - Fijación Sector 2
32. **Fijacion2S2** - Fijación 2 Sector 2
33. **BrujulaS2** - Brújula Sector 2
34. **TierraS2** - Tierra Sector 2
35. **ConexionesAntenaS2** - Conexiones Antena Sector 2
36. **InclinometroS2** - Inclinómetro Sector 2

### Fotografías Sector 3 (S3) - (6 fotos)
37. **FijacionS3** - Fijación Sector 3
38. **Fijacion2S3** - Fijación 2 Sector 3
39. **BrujulaS3** - Brújula Sector 3
40. **TierraS3** - Tierra Sector 3
41. **ConexionesAntenaS3** - Conexiones Antena Sector 3
42. **InclinometroS3** - Inclinómetro Sector 3

### Fotografía Final (1 foto)
43. **SitioLimpio** - Sitio limpio

---

## 📊 RESUMEN TOTAL

| Categoría | Cantidad |
|-----------|----------|
| **Datos Generales** | 15 campos |
| **Equipos Técnicos** | 30 campos (10 equipos × 3 campos) |
| **Fotografías** | 43 fotografías |
| **TOTAL** | **88 elementos** |

---

## 📝 NOTAS

- Todos los campos de texto son opcionales (pueden quedar vacíos)
- Todas las fotografías son opcionales (pueden no seleccionarse)
- Los equipos técnicos requieren: Descripción, Modelo y Serial
- Las fotografías se almacenan en Firebase Storage
- Los datos se guardan en la colección `InstalacionesRanSetar` de Firestore

---

**Última actualización:** Enero 2025

