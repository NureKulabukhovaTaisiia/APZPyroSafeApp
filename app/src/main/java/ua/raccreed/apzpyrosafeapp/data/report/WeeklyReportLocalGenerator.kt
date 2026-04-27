package ua.raccreed.apzpyrosafeapp.data.report

import ua.raccreed.apzpyrosafeapp.data.model.EventItem
import ua.raccreed.apzpyrosafeapp.data.model.Sensor
import ua.raccreed.apzpyrosafeapp.data.model.Zone
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Текстовий звіт за тиждень — та сама логіка, що на Razor WeeklyReportModel,
 * але без POST на сторінку (уникає HTTP 400 / прив’язки до Razor).
 */
object WeeklyReportLocalGenerator {

    private val fmtDate = DateTimeFormatter.ofPattern("dd.MM.yyyy").withLocale(Locale.UK)
    private val fmtDateTime = DateTimeFormatter.ofPattern("dd.MM HH:mm").withLocale(Locale.UK)
    private val fmtFileStamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm").withLocale(Locale.UK)
    private val fmtGenerated = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withLocale(Locale.UK)
    private val zoneIdSafe = Regex("[^a-zA-Z0-9_-]")

    fun build(
        zoneId: Int,
        comment: String,
        guardUsername: String,
        zones: List<Zone>,
        sensorsAll: List<Sensor>,
        eventsAll: List<EventItem>
    ): Pair<String, String> {
        require(zoneId >= 0) { "Некоректна зона" }

        val zoneIds = zones.map { it.id }.toSet()
        val sensors = sensorsAll.filter { it.zoneID != null && it.zoneID in zoneIds }
        val sensorIds = sensors.map { it.id }.toSet()
        val weekAgo = Instant.now().minus(7, ChronoUnit.DAYS)
        val weekAgoMs = weekAgo.toEpochMilli()
        val events = eventsAll
            .filter { e ->
                val sid = e.sensorID ?: return@filter false
                sid in sensorIds && parseCreated(e.createdAt) >= weekAgoMs
            }
            .sortedByDescending { parseCreated(it.createdAt) }

        val z = ZoneId.systemDefault()
        val sb = StringBuilder()
        sb.appendLine("=".repeat(80))
        sb.appendLine(" ЗВІТ ПО СИСТЕМІ PYROSAFE")
        sb.appendLine(
            " ${fmtDate.format(weekAgo.atZone(z))} – ${fmtDate.format(Instant.now().atZone(z))}"
        )
        sb.appendLine("=".repeat(80))
        sb.appendLine()

        if (zoneId == 0) {
            sb.appendLine("ВСІ ЗОНИ: ${zones.size} | Загальна площа: ${zones.sumOf { it.area ?: 0.0 }} м²")
            sb.appendLine("Сенсорів всього: ${sensors.size} | Івентів за тиждень: ${events.size}")
            sb.appendLine()
            sb.appendLine("ДЕТАЛІ ПО ЗОНАХ:")
            sb.appendLine()
        }

        for (zone in zones) {
            if (zoneId != 0) {
                sb.appendLine(
                    "Зона: ${zone.zoneName ?: "—"} | Поверх: ${zone.floor ?: "—"} | Площа: ${zone.area ?: "—"} м²"
                )
                sb.appendLine(
                    "Сенсорів: ${sensors.count { it.zoneID == zone.id }} | Івентів за тиждень: " +
                        "${events.count { e -> sensorZoneId(e, sensors) == zone.id }}"
                )
                sb.appendLine()
            } else {
                sb.appendLine(
                    "ЗОНА: ${zone.zoneName ?: "—"} | Поверх: ${zone.floor ?: "—"} | Площа: ${zone.area ?: "—"} м²"
                )
                sb.appendLine(
                    "Сенсорів: ${sensors.count { it.zoneID == zone.id }} | Івентів за тиждень: " +
                        "${events.count { e -> sensorZoneId(e, sensors) == zone.id }}"
                )
                sb.appendLine()
            }

            sb.appendLine("СЕНСОРИ:")
            val zoneSensors = sensors.filter { it.zoneID == zone.id }
            if (zoneSensors.isNotEmpty()) {
                zoneSensors.forEach { s ->
                    sb.appendLine(" • ${s.sensorName} (${s.sensorType ?: "—"}) — ${s.sensorValue ?: "—"}")
                }
            } else {
                sb.appendLine(" — Немає сенсорів —")
            }
            sb.appendLine()

            sb.appendLine("ІВЕНТИ:")
            val zoneEvents = events.filter { e -> sensorZoneId(e, sensors) == zone.id }
            if (zoneEvents.isNotEmpty()) {
                zoneEvents.forEach { e ->
                    val resolved = if (e.status.equals("Resolved", ignoreCase = true)) {
                        "Вирішено: ${e.resolvedByName ?: "—"}"
                    } else {
                        "НЕ ВИРІШЕНО"
                    }
                    val ts = formatEventTime(e.createdAt, z)
                    sb.appendLine(
                        " • [$ts] #${e.id} | ${e.sensorName ?: "—"} | ${e.severity ?: "—"} | $resolved"
                    )
                    sb.appendLine(" ${e.description ?: ""}")
                }
            } else {
                sb.appendLine(" — Немає івентів за тиждень —")
            }
            sb.appendLine()
        }

        sb.appendLine("КОМЕНТАР ОХОРОНЦЯ:")
        sb.appendLine(comment.ifBlank { "Без коментарів" })
        sb.appendLine()
        sb.appendLine("Згенеровано: ${fmtGenerated.format(Instant.now().atZone(z))}")
        sb.appendLine("Охоронець: $guardUsername")
        sb.appendLine("=".repeat(80))

        val reportText = sb.toString()
        val safeZoneName = if (zoneId == 0) {
            "All_Zones"
        } else {
            zoneIdSafe.replace(zones.first().zoneName ?: "Unknown", "_")
        }
        val stamp = fmtFileStamp.format(Instant.now().atZone(z))
        val fileName = "PyroSafe_Звіт_${safeZoneName}_$stamp.txt"
        return fileName to reportText
    }

    private fun sensorZoneId(e: EventItem, sensors: List<Sensor>): Int? {
        val sid = e.sensorID ?: return null
        return sensors.find { it.id == sid }?.zoneID
    }

    private fun parseCreated(iso: String?): Long {
        if (iso.isNullOrBlank()) return 0L
        return try {
            Instant.parse(iso).toEpochMilli()
        } catch (_: Exception) {
            try {
                java.time.OffsetDateTime.parse(iso).toInstant().toEpochMilli()
            } catch (_: Exception) {
                0L
            }
        }
    }

    private fun formatEventTime(iso: String?, zone: ZoneId): String {
        if (iso.isNullOrBlank()) return "—"
        return try {
            fmtDateTime.format(Instant.parse(iso).atZone(zone))
        } catch (_: Exception) {
            try {
                fmtDateTime.format(java.time.OffsetDateTime.parse(iso).toInstant().atZone(zone))
            } catch (_: Exception) {
                iso
            }
        }
    }
}
