package com.yourcompany.testcoverage.analyzer

import com.intellij.openapi.project.Project
import com.intellij.psi.*
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.searches.ReferencesSearch
import com.yourcompany.testcoverage.model.*
import org.jetbrains.kotlin.psi.*
import org.jetbrains.kotlin.idea.base.psi.kotlinFqName
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType

/**
 * Finds unit tests that reference a specific code element.
 */
class TestFinder(private val project: Project) {
    
    /**
     * Find all unit tests that test the given function.
     */
    fun findTestsForFunction(function: PsiElement): List<TestReference> {
        val tests = mutableListOf<TestReference>()
        
        // Find references to this function in test files
        val references = ReferencesSearch.search(function, GlobalSearchScope.projectScope(project))
        
        references.forEach { reference ->
            val element = reference.element
            
            // Check if this reference is in a test file
            if (isInTestFile(element)) {
                // Find the containing test method
                val testMethod = findContainingTestMethod(element)
                if (testMethod != null) {
                    val testRef = createTestReference(testMethod, element)
                    if (testRef != null && !tests.any { it.testName == testRef.testName }) {
                        tests.add(testRef)
                    }
                }
            }
        }
        
        return tests
    }
    
    /**
     * Find tests for a specific class.
     */
    fun findTestsForClass(psiClass: PsiElement): List<TestReference> {
        val tests = mutableListOf<TestReference>()
        
        when (psiClass) {
            is KtClass -> {
                val className = psiClass.name ?: return emptyList()
                
                // Look for test classes with naming convention: ClassNameTest, TestClassName
                val testClassNames = listOf(
                    "${className}Test",
                    "Test$className",
                    "${className}Tests"
                )
                
                testClassNames.forEach { testClassName ->
                    val testClasses = findClassesByName(testClassName)
                    testClasses.forEach { testClass ->
                        if (isTestClass(testClass)) {
                            tests.addAll(extractTestsFromClass(testClass))
                        }
                    }
                }
            }
            
            is PsiClass -> {
                val className = psiClass.name ?: return emptyList()
                
                val testClassNames = listOf(
                    "${className}Test",
                    "Test$className",
                    "${className}Tests"
                )
                
                testClassNames.forEach { testClassName ->
                    val testClasses = findClassesByName(testClassName)
                    testClasses.forEach { testClass ->
                        if (isTestClass(testClass)) {
                            tests.addAll(extractTestsFromClass(testClass))
                        }
                    }
                }
            }
        }
        
        return tests
    }
    
    /**
     * Analyze parameter coverage for a function.
     * This checks if different values/scenarios are tested for each parameter.
     */
    fun analyzeParameterCoverage(function: PsiElement): Map<String, ParameterCoverageInfo> {
        val parameterCoverage = mutableMapOf<String, ParameterCoverageInfo>()
        
        val parameters = when (function) {
            is KtNamedFunction -> function.valueParameters
            is PsiMethod -> function.parameterList.parameters.toList()
            else -> emptyList()
        }
        
        // Find all tests that test this function
        val allTests = findTestsForFunction(function)
        
        parameters.forEach { param ->
            val paramName = when (param) {
                is KtParameter -> param.name ?: "unknown"
                is PsiParameter -> param.name ?: "unknown"
                else -> "unknown"
            }
            
            val paramType = when (param) {
                is KtParameter -> param.typeReference?.text ?: "Any"
                is PsiParameter -> param.type.presentableText
                else -> "Any"
            }
            
            // Analyze which tests specifically test this parameter
            val paramTests = analyzeParameterTests(param, allTests)
            
            // Determine coverage status based on parameter type and test count
            val status = determineParameterCoverageStatus(paramType, paramTests, allTests)
            
            parameterCoverage[paramName] = ParameterCoverageInfo(
                name = paramName,
                type = paramType,
                status = status,
                tests = paramTests,
                testedScenarios = extractTestedScenarios(paramTests)
            )
        }
        
        return parameterCoverage
    }
    
    /**
     * Determine coverage status for a parameter based on its type and tests.
     */
    private fun determineParameterCoverageStatus(
        paramType: String,
        paramTests: List<TestReference>,
        allTests: List<TestReference>
    ): CoverageStatus {
        if (paramTests.isEmpty()) {
            return CoverageStatus.NONE
        }
        
        // Analyze parameter type to get requirements
        // Note: We don't have the PsiElement here, so we use type string analysis
        val requirements = analyzeTypeRequirements(paramType)
        
        // Check if we have enough tests to cover the type
        return when {
            paramTests.size >= requirements.expectedTestCount -> CoverageStatus.FULL
            paramTests.size >= (requirements.expectedTestCount / 2) -> CoverageStatus.PARTIAL
            else -> CoverageStatus.PARTIAL
        }
    }
    
    /**
     * Analyze type string to determine test requirements.
     */
    private fun analyzeTypeRequirements(paramType: String): TypeRequirement {
        val isNullable = paramType.endsWith("?")
        val baseType = paramType.removeSuffix("?").trim()
        
        return when {
            // Lambda types
            baseType.contains("->") || baseType.startsWith("(") && baseType.contains(")") -> {
                TypeRequirement(
                    expectedTestCount = if (isNullable) 2 else 1, // null + lambda OR just lambda
                    description = if (isNullable) "null and lambda" else "lambda"
                )
            }
            
            // Boolean
            baseType == "Boolean" -> {
                TypeRequirement(
                    expectedTestCount = if (isNullable) 3 else 2, // true, false, null OR true, false
                    description = if (isNullable) "true, false, null" else "true, false"
                )
            }
            
            // Known types with limited values
            // Note: This is a heuristic - ideally we'd resolve the actual type
            baseType.contains("Color") && baseType.contains("Andes") -> {
                // Likely a design system color with multiple factory methods
                TypeRequirement(
                    expectedTestCount = if (isNullable) 6 else 5, // Assume 5 variants + null
                    description = "all variants (primary, secondary, positive, negative, unspecified)" +
                        if (isNullable) " + null" else ""
                )
            }
            
            // Nullable types - need to test null case
            isNullable -> {
                TypeRequirement(
                    expectedTestCount = 3, // At least 2 values + null
                    description = "2 different values + null"
                )
            }
            
            // Default: 2 different scenarios
            else -> {
                TypeRequirement(
                    expectedTestCount = 2,
                    description = "2 different values/scenarios"
                )
            }
        }
    }
    
    private data class TypeRequirement(
        val expectedTestCount: Int,
        val description: String
    )
    
    /**
     * Check if a PSI element is in a test file.
     */
    private fun isInTestFile(element: PsiElement): Boolean {
        val file = element.containingFile ?: return false
        val virtualFile = file.virtualFile ?: return false
        val path = virtualFile.path
        
        return path.contains("/test/") || 
               path.contains("/androidTest/") ||
               path.endsWith("Test.kt") ||
               path.endsWith("Test.java") ||
               path.endsWith("Tests.kt") ||
               path.endsWith("Tests.java")
    }
    
    /**
     * Find the test method that contains the given element.
     */
    private fun findContainingTestMethod(element: PsiElement): PsiElement? {
        var current: PsiElement? = element
        
        while (current != null) {
            when (current) {
                is KtNamedFunction -> {
                    if (isTestMethod(current)) {
                        return current
                    }
                }
                is PsiMethod -> {
                    if (isTestMethod(current)) {
                        return current
                    }
                }
            }
            current = current.parent
        }
        
        return null
    }
    
    /**
     * Check if a method is a test method.
     */
    private fun isTestMethod(method: PsiElement): Boolean {
        return when (method) {
            is KtNamedFunction -> {
                method.annotationEntries.any { 
                    val name = it.shortName?.asString()
                    name == "Test" || name == "ParameterizedTest" || name == "RepeatedTest"
                }
            }
            is PsiMethod -> {
                method.annotations.any {
                    val name = it.qualifiedName
                    name?.endsWith(".Test") == true || 
                    name?.endsWith(".ParameterizedTest") == true
                }
            }
            else -> false
        }
    }
    
    /**
     * Check if a class is a test class.
     */
    private fun isTestClass(psiClass: PsiElement): Boolean {
        return when (psiClass) {
            is KtClass -> {
                val name = psiClass.name ?: return false
                name.endsWith("Test") || name.endsWith("Tests") || name.startsWith("Test")
            }
            is PsiClass -> {
                val name = psiClass.name ?: return false
                name.endsWith("Test") || name.endsWith("Tests") || name.startsWith("Test")
            }
            else -> false
        }
    }
    
    /**
     * Create a TestReference from a test method.
     */
    private fun createTestReference(testMethod: PsiElement, referencingElement: PsiElement): TestReference? {
        return when (testMethod) {
            is KtNamedFunction -> {
                val testName = testMethod.name ?: return null
                val testClass = testMethod.getParentOfType<KtClassOrObject>(strict = true)
                val testClassName = testClass?.kotlinFqName?.asString() ?: "UnknownClass"
                val file = testMethod.containingFile
                val filePath = file.virtualFile?.path ?: ""
                val lineNumber = getLineNumber(testMethod)
                
                // Determine test type
                val testType = determineTestType(testMethod)
                
                TestReference(
                    testName = testName,
                    testClassName = testClassName,
                    testFilePath = filePath,
                    lineNumber = lineNumber,
                    testType = testType,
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
                
                val testType = determineTestType(testMethod)
                
                TestReference(
                    testName = testName,
                    testClassName = testClassName,
                    testFilePath = filePath,
                    lineNumber = lineNumber,
                    testType = testType,
                    psiElement = testMethod
                )
            }
            else -> null
        }
    }
    
    /**
     * Determine the type of test.
     */
    private fun determineTestType(method: PsiElement): TestType {
        return when (method) {
            is KtNamedFunction -> {
                val annotations = method.annotationEntries.map { it.shortName?.asString() }
                when {
                    "ParameterizedTest" in annotations -> TestType.PARAMETERIZED_TEST
                    else -> TestType.UNIT_TEST
                }
            }
            is PsiMethod -> {
                val annotations = method.annotations.map { it.qualifiedName }
                when {
                    annotations.any { it?.contains("ParameterizedTest") == true } -> 
                        TestType.PARAMETERIZED_TEST
                    else -> TestType.UNIT_TEST
                }
            }
            else -> TestType.UNIT_TEST
        }
    }
    
    /**
     * Get line number of a PSI element.
     */
    private fun getLineNumber(element: PsiElement): Int {
        val document = PsiDocumentManager.getInstance(project)
            .getDocument(element.containingFile) ?: return 0
        return document.getLineNumber(element.textOffset) + 1
    }
    
    /**
     * Find classes by name in the project.
     */
    private fun findClassesByName(className: String): List<PsiElement> {
        // This is a simplified version - in production, use proper PSI search
        // For now, return empty list as placeholder
        return emptyList()
    }
    
    /**
     * Extract all test methods from a test class.
     */
    private fun extractTestsFromClass(testClass: PsiElement): List<TestReference> {
        val tests = mutableListOf<TestReference>()
        
        when (testClass) {
            is KtClass -> {
                testClass.declarations.forEach { declaration ->
                    if (declaration is KtNamedFunction && isTestMethod(declaration)) {
                        createTestReference(declaration, declaration)?.let { tests.add(it) }
                    }
                }
            }
            is PsiClass -> {
                testClass.methods.forEach { method ->
                    if (isTestMethod(method)) {
                        createTestReference(method, method)?.let { tests.add(it) }
                    }
                }
            }
        }
        
        return tests
    }
    
    /**
     * Analyze which tests specifically test a given parameter.
     */
    private fun analyzeParameterTests(
        param: PsiElement,
        allTests: List<TestReference>
    ): List<TestReference> {
        // This would require analyzing test code to see which parameters are tested
        // For now, return a simplified version
        return allTests
    }
    
    /**
     * Extract tested scenarios from tests.
     */
    private fun extractTestedScenarios(tests: List<TestReference>): List<String> {
        return tests.mapNotNull { test ->
            // Extract scenario from test name (e.g., "test_whenUserIsNull_returnsError")
            val name = test.testName
            when {
                name.contains("when", ignoreCase = true) -> {
                    name.substringAfter("when", "").substringBefore("_").trim()
                }
                name.contains("given", ignoreCase = true) -> {
                    name.substringAfter("given", "").substringBefore("_").trim()
                }
                else -> null
            }
        }.filter { it.isNotEmpty() }
    }
}

