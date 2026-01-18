package com.yourcompany.testcoverage.model

/**
 * Coverage information for a specific code element.
 */
data class CoverageInfo(
    /**
     * Name of the element (function name, class name, parameter name).
     */
    val elementName: String,
    
    /**
     * Type of element (function, class, parameter).
     */
    val elementType: ElementType,
    
    /**
     * Overall coverage status.
     */
    val status: CoverageStatus,
    
    /**
     * Tests that cover this element.
     */
    val tests: List<TestReference> = emptyList(),
    
    /**
     * For functions: parameter-level coverage.
     */
    val parameterCoverage: Map<String, ParameterCoverageInfo> = emptyMap(),
    
    /**
     * Additional details/reasons for the coverage status.
     */
    val details: String? = null,
    
    /**
     * Coverage percentage (0.0 to 1.0).
     */
    val coveragePercentage: Double = 0.0
) {
    /**
     * Get a human-readable summary of the coverage.
     */
    fun getSummary(): String {
        return buildString {
            append("${status.getEmoji()} ${status.getLabel()}")
            
            if (tests.isNotEmpty()) {
                append(" (${tests.size} test${if (tests.size > 1) "s" else ""})")
            }
            
            if (parameterCoverage.isNotEmpty()) {
                val totalParams = parameterCoverage.size
                val coveredParams = parameterCoverage.values.count { 
                    it.status == CoverageStatus.FULL 
                }
                append("\nParameters: $coveredParams/$totalParams covered")
            }
            
            if (coveragePercentage > 0.0) {
                append("\nCoverage: ${(coveragePercentage * 100).toInt()}%")
            }
        }
    }
    
    /**
     * Check if this element has any tests.
     */
    fun hasTests(): Boolean = tests.isNotEmpty()
    
    /**
     * Check if all parameters are covered (for functions).
     */
    fun areAllParametersCovered(): Boolean {
        return parameterCoverage.isEmpty() || 
               parameterCoverage.values.all { it.status == CoverageStatus.FULL }
    }
}

/**
 * Type of code element.
 */
enum class ElementType {
    CLASS,
    FUNCTION,
    PARAMETER,
    PROPERTY
}

/**
 * Coverage information for a specific parameter.
 */
data class ParameterCoverageInfo(
    /**
     * Parameter name.
     */
    val name: String,
    
    /**
     * Parameter type.
     */
    val type: String,
    
    /**
     * Coverage status for this parameter.
     */
    val status: CoverageStatus,
    
    /**
     * Tests that specifically test this parameter with different values.
     */
    val tests: List<TestReference> = emptyList(),
    
    /**
     * Tested values/scenarios for this parameter.
     */
    val testedScenarios: List<String> = emptyList()
) {
    /**
     * Get a summary of which scenarios are tested.
     */
    fun getScenariosSummary(): String? {
        if (testedScenarios.isEmpty()) return null
        
        return buildString {
            append("Tested scenarios:\n")
            testedScenarios.forEachIndexed { index, scenario ->
                append("  ${index + 1}. $scenario\n")
            }
        }
    }
}

