# adventOfCode 2023

This repo contains the implementation of the puzzles from https://adventofcode.com, written in Kotlin.
The Gradle build scripts use the new [Declarative DCL](https://declarative.gradle.org).

XDL:

+ Evaluating the user build definition is very fast
+ Writing user facing definition as build author using XDLS is nice (instead of writing code)
+ builtin LSP + good IntelliJ plugin + visual editor is nice
* The new definition language needs time to understand, especially with defaults/presets, but visual editor might help a lot
* no assignment operator, looks more like Groovy than Kotlin (the standard language for Kotlin build scripts)
- Not compatible with Kotlin DSL, no soft migration possible
- No BuildModels => an extension has no parent/context relationship, context is always "Project" but should be a BuildModel to directly configure the context 
- No NDOC support, no option to get the name (key) of a map as an extension (Reaction) attached to a value, at the moment
- ReactionScope is very basic at the moment
- No safe/unsafe ApplyActions anymore, missing TaskRegistry/ProjectFeatureLayout for "safe"/stateless Reactions, currently mutable unsafe Project
- No Gradle builtins (except Providers), no Dependency/DependencyCollector/DependencyModifier support at the moment
- Facade Providers lack path to origin: https://github.com/gradle/gradle/issues/40472
