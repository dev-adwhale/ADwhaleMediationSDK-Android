package kr.co.adwhale.sample.offerwall

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import net.adwhale.sdk.mediation.ads.AdWhaleMediationAds
import net.adwhale.sdk.mediation.ads.AdWhaleMediationOfferwall
import net.adwhale.sdk.mediation.ads.AdWhaleMediationOfferwallListener
import net.adwhale.sdk.mediation.ads.AdWhaleMediationOnInitCompleteListener
import net.adwhale.sdk.utils.AdWhaleLog
import kr.co.adwhale.sample.R

/**
 * 오퍼월 (PointClick) 샘플.
 * - PointClick 어댑터 의존성(net.adwhale.sdk.pointclick.adapter:pointclick-sdk)과 PointClick·jitpack 저장소가 필요합니다.
 * - 로드 단계 없이 showOfferwall() 한 번으로 오퍼월을 엽니다. 결과 콜백은 오퍼월을 열지 못했을 때만 옵니다.
 * - 앱이 실행되는 동안에는 처음 연 오퍼월 지면만 쓸 수 있습니다. 다른 지면으로 열면 1010 으로 실패합니다.
 */
class ComposeOfferwallMainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val defaultPlacementUid = getString(R.string.offerwall_placement_uid)

        setContent {
            MaterialTheme {
                var placementUid by remember { mutableStateOf(defaultPlacementUid) }
                var userId by remember { mutableStateOf("") }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "1. 테스트 오퍼월 Placement Uid 입력:",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = placementUid,
                        onValueChange = { placementUid = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("placementUid 입력") }
                    )

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = "2. 사용자 ID 입력 (비우면 1006 실패):",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = userId,
                        onValueChange = { userId = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("로그인한 사용자 ID 입력") }
                    )

                    Spacer(Modifier.height(24.dp))

                    OfferwallScreen(
                        placementUid = placementUid,
                        userId = userId,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
private fun OfferwallScreen(
    placementUid: String,
    userId: String?,
    modifier: Modifier = Modifier
) {
    var isInited by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val lifecycleOwner = LocalLifecycleOwner.current

    // 1. SDK 초기화
    LaunchedEffect(Unit) {
        AdWhaleMediationAds.init(
            context,
            object : AdWhaleMediationOnInitCompleteListener {
                override fun onInitComplete(statusCode: Int, message: String) {
                    AdWhaleLog.setLogLevel(AdWhaleLog.LogLevel.Verbose)
                    Log.i("OfferwallScreen", "onInitComplete($statusCode, $message)")
                    isInited = true
                }
            }
        )
    }

    // 2. 인스턴스 생성 (placementUid)
    val offerwall = remember(placementUid) { AdWhaleMediationOfferwall(placementUid) }

    // 3. dispose 시 destroy
    DisposableEffect(offerwall) {
        onDispose {
            offerwall.destroy()
        }
    }

    // 4. 오퍼월에서 돌아온 뒤 처리 (ON_RESUME)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // 포인트 잔액 등은 여기서 매체 서버에서 다시 받아 오세요.
                Log.i("OfferwallScreen", "ON_RESUME")
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // UI
    Button(
        onClick = {
            activity?.let {
                // 5. 사용자 ID 설정 (필수) 후 오퍼월 열기
                offerwall.setUserId(userId)
                offerwall.showOfferwall(it, object : AdWhaleMediationOfferwallListener {
                    override fun onOfferwallShowFailed(statusCode: Int, message: String?) {
                        // 오퍼월을 열지 못함 (statusCode: 1001~1011)
                        Log.e("OfferwallScreen", "onOfferwallShowFailed($statusCode, $message)")
                        Toast.makeText(
                            context.applicationContext,
                            ".onOfferwallShowFailed(statusCode:$statusCode, message:$message)",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
            }
        },
        enabled = isInited && activity != null,
        modifier = modifier
    ) {
        Text("오퍼월 열기")
    }
}
