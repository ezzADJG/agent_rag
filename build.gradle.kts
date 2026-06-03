plugins {
    kotlin("jvm") version "2.3.10"
    kotlin("plugin.serialization") version "2.3.10"
    application
}

application {
    mainClass.set(
        project.findProperty("mainClass") as? String
            ?: "MainKt"
    )
}

group = "org.example"
version = "1.0-SNAPSHOT"


repositories {
    mavenCentral()
}

dependencies {
    // ADK (Java API — usado por RagRetrievalExample)
    implementation("com.google.adk:google-adk:1.2.0")

    // Vertex AI (para RAG Engine)
    implementation("com.google.cloud:google-cloud-aiplatform:3.93.0")

    // Ktor (servidor HTTP)
    implementation("io.ktor:ktor-server-core:3.4.3")
    implementation("io.ktor:ktor-server-netty:3.4.3")
    implementation("io.ktor:ktor-server-content-negotiation:3.4.3")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.4.3")

    // Logging
    implementation("ch.qos.logback:logback-classic:1.4.11")
}

kotlin {
    jvmToolchain(25)
}

tasks.named<JavaExec>("run") {
    val envFile = file(".env")
    if (envFile.exists()) {
        envFile.readLines()
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .forEach { line ->
                val parts = line.split("=", limit = 2)
                if (parts.size == 2) {
                    val key = parts[0].trim()
                    val value = parts[1].trim().removeSurrounding("\"")
                    environment(key, value)
                }
            }
    }
}

tasks.test {
    useJUnitPlatform()
}