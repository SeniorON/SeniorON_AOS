package com.example.senior_on.ui.common

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri

internal const val PRIVACY_POLICY_URL = "https://senioron-privacy.pages.dev/?page=privacy"

/** 공개 처리방침만 열며 로그인 토큰이나 회원 정보를 전달하지 않는다. */
@Composable
internal fun rememberPrivacyPolicyAction(): () -> Unit {
    val context = LocalContext.current
    return remember(context) {
        {
            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, PRIVACY_POLICY_URL.toUri())
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                )
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "웹페이지를 열 수 있는 브라우저가 없어요.", Toast.LENGTH_SHORT).show()
            } catch (_: SecurityException) {
                Toast.makeText(context, "웹페이지를 열 수 없어요. 잠시 후 다시 시도해 주세요.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
