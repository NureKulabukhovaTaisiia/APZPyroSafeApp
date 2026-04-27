package ua.raccreed.apzpyrosafeapp.data.network

import ua.raccreed.apzpyrosafeapp.data.model.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/users/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/users")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @GET("api/users/me")
    suspend fun getCurrentUser(): Response<UserInfo>

    @GET("api/users")
    suspend fun getUsers(): Response<List<UserListItem>>

    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: Int): Response<UserListItem>

    @PUT("api/users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body body: UpdateUserRequest): Response<ResponseBody>

    @DELETE("api/users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): Response<ResponseBody>

    @GET("api/zones")
    suspend fun getZones(): Response<List<Zone>>

    @GET("api/zones/{id}")
    suspend fun getZone(@Path("id") id: Int): Response<Zone>

    @POST("api/zones")
    suspend fun createZone(@Body body: CreateZoneRequest): Response<Zone>

    @PUT("api/zones/{id}")
    suspend fun updateZone(@Path("id") id: Int, @Body body: CreateZoneRequest): Response<ResponseBody>

    @DELETE("api/zones/{id}")
    suspend fun deleteZone(@Path("id") id: Int): Response<ResponseBody>

    @GET("api/sensors")
    suspend fun getSensors(): Response<List<Sensor>>

    @GET("api/sensors/{id}")
    suspend fun getSensor(@Path("id") id: Int): Response<Sensor>

    @POST("api/sensors")
    suspend fun createSensor(@Body body: CreateSensorRequest): Response<Sensor>

    @PUT("api/sensors/{id}")
    suspend fun updateSensor(@Path("id") id: Int, @Body body: CreateSensorRequest): Response<ResponseBody>

    @DELETE("api/sensors/{id}")
    suspend fun deleteSensor(@Path("id") id: Int): Response<ResponseBody>

    @GET("api/scenarios")
    suspend fun getScenarios(): Response<List<Scenario>>

    @GET("api/scenarios/{id}")
    suspend fun getScenario(@Path("id") id: Int): Response<Scenario>

    @POST("api/scenarios")
    suspend fun createScenario(@Body body: CreateScenarioRequest): Response<Scenario>

    @PUT("api/scenarios/{id}")
    suspend fun updateScenario(@Path("id") id: Int, @Body body: CreateScenarioRequest): Response<ResponseBody>

    @DELETE("api/scenarios/{id}")
    suspend fun deleteScenario(@Path("id") id: Int): Response<ResponseBody>

    @GET("api/events")
    suspend fun getEvents(): Response<List<EventItem>>

    @POST("api/events")
    suspend fun createEvent(@Body body: CreateEventRequest): Response<CreateEventApiResponse>

    @GET("api/events/{id}")
    suspend fun getEvent(@Path("id") id: Int): Response<EventItem>

    @PUT("api/events/{id}")
    suspend fun updateEvent(@Path("id") id: Int, @Body body: CreateEventRequest): Response<ResponseBody>

    @PATCH("api/events/{id}/resolve")
    suspend fun resolveEvent(@Path("id") id: Int): Response<ResponseBody>

    @DELETE("api/events/{id}")
    suspend fun deleteEvent(@Path("id") id: Int): Response<ResponseBody>
}
