package com.example.calculator;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import net.pubnative.lite.sdk.HyBid;
import net.pubnative.lite.sdk.interstitial.HyBidInterstitialAd;
import net.pubnative.lite.sdk.views.HyBidBannerAdView;
import net.pubnative.lite.sdk.views.PNAdView;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private EditText number1, number2;
    private TextView result, bannerLabel;
    private HyBidBannerAdView mBanner;
    private HyBidInterstitialAd mInterstitial;
    private final Handler handler = new Handler();
    private boolean hyBidReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // calculator UI
        Button button_add = findViewById(R.id.button_add);
        Button button_sub = findViewById(R.id.button_sub);
        Button button_mul = findViewById(R.id.button_mul);
        Button button_div = findViewById(R.id.button_div);
        number1 = findViewById(R.id.number1);
        number2 = findViewById(R.id.number2);
        result = findViewById(R.id.result);

        button_add.setOnClickListener(this);
        button_sub.setOnClickListener(this);
        button_mul.setOnClickListener(this);
        button_div.setOnClickListener(this);

        mBanner = findViewById(R.id.hybid_banner);
        bannerLabel = findViewById(R.id.banner_label);

        // edge-to-edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });


        Log.d("HyBid", "Starting SDK init …");
        HyBid.initialize("dde3c298b47648459f8ada4a982fa92d", getApplication(), success -> {
            if (success) {
                hyBidReady = true;
                HyBid.setTestMode(true);
                Log.d("HyBid", "HyBid initialized – now loading ads");
                loadBanner();
                loadInterstitial();
            } else {
                Log.e("HyBid", "SDK init failed");
                Toast.makeText(this, "HyBid init failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadBanner() {
        if (!hyBidReady) return;
        mBanner.load("1", new PNAdView.Listener() {
            @Override public void onAdLoaded() {
                Log.d("HyBid", "Banner loaded");
                bannerLabel.setVisibility(View.GONE);
            }
            @Override public void onAdLoadFailed(Throwable error) {
                Log.e("HyBid", "Banner failed: " + error.getMessage());
            }
            @Override public void onAdImpression() {}
            @Override public void onAdClick() {}
        });
    }

    private void loadInterstitial() {
        if (!hyBidReady) return;
        mInterstitial = new HyBidInterstitialAd(this, "1", new HyBidInterstitialAd.Listener() {
            @Override public void onInterstitialLoaded() {
                Log.d("HyBid", "Interstitial loaded");
            }
            @Override public void onInterstitialLoadFailed(Throwable error) {
                Log.e("HyBid", "nterstitial load failed: " + error.getMessage());
            }
            @Override public void onInterstitialImpression() {}
            @Override public void onInterstitialClick() {}
            @Override public void onInterstitialDismissed() {
                Log.d("HyBid", "Interstitial dismissed – reloading");
                loadInterstitial();
            }
        });
        mInterstitial.load();
    }

    private double parse(EditText et) {
        try {
            return Double.parseDouble(et.getText().toString().trim());
        } catch (Exception e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
            return 0;
        }
    }

    @Override
    public void onClick(View v) {
        double n1 = parse(number1);
        double n2 = parse(number2);
        double ans = 0;
        boolean ok = true;
        int id = v.getId();

        if (id == R.id.button_add) ans = n1 + n2;
        else if (id == R.id.button_sub) ans = n1 - n2;
        else if (id == R.id.button_mul) ans = n1 * n2;
        else if (id == R.id.button_div) {
            if (n2 == 0) {
                Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_SHORT).show();
                ok = false;
            } else ans = n1 / n2;
        }

        if (ok) {
            result.setText("Answer = " + ans);

            handler.postDelayed(() -> {
                if (mInterstitial != null && mInterstitial.isReady()) {
                    mInterstitial.show();
                } else {
                    Log.d("HyBid", "Interstitial not ready – reloading");
                    loadInterstitial();
                }
            }, 800);
        }
    }

    @Override
    protected void onDestroy() {
        if (mBanner != null) mBanner.destroy();
        if (mInterstitial != null) mInterstitial.destroy();
        super.onDestroy();
    }
}
