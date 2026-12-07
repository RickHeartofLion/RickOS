package mx.rickos.launcher

enum class Section(val label: String) { HOME("Inicio"), GAMES("Juegos"), APPS("Aplicaciones"), SETTINGS("Ajustes") }
enum class Zone { TABS, CARDS, ACTION }
enum class Command { LEFT, RIGHT, UP, DOWN, CONFIRM, BACK, PREVIOUS_TAB, NEXT_TAB }
data class Navigation(val section: Section = Section.HOME, val zone: Zone = Zone.CARDS, val index: Int = 0) {
    fun normalized(count: Int): Navigation = copy(index = index.coerceIn(0, (count - 1).coerceAtLeast(0)))
    fun move(command: Command, count: Int): Navigation {
        val current = normalized(count)
        fun switch(delta: Int): Navigation = Navigation(Section.entries[(section.ordinal + delta + Section.entries.size) % Section.entries.size], Zone.TABS, 0)
        return when (command) {
            Command.PREVIOUS_TAB -> switch(-1)
            Command.NEXT_TAB -> switch(1)
            Command.LEFT -> if (zone == Zone.TABS) switch(-1) else if (zone == Zone.CARDS) current.copy(index = (current.index - 1).coerceAtLeast(0)) else current
            Command.RIGHT -> if (zone == Zone.TABS) switch(1) else if (zone == Zone.CARDS) current.copy(index = (current.index + 1).coerceAtMost((count - 1).coerceAtLeast(0))) else current
            Command.UP -> when (zone) { Zone.ACTION -> current.copy(zone = Zone.CARDS); Zone.CARDS -> current.copy(zone = Zone.TABS); Zone.TABS -> current }
            Command.DOWN -> when (zone) { Zone.TABS -> current.copy(zone = Zone.CARDS); Zone.CARDS -> current.copy(zone = Zone.ACTION); Zone.ACTION -> current }
            Command.CONFIRM -> if (zone == Zone.TABS) current.copy(zone = Zone.CARDS) else current
            Command.BACK -> if (section != Section.HOME) Navigation() else current.copy(zone = Zone.CARDS)
        }
    }
}
