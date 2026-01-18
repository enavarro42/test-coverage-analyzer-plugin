package com.yourcompany.testcoverage.analyzer

import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.yourcompany.testcoverage.model.*
import java.util.concurrent.ConcurrentHashMap

/**
 * Caches coverage analysis results to avoid re-analyzing the same elements repeatedly.
 */
@Service(Service.Level.PROJECT)
class CoverageCache(private val project: Project) {
    
    private val cache = ConcurrentHashMap<String, CoverageInfo>()
    private val lastModificationTimes = ConcurrentHashMap<String, Long>()
    
    /**
     * Get cached coverage info for an element.
     */
    fun getCoverage(elementKey: String, modificationTime: Long): CoverageInfo? {
        val lastMod = lastModificationTimes[elementKey]
        
        // Return cached result only if file hasn't been modified
        if (lastMod != null && lastMod == modificationTime) {
            return cache[elementKey]
        }
        
        return null
    }
    
    /**
     * Store coverage info in cache.
     */
    fun putCoverage(elementKey: String, modificationTime: Long, coverage: CoverageInfo) {
        cache[elementKey] = coverage
        lastModificationTimes[elementKey] = modificationTime
    }
    
    /**
     * Clear the cache.
     */
    fun clear() {
        cache.clear()
        lastModificationTimes.clear()
    }
    
    /**
     * Clear cache for a specific file.
     */
    fun clearFile(filePath: String) {
        val keysToRemove = cache.keys.filter { it.startsWith(filePath) }
        keysToRemove.forEach { key ->
            cache.remove(key)
            lastModificationTimes.remove(key)
        }
    }
    
    companion object {
        fun getInstance(project: Project): CoverageCache {
            return project.getService(CoverageCache::class.java)
        }
    }
}

