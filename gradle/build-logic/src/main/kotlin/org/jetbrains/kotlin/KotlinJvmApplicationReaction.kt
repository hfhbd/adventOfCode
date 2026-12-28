package org.jetbrains.kotlin

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmExtension
import org.gradle.wire

class KotlinJvmApplicationReaction : Reaction<KotlinJvmApplication, Project> {
    override fun on(
        data: KotlinJvmApplication,
        context: Project,
        scope: ReactionScope,
    ) {
        context.pluginManager.apply("org.jetbrains.kotlin.jvm")

        val libs = (context.extensions.getByName("versionCatalogs") as VersionCatalogsExtension).named("libs")

        val kotlinExtension = context.extensions.getByName("kotlin") as KotlinJvmExtension

        val jvmTarget = data.compilerOptions().orNull?.jvmTarget()?.orNull
        if (jvmTarget != null) {
            kotlinExtension.jvmToolchain(jvmTarget)
        }

        val dependencies = data.dependencies().orNull
        if (dependencies != null) {
            context(context.dependencyFactory, libs) {
                context.configurations.wire("", dependencies)
            }
        }
    }
}
