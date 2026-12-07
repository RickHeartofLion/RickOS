package mx.rickos.launcher

// Ratios are width / height; common retail case variants, not exact dimensions.
enum class GamePlatform { SWITCH, PS2, PSP, DS, THREE_DS }
enum class Branding { CORNER, TOP, LEFT, RIGHT }
data class CaseStyle(val ratio: Float, val shell: Long, val edge: Long, val band: Long,
                     val ink: Long, val label: String, val branding: Branding)
object PlatformCaseStyle {
    fun forPlatform(platform: GamePlatform): CaseStyle = when (platform) {
        GamePlatform.SWITCH -> CaseStyle(.62f, 0xFFB3BAC0, 0xFF646A73, 0xFFE60012, 0xFFFFFFFF, "NINTENDO\nSWITCH", Branding.CORNER)
        GamePlatform.PS2 -> CaseStyle(.72f, 0xFF214EAA, 0xFF132858, 0xFF101014, 0xFFFFFFFF, "PlayStation 2", Branding.TOP)
        GamePlatform.PSP -> CaseStyle(.59f, 0xFFD0D2D4, 0xFF6C7177, 0xFF111115, 0xFFFFFFFF, "PSP", Branding.TOP)
        GamePlatform.DS -> CaseStyle(1.07f, 0xFF313337, 0xFF101113, 0xFFF1F1F1, 0xFF202124, "NINTENDO DS", Branding.LEFT)
        GamePlatform.THREE_DS -> CaseStyle(1.08f, 0xFFF2F2EF, 0xFF96999B, 0xFFF9F9F9, 0xFF252525, "NINTENDO 3DS", Branding.RIGHT)
    }
}
