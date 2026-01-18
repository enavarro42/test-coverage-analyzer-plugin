# Arquitectura del Plugin - Test Coverage Analyzer

## 🏗️ Diagrama de Arquitectura

```
┌─────────────────────────────────────────────────────────────────┐
│                         USER INTERFACE                          │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────────┐  ┌─────────────────┐  ┌────────────────┐ │
│  │  Gutter Icons   │  │  Inline Hints   │  │   Warnings     │ │
│  │   (🟢🟡🔴)      │  │   (✓⚠✗)        │  │  (Annotator)   │ │
│  │ LineMarker      │  │ InlayProvider   │  │                │ │
│  │ Provider        │  │                 │  │                │ │
│  └────────┬────────┘  └────────┬────────┘  └───────┬────────┘ │
│           │                    │                    │          │
│           └────────────────────┴────────────────────┘          │
│                              │                                 │
└──────────────────────────────┼─────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                      ACTIONS & COMMANDS                         │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────────┐  ┌──────────────┐  ┌───────────────────┐    │
│  │   Analyze    │  │   Refresh    │  │   Navigate to     │    │
│  │   Coverage   │  │   Coverage   │  │      Test         │    │
│  └──────┬───────┘  └──────┬───────┘  └───────┬───────────┘    │
│         │                 │                   │                │
│         └─────────────────┴───────────────────┘                │
│                           │                                    │
└───────────────────────────┼────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                     CORE ANALYZER LAYER                         │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│              ┌─────────────────────────────┐                   │
│              │  TestCoverageAnalyzer       │                   │
│              │  (Coordinator Principal)    │                   │
│              └────────────┬────────────────┘                   │
│                           │                                    │
│         ┌─────────────────┼─────────────────┐                 │
│         │                 │                 │                 │
│         ▼                 ▼                 ▼                 │
│  ┌─────────────┐  ┌─────────────┐  ┌──────────────┐         │
│  │ TestFinder  │  │  Snapshot   │  │   Coverage   │         │
│  │             │  │ TestFinder  │  │    Cache     │         │
│  │ • Unit      │  │             │  │              │         │
│  │   Tests     │  │ • Paparazzi │  │ • Results    │         │
│  │ • Param     │  │ • Screenshot│  │ • Perf       │         │
│  └─────────────┘  └─────────────┘  └──────────────┘         │
│                                                                 │
└───────────────────────────┬─────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                       DATA MODELS                               │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────────┐  ┌──────────────┐  ┌───────────────────┐    │
│  │ CoverageInfo │  │CoverageStatus│  │  TestReference    │    │
│  │              │  │              │  │                   │    │
│  │ • Element    │  │ • FULL   🟢  │  │ • Test Name       │    │
│  │ • Status     │  │ • PARTIAL🟡  │  │ • Test Type       │    │
│  │ • Tests      │  │ • NONE   🔴  │  │ • PSI Element     │    │
│  │ • Params     │  │              │  │ • Line Number     │    │
│  └──────────────┘  └──────────────┘  └───────────────────┘    │
│                                                                 │
└───────────────────────────┬─────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                   INTELLIJ PLATFORM SDK                         │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────────┐   │
│  │   PSI    │  │ Search   │  │ Project  │  │  Settings    │   │
│  │ (Kotlin) │  │  API     │  │ Services │  │   State      │   │
│  └──────────┘  └──────────┘  └──────────┘  └──────────────┘   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Flujo de Análisis

```
┌────────────────┐
│ Usuario abre   │
│ archivo Kotlin │
└───────┬────────┘
        │
        ▼
┌────────────────────────────┐
│ CoverageLineMarkerProvider │
│ detecta funciones          │
└───────┬────────────────────┘
        │
        ▼
┌─────────────────────┐      ┌─────────────────┐
│ Busca en caché      │──No──│ TestCoverage    │
│ CoverageCache       │      │ Analyzer        │
└─────┬───────────────┘      └────────┬────────┘
      │                               │
      │ Sí (cache hit)               │
      │                               ▼
      │                      ┌─────────────────┐
      │                      │ TestFinder      │
      │                      │ busca tests     │
      │                      └────────┬────────┘
      │                               │
      │                               ▼
      │                      ┌─────────────────┐
      │                      │ SnapshotTest    │
      │                      │ Finder busca    │
      │                      │ snapshots       │
      │                      └────────┬────────┘
      │                               │
      │                               ▼
      │                      ┌─────────────────┐
      │                      │ Analiza params  │
      │                      │ y escenarios    │
      │                      └────────┬────────┘
      │                               │
      │                               ▼
      │                      ┌─────────────────┐
      │                      │ Guarda en caché │
      │                      └────────┬────────┘
      │                               │
      └───────────────────────────────┘
                                      │
                                      ▼
                            ┌──────────────────┐
                            │ Determina status │
                            │  🟢🟡🔴          │
                            └─────────┬────────┘
                                      │
                                      ▼
                            ┌──────────────────┐
                            │ Muestra icono    │
                            │ en el gutter     │
                            └──────────────────┘
```

---

## 📊 Detección de Tests

```
┌────────────────────────────────────────────────────────────┐
│                    CÓDIGO FUENTE                           │
└────────────────┬───────────────────────────────────────────┘
                 │
                 ▼
        ┌─────────────────┐
        │ TestFinder      │
        │ busca refs      │
        └────────┬────────┘
                 │
        ┌────────┴────────┐
        │                 │
        ▼                 ▼
┌──────────────┐  ┌──────────────┐
│ Busca @Test  │  │ Busca refs   │
│ annotations  │  │ en archivos  │
│              │  │ de test      │
└──────┬───────┘  └──────┬───────┘
       │                 │
       │                 ▼
       │        ┌──────────────────┐
       │        │ ReferencesSearch │
       │        │ (IntelliJ API)   │
       │        └──────┬───────────┘
       │               │
       └───────────────┴────────────┐
                                    │
                                    ▼
                          ┌───────────────────┐
                          │ TestReference     │
                          │ creado con:       │
                          │ • Nombre test     │
                          │ • Clase test      │
                          │ • Tipo (Unit/SS)  │
                          │ • PSI element     │
                          └───────────────────┘
```

---

## 🎨 Sistema de Colores

```
Análisis de Coverage
         │
         ▼
┌─────────────────────┐
│ ¿Tiene tests?       │
└─────┬───────────────┘
      │
      ├─ NO ──────────────────────→ 🔴 RED (NONE)
      │
      └─ SÍ
         │
         ▼
┌─────────────────────────────┐
│ ¿Todos los parámetros       │
│ con múltiples escenarios?   │
└─────┬───────────────────────┘
      │
      ├─ SÍ ──────────────────→ 🟢 GREEN (FULL)
      │
      └─ NO
         │
         ▼
         🟡 YELLOW (PARTIAL)
```

---

## 🎯 Análisis de Parámetros

```
Function: processUser(userId: String, status: Status, email: String?)
                              │              │                │
                              ▼              ▼                ▼
                       ┌──────────┐  ┌──────────┐  ┌──────────┐
                       │ Analizar │  │ Analizar │  │ Analizar │
                       │ userId   │  │ status   │  │ email    │
                       └────┬─────┘  └────┬─────┘  └────┬─────┘
                            │             │             │
                            ▼             ▼             ▼
                       ┌──────────┐  ┌──────────┐  ┌──────────┐
                       │ ¿Tests   │  │ ¿Tests   │  │ ¿Tests   │
                       │ con null?│  │ todos    │  │ con null?│
                       │ empty?   │  │ estados? │  │ válido?  │
                       │ válido?  │  │          │  │          │
                       └────┬─────┘  └────┬─────┘  └────┬─────┘
                            │             │             │
                    ┌───────┼───────┐     │      ┌──────┼──────┐
                    │       │       │     │      │      │      │
                    SÍ      NO      PARTIAL     SÍ     NO    PARTIAL
                    │       │       │     │      │      │      │
                    ▼       ▼       ▼     ▼      ▼      ▼      ▼
                   🟢      🔴      🟡    🟢     🔴     🟡
```

---

## 🔧 Extensibilidad

### Para agregar nuevo tipo de test:

```
1. Edita TestFinder.kt
   └─ Agrega detección del nuevo framework

2. Opcional: Crea nuevo *TestFinder.kt
   └─ Para lógica compleja específica

3. Actualiza TestType enum
   └─ Agrega nuevo tipo (ej: ESPRESSO_TEST)

4. Actualiza UI
   └─ Iconos/colores específicos si necesitas
```

### Para agregar nuevo lenguaje (ej: Java):

```
1. plugin.xml
   └─ Agrega LineMarkerProvider para "JAVA"

2. TestFinder.kt
   └─ Agrega casos for PsiMethod (Java)

3. Todos los componentes ya soportan
   PsiMethod y PsiClass (Java PSI)
```

---

## 🚀 Optimizaciones de Performance

```
┌─────────────────────┐
│ Solicitud Análisis  │
└──────────┬──────────┘
           │
           ▼
    ┌─────────────┐     ┌──────────────┐
    │ Cache?      │─SÍ─→│ Retornar     │
    │ válido?     │     │ inmediato    │
    └──────┬──────┘     └──────────────┘
           │ NO
           ▼
    ┌─────────────────┐
    │ Análisis        │
    │ (puede tardar)  │
    └──────┬──────────┘
           │
           ▼
    ┌─────────────────┐
    │ Guardar cache   │
    │ + timestamp     │
    └─────────────────┘

Cache invalida cuando:
• Archivo modificado
• Tests modificados
• Usuario hace Refresh
```

---

## 📁 Mapeo de Responsabilidades

```
Archivo                          │ Responsabilidad
─────────────────────────────────┼─────────────────────────────────
CoverageLineMarkerProvider.kt   │ Iconos 🟢🟡🔴 en gutter
CoverageInlayHintsProvider.kt   │ Hints ✓⚠✗ junto a parámetros
CoverageAnnotator.kt             │ Warnings amarillos en código
─────────────────────────────────┼─────────────────────────────────
TestCoverageAnalyzer.kt          │ Coordinador: delega análisis
TestFinder.kt                    │ Busca tests unitarios (@Test)
SnapshotTestFinder.kt            │ Busca tests de snapshot
CoverageCache.kt                 │ Cache de resultados
─────────────────────────────────┼─────────────────────────────────
CoverageInfo.kt                  │ Modelo: info de un elemento
CoverageStatus.kt                │ Enum: FULL/PARTIAL/NONE
TestReference.kt                 │ Modelo: referencia a test
─────────────────────────────────┼─────────────────────────────────
AnalyzeCoverageAction.kt         │ Acción: "Analyze Coverage"
RefreshCoverageAction.kt         │ Acción: "Refresh"
NavigateToTestAction.kt          │ Acción: "Go to Test"
─────────────────────────────────┼─────────────────────────────────
CoverageSettingsState.kt         │ Estado persistente settings
CoverageSettingsConfigurable.kt  │ UI del panel de settings
─────────────────────────────────┼─────────────────────────────────
plugin.xml                       │ Configuración: extensions/actions
```

---

## 🎓 Conceptos Clave de IntelliJ Platform

### PSI (Program Structure Interface)
```
PsiFile → PsiClass → PsiMethod → PsiParameter
           │
           └─ KtFile → KtClass → KtNamedFunction → KtParameter
```

### Extensions Points
```
LineMarkerProvider   → Gutter icons
Annotator           → Code highlighting/warnings
InlayHintsProvider  → Inline hints
Configurable        → Settings UI
ProjectService      → Singleton services
AnAction            → Menu actions
```

### Navegación
```
PsiElement.navigate(true)  → Abre archivo y posiciona cursor
PsiElement.getProject()    → Obtiene proyecto actual
PsiDocumentManager         → PSI ↔ Document
```

---

Esta arquitectura está diseñada para ser:
- ✅ **Modular**: Cada componente tiene una responsabilidad clara
- ✅ **Extensible**: Fácil agregar nuevos tipos de tests
- ✅ **Performante**: Sistema de caché eficiente
- ✅ **Mantenible**: Código bien organizado y documentado

