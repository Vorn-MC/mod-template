import java.util.zip.ZipFile
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.moddev)
    alias(libs.plugins.kotlin)
}

evaluationDependsOn(":core")

base {
    archivesName.set(providers.gradleProperty("archives_base_name").get() + "-neoforge")
}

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
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_25
    }
}

tasks.processResources {
    inputs.property("version", version)
    inputs.property("minecraft_version", providers.gradleProperty("minecraft_version").get())
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(
            "version" to version,
            "minecraft_version" to providers.gradleProperty("minecraft_version").get()
        )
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
