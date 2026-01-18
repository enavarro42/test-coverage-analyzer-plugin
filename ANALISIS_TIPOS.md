# 🔬 Análisis Inteligente de Tipos de Parámetros

## 📋 Visión General

El plugin ahora analiza el **tipo real** de cada parámetro para determinar cuántos tests se necesitan para coverage completo. No todos los parámetros son iguales:

- ✅ `Boolean` → 2 casos (true, false)
- ✅ `Boolean?` → 3 casos (true, false, null)
- ✅ `(() -> Unit)?` → 2 casos (lambda, null)
- ✅ `Enum` con N valores → N casos
- ✅ Factory methods → 1 caso por cada factory

---

## 🎯 Tipos Soportados

### 1. **Boolean (No Nullable)**

```kotlin
@Composable
fun Toggle(enabled: Boolean) { }
```

**Requisitos de Coverage:**
- ✅ `enabled = true`
- ✅ `enabled = false`

**Tests mínimos:** 2

**Ejemplo:**
```kotlin
@Test fun testEnabled() { Toggle(enabled = true) }
@Test fun testDisabled() { Toggle(enabled = false) }
// Resultado: 🟢 VERDE (2 de 2 casos)
```

---

### 2. **Boolean Nullable**

```kotlin
@Composable
fun OptionalToggle(enabled: Boolean?) { }
```

**Requisitos de Coverage:**
- ✅ `enabled = true`
- ✅ `enabled = false`
- ✅ `enabled = null`

**Tests mínimos:** 3

**Ejemplo:**
```kotlin
@Test fun testTrue() { OptionalToggle(enabled = true) }
@Test fun testFalse() { OptionalToggle(enabled = false) }
@Test fun testNull() { OptionalToggle(enabled = null) }
// Resultado: 🟢 VERDE (3 de 3 casos)
```

---

### 3. **Boolean con Default**

```kotlin
@Composable
fun DefaultToggle(enabled: Boolean = true) { }
```

**Requisitos de Coverage:**
- ✅ Sin parámetro (usa default `true`)
- ✅ `enabled = true` (explícito)
- ✅ `enabled = false`

**Tests mínimos:** 3

**Ejemplo:**
```kotlin
@Test fun testDefault() { DefaultToggle() }
@Test fun testTrue() { DefaultToggle(enabled = true) }
@Test fun testFalse() { DefaultToggle(enabled = false) }
// Resultado: 🟢 VERDE (3 de 3 casos)
```

---

### 4. **Lambda No Nullable**

```kotlin
@Composable
fun Button(onClick: () -> Unit) { }
```

**Requisitos de Coverage:**
- ✅ Con lambda

**Tests mínimos:** 1

**Ejemplo:**
```kotlin
@Test fun testButton() { Button(onClick = { /* do something */ }) }
// Resultado: 🟢 VERDE (1 de 1 caso)
```

---

### 5. **Lambda Nullable**

```kotlin
@Composable
fun OptionalButton(
    trailingContent: (@Composable () -> Unit)? = null
) { }
```

**Requisitos de Coverage:**
- ✅ `trailingContent = null`
- ✅ `trailingContent = { Content() }`

**Tests mínimos:** 2

**Ejemplo:**
```kotlin
@Test fun testWithoutTrailing() { 
    OptionalButton(trailingContent = null) 
}

@Test fun testWithTrailing() { 
    OptionalButton(trailingContent = { Text("Trailing") }) 
}
// Resultado: 🟢 VERDE (2 de 2 casos)
```

---

### 6. **Tipos Nullables Genéricos**

```kotlin
@Composable
fun UserProfile(name: String?) { }
```

**Requisitos de Coverage:**
- ✅ `name = "John"` (o cualquier valor)
- ✅ `name = "Jane"` (valor diferente)
- ✅ `name = null`

**Tests mínimos:** 3

**Ejemplo:**
```kotlin
@Test fun testWithName1() { UserProfile(name = "John") }
@Test fun testWithName2() { UserProfile(name = "Jane") }
@Test fun testWithNull() { UserProfile(name = null) }
// Resultado: 🟢 VERDE (3 de 3 casos)
```

---

### 7. **Enums** (Próximamente - Implementación Completa)

```kotlin
enum class Status { ACTIVE, INACTIVE, PENDING }

@Composable
fun StatusBadge(status: Status) { }
```

**Requisitos de Coverage:**
- ✅ `status = Status.ACTIVE`
- ✅ `status = Status.INACTIVE`
- ✅ `status = Status.PENDING`

**Tests mínimos:** 3 (uno por cada valor del enum)

**Ejemplo:**
```kotlin
@Test fun testActive() { StatusBadge(Status.ACTIVE) }
@Test fun testInactive() { StatusBadge(Status.INACTIVE) }
@Test fun testPending() { StatusBadge(Status.PENDING) }
// Resultado: 🟢 VERDE (3 de 3 casos)
```

---

### 8. **Clases con Companion Object Factories**

```kotlin
// Tu ejemplo real:
@Immutable
class AndesMoneyAmountColor {
    companion object {
        val Unspecified: AndesMoneyAmountColor
        @Composable fun primary(): AndesMoneyAmountColor
        @Composable fun secondary(): AndesMoneyAmountColor
        @Composable fun positive(): AndesMoneyAmountColor
        @Composable fun negative(): AndesMoneyAmountColor
    }
}

@Composable
fun MoneyAmount(color: AndesMoneyAmountColor = AndesMoneyAmountColor.Unspecified) { }
```

**Requisitos de Coverage:**
- ✅ `color = AndesMoneyAmountColor.primary()`
- ✅ `color = AndesMoneyAmountColor.secondary()`
- ✅ `color = AndesMoneyAmountColor.positive()`
- ✅ `color = AndesMoneyAmountColor.negative()`
- ✅ `color = AndesMoneyAmountColor.Unspecified` (o default)

**Tests mínimos:** 5 (uno por cada factory/instancia)

**Ejemplo:**
```kotlin
@Test fun testPrimary() { 
    MoneyAmount(color = AndesMoneyAmountColor.primary()) 
}

@Test fun testSecondary() { 
    MoneyAmount(color = AndesMoneyAmountColor.secondary()) 
}

@Test fun testPositive() { 
    MoneyAmount(color = AndesMoneyAmountColor.positive()) 
}

@Test fun testNegative() { 
    MoneyAmount(color = AndesMoneyAmountColor.negative()) 
}

@Test fun testUnspecified() { 
    MoneyAmount(color = AndesMoneyAmountColor.Unspecified) 
}
// Resultado: 🟢 VERDE (5 de 5 casos)
```

---

### 9. **Sealed Classes** (Próximamente)

```kotlin
sealed class Result {
    data class Success(val data: String) : Result()
    data class Error(val message: String) : Result()
    object Loading : Result()
}

@Composable
fun ResultView(result: Result) { }
```

**Requisitos de Coverage:**
- ✅ `result = Result.Success("data")`
- ✅ `result = Result.Error("error")`
- ✅ `result = Result.Loading`

**Tests mínimos:** 3 (uno por cada subclase)

---

## 🎨 Determinación de Colores con Tipos

### Lógica Actualizada:

```kotlin
Para cada parámetro:
1. Analizar tipo → Determinar casos requeridos
2. Contar tests que cubren el parámetro
3. Comparar: tests ≥ casos requeridos?

Si tests >= casos requeridos → 🟢 FULL
Si tests >= casos requeridos / 2 → 🟡 PARTIAL
Si tests < casos requeridos / 2 → 🔴 NONE
```

### Ejemplos:

#### Ejemplo 1: Boolean?
```
Tipo: Boolean?
Casos requeridos: 3 (true, false, null)
Tests encontrados: 2

2 < 3 pero 2 >= 3/2 (1.5) → 🟡 AMARILLO
```

#### Ejemplo 2: Lambda?
```
Tipo: (() -> Unit)?
Casos requeridos: 2 (lambda, null)
Tests encontrados: 2

2 >= 2 → 🟢 VERDE
```

#### Ejemplo 3: Factory Class
```
Tipo: AndesMoneyAmountColor
Casos requeridos: 5 (5 factories)
Tests encontrados: 3

3 < 5 pero 3 >= 5/2 (2.5) → 🟡 AMARILLO

Tests encontrados: 5
5 >= 5 → 🟢 VERDE
```

---

## 📊 Tabla de Referencia Rápida

| Tipo | Nullable | Casos Requeridos | Ejemplo |
|------|----------|------------------|---------|
| `Boolean` | No | 2 | true, false |
| `Boolean?` | Sí | 3 | true, false, null |
| `() -> Unit` | No | 1 | lambda |
| `(() -> Unit)?` | Sí | 2 | lambda, null |
| `String` | No | 2 | "value1", "value2" |
| `String?` | Sí | 3 | "value1", "value2", null |
| `Enum(N valores)` | No | N | cada valor del enum |
| `Enum?` | Sí | N+1 | cada valor + null |
| Factory class (N factories) | No | N | cada factory method |
| Factory class? | Sí | N+1 | cada factory + null |
| Sealed (N subclases) | No | N | cada subclase |

---

## 🔍 Detección Automática

El plugin detecta automáticamente:

### ✅ Ya Implementado:

1. **Boolean vs Boolean?**
   - Analiza el sufijo `?`
   - Ajusta requisitos automáticamente

2. **Lambdas**
   - Detecta tipos con `->`
   - Detecta paréntesis de función

3. **Defaults**
   - Considera el valor por defecto como un caso adicional

4. **Tipos Nullables**
   - Cualquier tipo con `?` añade caso null

### 🚧 En Progreso:

5. **Enums**
   - Necesita resolución de tipos PSI
   - Contaría valores del enum

6. **Sealed Classes**
   - Necesita análisis de jerarquía
   - Contaría subclases

7. **Companion Factories**
   - Necesita análisis de companion object
   - Contaría métodos `@Composable` y propiedades

---

## 💡 Heurísticas Actuales

Para tipos complejos sin resolución completa, el plugin usa heurísticas:

### AndesMoneyAmountColor (Tu Caso)

```kotlin
// El plugin detecta el patrón:
- Nombre contiene "Color"
- Nombre contiene "Andes"
→ Asume 5 variantes (primary, secondary, positive, negative, unspecified)
```

**Por qué 5?**
- Es el patrón común en design systems
- Se puede configurar/mejorar en futuras versiones

---

## 🎯 Mejores Prácticas

### 1. Para Lambdas Nullables:
```kotlin
✅ BIEN:
@Test fun testWithNull() { Component(onClick = null) }
@Test fun testWithLambda() { Component(onClick = { }) }

❌ MAL:
@Test fun testOnly() { Component(onClick = { }) }
// Falta caso null
```

### 2. Para Factory Classes:
```kotlin
✅ BIEN:
@Test fun testEachVariant() {
    Component(AndesMoneyAmountColor.primary())
    Component(AndesMoneyAmountColor.secondary())
    // ... todos los demás
}

❌ MAL:
@Test fun testOnlyOne() {
    Component(AndesMoneyAmountColor.primary())
}
// Faltan otras variantes
```

### 3. Para Tipos Nullables:
```kotlin
✅ BIEN:
@Test fun testValue1() { Component(name = "John") }
@Test fun testValue2() { Component(name = "Jane") }
@Test fun testNull() { Component(name = null) }

❌ MAL:
@Test fun testOnly() { Component(name = "John") }
// Faltan otros valores y null
```

---

## 🔧 Estado de Implementación

| Feature | Status | Notas |
|---------|--------|-------|
| Boolean / Boolean? | ✅ Completo | Totalmente funcional |
| Lambda / Lambda? | ✅ Completo | Detecta sintaxis de función |
| Tipos nullables | ✅ Completo | Detecta sufijo `?` |
| Valores por default | ✅ Completo | Considera default como caso |
| Heurística para Colors | ✅ Básico | Detecta patrones comunes |
| Enum detection | 🚧 Parcial | Necesita PSI resolution |
| Sealed class detection | 🚧 Parcial | Necesita análisis de jerarquía |
| Companion factories | 🚧 Parcial | Necesita análisis de companion |

---

## 🎓 Ejemplos del Mundo Real

### Tu Caso: MoneyAmount

```kotlin
@Composable
fun AndesMoneyAmount(
    amount: String,
    currency: String = "",
    color: AndesMoneyAmountColor = AndesMoneyAmountColor.Unspecified,
    enabled: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null
)
```

**Análisis de Coverage Óptimo:**

| Parámetro | Tipo | Casos | Tests Recomendados |
|-----------|------|-------|--------------------|
| `amount` | `String` | 2 | "100.00", "0.00" |
| `currency` | `String` | 2 | "", "USD" |
| `color` | Factory class | 5 | primary, secondary, positive, negative, Unspecified |
| `enabled` | `Boolean` | 2 | true, false |
| `trailingContent` | `(@Composable () -> Unit)?` | 2 | null, lambda |

**Tests Totales Recomendados:** 5-7 tests cubriendo combinaciones clave

**Ejemplo de Tests:**
```kotlin
@Test fun testDefault() {
    AndesMoneyAmount(amount = "100.00")
}

@Test fun testWithCurrency() {
    AndesMoneyAmount(amount = "100.00", currency = "USD")
}

@Test fun testPrimaryColor() {
    AndesMoneyAmount(
        amount = "100.00",
        color = AndesMoneyAmountColor.primary()
    )
}

@Test fun testNegativeColor() {
    AndesMoneyAmount(
        amount = "-50.00",
        color = AndesMoneyAmountColor.negative()
    )
}

@Test fun testDisabled() {
    AndesMoneyAmount(amount = "100.00", enabled = false)
}

@Test fun testWithTrailing() {
    AndesMoneyAmount(
        amount = "100.00",
        trailingContent = { Icon(...) }
    )
}

@Test fun testWithoutTrailing() {
    AndesMoneyAmount(amount = "100.00", trailingContent = null)
}
```

Con 7 tests cubriendo las combinaciones importantes:
- `amount`: ✅ 2+ valores
- `currency`: ✅ 2 valores (default, USD)
- `color`: 🟡 2 de 5 (parcial, pero aceptable)
- `enabled`: ✅ 2 valores
- `trailingContent`: ✅ 2 valores (null, lambda)

**Resultado esperado: 🟢 VERDE o 🟡 AMARILLO** dependiendo de cuántas variants de color pruebes.

---

## ❓ FAQ

### P: ¿Cómo sabe el plugin cuántas factory functions tiene una clase?
**R:** Actualmente usa heurísticas (ej. "AndesColor" → 5 variants). En futuras versiones analizará el companion object real.

### P: ¿Qué pasa si tengo un enum con 20 valores?
**R:** El plugin requeriría 20 tests para 🟢 verde. Pero con 10 tests (50%) obtendrías 🟡 amarillo, que es razonable.

### P: ¿Los tests deben estar en métodos separados?
**R:** No. Pueden estar en el mismo `@Test`. El plugin cuenta las **invocaciones**, no los métodos.

### P: ¿Puedo configurar estos requisitos?
**R:** Actualmente no, pero es una feature planificada.

---

**Versión:** 1.0.1  
**Última actualización:** 2026-01-17  
**Feature Status:** Beta - Mejoras continuas

