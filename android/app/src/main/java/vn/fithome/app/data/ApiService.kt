package vn.fithome.app.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @GET("me")
    suspend fun me(): User

    @PUT("me/profile")
    suspend fun updateProfile(@Body body: ProfileUpdateRequest): ProfileUpdateResponse

    @PUT("me/profile")
    suspend fun updateName(@Body body: NameUpdateRequest): ProfileUpdateResponse

    @GET("exercises")
    suspend fun exercises(
        @Query("q") q: String? = null,
        @Query("muscle") muscle: String? = null,
        @Query("level") level: Int? = null,
        @Query("equipment") equipment: String? = null,
    ): List<Exercise>

    @GET("exercises/{code}")
    suspend fun exercise(@Path("code") code: String): Exercise

    @GET("programs/current")
    suspend fun currentProgram(): Program

    @GET("programs/adjustments")
    suspend fun adjustments(): List<Adjustment>

    @POST("sessions")
    suspend fun saveSession(@Body body: SessionRequest): SessionResponse

    @POST("sessions/single")
    suspend fun saveSingleSession(@Body body: SingleSessionRequest): SessionResponse

    @GET("sessions")
    suspend fun sessions(@Query("limit") limit: Int = 20): List<WorkoutSession>

    @GET("progress/summary")
    suspend fun progress(): ProgressSummary

    @POST("debug/simulate-week")
    suspend fun simulateWeek(@Body body: SimulateRequest): SimulateResponse
}
