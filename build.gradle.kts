// Top-level build file. Plugin versions are pulled from gradle/libs.versions.toml.
// Plugins are declared `apply false` here and applied in the relevant module.

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.room3) apply false
    alias(libs.plugins.spotless)
    alias(libs.plugins.detekt)
}

// Formatting for every Kotlin source and build script in the repo. Spotless does not pick up
// .editorconfig for ktlint on its own, so the style is passed explicitly (and mirrored in
// .editorconfig for the IDE). The Compose rules are inert until Compose code exists.
val ktlintEditorConfig = mapOf(
    "ktlint_code_style" to "android_studio",
    "max_line_length" to "100",
    // Keep trailing commas (existing house style, as in Now in Android).
    "ij_kotlin_allow_trailing_comma" to "true",
    "ij_kotlin_allow_trailing_comma_on_call_site" to "true",
    // Composables are PascalCase functions.
    "ktlint_function_naming_ignore_when_annotated_with" to "Composable",
)

spotless {
    kotlin {
        target("**/*.kt")
        targetExclude("**/build/**")
        ktlint(libs.versions.ktlint.get())
            .editorConfigOverride(ktlintEditorConfig)
            .customRuleSets(listOf(libs.compose.rules.ktlint.get().toString()))
    }
    kotlinGradle {
        target("**/*.gradle.kts")
        targetExclude("**/build/**")
        ktlint(libs.versions.ktlint.get()).editorConfigOverride(ktlintEditorConfig)
    }
}

// Static analysis over all modules' sources. Findings that predate Detekt live in
// config/detekt/baseline.xml; new code must be clean.
detekt {
    buildUponDefaultConfig = true
    config.setFrom("$rootDir/config/detekt/detekt.yml")
    baseline = file("$rootDir/config/detekt/baseline.xml")
    source.setFrom(fileTree(rootDir) { include("app/src/*/java/**/*.kt") })
}
