plugins {
    // Avoid loading the same plugins multiple times across subprojects.
    idea
    alias(libs.plugins.composeHotReload) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
}

allprojects {
    tasks.matching {
        it.name in setOf(
            "idea",
            "ideaModule",
            "ideaProject",
            "ideaWorkspace",
            "openIdea",
            "cleanIdea",
            "cleanIdeaModule",
            "cleanIdeaProject",
            "cleanIdeaWorkspace",
        )
    }.configureEach {
        notCompatibleWithConfigurationCache("IDEA generation tasks need to run without configuration cache.")
    }
}

tasks.register("run") {
    group = "application"
    description = "Runs the Buscaminas console application."
    dependsOn(":composeApp:run")
}
