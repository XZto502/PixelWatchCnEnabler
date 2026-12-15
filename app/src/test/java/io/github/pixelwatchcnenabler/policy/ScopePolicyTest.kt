package io.github.pixelwatchcnenabler.policy

import org.junit.Assert.assertEquals
import org.junit.Test

class ScopePolicyTest {
    @Test
    fun classifiesSelfSystemAndTargetApps() {
        val self = "io.github.xzto502.pixelwatchcnenabler"
        assertEquals(ScopePolicy.TargetKind.SELF, ScopePolicy.classify(self, self))
        assertEquals(ScopePolicy.TargetKind.SYSTEM_SERVER, ScopePolicy.classify("android", self))
        assertEquals(ScopePolicy.TargetKind.GOOGLE_OR_WEAR_APP, ScopePolicy.classify("com.google.android.gms", self))
        assertEquals(
            ScopePolicy.TargetKind.GOOGLE_OR_WEAR_APP,
            ScopePolicy.classify("com.google.android.apps.wear.companion", self),
        )
    }
}
