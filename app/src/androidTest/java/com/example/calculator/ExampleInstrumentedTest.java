package com.example.calculator;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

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

    private Button button_add, button_sub, button_mul, button_div;
    private EditText number1, number2;
    private TextView result;

    private HyBidBannerAdView mBanner;
    private TextView bannerLabel;
    private HyBidInterstitialAd mInterstitial;
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // ---- Calculator ----
        button_add = findViewById(R.id.button_add);
        button_sub = findViewById(R.id.button_sub);
        button_mul = findViewById(R.id.button_mul);
        button_div = findViewById(R.id.button_div);
        number1 = findViewById(R.id.number1);
        number2 = findViewById(R.id.number2);
        result = findViewById(R.id.result);

        button_add.setOnClickListener(this);
        button_sub.setOnClickListener(this);
        button_mul.setOnClickListener(this);
        button_div.setOnClickListener(this);

        // ---- Banner ----
        mBanner = findViewById(R.id.hybid_banner);
        bannerLabel = findViewById(R.id.banner_label);

        // ---- Initialize HyBid SDK ----
        HyBid.initialize("dde3c298b47648459f8ada4a982fa92d", getApplication(), success -> {
            if (success) {
                HyBid.setTestMode(true);
                Log.d("HyBid", "✅ HyBid SDK initialized successfully");
                loadBanner();
                loadInterstitial();
            } else {
                Log.e("HyBid", "❌ HyBid SDK initialization failed");
                Toast.makeText(this, "HyBid Init Failed", Toast.LENGTH_SHORT).show();
            }
        });

        // Edge-to-Edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // ---- Load Banner ----
    private void loadBanner() {
        if (mBanner == null) return;

        mBanner.load("2", new PNAdView.Listener() {
            @Override
            public void onAdLoaded() {
                Log.d("HyBid", "✅ Banner loaded");
                bannerLabel.setVisibility(View.GONE);
            }

            @Override
            public void onAdLoadFailed(Throwable error) {
                bannerLabel.setText("Ad failed to load");
                Log.e("HyBid", "❌ Banner load failed: " + error.getMessage());
            }

            @Override public void onAdImpression() {}
            @Override public void onAdClick() {}
        });
    }

    // ---- Load Interstitial ----
    private void loadInterstitial() {
        mInterstitial = new HyBidInterstitialAd(this, "1", new HyBidInterstitialAd.Listener() {
            @Override
            public void onInterstitialLoaded() {
                Log.d("HyBid", "✅ Interstitial loaded");
            }

            @Override
            public void onInterstitialLoadFailed(Throwable error) {
                Log.e("HyBid", "❌ Interstitial load failed: " + error.getMessage());
            }

            @Override public void onInterstitialImpression() {
                Log.d("HyBid", "📢 Interstitial impression");
            }

            @Override public void onInterstitialClick() {
                Log.d("HyBid", "👆 Interstitial clicked");
            }

            @Override
            public void onInterstitialDismissed() {
                Log.d("HyBid", "🔁 Interstitial dismissed, reloading");
                loadInterstitial(); // Reload next ad
            }
        });

        mInterstitial.load();
    }

    // ---- Calculator Logic ----
    private double getDouble(EditText editText) {
        try {
            String text = editText.getText().toString().trim();
            if (text.isEmpty()) return 0;
            return Double.parseDouble(text);
        } catch (Exception e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
            return 0;
        }
    }

    @Override
    public void onClick(View view) {
        double n1 = getDouble(number1);
        double n2 = getDouble(number2);
        double ans = 0;
        boolean valid = true;

        int id = view.getId();
        if (id == R.id.button_add) {
            ans = n1 + n2;
        } else if (id == R.id.button_sub) {
            ans = n1 - n2;
        } else if (id == R.id.button_mul) {
            ans = n1 * n2;
        } else if (id == R.id.button_div) {
            if (n2 == 0) {
                Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_SHORT).show();
                valid = false;
            } else {
                ans = n1 / n2;
            }
        }

        if (valid) {
            result.setText("Answer = " + ans);

            // ✅ Show interstitial after short delay
            handler.postDelayed(() -> {
                if (mInterstitial != null && mInterstitial.isReady()) {
                    mInterstitial.show();
                } else {
                    Log.d("HyBid", "ℹ️ Interstitial not ready yet, reloading...");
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
