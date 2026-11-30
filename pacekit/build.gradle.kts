import java.net.URI

plugins {
    id("java-library")
    alias(libs.plugins.jetbrains.kotlin.jvm)
    alias(libs.plugins.dokka)

    `maven-publish`
    signing
}

val pacekitVersion = providers.gradleProperty("pacekitVersion")
group = "io.github.alextsybin"
version = pacekitVersion.get()

val sourceRef = providers.gradleProperty("sourceRef")
    .orElse("main")

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11

    withSourcesJar()
}
kotlin {
    explicitApi()

    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation {
        enabled.set(true)
    }

    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
    }
}

dokka {
    dokkaPublications.html {
        moduleName.set("PaceKit")
        moduleVersion.set(pacekitVersion)
        suppressInheritedMembers.set(true)
        failOnWarning.set(true)
    }

    dokkaSourceSets.main {
        reportUndocumented.set(true)

        samples.from("src/test/kotlin/io/github/alextsybin/pacekit/samples")

        sourceLink {
            localDirectory.set(file("src/main/kotlin"))

            remoteUrl.set(
                sourceRef.map { ref ->
                    URI(
                        "https://github.com/AlexTsybin/pacekit/" +
                                "blob/$ref/pacekit/src/main/kotlin"
                    )
                }
            )

            remoteLineSuffix.set("#L")
        }
    }
}

val dokkaJavadocJar = tasks.register<Jar>("dokkaJavadocJar") {
    description = "Packages Dokka HTML documentation"
    group = "documentation"

    archiveClassifier.set("javadoc")

    from(
        tasks.dokkaGeneratePublicationHtml.flatMap {
            it.outputDirectory
        }
    )
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "pacekit"

            from(components["java"])

            artifact(dokkaJavadocJar)

            pom {
                name.set("PaceKit")

                description.set(
                    "A type-safe Kotlin library for running pace, " +
                        "speed, and finish time calculations."
                )

                url.set("https://github.com/AlexTsybin/pacekit")

                licenses {
                    license {
                        name.set("Apache License, Version 2.0")
                        url.set(
                            "https://www.apache.org/licenses/LICENSE-2.0.txt"
                        )
                        distribution.set("repo")
                    }
                }

                developers {
                    developer {
                        id.set("AlexTsybin")
                        name.set("Alex Tsybin")
                        url.set("https://github.com/AlexTsybin")
                    }
                }

                scm {
                    url.set(
                        "https://github.com/AlexTsybin/pacekit"
                    )

                    connection.set(
                        "scm:git:https://github.com/AlexTsybin/pacekit.git"
                    )

                    developerConnection.set(
                        "scm:git:ssh://git@github.com/AlexTsybin/pacekit.git"
                    )
                }
            }
        }
    }

    repositories {
        if (providers.gradleProperty("signArtifacts").orNull == "true") {
            maven {
                name = "centralStaging"
                url = uri(
                    layout.buildDirectory.dir("central-staging")
                )
            }
        }
    }
}

signing {
    if (providers.gradleProperty("signArtifacts").orNull == "true") {

        if (providers.gradleProperty("ciSigning").orNull == "true") {

            val signingKeyId = providers
                .gradleProperty("signingKeyId").get()

            val signingKey = providers
                .gradleProperty("signingKey").get()

            val signingPassword = providers
                .gradleProperty("signingPassword").get()

            require(signingKeyId.isNotBlank())
            require(signingKey.isNotBlank())
            require(signingPassword.isNotBlank())

            useInMemoryPgpKeys(
                signingKeyId,
                signingKey,
                signingPassword
            )

        } else {
            useGpgCmd()
        }

        sign(publishing.publications["mavenJava"])
    }
}

if (providers.gradleProperty("signArtifacts").orNull == "true") {
    tasks.register<Zip>("centralBundle") {
        group = "publishing"
        description = "Creates a Maven Central publication bundle"

        dependsOn("publishMavenJavaPublicationToCentralStagingRepository")

        archiveFileName.set("pacekit-${project.version}-bundle.zip")

        destinationDirectory.set(layout.buildDirectory)

        from(layout.buildDirectory.dir("central-staging")) {
            include(
                "io/github/alextsybin/pacekit/" +
                        "${project.version}/pacekit-${project.version}*"
            )
            exclude("**/*.asc.*")
        }
    }
}

tasks.named<Jar>("sourcesJar") {
    from("src/test/kotlin") {
        include("io/github/alextsybin/pacekit/samples/**")
    }
}

dependencies {
    testImplementation(kotlin("test-junit"))
}
