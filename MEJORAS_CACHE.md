# Mejoras al Sistema de Caché

## 🐛 Problema Identificado

### Síntoma
Cuando se crea un test en un **módulo o archivo diferente** al código original, el plugin no detecta el nuevo test automáticamente, incluso después de ejecutar "Analyze Test Coverage".

### Causa Raíz

El plugin utilizaba un sistema de caché basado en el `modificationStamp` del archivo fuente:

```kotlin
// En TestCoverageAnalyzer.kt
val modTime = file.virtualFile?.modificationStamp ?: 0L
cache.getCoverage(cacheKey, modTime)?.let { return it }  // ← Retorna caché viejo
```

**El problema:** Cuando creas/modificas un test en OTRO archivo:
1. ❌ El `modificationStamp` del archivo original NO cambia
2. ❌ El caché antiguo (sin tests) sigue siendo válido
3. ❌ "Analyze Test Coverage" NO limpiaba el caché antes de analizar
4. ❌ El plugin retornaba información desactualizada

### Ejemplo del Problema

```kotlin
// Archivo: src/main/NoCoverageComposable.kt
@Composable
fun NoCoverageComposable() { ... }  // ← Plugin dice: ❌ Sin tests
```

```kotlin
// Archivo: src/test/snapshot/MySnapshotTests.kt (módulo diferente)
@Test
fun testNoCoverageComposable() {
    NoCoverageComposable()  // ← Nuevo test creado
}
```

**Resultado anterior:** Plugin seguía mostrando ❌ sin tests porque:
- El archivo `NoCoverageComposable.kt` no fue modificado
- Su caché seguía válido
- "Analyze Test Coverage" no limpiaba el caché

## ✅ Soluciones Implementadas

### 1. Limpieza de Caché en "Analyze Test Coverage"

**Cambio en `AnalyzeCoverageAction.kt`:**

```kotlin
override fun actionPerformed(e: AnActionEvent) {
    // ...
    
    // IMPORTANTE: Limpiar caché del archivo actual para asegurar análisis fresco
    // Esto es crucial cuando tests son creados/modificados en otros archivos
    val filePath = psiFile.virtualFile?.path
    if (filePath != null) {
        CoverageCache.getInstance(project).clearFile(filePath)
    }
    
    val analyzer = TestCoverageAnalyzer.getInstance(project)
    // ... continuar con análisis
}
```

**Beneficio:** Ahora cuando ejecutas "Analyze Test Coverage", SIEMPRE obtienes resultados frescos.

### 2. Listener Automático para Cambios en Archivos de Test

**Nuevo archivo: `TestFileChangeListener.kt`:**

```kotlin
class TestFileChangeListener(private val project: Project) : BulkFileListener {
    
    override fun after(events: List<VFileEvent>) {
        // Detectar si algún archivo de test cambió
        val testFilesChanged = events.any { event ->
            when (event) {
                is VFileContentChangeEvent -> isTestFile(event.file)
                is VFileCreateEvent -> isTestFilePath(event.path)
                is VFileDeleteEvent -> isTestFile(event.file)
                else -> false
            }
        }
        
        if (testFilesChanged) {
            // Limpiar TODO el caché
            CoverageCache.getInstance(project).clear()
            
            // Reiniciar análisis de código (actualiza iconos y hints)
            DaemonCodeAnalyzer.getInstance(project).restart()
        }
    }
    
    private fun isTestFilePath(path: String): Boolean {
        return path.contains("/test/") || 
               path.contains("/androidTest/") ||
               path.contains("/snapshots/") ||
               path.endsWith("Test.kt") ||
               path.endsWith("Test.java")
    }
}
```

**Registro en `plugin.xml`:**

```xml
<projectListeners>
    <listener
        class="com.yourcompany.testcoverage.analyzer.TestFileChangeListener"
        topic="com.intellij.openapi.vfs.newvfs.BulkFileListener"/>
</projectListeners>
```

**Beneficio:** El caché se invalida AUTOMÁTICAMENTE cuando:
- Creas un nuevo archivo de test
- Modificas un archivo de test existente
- Eliminas un archivo de test
- En CUALQUIER módulo del proyecto

### 3. Método de Limpieza por Archivo

**Mejora en `CoverageCache.kt`:**

```kotlin
/**
 * Clear cache for a specific file.
 */
fun clearFile(filePath: String) {
    val keysToRemove = cache.keys.filter { it.startsWith(filePath) }
    keysToRemove.forEach { key ->
        cache.remove(key)
        lastModificationTimes.remove(key)
    }
}
```

**Beneficio:** Permite invalidación granular del caché por archivo específico.

## 🎯 Resultado Final

### Antes de las Mejoras
1. ❌ Crear test en otro archivo → Plugin no detecta
2. ❌ Ejecutar "Analyze Test Coverage" → Usa caché viejo
3. ❌ Necesitas modificar archivo original o reiniciar IDE

### Después de las Mejoras
1. ✅ Crear test en otro archivo → **Caché se invalida automáticamente**
2. ✅ Ejecutar "Analyze Test Coverage" → **Siempre análisis fresco**
3. ✅ Iconos y hints se actualizan automáticamente en segundos

## 🔄 Flujo de Actualización

```
Usuario crea test en otro módulo
         ↓
TestFileChangeListener detecta cambio
         ↓
Limpia TODO el caché
         ↓
DaemonCodeAnalyzer.restart()
         ↓
Re-análisis automático de archivos abiertos
         ↓
Iconos y hints actualizados ✅
```

## 📊 Comparación de Comportamiento

| Escenario | Antes | Después |
|-----------|-------|---------|
| Modificar archivo fuente | ✅ Actualiza | ✅ Actualiza |
| Crear test en mismo archivo | ⚠️ A veces | ✅ Siempre |
| Crear test en otro archivo | ❌ No actualiza | ✅ Actualiza automáticamente |
| Crear test en otro módulo | ❌ No actualiza | ✅ Actualiza automáticamente |
| "Analyze Test Coverage" | ⚠️ Usa caché | ✅ Siempre fresco |
| Modificar test existente | ❌ No actualiza | ✅ Actualiza automáticamente |
| Eliminar test | ❌ No actualiza | ✅ Actualiza automáticamente |

## 🚀 Uso Recomendado

### Para obtener resultados actualizados:

1. **Automático (Recomendado):**
   - Simplemente crea/modifica tu test
   - Espera 1-2 segundos
   - Los iconos se actualizan automáticamente

2. **Manual (Forzar actualización):**
   - Click derecho en el archivo
   - "Analyze Test Coverage"
   - Resultados garantizados 100% frescos

3. **Global (Actualizar todo):**
   - Usar acción "Refresh Coverage"
   - Limpia caché de todo el proyecto

## 🔧 Consideraciones Técnicas

### Performance
- El listener es eficiente: solo escucha cambios en archivos de test
- Invalidación de caché es rápida (solo limpia mapas en memoria)
- `DaemonCodeAnalyzer.restart()` es la operación más costosa, pero IntelliJ la optimiza

### Thread Safety
- `CoverageCache` usa `ConcurrentHashMap` para thread-safety
- El listener se ejecuta en el thread de eventos de VFS de IntelliJ

### Compatibilidad
- Funciona con proyectos multi-módulo
- Compatible con cualquier estructura de directorios de test
- Detecta tests por path Y por nombre de archivo

## 📝 Notas de Implementación

- El sistema de caché sigue siendo crucial para performance
- Solo se invalida cuando es necesario (cambios en tests)
- La búsqueda por referencias (`ReferencesSearch`) es costosa, por eso se cachea
- El balance entre freshness y performance es óptimo

## 🎓 Lecciones Aprendidas

1. **Caché basado solo en modificationStamp del archivo fuente es insuficiente** cuando la información depende de archivos externos (tests).

2. **Los listeners de cambios de archivos son la solución correcta** para detectar cambios en dependencias externas.

3. **La invalidación de caché debe ser estratégica:** total para cambios en tests, granular para análisis manual.

4. **La UX es importante:** "Analyze Test Coverage" debe dar resultados frescos siempre, aunque sea menos eficiente.

