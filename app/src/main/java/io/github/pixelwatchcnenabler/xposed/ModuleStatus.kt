package io.github.pixelwatchcnenabler.xposed

object ModuleStatus {
    @JvmStatic
    fun isModuleActive(): Boolean = false

    @JvmStatic
    fun getXposedVersion(): Int = -1
}
