package org.gradle

import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.plugins.jvm.JvmTestSuite
import org.gradle.api.plugins.jvm.JvmTestSuiteTarget
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.gradle.testing.base.TestingExtension

class JvmTestSuiteReaction : Reaction<JvmTestSuites, Project> {
    override fun on(data: JvmTestSuites, context: Project, scope: ReactionScope) {
        context.pluginManager.apply("jvm-test-suite")
        val libs = (context.extensions.getByName("versionCatalogs") as VersionCatalogsExtension).named("libs")
        context(context.dependencyFactory, libs) {

            val testing = context.extensions.getByName("testing") as TestingExtension

            for ((dclJvmSuiteName, dclJvmSuite) in data.suites().get()) {
                val action: Action<JvmTestSuite> = Action { coreTestSuite ->
                    coreTestSuite.dependencies.implementation.bundle(
                        dclJvmSuite.dependencies().flatMap { it.implementation().map { it.toGradleDeps() } }.orElse(emptyList()))
                    coreTestSuite.dependencies.compileOnly.bundle(
                        dclJvmSuite.dependencies().flatMap { it.compileOnly().map { it.toGradleDeps() } }.orElse(emptyList()))
                    coreTestSuite.dependencies.runtimeOnly.bundle(
                        dclJvmSuite.dependencies().flatMap { it.runtimeOnly().map { it.toGradleDeps() } }.orElse(emptyList()))
                    coreTestSuite.dependencies.annotationProcessor.bundle(
                        dclJvmSuite.dependencies().flatMap { it.annotationProcessor().map { it.toGradleDeps() } }.orElse(emptyList()))

                    coreTestSuite.useKotlinTest()

                    for ((dclTestSuiteTargetName, dclTestSuiteTarget) in dclJvmSuite.targets().orNull ?: emptyMap()) {
                        val action: Action<JvmTestSuiteTarget> = Action { coreJvmTestSuite ->

                            val testing = dclTestSuiteTarget.testing().orNull
                            if (testing != null) {
                                context.tasks.named(LifecycleBasePlugin.CHECK_TASK_NAME) {
                                    if (testing.executesOnCheck().get()) {
                                        it.dependsOn(coreJvmTestSuite.testTask)
                                    }
                                }

                                val javaForkOptions = testing.javaForkOptions().orNull

                                if (javaForkOptions != null) {
                                    coreJvmTestSuite.testTask.configure {
                                        it.environment(javaForkOptions.environment().get())
                                    }
                                }
                            }
                        }
                        if (dclTestSuiteTargetName == dclJvmSuiteName) {
                            coreTestSuite.targets.getByName(dclTestSuiteTargetName, action)
                        } else {
                            coreTestSuite.targets.create(dclTestSuiteTargetName, action)
                        }
                    }
                }

                if (dclJvmSuiteName == "test") {
                    // the Java plugin always uses `register`
                    (testing.suites.getByName(dclJvmSuiteName) as JvmTestSuite).apply {
                        action.execute(this)
                    }
                } else {
                    testing.suites.create(dclJvmSuiteName, JvmTestSuite::class.java, action)
                }
            }
        }
    }
}
