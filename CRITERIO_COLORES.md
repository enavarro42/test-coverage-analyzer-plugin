# 🎨 Criterio de Colores para Coverage

## 📊 Resumen de Colores

| Color | Emoji | Status | Significado |
|-------|-------|--------|-------------|
| 🟢 Verde | `FULL` | Completamente Testeado | Todos los escenarios importantes están cubiertos |
| 🟡 Amarillo | `PARTIAL` | Parcialmente Testeado | Hay tests pero faltan escenarios |
| 🔴 Rojo | `NONE` | Sin Tests | No se encontraron tests |

---

## 🎯 Criterio Detallado

### 🔴 **ROJO (NONE) - Sin Tests**

Se muestra cuando:
- ❌ No hay ningún test que llame a tu función/composable
- ❌ La función nunca es referenciada en archivos de test

**Ejemplo:**
```kotlin
@Composable
fun UntestedComposable() { }  // 🔴 Rojo - Sin tests
```

---

### 🟡 **AMARILLO (PARTIAL) - Parcialmente Testeado**

Se muestra cuando:

#### Para funciones CON parámetros:
- ⚠️ Hay tests, pero solo 1 test que usa la función
- ⚠️ Algún parámetro solo aparece en 1 test
- ⚠️ No se cubren suficientes escenarios

#### Para funciones SIN parámetros:
- ⚠️ Solo hay 1 test (se necesitan al menos 2 para diferentes escenarios)

**Ejemplos:**
```kotlin
// Caso 1: Solo 1 test
@Composable
fun MyComposable(name: String) { }
// Test:
@Test fun test() { MyComposable("test") }  // 🟡 Amarillo - Solo 1 test

// Caso 2: Parámetro en 1 solo test
@Composable
fun UserCard(name: String, age: Int) { }
// Tests:
@Test fun test1() { UserCard("John", 25) }
@Test fun test2() { UserCard("Jane", 30) }  
// 🟡 Amarillo - Ambos parámetros testeados, pero pocos escenarios
```

---

### 🟢 **VERDE (FULL) - Completamente Testeado**

Se muestra cuando:

#### Regla General:
- ✅ Hay 2 o más tests que llaman a la función
- ✅ Se cubren múltiples escenarios

#### Casos Especiales:

##### 1. **Parámetros Booleanos**
```kotlin
@Composable
fun ToggleButton(enabled: Boolean) { }

// Tests (mínimo 2 tests):
@Test fun testEnabled() { ToggleButton(enabled = true) }
@Test fun testDisabled() { ToggleButton(enabled = false) }
// 🟢 Verde - Cubre true/false
```

##### 2. **Parámetro Boolean con Valor por Defecto**
```kotlin
@Composable
fun NoCoverageComposable2(enabled: Boolean = true) { }

// Tests (mínimo 3 tests recomendados):
@Test fun testDefault() { NoCoverageComposable2() }           // default
@Test fun testEnabled() { NoCoverageComposable2(enabled = true) }   // explicit true
@Test fun testDisabled() { NoCoverageComposable2(enabled = false) } // explicit false
// 🟢 Verde - Cubre default, true y false
```

**¿Por qué 3 tests?**
- Test 1: Verifica el valor por defecto (`true`)
- Test 2: Verifica explícitamente `enabled = true`
- Test 3: Verifica explícitamente `enabled = false`

##### 3. **Funciones sin Parámetros**
```kotlin
@Composable
fun SimpleComponent() { }

// Tests (mínimo 2):
@Test fun testSimpleComponent() { SimpleComponent() }
@Test fun testSimpleComponentInDifferentContext() { SimpleComponent() }
// 🟢 Verde - Múltiples escenarios
```

##### 4. **Múltiples Parámetros con 3+ Tests**
```kotlin
@Composable
fun ComplexComponent(
    title: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) { }

// Tests (3+ tests):
@Test fun testDefault() { ComplexComponent("Title", onClick = {}) }
@Test fun testEnabled() { ComplexComponent("Title", true, {}) }
@Test fun testDisabled() { ComplexComponent("Title", false, {}) }
// 🟢 Verde - 3+ tests cubren bien los parámetros
```

##### 5. **Ratio de Cobertura ≥ 80%**
Si tienes muchos parámetros y al menos 80% están cubiertos (FULL o PARTIAL) con 3+ tests:
```kotlin
@Composable
fun ManyParams(p1: String, p2: Int, p3: Boolean, p4: String?, p5: Long) { }

// 4 de 5 parámetros cubiertos con 3+ tests = 80%
// 🟢 Verde - Cobertura suficiente
```

---

## 🧮 Lógica de Determinación

### Para cada PARÁMETRO:

```
┌─────────────────────────────────────────────────────────┐
│ ¿Parámetro usado en tests?                              │
├─────────────────────────────────────────────────────────┤
│ NO tests        → 🔴 NONE                               │
│ 1 test          → 🟡 PARTIAL                            │
│ 2+ tests        → 🟢 FULL                               │
│                                                          │
│ Excepciones:                                             │
│ • Boolean + 2+ tests → 🟢 FULL (true/false cubiertos)  │
│ • 3+ tests totales  → 🟢 FULL (múltiples escenarios)   │
└─────────────────────────────────────────────────────────┘
```

### Para la FUNCIÓN completa:

```
┌─────────────────────────────────────────────────────────┐
│ Status de la Función                                     │
├─────────────────────────────────────────────────────────┤
│ Sin tests                    → 🔴 NONE                  │
│                                                          │
│ Sin parámetros:                                          │
│   • 1 test                   → 🟡 PARTIAL              │
│   • 2+ tests                 → 🟢 FULL                 │
│                                                          │
│ Con parámetros:                                          │
│   • Todos params FULL        → 🟢 FULL                 │
│   • Algunos params covered   → 🟡 PARTIAL              │
│   • 3+ tests + 80% coverage  → 🟢 FULL                 │
│                                                          │
│ Caso especial (1 param Boolean + 3 tests):              │
│   • 1 param Boolean + 3 tests → 🟢 FULL                │
└─────────────────────────────────────────────────────────┘
```

---

## 📝 Ejemplos Prácticos

### Ejemplo 1: Tu Caso Real

```kotlin
@Composable
fun NoCoverageComposable2(enabled: Boolean = true) { }

// Tests en archivo de snapshots:
@Test
fun testNoCoverageComposable2() {
    NoCoverageComposable2()                    // Test 1: default (true)
    NoCoverageComposable2(enabled = true)      // Test 2: explicit true
    NoCoverageComposable2(enabled = false)     // Test 3: explicit false
}
```

**Análisis:**
- ✅ 3 tests encontrados
- ✅ Parámetro `enabled` es Boolean
- ✅ 3+ tests + parámetro Boolean
- ✅ Cubre: default, true, false

**Resultado: 🟢 VERDE (FULL)**

---

### Ejemplo 2: Composable Simple sin Parámetros

```kotlin
@Composable
fun Logo() { }

// Tests:
@Test fun testLogo() { Logo() }
@Test fun testLogoInDarkTheme() { /* Logo() en tema oscuro */ }
```

**Análisis:**
- ✅ 2 tests
- ✅ Sin parámetros → solo cuenta cantidad de tests

**Resultado: 🟢 VERDE (FULL)**

---

### Ejemplo 3: Composable con Múltiples Parámetros

```kotlin
@Composable
fun UserProfile(
    name: String,
    age: Int,
    email: String?,
    isVerified: Boolean = false
) { }

// Tests:
@Test fun testUserProfile1() {
    UserProfile("John", 25, "john@test.com", true)
}

@Test fun testUserProfile2() {
    UserProfile("Jane", 30, null, false)
}

@Test fun testUserProfile3() {
    UserProfile("Bob", 35, "bob@test.com")  // usa default isVerified
}
```

**Análisis:**
- ✅ 3 tests
- ✅ 4 parámetros, todos usados en múltiples tests
- ✅ `isVerified` (Boolean) en 2+ tests
- ✅ 3+ tests totales

**Resultado: 🟢 VERDE (FULL)**

---

### Ejemplo 4: Coverage Parcial

```kotlin
@Composable
fun Button(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    variant: ButtonVariant = ButtonVariant.PRIMARY
) { }

// Tests:
@Test fun testButton() {
    Button("Click me", onClick = {})  // Solo usa defaults
}
```

**Análisis:**
- ⚠️ Solo 1 test
- ⚠️ `enabled` solo en 1 test (default)
- ⚠️ `variant` solo en 1 test (default)
- ⚠️ No se prueban valores no-default

**Resultado: 🟡 AMARILLO (PARTIAL)**

**Recomendación:**
```kotlin
@Test fun testButtonEnabled() {
    Button("Click", {}, enabled = true)
}

@Test fun testButtonDisabled() {
    Button("Click", {}, enabled = false)
}

@Test fun testButtonVariants() {
    Button("Click", {}, variant = ButtonVariant.SECONDARY)
}
```

---

## 🎓 Mejores Prácticas

### Para obtener 🟢 Verde (FULL):

#### 1. **Funciones sin parámetros:**
```kotlin
✅ Mínimo 2 tests en diferentes contextos
```

#### 2. **Funciones con parámetros Boolean:**
```kotlin
✅ Mínimo 2 tests (true/false)
✅ Si tiene default: 3 tests (default, true, false)
```

#### 3. **Funciones con parámetros opcionales:**
```kotlin
✅ Prueba con y sin el parámetro
✅ Prueba diferentes valores
```

#### 4. **Funciones con múltiples parámetros:**
```kotlin
✅ Mínimo 3 tests
✅ Cubre diferentes combinaciones
✅ Prueba edge cases
```

#### 5. **Composables complejos:**
```kotlin
✅ Unit tests para lógica
✅ Snapshot tests para UI
✅ Tests de integración
```

---

## 🔧 Configuración del Plugin

El criterio de colores NO es configurable actualmente, pero sigue estas reglas consistentes:

```
🔴 NONE     → No tests
🟡 PARTIAL  → 1 test o cobertura incompleta  
🟢 FULL     → 2+ tests o cobertura completa
```

---

## 📊 Resumen Visual

```
┌────────────────────────────────────────────────────────────┐
│                  CRITERIO DE COLORES                       │
├────────────────────────────────────────────────────────────┤
│                                                             │
│  SIN PARÁMETROS:                                            │
│    0 tests → 🔴                                            │
│    1 test  → 🟡                                            │
│    2+ tests → 🟢                                           │
│                                                             │
│  CON PARÁMETROS:                                            │
│    0 tests → 🔴                                            │
│    1 test  → 🟡                                            │
│    2+ tests + todos params cubiertos → 🟢                 │
│    3+ tests + 80% params cubiertos → 🟢                   │
│                                                             │
│  PARÁMETROS BOOLEAN:                                        │
│    2+ tests → 🟢 (asume true/false)                       │
│                                                             │
│  BOOLEAN CON DEFAULT:                                       │
│    3+ tests → 🟢 (default, true, false)                   │
│                                                             │
└────────────────────────────────────────────────────────────┘
```

---

## ❓ FAQ

### P: ¿Por qué necesito 3 tests para un Boolean con default?
**R:** Porque quieres probar:
1. El comportamiento por defecto
2. El comportamiento cuando explícitamente es `true`
3. El comportamiento cuando explícitamente es `false`

### P: ¿Los 3 tests deben estar en métodos separados?
**R:** No necesariamente. Pueden estar en el mismo método `@Test`. El plugin cuenta las veces que se llama a tu función, no el número de métodos de test.

### P: ¿Cómo sabe el plugin si un parámetro está cubierto?
**R:** Actualmente, el plugin asume que si una función es llamada en un test, todos sus parámetros están siendo probados en ese test. Es una simplificación, pero funciona bien en la práctica.

### P: ¿Puedo configurar estos criterios?
**R:** En la versión actual no, pero es una mejora futura planificada.

### P: Mi función tiene 10 parámetros, ¿necesito 10+ tests?
**R:** No. Con 3+ tests que cubran al menos 80% de los parámetros, obtendrás 🟢 verde.

---

**Versión:** 1.0.0  
**Última actualización:** 2026-01-17

