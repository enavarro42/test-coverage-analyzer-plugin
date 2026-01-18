/*
 * Test Coverage Analyzer Plugin for Android Studio
 * 
 * This plugin analyzes test coverage in real-time and displays
 * visual indicators for tested/untested code.
 */
plugins {
    kotlin("jvm") version "2.1.0"
    id("org.jetbrains.intellij.platform") version "2.10.1"
}

group = "com.yourcompany"
version = "1.0.0"

repositories {
    mavenCentral()
    
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    // IntelliJ Platform dependencies
    intellijPlatform {
        intellijIdeaCommunity("2025.2")
        bundledPlugin("org.jetbrains.kotlin")
        bundledPlugin("com.intellij.java")
        // Android plugin is not bundled with IntelliJ IDEA Community
        // It will be available when running in Android Studio
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
        pluginVerifier()
    }
    
    // Kotlin test dependencies
    testImplementation(kotlin("test"))
    testImplementation(kotlin("test-junit"))
}

kotlin {
    jvmToolchain(17)
}

intellijPlatform {
    buildSearchableOptions = false
    instrumentCode = true
    
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "242"
            untilBuild = "253.*"
        }
        
        name = "Test Coverage Analyzer"
        
        description = """
            <h3>Real-Time Test Coverage Analysis for Android Studio</h3>
            <p>Visualize which parts of your code are covered by unit tests and snapshot tests.</p>
            
            <h4>Features:</h4>
            <ul>
                <li><b>🟢 Green Indicators</b>: Fully tested functions, classes, and parameters</li>
                <li><b>🟡 Yellow Indicators</b>: Partially tested (some test scenarios missing)</li>
                <li><b>🔴 Red Indicators</b>: Not tested at all</li>
                <li><b>Gutter Icons</b>: Visual indicators next to your code</li>
                <li><b>Inline Hints</b>: Parameter-level coverage information</li>
                <li><b>Tool Window</b>: Comprehensive coverage report</li>
                <li><b>Snapshot Test Support</b>: Analyzes both unit tests and snapshot tests</li>
                <li><b>Click to Navigate</b>: Jump directly to test code</li>
            </ul>
            
            <h4>Usage:</h4>
            <ul>
                <li>Right-click on a file → "Analyze Test Coverage"</li>
                <li>View coverage indicators in the gutter (left margin)</li>
                <li>Open "Test Coverage" tool window for detailed reports</li>
                <li>Click on any indicator to see which tests cover that code</li>
            </ul>
        """.trimIndent()
        
        changeNotes = """
            <h3>Version 1.0.0</h3>
            <ul>
                <li>Initial release</li>
                <li>Real-time coverage analysis for Kotlin and Java</li>
                <li>Support for unit tests and snapshot tests</li>
                <li>Gutter icons with color-coded coverage status</li>
                <li>Inline hints for parameter coverage</li>
                <li>Tool window with detailed coverage reports</li>
                <li>Click to navigate to test code</li>
            </ul>
        """.trimIndent()
    }
    
    pluginVerification {
        ides {
            recommended()
        }
    }
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }
    
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        kotlinOptions {
            jvmTarget = "17"
            freeCompilerArgs = listOf(
                "-Xcontext-receivers",
                "-opt-in=org.jetbrains.kotlin.analysis.api.KaExperimentalApi"
            )
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

