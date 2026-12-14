import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    java
    alias(libs.plugins.kotlin)
    alias(libs.plugins.forgegradle)
}

evaluationDependsOn(":core")

base {
    archivesName.set(providers.gradleProperty("archives_base_name").get() + "-forge")
}

java {
    withSourcesJar()
    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral {
        content {
            excludeGroupByRegex("net\\.minecraftforge(\\..*)?")
        }
    }
}

minecraft {
    runs {
        register("server") {
            workingDir.set(layout.projectDirectory.dir("run-forge"))
        }
    }
}

dependencies {
    implementation(project(":core"))
    implementation(minecraft.dependency("net.minecraftforge:forge:${libs.versions.forge.get()}"))
    implementation(kotlin("stdlib"))
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_25
    }
}

tasks.processResources {
    inputs.property("version", version)
    filesMatching("META-INF/mods.toml") {
        expand("version" to version)
    }
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(project(":core").sourceSets["main"].output)
    from({
        configurations.runtimeClasspath.get()
            .filter { it.name.endsWith(".jar") }
            .filter { it.name.contains("kotlin-stdlib") }
            .map { zipTree(it) }
    }) {
        exclude("META-INF/MANIFEST.MF", "META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
        exclude("module-info.class", "META-INF/versions/**")
    }
    from(rootProject.file("LICENSE")) {
        rename { "${it}_${project.name}" }
    }
}
