package org.gradle

import org.gradle.api.Project
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

class MavenPublishReaction : Reaction<Maven, Project> {
    override fun on(data: Maven, context: Project, scope: ReactionScope) {

        context.pluginManager.apply("maven-publish")

        val publishing = context.extensions.getByName(PublishingExtension.NAME) as PublishingExtension
        val mavenPublication = publishing.publications.create("maven", MavenPublication::class.java) {
            it.from(context.components.getByName("java"))
        }

        val pom = data.pom().orNull
        if (pom != null) {
            mavenPublication.apply {
                pom {
                    it.name.set(pom.name())
                    it.description.set(pom.description())
                    it.url.set(pom.url())
                    it.licenses {
                        for (license in pom.licenses().getOrElse(emptyList())) {
                            it.license {
                                it.name.set(license.name())
                                it.url.set(license.url())
                            }
                        }
                    }
                    it.developers {
                        for (developer in pom.developers().getOrElse(emptyList())) {
                            it.developer {
                                it.id.set(developer.id())
                                it.name.set(developer.name())
                                it.email.set(developer.email())
                            }
                        }
                    }
                    val scm = pom.scm().orNull
                    if (scm != null) {
                        it.scm {
                            it.connection.set(scm.connection())
                            it.developerConnection.set(scm.developerConnection())
                            it.url.set(scm.url())
                        }
                    }

                    val distributionManagement = pom.distributionManagement().orNull
                    if (distributionManagement != null) {
                        it.distributionManagement {
                            val repository = distributionManagement.repository().orNull
                            if (repository != null) {
                                it.repository {
                                    it.id.set(repository.id())
                                    it.name.set(repository.name())
                                    it.url.set(repository.url())
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
