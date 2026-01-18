package com.yourcompany.testcoverage.analyzer

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.newvfs.BulkFileListener
import com.intellij.openapi.vfs.newvfs.events.VFileEvent
import com.intellij.openapi.vfs.newvfs.events.VFileContentChangeEvent
import com.intellij.openapi.vfs.newvfs.events.VFileCreateEvent
import com.intellij.openapi.vfs.newvfs.events.VFileDeleteEvent
import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer

/**
 * Listens for changes to test files and invalidates coverage cache accordingly.
 * 
 * When a test file is modified, created, or deleted, this listener clears the
 * entire coverage cache to ensure fresh analysis results.
 */
class TestFileChangeListener(private val project: Project) : BulkFileListener {
    
    override fun after(events: List<VFileEvent>) {
        // Check if any test files were modified
        val testFilesChanged = events.any { event ->
            when (event) {
                is VFileContentChangeEvent -> isTestFile(event.file)
                is VFileCreateEvent -> isTestFilePath(event.path)
                is VFileDeleteEvent -> isTestFile(event.file)
                else -> false
            }
        }
        
        if (testFilesChanged) {
            // Clear entire cache when test files change
            // This ensures that all coverage info is re-analyzed with the new test data
            CoverageCache.getInstance(project).clear()
            
            // Restart code analysis to update gutter icons and hints
            DaemonCodeAnalyzer.getInstance(project).restart()
        }
    }
    
    /**
     * Check if a file is a test file.
     */
    private fun isTestFile(file: VirtualFile?): Boolean {
        if (file == null || file.isDirectory) return false
        
        val path = file.path
        return isTestFilePath(path)
    }
    
    /**
     * Check if a path represents a test file.
     */
    private fun isTestFilePath(path: String): Boolean {
        return path.contains("/test/") || 
               path.contains("/androidTest/") ||
               path.contains("/snapshots/") ||
               path.endsWith("Test.kt") ||
               path.endsWith("Test.java") ||
               path.endsWith("Tests.kt") ||
               path.endsWith("Tests.java")
    }
}

