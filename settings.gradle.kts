rootProject.name = "deploy-bot"

includeBuild("gitlab-adapter-service") {
    name = "gitlab-adapter-service"
}

includeBuild("gitlab-auth-service") {
    name = "gitlab-auth-service"
}

includeBuild("llm-intent-processor") {
    name = "llm-intent-processor"
}

includeBuild("release-management-service") {
    name = "release-management-service"
}

includeBuild("telegram-adapter-service") {
    name = "telegram-adapter-service"
}
