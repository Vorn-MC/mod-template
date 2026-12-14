import dev.detekt.gradle.extensions.DetektExtension

plugins {
    base
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.detekt) apply false
}

allprojects {
    group = rootProject.providers.gradleProperty("maven_group").get()
    version = rootProject.providers.gradleProperty("mod_version").get()
}

subprojects {
    plugins.withId("dev.detekt") {
        extensions.configure<DetektExtension> {
            buildUponDefaultConfig = true
            parallel = true
        }
        tasks.matching { it.name == "check" }.configureEach {
            dependsOn("detekt")
        }
    }
}
