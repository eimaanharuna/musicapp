plugins {
    kotlin("jvm") version "2.3.0"
    kotlin("plugin.serialization") version "2.3.0"
    id("org.jetbrains.dokka") version "2.2.0"
    application
    id("org.jlleitschuh.gradle.ktlint") version "14.0.1"
}

group = "ie.setu"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    // Source: https://mvnrepository.com/artifact/io.github.oshai/kotlin-logging-jvm
    implementation("io.github.oshai:kotlin-logging-jvm:8.0.7")
    // Source: https://mvnrepository.com/artifact/org.slf4j/slf4j-simple
    implementation("org.slf4j:slf4j-simple:2.0.20")
    // Source: https://mvnrepository.com/artifact/org.jetbrains.kotlinx/kotlinx-serialization-json-jvm
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json-jvm:1.13.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    implementation("org.jetbrains.dokka:dokka-gradle-plugin:2.2.0")
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}
ktlint {
    version.set("1.8.0")
}
tasks.jar {
    manifest {
        attributes["Main-Class"] = "MainKt"
    }
}
