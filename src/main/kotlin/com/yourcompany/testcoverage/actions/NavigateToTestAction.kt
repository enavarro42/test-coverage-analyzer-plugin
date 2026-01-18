package com.yourcompany.testcoverage.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.ui.Messages
import com.intellij.pom.Navigatable
import com.yourcompany.testcoverage.analyzer.TestCoverageAnalyzer
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNamedFunction

/**
 * Action to navigate to the test covering the current element.
 */
class NavigateToTestAction : AnAction() {
    
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val psiFile = e.getData(CommonDataKeys.PSI_FILE) ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        
        if (psiFile !is KtFile) return
        
        val analyzer = TestCoverageAnalyzer.getInstance(project)
        
        // Find element at caret
        val offset = editor.caretModel.offset
        val element = psiFile.findElementAt(offset)
        
        // Find containing function or class
        var current = element
        var tests: List<com.yourcompany.testcoverage.model.TestReference> = emptyList()
        var elementName = "this element"
        
        while (current != null && tests.isEmpty()) {
            when (current) {
                is KtNamedFunction -> {
                    val coverage = analyzer.analyzeFunctionCoverage(current)
                    tests = coverage.tests
                    elementName = current.name ?: "function"
                    break
                }
                is KtClass -> {
                    val coverage = analyzer.analyzeClassCoverage(current)
                    tests = coverage.tests
                    elementName = current.name ?: "class"
                    break
                }
            }
            current = current.parent
        }
        
        when {
            tests.isEmpty() -> {
                Messages.showInfoMessage(
                    project,
                    "No tests found for $elementName.",
                    "Navigate to Test"
                )
            }
            tests.size == 1 -> {
                // Navigate directly to the single test
                (tests.first().psiElement as? Navigatable)?.navigate(true)
            }
            else -> {
                // Show dialog to choose which test to navigate to
                val testNames = tests.map { it.getDisplayString() }.toTypedArray()
                
                val choice = Messages.showChooseDialog(
                    project,
                    "Multiple tests found. Choose one to navigate to:",
                    "Navigate to Test",
                    Messages.getQuestionIcon(),
                    testNames,
                    testNames.first()
                )
                
                if (choice >= 0) {
                    (tests[choice].psiElement as? Navigatable)?.navigate(true)
                }
            }
        }
    }
    
    override fun update(e: AnActionEvent) {
        val psiFile = e.getData(CommonDataKeys.PSI_FILE)
        e.presentation.isEnabledAndVisible = psiFile is KtFile
    }
}

