package io.github.hfhbd.adventofcode

import org.gradle.api.Project
import org.gradle.api.Project.DEFAULT_VERSION
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.gradle.process.CommandLineArgumentProvider
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

class JPMSReaction : Reaction<JPMS, Project> {
    override fun on(data: JPMS, context: Project, scope: ReactionScope) {
        context.tasks.named("compileJava", JavaCompile::class.java).configure {
            it.options.javaModuleVersion.set(context.version.toString().takeUnless { it == DEFAULT_VERSION })
            it.options.compilerArgumentProviders += object : CommandLineArgumentProvider {

                @InputFiles
                @PathSensitive(PathSensitivity.RELATIVE)
                val kotlinClasses = it.project.tasks.named("compileKotlin", KotlinCompile::class.java)
                    .flatMap { it.destinationDirectory }

                override fun asArguments(): List<String> = listOf(
                    "--patch-module",
                    "${data.moduleName().get()}=${kotlinClasses.get().asFile.absolutePath}"
                )
            }
        }
    }
}
