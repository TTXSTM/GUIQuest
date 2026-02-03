plugins {
    java
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "dev.lussuria"
version = "0.1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.8-R0.1-SNAPSHOT")
    compileOnly("me.clip:placeholderapi:2.11.6")

    implementation("org.mongodb:mongodb-driver-reactivestreams:4.11.1")
    implementation("com.github.ben-manes.caffeine:caffeine:3.1.8")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

tasks {
    processResources {
        filesMatching("plugin.yml") {
            expand(mapOf("version" to project.version))
        }
    }

    shadowJar {
        archiveClassifier.set("")
        relocate("com.github.benmanes.caffeine", "dev.lussuria.quests.libs.caffeine")
        relocate("org.bson", "dev.lussuria.quests.libs.bson")
        relocate("com.mongodb", "dev.lussuria.quests.libs.mongodb")
        relocate("org.reactivestreams", "dev.lussuria.quests.libs.reactivestreams")
    }

    build {
        dependsOn(shadowJar)
    }
}
