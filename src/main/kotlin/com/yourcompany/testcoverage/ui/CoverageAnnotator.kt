package com.yourcompany.testcoverage.ui

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.psi.PsiElement
import com.yourcompany.testcoverage.analyzer.TestCoverageAnalyzer
import com.yourcompany.testcoverage.model.CoverageStatus
import com.yourcompany.testcoverage.settings.CoverageSettingsState
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtParameter

/**
 * Annotates code elements with coverage information.
 * Shows warnings for untested code.
 */
class CoverageAnnotator : Annotator {
    
    private val settings: CoverageSettingsState
        get() = CoverageSettingsState.getInstance()
    
    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (!settings.isEnabled || !settings.showWarnings) {
            return
        }
        
        // Annotate parameters
        if (element is KtParameter) {
            annotateParameter(element, holder)
        }
    }
    
    /**
     * Annotate a parameter with coverage information.
     */
    private fun annotateParameter(parameter: KtParameter, holder: AnnotationHolder) {
        val function = parameter.ownerFunction as? KtNamedFunction ?: return
        
        // Skip test functions
        if (isTestFunction(function)) return
        
        val project = parameter.project
        val analyzer = TestCoverageAnalyzer.getInstance(project)
        
        val parameterCoverage = try {
            analyzer.analyzeParameterCoverage(parameter, function)
        } catch (e: Exception) {
            return
        }
        
        when (parameterCoverage.status) {
            CoverageStatus.NONE -> {
                parameter.nameIdentifier?.let { nameElement ->
                    holder.newAnnotation(
                        HighlightSeverity.WARNING,
                        "Parameter '${parameterCoverage.name}' is not covered by any tests"
                    )
                        .range(nameElement)
                        .tooltip(buildUntestedParameterTooltip(parameterCoverage))
                        .create()
                }
            }
            
            CoverageStatus.PARTIAL -> {
                parameter.nameIdentifier?.let { nameElement ->
                    holder.newAnnotation(
                        HighlightSeverity.WEAK_WARNING,
                        "Parameter '${parameterCoverage.name}' is partially tested"
                    )
                        .range(nameElement)
                        .tooltip(buildPartialParameterTooltip(parameterCoverage))
                        .create()
                }
            }
            
            CoverageStatus.FULL -> {
                // Optionally show success annotation
                if (settings.showSuccessAnnotations) {
                    parameter.nameIdentifier?.let { nameElement ->
                        holder.newAnnotation(
                            HighlightSeverity.INFORMATION,
                            "Parameter '${parameterCoverage.name}' is fully tested"
                        )
                            .range(nameElement)
                            .tooltip(buildTestedParameterTooltip(parameterCoverage))
                            .create()
                    }
                }
            }
        }
    }
    
    /**
     * Build tooltip for untested parameter.
     */
    private fun buildUntestedParameterTooltip(
        paramCoverage: com.yourcompany.testcoverage.model.ParameterCoverageInfo
    ): String {
        return buildString {
            append("🔴 Parameter Not Tested\n\n")
            append("Parameter: ${paramCoverage.name}\n")
            append("Type: ${paramCoverage.type}\n\n")
            append("No tests found that verify this parameter with different values.\n\n")
            append("Consider adding tests that:\n")
            append("• Test with null values (if nullable)\n")
            append("• Test with empty values\n")
            append("• Test with edge cases\n")
            append("• Test with typical values")
        }
    }
    
    /**
     * Build tooltip for partially tested parameter.
     */
    private fun buildPartialParameterTooltip(
        paramCoverage: com.yourcompany.testcoverage.model.ParameterCoverageInfo
    ): String {
        return buildString {
            append("🟡 Parameter Partially Tested\n\n")
            append("Parameter: ${paramCoverage.name}\n")
            append("Type: ${paramCoverage.type}\n\n")
            
            if (paramCoverage.testedScenarios.isNotEmpty()) {
                append("Tested scenarios:\n")
                paramCoverage.testedScenarios.forEach { scenario ->
                    append("  ✓ $scenario\n")
                }
                append("\n")
            }
            
            append("Consider adding more test cases to improve coverage.")
        }
    }
    
    /**
     * Build tooltip for fully tested parameter.
     */
    private fun buildTestedParameterTooltip(
        paramCoverage: com.yourcompany.testcoverage.model.ParameterCoverageInfo
    ): String {
        return buildString {
            append("🟢 Parameter Fully Tested\n\n")
            append("Parameter: ${paramCoverage.name}\n")
            append("Type: ${paramCoverage.type}\n\n")
            
            if (paramCoverage.testedScenarios.isNotEmpty()) {
                append("Tested scenarios (${paramCoverage.testedScenarios.size}):\n")
                paramCoverage.testedScenarios.take(5).forEach { scenario ->
                    append("  ✓ $scenario\n")
                }
                if (paramCoverage.testedScenarios.size > 5) {
                    append("  ... and ${paramCoverage.testedScenarios.size - 5} more\n")
                }
            }
        }
    }
    
    /**
     * Check if function is a test.
     */
    private fun isTestFunction(function: KtNamedFunction): Boolean {
        return function.annotationEntries.any { 
            val name = it.shortName?.asString()
            name == "Test" || name == "ParameterizedTest"
        }
    }
}

