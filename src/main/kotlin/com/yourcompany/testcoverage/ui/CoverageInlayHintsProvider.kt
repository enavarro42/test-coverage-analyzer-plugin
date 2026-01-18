package com.yourcompany.testcoverage.ui

import com.intellij.codeInsight.hints.*
import com.intellij.codeInsight.hints.presentation.InlayPresentation
import com.intellij.codeInsight.hints.presentation.PresentationFactory
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.util.ui.ColorIcon
import com.intellij.util.ui.JBUI
import com.yourcompany.testcoverage.analyzer.TestCoverageAnalyzer
import com.yourcompany.testcoverage.model.CoverageStatus
import com.yourcompany.testcoverage.settings.CoverageSettingsState
import org.jetbrains.kotlin.psi.KtNamedFunction
import java.awt.Color
import javax.swing.JComponent
import javax.swing.JPanel

/**
 * Provides inline hints showing coverage status for parameters.
 */
@Suppress("UnstableApiUsage")
class CoverageInlayHintsProvider : InlayHintsProvider<CoverageInlayHintsProvider.Settings> {
    
    override val key: SettingsKey<Settings> = SettingsKey("testcoverage.inlay.hints")
    
    override val name: String = "Test Coverage Hints"
    
    override val previewText: String = """
        fun processUser(
            userId: String,
            name: String,
            email: String?
        ) {
            // ...
        }
    """.trimIndent()
    
    override fun createSettings(): Settings = Settings()
    
    override fun createConfigurable(settings: Settings): ImmediateConfigurable {
        return object : ImmediateConfigurable {
            override fun createComponent(listener: ChangeListener): JComponent {
                return JPanel()
            }
        }
    }
    
    override fun getCollectorFor(
        file: PsiFile,
        editor: Editor,
        settings: Settings,
        sink: InlayHintsSink
    ): InlayHintsCollector {
        return object : FactoryInlayHintsCollector(editor) {
            private val globalSettings = CoverageSettingsState.getInstance()
            
            override fun collect(element: PsiElement, editor: Editor, sink: InlayHintsSink): Boolean {
                if (!globalSettings.isEnabled || !globalSettings.showInlineHints) {
                    return true
                }
                
                if (element !is KtNamedFunction) return true
                
                // Skip test functions
                if (isTestFunction(element)) return true
                
                val project = element.project
                val analyzer = TestCoverageAnalyzer.getInstance(project)
                
                val coverage = try {
                    analyzer.analyzeFunctionCoverage(element)
                } catch (e: Exception) {
                    return true
                }
                
                // Add hints for each parameter
                element.valueParameters.forEach { param ->
                    val paramCoverage = coverage.parameterCoverage[param.name]
                    if (paramCoverage != null) {
                        // Skip stable parameters if setting is enabled
                        if (globalSettings.showOnlyUntestedHints && 
                            paramCoverage.status == CoverageStatus.FULL) {
                            return@forEach
                        }
                        
                        val hint = createHint(factory, paramCoverage)
                        param.typeReference?.let { typeRef ->
                            sink.addInlineElement(
                                offset = typeRef.textRange.endOffset,
                                relatesToPrecedingText = true,
                                presentation = hint,
                                placeAtTheEndOfLine = false
                            )
                        }
                    }
                }
                
                return true
            }
            
            /**
             * Create inlay hint presentation for a parameter.
             */
            private fun createHint(
                factory: PresentationFactory,
                paramCoverage: com.yourcompany.testcoverage.model.ParameterCoverageInfo
            ): InlayPresentation {
                val (text, color) = when (paramCoverage.status) {
                    CoverageStatus.FULL -> "✓" to Color(0x4CAF50)  // Green
                    CoverageStatus.PARTIAL -> "⚠" to Color(0xFFA726)  // Orange
                    CoverageStatus.NONE -> "✗" to Color(0xF44336)  // Red
                }
                
                val icon = ColorIcon(JBUI.scale(13), color)
                val iconPresentation = factory.icon(icon)
                val textPresentation = factory.smallText(" $text")
                
                var presentation = factory.roundWithBackground(
                    factory.seq(iconPresentation, textPresentation)
                )
                
                val tooltipText = buildTooltip(paramCoverage)
                presentation = factory.withTooltip(tooltipText, presentation)
                
                return presentation
            }
            
            /**
             * Build tooltip for parameter hint.
             */
            private fun buildTooltip(
                paramCoverage: com.yourcompany.testcoverage.model.ParameterCoverageInfo
            ): String {
                return buildString {
                    val emoji = paramCoverage.status.getEmoji()
                    val label = paramCoverage.status.getLabel()
                    
                    append("$emoji $label\n")
                    append("Parameter: ${paramCoverage.name}\n")
                    append("Type: ${paramCoverage.type}\n\n")
                    
                    when (paramCoverage.status) {
                        CoverageStatus.FULL -> {
                            if (paramCoverage.testedScenarios.isNotEmpty()) {
                                append("Tested with ${paramCoverage.testedScenarios.size} scenarios:\n")
                                paramCoverage.testedScenarios.take(3).forEach { scenario ->
                                    append("  • $scenario\n")
                                }
                                if (paramCoverage.testedScenarios.size > 3) {
                                    append("  ... and ${paramCoverage.testedScenarios.size - 3} more")
                                }
                            } else {
                                append("Covered by ${paramCoverage.tests.size} test(s)")
                            }
                        }
                        
                        CoverageStatus.PARTIAL -> {
                            append("Some test coverage found.\n")
                            if (paramCoverage.testedScenarios.isNotEmpty()) {
                                append("Tested scenarios:\n")
                                paramCoverage.testedScenarios.forEach { scenario ->
                                    append("  • $scenario\n")
                                }
                            }
                            append("\nConsider adding more test cases.")
                        }
                        
                        CoverageStatus.NONE -> {
                            append("No tests found for this parameter.\n\n")
                            append("Add tests that verify:\n")
                            append("  • Null/empty values\n")
                            append("  • Edge cases\n")
                            append("  • Typical values")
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
    }
    
    data class Settings(
        var showOnlyUntested: Boolean = false
    )
}

