
plugins {
    id("java")
}

group = "club.s1ant"
version = "1.1"

repositories {
    mavenCentral()
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    maven("https://jitpack.io")
    maven("https://maven.minecraftforge.net/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
}

dependencies {

    compileOnly("org.spigotmc:spigot-api:1.16.5-R0.1-SNAPSHOT")

    compileOnly("com.github.Realizedd:TokenManager:3.2.4") {
        exclude(group = "net.milkbowl.vault", module = "VaultAPI")
        exclude(group = "be.maximvdw", module = "MVdWPlaceholderAPI")
        exclude(group = "org.bstats", module = "bstats-bukkit")
    }
    compileOnly("com.github.MilkBowl:VaultAPI:1.7")
    compileOnly("me.clip:placeholderapi:2.11.7")
    compileOnly(files("libs/MVdWPlaceholderAPI.jar"))

    compileOnly("net.minecraftforge:forge:1.16.5-36.2.39:universal")
    compileOnly("net.minecraftforge:eventbus:4.0.0")

    compileOnly(files("libs/Pixelmon-1.16.5-9.1.13-universal.jar"))
    compileOnly(files("libs/minecraft_server.1.16.5.jar"))

}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(8))
    }
}

// Task to automatically copy built plugin to server's plugin jar
val localPluginsDir = "H:/MC Things/Servers/Pixelmon 1.16.5/plugins"

tasks.register<Copy>("deploy") {
    group = "development" // Puts this in a nice folder in the Gradle sidebar
    description = "Builds the jar and copies it to the local server."

    // This ensures the project builds before we try to copy
    dependsOn(tasks.build)

    // Grab the jar from the build output
    from(layout.buildDirectory.dir("libs"))

    // Only grab the main jar (ignores the -plain.jar if it exists)
    include("${project.name}-${project.version}.jar")

    // Destination
    into(localPluginsDir)

    // Print a message so you know it worked
    doLast {
        println("✅ Plugin deployed successfully to: $localPluginsDir")
    }
}