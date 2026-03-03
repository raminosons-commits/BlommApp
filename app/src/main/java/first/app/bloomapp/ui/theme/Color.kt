package first.app.bloomapp.ui.theme

import androidx.compose.ui.graphics.Color

// Nouvelles couleurs pro
val BrandPrimary = Color(0xFF3F51B5)
val BrandDark = Color(0xFF303F9F)
val BrandLight = Color(0xFFC5CAE9)
val AppBackground = Color(0xFFF5F7FA)
val SurfaceWhite = Color(0xFFFFFFFF)
val ErrorColor = Color(0xFFD32F2F)

// --- ALIAS DE COMPATIBILITÉ ---
// Ces lignes permettent aux anciens fichiers qui cherchent "BloomGreen"
// de fonctionner sans erreur en utilisant la nouvelle couleur.
val BloomGreen = BrandPrimary
val BloomDarkGreen = BrandDark
val BloomLightGreen = BrandLight
val BloomWhite = SurfaceWhite
val BloomBackground = AppBackground
val BloomError = ErrorColor
val BloomGray = Color(0xFF9E9E9E)
val BloomDarkGray = Color(0xFF424242)