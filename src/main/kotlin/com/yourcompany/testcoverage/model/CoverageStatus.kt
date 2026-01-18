package com.yourcompany.testcoverage.model

/**
 * Coverage status for a code element (class, function, parameter).
 */
enum class CoverageStatus {
    /**
     * Fully covered by tests - all parameters/scenarios are tested.
     */
    FULL,
    
    /**
     * Partially covered - some tests exist but not all scenarios/parameters are covered.
     */
    PARTIAL,
    
    /**
     * Not covered - no tests found for this element.
     */
    NONE;
    
    /**
     * Get the display color for this status.
     * - FULL: Green (#4CAF50)
     * - PARTIAL: Yellow/Orange (#FFA726)
     * - NONE: Red (#F44336)
     */
    fun getColorRGB(): Int {
        return when (this) {
            FULL -> 0x4CAF50      // Green
            PARTIAL -> 0xFFA726   // Orange
            NONE -> 0xF44336      // Red
        }
    }
    
    /**
     * Get the display emoji for this status.
     */
    fun getEmoji(): String {
        return when (this) {
            FULL -> "🟢"
            PARTIAL -> "🟡"
            NONE -> "🔴"
        }
    }
    
    /**
     * Get the display label for this status.
     */
    fun getLabel(): String {
        return when (this) {
            FULL -> "Fully Tested"
            PARTIAL -> "Partially Tested"
            NONE -> "Not Tested"
        }
    }
}

