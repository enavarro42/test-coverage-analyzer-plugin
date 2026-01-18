package com.yourcompany.testcoverage.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project
import com.yourcompany.testcoverage.analyzer.CoverageCache
import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer
import com.intellij.openapi.ui.Messages

/**
 * Action to refresh coverage analysis by clearing cache.
 */
class RefreshCoverageAction : AnAction() {
    
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        
        // Clear cache
        CoverageCache.getInstance(project).clear()
        
        // Restart code analysis
        DaemonCodeAnalyzer.getInstance(project).restart()
        
        Messages.showInfoMessage(
            project,
            "Test coverage cache cleared and analysis refreshed.",
            "Coverage Refreshed"
        )
    }
    
    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = e.project != null
    }
}

