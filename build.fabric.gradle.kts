import me.modmuss50.mpp.PublishModTask

plugins {
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "sweaty-fabric"

val javaVersion = sc.properties["java"].toInt()
val main = sourceSets["main"]

repositories {
    mavenLocal { content { includeGroup("me.micahcode") } }
    maven("https://maven.terraformersmc.com/releases/") { name = "Terraformers" }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("me.micahcode:soloconfiglib-fabric:${sc.properties["deps.soloconfiglib"]}+${sc.current.version}")

    modLocalRuntime("com.terraformersmc:modmenu:${sc.properties["deps.modmenu"]}") { isTransitive = false }
    modLocalRuntime("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
}

loom {
    mods {
        register("sweaty") { sourceSet(main) }
    }
    runs {
        named("client") { runDir = "../../run" }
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
            "loader" to sc.properties["mod.fabric_loader_min"],
            "scl" to sc.properties["deps.soloconfiglib"],
            "java" to javaVersion.toString(),
        )
        inputs.properties(props)
        filesMatching("fabric.mod.json") { expand(props) }
        exclude("META-INF/neoforge.mods.toml")
    }

    withType<Jar>().configureEach {
        if (sc.current.version == "26.4") archiveVersion = "${project.version}.x"
        from(rootProject.file("LICENSE.txt")) { rename { "${it}_sweaty" } }
    }
}

val modJar = tasks.named<AbstractArchiveTask>(if (sc.current.parsed < "26.1") "remapJar" else "jar")

// quilt loads the fabric jar as it is, this only gives it its own file. It doesn't run on 26.4 yet
val quiltJar = if (sc.current.parsed < "26.4") tasks.register<Zip>("quiltJar") {
    from(zipTree(modJar.flatMap { it.archiveFile }))
    archiveBaseName = "sweaty-quilt"
    archiveExtension = "jar"
    destinationDirectory = layout.buildDirectory.dir("libs")
} else null
if (quiltJar != null) tasks.assemble { dependsOn(quiltJar) }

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
            requires("fabric-api")
            optional("modmenu")
        }
    }

    if (quiltJar != null) publishJar("Quilt", quiltJar)
    publishJar("Fabric", modJar)
}

tasks.withType<PublishModTask>().configureEach {
    doLast {
        logger.quiet("${if (dryRun.get()) "Ready" else "Uploaded"}: ${platform.file.get().asFile.name}")
    }
}

// fabric goes last, curseforge offers the newest file as the main download
tasks.named("publishCurseforgeFabric") {
    if (quiltJar != null) mustRunAfter("publishCurseforgeQuilt")
    mustRunAfter(":${sc.current.version}-neoforge:publishCurseforgeNeoForge")
}
