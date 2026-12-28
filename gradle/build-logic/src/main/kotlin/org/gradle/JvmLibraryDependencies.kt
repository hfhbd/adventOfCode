package org.gradle

import org.gradle.api.artifacts.ConfigurationContainer
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.dsl.DependencyFactory

context(dependencyFactory: DependencyFactory, libs: VersionCatalog)
fun ConfigurationContainer.wire(prefix: String, dependencies: JvmLibraryDependencies) {
    named("${prefix}Api".replaceFirstChar { it.lowercase() }) {
        it.dependencies.addAllLater(dependencies.api().map { it.toGradleDeps() })
    }
    named("${prefix}CompileOnlyApi".replaceFirstChar { it.lowercase() }) {
        it.dependencies.addAllLater(dependencies.compileOnlyApi().map { it.toGradleDeps() })
    }
}

context(dependencyFactory: DependencyFactory, libs: VersionCatalog)
fun ConfigurationContainer.wire(prefix: String, dependencies: JvmComponentDependencies) {
    named("${prefix}Implementation".replaceFirstChar { it.lowercase() }) {
        it.dependencies.addAllLater(dependencies.implementation().map { it.toGradleDeps() })
    }
    named("${prefix}CompileOnly".replaceFirstChar { it.lowercase() }) {
        it.dependencies.addAllLater(dependencies.compileOnly().map { it.toGradleDeps() })
    }
    named("${prefix}RuntimeOnly".replaceFirstChar { it.lowercase() }) {
        it.dependencies.addAllLater(dependencies.runtimeOnly().map { it.toGradleDeps() })
    }
    named("${prefix}AnnotationProcessor".replaceFirstChar { it.lowercase() }) {
        it.dependencies.addAllLater(dependencies.annotationProcessor().map { it.toGradleDeps() })
    }
}

context(dependencyFactory: DependencyFactory, libs: VersionCatalog)
internal fun List<Dependency>.toGradleDeps() = map { dependency ->
    when (dependency) {
        is Dependency.StringValue -> dependencyFactory.create(dependency.value)
        is Dependency.SymbolValue -> libs.findLibrary(dependency.value.removePrefix("libs.")).get().get()

        is ExternalModuleDependency -> when (val it = dependency.artifact().get()) {
            is Artifact.StringValue -> dependencyFactory.create(it.value)
            is Artifact.SymbolValue -> dependencyFactory.create(it.value)
        }

        is ProjectDependency -> {
            val projectDependency = dependency.project().orNull
            if (projectDependency != null) {
                dependencyFactory.createProjectDependency(projectDependency)
            } else {
                dependencyFactory.createProjectDependency()
            }
        }
    }
}
