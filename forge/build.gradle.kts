import java.util.zip.ZipFile
import org.gradle.jvm.tasks.Jar
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    java
    alias(libs.plugins.kotlin)
    alias(libs.plugins.detekt)
    alias(libs.plugins.forgegradle)
}

evaluationDependsOn(":core")

val minecraftVersion = providers.gradleProperty("minecraft_version").get()
val minecraftRange = minecraftVersion.split(".").let { parts ->
    if (parts.size >= 2) "[$minecraftVersion,${parts[0]}.${parts[1].toInt() + 1})" else "[$minecraftVersion,)"
}
val forgeLoaderVersion = libs.versions.forge.get().substringAfter('-').substringBefore('.')

base {
    archivesName.set(providers.gradleProperty("archives_base_name").get())
}

version = "${providers.gradleProperty("mod_version").get()}+$minecraftVersion"

java {
    withSourcesJar()
    toolchain {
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
        register("client") {
            workingDir.set(layout.projectDirectory.dir("run-forge"))
            args("--mixin.config", "examplemod.mixins.json")
        }
        register("server") {
            workingDir.set(layout.projectDirectory.dir("run-forge"))
            args("--mixin.config", "examplemod.mixins.json")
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
    inputs.property("minecraft_range", minecraftRange)
    inputs.property("forge_loader_version", forgeLoaderVersion)
    filesMatching("META-INF/mods.toml") {
        expand(
            "version" to version,
            "minecraft_range" to minecraftRange,
            "forge_loader_version" to forgeLoaderVersion
        )
    }
}

val moduleName = project.name
val shadedKotlin = configurations.runtimeClasspath.get()
    .filter { it.name.endsWith(".jar") && it.name.contains("kotlin-stdlib") }

tasks.jar {
    archiveClassifier.set("forge")
    manifest.attributes("MixinConfigs" to "examplemod.mixins.json")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(project(":core").sourceSets["main"].output)
    from(shadedKotlin.map { zipTree(it) }) {
        exclude("META-INF/MANIFEST.MF", "META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
        exclude("module-info.class", "META-INF/versions/**")
    }
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$moduleName" }
    }
}

tasks.named<Jar>("sourcesJar") {
    archiveClassifier.set("forge-sources")
}

tasks.register("verifyJar") {
    group = "verification"
    description = "Checks that the loader jar bundles the core classes and the Kotlin stdlib."
    dependsOn(tasks.named("jar"))
    doLast {
        val jar = layout.buildDirectory.dir("libs").get().asFile
            .listFiles { file -> file.extension == "jar" && !file.name.contains("sources") }!!
            .single()
        ZipFile(jar).use { zip ->
            checkNotNull(zip.getEntry("dev/vornmc/examplemod/ExampleCore.class")) {
                "${jar.name} is missing the core classes"
            }
            checkNotNull(zip.getEntry("kotlin/jvm/internal/Intrinsics.class")) {
                "${jar.name} is missing the Kotlin stdlib"
            }
        }
    }
}

tasks.named("check") {
    dependsOn("verifyJar")
}
