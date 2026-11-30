package com.example.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.WbbseSubject
import kotlin.math.ceil

/**
 * Lightweight, zero-allocation 2D Pixel Art Compose Canvas Icon System for EduAI Class 10.
 * Renders crisp 12x12 pixel-art sprites for all 7 WBBSE subjects and every major app tool/option
 * using our Psychological Color Palette (#0F172A, #1E293B, #F8FAFC, #3B82F6, #F59E0B, #EF4444, #10B981).
 */
@Immutable
data class PixelSprite(
    val rows: List<String>,
    val palette: Map<Char, Color>
)

private val BasePixelPalette: Map<Char, Color> = mapOf(
    'K' to Color(0xFF090E1A), // Deep outline ink
    'N' to Color(0xFF0F172A), // Deep Navy
    'S' to Color(0xFF1E293B), // Dark Slate
    'D' to Color(0xFF334155), // Slate Border
    'W' to Color(0xFFF8FAFC), // Off-White highlight
    'P' to Color(0xFFE2E8F0), // Paper light
    'M' to Color(0xFF94A3B8), // Muted silver
    'B' to Color(0xFF3B82F6), // Royal Blue (Study / Chat)
    'L' to Color(0xFF93C5FD), // Light Sky Blue
    'C' to Color(0xFF38BDF8), // Lab Cyan
    'I' to Color(0xFF1D4ED8), // Deep Royal Blue
    'A' to Color(0xFFF59E0B), // Warm Amber (Quiz / Routine)
    'Y' to Color(0xFFFDE047), // Bright Gold Spark
    'O' to Color(0xFFD97706), // Deep Amber
    'R' to Color(0xFFEF4444), // Coral Red (Brahmastra / VVI)
    'H' to Color(0xFFFCA5A5), // Soft Coral Highlight
    'X' to Color(0xFFB91C1C), // Deep Crimson
    'G' to Color(0xFF10B981), // Emerald Green (Map / Progress)
    'E' to Color(0xFF6EE7B7), // Bright Mint
    'F' to Color(0xFF047857), // Deep Forest Emerald
    'V' to Color(0xFFA78BFA), // Soft Violet
    'T' to Color(0xFF7C3AED)  // Deep Violet
)

enum class PixelToolIcon(val sprite: PixelSprite) {
    // --- All 7 WBBSE Subjects ---
    SUBJECT_BENGALI(
        // Coral-red Bengali literature book + golden fountain quill
        PixelSprite(
            rows = listOf(
                "........KK..",
                ".KKKKKKKYYK.",
                "KRRRRRRKAK..",
                "KRWWWWWKAK..",
                "KRWKKKKKK...",
                "KRWPPPKRKK..",
                "KRWKKKKRPK..",
                "KRWPPPKRPK..",
                "KRWYYPKRPK..",
                "KRRRRRRXPK..",
                ".KKKKKKKK...",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    SUBJECT_ENGLISH(
        // Royal Blue hardcover English textbook with golden 'A' emblem
        PixelSprite(
            rows = listOf(
                "..KKKKKKKK..",
                ".KBBBBBBBBK.",
                ".KBLWYYWLBK.",
                ".KBBYWWYBBK.",
                ".KBBYYYYBBK.",
                ".KBBYWWYBBK.",
                ".KBBYBBYBBK.",
                ".KBBBBBBBBK.",
                ".KIIIIIIIIK.",
                ".KPPPPPPPPK.",
                "..KKKKKKKK..",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    SUBJECT_MATH(
        // Royal Blue + Sky calculator / geometry pad with crisp + - x / pixels
        PixelSprite(
            rows = listOf(
                ".KKKKKKKKKK.",
                "KBBBBBBBBBBK",
                "KBCCCCCCCCBK",
                "KBCWWWWWWCBK",
                "KBBBBBBBBBBK",
                "KBWAKBBBWAK.",
                "KBAAKBBBGAK.",
                "KBWAKBBBWAK.",
                "KBRRKBBBYGK.",
                "KIIIIIIIIIIK",
                ".KKKKKKKKKK.",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    SUBJECT_PHYSICAL_SCIENCE(
        // Glowing Cyan Erlenmeyer lab flask with emerald bubbles
        PixelSprite(
            rows = listOf(
                "....KKKK....",
                "...KWWWWK...",
                "....KCCK....",
                "....KCCK....",
                "...KCWWCK...",
                "..KCCGGCCK..",
                ".KCCGEEGCCK.",
                ".KCGGWWGGCK.",
                "KCCGGGGGGCCK",
                "KBBBBBBBBBBK",
                ".KKKKKKKKKK.",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    SUBJECT_LIFE_SCIENCE(
        // Emerald botanical leaf with crisp central vein & glowing dew cell
        PixelSprite(
            rows = listOf(
                "......KKKKK.",
                "....KKGEEEGK",
                "...KGGEEGGGK",
                "..KGGEWWGGK.",
                ".KGGGWWGGGK.",
                ".KGGWGGGGK..",
                ".KGFWGGGK...",
                "..KFFWFFK...",
                "..KKFFKK....",
                ".KFFK.......",
                ".KKK........",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    SUBJECT_HISTORY(
        // Warm Amber historical parchment scroll & heritage column seal
        PixelSprite(
            rows = listOf(
                ".KKKKKKKKK..",
                "KAAAYYYAAAK.",
                ".KPPPPPPPK..",
                ".KPWWWWPPK..",
                ".KPWKKWPPK..",
                ".KPWWWWPPK..",
                ".KPWKKRPPK..",
                ".KPWWWRRPK..",
                ".KPPPPPPPK..",
                "KOOAAAAOOOK.",
                ".KKKKKKKKK..",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    SUBJECT_GEOGRAPHY(
        // Emerald & Royal Blue 2D Pixel Globe on gold meridian stand
        PixelSprite(
            rows = listOf(
                "...KKKKKK...",
                "..KBBGGGBK..",
                ".KBBGEEEBBK.",
                ".KBGEEGBBBK.",
                ".KBBGGGBGGK.",
                ".KBBBBBGEEK.",
                "..KBBBGGGK..",
                "...KKKKKK...",
                "....KAAK....",
                "..KKAAAAKK..",
                "..KKKKKKKK..",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),

    // --- Main Navigation & Core App Tools ---
    CHAT_TUTOR(
        // Royal Blue pixel chat bubble with glowing amber AI spark
        PixelSprite(
            rows = listOf(
                ".KKKKKKKKKK.",
                "KBBBBBBBBBBK",
                "KBLWWWWWWLBK",
                "KBWBBYYBBWBK",
                "KBWBYYYYBWBK",
                "KBWBBYYBBWBK",
                "KBBBBBBBBBBK",
                "KIIIIIIIIIIK",
                ".KKKBBBBKKK.",
                "...KBBKK....",
                "...KKK......",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    SUBJECTS_LIBRARY(
        // Stacked colorful pixel textbooks (Royal Blue, Warm Amber, Emerald)
        PixelSprite(
            rows = listOf(
                ".KKKKKKKKKK.",
                "KBBBBBBBBBBK",
                "KBWPPPPPPWBK",
                ".KKKKKKKKKK.",
                "KAAAAAAAAAAK",
                "KAWPPPPPPWAK",
                ".KKKKKKKKKK.",
                "KGGGGGGGGGGK",
                "KGWPPPPPPWGK",
                ".KKKKKKKKKK.",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    EXAMS_QUIZ(
        // Warm Amber exam clipboard with emerald checkmark
        PixelSprite(
            rows = listOf(
                "...KKKKKK...",
                ".KKAAAAAAKK.",
                "KAAWWWWWWAAK",
                "KAWPPPPPPWAK",
                "KAWPGGPPPWAK",
                "KAWPGGPPPWAK",
                "KAWPPGGGGWAK",
                "KAWPPGGPPWAK",
                "KAWPPPPPPWAK",
                "KOOOOOOOOOOK",
                ".KKKKKKKKKK.",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    TOPPER_CROWN(
        // Golden Warm Amber crown with coral & emerald jewels
        PixelSprite(
            rows = listOf(
                "............",
                ".KK..KK..KK.",
                "KYYKKYYKKYYK",
                "KAAYYAAYYAAK",
                "KAARAAAGAAAK",
                "KAAAAAAAAAAK",
                "KAAYAYAYAAAK",
                "KOOOOOOOOOOK",
                ".KKKKKKKKKK.",
                "............",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    MODEL_HUB_SETTINGS(
        // AI Neural Microchip / Settings core in Royal Blue & Emerald pins
        PixelSprite(
            rows = listOf(
                "...K.KK.K...",
                "..KKKKKKKK..",
                ".KSSSSSSSSK.",
                "KKSBBBBBBSSK",
                ".KSBCCCCBSK.",
                "KKSBCWWCBSKK",
                ".KSBGGGGSSK.",
                "KKSBBBBBBSSK",
                ".KSSSSSSSSK.",
                "..KKKKKKKK..",
                "...K.KK.K...",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    SMART_LEARNING(
        // Glowing golden idea bulb with Royal Blue scholar cap base
        PixelSprite(
            rows = listOf(
                "...KKKKKK...",
                "..KYYYYYYK..",
                ".KYYWWWWYYK.",
                ".KYYWAAWYYK.",
                ".KYYYYYYYYK.",
                "..KYYYYYYK..",
                "...KAAAAK...",
                "...KBBBBK...",
                "...KIIIIK...",
                "....KKKK....",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    FAST_LEARNING(
        // Pixel Rocket launching with Warm Amber & Coral Red flame
        PixelSprite(
            rows = listOf(
                ".....KK.....",
                "....KWWK....",
                "...KWBBWK...",
                "...KBCCBK...",
                "..KBBWWBBK..",
                "..KBBBBBBK..",
                ".KRBBBBBBK..",
                ".KRRIIIIKK..",
                "..KKYAAKK...",
                "...KYYYK....",
                "....KRK.....",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    BRAHMASTRAM_VVI(
        // Coral Red flaming Sure-Shot target / VVI flame badge
        PixelSprite(
            rows = listOf(
                ".....KK.....",
                "....KRRK....",
                "...KRYYRK...",
                "..KRRYYRRK..",
                ".KRRWYYWRRK.",
                ".KRRAYYARRK.",
                ".KRRAAAAARK.",
                "..KRRRRRRK..",
                "..KXXRRXXK..",
                "...KKKKKK...",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    MAP_POINTING(
        // Emerald Green folded India map with Coral Red location pin
        PixelSprite(
            rows = listOf(
                ".....KKK....",
                "....KRRRK...",
                "....KRWRK...",
                "..KKKRRKKK..",
                ".KGGGKFFGGK.",
                ".KGEGKFGEGK.",
                ".KGGGKFGGGK.",
                ".KGEGKFGEGK.",
                ".KGGGKFGGGK.",
                ".KFFFKFFFFK.",
                "..KKKKKKKK..",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    DAILY_ROUTINE(
        // Warm Amber calendar with glowing Emerald check & streak dots
        PixelSprite(
            rows = listOf(
                "..KK....KK..",
                ".KKKKKKKKKK.",
                "KAAAAAAAAAAK",
                "KOOOOOOOOOOK",
                "KPPPPPPPPPPK",
                "KPWWGWWGWWPK",
                "KPWGWGWGWPPK",
                "KPWWGGWWGGPK",
                "KPWPPPPPPWPK",
                "KPPPPPPPPPPK",
                ".KKKKKKKKKK.",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    RAPID_FIRE(
        // Warm Amber + Gold lightning bolt speed booster
        PixelSprite(
            rows = listOf(
                "......KKKK..",
                ".....KYYYK..",
                "....KYYYK...",
                "...KYYAAK...",
                "..KYYAAAAK..",
                ".KYYYYYAAK..",
                "..KKKKYAAK..",
                ".....KYYK...",
                "....KYYK....",
                "...KAAK.....",
                "...KKK......",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    STEP_BY_STEP(
        // Ascending Royal Blue, Emerald & Amber pixel steps with spark
        PixelSprite(
            rows = listOf(
                "........KK..",
                ".......KYYK.",
                ".......KKKK.",
                "......KGGGK.",
                "......KGGGK.",
                "....KKKGGGK.",
                "...KAAKGGGK.",
                "...KAAKGGGK.",
                ".KKKAAKGGGK.",
                "KBBKAAKGGGK.",
                "KKKKKKKKKKK.",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    MIND_MAP(
        // Connected pixel flowchart nodes (Royal Blue, Amber, Emerald)
        PixelSprite(
            rows = listOf(
                "....KKKK....",
                "...KBBBBK...",
                "...KBWWBK...",
                "....KKKK....",
                "..KK.KK.KK..",
                ".KK..KK..KK.",
                "KAAK.KK.KGGK",
                "KAAK.KK.KGGK",
                ".KK.KRRK.KK.",
                "....KRRK....",
                "....KKKK....",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    MEDIA_VAULT(
        // Pixel gallery & PDF folder in Royal Blue & Emerald mountain preview
        PixelSprite(
            rows = listOf(
                ".KKKKK......",
                "KBBBBKKKKKK.",
                "KBBBBBBBBBBK",
                "KBPWWYYWWPBK",
                "KBPWPPPPWPBK",
                "KBPWGGPPWPBK",
                "KBPGGGGGGPBK",
                "KBGGGGGGGGGK",
                "KIIIIIIIIIIK",
                ".KKKKKKKKKK.",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    RECOVERY_KEY(
        // Warm Amber golden key + Emerald security shield spark
        PixelSprite(
            rows = listOf(
                "..KKKK......",
                ".KYYYYK.....",
                "KYYWWYYK....",
                "KYYKKYYKKKK.",
                ".KYYYYAAAAAK",
                "..KKKK..KAK.",
                "........KAK.",
                ".......KAAK.",
                "........KK..",
                "............",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    DATE_STUDY_START(
        // Royal Blue & Emerald Play-Countdown Badge
        PixelSprite(
            rows = listOf(
                "..KKKKKKKK..",
                ".KBBBBBBBBK.",
                "KBBWBBBBBBBK",
                "KBBWWBBBBBBK",
                "KBBWWWBBBBBK",
                "KBBWWWWBBBBK",
                "KBBWWWBBBBBK",
                "KBBWWBBBBBBK",
                "KBBWBBBBGGGK",
                ".KBBBBBGEEK.",
                "..KKKKKKKK..",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    AUDIO_PODCAST(
        // Emerald Green pixel headphones with warm amber ear cushions
        PixelSprite(
            rows = listOf(
                "...KKKKKK...",
                "..KGGGGGGK..",
                ".KGK....KGK.",
                ".KGK....KGK.",
                "KAAK....KAAK",
                "KAYK....KAYK",
                "KAAK....KAAK",
                "KGGK....KGGK",
                ".KK......KK.",
                "............",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    GRAMMAR_LAB(
        // Royal Blue & Amber language badge (A <-> অ)
        PixelSprite(
            rows = listOf(
                ".KKKKKKKKKK.",
                "KBBBBBBBBBBK",
                "KBWWKBBAAABK",
                "KBWKWBBAWABK",
                "KBWWWBBAAABK",
                "KBWKWBBAWABK",
                "KBBBBBBBBBBK",
                "KBBGGGGGGGBK",
                "KIIIIIIIIIIK",
                ".KKKKKKKKKK.",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    WRITING_STUDIO(
        // Crisp notebook + golden pencil
        PixelSprite(
            rows = listOf(
                ".......KKK..",
                ".KKKKKKYYYK.",
                "KPPPPPKAAK..",
                "KPWWWKAAK...",
                "KPWWKAAKPK..",
                "KPWKAAKPPK..",
                "KPWWKKPPPK..",
                "KPWWPPPPPK..",
                "KPPPPPPPPK..",
                ".KKKKKKKK...",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    DIAGRAM_LAB(
        // Cyan blueprint microscope / labeled diagram card
        PixelSprite(
            rows = listOf(
                ".KKKKKKKKKK.",
                "KBBBBBBBBBBK",
                "KBCWWCCWWCBK",
                "KBCWGGGGWCBK",
                "KBCWGEGGWCBK",
                "KBCWGGGGWCBK",
                "KBCWWCCWWCBK",
                "KBRRCCCCAAK.",
                "KIIIIIIIIIIK",
                ".KKKKKKKKKK.",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    MATH_SOLVER(
        // Right triangle & golden compass square
        PixelSprite(
            rows = listOf(
                "..KK........",
                "..KCK.......",
                "..KCCK......",
                "..KCWCK.....",
                "..KCCWCK....",
                "..KCCCWCK...",
                "..KCCCCWCK..",
                "..KCCAAWCCK.",
                "..KCCCCCCCCK",
                "..KKKKKKKKKK",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    AI_VIVA(
        // Royal Blue studio mic with emerald voice wave
        PixelSprite(
            rows = listOf(
                "....KKKK....",
                "...KBBBBK...",
                "...KBCCBK...",
                ".G.KBWWBK.G.",
                "G..KBBBBK..G",
                ".G..KKKK..G.",
                "..KK....KK..",
                "...KKKKKK...",
                ".....KK.....",
                "...KKKKKK...",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    CONFUSION_CLEANER(
        // Dual comparison arrows (Royal Blue <-> Warm Amber)
        PixelSprite(
            rows = listOf(
                "......KK....",
                ".....KBBK...",
                ".KKKKBBBBK..",
                ".KBBBBBBBBK.",
                ".....KBBK...",
                "......KK....",
                "....KK......",
                "...KAAK.....",
                "..KAAAAKKKK.",
                ".KAAAAAAAAK.",
                "...KAAK.....",
                "....KK......"
            ),
            palette = BasePixelPalette
        )
    ),
    POCKET_BOOK(
        // Compact pocket formula handbook with bookmark ribbon
        PixelSprite(
            rows = listOf(
                "..KKKKKKKK..",
                ".KGGGGGGGGK.",
                ".KGWPPPPWGK.",
                ".KGWKKKKWGK.",
                ".KGWPPPPWGK.",
                ".KGWKKKKWGK.",
                ".KGGGGGGGGK.",
                ".KFFFFFFFFK.",
                "...KRRK.....",
                "...KR.K.....",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    PDF_DOCUMENT(
        // Coral Red PDF sheet with white corner fold
        PixelSprite(
            rows = listOf(
                "..KKKKKK....",
                ".KPPPPPPKK..",
                ".KPWWWWPPPK.",
                ".KPRRRRRRPK.",
                ".KPRWWRWWPK.",
                ".KPRRRRRRPK.",
                ".KPWWWWWWPK.",
                ".KPWWKKWWPK.",
                ".KPPPPPPPPK.",
                "..KKKKKKKK..",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    VOICE_MIC(
        // Crisp pixel microphone
        PixelSprite(
            rows = listOf(
                "....KKKK....",
                "...KRRRK....",
                "...KRHRK....",
                "...KRRRK....",
                "...KRRRK....",
                "..K.KKKK.K..",
                "..K......K..",
                "...KKKKKK...",
                ".....KK.....",
                "...KKKKKK...",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    CAMERA_SCAN(
        // Pixel camera with Royal Blue glowing lens
        PixelSprite(
            rows = listOf(
                "....KKKK....",
                ".KKKKKKKKKK.",
                "KSSSSSSSSSSK",
                "KSSKKKKKKSSK",
                "KSKBBCCBBSK.",
                "KSKBCWWCBSK.",
                "KSKBBBBBBKSK",
                "KSSKKKKKKSSK",
                "KSSSSSSSSSSK",
                ".KKKKKKKKKK.",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    GALLERY_IMAGE(
        // Pixel landscape photo card
        PixelSprite(
            rows = listOf(
                ".KKKKKKKKKK.",
                "KBBBBBBBBBBK",
                "KBBYYBBBBBBK",
                "KBBYYBBGGBBK",
                "KBBBBGGGGGBK",
                "KBBGGGGGGGBK",
                "KBGGGGGGGGGK",
                "KFFFFFFFFFFK",
                ".KKKKKKKKKK.",
                "............",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    STREAK_FLAME(
        // Warm Amber + Coral Red pixel flame
        PixelSprite(
            rows = listOf(
                ".....KK.....",
                "....KRRK....",
                "...KRRRK....",
                "..KRRARRK...",
                ".KRRAAARRK..",
                ".KRAAYAAARK.",
                ".KRAAYYAARK.",
                "..KAAYYAAK..",
                "..KAAAAAAK..",
                "...KKKKKK...",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    SCORE_CHART(
        // Emerald Green ascending bar chart
        PixelSprite(
            rows = listOf(
                "............",
                "........KKK.",
                "........KGEK",
                "....KKK.KGGK",
                "....KBBKKGGK",
                "....KBBKKGGK",
                ".KKKKBBKKGGK",
                ".KAAKBBKKGGK",
                ".KAAKBBKKGGK",
                "KKKKKKKKKKKK",
                "............",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    FEYNMAN_TEACH(
        // Royal Blue chalkboard with glowing gold lightbulb spark (Feynman Mode: Teach AI)
        PixelSprite(
            rows = listOf(
                ".KKKKKKKKKK.",
                "KBBBBYYBBBBK",
                "KBBYYYYYYBBK",
                "KBBYYWWYYBBK",
                "KBBBYYYYBBBK",
                "KBBBBAAABBBK",
                "KBWWKAAKWWBK",
                "KBBGGBBGGBBK",
                "KIIIIIIIIIIK",
                ".KKKKKKKKKK.",
                "...K....K...",
                "..KK....KK.."
            ),
            palette = BasePixelPalette
        )
    ),
    AUTO_REVISION(
        // Emerald Green + Warm Amber spaced-repetition 1-3-7 cycle ring
        PixelSprite(
            rows = listOf(
                "...KKKKKK...",
                "..KGGGGGGK..",
                ".KGEEKKGGEK.",
                "KGEKK..KKEGK",
                "KGK.KAAK.KGK",
                "KAK.KYYK.KAK",
                "KAK.KAAK.KAK",
                "KGEK....KGGK",
                ".KGGKKKKEGK.",
                "..KGGGGGGK..",
                "...KKKKKK...",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    BOARD_EXAMINER(
        // WBBSE answer sheet with Coral Red examiner pen & Emerald check
        PixelSprite(
            rows = listOf(
                ".KKKKKKKK...",
                "KWWWWWWWWK..",
                "KWKKKKWWWK..",
                "KWWWWWWRRK..",
                "KWKKWWWRRKK.",
                "KWWGWWWRWKK.",
                "KWGWGGKRPK..",
                "KWWGGKRRK...",
                "KWWWWKRK....",
                "KPPPPPPK....",
                ".KKKKKKK....",
                "............"
            ),
            palette = BasePixelPalette
        )
    ),
    SHORT_MASTER_TARGET(
        // Golden Trophy + Royal Blue & Coral Red Bullseye Target for Short Master
        PixelSprite(
            rows = listOf(
                "..KKKKKKKK..",
                ".KYYYYYYYYK.",
                "KAKBBBBBBKAK",
                "KAKBWWWWBKAK",
                ".KKBWRRWBKK.",
                "..KBWRRWBK..",
                "..KBBWWBBK..",
                "...KAAAAK...",
                "....KAAK....",
                "..KKYYYYKK..",
                ".KOOOOOOOOOK",
                "..KKKKKKKK.."
            ),
            palette = BasePixelPalette
        )
    ),
    CRAFTING_QUILL(
        // Golden-Emerald Pixel Art Feather Quill + Royal Parchment Craft Icon
        PixelSprite(
            rows = listOf(
                ".......KKKK.",
                "......KYYEEK",
                ".....KYYGGEK",
                ".KKKKKYGGGK.",
                "KWWWWKYGGK..",
                "KWBBWKYAK...",
                "KWWWWKAK....",
                "KWBBKAKPK...",
                "KWWKAKWPK...",
                "KWWKKWWPK...",
                ".KKKKKKPK...",
                "..KKKKKK...."
            ),
            palette = BasePixelPalette
        )
    )
}

fun WbbseSubject.toPixelToolIcon(): PixelToolIcon = when (this) {
    WbbseSubject.BENGALI -> PixelToolIcon.SUBJECT_BENGALI
    WbbseSubject.ENGLISH -> PixelToolIcon.SUBJECT_ENGLISH
    WbbseSubject.MATHEMATICS -> PixelToolIcon.SUBJECT_MATH
    WbbseSubject.PHYSICAL_SCIENCE -> PixelToolIcon.SUBJECT_PHYSICAL_SCIENCE
    WbbseSubject.LIFE_SCIENCE -> PixelToolIcon.SUBJECT_LIFE_SCIENCE
    WbbseSubject.HISTORY -> PixelToolIcon.SUBJECT_HISTORY
    WbbseSubject.GEOGRAPHY -> PixelToolIcon.SUBJECT_GEOGRAPHY
}

@Composable
fun PixelArtSubjectIcon(
    subject: WbbseSubject,
    contentDescription: String? = subject.englishName,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    PixelArtToolIcon(
        tool = subject.toPixelToolIcon(),
        contentDescription = contentDescription,
        size = size,
        modifier = modifier
    )
}

@Composable
fun PixelArtToolIcon(
    tool: PixelToolIcon,
    contentDescription: String? = null,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val sprite = tool.sprite
    val semanticModifier = if (contentDescription != null) {
        modifier.semantics {
            this.contentDescription = contentDescription
            this.role = Role.Image
        }
    } else {
        modifier
    }

    Canvas(modifier = semanticModifier.size(size)) {
        val rowCount = sprite.rows.size
        if (rowCount == 0) return@Canvas
        val colCount = sprite.rows.first().length
        if (colCount == 0) return@Canvas

        val cellW = this.size.width / colCount.toFloat()
        val cellH = this.size.height / rowCount.toFloat()
        // Slightly ceil pixel rect dimensions to prevent sub-pixel hairline seams
        val drawW = ceil(cellW + 0.35f)
        val drawH = ceil(cellH + 0.35f)

        for (r in 0 until rowCount) {
            val row = sprite.rows[r]
            val y = r * cellH
            for (c in 0 until colCount) {
                val ch = row[c]
                if (ch == '.' || ch == ' ') continue
                val color = sprite.palette[ch] ?: continue
                drawRect(
                    color = color,
                    topLeft = Offset(c * cellW, y),
                    size = Size(drawW, drawH)
                )
            }
        }
    }
}
