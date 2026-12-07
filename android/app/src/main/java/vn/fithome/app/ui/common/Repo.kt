package vn.fithome.app.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import vn.fithome.app.FitHomeApp
import vn.fithome.app.data.Repository

@Composable
fun rememberRepository(): Repository = (LocalContext.current.applicationContext as FitHomeApp).repository
