# adventOfCode 2023

This repo contains the implementation of the puzzles from https://adventofcode.com, written in Kotlin.
The Gradle build scripts use the new [Declarative DCL](https://declarative.gradle.org).

XDL:

- No BuildModels => extension has no parent/context relationship, context is always "Project" but should be a BuildModel to directly configure the target 
- No NDOC support, no option to get the name (key) of a map as an extension (Reaction) attached to a value, at the moment
- Not compatible with Kotlin DSL, no soft migration
- ReactionScope is very basic at the moment
- No safe/unsafe ApplyActions, only Project
- Custom language needs time to understand, especially with defaults/presets
- No DependencyModifier support at the moment
