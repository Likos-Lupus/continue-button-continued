plugins {
    id("dev.kikugie.loom-back-compat")
}

val modId = "continue-button-continued"
val modVersion = providers.gradleProperty("mod_version").get()
val mcVersion = sc.current.version

val fabricApiVersion = when (mcVersion) {
    "26.1.2" -> "0.155.4+26.1.2"
    "26.4" -> "0.169.2+26.4"
    else -> error("No Fabric API version configured for Minecraft $mcVersion")
}

val architecturyVersion = when (mcVersion) {
    "26.1.2" -> "20.2.19"
    "26.4" -> "23.0.1"
    else -> error("No Architectury API version configured for Minecraft $mcVersion")
}

group = "top.likoslupus"
version = "$modVersion+$mcVersion"
base.archivesName.set("$modId-fabric")

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/") { name = "Fabric" }
    maven("https://maven.architectury.dev/") { name = "Architectury" }
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    loomx.applyMojangMappings()

    modImplementation(libs.fabric.loader)
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    modImplementation("dev.architectury:architectury-fabric:$architecturyVersion")
}

loom {
    runConfigs.configureEach {
        runDir(rootProject.file("run").path)
    }
}

sourceSets["main"].apply {
    java.srcDir(rootProject.file("src/fabric/java"))
    resources.srcDir(rootProject.file("src/fabric/resources"))
}

java {
    withSourcesJar()
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(libs.versions.java.get().toInt()))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(libs.versions.java.get().toInt())
    options.encoding = "UTF-8"
}

tasks.named<ProcessResources>("processResources") {
    val props = mapOf(
        "version" to project.version.toString(),
        "minecraft_version" to mcVersion,
        "architectury_version" to architecturyVersion,
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") {
        expand(props)
    }
}

tasks.named<Jar>("jar") {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$modId" }
    }
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    description = "Builds the Fabric jar and copies it into the root build/libs directory."
    dependsOn(tasks.named("build"))
    from(loomx.modJar, loomx.modSourcesJar)
    into(rootProject.layout.buildDirectory.dir("libs/${sc.current.project}"))
}
