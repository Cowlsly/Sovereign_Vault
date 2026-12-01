package com.cowlsly.sovereignvault.integration

import org.junit.Assert.assertEquals
import org.junit.Test
import com.cowlsly.sovereignvault.integration.VerdroneCompanion as V

class VerdroneCompanionTest {
    @Test fun canonicalApplicationId() = assertEquals("com.cowlsly.verdrone", V.PACKAGE_NAME)
    @Test fun unsupportedApi() = assertEquals(V.Availability.UNSUPPORTED_ANDROID, V.classify(29, true, true))
    @Test fun invisiblePackage() = assertEquals(V.Availability.NOT_VISIBLE, V.classify(30, false, null))
    @Test fun disabledPackage() = assertEquals(V.Availability.DISABLED, V.classify(35, true, false))
    @Test fun visiblePackage() = assertEquals(V.Availability.AVAILABLE, V.classify(35, true, true))
    @Test fun unknownVisibility() = assertEquals(V.Availability.UNKNOWN, V.classify(35, null, null))
    @Test fun unknownEnabledState() = assertEquals(V.Availability.UNKNOWN, V.classify(35, true, null))
}
