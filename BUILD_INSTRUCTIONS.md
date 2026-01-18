# Cómo Compilar y Ejecutar el Plugin

## 📋 Requisitos Previos

- **JDK 17** o superior
- **Gradle** (se incluye wrapper)
- **Android Studio** o **IntelliJ IDEA** 2024.2+

## 🔧 Pasos para Compilar

### 1. Clonar/Abrir el Proyecto

```bash
cd /Users/edgnavarro/Desktop/poc_plugin_test/test-coverage-analyzer-plugin
```

### 2. Compilar el Plugin

```bash
./gradlew buildPlugin
```

Esto genera el archivo del plugin en:
```
build/distributions/test-coverage-analyzer-plugin-1.0.0.zip
```

### 3. Ejecutar en Modo Desarrollo

Para probar el plugin sin instalarlo:

```bash
./gradlew runIde
```

Esto:
- Descarga una versión de IntelliJ IDEA Community
- Instala el plugin automáticamente
- Abre una nueva ventana de IDE con el plugin activo

## 🧪 Probar el Plugin

### Opción 1: Usar el Proyecto de Ejemplo

1. En la ventana de IDE que se abre con `runIde`, abre un proyecto Android existente
2. Navega a un archivo Kotlin con funciones
3. Observa los indicadores de cobertura en el margen izquierdo
4. Haz click derecho → "Analyze Test Coverage"

### Opción 2: Proyecto de Prueba Rápida

Crea un proyecto de prueba:

```kotlin
// MainActivity.kt
class Calculator {
    fun add(a: Int, b: Int): Int = a + b
    fun subtract(a: Int, b: Int): Int = a - b
}
```

```kotlin
// CalculatorTest.kt
class CalculatorTest {
    @Test
    fun `add returns sum of two numbers`() {
        val calculator = Calculator()
        assertEquals(5, calculator.add(2, 3))
    }
}
```

Deberías ver:
- 🟢 Verde en `add()` (tiene test)
- 🔴 Rojo en `subtract()` (sin test)

## 📦 Instalar el Plugin Localmente

### Método 1: Desde el .zip generado

1. Ejecuta `./gradlew buildPlugin`
2. Abre Android Studio
3. Ve a **Settings** → **Plugins**
4. Click en ⚙️ → **Install Plugin from Disk**
5. Selecciona `build/distributions/test-coverage-analyzer-plugin-1.0.0.zip`
6. Reinicia Android Studio

### Método 2: Instalar automáticamente

```bash
./gradlew runIde --args="installPlugin"
```

## 🐛 Debugging

Para ejecutar el plugin en modo debug:

```bash
./gradlew runIde --debug-jvm
```

Luego conecta tu debugger al puerto que se muestra en la consola (usualmente 5005).

## 📝 Estructura del Proyecto

```
test-coverage-analyzer-plugin/
├── build.gradle.kts                    # Configuración de Gradle
├── settings.gradle.kts                 # Configuración del proyecto
├── gradle.properties                   # Properties de Gradle
├── src/main/
│   ├── kotlin/com/yourcompany/testcoverage/
│   │   ├── model/                      # Modelos de datos
│   │   │   ├── CoverageInfo.kt         # Información de cobertura
│   │   │   ├── CoverageStatus.kt       # Estado (FULL/PARTIAL/NONE)
│   │   │   └── TestReference.kt        # Referencia a tests
│   │   ├── analyzer/                   # Lógica de análisis
│   │   │   ├── TestCoverageAnalyzer.kt # Analizador principal
│   │   │   ├── TestFinder.kt           # Busca tests unitarios
│   │   │   ├── SnapshotTestFinder.kt   # Busca tests de snapshot
│   │   │   └── CoverageCache.kt        # Caché de resultados
│   │   ├── ui/                         # Componentes de UI
│   │   │   ├── CoverageLineMarkerProvider.kt  # Iconos en gutter
│   │   │   ├── CoverageAnnotator.kt    # Advertencias en código
│   │   │   └── CoverageInlayHintsProvider.kt # Hints inline
│   │   ├── settings/                   # Configuración del plugin
│   │   │   ├── CoverageSettingsState.kt
│   │   │   └── CoverageSettingsConfigurable.kt
│   │   └── actions/                    # Acciones del menú
│   │       ├── AnalyzeCoverageAction.kt
│   │       ├── RefreshCoverageAction.kt
│   │       └── NavigateToTestAction.kt
│   └── resources/
│       ├── META-INF/
│       │   └── plugin.xml              # Configuración del plugin
│       └── icons/
│           └── coverage.svg            # Icono del plugin
├── README.md                           # Documentación en inglés
└── GUIA_RAPIDA.md                      # Guía en español
```

## 🔍 Verificar la Instalación

Después de instalar, verifica que el plugin está activo:

1. Ve a **Settings** → **Plugins**
2. Busca "Test Coverage Analyzer"
3. Debe estar marcado como ✅ (habilitado)

## ⚙️ Configuración Post-Instalación

1. Ve a **Settings** → **Tools** → **Test Coverage Analyzer**
2. Asegúrate de que "Enable Test Coverage Analysis" esté marcado
3. Configura las opciones según tus preferencias
4. Click "Apply"

## 📊 Verificar que Funciona

Abre cualquier archivo Kotlin con funciones y deberías ver:

✅ **Indicadores funcionando**:
- Círculos de colores en el margen izquierdo
- Tooltips al pasar el mouse sobre las funciones
- Menú contextual "Analyze Test Coverage" al hacer click derecho

❌ **Si no ves indicadores**:
- Verifica que el archivo esté en un proyecto Android/Kotlin válido
- Asegúrate de que hay archivos de test en tu proyecto
- Intenta refrescar: Click derecho → "Refresh Coverage"

## 🚀 Publicar el Plugin (Opcional)

Para publicar en JetBrains Marketplace:

1. Crea una cuenta en [JetBrains Marketplace](https://plugins.jetbrains.com/)
2. Actualiza `build.gradle.kts` con tu información
3. Ejecuta:

```bash
./gradlew publishPlugin
```

## 📚 Recursos Adicionales

- **IntelliJ Platform SDK**: https://plugins.jetbrains.com/docs/intellij/
- **Kotlin PSI**: https://plugins.jetbrains.com/docs/intellij/kotlin.html
- **Plugin Development**: https://plugins.jetbrains.com/docs/intellij/developing-plugins.html

## 💡 Tips de Desarrollo

### 1. Logs de Debug

Agrega logs en tu código:

```kotlin
import com.intellij.openapi.diagnostic.Logger

class TestCoverageAnalyzer {
    private val LOG = Logger.getInstance(TestCoverageAnalyzer::class.java)
    
    fun analyze() {
        LOG.info("Analyzing coverage...")
        LOG.warn("Warning message")
        LOG.error("Error message")
    }
}
```

Los logs aparecen en: **Help** → **Show Log in Finder/Explorer**

### 2. Invalidar Cachés

Si el plugin no se actualiza:
- **File** → **Invalidate Caches** → **Invalidate and Restart**

### 3. Recargar el Plugin

Sin reiniciar el IDE:
- **Ctrl+Shift+A** (Mac: Cmd+Shift+A)
- Busca "Unload Plugin"
- Descargar y volver a cargar

## 🎯 Next Steps

1. **Personalizar**: Cambia colores, iconos, mensajes
2. **Extender**: Agrega soporte para Java, más frameworks de testing
3. **Optimizar**: Mejora el rendimiento del análisis
4. **Compartir**: Publica en JetBrains Marketplace

¡Tu plugin está listo para usar! 🎉

