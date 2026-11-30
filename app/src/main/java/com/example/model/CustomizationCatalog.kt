package com.example.model

import androidx.compose.ui.graphics.Color

enum class CustomizationCategory(val label: String) {
    BODY("Corpo"),
    MANE("Crina"),
    HAT("Chapéu"),
    WINGS("Asas"),
    TRAIL("Brilho")
}

sealed interface CustomizationItem {
    val id: String
    val name: String
    val price: Int
    val category: CustomizationCategory
}

data class UnicornBodyOption(
    override val id: String,
    override val name: String,
    override val price: Int,
    val bodyColor: Color,
    val shadeColor: Color,
    val bellyColor: Color,
    val cheekColor: Color
) : CustomizationItem {
    override val category = CustomizationCategory.BODY
}

data class UnicornManeOption(
    override val id: String,
    override val name: String,
    override val price: Int,
    val colors: List<Color>
) : CustomizationItem {
    override val category = CustomizationCategory.MANE
}

enum class HatStyle {
    NONE,
    CROWN,
    WIZARD,
    STAR_BOW,
    HALO
}

data class UnicornHatOption(
    override val id: String,
    override val name: String,
    override val price: Int,
    val style: HatStyle,
    val primaryColor: Color,
    val accentColor: Color
) : CustomizationItem {
    override val category = CustomizationCategory.HAT
}

enum class WingStyle {
    NONE,
    ANGEL,
    BUTTERFLY,
    COSMIC
}

data class UnicornWingsOption(
    override val id: String,
    override val name: String,
    override val price: Int,
    val style: WingStyle,
    val primaryColor: Color,
    val secondaryColor: Color
) : CustomizationItem {
    override val category = CustomizationCategory.WINGS
}

enum class TrailStyle {
    SOFT_GLOW,
    STAR_DUST,
    RAINBOW_RIBBON,
    GALAXY_COMET
}

data class UnicornTrailOption(
    override val id: String,
    override val name: String,
    override val price: Int,
    val style: TrailStyle,
    val colors: List<Color>
) : CustomizationItem {
    override val category = CustomizationCategory.TRAIL
}

data class UnicornLoadout(
    val bodyId: String = "body_snow",
    val maneId: String = "mane_rainbow",
    val hatId: String = "hat_none",
    val wingsId: String = "wings_none",
    val trailId: String = "trail_soft"
)

object CustomizationCatalog {
    val bodies = listOf(
        UnicornBodyOption(
            id = "body_snow",
            name = "Branco Neve",
            price = 0,
            bodyColor = Color(0xFFFFFFFF),
            shadeColor = Color(0xFFEBDFFF),
            bellyColor = Color(0xFFFFF4FA),
            cheekColor = Color(0xFFFF8DB8)
        ),
        UnicornBodyOption(
            id = "body_pink",
            name = "Algodão-Doce",
            price = 20,
            bodyColor = Color(0xFFFFD8EA),
            shadeColor = Color(0xFFF5A9CE),
            bellyColor = Color(0xFFFFF1F8),
            cheekColor = Color(0xFFFF5F9E)
        ),
        UnicornBodyOption(
            id = "body_lilac",
            name = "Lilás Sonho",
            price = 35,
            bodyColor = Color(0xFFE7D8FF),
            shadeColor = Color(0xFFC4A7F7),
            bellyColor = Color(0xFFF7F1FF),
            cheekColor = Color(0xFFFF7EB6)
        ),
        UnicornBodyOption(
            id = "body_sky",
            name = "Azul Celeste",
            price = 45,
            bodyColor = Color(0xFFCBEFFF),
            shadeColor = Color(0xFF90D2FA),
            bellyColor = Color(0xFFF0FAFF),
            cheekColor = Color(0xFFFF88B5)
        ),
        UnicornBodyOption(
            id = "body_gold",
            name = "Ouro Solar",
            price = 75,
            bodyColor = Color(0xFFFFF0B8),
            shadeColor = Color(0xFFF7CE68),
            bellyColor = Color(0xFFFFFCEB),
            cheekColor = Color(0xFFFF7A9E)
        )
    )

    val manes = listOf(
        UnicornManeOption(
            id = "mane_rainbow",
            name = "Arco-Íris Pastel",
            price = 0,
            colors = listOf(
                Color(0xFFFF7EB6),
                Color(0xFFFFC168),
                Color(0xFF7BE495),
                Color(0xFF72C6FF),
                Color(0xFFC084FC)
            )
        ),
        UnicornManeOption(
            id = "mane_candy",
            name = "Doce de Morango",
            price = 25,
            colors = listOf(
                Color(0xFFFF5D9E),
                Color(0xFFFF9EC7),
                Color(0xFF8BE9FD),
                Color(0xFFFFD1E8)
            )
        ),
        UnicornManeOption(
            id = "mane_ocean",
            name = "Ondas do Mar",
            price = 40,
            colors = listOf(
                Color(0xFF38BDF8),
                Color(0xFF5EEAD4),
                Color(0xFF818CF8),
                Color(0xFFA7F3D0)
            )
        ),
        UnicornManeOption(
            id = "mane_galaxy",
            name = "Nebulosa Neon",
            price = 60,
            colors = listOf(
                Color(0xFFD946EF),
                Color(0xFF8B5CF6),
                Color(0xFF22D3EE),
                Color(0xFFF472B6)
            )
        ),
        UnicornManeOption(
            id = "mane_sunset",
            name = "Pôr do Sol",
            price = 80,
            colors = listOf(
                Color(0xFFFF6B6B),
                Color(0xFFFFA94D),
                Color(0xFFFFE066),
                Color(0xFFF06595)
            )
        )
    )

    val hats = listOf(
        UnicornHatOption(
            id = "hat_none",
            name = "Sem Chapéu",
            price = 0,
            style = HatStyle.NONE,
            primaryColor = Color.Transparent,
            accentColor = Color.Transparent
        ),
        UnicornHatOption(
            id = "hat_bow",
            name = "Laço Estrela",
            price = 25,
            style = HatStyle.STAR_BOW,
            primaryColor = Color(0xFFFF6FAE),
            accentColor = Color(0xFFFFD447)
        ),
        UnicornHatOption(
            id = "hat_crown",
            name = "Coroa Real",
            price = 40,
            style = HatStyle.CROWN,
            primaryColor = Color(0xFFFFC93C),
            accentColor = Color(0xFFFF5D9E)
        ),
        UnicornHatOption(
            id = "hat_wizard",
            name = "Chapéu Mágico",
            price = 55,
            style = HatStyle.WIZARD,
            primaryColor = Color(0xFF7B5CFF),
            accentColor = Color(0xFFFFDC5E)
        ),
        UnicornHatOption(
            id = "hat_halo",
            name = "Auréola Celestial",
            price = 70,
            style = HatStyle.HALO,
            primaryColor = Color(0xFFFFE66D),
            accentColor = Color(0xFFFFFFFF)
        )
    )

    val wings = listOf(
        UnicornWingsOption(
            id = "wings_none",
            name = "Sem Asas",
            price = 0,
            style = WingStyle.NONE,
            primaryColor = Color.Transparent,
            secondaryColor = Color.Transparent
        ),
        UnicornWingsOption(
            id = "wings_angel",
            name = "Asas de Anjo",
            price = 35,
            style = WingStyle.ANGEL,
            primaryColor = Color(0xFFFFFFFF),
            secondaryColor = Color(0xFFD6EEFF)
        ),
        UnicornWingsOption(
            id = "wings_butterfly",
            name = "Asas Borboleta",
            price = 55,
            style = WingStyle.BUTTERFLY,
            primaryColor = Color(0xFFFF85C0),
            secondaryColor = Color(0xFFA78BFA)
        ),
        UnicornWingsOption(
            id = "wings_cosmic",
            name = "Asas Cósmicas",
            price = 85,
            style = WingStyle.COSMIC,
            primaryColor = Color(0xFF4CC9F0),
            secondaryColor = Color(0xFFF72585)
        )
    )

    val trails = listOf(
        UnicornTrailOption(
            id = "trail_soft",
            name = "Brilho Suave",
            price = 0,
            style = TrailStyle.SOFT_GLOW,
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFE3F1))
        ),
        UnicornTrailOption(
            id = "trail_stars",
            name = "Poeira Estelar",
            price = 30,
            style = TrailStyle.STAR_DUST,
            colors = listOf(Color(0xFFFFD84D), Color(0xFFFFF3B0), Color(0xFFFF9BD2))
        ),
        UnicornTrailOption(
            id = "trail_rainbow",
            name = "Rastro Arco-Íris",
            price = 55,
            style = TrailStyle.RAINBOW_RIBBON,
            colors = listOf(
                Color(0xFFFF6B9D),
                Color(0xFFFFBE55),
                Color(0xFF7BE495),
                Color(0xFF64C8FF),
                Color(0xFFB388FF)
            )
        ),
        UnicornTrailOption(
            id = "trail_galaxy",
            name = "Cometa Mágico",
            price = 80,
            style = TrailStyle.GALAXY_COMET,
            colors = listOf(Color(0xFF56CFE1), Color(0xFF9D4EDD), Color(0xFFFF6392))
        )
    )

    val defaultUnlockedIds: Set<String> = setOf(
        "body_snow",
        "mane_rainbow",
        "hat_none",
        "wings_none",
        "trail_soft"
    )

    fun resolveBody(id: String): UnicornBodyOption =
        bodies.firstOrNull { it.id == id } ?: bodies.first()

    fun resolveMane(id: String): UnicornManeOption =
        manes.firstOrNull { it.id == id } ?: manes.first()

    fun resolveHat(id: String): UnicornHatOption =
        hats.firstOrNull { it.id == id } ?: hats.first()

    fun resolveWings(id: String): UnicornWingsOption =
        wings.firstOrNull { it.id == id } ?: wings.first()

    fun resolveTrail(id: String): UnicornTrailOption =
        trails.firstOrNull { it.id == id } ?: trails.first()

    fun itemsFor(category: CustomizationCategory): List<CustomizationItem> = when (category) {
        CustomizationCategory.BODY -> bodies
        CustomizationCategory.MANE -> manes
        CustomizationCategory.HAT -> hats
        CustomizationCategory.WINGS -> wings
        CustomizationCategory.TRAIL -> trails
    }
}
