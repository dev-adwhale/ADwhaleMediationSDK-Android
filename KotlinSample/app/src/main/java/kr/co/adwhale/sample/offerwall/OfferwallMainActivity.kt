package kr.co.adwhale.sample.offerwall

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kr.co.adwhale.sample.databinding.ActivityOfferwallMainBinding
import net.adwhale.sdk.mediation.ads.AdWhaleMediationAds
import net.adwhale.sdk.mediation.ads.AdWhaleMediationOfferwall
import net.adwhale.sdk.mediation.ads.AdWhaleMediationOfferwallListener
import net.adwhale.sdk.utils.AdWhaleLog

/**
 * 오퍼월 (PointClick) 샘플.
 * - PointClick 어댑터 의존성(net.adwhale.sdk.pointclick.adapter:pointclick-sdk)과 PointClick·jitpack 저장소가 필요합니다.
 * - 로드 단계 없이 showOfferwall() 한 번으로 오퍼월을 엽니다. 결과 콜백은 오퍼월을 열지 못했을 때만 옵니다.
 * - 앱이 실행되는 동안에는 처음 연 오퍼월 지면만 쓸 수 있습니다. 다른 지면으로 열면 1010 으로 실패합니다.
 */
class OfferwallMainActivity : AppCompatActivity() {
    private var mBinding: ActivityOfferwallMainBinding? = null
    private val binding get() = mBinding!!

    private var offerwall: AdWhaleMediationOfferwall? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityOfferwallMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        AdWhaleMediationAds.init(this) { statusCode, message ->
            AdWhaleLog.setLogLevel(AdWhaleLog.LogLevel.Verbose)
            Log.i(
                OfferwallMainActivity::class.java.simpleName,
                ".onInitComplete($statusCode, $message)"
            )
        }

        // 1. 인스턴스 생성 (placementUid)
        offerwall = AdWhaleMediationOfferwall(binding.etPlacementUid.text.toString())

        // 2. 오퍼월 열기 버튼
        binding.btnShowOfferwall.setOnClickListener { showOfferwall() }
    }

    private fun showOfferwall() {
        val ad = offerwall ?: return

        // 3. 사용자 ID 설정 (필수). 비어 있으면 1006 으로 실패합니다.
        ad.setUserId(binding.etUserId.text.toString())

        // 4. 오퍼월 열기 (SDK 초기화 뒤에 호출)
        ad.showOfferwall(this, object : AdWhaleMediationOfferwallListener {
            override fun onOfferwallShowFailed(statusCode: Int, message: String?) {
                // 오퍼월을 열지 못함 (statusCode: 1001~1011)
                Log.i(
                    OfferwallMainActivity::class.java.simpleName,
                    ".onOfferwallShowFailed($statusCode, $message)"
                )
                Toast.makeText(
                    applicationContext,
                    ".onOfferwallShowFailed(statusCode:$statusCode, message:$message)",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        // 오퍼월에서 돌아오면 호출됩니다. 포인트 잔액 등은 여기서 매체 서버에서 다시 받아 오세요.
        Log.i(OfferwallMainActivity::class.java.simpleName, ".onResume()")
    }

    override fun onDestroy() {
        // 5. 폐기
        offerwall?.destroy()
        offerwall = null
        mBinding = null
        super.onDestroy()
    }
}
