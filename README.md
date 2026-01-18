# Test Coverage Analyzer Plugin for Android Studio

![Plugin Version](https://img.shields.io/badge/version-1.0.0-blue)
![Android Studio](https://img.shields.io/badge/Android%20Studio-2024.2+-green)

A powerful IntelliJ/Android Studio plugin that provides **real-time test coverage visualization** directly in your IDE. See at a glance which functions, classes, and parameters are covered by unit tests and snapshot tests.

## ✨ Features

### 🎨 Visual Indicators

- **🟢 Green (FULL)**: Fully tested - 2+ tests covering all important scenarios
- **🟡 Yellow (PARTIAL)**: Partially tested - only 1 test or incomplete coverage
- **🔴 Red (NONE)**: Not tested - no tests found

> 📖 **Detailed color criteria:** See [CRITERIO_COLORES.md](CRITERIO_COLORES.md) for complete explanation of how colors are determined, including special cases for Boolean parameters, default values, and more.

### 📍 Gutter Icons
Visual indicators appear in the left margin (gutter) next to your code:

![Gutter Icons Demo](art/gutter-demo.png)

### 💡 Inline Hints
Parameter-level coverage information displayed inline:

```kotlin
fun processUser(
    userId: String,      // 🟢 ✓
    name: String,        // 🟡 ⚠
    email: String?       // 🔴 ✗
) { ... }
```

### ⚠️ Warnings
Real-time warnings for untested code with actionable suggestions

### 🔍 Tool Window
Comprehensive coverage reports with:
- Project-wide coverage overview
- Module/package/file breakdown
- Click to navigate to tests
- Filter by coverage status

### 🧪 Test Type Support

- **Unit Tests**: JUnit, TestNG, Kotlin Test
- **Snapshot Tests**: Paparazzi, Screenshot tests
- **Parameterized Tests**: Automatic detection of multiple test scenarios

## 🚀 Installation

### From JetBrains Marketplace (Coming Soon)

1. Open Android Studio/IntelliJ IDEA
2. Go to **Settings/Preferences** → **Plugins** → **Marketplace**
3. Search for "Test Coverage Analyzer"
4. Click **Install**
5. Restart IDE

### Manual Installation

1. Download the latest release from [Releases](https://github.com/yourusername/test-coverage-analyzer-plugin/releases)
2. Go to **Settings/Preferences** → **Plugins** → ⚙️ → **Install Plugin from Disk**
3. Select the downloaded `.zip` file
4. Restart IDE

## 📖 Usage

### Analyze Coverage

**Option 1: Context Menu (Recommended for Fresh Analysis)**
- Right-click on any file, function, or class
- Select **"Analyze Test Coverage"**
- ⚡ **This automatically clears cache and shows latest test coverage**
- Use this when you've just created/modified tests in other files

**Option 2: Automatic (Real-time)**
- Coverage indicators appear automatically as you code
- Green/Yellow/Red icons in the gutter
- Inline hints for parameters
- Auto-updates when you modify the source file

**Option 3: Refresh Coverage**
- Click the refresh button in the toolbar
- Or use the "Refresh Coverage" action
- Clears all cache and re-analyzes the entire project

### 🔄 Cache and Auto-Update Behavior

The plugin uses intelligent caching for performance:

✅ **Cache automatically invalidates when:**
- You modify the source file being analyzed
- You create, modify, or delete any test file
- You explicitly run "Analyze Test Coverage" on a file
- You use the "Refresh Coverage" action

📝 **Important Notes:**
- Tests can be in **any file or module** (not just same-named files)
- The plugin finds tests by **code references**, not file names
- Test files are detected by path (`/test/`, `/androidTest/`) or naming (`*Test.kt`)
- When you create a test in a different module, cache updates automatically

### Navigate to Tests

1. Click on any coverage indicator in the gutter
2. OR: Right-click → **"Go to Test"**
3. If multiple tests exist, choose which one to navigate to

### Configuration

**Settings/Preferences** → **Tools** → **Test Coverage Analyzer**

Options:
- ✅ Enable/disable analysis
- 🎨 Show/hide gutter icons
- 💡 Show/hide inline hints
- ⚠️ Show/hide warnings
- 🔍 Show only untested code
- 📊 Include snapshot tests
- 🎯 Class-level coverage

## 🎯 How It Works

### Test Detection System

The plugin uses **intelligent reference-based detection**, not file naming:

```
┌─────────────────────────────────────────────────────────────┐
│  Your Code (anywhere in project)                            │
├─────────────────────────────────────────────────────────────┤
│  @Composable                                                 │
│  fun MoneyAmount(amount: Double) { ... }                    │
└─────────────────────────────────────────────────────────────┘
                            ↓
                    Plugin searches for
                "Where is MoneyAmount used?"
                            ↓
        ┌───────────────────┴───────────────────┐
        ↓                                       ↓
┌───────────────────┐                 ┌────────────────────┐
│  Unit Test        │                 │  Snapshot Test     │
│  (any module)     │                 │  (any module)      │
├───────────────────┤                 ├────────────────────┤
│  @Test            │                 │  @Test             │
│  fun test() {     │                 │  fun snapshot() {  │
│    MoneyAmount(   │                 │    paparazzi.snap( │
│      100.0        │                 │      MoneyAmount(  │
│    )              │                 │        200.0       │
│  }                │                 │      )             │
│                   │                 │    )               │
└───────────────────┘                 └────────────────────┘
        ↓                                       ↓
        └───────────────────┬───────────────────┘
                            ↓
                    ✅ 2 tests found!
                    Plugin shows: 🟢 Green
```

### How the Plugin Analyzes:

1. **Find all test files** (based on path and naming)
   - `/test/`, `/androidTest/`, `/snapshots/`
   - Files ending in `Test.kt`, `Tests.kt`

2. **Search for references** using IntelliJ's PSI API
   - Finds ALL places where your function is called
   - Works across modules and packages

3. **Filter test references**
   - Only counts references inside `@Test` methods
   - Distinguishes unit tests vs snapshot tests

4. **Analyze parameter coverage**
   - Examines which parameters are tested
   - Detects multiple test scenarios

5. **Cache results** for performance
   - Auto-invalidates when tests change
   - Manual refresh available

6. **Display indicators** in real-time
   - Gutter icons (🟢🟡🔴)
   - Inline hints for parameters

### What Gets Analyzed

- ✅ Functions and their parameters
- ✅ Classes and their test classes
- ✅ Unit tests (@Test annotations)
- ✅ Snapshot tests (Paparazzi, Screenshot)
- ✅ Parameterized tests (multiple scenarios)

### Coverage Determination

| Status | Criteria | Examples |
|--------|----------|----------|
| 🟢 **FULL** | • 2+ tests for function<br>• All parameters tested<br>• Boolean params with 2+ tests<br>• 3+ tests for params with defaults | `fun toggle(enabled: Boolean)`<br>+ 2 tests (true/false) = 🟢 |
| 🟡 **PARTIAL** | • Only 1 test<br>• Some parameters untested<br>• Incomplete scenarios | `fun process(data: String)`<br>+ 1 test = 🟡 |
| 🔴 **NONE** | • No tests found | `fun unused()` = 🔴 |

**Quick Examples:**

```kotlin
// 🟢 GREEN Example
@Composable
fun NoCoverageComposable2(enabled: Boolean = true) { }

// Tests:
NoCoverageComposable2()              // default
NoCoverageComposable2(enabled = true)   // explicit true
NoCoverageComposable2(enabled = false)  // explicit false
// Result: 🟢 3 tests covering default + true + false

// 🟡 YELLOW Example
@Composable
fun MyButton(text: String, onClick: () -> Unit) { }

// Test:
@Test fun test() { MyButton("Click", {}) }
// Result: 🟡 Only 1 test

// 🔴 RED Example
@Composable
fun UntestedWidget() { }
// No tests
// Result: 🔴 No coverage
```

> 📖 **See [CRITERIO_COLORES.md](CRITERIO_COLORES.md)** for detailed explanation with more examples and edge cases.

## 🛠️ Development

### Building from Source

```bash
git clone https://github.com/yourusername/test-coverage-analyzer-plugin.git
cd test-coverage-analyzer-plugin
./gradlew buildPlugin
```

The plugin will be built to `build/distributions/`.

### Running in Development

```bash
./gradlew runIde
```

This launches a new IDE instance with the plugin installed.

### Testing

```bash
./gradlew test
```

## 📝 Examples

### Example 1: Well-Tested Function

```kotlin
// ViewModel function
fun validateUser(userId: String, email: String): ValidationResult {
    // ... implementation
}
```

**Tests:**
```kotlin
@Test
fun `validate user with valid id and email`() { ... }

@Test
fun `validate user with null id returns error`() { ... }

@Test
fun `validate user with invalid email returns error`() { ... }
```

**Result:** 🟢 Green indicator - fully tested!

### Example 2: Partially Tested Function

```kotlin
fun processOrder(orderId: String, amount: Double, couponCode: String?) {
    // ... implementation
}
```

**Tests:**
```kotlin
@Test
fun `process order with valid data`() { ... }
```

**Result:** 🟡 Yellow indicator - only one scenario tested, missing edge cases for `couponCode`

### Example 3: Untested Function

```kotlin
fun calculateDiscount(price: Double, percentage: Int): Double {
    return price * (percentage / 100.0)
}
```

**Tests:** None

**Result:** 🔴 Red indicator - no tests found!

## 🤝 Contributing

Contributions are welcome! Please:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

Inspired by:
- [Compose Stability Analyzer](https://github.com/skydoves/compose-stability-analyzer) by @skydoves
- IntelliJ Platform SDK
- The Android development community

## 📞 Support

- 🐛 [Report bugs](https://github.com/yourusername/test-coverage-analyzer-plugin/issues)
- 💡 [Request features](https://github.com/yourusername/test-coverage-analyzer-plugin/issues)
- 📧 Email: your-email@example.com

---

Made with ❤️ for the Android community

