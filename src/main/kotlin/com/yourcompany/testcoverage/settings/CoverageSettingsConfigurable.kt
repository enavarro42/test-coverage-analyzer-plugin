package com.yourcompany.testcoverage.settings

import com.intellij.openapi.options.Configurable
import javax.swing.*

/**
 * Settings UI for Test Coverage Analyzer.
 */
class CoverageSettingsConfigurable : Configurable {
    
    private var panel: JPanel? = null
    private var enabledCheckbox: JCheckBox? = null
    private var showGutterIconsCheckbox: JCheckBox? = null
    private var showInlineHintsCheckbox: JCheckBox? = null
    private var showWarningsCheckbox: JCheckBox? = null
    private var showOnlyUntestedCheckbox: JCheckBox? = null
    private var showOnlyUntestedHintsCheckbox: JCheckBox? = null
    private var showClassCoverageCheckbox: JCheckBox? = null
    private var showSuccessAnnotationsCheckbox: JCheckBox? = null
    private var includeSnapshotTestsCheckbox: JCheckBox? = null
    
    private val settings = CoverageSettingsState.getInstance()
    
    override fun getDisplayName(): String = "Test Coverage Analyzer"
    
    override fun createComponent(): JComponent {
        panel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            
            add(JLabel("<html><h2>Test Coverage Analyzer Settings</h2></html>"))
            add(Box.createVerticalStrut(10))
            
            enabledCheckbox = JCheckBox("Enable Test Coverage Analysis").apply {
                isSelected = settings.isEnabled
                addActionListener { updateChildCheckboxes() }
            }
            add(enabledCheckbox)
            add(Box.createVerticalStrut(15))
            
            add(JLabel("<html><b>Visual Indicators:</b></html>"))
            add(Box.createVerticalStrut(5))
            
            showGutterIconsCheckbox = JCheckBox("Show gutter icons (colored dots in margin)").apply {
                isSelected = settings.showGutterIcons
            }
            add(showGutterIconsCheckbox)
            
            showInlineHintsCheckbox = JCheckBox("Show inline hints for parameters").apply {
                isSelected = settings.showInlineHints
            }
            add(showInlineHintsCheckbox)
            
            showWarningsCheckbox = JCheckBox("Show warnings for untested code").apply {
                isSelected = settings.showWarnings
            }
            add(showWarningsCheckbox)
            
            add(Box.createVerticalStrut(15))
            add(JLabel("<html><b>Display Options:</b></html>"))
            add(Box.createVerticalStrut(5))
            
            showOnlyUntestedCheckbox = JCheckBox(
                "Show gutter icons only for untested functions"
            ).apply {
                isSelected = settings.showOnlyUntested
            }
            add(showOnlyUntestedCheckbox)
            
            showOnlyUntestedHintsCheckbox = JCheckBox(
                "Show hints only for untested parameters"
            ).apply {
                isSelected = settings.showOnlyUntestedHints
            }
            add(showOnlyUntestedHintsCheckbox)
            
            showClassCoverageCheckbox = JCheckBox("Show coverage for classes").apply {
                isSelected = settings.showClassCoverage
            }
            add(showClassCoverageCheckbox)
            
            showSuccessAnnotationsCheckbox = JCheckBox(
                "Show success annotations for fully tested code"
            ).apply {
                isSelected = settings.showSuccessAnnotations
            }
            add(showSuccessAnnotationsCheckbox)
            
            add(Box.createVerticalStrut(15))
            add(JLabel("<html><b>Test Types:</b></html>"))
            add(Box.createVerticalStrut(5))
            
            includeSnapshotTestsCheckbox = JCheckBox(
                "Include snapshot tests (Paparazzi, Screenshot tests)"
            ).apply {
                isSelected = settings.includeSnapshotTests
            }
            add(includeSnapshotTestsCheckbox)
            
            add(Box.createVerticalStrut(20))
            add(JLabel("<html><i>Colors:</i></html>"))
            add(JLabel("<html>&nbsp;&nbsp;🟢 <b>Green:</b> Fully tested (all scenarios covered)</html>"))
            add(JLabel("<html>&nbsp;&nbsp;🟡 <b>Yellow:</b> Partially tested (some coverage)</html>"))
            add(JLabel("<html>&nbsp;&nbsp;🔴 <b>Red:</b> Not tested (no tests found)</html>"))
            
            add(Box.createVerticalGlue())
        }
        
        updateChildCheckboxes()
        return panel!!
    }
    
    override fun isModified(): Boolean {
        return enabledCheckbox?.isSelected != settings.isEnabled ||
                showGutterIconsCheckbox?.isSelected != settings.showGutterIcons ||
                showInlineHintsCheckbox?.isSelected != settings.showInlineHints ||
                showWarningsCheckbox?.isSelected != settings.showWarnings ||
                showOnlyUntestedCheckbox?.isSelected != settings.showOnlyUntested ||
                showOnlyUntestedHintsCheckbox?.isSelected != settings.showOnlyUntestedHints ||
                showClassCoverageCheckbox?.isSelected != settings.showClassCoverage ||
                showSuccessAnnotationsCheckbox?.isSelected != settings.showSuccessAnnotations ||
                includeSnapshotTestsCheckbox?.isSelected != settings.includeSnapshotTests
    }
    
    override fun apply() {
        settings.isEnabled = enabledCheckbox?.isSelected ?: true
        settings.showGutterIcons = showGutterIconsCheckbox?.isSelected ?: true
        settings.showInlineHints = showInlineHintsCheckbox?.isSelected ?: true
        settings.showWarnings = showWarningsCheckbox?.isSelected ?: true
        settings.showOnlyUntested = showOnlyUntestedCheckbox?.isSelected ?: false
        settings.showOnlyUntestedHints = showOnlyUntestedHintsCheckbox?.isSelected ?: false
        settings.showClassCoverage = showClassCoverageCheckbox?.isSelected ?: true
        settings.showSuccessAnnotations = showSuccessAnnotationsCheckbox?.isSelected ?: false
        settings.includeSnapshotTests = includeSnapshotTestsCheckbox?.isSelected ?: true
        
        // Trigger UI refresh
        com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
            com.intellij.codeInsight.daemon.DaemonCodeAnalyzer.getInstance(
                com.intellij.openapi.project.ProjectManager.getInstance().openProjects.firstOrNull()
            )?.restart()
        }
    }
    
    override fun reset() {
        enabledCheckbox?.isSelected = settings.isEnabled
        showGutterIconsCheckbox?.isSelected = settings.showGutterIcons
        showInlineHintsCheckbox?.isSelected = settings.showInlineHints
        showWarningsCheckbox?.isSelected = settings.showWarnings
        showOnlyUntestedCheckbox?.isSelected = settings.showOnlyUntested
        showOnlyUntestedHintsCheckbox?.isSelected = settings.showOnlyUntestedHints
        showClassCoverageCheckbox?.isSelected = settings.showClassCoverage
        showSuccessAnnotationsCheckbox?.isSelected = settings.showSuccessAnnotations
        includeSnapshotTestsCheckbox?.isSelected = settings.includeSnapshotTests
        
        updateChildCheckboxes()
    }
    
    override fun disposeUIResources() {
        panel = null
        enabledCheckbox = null
        showGutterIconsCheckbox = null
        showInlineHintsCheckbox = null
        showWarningsCheckbox = null
        showOnlyUntestedCheckbox = null
        showOnlyUntestedHintsCheckbox = null
        showClassCoverageCheckbox = null
        showSuccessAnnotationsCheckbox = null
        includeSnapshotTestsCheckbox = null
    }
    
    private fun updateChildCheckboxes() {
        val enabled = enabledCheckbox?.isSelected ?: true
        showGutterIconsCheckbox?.isEnabled = enabled
        showInlineHintsCheckbox?.isEnabled = enabled
        showWarningsCheckbox?.isEnabled = enabled
        showOnlyUntestedCheckbox?.isEnabled = enabled
        showOnlyUntestedHintsCheckbox?.isEnabled = enabled
        showClassCoverageCheckbox?.isEnabled = enabled
        showSuccessAnnotationsCheckbox?.isEnabled = enabled
        includeSnapshotTestsCheckbox?.isEnabled = enabled
    }
}

