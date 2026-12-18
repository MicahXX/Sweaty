plugins {
    id("dev.kikugie.loom-back-compat")
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "basicpvp-fabric"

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
        register("basicpvp") { sourceSet(main) }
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
    }

    withType<Jar>().configureEach {
        from(rootProject.file("LICENSE.txt")) { rename { "${it}_basicpvp" } }
    }
}
