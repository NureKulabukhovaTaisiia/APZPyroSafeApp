package ua.raccreed.apzpyrosafeapp.data.model

import com.google.gson.annotations.SerializedName

data class Zone(
    val id: Int,
    val zoneName: String?,
    val floor: Int?,
    val area: Double?
)

data class CreateZoneRequest(
    val zoneName: String,
    val floor: Int,
    val area: Double
)

data class Sensor(
    val id: Int,
    val sensorName: String?,
    val sensorValue: String?,
    val sensorType: String?,
    val status: String?,
    @SerializedName("zoneID") val zoneID: Int?
)

data class CreateSensorRequest(
    val sensorName: String,
    val sensorValue: String,
    val sensorType: String,
    val status: String,
    @SerializedName("zoneID") val zoneID: Int
)

data class Scenario(
    val id: Int,
    val scenarioType: String?,
    val description: String?,
    val priority: String?,
    val isActive: Boolean?
)

data class CreateScenarioRequest(
    val scenarioType: String,
    val description: String,
    val priority: String,
    val isActive: Boolean
)

data class EventItem(
    val id: Int,
    @SerializedName("sensorID") val sensorID: Int?,
    @SerializedName("scenarioID") val scenarioID: Int?,
    val sensorName: String?,
    val scenarioName: String?,
    val description: String?,
    val severity: String?,
    val status: String?,
    val createdAt: String?,
    val resolvedAt: String?,
    val resolvedByName: String?
)

/** Тіло POST/PUT api/events — camelCase як у ASP.NET (PropertyNamingPolicy.CamelCase). */
data class CreateEventRequest(
    val sensorID: Int,
    val scenarioID: Int? = null,
    val description: String,
    val severity: String? = null,
    val status: String? = null
)

/** Відповідь POST api/events (сервер повертає success + id, не повний EventItem). */
data class CreateEventApiResponse(
    val success: Boolean,
    val id: Int,
    val message: String? = null
)

/** Список користувачів (адмін API). */
data class UserListItem(
    val id: Int,
    val username: String?,
    val email: String?,
    val phone: String?,
    val userRole: Boolean?
)

data class UpdateUserRequest(
    val username: String,
    val email: String,
    val phone: String?,
    val userRole: Boolean,
    /** Порожній рядок — не змінювати пароль (якщо сервер підтримує). */
    val password: String = ""
)
