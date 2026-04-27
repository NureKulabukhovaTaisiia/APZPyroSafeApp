package ua.raccreed.apzpyrosafeapp.data.local.db.mapper

import ua.raccreed.apzpyrosafeapp.data.local.db.entity.EventEntity
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.ScenarioEntity
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.SensorEntity
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.UserEntity
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.ZoneEntity
import ua.raccreed.apzpyrosafeapp.data.model.EventItem
import ua.raccreed.apzpyrosafeapp.data.model.Scenario
import ua.raccreed.apzpyrosafeapp.data.model.Sensor
import ua.raccreed.apzpyrosafeapp.data.model.UserInfo
import ua.raccreed.apzpyrosafeapp.data.model.UserListItem
import ua.raccreed.apzpyrosafeapp.data.model.Zone

fun Zone.toEntity() = ZoneEntity(
    id = id,
    zoneName = zoneName,
    floor = floor,
    area = area
)

fun ZoneEntity.toDto() = Zone(
    id = id,
    zoneName = zoneName,
    floor = floor,
    area = area
)

fun Sensor.toEntity() = SensorEntity(
    id = id,
    sensorName = sensorName,
    sensorValue = sensorValue,
    sensorType = sensorType,
    status = status,
    zoneId = zoneID
)

fun SensorEntity.toDto() = Sensor(
    id = id,
    sensorName = sensorName,
    sensorValue = sensorValue,
    sensorType = sensorType,
    status = status,
    zoneID = zoneId
)

fun Scenario.toEntity() = ScenarioEntity(
    id = id,
    scenarioType = scenarioType,
    description = description,
    priority = priority,
    isActive = isActive
)

fun ScenarioEntity.toDto() = Scenario(
    id = id,
    scenarioType = scenarioType,
    description = description,
    priority = priority,
    isActive = isActive
)

fun EventItem.toEntity() = EventEntity(
    id = id,
    sensorId = sensorID,
    scenarioId = scenarioID,
    sensorName = sensorName,
    scenarioName = scenarioName,
    description = description,
    severity = severity,
    status = status,
    createdAt = createdAt,
    resolvedAt = resolvedAt,
    resolvedByName = resolvedByName
)

fun EventEntity.toDto() = EventItem(
    id = id,
    sensorID = sensorId,
    scenarioID = scenarioId,
    sensorName = sensorName,
    scenarioName = scenarioName,
    description = description,
    severity = severity,
    status = status,
    createdAt = createdAt,
    resolvedAt = resolvedAt,
    resolvedByName = resolvedByName
)

fun UserListItem.toEntity() = UserEntity(
    id = id,
    username = username,
    email = email,
    phone = phone,
    userRole = userRole
)

fun UserEntity.toUserListItem() = UserListItem(
    id = id,
    username = username,
    email = email,
    phone = phone,
    userRole = userRole
)

/** Кеш поточного користувача (модель UserInfo без телефону). */
fun UserInfo.toEntity() = UserEntity(
    id = id,
    username = username,
    email = email,
    phone = null,
    userRole = userRole
)

fun UserEntity.toUserInfo() = UserInfo(
    id = id,
    username = username.orEmpty(),
    email = email.orEmpty(),
    userRole = userRole == true
)
