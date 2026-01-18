package com.yourcompany.testcoverage.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.ui.Messages
import com.yourcompany.testcoverage.analyzer.TestCoverageAnalyzer
import com.yourcompany.testcoverage.analyzer.CoverageCache
import com.yourcompany.testcoverage.model.CoverageStatus
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNamedFunction

/**
 * Action to analyze test coverage for the current file or element.
 */
class AnalyzeCoverageAction : AnAction() {
    
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val psiFile = e.getData(CommonDataKeys.PSI_FILE) ?: return
        val editor = e.getData(CommonDataKeys.EDITOR)
        
        if (psiFile !is KtFile) {
            Messages.showInfoMessage(
                project,
                "Test coverage analysis is currently only supported for Kotlin files.",
                "Coverage Analysis"
            )
            return
        }
        
        // IMPORTANT: Clear cache for this file to ensure fresh analysis
        // This is crucial when tests are created/modified in other files
        val filePath = psiFile.virtualFile?.path
        if (filePath != null) {
            CoverageCache.getInstance(project).clearFile(filePath)
        }
        
        val analyzer = TestCoverageAnalyzer.getInstance(project)
        
        // Find element at caret
        val caretModel = editor?.caretModel
        val offset = caretModel?.offset ?: 0
        val element = psiFile.findElementAt(offset)
        
        // Find containing function or class
        var current = element
        var targetElement: Any? = null
        
        while (current != null) {
            when (current) {
                is KtNamedFunction -> {
                    targetElement = current
                    break
                }
                is KtClass -> {
                    targetElement = current
                    break
                }
            }
            current = current.parent
        }
        
        // Analyze coverage
        val message = when (targetElement) {
            is KtNamedFunction -> {
                val coverage = analyzer.analyzeFunctionCoverage(targetElement)
                buildFunctionCoverageMessage(targetElement.name ?: "unknown", coverage)
            }
            is KtClass -> {
                val coverage = analyzer.analyzeClassCoverage(targetElement)
                buildClassCoverageMessage(targetElement.name ?: "unknown", coverage)
            }
            else -> {
                // Analyze entire file
                analyzeEntireFile(psiFile, analyzer)
            }
        }
        
        Messages.showMessageDialog(
            project,
            message,
            "Test Coverage Analysis",
            Messages.getInformationIcon()
        )
    }
    
    override fun update(e: AnActionEvent) {
        val psiFile = e.getData(CommonDataKeys.PSI_FILE)
        e.presentation.isEnabledAndVisible = psiFile is KtFile
    }
    
    private fun buildFunctionCoverageMessage(
        functionName: String,
        coverage: com.yourcompany.testcoverage.model.CoverageInfo
    ): String {
        return buildString {
            append("Function: $functionName\n")
            append("Status: ${coverage.status.getEmoji()} ${coverage.status.getLabel()}\n\n")
            
            if (coverage.tests.isNotEmpty()) {
                append("Tests Found: ${coverage.tests.size}\n")
                
                val unitTests = coverage.tests.count { 
                    it.testType == com.yourcompany.testcoverage.model.TestType.UNIT_TEST 
                }
                val snapshotTests = coverage.tests.count { 
                    it.testType == com.yourcompany.testcoverage.model.TestType.SNAPSHOT_TEST 
                }
                
                if (unitTests > 0) append("  • Unit tests: $unitTests\n")
                if (snapshotTests > 0) append("  • Snapshot tests: $snapshotTests\n")
                
                append("\nTests:\n")
                coverage.tests.take(10).forEach { test ->
                    append("  • ${test.testName}\n")
                }
                if (coverage.tests.size > 10) {
                    append("  ... and ${coverage.tests.size - 10} more\n")
                }
            } else {
                append("No tests found for this function.\n")
            }
            
            if (coverage.parameterCoverage.isNotEmpty()) {
                append("\nParameter Coverage:\n")
                coverage.parameterCoverage.forEach { (name, paramCoverage) ->
                    val emoji = paramCoverage.status.getEmoji()
                    append("  $emoji $name: ${paramCoverage.status.getLabel()}\n")
                }
                
                val percentage = (coverage.coveragePercentage * 100).toInt()
                append("\nOverall Coverage: $percentage%")
            }
        }
    }
    
    private fun buildClassCoverageMessage(
        className: String,
        coverage: com.yourcompany.testcoverage.model.CoverageInfo
    ): String {
        return buildString {
            append("Class: $className\n")
            append("Status: ${coverage.status.getEmoji()} ${coverage.status.getLabel()}\n\n")
            
            if (coverage.tests.isNotEmpty()) {
                append("Test Methods: ${coverage.tests.size}\n\n")
                coverage.tests.take(10).forEach { test ->
                    append("  • ${test.testName}\n")
                }
                if (coverage.tests.size > 10) {
                    append("  ... and ${coverage.tests.size - 10} more")
                }
            } else {
                append("No test class found for this class.")
            }
        }
    }
    
    private fun analyzeEntireFile(file: KtFile, analyzer: TestCoverageAnalyzer): String {
        val functions = file.declarations.filterIsInstance<KtNamedFunction>()
        val classes = file.declarations.filterIsInstance<KtClass>()
        
        return buildString {
            append("File: ${file.name}\n\n")
            
            if (functions.isNotEmpty()) {
                append("Functions:\n")
                functions.take(10).forEach { function ->
                    val coverage = analyzer.analyzeFunctionCoverage(function)
                    val emoji = coverage.status.getEmoji()
                    append("  $emoji ${function.name} - ${coverage.tests.size} test(s)\n")
                }
                if (functions.size > 10) {
                    append("  ... and ${functions.size - 10} more\n")
                }
            }
            
            if (classes.isNotEmpty()) {
                append("\nClasses:\n")
                classes.forEach { ktClass ->
                    val coverage = analyzer.analyzeClassCoverage(ktClass)
                    val emoji = coverage.status.getEmoji()
                    append("  $emoji ${ktClass.name} - ${coverage.tests.size} test(s)\n")
                }
            }
        }
    }
}

