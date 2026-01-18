package com.yourcompany.testcoverage.model

import com.intellij.psi.PsiElement

/**
 * Represents a reference to a test that covers a specific code element.
 */
data class TestReference(
    /**
     * Name of the test function.
     */
    val testName: String,
    
    /**
     * Full qualified name of the test class.
     */
    val testClassName: String,
    
    /**
     * File path of the test.
     */
    val testFilePath: String,
    
    /**
     * Line number in the test file where this test is defined.
     */
    val lineNumber: Int,
    
    /**
     * Type of test.
     */
    val testType: TestType,
    
    /**
     * PSI element reference (for navigation).
     */
    val psiElement: PsiElement? = null,
    
    /**
     * Parameters that are covered by this test (optional).
     */
    val coveredParameters: List<String> = emptyList()
) {
    /**
     * Get a display string for this test reference.
     */
    fun getDisplayString(): String {
        val typeLabel = when (testType) {
            TestType.UNIT_TEST -> "[Unit Test]"
            TestType.SNAPSHOT_TEST -> "[Snapshot]"
            TestType.PARAMETERIZED_TEST -> "[Parameterized]"
        }
        return "$typeLabel $testClassName.$testName"
    }
}

/**
 * Types of tests.
 */
enum class TestType {
    /**
     * Regular unit test (JUnit, TestNG, etc.).
     */
    UNIT_TEST,
    
    /**
     * Snapshot test (Paparazzi, Screenshot, etc.).
     */
    SNAPSHOT_TEST,
    
    /**
     * Parameterized test with multiple test cases.
     */
    PARAMETERIZED_TEST
}

