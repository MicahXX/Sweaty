import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService
import me.modmuss50.mpp.PublishModTask

plugins {
    id("net.neoforged.moddev") version "2.0.150"
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "sweaty-neoforge"

val javaVersion = sc.properties["java"].toInt()

repositories {
    mavenLocal { content { includeGroup("me.micahcode") } }
}

dependencies {
    implementation("me.micahcode:soloconfiglib-neoforge:${sc.properties["deps.soloconfiglib"]}+${sc.current.version}")
}

neoForge {
    version = sc.properties["deps.neoforge"]

    mods {
        register("sweaty") {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        register("client") {
            client()
            gameDirectory = rootProject.file("run/neoforge")
        }
    }
}

java {
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = javaVersion
    }

    processResources {
        val props = mapOf(
            "version" to project.version.toString(),
            "minecraft" to sc.properties["mod.mc_compat"],
            "scl" to sc.properties["deps.soloconfiglib"],
        )
        inputs.properties(props)
        filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
        exclude("fabric.mod.json", "sweaty.fabric.mixins.json")
    }

    // moddev reads the sources before stonecutter has written them otherwise
    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
        usesService(StonecutterTaskMutexService.create(gradle, name))
    }

    withType<Jar>().configureEach {
        if (sc.current.version == "26.4") archiveVersion = "${project.version}.x"
        from(rootProject.file("LICENSE.txt")) { rename { "${it}_sweaty" } }
    }
}

// publish.bat uploads with this, without -Pupload it's only a test run
publishMods {
    dryRun = !providers.gradleProperty("upload").isPresent
    type = STABLE

    fun publishJar(loader: String, jar: TaskProvider<out AbstractArchiveTask>) {
        curseforge("curseforge$loader") {
            file = jar.flatMap { it.archiveFile }
            version = jar.flatMap { it.archiveVersion }
            displayName = jar.flatMap { it.archiveFileName }
            changelog = rootProject.file("CHANGELOG.md").readText()
            modLoaders.add(loader)
            projectId = sc.properties["mod.curseforge_id"]
            accessToken = providers.gradleProperty("curseforge_token")
            minecraftVersions.addAll(sc.properties["mod.game_versions"].split(","))
            javaVersions.add(JavaVersion.toVersion(javaVersion))
            client = true
            requires("soloconfiglib-scl")
        }
    }

    publishJar("NeoForge", tasks.jar)
}

tasks.withType<PublishModTask>().configureEach {
    doLast {
        logger.quiet("${if (dryRun.get()) "Ready" else "Uploaded"}: ${platform.file.get().asFile.name}")
    }
}
