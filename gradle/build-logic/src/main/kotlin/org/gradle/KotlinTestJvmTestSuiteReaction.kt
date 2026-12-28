package org.gradle

import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

class KotlinTestJvmTestSuiteReaction : Reaction<KotlinTestFramework, Project> {
    override fun on(data: KotlinTestFramework, context: Project, scope: ReactionScope) {
        // val parentData = scope.ancestor(JvmTestSuite::class.java).get()
        // val kotlinVersion = data.version().orElse(KotlinTestTestToolchain.DEFAULT_VERSION)
       // parentData.testSuite.useKotlinTest(kotlinVersion)
    }
}
