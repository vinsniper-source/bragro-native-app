package com.bragro.mobile.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector

/*
 * v584 (mockup aprovado) -- ícone antes do nome de todo campo de formulário, igual à plataforma
 * (src/components/ui/icone-campo.tsx: mesmas regras, mesma ordem, mesmos desenhos).
 * A primeira regra que casa vence; nome sem regra fica sem ícone.
 */

/** true = o texto que está sendo desenhado é o NOME de um campo (o Text do app põe o ícone antes). */
val LocalRotuloCampo = compositionLocalOf { false }

/** Desenhos em traço da plataforma que o Material não tem. */
object TracoCampo {
    val Bug: ImageVector by lazy { vetorForte("CampoBug", listOf("m8 2 1.88 1.88", "M14.12 3.88 16 2", "M9 7.13v-1a3.003 3.003 0 1 1 6 0v1", "M12 20c-3.3 0-6-2.7-6-6v-3a4 4 0 0 1 4-4h4a4 4 0 0 1 4 4v3c0 3.3-2.7 6-6 6", "M12 20v-9", "M6.53 9C4.6 8.8 3 7.1 3 5", "M6 13H2", "M3 21c0-2.1 1.7-3.9 3.8-4", "M20.97 5c0 2.1-1.6 3.8-3.5 4", "M22 13h-4", "M17.2 17c2.1.1 3.8 1.9 3.8 4")) }
    val Wheat: ImageVector by lazy { vetorForte("CampoWheat", listOf("M2 22 16 8", "M3.47 12.53 5 11l1.53 1.53a3.5 3.5 0 0 1 0 4.94L5 19l-1.53-1.53a3.5 3.5 0 0 1 0-4.94Z", "M7.47 8.53 9 7l1.53 1.53a3.5 3.5 0 0 1 0 4.94L9 15l-1.53-1.53a3.5 3.5 0 0 1 0-4.94Z", "M11.47 4.53 13 3l1.53 1.53a3.5 3.5 0 0 1 0 4.94L13 11l-1.53-1.53a3.5 3.5 0 0 1 0-4.94Z", "M20 2h2v2a4 4 0 0 1-4 4h-2V6a4 4 0 0 1 4-4Z", "M11.47 17.47 13 19l-1.53 1.53a3.5 3.5 0 0 1-4.94 0L5 19l1.53-1.53a3.5 3.5 0 0 1 4.94 0Z", "M15.47 13.47 17 15l-1.53 1.53a3.5 3.5 0 0 1-4.94 0L9 15l1.53-1.53a3.5 3.5 0 0 1 4.94 0Z", "M19.47 9.47 21 11l-1.53 1.53a3.5 3.5 0 0 1-4.94 0L13 11l1.53-1.53a3.5 3.5 0 0 1 4.94 0Z")) }
    val PackageCheck: ImageVector by lazy { vetorForte("CampoPackageCheck", listOf("m16 16 2 2 4-4", "M21 10V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l2-1.14", "m7.5 4.27 9 5.15", "M3.29 7L12 12L20.71 7", "M12 22L12 12")) }
    val TrendingDown: ImageVector by lazy { vetorForte("CampoTrendingDown", listOf("M22 17L13.5 8.5L8.5 13.5L2 7", "M16 17L22 17L22 11")) }
    val FlaskConical: ImageVector by lazy { vetorForte("CampoFlaskConical", listOf("M14 2v6a2 2 0 0 0 .245.96l5.51 10.08A2 2 0 0 1 18 22H6a2 2 0 0 1-1.755-2.96l5.51-10.08A2 2 0 0 0 10 8V2", "M6.453 15h11.094", "M8.5 2h7")) }
    val ListChecks: ImageVector by lazy { vetorForte("CampoListChecks", listOf("m3 17 2 2 4-4", "m3 7 2 2 4-4", "M13 6h8", "M13 12h8", "M13 18h8")) }
    val Gauge: ImageVector by lazy { vetorForte("CampoGauge", listOf("m12 14 4-4", "M3.34 19a10 10 0 1 1 17.32 0")) }
    val Signal: ImageVector by lazy { vetorForte("CampoSignal", listOf("M2 20h.01", "M7 20v-4", "M12 20v-8", "M17 20V8", "M22 4v16")) }
    val Microscope: ImageVector by lazy { vetorForte("CampoMicroscope", listOf("M6 18h8", "M3 22h18", "M14 22a7 7 0 1 0 0-14h-1", "M9 14h2", "M9 12a2 2 0 0 1-2-2V6h6v4a2 2 0 0 1-2 2Z", "M12 6V3a1 1 0 0 0-1-1H9a1 1 0 0 0-1 1v3")) }
    val MapPin: ImageVector by lazy { vetorForte("CampoMapPin", listOf("M20 10c0 4.993-5.539 10.193-7.399 11.799a1 1 0 0 1-1.202 0C9.539 20.193 4 14.993 4 10a8 8 0 0 1 16 0", "M9 10a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z")) }
    val CalendarSync: ImageVector by lazy { vetorForte("CampoCalendarSync", listOf("M11 10v4h4", "m11 14 1.535-1.605a5 5 0 0 1 8 1.5", "M16 2v4", "m21 18-1.535 1.605a5 5 0 0 1-8-1.5", "M21 22v-4h-4", "M21 8.5V6a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h4.3", "M3 10h4", "M8 2v4")) }
    val CalendarClock: ImageVector by lazy { vetorForte("CampoCalendarClock", listOf("M21 7.5V6a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h3.5", "M16 2v4", "M8 2v4", "M3 10h5", "M17.5 17.5 16 16.3V14", "M10 16a6 6 0 1 0 12 0a6 6 0 1 0 -12 0z")) }
    val Sprout: ImageVector by lazy { vetorForte("CampoSprout", listOf("M7 20h10", "M10 20c5.5-2.5.8-6.4 3-10", "M9.5 9.4c1.1.8 1.8 2.2 2.3 3.7-2 .4-3.5.4-4.8-.3-1.2-.6-2.3-1.9-3-4.2 2.8-.5 4.4 0 5.5.8z", "M14.1 6a7 7 0 0 0-1.1 4c1.9-.1 3.3-.6 4.3-1.4 1-1 1.6-2.3 1.7-4.6-2.7.1-4 1-4.9 2z")) }
    val TrendingUp: ImageVector by lazy { vetorForte("CampoTrendingUp", listOf("M22 7L13.5 15.5L8.5 10.5L2 17", "M16 7L22 7L22 13")) }
    val Scale: ImageVector by lazy { vetorForte("CampoScale", listOf("m16 16 3-8 3 8c-.87.65-1.92 1-3 1s-2.13-.35-3-1Z", "m2 16 3-8 3 8c-.87.65-1.92 1-3 1s-2.13-.35-3-1Z", "M7 21h10", "M12 3v18", "M3 7h2c2 0 5-1 7-2 2 1 5 2 7 2h2")) }
    val Weight: ImageVector by lazy { vetorForte("CampoWeight", listOf("M9 5a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z", "M6.5 8a2 2 0 0 0-1.905 1.46L2.1 18.5A2 2 0 0 0 4 21h16a2 2 0 0 0 1.925-2.54L19.4 9.5A2 2 0 0 0 17.48 8Z")) }
    val MoveHorizontal: ImageVector by lazy { vetorForte("CampoMoveHorizontal", listOf("m18 8 4 4-4 4", "M2 12h20", "m6 8-4 4 4 4")) }
    val SprayCan: ImageVector by lazy { vetorForte("CampoSprayCan", listOf("M3 3h.01", "M7 5h.01", "M11 7h.01", "M3 7h.01", "M7 9h.01", "M3 11h.01", "M15 5h4v4h-4z", "m19 9 2 2v10c0 .6-.4 1-1 1h-6c-.6 0-1-.4-1-1V11l2-2", "m13 14 8-2", "m13 19 8-2")) }
    val FlaskRound: ImageVector by lazy { vetorForte("CampoFlaskRound", listOf("M10 2v6.292a7 7 0 1 0 4 0V2", "M5 15h14", "M8.5 2h7")) }
    val Fuel: ImageVector by lazy { vetorForte("CampoFuel", listOf("M3 22L15 22", "M4 9L14 9", "M14 22V4a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v18", "M14 13h2a2 2 0 0 1 2 2v2a2 2 0 0 0 2 2a2 2 0 0 0 2-2V9.83a2 2 0 0 0-.59-1.42L18 5")) }
    val Wind: ImageVector by lazy { vetorForte("CampoWind", listOf("M12.8 19.6A2 2 0 1 0 14 16H2", "M17.5 8a2.5 2.5 0 1 1 2 4H2", "M9.8 4.4A2 2 0 1 1 11 8H2")) }
    val Sun: ImageVector by lazy { vetorForte("CampoSun", listOf("M8 12a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z", "M12 2v2", "M12 20v2", "m4.93 4.93 1.41 1.41", "m17.66 17.66 1.41 1.41", "M2 12h2", "M20 12h2", "m6.34 17.66-1.41 1.41", "m19.07 4.93-1.41 1.41")) }
    val Mountain: ImageVector by lazy { vetorForte("CampoMountain", listOf("m8 3 4 8 5-5 5 15H2L8 3z")) }
    val Droplets: ImageVector by lazy { vetorForte("CampoDroplets", listOf("M7 16.3c2.2 0 4-1.83 4-4.05 0-1.16-.57-2.26-1.71-3.19S7.29 6.75 7 5.3c-.29 1.45-1.14 2.84-2.29 3.76S3 11.1 3 12.25c0 2.22 1.8 4.05 4 4.05z", "M12.56 6.6A10.97 10.97 0 0 0 14 3.02c.5 2.5 2 4.9 4 6.5s3 3.5 3 5.5a6.98 6.98 0 0 1-11.91 4.97")) }
    val CircleDot: ImageVector by lazy { vetorForte("CampoCircleDot", listOf("M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z", "M11 12a1 1 0 1 0 2 0a1 1 0 1 0 -2 0z")) }
    val RotateCw: ImageVector by lazy { vetorForte("CampoRotateCw", listOf("M21 12a9 9 0 1 1-9-9c2.52 0 4.93 1 6.74 2.74L21 8", "M21 3v5h-5")) }
    val Beef: ImageVector by lazy { vetorForte("CampoBeef", listOf("M10 8.5a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0z", "M12.5 2a6.5 6.5 0 0 0-6.22 4.6c-1.1 3.13-.78 3.9-3.18 6.08A3 3 0 0 0 5 18c4 0 8.4-1.8 11.4-4.3A6.5 6.5 0 0 0 12.5 2Z", "m18.5 6 2.19 4.5a6.48 6.48 0 0 1 .31 2 6.49 6.49 0 0 1-2.6 5.2C15.4 20.2 11 22 7 22a3 3 0 0 1-2.68-1.66L2.4 16.5")) }
    val Split: ImageVector by lazy { vetorForte("CampoSplit", listOf("M16 3h5v5", "M8 3H3v5", "M12 22v-8.3a4 4 0 0 0-1.172-2.872L3 3", "m15 9 6-6")) }
    val Milk: ImageVector by lazy { vetorForte("CampoMilk", listOf("M8 2h8", "M9 2v2.789a4 4 0 0 1-.672 2.219l-.656.984A4 4 0 0 0 7 10.212V20a2 2 0 0 0 2 2h6a2 2 0 0 0 2-2v-9.789a4 4 0 0 0-.672-2.219l-.656-.984A4 4 0 0 1 15 4.788V2", "M7 15a6.472 6.472 0 0 1 5 0 6.47 6.47 0 0 0 5 0")) }
    val ClipboardList: ImageVector by lazy { vetorForte("CampoClipboardList", listOf("M9 2h6a1 1 0 0 1 1 1v2a1 1 0 0 1 -1 1h-6a1 1 0 0 1 -1 -1v-2a1 1 0 0 1 1 -1z", "M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2", "M12 11h4", "M12 16h4", "M8 11h.01", "M8 16h.01")) }
    val Dna: ImageVector by lazy { vetorForte("CampoDna", listOf("m10 16 1.5 1.5", "m14 8-1.5-1.5", "M15 2c-1.798 1.998-2.518 3.995-2.807 5.993", "m16.5 10.5 1 1", "m17 6-2.891-2.891", "M2 15c6.667-6 13.333 0 20-6", "m20 9 .891.891", "M3.109 14.109 4 15", "m6.5 12.5 1 1", "m7 18 2.891 2.891", "M9 22c1.798-1.998 2.518-3.995 2.807-5.993")) }
    val GitFork: ImageVector by lazy { vetorForte("CampoGitFork", listOf("M9 18a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z", "M3 6a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z", "M15 6a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z", "M18 9v2c0 .6-.4 1-1 1H7c-.6 0-1-.4-1-1V9", "M12 12v3")) }
    val Activity: ImageVector by lazy { vetorForte("CampoActivity", listOf("M22 12h-2.48a2 2 0 0 0-1.93 1.46l-2.35 8.36a.25.25 0 0 1-.48 0L9.24 2.18a.25.25 0 0 0-.48 0l-2.35 8.36A2 2 0 0 1 4.49 12H2")) }
    val ArrowDownToLine: ImageVector by lazy { vetorForte("CampoArrowDownToLine", listOf("M12 17V3", "m6 11 6 6 6-6", "M19 21H5")) }
    val ArrowUpFromLine: ImageVector by lazy { vetorForte("CampoArrowUpFromLine", listOf("m18 9-6-6-6 6", "M12 3v14", "M5 21h14")) }
    val Wallet: ImageVector by lazy { vetorForte("CampoWallet", listOf("M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2a1 1 0 0 0-1-1", "M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4")) }
    val Percent: ImageVector by lazy { vetorForte("CampoPercent", listOf("M19 5L5 19", "M4 6.5a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0z", "M15 17.5a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0z")) }
    val Coins: ImageVector by lazy { vetorForte("CampoCoins", listOf("M2 8a6 6 0 1 0 12 0a6 6 0 1 0 -12 0z", "M18.09 10.37A6 6 0 1 1 10.34 18", "M7 6h1v4", "m16.71 13.88.7.71-2.82 2.82")) }
    val CalendarDays: ImageVector by lazy { vetorForte("CampoCalendarDays", listOf("M8 2v4", "M16 2v4", "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2z", "M3 10h18", "M8 14h.01", "M12 14h.01", "M16 14h.01", "M8 18h.01", "M12 18h.01", "M16 18h.01")) }
    val TextCursor: ImageVector by lazy { vetorForte("CampoTextCursor", listOf("M17 22h-1a4 4 0 0 1-4-4V6a4 4 0 0 1 4-4h1", "M7 22h1a4 4 0 0 0 4-4v-1", "M7 2h1a4 4 0 0 1 4 4v1")) }
    val Building2: ImageVector by lazy { vetorForte("CampoBuilding2", listOf("M6 22V4a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v18Z", "M6 12H4a2 2 0 0 0-2 2v6a2 2 0 0 0 2 2h2", "M18 9h2a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-2", "M10 6h4", "M10 10h4", "M10 14h4", "M10 18h4")) }
    val Handshake: ImageVector by lazy { vetorForte("CampoHandshake", listOf("m11 17 2 2a1 1 0 1 0 3-3", "m14 14 2.5 2.5a1 1 0 1 0 3-3l-3.88-3.88a3 3 0 0 0-4.24 0l-.88.88a1 1 0 1 1-3-3l2.81-2.81a5.79 5.79 0 0 1 7.06-.87l.47.28a2 2 0 0 0 1.42.25L21 4", "m21 3 1 11h-2", "M3 3 2 14l6.5 6.5a1 1 0 1 0 3-3", "M3 4h8")) }
    val CreditCard: ImageVector by lazy { vetorForte("CampoCreditCard", listOf("M4 5h16a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2h-16a2 2 0 0 1 -2 -2v-10a2 2 0 0 1 2 -2z", "M2 10L22 10")) }
    val Layers: ImageVector by lazy { vetorForte("CampoLayers", listOf("M12.83 2.18a2 2 0 0 0-1.66 0L2.6 6.08a1 1 0 0 0 0 1.83l8.58 3.91a2 2 0 0 0 1.66 0l8.58-3.9a1 1 0 0 0 0-1.83z", "M2 12a1 1 0 0 0 .58.91l8.6 3.91a2 2 0 0 0 1.65 0l8.58-3.9A1 1 0 0 0 22 12", "M2 17a1 1 0 0 0 .58.91l8.6 3.91a2 2 0 0 0 1.65 0l8.58-3.9A1 1 0 0 0 22 17")) }
    val MapIcon: ImageVector by lazy { vetorForte("CampoMapIcon", listOf("M14.106 5.553a2 2 0 0 0 1.788 0l3.659-1.83A1 1 0 0 1 21 4.619v12.764a1 1 0 0 1-.553.894l-4.553 2.277a2 2 0 0 1-1.788 0l-4.212-2.106a2 2 0 0 0-1.788 0l-3.659 1.83A1 1 0 0 1 3 19.381V6.618a1 1 0 0 1 .553-.894l4.553-2.277a2 2 0 0 1 1.788 0z", "M15 5.764v15", "M9 3.236v15")) }
    val Locate: ImageVector by lazy { vetorForte("CampoLocate", listOf("M2 12L5 12", "M19 12L22 12", "M12 2L12 5", "M12 19L12 22", "M5 12a7 7 0 1 0 14 0a7 7 0 1 0 -14 0z")) }
    val IdCard: ImageVector by lazy { vetorForte("CampoIdCard", listOf("M16 10h2", "M16 14h2", "M6.17 15a3 3 0 0 1 5.66 0", "M7 11a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", "M4 5h16a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2h-16a2 2 0 0 1 -2 -2v-10a2 2 0 0 1 2 -2z")) }
    val Truck: ImageVector by lazy { vetorForte("CampoTruck", listOf("M14 18V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v11a1 1 0 0 0 1 1h2", "M15 18H9", "M19 18h2a1 1 0 0 0 1-1v-3.65a1 1 0 0 0-.22-.624l-3.48-4.35A1 1 0 0 0 17.52 8H14", "M15 18a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", "M5 18a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z")) }
    val ShieldCheck: ImageVector by lazy { vetorForte("CampoShieldCheck", listOf("M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z", "m9 12 2 2 4-4")) }
    val Wrench: ImageVector by lazy { vetorForte("CampoWrench", listOf("M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z")) }
    val History: ImageVector by lazy { vetorForte("CampoHistory", listOf("M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8", "M3 3v5h5", "M12 7v5l4 2")) }
    val MessageSquare: ImageVector by lazy { vetorForte("CampoMessageSquare", listOf("M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z")) }
    val Camera: ImageVector by lazy { vetorForte("CampoCamera", listOf("M14.5 4h-5L7 7H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-3l-2.5-3z", "M9 13a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z")) }
    val FileText: ImageVector by lazy { vetorForte("CampoFileText", listOf("M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z", "M14 2v4a2 2 0 0 0 2 2h4", "M10 9H8", "M16 13H8", "M16 17H8")) }
    val Users: ImageVector by lazy { vetorForte("CampoUsers", listOf("M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2", "M5 7a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z", "M22 21v-2a4 4 0 0 0-3-3.87", "M16 3.13a4 4 0 0 1 0 7.75")) }
    val User: ImageVector by lazy { vetorForte("CampoUser", listOf("M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2", "M8 7a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z")) }
    val KeyRound: ImageVector by lazy { vetorForte("CampoKeyRound", listOf("M2.586 17.414A2 2 0 0 0 2 18.828V21a1 1 0 0 0 1 1h3a1 1 0 0 0 1-1v-1a1 1 0 0 1 1-1h1a1 1 0 0 0 1-1v-1a1 1 0 0 1 1-1h.172a2 2 0 0 0 1.414-.586l.814-.814a6.5 6.5 0 1 0-4-4z", "M16 7.5a0.5 0.5 0 1 0 1 0a0.5 0.5 0 1 0 -1 0z")) }
    val Ruler: ImageVector by lazy { vetorForte("CampoRuler", listOf("M21.3 15.3a2.4 2.4 0 0 1 0 3.4l-2.6 2.6a2.4 2.4 0 0 1-3.4 0L2.7 8.7a2.41 2.41 0 0 1 0-3.4l2.6-2.6a2.41 2.41 0 0 1 3.4 0Z", "m14.5 12.5 2-2", "m11.5 9.5 2-2", "m8.5 6.5 2-2", "m17.5 15.5 2-2")) }
    val Settings2: ImageVector by lazy { vetorForte("CampoSettings2", listOf("M20 7h-9", "M14 17H5", "M14 17a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z", "M4 7a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z")) }
    val Star: ImageVector by lazy { vetorForte("CampoStar", listOf("M11.525 2.295a.53.53 0 0 1 .95 0l2.31 4.679a2.123 2.123 0 0 0 1.595 1.16l5.166.756a.53.53 0 0 1 .294.904l-3.736 3.638a2.123 2.123 0 0 0-.611 1.878l.882 5.14a.53.53 0 0 1-.771.56l-4.618-2.428a2.122 2.122 0 0 0-1.973 0L6.396 21.01a.53.53 0 0 1-.77-.56l.881-5.139a2.122 2.122 0 0 0-.611-1.879L2.16 9.795a.53.53 0 0 1 .294-.906l5.165-.755a2.122 2.122 0 0 0 1.597-1.16z")) }
    val LandPlot: ImageVector by lazy { vetorForte("CampoLandPlot", listOf("m12 8 6-3-6-3v10", "m8 11.99-5.5 3.14a1 1 0 0 0 0 1.74l8.5 4.86a2 2 0 0 0 2 0l8.5-4.86a1 1 0 0 0 0-1.74L16 12", "m6.49 12.85 11.02 6.3", "M17.51 12.85 6.5 19.15")) }
    val Diameter: ImageVector by lazy { vetorForte("CampoDiameter", listOf("M17 19a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", "M3 5a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", "M6.48 3.66a10 10 0 0 1 13.86 13.86", "m6.41 6.41 11.18 11.18", "M3.66 6.48a10 10 0 0 0 13.86 13.86")) }
    val MoveVertical: ImageVector by lazy { vetorForte("CampoMoveVertical", listOf("M12 2v20", "m8 18 4 4 4-4", "m8 6 4-4 4 4")) }
    val Tag: ImageVector by lazy { vetorForte("CampoTag", listOf("M12.586 2.586A2 2 0 0 0 11.172 2H4a2 2 0 0 0-2 2v7.172a2 2 0 0 0 .586 1.414l8.704 8.704a2.426 2.426 0 0 0 3.42 0l6.58-6.58a2.426 2.426 0 0 0 0-3.42z", "M7 7.5a0.5 0.5 0 1 0 1 0a0.5 0.5 0 1 0 -1 0z")) }
    val TriangleAlert: ImageVector by lazy { vetorForte("CampoTriangleAlert", listOf("m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3", "M12 9v4", "M12 17h.01")) }
    val AlarmClock: ImageVector by lazy { vetorForte("CampoAlarmClock", listOf("M4 13a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z", "M12 9v4l2 2", "M5 3 2 6", "m22 6-3-3", "M6.38 18.7 4 21", "M17.64 18.67 20 21")) }
    val Undo2: ImageVector by lazy { vetorForte("CampoUndo2", listOf("M9 14 4 9l5-5", "M4 9h10.5a5.5 5.5 0 0 1 5.5 5.5a5.5 5.5 0 0 1-5.5 5.5H11")) }
    val Repeat: ImageVector by lazy { vetorForte("CampoRepeat", listOf("m17 2 4 4-4 4", "M3 11v-1a4 4 0 0 1 4-4h14", "m7 22-4-4 4-4", "M21 13v1a4 4 0 0 1-4 4H3")) }
    val RefreshCw: ImageVector by lazy { vetorForte("CampoRefreshCw", listOf("M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8", "M21 3v5h-5", "M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16", "M8 16H3v5")) }
    val Landmark: ImageVector by lazy { vetorForte("CampoLandmark", listOf("M3 22L21 22", "M6 18L6 11", "M10 18L10 11", "M14 18L14 11", "M18 18L18 11", "M12 2L20 7L4 7z")) }
    val LinkIcon: ImageVector by lazy { vetorForte("CampoLinkIcon", listOf("M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71", "M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71")) }
    val BookOpen: ImageVector by lazy { vetorForte("CampoBookOpen", listOf("M12 7v14", "M3 18a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1h5a4 4 0 0 1 4 4 4 4 0 0 1 4-4h5a1 1 0 0 1 1 1v13a1 1 0 0 1-1 1h-6a3 3 0 0 0-3 3 3 3 0 0 0-3-3z")) }
    val UserCog: ImageVector by lazy { vetorForte("CampoUserCog", listOf("M15 15a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z", "M5 7a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z", "M10 15H6a4 4 0 0 0-4 4v2", "m21.7 16.4-.9-.3", "m15.2 13.9-.9-.3", "m16.6 18.7.3-.9", "m19.1 12.2.3-.9", "m19.6 18.7-.4-1", "m16.8 12.3-.4-1", "m14.3 16.6 1-.4", "m20.7 13.8 1-.4")) }
    val BadgeCheck: ImageVector by lazy { vetorForte("CampoBadgeCheck", listOf("M3.85 8.62a4 4 0 0 1 4.78-4.77 4 4 0 0 1 6.74 0 4 4 0 0 1 4.78 4.78 4 4 0 0 1 0 6.74 4 4 0 0 1-4.77 4.78 4 4 0 0 1-6.75 0 4 4 0 0 1-4.78-4.77 4 4 0 0 1 0-6.76Z", "m9 12 2 2 4-4")) }
    val Pin: ImageVector by lazy { vetorForte("CampoPin", listOf("M12 17v5", "M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1z")) }
    val ChartColumn: ImageVector by lazy { vetorForte("CampoChartColumn", listOf("M3 3v16a2 2 0 0 0 2 2h16", "M18 17V9", "M13 17V5", "M8 17v-3")) }
    val NotebookPen: ImageVector by lazy { vetorForte("CampoNotebookPen", listOf("M13.4 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-7.4", "M2 6h4", "M2 10h4", "M2 14h4", "M2 18h4", "M21.378 5.626a1 1 0 1 0-3.004-3.004l-5.01 5.012a2 2 0 0 0-.506.854l-.837 2.87a.5.5 0 0 0 .62.62l2.87-.837a2 2 0 0 0 .854-.506z")) }
    val CalendarCheck: ImageVector by lazy { vetorForte("CampoCalendarCheck", listOf("M8 2v4", "M16 2v4", "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2z", "M3 10h18", "m9 16 2 2 4-4")) }
    val HardHat: ImageVector by lazy { vetorForte("CampoHardHat", listOf("M10 10V5a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v5", "M14 6a6 6 0 0 1 6 6v3", "M4 15v-3a6 6 0 0 1 6-6", "M3 15h18a1 1 0 0 1 1 1v2a1 1 0 0 1 -1 1h-18a1 1 0 0 1 -1 -1v-2a1 1 0 0 1 1 -1z")) }
    val CalendarRange: ImageVector by lazy { vetorForte("CampoCalendarRange", listOf("M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2z", "M16 2v4", "M3 10h18", "M8 2v4", "M17 14h-6", "M13 18H7", "M7 14h.01", "M17 18h.01")) }
    val Calendar: ImageVector by lazy { vetorForte("CampoCalendar", listOf("M8 2v4", "M16 2v4", "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2z", "M3 10h18")) }
    val Clock: ImageVector by lazy { vetorForte("CampoClock", listOf("M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z", "M12 6L12 12L16 14")) }
    val Timer: ImageVector by lazy { vetorForte("CampoTimer", listOf("M10 2L14 2", "M12 14L15 11", "M4 14a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z")) }
    val Grid2x2: ImageVector by lazy { vetorForte("CampoGrid2x2", listOf("M12 3v18", "M3 12h18", "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2z")) }
    val Tractor: ImageVector by lazy { vetorForte("CampoTractor", listOf("m10 11 11 .9a1 1 0 0 1 .8 1.1l-.665 4.158a1 1 0 0 1-.988.842H20", "M16 18h-5", "M18 5a1 1 0 0 0-1 1v5.573", "M3 4h8.129a1 1 0 0 1 .99.863L13 11.246", "M4 11V4", "M7 15h.01", "M8 10.1V4", "M16 18a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", "M2 15a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z")) }
    val Briefcase: ImageVector by lazy { vetorForte("CampoBriefcase", listOf("M16 20V4a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16", "M4 6h16a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2h-16a2 2 0 0 1 -2 -2v-10a2 2 0 0 1 2 -2z")) }
    val ListOrdered: ImageVector by lazy { vetorForte("CampoListOrdered", listOf("M10 12h11", "M10 18h11", "M10 6h11", "M4 10h2", "M4 6h1v4", "M6 18H4c0-1 2-2 2-3s-1-1.5-2-1")) }
    val Calculator: ImageVector by lazy { vetorForte("CampoCalculator", listOf("M6 2h12a2 2 0 0 1 2 2v16a2 2 0 0 1 -2 2h-12a2 2 0 0 1 -2 -2v-16a2 2 0 0 1 2 -2z", "M8 6L16 6", "M16 14L16 18", "M16 10h.01", "M12 10h.01", "M8 10h.01", "M12 14h.01", "M8 14h.01", "M12 18h.01", "M8 18h.01")) }
    val Package: ImageVector by lazy { vetorForte("CampoPackage", listOf("M11 21.73a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73z", "M12 22V12", "m3.3 7 7.703 4.734a2 2 0 0 0 1.994 0L20.7 7", "m7.5 4.27 9 5.15")) }
    val Droplet: ImageVector by lazy { vetorForte("CampoDroplet", listOf("M12 22a7 7 0 0 0 7-7c0-2-1-3.9-3-5.5s-3.5-4-4-6.5c-.5 2.5-2 4.9-4 6.5C6 11.1 5 13 5 15a7 7 0 0 0 7 7z")) }
    val Thermometer: ImageVector by lazy { vetorForte("CampoThermometer", listOf("M14 4v10.54a4 4 0 1 1-4 0V4a2 2 0 0 1 4 0Z")) }
    val Warehouse: ImageVector by lazy { vetorForte("CampoWarehouse", listOf("M22 8.35V20a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V8.35A2 2 0 0 1 3.26 6.5l8-3.2a2 2 0 0 1 1.48 0l8 3.2A2 2 0 0 1 22 8.35Z", "M6 18h12", "M6 14h12", "M6 10h12v12h-12z")) }
    val Phone: ImageVector by lazy { vetorForte("CampoPhone", listOf("M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z")) }
    val Mail: ImageVector by lazy { vetorForte("CampoMail", listOf("M4 4h16a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2h-16a2 2 0 0 1 -2 -2v-12a2 2 0 0 1 2 -2z", "m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7")) }
    val Receipt: ImageVector by lazy { vetorForte("CampoReceipt", listOf("M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1Z", "M16 8h-6a2 2 0 1 0 0 4h4a2 2 0 1 1 0 4H8", "M12 17.5v-11")) }
    val Hash: ImageVector by lazy { vetorForte("CampoHash", listOf("M4 9L20 9", "M4 15L20 15", "M10 3L8 21", "M16 3L14 21")) }
    val Factory: ImageVector by lazy { vetorForte("CampoFactory", listOf("M2 20a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V8l-7 5V8l-7 5V4a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z", "M17 18h1", "M12 18h1", "M7 18h1")) }
    val Banknote: ImageVector by lazy { vetorForte("CampoBanknote", listOf("M4 6h16a2 2 0 0 1 2 2v8a2 2 0 0 1 -2 2h-16a2 2 0 0 1 -2 -2v-8a2 2 0 0 1 2 -2z", "M10 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", "M6 12h.01M18 12h.01")) }
    val Printer: ImageVector by lazy { vetorForte("CampoPrinter", listOf("M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2", "M6 9V3a1 1 0 0 1 1-1h10a1 1 0 0 1 1 1v6", "M7 14h10a1 1 0 0 1 1 1v6a1 1 0 0 1 -1 1h-10a1 1 0 0 1 -1 -1v-6a1 1 0 0 1 1 -1z")) }
    val FolderSearch: ImageVector by lazy { vetorForte("CampoFolderSearch", listOf("M10.7 20H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h3.9a2 2 0 0 1 1.69.9l.81 1.2a2 2 0 0 0 1.67.9H20a2 2 0 0 1 2 2v4.1", "m21 21-1.9-1.9", "M14 17a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z")) }
    val CornerDownRight: ImageVector by lazy { vetorForte("CampoCornerDownRight", listOf("M15 10L20 15L15 20", "M4 4v7a4 4 0 0 0 4 4h12")) }
    val ArrowLeft: ImageVector by lazy { vetorForte("CampoArrowLeft", listOf("m12 19-7-7 7-7", "M19 12H5")) }
    val ArrowRight: ImageVector by lazy { vetorForte("CampoArrowRight", listOf("M5 12h14", "m12 5 7 7-7 7")) }
    val FileKey: ImageVector by lazy { vetorForte("CampoFileKey", listOf("M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z", "M8 16a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", "m16 10-4.5 4.5", "m15 11 1 1")) }
}

private val REGRAS_CAMPO: List<Pair<Regex, () -> ImageVector>> = listOf(
    Regex("""^%\s*dano|^alvo""", RegexOption.IGNORE_CASE) to { TracoCampo.Bug },
    Regex("""^%\s*colhido|^colhida|^dieta|commodity""", RegexOption.IGNORE_CASE) to { TracoCampo.Wheat },
    Regex("""^%\s*entregue|^em estoque""", RegexOption.IGNORE_CASE) to { TracoCampo.PackageCheck },
    Regex("""^%\s*depreciado""", RegexOption.IGNORE_CASE) to { TracoCampo.TrendingDown },
    Regex("""^(%\s*)?[npk]${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.FlaskConical },
    Regex("""^a[çc][ãa]o rec|^a[çc][ãa]o rh|^tarefa|^atividades""", RegexOption.IGNORE_CASE) to { TracoCampo.ListChecks },
    Regex("""infesta|^velocidade""", RegexOption.IGNORE_CASE) to { TracoCampo.Gauge },
    Regex("""^n[ií]vel de controle""", RegexOption.IGNORE_CASE) to { TracoCampo.Signal },
    Regex("""^m[ée]todo""", RegexOption.IGNORE_CASE) to { TracoCampo.Microscope },
    Regex("""^ponto/|^endere""", RegexOption.IGNORE_CASE) to { TracoCampo.MapPin },
    Regex("""^reavalia""", RegexOption.IGNORE_CASE) to { TracoCampo.CalendarSync },
    Regex("""^limite para|^expira""", RegexOption.IGNORE_CASE) to { TracoCampo.CalendarClock },
    Regex("""^varia[çc][ãa]o d[aeo] produt|germina|^pop\b|^popula|forrageira""", RegexOption.IGNORE_CASE) to { TracoCampo.Sprout },
    Regex("""^produtividade|^varia[çc][ãa]o d[aeo] pre|^[íi]ndice de vant""", RegexOption.IGNORE_CASE) to { TracoCampo.TrendingUp },
    Regex("""^l[íi]quido \(sc\)""", RegexOption.IGNORE_CASE) to { TracoCampo.Scale },
    Regex("""^pms${'$'}|^capacidade \(""", RegexOption.IGNORE_CASE) to { TracoCampo.Weight },
    Regex("""^espa[çc]""", RegexOption.IGNORE_CASE) to { TracoCampo.MoveHorizontal },
    Regex("""via de aplica""", RegexOption.IGNORE_CASE) to { TracoCampo.SprayCan },
    Regex("""^volume""", RegexOption.IGNORE_CASE) to { TracoCampo.FlaskRound },
    Regex("""^litros|^capac.*tanque""", RegexOption.IGNORE_CASE) to { TracoCampo.Fuel },
    Regex("""dire[çc][ãa]o.*vento""", RegexOption.IGNORE_CASE) to { TracoCampo.Wind },
    Regex("""insola[çc]""", RegexOption.IGNORE_CASE) to { TracoCampo.Sun },
    Regex("""^altitude""", RegexOption.IGNORE_CASE) to { TracoCampo.Mountain },
    Regex("""^l[âa]mina""", RegexOption.IGNORE_CASE) to { TracoCampo.Droplets },
    Regex("""^raio irrig""", RegexOption.IGNORE_CASE) to { TracoCampo.CircleDot },
    Regex("""^sentido de rot""", RegexOption.IGNORE_CASE) to { TracoCampo.RotateCw },
    Regex("""^ra[çc]a""", RegexOption.IGNORE_CASE) to { com.bragro.mobile.ui.domain.IconePecuaria },
    Regex("""^sexo|^lan[çc]ar (os )?juros""", RegexOption.IGNORE_CASE) to { TracoCampo.Split },
    Regex("""leite""", RegexOption.IGNORE_CASE) to { TracoCampo.Milk },
    Regex("""^causa da morte|^requisi|^manejo""", RegexOption.IGNORE_CASE) to { TracoCampo.ClipboardList },
    Regex("""^touro|s[êe]men""", RegexOption.IGNORE_CASE) to { TracoCampo.Dna },
    Regex("""^identifica[çc][ãa]o d|^grau de sangue""", RegexOption.IGNORE_CASE) to { TracoCampo.GitFork },
    Regex("""temperamento|^escore""", RegexOption.IGNORE_CASE) to { TracoCampo.Activity },
    Regex("""^entrada( \(r\${'$'}\))?${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.ArrowDownToLine },
    Regex("""^sa[íi]da( \(r\${'$'}\))?${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.ArrowUpFromLine },
    Regex("""^capital|^saldo inicial""", RegexOption.IGNORE_CASE) to { TracoCampo.Wallet },
    Regex("""^taxa${'$'}|exposto""", RegexOption.IGNORE_CASE) to { TracoCampo.Percent },
    Regex("""^montante|^c[âa]mbio|^moeda""", RegexOption.IGNORE_CASE) to { TracoCampo.Coins },
    Regex("""^exerc[íi]cio|^(de|at[ée])${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.CalendarDays },
    Regex("""^t[íi]tulo""", RegexOption.IGNORE_CASE) to { TracoCampo.TextCursor },
    Regex("""^tomador${'$'}|^cidade|^munic[íi]pio|^provedor""", RegexOption.IGNORE_CASE) to { TracoCampo.Building2 },
    Regex("""^contraparte""", RegexOption.IGNORE_CASE) to { TracoCampo.Handshake },
    Regex("""^forma${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.CreditCard },
    Regex("""^modalidade|^fase${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.Layers },
    Regex("""^estado${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.MapIcon },
    Regex("""^latitude|^longitude""", RegexOption.IGNORE_CASE) to { TracoCampo.Locate },
    Regex("""^crlv|^renavam|^cpf|^cnpj|^inscri[çc]""", RegexOption.IGNORE_CASE) to { TracoCampo.IdCard },
    Regex("""^ct-e""", RegexOption.IGNORE_CASE) to { TracoCampo.Truck },
    Regex("""^seguradora|^garantia""", RegexOption.IGNORE_CASE) to { TracoCampo.ShieldCheck },
    Regex("""^pr[óo]xima revis|^revis[ãa]o""", RegexOption.IGNORE_CASE) to { TracoCampo.Wrench },
    Regex("""^hist[óo]rico""", RegexOption.IGNORE_CASE) to { TracoCampo.History },
    Regex("""^mensagem""", RegexOption.IGNORE_CASE) to { TracoCampo.MessageSquare },
    Regex("""^foto""", RegexOption.IGNORE_CASE) to { TracoCampo.Camera },
    Regex("""^comprovante inpev""", RegexOption.IGNORE_CASE) to { TracoCampo.FileText },
    Regex("""^papel""", RegexOption.IGNORE_CASE) to { TracoCampo.Users },
    Regex("""^piloto|^pessoa""", RegexOption.IGNORE_CASE) to { TracoCampo.User },
    Regex("""^repetir senha""", RegexOption.IGNORE_CASE) to { TracoCampo.KeyRound },
    Regex("""^tamanho""", RegexOption.IGNORE_CASE) to { TracoCampo.Ruler },
    Regex("""^sistema""", RegexOption.IGNORE_CASE) to { TracoCampo.Settings2 },
    Regex("""^avalia|^melhor op""", RegexOption.IGNORE_CASE) to { TracoCampo.Star },
    Regex("""^im[óo]vel( |${'$'})""", RegexOption.IGNORE_CASE) to { TracoCampo.LandPlot },
    Regex("""di[âa]metro""", RegexOption.IGNORE_CASE) to { TracoCampo.Diameter },
    Regex("""^altura""", RegexOption.IGNORE_CASE) to { TracoCampo.MoveVertical },
    Regex("""^nome${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.Tag },
    Regex("""^alerta""", RegexOption.IGNORE_CASE) to { TracoCampo.TriangleAlert },
    Regex("""^lembr""", RegexOption.IGNORE_CASE) to { TracoCampo.AlarmClock },
    Regex("""^devolu[çc]""", RegexOption.IGNORE_CASE) to { TracoCampo.Undo2 },
    Regex("""^periodic|^despesa fixa""", RegexOption.IGNORE_CASE) to { TracoCampo.Repeat },
    Regex("""^recalcular""", RegexOption.IGNORE_CASE) to { TracoCampo.RefreshCw },
    Regex("""^emissor|^valor financiado""", RegexOption.IGNORE_CASE) to { TracoCampo.Landmark },
    Regex("""^conciliar|^link""", RegexOption.IGNORE_CASE) to { TracoCampo.LinkIcon },
    Regex("""^entra n[ao]""", RegexOption.IGNORE_CASE) to { TracoCampo.BookOpen },
    Regex("""terceirizado${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.UserCog },
    Regex("""^conferido""", RegexOption.IGNORE_CASE) to { TracoCampo.BadgeCheck },
    Regex("""^fixar""", RegexOption.IGNORE_CASE) to { TracoCampo.Pin },
    Regex("""^inicial${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.ChartColumn },
    Regex("""^(observa|anota|informa|descri|coment|motivo)""", RegexOption.IGNORE_CASE) to { TracoCampo.NotebookPen },
    Regex("""validade""", RegexOption.IGNORE_CASE) to { TracoCampo.CalendarCheck },
    Regex("""^senha""", RegexOption.IGNORE_CASE) to { TracoCampo.KeyRound },
    Regex("""^ca${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.HardHat },
    Regex("""^recebido${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.PackageCheck },
    Regex("""^safra|ano agr|^per[ií]odo""", RegexOption.IGNORE_CASE) to { TracoCampo.CalendarRange },
    Regex("""^data|vencimento|vcto|emiss|admiss|nascimento|entrega${'$'}|in[ií]cio|fim\b|pgto frete|aquisi""", RegexOption.IGNORE_CASE) to { TracoCampo.Calendar },
    Regex("""hor[áa]rio|^hora""", RegexOption.IGNORE_CASE) to { TracoCampo.Clock },
    Regex("""dias|prazo|tempo|^idade""", RegexOption.IGNORE_CASE) to { TracoCampo.Timer },
    Regex("""talh[ãa]o|piquete|pasto""", RegexOption.IGNORE_CASE) to { TracoCampo.Grid2x2 },
    Regex("""cultura|variedade|semente""", RegexOption.IGNORE_CASE) to { TracoCampo.Sprout },
    Regex("""gr[ãa]o|produto colhido""", RegexOption.IGNORE_CASE) to { TracoCampo.Wheat },
    Regex("""local|fazenda|armaz[ée]m|silo|destino|origem""", RegexOption.IGNORE_CASE) to { TracoCampo.MapPin },
    Regex("""[áa]rea|hectare|\bha\b|dist[âa]ncia""", RegexOption.IGNORE_CASE) to { TracoCampo.Ruler },
    Regex("""frota|trator|m[áa]quina|equip|opera[çc][ãa]o|implemento""", RegexOption.IGNORE_CASE) to { TracoCampo.Tractor },
    Regex("""ve[íi]culo|placa|transport|frete|motorista""", RegexOption.IGNORE_CASE) to { TracoCampo.Truck },
    Regex("""combust|diesel""", RegexOption.IGNORE_CASE) to { TracoCampo.Fuel },
    Regex("""oficina|servi[çc]o|manuten""", RegexOption.IGNORE_CASE) to { TracoCampo.Wrench },
    Regex("""respons|colaborador|funcion[áa]rio|operador|nome|autorizado|solicitante""", RegexOption.IGNORE_CASE) to { TracoCampo.User },
    Regex("""fun[çc][ãa]o|cargo|setor""", RegexOption.IGNORE_CASE) to { TracoCampo.Briefcase },
    Regex("""fornecedor|cliente|comprador|emitente|entidade|empresa|transportadora""", RegexOption.IGNORE_CASE) to { TracoCampo.Building2 },
    Regex("""banco|conta|ag[êe]ncia|pix""", RegexOption.IGNORE_CASE) to { TracoCampo.Landmark },
    Regex("""pagamento|forma de pg|condi[çc][ãa]o""", RegexOption.IGNORE_CASE) to { TracoCampo.CreditCard },
    Regex("""parcela""", RegexOption.IGNORE_CASE) to { TracoCampo.ListOrdered },
    Regex("""custo\s*/|custo por|/ha\b|m[ée]dia""", RegexOption.IGNORE_CASE) to { TracoCampo.Calculator },
    Regex("""%|percent|desconto %|juros %|umidade %|impureza""", RegexOption.IGNORE_CASE) to { TracoCampo.Percent },
    Regex("""total|valor|bruto|l[íi]quido a|pre[çc]o|unit[áa]rio|custo|sal[áa]rio|r\${'$'}|pago|juros|ajuste|desconto|adiant""", RegexOption.IGNORE_CASE) to { TracoCampo.Coins },
    Regex("""status|situa|confere|aprova|concilia""", RegexOption.IGNORE_CASE) to { TracoCampo.CircleDot },
    Regex("""categoria|subcategoria|tipo|classe|grupo""", RegexOption.IGNORE_CASE) to { TracoCampo.Tag },
    Regex("""ratead|rateio""", RegexOption.IGNORE_CASE) to { TracoCampo.Split },
    Regex("""item|itens|insumo|produto|material|pe[çc]a""", RegexOption.IGNORE_CASE) to { TracoCampo.Package },
    Regex("""unidade|\bun\.?${'$'}""", RegexOption.IGNORE_CASE) to { TracoCampo.Scale },
    Regex("""quantidade|qtd|saldo|estoque inicial|m[íi]nimo""", RegexOption.IGNORE_CASE) to { TracoCampo.ChartColumn },
    Regex("""vaz[ãa]o|dose|calda""", RegexOption.IGNORE_CASE) to { TracoCampo.Droplet },
    Regex("""umidade|chuva""", RegexOption.IGNORE_CASE) to { TracoCampo.Droplets },
    Regex("""temperatura""", RegexOption.IGNORE_CASE) to { TracoCampo.Thermometer },
    Regex("""estoque""", RegexOption.IGNORE_CASE) to { TracoCampo.Warehouse },
    Regex("""km|od[ôo]metro|hor[íi]metro|leitura""", RegexOption.IGNORE_CASE) to { TracoCampo.Gauge },
    Regex("""peso|tara|kg\b|ton""", RegexOption.IGNORE_CASE) to { TracoCampo.Weight },
    Regex("""animal|rebanho|lote de gado|brinco""", RegexOption.IGNORE_CASE) to { com.bragro.mobile.ui.domain.IconePecuaria },
    Regex("""telefone|celular|whats""", RegexOption.IGNORE_CASE) to { TracoCampo.Phone },
    Regex("""e-?mail""", RegexOption.IGNORE_CASE) to { TracoCampo.Mail },
    Regex("""cpf|cnpj|rg\b|documento|ie\b""", RegexOption.IGNORE_CASE) to { TracoCampo.IdCard },
    Regex("""nota|nf\b|doc|chave|cte|cupom|recibo""", RegexOption.IGNORE_CASE) to { TracoCampo.Receipt },
    Regex("""n[ºo°]\.?|n[úu]mero|o\.s\.|c[óo]digo|^id\b|lote|s[ée]rie|patrim""", RegexOption.IGNORE_CASE) to { TracoCampo.Hash },
    Regex("""f[áa]brica|marca|modelo""", RegexOption.IGNORE_CASE) to { TracoCampo.Factory },
    Regex("""arquivo|anexo|pdf""", RegexOption.IGNORE_CASE) to { TracoCampo.FileText },
    Regex("""lan[çc]amento""", RegexOption.IGNORE_CASE) to { TracoCampo.Banknote },
)

private val achadosCampo = java.util.concurrent.ConcurrentHashMap<String, Int>()

fun iconeDoCampo(nome: String): ImageVector? {
    val t = nome.trim().removeSuffix("*").trim()
    if (t.isEmpty() || t.length > 60) return null
    val i = achadosCampo.getOrPut(t) { REGRAS_CAMPO.indexOfFirst { it.first.containsMatchIn(t) } }
    val icone = if (i < 0) return null else REGRAS_CAMPO[i].second()
    // "% ..." só com desenho próprio: o símbolo não se repete no ícone.
    return if (t.startsWith("%") && icone === TracoCampo.Percent) null else icone
}
