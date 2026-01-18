package com.yourcompany.testcoverage.analyzer

import com.intellij.openapi.project.Project
import com.intellij.psi.*
import com.yourcompany.testcoverage.model.*
import org.jetbrains.kotlin.psi.*

/**
 * Main analyzer that combines unit tests and snapshot tests to determine coverage.
 */
class TestCoverageAnalyzer(private val project: Project) {
    
    private val testFinder = TestFinder(project)
    private val snapshotFinder = SnapshotTestFinder(project)
    private val cache = CoverageCache.getInstance(project)
    
    /**
     * Analyze coverage for a function.
     */
    fun analyzeFunctionCoverage(function: PsiElement): CoverageInfo {
        val functionName = when (function) {
            is KtNamedFunction -> function.name ?: "unknown"
            is PsiMethod -> function.name
            else -> "unknown"
        }
        
        // Check cache first
        val file = function.containingFile
        val modTime = file.virtualFile?.modificationStamp ?: 0L
        val cacheKey = "${file.virtualFile?.path}:$functionName"
        
        cache.getCoverage(cacheKey, modTime)?.let { return it }
        
        // Find all tests (unit + snapshot)
        val unitTests = testFinder.findTestsForFunction(function)
        val snapshotTests = if (isComposable(function)) {
            snapshotFinder.findSnapshotTestsForComposable(function)
        } else {
            emptyList()
        }
        
        val allTests = unitTests + snapshotTests
        
        // Analyze parameter coverage
        val parameterCoverage = testFinder.analyzeParameterCoverage(function)
        
        // Determine overall status
        val status = determineOverallStatus(allTests, parameterCoverage)
        
        // Calculate coverage percentage
        val coveragePercentage = calculateCoveragePercentage(parameterCoverage)
        
        val coverage = CoverageInfo(
            elementName = functionName,
            elementType = ElementType.FUNCTION,
            status = status,
            tests = allTests,
            parameterCoverage = parameterCoverage,
            details = buildDetails(allTests, parameterCoverage),
            coveragePercentage = coveragePercentage
        )
        
        // Cache the result
        cache.putCoverage(cacheKey, modTime, coverage)
        
        return coverage
    }
    
    /**
     * Analyze coverage for a class.
     */
    fun analyzeClassCoverage(psiClass: PsiElement): CoverageInfo {
        val className = when (psiClass) {
            is KtClass -> psiClass.name ?: "unknown"
            is PsiClass -> psiClass.name ?: "unknown"
            else -> "unknown"
        }
        
        // Find tests for this class
        val tests = testFinder.findTestsForClass(psiClass)
        
        // Determine status
        val status = when {
            tests.isEmpty() -> CoverageStatus.NONE
            tests.size >= 3 -> CoverageStatus.FULL
            else -> CoverageStatus.PARTIAL
        }
        
        return CoverageInfo(
            elementName = className,
            elementType = ElementType.CLASS,
            status = status,
            tests = tests,
            details = buildClassDetails(tests)
        )
    }
    
    /**
     * Analyze coverage for a parameter.
     */
    fun analyzeParameterCoverage(
        parameter: PsiElement,
        containingFunction: PsiElement
    ): ParameterCoverageInfo {
        val paramName = when (parameter) {
            is KtParameter -> parameter.name ?: "unknown"
            is PsiParameter -> parameter.name ?: "unknown"
            else -> "unknown"
        }
        
        val paramType = when (parameter) {
            is KtParameter -> parameter.typeReference?.text ?: "Any"
            is PsiParameter -> parameter.type.presentableText
            else -> "Any"
        }
        
        // Get all tests for the containing function
        val allTests = testFinder.findTestsForFunction(containingFunction)
        
        // Analyze parameter-specific tests
        val parameterCoverage = testFinder.analyzeParameterCoverage(containingFunction)
        
        return parameterCoverage[paramName] ?: ParameterCoverageInfo(
            name = paramName,
            type = paramType,
            status = CoverageStatus.NONE,
            tests = emptyList()
        )
    }
    
    /**
     * Check if a function is a Composable.
     */
    private fun isComposable(function: PsiElement): Boolean {
        return when (function) {
            is KtNamedFunction -> {
                function.annotationEntries.any { 
                    it.shortName?.asString() == "Composable" 
                }
            }
            is PsiMethod -> {
                function.annotations.any {
                    it.qualifiedName?.endsWith(".Composable") == true
                }
            }
            else -> false
        }
    }
    
    /**
     * Determine overall coverage status based on tests and parameter coverage.
     */
    private fun determineOverallStatus(
        tests: List<TestReference>,
        parameterCoverage: Map<String, ParameterCoverageInfo>
    ): CoverageStatus {
        if (tests.isEmpty()) {
            return CoverageStatus.NONE
        }
        
        if (parameterCoverage.isEmpty()) {
            // No parameters - just check if we have multiple tests for different scenarios
            return when {
                tests.size >= 2 -> CoverageStatus.FULL
                else -> CoverageStatus.PARTIAL
            }
        }
        
        // Special case: single Boolean parameter with 3+ tests
        // This often means testing: default, true, false
        if (parameterCoverage.size == 1 && tests.size >= 3) {
            val singleParam = parameterCoverage.values.first()
            if (singleParam.type == "Boolean") {
                return CoverageStatus.FULL
            }
        }
        
        // Check parameter coverage
        val allParametersFull = parameterCoverage.values.all { 
            it.status == CoverageStatus.FULL 
        }
        val someParametersCovered = parameterCoverage.values.any { 
            it.status != CoverageStatus.NONE 
        }
        
        // If we have many tests (3+) and some parameters covered, likely FULL
        if (tests.size >= 3 && someParametersCovered) {
            val partiallyCovered = parameterCoverage.values.count { it.status == CoverageStatus.PARTIAL }
            val fullyCovered = parameterCoverage.values.count { it.status == CoverageStatus.FULL }
            
            // If most parameters are at least partially covered, consider it FULL
            val coverageRatio = (fullyCovered + partiallyCovered).toDouble() / parameterCoverage.size
            if (coverageRatio >= 0.8) {
                return CoverageStatus.FULL
            }
        }
        
        return when {
            allParametersFull -> CoverageStatus.FULL
            someParametersCovered -> CoverageStatus.PARTIAL
            else -> CoverageStatus.NONE
        }
    }
    
    /**
     * Calculate coverage percentage.
     */
    private fun calculateCoveragePercentage(
        parameterCoverage: Map<String, ParameterCoverageInfo>
    ): Double {
        if (parameterCoverage.isEmpty()) return 0.0
        
        val totalParams = parameterCoverage.size
        val fullyCovered = parameterCoverage.values.count { it.status == CoverageStatus.FULL }
        val partiallyCovered = parameterCoverage.values.count { it.status == CoverageStatus.PARTIAL }
        
        // Full coverage = 1.0, partial = 0.5, none = 0.0
        val score = (fullyCovered * 1.0) + (partiallyCovered * 0.5)
        
        return score / totalParams
    }
    
    /**
     * Build detailed explanation of coverage.
     */
    private fun buildDetails(
        tests: List<TestReference>,
        parameterCoverage: Map<String, ParameterCoverageInfo>
    ): String {
        return buildString {
            if (tests.isNotEmpty()) {
                append("Tests found: ${tests.size}\n")
                
                val unitTests = tests.count { it.testType == TestType.UNIT_TEST }
                val snapshotTests = tests.count { it.testType == TestType.SNAPSHOT_TEST }
                val parameterizedTests = tests.count { it.testType == TestType.PARAMETERIZED_TEST }
                
                if (unitTests > 0) append("- Unit tests: $unitTests\n")
                if (snapshotTests > 0) append("- Snapshot tests: $snapshotTests\n")
                if (parameterizedTests > 0) append("- Parameterized tests: $parameterizedTests\n")
            } else {
                append("No tests found for this function.\n")
            }
            
            if (parameterCoverage.isNotEmpty()) {
                append("\nParameter Coverage:\n")
                parameterCoverage.forEach { (name, info) ->
                    val emoji = info.status.getEmoji()
                    append("$emoji $name: ${info.status.getLabel()}")
                    if (info.testedScenarios.isNotEmpty()) {
                        append(" (${info.testedScenarios.size} scenarios)")
                    }
                    append("\n")
                }
            }
        }
    }
    
    /**
     * Build details for class coverage.
     */
    private fun buildClassDetails(tests: List<TestReference>): String {
        return buildString {
            if (tests.isNotEmpty()) {
                append("Test methods found: ${tests.size}\n\n")
                tests.take(5).forEach { test ->
                    append("- ${test.testName}\n")
                }
                if (tests.size > 5) {
                    append("... and ${tests.size - 5} more\n")
                }
            } else {
                append("No dedicated test class found.\n")
                append("Consider creating a test class for this component.")
            }
        }
    }
    
    companion object {
        /**
         * Get or create analyzer instance for project.
         */
        fun getInstance(project: Project): TestCoverageAnalyzer {
            return TestCoverageAnalyzer(project)
        }
    }
}

