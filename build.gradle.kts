multiloader {
    setMREnvironment(mrEnvs.clientAndServer)
    setCFEnvironment(cfEnvs.both)

    configureLoaders {
        addDependency(
            dependency = getSimpleConfigLibDep("3.0"),
            isPublishDepEnabled = true
        )

        if (isFabric) {
            addDependency(
                dependency = "net.fabricmc:fabric-loader:${getDep("fabric")}"
            )
            addDependency(
                dependency = "net.fabricmc.fabric-api:fabric-api:${getDep("fabric-api")}",
                isPublishDepEnabled = true,
                isPublishDepRequired = true
            )
            addDependency(
                dependency = "com.terraformersmc:modmenu:${getDep("modmenu")}",
                repository = "maven.terraformersmc.com/releases",
                excludedModules = listOf("eu.pb4"),
                isPublishDepEnabled = true
            )
        }
    }
}
