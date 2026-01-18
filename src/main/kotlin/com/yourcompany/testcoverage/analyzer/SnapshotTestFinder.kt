package com.yourcompany.testcoverage.analyzer

import com.intellij.openapi.project.Project
import com.intellij.psi.*
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.searches.ReferencesSearch
import com.yourcompany.testcoverage.model.*
import org.jetbrains.kotlin.psi.*
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType
import org.jetbrains.kotlin.idea.base.psi.kotlinFqName

/**
 * Finds snapshot tests (Paparazzi, Screenshot tests, etc.) that test composables.
 */
class SnapshotTestFinder(private val project: Project) {
    
    /**
     * Common snapshot test annotations and frameworks.
     */
    private val snapshotAnnotations = setOf(
        "PaparazziTest",
        "ScreenshotTest",
        "ComposeTest",
        "Preview"
    )
    
    /**
     * Common snapshot test method names.
     */
    private val snapshotMethodPatterns = listOf(
        "snapshot",
        "screenshot",
        "paparazzi",
        "preview"
    )
    
    /**
     * Find snapshot tests for a given composable function.
     */
    fun findSnapshotTestsForComposable(composable: PsiElement): List<TestReference> {
        val tests = mutableListOf<TestReference>()
        
        // Find references to this composable in test files
        val references = ReferencesSearch.search(composable, GlobalSearchScope.projectScope(project))
        
        references.forEach { reference ->
            val element = reference.element
            
            // Check if this is in a snapshot test
            if (isInTestFile(element)) {
                val testMethod = findContainingSnapshotTest(element)
                if (testMethod != null) {
                    val testRef = createSnapshotTestReference(testMethod)
                    if (testRef != null && !tests.any { it.testName == testRef.testName }) {
                        tests.add(testRef)
                    }
                }
            }
        }
        
        return tests
    }
    
    /**
     * Find all snapshot tests in the project.
     */
    fun findAllSnapshotTests(): List<TestReference> {
        val tests = mutableListOf<TestReference>()
        
        // This would scan all test files for snapshot tests
        // Placeholder implementation
        
        return tests
    }
    
    /**
     * Check if element is in a test file.
     */
    private fun isInTestFile(element: PsiElement): Boolean {
        val file = element.containingFile ?: return false
        val virtualFile = file.virtualFile ?: return false
        val path = virtualFile.path
        
        return path.contains("/test/") || 
               path.contains("/androidTest/") ||
               path.contains("/snapshots/") ||
               path.endsWith("Test.kt") ||
               path.endsWith("Test.java")
    }
    
    /**
     * Find the containing snapshot test method.
     */
    private fun findContainingSnapshotTest(element: PsiElement): PsiElement? {
        var current: PsiElement? = element
        
        while (current != null) {
            if (isSnapshotTestMethod(current)) {
                return current
            }
            current = current.parent
        }
        
        return null
    }
    
    /**
     * Check if a method is a snapshot test.
     */
    private fun isSnapshotTestMethod(method: PsiElement): Boolean {
        return when (method) {
            is KtNamedFunction -> {
                // Check annotations
                val hasSnapshotAnnotation = method.annotationEntries.any { 
                    val name = it.shortName?.asString() ?: ""
                    snapshotAnnotations.any { annotation -> name.contains(annotation, ignoreCase = true) }
                }
                
                // Check method name
                val methodName = method.name?.lowercase() ?: ""
                val hasSnapshotName = snapshotMethodPatterns.any { methodName.contains(it) }
                
                // Check if it's a test method
                val isTest = method.annotationEntries.any { 
                    it.shortName?.asString() == "Test" 
                }
                
                (hasSnapshotAnnotation || hasSnapshotName) && isTest
            }
            is PsiMethod -> {
                // Check annotations
                val hasSnapshotAnnotation = method.annotations.any {
                    val name = it.qualifiedName ?: ""
                    snapshotAnnotations.any { annotation -> name.contains(annotation, ignoreCase = true) }
                }
                
                // Check method name
                val methodName = method.name.lowercase()
                val hasSnapshotName = snapshotMethodPatterns.any { methodName.contains(it) }
                
                // Check if it's a test method
                val isTest = method.annotations.any {
                    it.qualifiedName?.endsWith(".Test") == true
                }
                
                (hasSnapshotAnnotation || hasSnapshotName) && isTest
            }
            else -> false
        }
    }
    
    /**
     * Create a TestReference for a snapshot test.
     */
    private fun createSnapshotTestReference(testMethod: PsiElement): TestReference? {
        return when (testMethod) {
            is KtNamedFunction -> {
                val testName = testMethod.name ?: return null
                val testClass = testMethod.getParentOfType<KtClassOrObject>(strict = true)
                val testClassName = testClass?.kotlinFqName?.asString() ?: "UnknownClass"
                val file = testMethod.containingFile
                val filePath = file.virtualFile?.path ?: ""
                val lineNumber = getLineNumber(testMethod)
                
                TestReference(
                    testName = testName,
                    testClassName = testClassName,
                    testFilePath = filePath,
                    lineNumber = lineNumber,
                    testType = TestType.SNAPSHOT_TEST,
                    psiElement = testMethod
                )
            }
            is PsiMethod -> {
                val testName = testMethod.name
                val testClass = testMethod.containingClass
                val testClassName = testClass?.qualifiedName ?: "UnknownClass"
                val file = testMethod.containingFile
                val filePath = file.virtualFile?.path ?: ""
                val lineNumber = getLineNumber(testMethod)
                
                TestReference(
                    testName = testName,
                    testClassName = testClassName,
                    testFilePath = filePath,
                    lineNumber = lineNumber,
                    testType = TestType.SNAPSHOT_TEST,
                    psiElement = testMethod
                )
            }
            else -> null
        }
    }
    
    /**
     * Get line number of element.
     */
    private fun getLineNumber(element: PsiElement): Int {
        val document = PsiDocumentManager.getInstance(project)
            .getDocument(element.containingFile) ?: return 0
        return document.getLineNumber(element.textOffset) + 1
    }
}

