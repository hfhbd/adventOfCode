# adventOfCode 2023

This repo contains the implementation of the puzzles from https://adventofcode.com, written in Kotlin.
The Gradle build scripts use the new [Declarative DCL](https://declarative.gradle.org).

XDL:

- No BuildModels => extension has no parent relationship, context is "Project" but should be a BuildModel
- No NDOC support, no option to get the name of map as an extension attached to a value
- Not compatible with Kotlin DSL, no soft migration
- ReactionScope is very basic
- No safe/unsafe ApplyActions, only Project
- Custom language needs time to understand, especially with defaults/presets
- No DependencyModifier support
