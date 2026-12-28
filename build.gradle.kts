import com.vanniktech.maven.publish.MavenPublishBaseExtension
import org.jetbrains.kotlin.gradle.targets.js.npm.NpmExtension

plugins {
    kotlin("multiplatform") version "2.5.0" apply false
    kotlin("plugin.serialization") version "2.5.0" apply false
    id("com.vanniktech.maven.publish") version "0.37.0" apply false
    id("dev.detekt") version "2.0.0-alpha.8"
}

val publishedProjects = setOf(
    ":koyane-bearer-authentication",
    ":koyane-bom",
    ":koyane-content-negotiation",
    ":koyane-core",
    ":koyane-runtime",
    ":koyane-cors",
    ":koyane-error-handling",
    ":koyane-fetch",
    ":koyane-http",
    ":koyane-kotlinx-datetime",
    ":koyane-kotlinx-serialization",
    ":koyane-lambda",
    ":koyane-logging",
    ":koyane-node",
    ":koyane-testing",
    ":koyane-cloudflare-workers",
)

allprojects {
    group = "dev.quwac.koyane"
    version = providers.gradleProperty("version").getOrElse("0.0.1-SNAPSHOT")
}

NpmExtension[rootProject].apply {
    override("diff", "8.0.3")
    override("glob", "14.0.6")
    override("minimatch", "11.0.10")
    override("serialize-javascript", "7.1.4")
}

subprojects {
    if (path in publishedProjects) {
        apply(plugin = "com.vanniktech.maven.publish")
        extensions.configure<MavenPublishBaseExtension> {
            publishToMavenCentral()
            if (providers.gradleProperty("signingInMemoryKey").isPresent) {
                signAllPublications()
            }
            coordinates(project.group.toString(), project.name, project.version.toString())
            pom {
                name.set("Koyane ${project.name}")
                description.set("Typed Kotlin Multiplatform applications for JavaScript and WebAssembly.")
                inceptionYear.set("2026")
                url.set("https://github.com/quwac/koyane")
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/license/mit")
                        distribution.set("repo")
                    }
                }
                developers {
                    developer {
                        id.set("quwac")
                        name.set("quwabara")
                        url.set("https://github.com/quwac")
                    }
                }
                scm {
                    connection.set("scm:git:https://github.com/quwac/koyane.git")
                    developerConnection.set("scm:git:ssh://git@github.com/quwac/koyane.git")
                    url.set("https://github.com/quwac/koyane")
                }
            }
        }
    }
}

dependencies {
    detektPlugins("dev.detekt:detekt-rules-ktlint-wrapper:2.0.0-alpha.8")
    constraints {
        detektPlugins("com.google.code.findbugs:jsr305:3.0.2") {
            because("Guava no longer raises Kotlin's jsr305 dependency from 1.3.9")
        }
        detektPlugins("com.google.guava:guava:33.8.0-jre")
    }
}

configurations.detektPlugins {
    resolutionStrategy.dependencySubstitution {
        substitute(module("org.lz4:lz4-java")).using(module("at.yawk.lz4:lz4-java:1.16.0"))
    }
}

detekt {
    toolVersion = "2.0.0-alpha.7"
    source.setFrom(
        files("build.gradle.kts", "settings.gradle.kts"),
        subprojects.filter { it.path != ":compile-tests" }.map {
            files(it.layout.projectDirectory.dir("src"), it.buildFile)
        },
    )
    config.setFrom(layout.projectDirectory.file("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    basePath.set(rootDir)
}

tasks.named<dev.detekt.gradle.Detekt>("detekt") {
    include("**/*.kt", "**/*.kts")
}
