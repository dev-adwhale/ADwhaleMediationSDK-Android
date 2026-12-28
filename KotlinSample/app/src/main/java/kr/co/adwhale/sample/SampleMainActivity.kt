package kr.co.adwhale.sample

import android.R
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import kr.co.adwhale.sample.appopen.ProgrammaticAppOpenMainActivity
import kr.co.adwhale.sample.banner.ProgrammaticBannerMainActivity
import kr.co.adwhale.sample.banner.XmlBannerMainActivity
import kr.co.adwhale.sample.databinding.ActivitySampleMainBinding
import kr.co.adwhale.sample.interstitial.ProgrammaticInterstitialMainActivity
import kr.co.adwhale.sample.nativead.ProgrammaticCustomBindingNativeMainActivity
import kr.co.adwhale.sample.nativead.ProgrammaticTemplateBindingNativeMainActivity
import kr.co.adwhale.sample.nativead.StyledTemplateBindingNativeMainActivity
import kr.co.adwhale.sample.offerwall.OfferwallMainActivity
import kr.co.adwhale.sample.reward.ProgrammaticRewardAdMainActivity
import kr.co.adwhale.sample.transition.TransitionTestMainActivity
import net.adwhale.sdk.mediation.ads.ADWHALE_POPUP_AD_CLOSE_REASON
import net.adwhale.sdk.mediation.ads.AdWhaleMediationAds
import net.adwhale.sdk.mediation.ads.AdWhaleMediationExitPopupAd
import net.adwhale.sdk.mediation.ads.AdWhaleMediationOnInitCompleteListener
import net.adwhale.sdk.mediation.ads.AdWhaleMediationExitPopupAdListener
import net.adwhale.sdk.utils.AdWhaleLog


class SampleMainActivity : AppCompatActivity() {
    private var mBinding: ActivitySampleMainBinding? = null
    private val binding get() = mBinding!!

    private val LOG_TAG: String = SampleMainActivity::class.java.getSimpleName()

    private var adWhaleMediationExitPopupAd: AdWhaleMediationExitPopupAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivitySampleMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        AdWhaleLog.setLogLevel(AdWhaleLog.LogLevel.Error)

        AdWhaleMediationAds.init(this) { statusCode, message ->
            Log.i(
                LOG_TAG,
                ".onInitComplete(" + statusCode + ", " + message + ")"
            )
            loadExitPopupAd()
        }

        val etMediaUid = binding.etMediaUid
        val btnProgrammaticBanner = binding.btnProgrammaticBanner
        val btnTransitionAd = binding.btnMoveToTransitionAd
        val btnXmlBanner = binding.btnXmlBanner
        val btnInterstitial = binding.btnInterstitial
        val btnRewardAd = binding.btnRewardAd
        val btnAppOpenAd = binding.btnAppOpenAd
        val btnNativeAdCustomBinding = binding.btnNativeCustomBinding
        val btnNativeAdTemplateBinding = binding.btnNativeTemplateBinding
        val btnNativeAdTemplateBindingWithStyle = binding.btnNativeTemplateBindingWithStyle
        val btnOfferwall = binding.btnOfferwall

        etMediaUid.setText(getMetaData())
        btnProgrammaticBanner.setOnClickListener {
            setMetaData(etMediaUid.text.toString())
            startActivity(Intent(this, ProgrammaticBannerMainActivity::class.java))
        }

        btnTransitionAd.setOnClickListener {
            setMetaData(etMediaUid.text.toString())
            startActivity(Intent(this, TransitionTestMainActivity::class.java))
        }
        btnXmlBanner.setOnClickListener {
            setMetaData(etMediaUid.text.toString())
            startActivity(Intent(this, XmlBannerMainActivity::class.java))
        }

        btnInterstitial.setOnClickListener {
            setMetaData(etMediaUid.text.toString())
            startActivity(Intent(this, ProgrammaticInterstitialMainActivity::class.java))
        }

        btnRewardAd.setOnClickListener {
            setMetaData(etMediaUid.text.toString())
            startActivity(Intent(this, ProgrammaticRewardAdMainActivity::class.java))
        }

        btnAppOpenAd.setOnClickListener({ view ->
            setMetaData(etMediaUid.getText().toString())
            val intent = Intent(this, ProgrammaticAppOpenMainActivity::class.java)
            startActivity(intent)
        })

        btnNativeAdCustomBinding.setOnClickListener {
            setMetaData(etMediaUid.text.toString())
            startActivity(Intent(this, ProgrammaticCustomBindingNativeMainActivity::class.java))
        }

        btnNativeAdTemplateBinding.setOnClickListener {
            setMetaData(etMediaUid.text.toString())
            startActivity(Intent(this, ProgrammaticTemplateBindingNativeMainActivity::class.java))
        }

        btnNativeAdTemplateBindingWithStyle.setOnClickListener {
            setMetaData(etMediaUid.text.toString())
            startActivity(Intent(this, StyledTemplateBindingNativeMainActivity::class.java))
        }

        btnOfferwall.setOnClickListener {
            setMetaData(etMediaUid.text.toString())
            startActivity(Intent(this, OfferwallMainActivity::class.java))
        }
    }


    private fun setMetaData(value: String?) {
        if (value.isNullOrEmpty()) {
            return
        }
        try {
            // net.adwhale.sdk.mediation.PUBLISHER_UID를 name 속성값으로 갖는 <meta-data> value를 세팅.
            val applicationInfo = applicationContext.packageManager.getApplicationInfo(
                applicationContext.packageName, PackageManager.GET_META_DATA
            )
            val bundle = applicationInfo.metaData
            bundle.putString("net.adwhale.sdk.mediation.PUBLISHER_UID", value)
        } catch (e: PackageManager.NameNotFoundException) {
            throw UnsupportedOperationException("Publisher Uid value is required. Please check <meta-data> in AndroidManifest.xml.")
        }
    }

    private fun getMetaData(): String? {
        return try {
            // net.adwhale.sdk.mediation.PUBLISHER_UID를 name 속성값으로 갖는 <meta-data> value를 가져온다.
            val applicationInfo = applicationContext.packageManager.getApplicationInfo(
                applicationContext.packageName, PackageManager.GET_META_DATA
            )
            val bundle = applicationInfo.metaData
            bundle["net.adwhale.sdk.mediation.PUBLISHER_UID"].toString()
        } catch (e: PackageManager.NameNotFoundException) {
            ""
        }
    }

    private fun loadExitPopupAd() {
        adWhaleMediationExitPopupAd =
            AdWhaleMediationExitPopupAd(getResources().getString(kr.co.adwhale.sample.R.string.exit_popup_placement_uid))
        adWhaleMediationExitPopupAd?.setCustomizeButtonText("테스트 종료", "테스트 취소") // 메인 버튼(종료), 보조 버튼(취소) 문구
        adWhaleMediationExitPopupAd?.setCustomDescription("테스트 문구")
        adWhaleMediationExitPopupAd?.setAdWhaleMediationExitPopupAdListener(object :
            AdWhaleMediationExitPopupAdListener {
            override fun onAdLoaded() {
                Log.d(LOG_TAG, "onAdLoaded")
            }

            override fun onAdLoadFailed(statusCode: Int, message: String?) {
                Log.d(
                    LOG_TAG,
                    "onAdLoadFailed(" + statusCode + ", " + message + ");"
                )
            }

            override fun onAdShowed() {
                Log.d(LOG_TAG, "onAdShowed")
            }

            override fun onAdClicked() {
                Log.d(LOG_TAG, "onAdClicked")
            }

            override fun onAdShowFailed(statusCode: Int, message: String?) {
                Log.d(
                    LOG_TAG,
                    "onAdShowFailed(" + statusCode + ", " + message + ");"
                )
                // 광고를 표시하지 못한 경우(로드 전, 표시할 광고 없음 등)에도 사용자가 앱을 종료할 수 있도록
                // 기본 종료 확인 팝업을 대신 띄웁니다. 앱에 맞는 종료 처리로 바꿔서 사용하세요.
                showDefaultClosePopup()
            }

            override fun onAdClosed(adwhaleExitPopupAdCloseReason: ADWHALE_POPUP_AD_CLOSE_REASON) {
                Log.d(
                    LOG_TAG,
                    "onAdClosed(" + adwhaleExitPopupAdCloseReason.getCloseReasonTypeString() + ");"
                )
                // 메인 버튼(setCustomizeButtonText 의 첫 번째 문구, 예: "종료")으로 닫히면 앱을 종료합니다.
                // 보조 버튼, 백키, 영역 밖 터치 등 다른 사유로 닫히면 앱을 계속 사용합니다.
                if (adwhaleExitPopupAdCloseReason == ADWHALE_POPUP_AD_CLOSE_REASON.PRIMARY_BUTTON) {
                    finish()
                }
            }
        })
        adWhaleMediationExitPopupAd?.loadAd()
    }

    override fun onResume() {
        adWhaleMediationExitPopupAd?.resume(this) // 필수 호출

        super.onResume()
    }

    // Back Key가 눌러졌을 때, CloseAd 호출
    public override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            showExitPopupAd()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun showExitPopupAd() {
        adWhaleMediationExitPopupAd?.showAd(
            this@SampleMainActivity,
            this@SampleMainActivity.getSupportFragmentManager()
        )
    }

    private fun showDefaultClosePopup() {
        AlertDialog.Builder(this).setTitle("").setMessage("종료 하시겠습니까?")
            .setPositiveButton("예", object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface?, which: Int) {
                    finish()
                }
            })
            .setNegativeButton("아니요", null)
            .show()
    }

    override fun onDestroy() {
        mBinding = null
        Log.i(LOG_TAG, ".onDestroy()")
        adWhaleMediationExitPopupAd?.destroy()
        super.onDestroy()
    }
}