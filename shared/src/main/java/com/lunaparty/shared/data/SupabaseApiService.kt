package com.lunaparty.shared.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SupabaseAuthRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class SupabaseIdTokenRequest(
    val provider: String = "google",
    val id_token: String
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthUser(
    val id: String = "",
    val email: String? = null
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthResponse(
    val access_token: String? = null,
    val refresh_token: String? = null,
    val user: SupabaseAuthUser? = null
)

interface SupabaseApiService {
    @POST("auth/v1/signup")
    suspend fun signUpWithEmail(@Body body: SupabaseAuthRequest): Response<SupabaseAuthResponse>

    @POST("auth/v1/token?grant_type=password")
    suspend fun signInWithEmail(@Body body: SupabaseAuthRequest): Response<SupabaseAuthResponse>

    @POST("auth/v1/token?grant_type=id_token")
    suspend fun signInWithGoogleIdToken(@Body body: SupabaseIdTokenRequest): Response<SupabaseAuthResponse>

    // Payment Settings (IBAN, SadaPay, Holder Name)
    @GET("rest/v1/payment_settings?select=*")
    suspend fun getPaymentSettings(): Response<List<PaymentSettings>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/payment_settings")
    suspend fun upsertPaymentSettings(@Body settings: PaymentSettings): Response<List<PaymentSettings>>

    // Users
    @GET("rest/v1/users?select=*")
    suspend fun getUsers(): Response<List<UserProfile>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/users")
    suspend fun upsertUser(@Body user: UserProfile): Response<List<UserProfile>>

    // Moments & Comments
    @GET("rest/v1/moments?select=*&order=createdAtMs.desc")
    suspend fun getMoments(): Response<List<MomentPost>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/moments")
    suspend fun upsertMoment(@Body moment: MomentPost): Response<List<MomentPost>>

    @DELETE("rest/v1/moments")
    suspend fun deleteMoment(@Query("id") idFilter: String): Response<Unit>

    @GET("rest/v1/moment_comments?select=*&order=createdAtMs.asc")
    suspend fun getMomentComments(@Query("momentId") momentIdFilter: String): Response<List<MomentComment>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/moment_comments")
    suspend fun insertMomentComment(@Body comment: MomentComment): Response<List<MomentComment>>

    // Voice Rooms, Seats & Messages
    @GET("rest/v1/rooms?select=*&order=listenerCount.desc")
    suspend fun getRooms(): Response<List<VoiceRoom>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/rooms")
    suspend fun upsertRoom(@Body room: VoiceRoom): Response<List<VoiceRoom>>

    @GET("rest/v1/room_seats?select=*&order=seatIndex.asc")
    suspend fun getRoomSeats(@Query("roomId") roomIdFilter: String): Response<List<RoomSeat>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/room_seats")
    suspend fun upsertRoomSeat(@Body seat: RoomSeat): Response<List<RoomSeat>>

    @GET("rest/v1/room_messages?select=*&order=createdAtMs.asc")
    suspend fun getRoomMessages(@Query("roomId") roomIdFilter: String): Response<List<RoomMessage>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/room_messages")
    suspend fun insertRoomMessage(@Body msg: RoomMessage): Response<List<RoomMessage>>

    // Conversations & Private Messages
    @GET("rest/v1/conversations?select=*&order=updatedAtMs.desc")
    suspend fun getConversations(): Response<List<Conversation>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/conversations")
    suspend fun upsertConversation(@Body convo: Conversation): Response<List<Conversation>>

    @GET("rest/v1/private_messages?select=*&order=createdAtMs.asc")
    suspend fun getPrivateMessages(@Query("conversationId") convoIdFilter: String): Response<List<PrivateMessage>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/private_messages")
    suspend fun insertPrivateMessage(@Body msg: PrivateMessage): Response<List<PrivateMessage>>

    // Matches
    @GET("rest/v1/matches?select=*")
    suspend fun getMatches(): Response<List<UserMatch>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/matches")
    suspend fun upsertMatch(@Body match: UserMatch): Response<List<UserMatch>>

    // Coin Packages
    @GET("rest/v1/coin_packages?select=*&order=sortOrder.asc")
    suspend fun getCoinPackages(): Response<List<CoinPackage>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/coin_packages")
    suspend fun upsertCoinPackage(@Body pkg: CoinPackage): Response<List<CoinPackage>>

    @DELETE("rest/v1/coin_packages")
    suspend fun deleteCoinPackage(@Query("id") idFilter: String): Response<Unit>

    // Resellers
    @GET("rest/v1/resellers?select=*")
    suspend fun getResellers(): Response<List<Reseller>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/resellers")
    suspend fun upsertReseller(@Body reseller: Reseller): Response<List<Reseller>>

    @DELETE("rest/v1/resellers")
    suspend fun deleteReseller(@Query("id") idFilter: String): Response<Unit>

    // Top-Up Requests
    @GET("rest/v1/topup_requests?select=*&order=createdAtMs.desc")
    suspend fun getTopUpRequests(): Response<List<TopUpRequest>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/topup_requests")
    suspend fun upsertTopUpRequest(@Body req: TopUpRequest): Response<List<TopUpRequest>>

    // Agencies & Withdrawals
    @GET("rest/v1/agencies?select=*")
    suspend fun getAgencies(): Response<List<Agency>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/agencies")
    suspend fun upsertAgency(@Body agency: Agency): Response<List<Agency>>

    @GET("rest/v1/withdrawals?select=*&order=createdAtMs.desc")
    suspend fun getWithdrawals(): Response<List<WithdrawalRequest>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/withdrawals")
    suspend fun upsertWithdrawal(@Body req: WithdrawalRequest): Response<List<WithdrawalRequest>>

    // Voice Packs
    @GET("rest/v1/voice_packs?select=*")
    suspend fun getVoicePacks(): Response<List<VoicePack>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/voice_packs")
    suspend fun upsertVoicePack(@Body pack: VoicePack): Response<List<VoicePack>>

    // Verification Logs
    @GET("rest/v1/verification_logs?select=*&order=createdAtMs.desc")
    suspend fun getVerificationLogs(): Response<List<VerificationLog>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/verification_logs")
    suspend fun insertVerificationLog(@Body log: VerificationLog): Response<List<VerificationLog>>

    // Visitors
    @GET("rest/v1/visitors?select=*&order=visitedAtMs.desc")
    suspend fun getVisitors(@Query("targetUserId") targetUidFilter: String): Response<List<ProfileVisitor>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/visitors")
    suspend fun upsertVisitor(@Body visitor: ProfileVisitor): Response<List<ProfileVisitor>>
}

object SupabaseClientFactory {
    fun create(config: AppRuntimeConfig, accessTokenProvider: () -> String?): SupabaseApiService? {
        if (!config.isSupabaseConfigured) return null
        val normalizedBase = config.supabaseUrl.trimEnd('/') + "/"
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val token = accessTokenProvider()?.takeIf { it.isNotBlank() } ?: config.supabaseAnonKey
                val req = chain.request().newBuilder()
                    .header("apikey", config.supabaseAnonKey)
                    .header("Authorization", "Bearer $token")
                    .header("Content-Type", "application/json")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logger)
            .build()

        return Retrofit.Builder()
            .baseUrl(normalizedBase)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseApiService::class.java)
    }
}
