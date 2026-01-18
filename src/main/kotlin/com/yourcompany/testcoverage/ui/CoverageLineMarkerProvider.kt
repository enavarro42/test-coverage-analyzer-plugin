package com.yourcompany.testcoverage.ui

import com.intellij.codeInsight.daemon.LineMarkerInfo
import com.intellij.codeInsight.daemon.LineMarkerProvider
import com.intellij.openapi.editor.markup.GutterIconRenderer
import com.intellij.pom.Navigatable
import com.intellij.psi.PsiElement
import com.intellij.util.ui.ColorIcon
import com.intellij.util.ui.JBUI
import com.yourcompany.testcoverage.analyzer.TestCoverageAnalyzer
import com.yourcompany.testcoverage.model.CoverageStatus
import com.yourcompany.testcoverage.settings.CoverageSettingsState
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtNamedFunction
import java.awt.Color
import javax.swing.Icon

/**
 * Provides gutter icons showing test coverage status.
 * 
 * Colors:
 * - 🟢 Green: Fully tested (all parameters/scenarios covered)
 * - 🟡 Yellow: Partially tested (some coverage but incomplete)
 * - 🔴 Red: Not tested (no tests found)
 */
class CoverageLineMarkerProvider : LineMarkerProvider {
    
    private val settings: CoverageSettingsState
        get() = CoverageSettingsState.getInstance()
    
    override fun getLineMarkerInfo(element: PsiElement): LineMarkerInfo<*>? {
        if (!settings.isEnabled || !settings.showGutterIcons) {
            return null
        }
        
        // Handle functions
        if (element.parent is KtNamedFunction) {
            val function = element.parent as KtNamedFunction
            
            if (element != function.nameIdentifier) return null
            
            // Skip test functions themselves
            if (isTestFunction(function)) return null
            
            return createFunctionMarker(element, function)
        }
        
        // Handle classes
        if (element.parent is KtClass) {
            val ktClass = element.parent as KtClass
            
            if (element != ktClass.nameIdentifier) return null
            
            // Skip test classes
            if (isTestClass(ktClass)) return null
            
            // Only show for classes if setting is enabled
            if (!settings.showClassCoverage) return null
            
            return createClassMarker(element, ktClass)
        }
        
        return null
    }
    
    /**
     * Create a line marker for a function.
     */
    private fun createFunctionMarker(
        element: PsiElement,
        function: KtNamedFunction
    ): LineMarkerInfo<*>? {
        val project = element.project
        val analyzer = TestCoverageAnalyzer.getInstance(project)
        
        val coverage = try {
            analyzer.analyzeFunctionCoverage(function)
        } catch (e: Exception) {
            return null
        }
        
        // Skip if only showing untested and this has tests
        if (settings.showOnlyUntested && coverage.hasTests()) {
            return null
        }
        
        val icon = getIcon(coverage.status)
        val tooltip = buildFunctionTooltip(function.name ?: "unknown", coverage)
        
        return LineMarkerInfo(
            element,
            element.textRange,
            icon,
            { tooltip },
            { mouseEvent, psiElement ->
                // Click handler - navigate to test
                navigateToTest(coverage)
            },
            GutterIconRenderer.Alignment.LEFT
        ) { tooltip }
    }
    
    /**
     * Create a line marker for a class.
     */
    private fun createClassMarker(
        element: PsiElement,
        ktClass: KtClass
    ): LineMarkerInfo<*>? {
        val project = element.project
        val analyzer = TestCoverageAnalyzer.getInstance(project)
        
        val coverage = try {
            analyzer.analyzeClassCoverage(ktClass)
        } catch (e: Exception) {
            return null
        }
        
        if (settings.showOnlyUntested && coverage.hasTests()) {
            return null
        }
        
        val icon = getIcon(coverage.status)
        val tooltip = buildClassTooltip(ktClass.name ?: "unknown", coverage)
        
        return LineMarkerInfo(
            element,
            element.textRange,
            icon,
            { tooltip },
            { mouseEvent, psiElement ->
                navigateToTest(coverage)
            },
            GutterIconRenderer.Alignment.LEFT
        ) { tooltip }
    }
    
    /**
     * Get icon for coverage status.
     */
    private fun getIcon(status: CoverageStatus): Icon {
        val color = Color(status.getColorRGB())
        return ColorIcon(JBUI.scale(12), color)
    }
    
    /**
     * Build tooltip for function coverage.
     */
    private fun buildFunctionTooltip(
        functionName: String,
        coverage: com.yourcompany.testcoverage.model.CoverageInfo
    ): String {
        return buildString {
            append("${coverage.status.getEmoji()} Function: $functionName\n")
            append("Status: ${coverage.status.getLabel()}\n")
            
            if (coverage.tests.isNotEmpty()) {
                append("\n")
                append("Tests: ${coverage.tests.size}\n")
                
                val unitTests = coverage.tests.count { 
                    it.testType == com.yourcompany.testcoverage.model.TestType.UNIT_TEST 
                }
                val snapshotTests = coverage.tests.count { 
                    it.testType == com.yourcompany.testcoverage.model.TestType.SNAPSHOT_TEST 
                }
                
                if (unitTests > 0) append("  • Unit tests: $unitTests\n")
                if (snapshotTests > 0) append("  • Snapshot tests: $snapshotTests\n")
                
                append("\n")
                append("Click to navigate to tests\n")
                append("\nTests:\n")
                coverage.tests.take(3).forEach { test ->
                    append("  • ${test.testName}\n")
                }
                if (coverage.tests.size > 3) {
                    append("  ... and ${coverage.tests.size - 3} more\n")
                }
            } else {
                append("\n❌ No tests found for this function\n")
                append("\nConsider adding unit tests to improve coverage")
            }
            
            if (coverage.parameterCoverage.isNotEmpty()) {
                append("\n")
                append("Parameter Coverage:\n")
                
                val fullyCovered = coverage.parameterCoverage.values.count { 
                    it.status == CoverageStatus.FULL 
                }
                val total = coverage.parameterCoverage.size
                
                append("  $fullyCovered/$total parameters fully covered\n")
                
                coverage.parameterCoverage.forEach { (name, paramCoverage) ->
                    val emoji = paramCoverage.status.getEmoji()
                    append("  $emoji $name")
                    if (paramCoverage.testedScenarios.isNotEmpty()) {
                        append(" (${paramCoverage.testedScenarios.size} scenarios)")
                    }
                    append("\n")
                }
            }
            
            if (coverage.coveragePercentage > 0) {
                val percentage = (coverage.coveragePercentage * 100).toInt()
                append("\nOverall Coverage: $percentage%")
            }
        }
    }
    
    /**
     * Build tooltip for class coverage.
     */
    private fun buildClassTooltip(
        className: String,
        coverage: com.yourcompany.testcoverage.model.CoverageInfo
    ): String {
        return buildString {
            append("${coverage.status.getEmoji()} Class: $className\n")
            append("Status: ${coverage.status.getLabel()}\n")
            
            if (coverage.tests.isNotEmpty()) {
                append("\n")
                append("Test methods: ${coverage.tests.size}\n")
                append("\nClick to navigate to test class")
            } else {
                append("\n❌ No test class found\n")
                append("\nConsider creating a ${className}Test class")
            }
        }
    }
    
    /**
     * Navigate to the first test.
     */
    private fun navigateToTest(coverage: com.yourcompany.testcoverage.model.CoverageInfo) {
        val firstTest = coverage.tests.firstOrNull() ?: return
        val testElement = firstTest.psiElement ?: return
        
        (testElement as? Navigatable)?.navigate(true)
    }
    
    /**
     * Check if element is a test function.
     */
    private fun isTestFunction(function: KtNamedFunction): Boolean {
        return function.annotationEntries.any { 
            val name = it.shortName?.asString()
            name == "Test" || name == "ParameterizedTest"
        }
    }
    
    /**
     * Check if element is a test class.
     */
    private fun isTestClass(ktClass: KtClass): Boolean {
        val name = ktClass.name ?: return false
        return name.endsWith("Test") || name.endsWith("Tests") || name.startsWith("Test")
    }
}

