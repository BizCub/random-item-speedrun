multiloader {
    setMREnvironment(mrEnvs.clientAndServer)
    setCFEnvironment(cfEnvs.both)

    configureLoaders {
        addDependency(
            dependency = getSimpleConfigLibDep(),
            isPublishDepEnabled = true
        )

        if (isFabric) {
            addDependency(
                dependency = getFabricApiDep(),
                isPublishDepEnabled = true,
                isPublishDepRequired = true
            )
            addDependency(
                dependency = getModMenuDep(),
                isPublishDepEnabled = true
            )
        }
    }
}
