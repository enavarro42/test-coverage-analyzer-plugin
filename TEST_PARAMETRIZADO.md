# 🧪 Tests Parametrizados (@TestParameter)

## 📋 Problema Especial

Los **tests parametrizados** son un caso único donde:

- ✅ Hay **1 solo método** `@Test`
- ✅ Pero se ejecuta **N veces** automáticamente
- ✅ Cada parámetro con `@TestParameter` prueba **todos los valores de su enum**

---

## 🎯 Tu Ejemplo Real

### El Test:

```kotlin
@RunWith(TestParameterInjector::class)
class AndesCheckBoxTest {
    
    @Test
    fun `AndesCheckBox with all combinations`(
        @TestParameter checked: AndesCheckBoxSelectedConfig,      // 3 valores
        @TestParameter enabled: AndesCheckBoxIsEnabledConfig,     // 2 valores  
        @TestParameter error: AndesCheckBoxIsErrorConfig,         // 2 valores
        @TestParameter highlight: AndesCheckBoxHighlightConfig,   // 2 valores
        @TestParameter leadingText: AndesCheckBoxContentConfiguration,   // 3 valores
        @TestParameter trailingText: AndesCheckBoxContentConfiguration,  // 3 valores
    ) {
        paparazzi.snapshot {
            AndesCheckBox(
                checkState = checked.check,      // ← Probado con 3 valores
                onClick = {},
                highlight = highlight.isHighlight, // ← Probado con 2 valores
                error = error.error,              // ← Probado con 2 valores
                enabled = enabled.isEnabled,      // ← Probado con 2 valores
                leadingLabel = leadingText.content, // ← Probado con 3 valores
                trailingLabel = trailingText.content, // ← Probado con 3 valores
            )
        }
    }
}
```

### Los Enums:

```kotlin
// 3 valores
enum class AndesCheckBoxSelectedConfig(val check: ToggleableState) {
    Checked(check = ToggleableState.On),
    UnChecked(check = ToggleableState.Off),
    Indeterminate(check = ToggleableState.Indeterminate),
}

// 2 valores
enum class AndesCheckBoxIsEnabledConfig(val isEnabled: Boolean) {
    Enabled(isEnabled = true),
    Disabled(isEnabled = false),
}

// 2 valores
enum class AndesCheckBoxIsErrorConfig(val error: Boolean) {
    Error(error = true),
    Idle(error = false),
}

// 2 valores
enum class AndesCheckBoxHighlightConfig(val isHighlight: Boolean) {
    On(isHighlight = true),
    Off(isHighlight = false),
}

// 3 valores
enum class AndesCheckBoxContentConfiguration(val content: @Composable (() -> Unit)?) {
    NoContent(content = null),
    TextWithLargeContent(content = { ... }),
    TextWithTextSmall(content = { ... }),
}
```

---

## 🧮 **Las Matemáticas**

```
Total de tests ejecutados = 3 × 2 × 2 × 2 × 3 × 3 = 216 tests

Es decir:
- checked: 3 valores (Checked, UnChecked, Indeterminate)
- enabled: 2 valores (Enabled, Disabled)
- error: 2 valores (Error, Idle)
- highlight: 2 valores (On, Off)
- leadingText: 3 valores (NoContent, Large, Small)
- trailingText: 3 valores (NoContent, Large, Small)

Todas las combinaciones = 3 × 2 × 2 × 2 × 3 × 3 = 216
```

**TestParameterInjector automáticamente genera y ejecuta las 216 combinaciones!**

---

## 🎨 **Cómo DEBERÍA Funcionar el Plugin**

### Detección Automática:

```kotlin
1. Plugin detecta @RunWith(TestParameterInjector::class)
   ↓
2. Plugin encuentra método @Test con parámetros @TestParameter
   ↓
3. Para cada parámetro con @TestParameter:
   - Resolver el tipo (ej. AndesCheckBoxSelectedConfig)
   - Encontrar el enum correspondiente
   - Contar sus valores (ej. 3 valores)
   ↓
4. Calcular combinaciones totales: 3 × 2 × 2 × 2 × 3 × 3 = 216
   ↓
5. Para cada parámetro del composable:
   - checkState → Cubierto por @TestParameter checked (3 valores) ✅
   - highlight → Cubierto por @TestParameter highlight (2 valores) ✅
   - error → Cubierto por @TestParameter error (2 valores) ✅
   - enabled → Cubierto por @TestParameter enabled (2 valores) ✅
   - leadingLabel → Cubierto por @TestParameter leadingText (3 valores) ✅
   - trailingLabel → Cubierto por @TestParameter trailingText (3 valores) ✅
   ↓
6. Resultado: 🟢 VERDE (todos los parámetros completamente cubiertos)
```

---

## 🔍 **Análisis Detallado por Parámetro**

### Ejemplo: `checkState`

```kotlin
// En el composable:
fun AndesCheckBox(
    checkState: ToggleableState,  // ← Este parámetro
    ...
)

// En el test:
@Test
fun test(
    @TestParameter checked: AndesCheckBoxSelectedConfig  // ← 3 valores
) {
    AndesCheckBox(
        checkState = checked.check  // ← Mapped del enum
    )
}

// Análisis:
// - checkState es tipo: ToggleableState
// - ToggleableState tiene 3 valores: On, Off, Indeterminate
// - @TestParameter checked usa AndesCheckBoxSelectedConfig
// - AndesCheckBoxSelectedConfig tiene 3 valores que mapean a ToggleableState
// - Los 3 valores son probados automáticamente
// Resultado: ✅ 🟢 VERDE (100% coverage)
```

### Ejemplo: `enabled`

```kotlin
// En el composable:
fun AndesCheckBox(
    enabled: Boolean,  // ← Este parámetro
    ...
)

// En el test:
@Test
fun test(
    @TestParameter enabled: AndesCheckBoxIsEnabledConfig  // ← 2 valores
) {
    AndesCheckBox(
        enabled = enabled.isEnabled  // ← Mapped del enum
    )
}

// Análisis:
// - enabled es tipo: Boolean
// - Boolean tiene 2 valores: true, false
// - @TestParameter enabled usa AndesCheckBoxIsEnabledConfig
// - AndesCheckBoxIsEnabledConfig tiene 2 valores: Enabled(true), Disabled(false)
// - Los 2 valores son probados automáticamente
// Resultado: ✅ 🟢 VERDE (100% coverage)
```

---

## ⚠️ **Estado Actual del Plugin**

### ❌ Limitación Actual:

```kotlin
@Test
fun test(@TestParameter checked: Config) {
    AndesCheckBox(checkState = checked.check)  // ← Plugin ve: 1 invocación
}

// Plugin actual dice:
// - 1 invocación detectada
// - checkState: 1 test
// - Resultado: 🔴 ROJO o 🟡 AMARILLO
//
// ❌ NO detecta que es test parametrizado
// ❌ NO cuenta las 3 ejecuciones automáticas
// ❌ NO analiza el enum
```

### ✅ Solución Futura:

```kotlin
// Plugin mejorado detecta:
1. @RunWith(TestParameterInjector::class)
2. @TestParameter en parámetros
3. Resuelve enums y cuenta valores
4. Calcula combinaciones: 3 × 2 × 2 × 2 × 3 × 3 = 216
5. Reconoce coverage completo
6. Resultado: 🟢 VERDE
```

---

## 📊 **Frameworks Soportados (Futuro)**

### 1. **TestParameterInjector** (Google)

```kotlin
@RunWith(TestParameterInjector::class)
class MyTest {
    @Test
    fun test(
        @TestParameter value: MyEnum
    ) { ... }
}
```

**Detección:**
- `@RunWith(TestParameterInjector::class)` en la clase
- `@TestParameter` en parámetros
- Automáticamente prueba todos los valores del enum

### 2. **JUnit 5 @ParameterizedTest**

```kotlin
@ParameterizedTest
@EnumSource(MyEnum::class)
fun test(value: MyEnum) { ... }
```

**Detección:**
- `@ParameterizedTest` en el método
- `@EnumSource` especifica el enum
- Automáticamente prueba todos los valores

### 3. **JUnit 5 @ValueSource**

```kotlin
@ParameterizedTest
@ValueSource(booleans = [true, false])
fun test(enabled: Boolean) { ... }
```

**Detección:**
- `@ParameterizedTest` + `@ValueSource`
- Especifica valores explícitamente

---

## 🎯 **Ventajas de @TestParameter**

### ✅ **1. Cobertura Exhaustiva Automática**

```kotlin
// Sin @TestParameter - Manual, propenso a olvidar casos:
@Test fun testChecked() { AndesCheckBox(checkState = On) }
@Test fun testUnchecked() { AndesCheckBox(checkState = Off) }
@Test fun testIndeterminate() { AndesCheckBox(checkState = Indeterminate) }

// Con @TestParameter - Automático, garantiza todos los casos:
@Test
fun test(@TestParameter checked: Config) {
    AndesCheckBox(checkState = checked.check)
}
// ✅ Automáticamente prueba: On, Off, Indeterminate
```

### ✅ **2. Combinaciones Completas**

```kotlin
// Con @TestParameter:
@Test
fun test(
    @TestParameter checked: Config,    // 3 valores
    @TestParameter enabled: Config2    // 2 valores
) {
    AndesCheckBox(checked.check, enabled.value)
}

// Automáticamente genera 3 × 2 = 6 tests:
// 1. (Checked, Enabled)
// 2. (Checked, Disabled)
// 3. (Unchecked, Enabled)
// 4. (Unchecked, Disabled)
// 5. (Indeterminate, Enabled)
// 6. (Indeterminate, Disabled)
```

### ✅ **3. Mantenible**

```kotlin
// Si añades un nuevo valor al enum:
enum class Config {
    Checked,
    Unchecked,
    Indeterminate,
    Mixed  // ← NUEVO
}

// El test automáticamente prueba el nuevo caso
// Sin cambiar el código del test! 🎉
```

---

## 🔧 **Implementación Propuesta**

### Archivo Creado: `ParameterizedTestAnalyzer.kt`

Este analizador puede:

1. ✅ Detectar `@TestParameter` en parámetros
2. ✅ Detectar `@RunWith(TestParameterInjector::class)`
3. ✅ Analizar enums y contar sus valores
4. ✅ Calcular combinaciones totales
5. 🚧 Resolver enums (necesita PSI resolution completo)
6. 🚧 Mapear parámetros del test a parámetros del composable

---

## 💡 **Cómo Usar Ahora (Workaround)**

Hasta que el plugin detecte `@TestParameter` automáticamente, puedes:

### Opción 1: Nombrar el Test Descriptivamente

```kotlin
@Test
fun `AndesCheckBox with ALL 216 combinations`(
    @TestParameter ...
) { ... }

// El nombre indica cobertura completa
// Tú sabes que está bien cubierto
// El plugin eventualmente lo detectará
```

### Opción 2: Confiar en tu Conocimiento

Si usas `@TestParameter` correctamente:
- ✅ Sabes que todos los valores del enum se prueban
- ✅ Sabes que tienes cobertura completa
- ⚠️ El plugin aún no lo refleja (todavía)
- 🔜 Feature planificada para próxima versión

---

## 📝 **Tu Caso Específico**

### Análisis Manual:

```kotlin
AndesCheckBox(
    checkState: ToggleableState,           // @TestParameter checked (3 valores) ✅
    onClick: () -> Unit,                   // Siempre { } ✅
    highlight: Boolean,                    // @TestParameter highlight (2 valores) ✅
    error: Boolean,                        // @TestParameter error (2 valores) ✅
    enabled: Boolean,                      // @TestParameter enabled (2 valores) ✅
    leadingLabel: @Composable (() -> Unit)?, // @TestParameter leadingText (3 valores) ✅
    trailingLabel: @Composable (() -> Unit)?, // @TestParameter trailingText (3 valores) ✅
)
```

**Cobertura Real:** 🟢 **100% VERDE**

Todos los parámetros están cubiertos por `@TestParameter` con todos sus valores posibles.

**Lo que el plugin actual muestra:** 🟡 AMARILLO o 🔴 ROJO (incorrectamente)

**Lo que DEBERÍA mostrar:** 🟢 VERDE

---

## 🚀 **Roadmap**

| Feature | Status | ETA |
|---------|--------|-----|
| Detectar @TestParameter | ✅ Código base listo | V1.1 |
| Resolver enums | 🚧 En progreso | V1.1 |
| Calcular combinaciones | ✅ Implementado | V1.1 |
| Mapear a parámetros del composable | 🚧 Planificado | V1.2 |
| Soporte JUnit @ParameterizedTest | 📋 Planificado | V1.2 |
| UI para mostrar combinaciones | 📋 Planificado | V1.3 |

---

## ❓ **FAQ**

### P: ¿El plugin cuenta cada ejecución del test parametrizado?
**R:** Actualmente NO. Ve 1 invocación. Esto se mejorará en V1.1.

### P: ¿Cómo sé si mi coverage es bueno con @TestParameter?
**R:** 
- ✅ Si cada parámetro con `@TestParameter` usa un enum que cubre todos los valores del tipo → Coverage completo
- ⚠️ Verifica manualmente que los enums tengan todos los valores necesarios

### P: ¿Puedo mezclar @TestParameter con invocaciones manuales?
**R:** SÍ:
```kotlin
@Test
fun test(@TestParameter enabled: Config) {
    AndesCheckBox(enabled = enabled.value)  // Parametrizado
    AndesCheckBox(enabled = true)           // Manual adicional
}
```

### P: ¿216 snapshots no es demasiado?
**R:** Depende:
- ✅ Para componentes críticos: Vale la pena
- ⚠️ Para componentes simples: Tal vez es excesivo
- 💡 Considera agrupar: Prueba combinaciones importantes, no todas

---

## 🎓 **Mejores Prácticas**

### ✅ BIEN: Enum Completo

```kotlin
enum class StateConfig(val state: State) {
    Active(State.ACTIVE),      // ✅ Todos
    Inactive(State.INACTIVE),  // ✅ los
    Pending(State.PENDING),    // ✅ estados
}
```

### ❌ MAL: Enum Incompleto

```kotlin
enum class StateConfig(val state: State) {
    Active(State.ACTIVE),      // ✅
    Inactive(State.INACTIVE),  // ✅
    // ❌ Falta State.PENDING
}

// El test no cubre PENDING!
```

### ✅ BIEN: Nombrado Descriptivo

```kotlin
enum class AndesCheckBoxSelectedConfig  // ← Claro qué es
enum class AndesCheckBoxIsEnabledConfig // ← Claro qué es
```

### ⚠️ Considera: Reducir Combinaciones

```kotlin
// Opción 1: Todos vs todos = 216 combinaciones
@Test fun test(
    @TestParameter p1: C1,  // 3
    @TestParameter p2: C2,  // 2
    @TestParameter p3: C3,  // 2
    @TestParameter p4: C4,  // 2
    @TestParameter p5: C5,  // 3
    @TestParameter p6: C6,  // 3
)

// Opción 2: Tests separados = 13 combinaciones
@Test fun testStates(@TestParameter state: C1) { }  // 3
@Test fun testEnabled(@TestParameter enabled: C2) { }  // 2
@Test fun testError(@TestParameter error: C3) { }  // 2
@Test fun testHighlight(@TestParameter highlight: C4) { }  // 2
@Test fun testLeading(@TestParameter leading: C5) { }  // 3
@Test fun testTrailing(@TestParameter trailing: C6) { }  // 3

// Total: 3 + 2 + 2 + 2 + 3 + 3 = 15 tests
// vs 216 tests

// ✅ Más rápido, menos combinaciones redundantes
// ⚠️ Pero no prueba interacciones entre parámetros
```

---

**Versión:** 1.1.0 (Feature en desarrollo)  
**Status:** 🚧 Implementación parcial  
**Tu feedback:** Crítico para priorizar esta feature! ⭐

