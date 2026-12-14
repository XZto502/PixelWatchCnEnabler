package io.github.pixelwatchcnenabler.policy

object ScopePolicy {
    enum class TargetKind {
        SELF,
        SYSTEM_SERVER,
        GOOGLE_OR_WEAR_APP,
    }

    fun classify(packageName: String, selfPackageName: String): TargetKind =
        when (packageName) {
            selfPackageName -> TargetKind.SELF
            "android" -> TargetKind.SYSTEM_SERVER
            else -> TargetKind.GOOGLE_OR_WEAR_APP
        }
}
