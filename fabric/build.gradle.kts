import java.util.zip.ZipFile
import org.gradle.jvm.tasks.Jar
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.fabric.loom)
    alias(libs.plugins.kotlin)
    alias(libs.plugins.detekt)
}

evaluationDependsOn(":core")

val minecraftVersion = providers.gradleProperty("minecraft_version").get()

loom {
    mixin {
        defaultRefmapName.set("examplemod.refmap.json")
    }
}

base {
    archivesName.set(providers.gradleProperty("archives_base_name").get())
}

version = "${providers.gradleProperty("mod_version").get()}+$minecraftVersion"

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":core"))
    minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
    implementation(libs.fabric.loader)
    implementation(libs.fabric.api)
    implementation(libs.fabric.language.kotlin)
}

tasks.processResources {
    inputs.property("version", version)
    inputs.property("minecraft_version", minecraftVersion)
    inputs.property("loader_version", libs.versions.loader.get())
    filesMatching("fabric.mod.json") {
        expand(
            "version" to version,
            "minecraft_version" to minecraftVersion,
            "loader_version" to libs.versions.loader.get(),
            "java_version" to "25"
        )
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_25
    }
}

java {
    withSourcesJar()
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

val moduleName = project.name

tasks.jar {
    archiveClassifier.set("fabric")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(project(":core").sourceSets["main"].output)
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$moduleName" }
    }
}

tasks.named<Jar>("sourcesJar") {
    archiveClassifier.set("fabric-sources")
}

tasks.register("verifyJar") {
    group = "verification"
    description = "Checks that the loader jar bundles the core classes."
    dependsOn(tasks.named("jar"))
    doLast {
        val jar = layout.buildDirectory.dir("libs").get().asFile
            .listFiles { file -> file.extension == "jar" && !file.name.contains("sources") }!!
            .single()
        ZipFile(jar).use { zip ->
            checkNotNull(zip.getEntry("dev/vornmc/examplemod/ExampleCore.class")) {
                "${jar.name} is missing the core classes"
            }
        }
    }
}

tasks.named("check") {
    dependsOn("verifyJar")
}
