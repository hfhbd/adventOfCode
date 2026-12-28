package org.gradle

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

class TestFixturesReaction : Reaction<TestFixtures, Project> {
    override fun on(data: TestFixtures, context: Project, scope: ReactionScope) {
        context.pluginManager.apply("java-test-fixtures")

        val libs = (context.extensions.getByName("versionCatalogs") as VersionCatalogsExtension).named("libs")

        context(context.dependencyFactory, libs) {
            val deps = data.dependencies().orNull
            if (deps != null) {
                context.configurations.wire("testFixtures", deps as JvmComponentDependencies)
                context.configurations.wire("testFixtures", deps as JvmLibraryDependencies)
            }
        }
    }
}
