package io.github.hfhbd.adventofcode

import org.gradle.api.Project
import org.gradle.api.artifacts.repositories.PasswordCredentials
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.gradle.plugins.signing.SigningExtension

class PublishToGitHubPackagesReaction : Reaction<PublishToGitHubPackages, Project> {
    override fun on(data: PublishToGitHubPackages, context: Project, scope: ReactionScope) {
        context.pluginManager.apply("signing")
        context.pluginManager.apply("dev.sigstore.sign")

        val publishing = context.extensions.getByName(PublishingExtension.NAME) as PublishingExtension
        publishing.apply {
            repositories {
                it.maven {
                    it.setUrl(data.url().get())
                    it.name = "GitHubPackages"
                    it.credentials(PasswordCredentials::class.java)
                }
            }
        }

        val signing = context.extensions.getByName("signing") as SigningExtension
        signing.apply {
            useInMemoryPgpKeys(
                context.providers.gradleProperty("signingKey").orNull,
                context.providers.gradleProperty("signingPassword").orNull,
            )
            isRequired = context.providers.gradleProperty("signingKey").isPresent
            sign(publishing.publications)
        }
    }
}
