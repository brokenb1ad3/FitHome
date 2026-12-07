package vn.fithome.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

/** Lỗi đã được dịch sang thông báo tiếng Việt để hiển thị. */
class AppException(message: String, val unauthorized: Boolean = false) : Exception(message)

class Repository(
    private val api: ApiService,
    private val tokens: TokenStore,
    private val json: Json,
) {
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _program = MutableStateFlow<Program?>(null)
    val program: StateFlow<Program?> = _program.asStateFlow()

    /** Tăng mỗi khi dữ liệu tập luyện thay đổi để các màn hình tải lại. */
    private val _refresh = MutableStateFlow(0)
    val refresh: StateFlow<Int> = _refresh.asStateFlow()
    private fun notifyChanged() { _refresh.value++ }

    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: HttpException) {
        val msg = e.response()?.errorBody()?.string()?.let {
            runCatching { json.decodeFromString(ErrorBody.serializer(), it).message }.getOrNull()
        }
        Result.failure(AppException(msg ?: "Có lỗi xảy ra (mã ${e.code()})", unauthorized = e.code() == 401))
    } catch (e: IOException) {
        Result.failure(AppException("Không kết nối được máy chủ. Kiểm tra backend đã chạy chưa."))
    } catch (e: Exception) {
        Result.failure(AppException(e.message ?: "Có lỗi xảy ra"))
    }

    suspend fun hasToken(): Boolean = tokens.load() != null

    suspend fun login(email: String, password: String) = call {
        api.login(LoginRequest(email.trim(), password)).also { onAuth(it) }.user
    }

    suspend fun register(name: String, email: String, password: String) = call {
        api.register(RegisterRequest(name.trim(), email.trim(), password)).also { onAuth(it) }.user
    }

    private suspend fun onAuth(res: AuthResponse) {
        tokens.save(res.token)
        _user.value = res.user
    }

    suspend fun logout() {
        tokens.clear()
        _user.value = null
        _program.value = null
    }

    suspend fun loadMe() = call { api.me().also { _user.value = it } }

    suspend fun updateProfile(req: ProfileUpdateRequest) = call {
        api.updateProfile(req).also {
            _user.value = it.user
            if (it.programChanged) _program.value = null
            notifyChanged()
        }
    }

    suspend fun updateName(name: String) = call {
        api.updateName(NameUpdateRequest(name.trim())).also { _user.value = it.user }.user
    }

    suspend fun loadProgram() = call { api.currentProgram().also { _program.value = it } }

    suspend fun exercises(q: String?, muscle: String?, level: Int?, equipment: String?) =
        call { api.exercises(q?.ifBlank { null }, muscle, level, equipment) }

    suspend fun exercise(code: String) = call { api.exercise(code) }

    suspend fun saveSession(req: SessionRequest) = call {
        api.saveSession(req).also { notifyChanged() }
    }

    suspend fun saveSingleSession(req: SingleSessionRequest) = call {
        api.saveSingleSession(req).also { notifyChanged() }
    }

    suspend fun progress() = call { api.progress() }

    suspend fun sessions() = call { api.sessions() }

    suspend fun adjustments() = call { api.adjustments() }

    suspend fun simulateWeek(scenario: String) = call {
        api.simulateWeek(SimulateRequest(scenario)).also {
            _program.value = it.program
            loadMe()
            notifyChanged()
        }
    }
}
