package mx.rickos.launcher
import org.junit.Assert.*
import org.junit.Test
class PlatformCaseStyleTest {
    @Test fun allPlatformsHavePositiveDistinctStyles() {
        val styles = GamePlatform.entries.map(PlatformCaseStyle::forPlatform)
        assertTrue(styles.all { it.ratio > 0 })
        assertEquals(GamePlatform.entries.size, styles.distinct().size)
    }
    @Test fun retailShapes() {
        assertTrue(PlatformCaseStyle.forPlatform(GamePlatform.SWITCH).ratio < PlatformCaseStyle.forPlatform(GamePlatform.PS2).ratio)
        assertTrue(PlatformCaseStyle.forPlatform(GamePlatform.PSP).ratio < 1)
        assertTrue(PlatformCaseStyle.forPlatform(GamePlatform.DS).ratio > 1)
        assertTrue(PlatformCaseStyle.forPlatform(GamePlatform.THREE_DS).ratio > 1)
    }
    @Test fun platformBranding() {
        assertEquals(Branding.CORNER, PlatformCaseStyle.forPlatform(GamePlatform.SWITCH).branding)
        assertEquals(Branding.TOP, PlatformCaseStyle.forPlatform(GamePlatform.PS2).branding)
        assertEquals(Branding.LEFT, PlatformCaseStyle.forPlatform(GamePlatform.DS).branding)
        assertEquals(Branding.RIGHT, PlatformCaseStyle.forPlatform(GamePlatform.THREE_DS).branding)
    }
}
