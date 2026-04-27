package ua.raccreed.apzpyrosafeapp.data.repository

import ua.raccreed.apzpyrosafeapp.data.model.*
import ua.raccreed.apzpyrosafeapp.data.network.RetrofitClient
import ua.raccreed.apzpyrosafeapp.data.report.WeeklyReportLocalGenerator
import okhttp3.ResponseBody
import retrofit2.Response

class PyroSafeRepository {

    private val api = RetrofitClient.api

    private fun <T> Response<T>.bodyOrError(): T {
        if (!isSuccessful) {
            val err = errorBody()?.string().orEmpty()
            throw IllegalStateException(err.ifBlank { "HTTP ${code()}" })
        }
        return body()
            ?: throw IllegalStateException("Порожня відповідь")
    }

    private fun Response<ResponseBody>.unitOrError() {
        try {
            if (!isSuccessful) {
                val err = errorBody()?.string().orEmpty()
                throw IllegalStateException(err.ifBlank { "HTTP ${code()}" })
            }
        } finally {
            body()?.close()
            errorBody()?.close()
        }
    }

    suspend fun getZones(): List<Zone> = api.getZones().bodyOrError()

    suspend fun getZone(id: Int): Zone = api.getZone(id).bodyOrError()

    suspend fun createZone(req: CreateZoneRequest): Zone = api.createZone(req).bodyOrError()

    suspend fun updateZone(id: Int, req: CreateZoneRequest): Zone {
        api.updateZone(id, req).unitOrError()
        return getZone(id)
    }

    suspend fun deleteZone(id: Int) = api.deleteZone(id).unitOrError()

    suspend fun getSensors(): List<Sensor> = api.getSensors().bodyOrError()

    suspend fun createSensor(req: CreateSensorRequest): Sensor = api.createSensor(req).bodyOrError()

    suspend fun updateSensor(id: Int, req: CreateSensorRequest): Sensor {
        api.updateSensor(id, req).unitOrError()
        return api.getSensor(id).bodyOrError()
    }

    suspend fun deleteSensor(id: Int) = api.deleteSensor(id).unitOrError()

    suspend fun getScenarios(): List<Scenario> = api.getScenarios().bodyOrError()

    suspend fun createScenario(req: CreateScenarioRequest): Scenario =
        api.createScenario(req).bodyOrError()

    suspend fun updateScenario(id: Int, req: CreateScenarioRequest): Scenario {
        api.updateScenario(id, req).unitOrError()
        return api.getScenario(id).bodyOrError()
    }

    suspend fun deleteScenario(id: Int) = api.deleteScenario(id).unitOrError()

    suspend fun getEvents(): List<EventItem> = api.getEvents().bodyOrError()

    suspend fun getEvent(id: Int): EventItem = api.getEvent(id).bodyOrError()

    suspend fun createEvent(req: CreateEventRequest): EventItem {
        val r = api.createEvent(req)
        if (!r.isSuccessful) {
            val err = r.errorBody()?.string().orEmpty()
            throw IllegalStateException(err.ifBlank { "HTTP ${r.code()}" })
        }
        val summary = r.body() ?: throw IllegalStateException("Порожня відповідь")
        if (!summary.success) {
            throw IllegalStateException(summary.message ?: "Не вдалося створити івент")
        }
        return getEvent(summary.id)
    }

    suspend fun updateEvent(id: Int, req: CreateEventRequest): EventItem {
        api.updateEvent(id, req).unitOrError()
        return getEvent(id)
    }

    suspend fun resolveEvent(id: Int) = api.resolveEvent(id).unitOrError()

    suspend fun deleteEvent(id: Int) = api.deleteEvent(id).unitOrError()

    /**
     * Текстовий звіт за 7 днів — формується на пристрої з тих самих API (зони / сенсори / івенти),
     * без Razor POST (уникає HTTP 400).
     */
    suspend fun generateWeeklyReport(
        zoneId: Int,
        comment: String,
        guardUsername: String
    ): Pair<String, String> {
        require(zoneId >= 0) { "Некоректна зона" }
        val zones = when (zoneId) {
            0 -> getZones()
            else -> listOf(getZone(zoneId))
        }
        if (zones.isEmpty()) {
            throw IllegalStateException("Немає зон для звіту")
        }
        val sensors = getSensors()
        val events = getEvents()
        return WeeklyReportLocalGenerator.build(
            zoneId,
            comment.trim().ifBlank { "Без коментарів" },
            guardUsername,
            zones,
            sensors,
            events
        )
    }

    suspend fun getUsers(): List<UserListItem> = api.getUsers().bodyOrError()

    suspend fun getUser(id: Int): UserListItem = api.getUserById(id).bodyOrError()

    suspend fun createUser(req: RegisterRequest): RegisterResponse =
        api.register(req).bodyOrError()

    suspend fun updateUser(id: Int, req: UpdateUserRequest): UserListItem {
        api.updateUser(id, req).unitOrError()
        return getUser(id)
    }

    suspend fun deleteUser(id: Int) = api.deleteUser(id).unitOrError()
}
