import java.util.zip.ZipFile
import org.gradle.jvm.tasks.Jar
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.moddev)
    alias(libs.plugins.kotlin)
    alias(libs.plugins.detekt)
}

evaluationDependsOn(":core")

val minecraftVersion = providers.gradleProperty("minecraft_version").get()
val minecraftRange = minecraftVersion.split(".").let { parts ->
    if (parts.size >= 2) "[$minecraftVersion,${parts[0]}.${parts[1].toInt() + 1})" else "[$minecraftVersion,)"
}

base {
    archivesName.set(providers.gradleProperty("archives_base_name").get())
}

version = "${providers.gradleProperty("mod_version").get()}+$minecraftVersion"

neoForge {
    version = libs.versions.neoforge.get()

    runs {
        register("client") {
            client()
        }
        register("server") {
            server()
        }
    }

    mods {
        register("examplemod") {
            sourceSet(sourceSets.main.get())
            sourceSet(project(":core").sourceSets["main"])
        }
    }
}

dependencies {
    implementation(project(":core"))
    implementation(kotlin("stdlib"))
}

java {
    withSourcesJar()
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_25
    }
}

tasks.processResources {
    inputs.property("version", version)
    inputs.property("minecraft_version", minecraftVersion)
    inputs.property("minecraft_range", minecraftRange)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(
            "version" to version,
            "minecraft_version" to minecraftVersion,
            "minecraft_range" to minecraftRange
        )
    }
}

val moduleName = project.name
val shadedKotlin = configurations.runtimeClasspath.get()
    .filter { it.name.endsWith(".jar") && it.name.contains("kotlin-stdlib") }

tasks.jar {
    archiveClassifier.set("neoforge")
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
    archiveClassifier.set("neoforge-sources")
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
