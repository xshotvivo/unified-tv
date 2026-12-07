package tv.originostv.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionContractTest {
    @Test
    fun applicationIdMatchesTheR700DeliveryContract() {
        assertEquals("tv.originostv.r700", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun versionNameIsSemanticAndNonBlank() {
        val version = BuildConfig.VERSION_NAME
        assertTrue("Version name must not be blank", version.isNotBlank())
        assertTrue(
            "Version name must use MAJOR.MINOR.PATCH form",
            Regex("""^\\d+\\.\\d+\\.\\d+(?:-[A-Za-z0-9.-]+)?$""").matches(version)
        )
    }

    @Test
    fun versionCodeIsPositive() {
        assertTrue("Version code must be positive", BuildConfig.VERSION_CODE > 0)
    }
}
