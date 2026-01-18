package com.yourcompany.testcoverage.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

/**
 * Persistent settings for the Test Coverage Analyzer plugin.
 */
@State(
    name = "TestCoverageAnalyzerSettings",
    storages = [Storage("TestCoverageAnalyzer.xml")]
)
class CoverageSettingsState : PersistentStateComponent<CoverageSettingsState.State> {
    
    private var myState = State()
    
    data class State(
        var isEnabled: Boolean = true,
        var showGutterIcons: Boolean = true,
        var showInlineHints: Boolean = true,
        var showWarnings: Boolean = true,
        var showOnlyUntested: Boolean = false,
        var showOnlyUntestedHints: Boolean = false,
        var showClassCoverage: Boolean = true,
        var showSuccessAnnotations: Boolean = false,
        var includeSnapshotTests: Boolean = true
    )
    
    override fun getState(): State = myState
    
    override fun loadState(state: State) {
        myState = state
    }
    
    var isEnabled: Boolean
        get() = myState.isEnabled
        set(value) {
            myState.isEnabled = value
        }
    
    var showGutterIcons: Boolean
        get() = myState.showGutterIcons
        set(value) {
            myState.showGutterIcons = value
        }
    
    var showInlineHints: Boolean
        get() = myState.showInlineHints
        set(value) {
            myState.showInlineHints = value
        }
    
    var showWarnings: Boolean
        get() = myState.showWarnings
        set(value) {
            myState.showWarnings = value
        }
    
    var showOnlyUntested: Boolean
        get() = myState.showOnlyUntested
        set(value) {
            myState.showOnlyUntested = value
        }
    
    var showOnlyUntestedHints: Boolean
        get() = myState.showOnlyUntestedHints
        set(value) {
            myState.showOnlyUntestedHints = value
        }
    
    var showClassCoverage: Boolean
        get() = myState.showClassCoverage
        set(value) {
            myState.showClassCoverage = value
        }
    
    var showSuccessAnnotations: Boolean
        get() = myState.showSuccessAnnotations
        set(value) {
            myState.showSuccessAnnotations = value
        }
    
    var includeSnapshotTests: Boolean
        get() = myState.includeSnapshotTests
        set(value) {
            myState.includeSnapshotTests = value
        }
    
    companion object {
        fun getInstance(): CoverageSettingsState {
            return ApplicationManager.getApplication()
                .getService(CoverageSettingsState::class.java)
        }
    }
}

