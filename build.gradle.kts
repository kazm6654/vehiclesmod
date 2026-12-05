plugins {
    id("java")
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

group = "com.vehiclesmod"
version = "1.0.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
    maven("https://maven.neoforged.net/releases")
    maven("https://maven.minecraftforge.net/releases")
}

dependencies {
    // NeoForge
    implementation(fg.deobf("net.neoforged:neoforge:1.21.1-21.1.53"))

    // Mappings
    implementation(fg.deobf("net.minecraft:mappings:1.21.1"))
}

tasks {
    withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release.set(21)
    }

    jar {
        manifest {
            attributes(
                "Implementation-Title" to "Vehicles Mod",
                "Implementation-Version" to version,
                "Implementation-Vendor" to "VehiclesMod Team",
                "Mod-ID" to "vehiclesmod",
                "Mod-Name" to "Vehicles Mod",
                "Mod-Version" to version
            )
        }
    }

    // Configure runClient task
    named("runClient") {
        systemProperty("fabric-api.datagen.disable", "true")
    }
}

// Loom plugin configuration for NeoForge
buildscript {
    repositories {
        mavenCentral()
        maven("https://maven.neoforged.net/releases")
        gradlePluginPortal()
    }
    dependencies {
        classpath("net.neoforged:gradleplugin:1.21.1-21.1.53")
    }
}

apply(plugin = "net.neoforged.gradleplugin")