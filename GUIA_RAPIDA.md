# Plugin de Análisis de Cobertura de Tests - Guía Rápida

## 📋 Resumen

Este plugin para Android Studio te permite visualizar en tiempo real qué partes de tu código están cubiertas por tests unitarios y tests de snapshot (como Paparazzi).

## 🎯 ¿Qué hace el plugin?

El plugin analiza tu código y muestra indicadores visuales:

- **🟢 Verde**: Código completamente testeado (todos los parámetros y escenarios cubiertos)
- **🟡 Amarillo**: Código parcialmente testeado (algunos tests pero incompleto)
- **🔴 Rojo**: Código sin tests

## 🚀 Cómo usarlo

### 1. Indicadores en el Gutter (margen izquierdo)

Al abrir cualquier archivo Kotlin, verás círculos de colores en el margen izquierdo:

```kotlin
🟢 fun calculateTotal(price: Double, tax: Double): Double {  // Bien testeado
    return price + tax
}

🔴 fun processOrder(orderId: String): Result {  // Sin tests
    // ...
}
```

**Haz clic en el círculo** para:
- Ver detalles de cobertura
- Navegar directamente al test

### 2. Hints Inline para Parámetros

Verás indicadores junto a cada parámetro:

```kotlin
fun validateUser(
    userId: String,      // 🟢 ✓ Testeado
    email: String,       // 🟡 ⚠ Parcial
    phone: String?       // 🔴 ✗ Sin tests
): ValidationResult
```

### 3. Menú Contextual

**Click derecho** en cualquier función o clase → **"Analyze Test Coverage"**

Esto muestra un reporte detallado:
```
Function: processPayment
Status: 🟡 Partially Tested

Tests Found: 2
  • Unit tests: 2

Tests:
  • test_processPayment_withValidCard
  • test_processPayment_withExpiredCard

Parameter Coverage:
  🟢 cardNumber: Fully Tested (3 scenarios)
  🟡 amount: Partially Tested
  🔴 currency: Not Tested

Overall Coverage: 67%
```

### 4. Ventana de Herramientas

**View → Tool Windows → Test Coverage**

Muestra:
- Resumen de cobertura del proyecto
- Lista de funciones/clases organizadas por módulo
- Filtros por estado (testeado/sin testear)
- Click para navegar

## ⚙️ Configuración

**Settings/Preferences → Tools → Test Coverage Analyzer**

Opciones disponibles:
- ✅ Habilitar/deshabilitar análisis
- 🎨 Mostrar/ocultar iconos en gutter
- 💡 Mostrar/ocultar hints inline
- ⚠️ Mostrar/ocultar warnings
- 🔍 Mostrar solo código sin testear
- 📊 Incluir tests de snapshot (Paparazzi)

## 🧪 Tipos de Tests Soportados

### Tests Unitarios
```kotlin
@Test
fun `test user validation with valid data`() {
    val result = validateUser("123", "test@email.com")
    assertTrue(result.isValid)
}
```

### Tests Parametrizados
```kotlin
@ParameterizedTest
@ValueSource(strings = ["", "invalid", "test@test.com"])
fun `test email validation with different inputs`(email: String) {
    // ...
}
```

### Tests de Snapshot (Paparazzi)
```kotlin
@Test
fun `snapshot of user card with different states`() {
    paparazzi.snapshot {
        UserCard(user = testUser)
    }
}
```

## 📊 Cómo se Determina la Cobertura

| Estado | Criterio |
|--------|----------|
| 🟢 **Completo** | Todos los parámetros testeados con múltiples escenarios O existen 2+ tests |
| 🟡 **Parcial** | Existen algunos tests pero no todos los parámetros/escenarios están cubiertos |
| 🔴 **Sin Coverage** | No se encontraron tests |

### Cobertura de Parámetros

El plugin analiza si cada parámetro se prueba con diferentes valores:

```kotlin
fun processUser(
    userId: String,      // ¿Se prueba con null, empty, valores válidos?
    status: UserStatus,  // ¿Se prueban todos los estados posibles?
    settings: Settings?  // ¿Se prueba con null y con objeto?
)
```

**Ejemplo de buen coverage:**
```kotlin
@Test
fun `process user with null userId returns error`() { ... }

@Test
fun `process user with empty userId returns error`() { ... }

@Test
fun `process user with valid userId succeeds`() { ... }

@Test
fun `process user with active status`() { ... }

@Test
fun `process user with inactive status`() { ... }

@Test
fun `process user with null settings uses defaults`() { ... }

@Test
fun `process user with custom settings`() { ... }
```

Esto daría **🟢 Verde** para todos los parámetros.

## 🎨 Interpretando los Colores

### 🟢 Verde - Todo Bien
- La función tiene tests
- Todos los parámetros están testeados
- Múltiples escenarios cubiertos
- **Acción**: ¡Nada! Buen trabajo

### 🟡 Amarillo - Mejorable
- La función tiene algunos tests
- Pero faltan casos edge
- O algunos parámetros no están testeados completamente
- **Acción**: Agregar más casos de test

### 🔴 Rojo - Necesita Atención
- No se encontraron tests para esta función
- **Acción**: Crear tests unitarios

## 💡 Tips de Uso

### 1. Usa el plugin durante el desarrollo
Antes de hacer commit, revisa que tu código nuevo tenga indicadores verdes.

### 2. Navega rápidamente a los tests
En lugar de buscar manualmente el archivo de test, haz click en el indicador.

### 3. Identifica código legacy sin tests
Filtra por "solo sin testear" para encontrar código que necesita tests.

### 4. Combina con TDD
El plugin te ayuda a visualizar si tus tests cubren todos los casos mientras desarrollas.

## 🔄 Refrescar el Análisis

Si los indicadores no se actualizan:

1. **Automático**: El plugin se actualiza al guardar archivos
2. **Manual**: Click derecho → "Refresh Coverage"
3. **Tool Window**: Usa el botón de refresh en la ventana de herramientas

## 🐛 Troubleshooting

### Los indicadores no aparecen
- Verifica que el plugin esté habilitado en Settings
- Asegúrate de que estás en un archivo Kotlin o Java
- Intenta refrescar el análisis

### El plugin no encuentra mis tests
- Verifica que tus tests tengan la anotación `@Test`
- Los archivos de test deben estar en carpetas `test/` o `androidTest/`
- Los nombres deben seguir convenciones: `ClassNameTest.kt`

### Performance lenta
- El plugin usa caché para ser rápido
- Si es necesario, deshabilita análisis de clases en Settings
- Considera mostrar solo código sin testear

## 📚 Recursos Adicionales

- **README.md**: Documentación completa en inglés
- **GitHub Issues**: Reportar bugs o solicitar features
- **Settings**: Personaliza el comportamiento del plugin

---

## 🎯 Ejemplo Completo

**Código:**
```kotlin
data class User(val id: String, val name: String, val email: String?)

fun validateAndSaveUser(user: User, validate: Boolean = true): Result<Unit> {
    if (validate && !isValidEmail(user.email)) {
        return Result.failure(InvalidEmailException())
    }
    // ... guardar en BD
    return Result.success(Unit)
}
```

**Tests:**
```kotlin
class UserValidationTest {
    
    @Test
    fun `validate and save user with valid data succeeds`() {
        val user = User("123", "John", "john@test.com")
        val result = validateAndSaveUser(user)
        assertTrue(result.isSuccess)
    }
    
    @Test
    fun `validate and save user with invalid email fails`() {
        val user = User("123", "John", "invalid")
        val result = validateAndSaveUser(user)
        assertTrue(result.isFailure)
    }
    
    @Test
    fun `validate and save user with null email when validation disabled`() {
        val user = User("123", "John", null)
        val result = validateAndSaveUser(user, validate = false)
        assertTrue(result.isSuccess)
    }
}
```

**Resultado en el Plugin:**

```
Function: validateAndSaveUser
Status: 🟢 Fully Tested

Tests: 3 unit tests

Parameter Coverage:
  🟢 user: Fully Tested (3 scenarios)
  🟢 validate: Fully Tested (2 scenarios)

Overall Coverage: 100%
```

¡Éxito! 🎉

