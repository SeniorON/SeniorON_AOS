package com.example.senior_on.ui.parent.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.senior_on.ui.parent.component.ParentSettingsScaffold
import com.example.senior_on.ui.theme.SENIOR_ONTheme
import com.example.senior_on.ui.theme.SeniorOnColors

@Composable
fun ParentSettingsScreen(
    profile: ParentSettingsProfile,
    onBackClick: () -> Unit,
    onNavigate: (ParentSettingsDestination) -> Unit,
    onConfirmAction: (ParentSettingsConfirmation) -> Unit,
    modifier: Modifier = Modifier,
    previewOnly: Boolean = false,
    onPhotoClick: (() -> Unit)? = null,
) {
    val onPrivacyPolicyClick = com.example.senior_on.ui.common.rememberPrivacyPolicyAction()
    ParentSettingsScaffold("설정", onBackClick, modifier, centeredTitle = false, previewOnly = previewOnly,
        backgroundColor = SeniorOnColors.White, showHeaderShadow = true) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            ParentSettingsProfileHeader(profile, onPhotoClick = onPhotoClick)
            ParentSettingsSection("관리") {
                ParentSettingsMenuRow("내 계정", { onNavigate(ParentSettingsDestination.Account) }, isSectionItem = true)
                ParentSettingsMenuRow("시니어 코드 확인", { onNavigate(ParentSettingsDestination.ShareCode) }, isSectionItem = true)
                ParentSettingsMenuRow("자녀와 연결 해제", { onConfirmAction(ParentSettingsConfirmation.Disconnect) }, isSectionItem = true)
                ParentSettingsMenuRow("건강정보 동의 관리", { onNavigate(ParentSettingsDestination.HealthConsent) }, isSectionItem = true)
                ParentSettingsMenuRow("권한 해제", { onNavigate(ParentSettingsDestination.PermissionControl) }, isSectionItem = true)
            }
            Spacer(Modifier.height(16.dp))
            ParentSettingsSection("지원") {
                ParentSettingsMenuRow("개인정보처리방침", onPrivacyPolicyClick, isSectionItem = true)
                ParentSettingsMenuRow("로그아웃", { onConfirmAction(ParentSettingsConfirmation.Logout) }, isSectionItem = true)
                ParentSettingsMenuRow("탈퇴하기", { onConfirmAction(ParentSettingsConfirmation.Withdraw) }, textColor = SeniorOnColors.Red300, isSectionItem = true)
            }
            Spacer(Modifier.height(21.dp))
            if (com.example.senior_on.device.DetectionQa.enabled) {
                ParentSettingsMenuRow("감지 QA", { onNavigate(ParentSettingsDestination.DetectionQa) })
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun ParentSettingsPreview() {
    SENIOR_ONTheme { ParentSettingsScreen(ParentSettingsProfile("김순자", "Kim@email.com"), {}, {}, {}) }
}
