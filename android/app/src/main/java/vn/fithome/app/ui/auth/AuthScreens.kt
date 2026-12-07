package vn.fithome.app.ui.auth

import vn.fithome.app.ui.theme.Ocean
import vn.fithome.app.ui.theme.Accent
import vn.fithome.app.ui.common.GradientHeader
import vn.fithome.app.ui.common.FitTextField
import vn.fithome.app.ui.common.ErrorBanner
import vn.fithome.app.ui.common.AppLogo
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import vn.fithome.app.R
import vn.fithome.app.data.User
import vn.fithome.app.ui.common.rememberRepository

/** Phần đầu gradient với logo (hiện dần + trượt nhẹ khi mở màn hình). */
@Composable
private fun AuthHero(subtitle: String, onBack: (() -> Unit)? = null) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val anim by animateFloatAsState(if (shown) 1f else 0f, tween(600), label = "logo")
    GradientHeader(270.dp) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.padding(12.dp).size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)),
            ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null, tint = Color.White) }
        }
        Column(
            Modifier.fillMaxWidth().padding(top = 40.dp).graphicsLayer { alpha = anim; translationY = (1f - anim) * 40f },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppLogo()
            Spacer(Modifier.height(14.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.9f), textAlign = TextAlign.Center)
        }
    }
}

/** Khung form trắng bo góc đè lên mép dưới phần gradient. */
@Composable
private fun AuthLayout(subtitle: String, title: String, onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AuthHero(subtitle, onBack)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(8.dp),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 235.dp, bottom = 24.dp),
        ) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                content()
            }
        }
    }
}

@Composable
private fun PasswordField(value: String, onChange: (String) -> Unit) {
    var visible by remember { mutableStateOf(false) }
    FitTextField(
        value = value,
        onValueChange = onChange,
        label = stringResource(R.string.field_password),
        icon = Icons.Outlined.Lock,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, contentDescription = null)
            }
        },
    )
}

@Composable
private fun SubmitButton(text: String, loading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !loading,
        shape = RoundedCornerShape(50),
        modifier = Modifier.fillMaxWidth().height(54.dp).shadow(8.dp, RoundedCornerShape(50), spotColor = Ocean),
    ) {
        if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
        else Text(text, fontWeight = FontWeight.Bold)
    }
}

/** "Chưa có tài khoản? Đăng ký" – phần liên kết in đậm màu xanh. */
@Composable
private fun SwitchLink(question: String, link: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append("$question ") }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) { append(link) }
            }
        )
    }
}

/** Thanh độ mạnh mật khẩu: đỏ (< 6 ký tự), cam (6–9), xanh (≥ 10 hoặc có cả chữ và số từ 8 ký tự). */
@Composable
private fun PasswordStrength(password: String) {
    if (password.isEmpty()) return
    val strong = password.length >= 10 || (password.length >= 8 && password.any { it.isDigit() } && password.any { it.isLetter() })
    val (level, color, label) = when {
        password.length < 6 -> Triple(1, MaterialTheme.colorScheme.error, R.string.password_weak)
        strong -> Triple(3, Color(0xFF43A047), R.string.password_strong)
        else -> Triple(2, Accent, R.string.password_medium)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..3).forEach { i ->
                Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50)).background(if (i <= level) color else MaterialTheme.colorScheme.surfaceVariant))
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Composable
fun LoginScreen(onLoggedIn: (User) -> Unit, onRegister: () -> Unit) {
    val repo = rememberRepository()
    val scope = rememberCoroutineScope()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val emptyMessage = stringResource(R.string.error_empty_login)

    fun submit(e: String = email, p: String = password) {
        if (e.isBlank() || p.isBlank()) { error = emptyMessage; return }
        loading = true; error = null
        scope.launch {
            repo.login(e, p).onSuccess(onLoggedIn).onFailure { error = it.message }
            loading = false
        }
    }

    AuthLayout(stringResource(R.string.login_subtitle), stringResource(R.string.login_title)) {
        FitTextField(
            email, { email = it }, stringResource(R.string.field_email), Icons.Outlined.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        PasswordField(password) { password = it }
        error?.let { ErrorBanner(it) }
        Spacer(Modifier.height(2.dp))
        SubmitButton(stringResource(R.string.action_login), loading) { submit() }
        SwitchLink(stringResource(R.string.auth_no_account_q), stringResource(R.string.auth_register_link), onRegister)
    }
}

@Composable
fun RegisterScreen(onRegistered: (User) -> Unit, onBack: () -> Unit) {
    val repo = rememberRepository()
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AuthLayout(stringResource(R.string.register_subtitle), stringResource(R.string.register_title), onBack = onBack) {
        FitTextField(name, { name = it }, stringResource(R.string.field_name), Icons.Outlined.Person)
        FitTextField(
            email, { email = it }, stringResource(R.string.field_email), Icons.Outlined.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        PasswordField(password) { password = it }
        PasswordStrength(password)
        Text(stringResource(R.string.register_password_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        error?.let { ErrorBanner(it) }
        SubmitButton(stringResource(R.string.action_register), loading) {
            loading = true; error = null
            scope.launch {
                repo.register(name, email, password).onSuccess(onRegistered).onFailure { error = it.message }
                loading = false
            }
        }
        SwitchLink(stringResource(R.string.auth_have_account_q), stringResource(R.string.auth_login_link), onBack)
    }
}
