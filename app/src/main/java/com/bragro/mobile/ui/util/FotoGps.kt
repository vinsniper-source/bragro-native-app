package com.bragro.mobile.ui.util

import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.exifinterface.media.ExifInterface
import com.bragro.mobile.data.AppLog
import com.bragro.mobile.data.model.FieldBoundaryDto
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** v451 (mockup aprovado, item 3) -- fotos com localização: posição do
 * aparelho no momento da foto, gravada dentro da própria foto (EXIF: data,
 * hora, latitude e longitude), e o talhão cadastrado (KML/KMZ) onde o ponto
 * cai. Tudo best-effort: sem permissão ou sem sinal, segue sem posição. */
object FotoGps {
    fun posicao(context: Context): Location? = try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { lm?.isProviderEnabled(it) == true }
            .mapNotNull { lm?.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
    } catch (e: SecurityException) {
        null
    } catch (e: Exception) {
        AppLog.e("FotoGps", "Falha ao ler a posição do aparelho", e)
        null
    }

    /** Devolve a mesma foto (JPEG) com data/hora e posição no EXIF. */
    fun comGps(context: Context, jpeg: ByteArray, lat: Double?, lng: Double?): ByteArray = try {
        val f = File.createTempFile("gps_", ".jpg", context.cacheDir)
        f.writeBytes(jpeg)
        val exif = ExifInterface(f.absolutePath)
        val agora = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).format(Date())
        exif.setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, agora)
        exif.setAttribute(ExifInterface.TAG_DATETIME, agora)
        if (lat != null && lng != null) exif.setLatLong(lat, lng)
        exif.saveAttributes()
        val out = f.readBytes()
        f.delete()
        out
    } catch (e: Exception) {
        AppLog.e("FotoGps", "Falha ao gravar a posição na foto", e)
        jpeg
    }

    /** Talhão (FieldBoundary) que contém o ponto, ou null. */
    fun talhaoDoPonto(talhoes: List<FieldBoundaryDto>, lat: Double, lng: Double): FieldBoundaryDto? =
        talhoes.firstOrNull { b -> b.geojson?.let { poligonos(it).any { anel -> dentro(anel, lng, lat) } } == true }

    private fun poligonos(g: JsonElement): List<List<Pair<Double, Double>>> {
        val o = g as? JsonObject ?: return emptyList()
        return when (o["type"]?.jsonPrimitive?.content) {
            "FeatureCollection" -> (o["features"] as? JsonArray)?.flatMap { poligonos(it) } ?: emptyList()
            "Feature" -> o["geometry"]?.let { poligonos(it) } ?: emptyList()
            "GeometryCollection" -> (o["geometries"] as? JsonArray)?.flatMap { poligonos(it) } ?: emptyList()
            "Polygon" -> listOfNotNull((o["coordinates"] as? JsonArray)?.firstOrNull()?.let { anel(it) })
            "MultiPolygon" -> (o["coordinates"] as? JsonArray)?.mapNotNull { p -> (p as? JsonArray)?.firstOrNull()?.let { anel(it) } } ?: emptyList()
            else -> emptyList()
        }
    }

    private fun anel(e: JsonElement): List<Pair<Double, Double>>? =
        (e as? JsonArray)?.mapNotNull { p ->
            val a = p as? JsonArray ?: return@mapNotNull null
            val x = a.getOrNull(0)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
            val y = a.getOrNull(1)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
            x to y
        }?.takeIf { it.size >= 3 }

    /** Ponto no polígono (raio). Coordenadas GeoJSON: x = longitude, y = latitude. */
    private fun dentro(anel: List<Pair<Double, Double>>, x: Double, y: Double): Boolean {
        var d = false
        var j = anel.size - 1
        for (i in anel.indices) {
            val (xi, yi) = anel[i]
            val (xj, yj) = anel[j]
            if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) d = !d
            j = i
        }
        return d
    }
}
