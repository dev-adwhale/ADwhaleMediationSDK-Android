package kr.co.adwhale.sample.offerwall;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import net.adwhale.sdk.mediation.ads.AdWhaleMediationAds;
import net.adwhale.sdk.mediation.ads.AdWhaleMediationOfferwall;
import net.adwhale.sdk.mediation.ads.AdWhaleMediationOfferwallListener;
import net.adwhale.sdk.utils.AdWhaleLog;

import kr.co.adwhale.sample.R;

/**
 * 오퍼월 (PointClick) 샘플.
 * - PointClick 어댑터 의존성(net.adwhale.sdk.pointclick.adapter:pointclick-sdk)과 PointClick·jitpack 저장소가 필요합니다.
 * - 로드 단계 없이 showOfferwall() 한 번으로 오퍼월을 엽니다. 결과 콜백은 오퍼월을 열지 못했을 때만 옵니다.
 * - 앱이 실행되는 동안에는 처음 연 오퍼월 지면만 쓸 수 있습니다. 다른 지면으로 열면 1010 으로 실패합니다.
 */
public class OfferwallMainActivity extends AppCompatActivity {

    private AdWhaleMediationOfferwall offerwall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offerwall_main);
        Button btnShowOfferwall = findViewById(R.id.btnShowOfferwall);
        EditText etPlacementUid = findViewById(R.id.etPlacementUid);
        EditText etUserId = findViewById(R.id.etUserId);

        AdWhaleMediationAds.init(this, (statusCode, message) -> {
            AdWhaleLog.setLogLevel(AdWhaleLog.LogLevel.Verbose);
            Log.i(OfferwallMainActivity.class.getSimpleName(), ".onInitComplete(" + statusCode + ", " + message + ")");
        });

        // 1. 인스턴스 생성 (placementUid)
        offerwall = new AdWhaleMediationOfferwall(etPlacementUid.getText().toString());

        // 2. 오퍼월 열기 버튼
        btnShowOfferwall.setOnClickListener(view -> {
            // 3. 사용자 ID 설정 (필수). 비어 있으면 1006 으로 실패합니다.
            offerwall.setUserId(etUserId.getText().toString());

            // 4. 오퍼월 열기 (SDK 초기화 뒤에 호출)
            offerwall.showOfferwall(OfferwallMainActivity.this, new AdWhaleMediationOfferwallListener() {
                @Override
                public void onOfferwallShowFailed(int statusCode, String message) {
                    // 오퍼월을 열지 못함 (statusCode: 1001~1011)
                    Log.i(OfferwallMainActivity.class.getSimpleName(), ".onOfferwallShowFailed(" + statusCode + ", " + message + ")");
                    Toast.makeText(getApplicationContext(), ".onOfferwallShowFailed(statusCode:" + statusCode + ", message:" + message + ")", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 오퍼월에서 돌아오면 호출됩니다. 포인트 잔액 등은 여기서 매체 서버에서 다시 받아 오세요.
        Log.i(OfferwallMainActivity.class.getSimpleName(), ".onResume()");
    }

    @Override
    protected void onDestroy() {
        if (offerwall != null) {
            // 5. 폐기
            offerwall.destroy();
            offerwall = null;
        }
        super.onDestroy();
    }
}
