package mx.rickos.launcher
import org.junit.Assert.assertEquals
import org.junit.Test
class NavigationTest {
    @Test fun cardBounds() {
        assertEquals(0, Navigation().move(Command.LEFT, 4).index)
        assertEquals(3, Navigation(index = 3).move(Command.RIGHT, 4).index)
        assertEquals(0, Navigation(index = 7).normalized(0).index)
    }
    @Test fun tabsWrapAndReset() {
        assertEquals(Section.SETTINGS, Navigation().move(Command.PREVIOUS_TAB, 3).section)
        assertEquals(Navigation(Section.GAMES, Zone.TABS, 0), Navigation(index = 3).move(Command.NEXT_TAB, 5))
    }
    @Test fun verticalAndBack() {
        assertEquals(Zone.ACTION, Navigation().move(Command.DOWN, 5).zone)
        assertEquals(Zone.TABS, Navigation().move(Command.UP, 5).zone)
        assertEquals(Navigation(), Navigation(Section.APPS).move(Command.BACK, 4))
    }
}
