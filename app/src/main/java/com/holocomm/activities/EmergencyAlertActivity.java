package com.holocomm.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.holocomm.R;
import com.holocomm.databinding.ActivityEmergencyAlertBinding;

public class EmergencyAlertActivity extends AppCompatActivity {

    private ActivityEmergencyAlertBinding binding;
    private Handler handler = new Handler(Looper.getMainLooper());
    private int countdown = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEmergencyAlertBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String alertType  = getIntent().getStringExtra("alert_type");
        String alertRoute = getIntent().getStringExtra("evacuation_route");

        if (alertType  == null) alertType  = "🔥 FIRE ALARM ACTIVATED";
        if (alertRoute == null) alertRoute = "Use Staircase B → Exit East → Assembly Point A";

        binding.tvAlertTitle.setText(alertType);
        binding.tvEvacuationRoute.setText(alertRoute);

        // Pulse animation on title
        AlphaAnimation pulse = new AlphaAnimation(1f, 0.3f);
        pulse.setDuration(600);
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setRepeatMode(Animation.REVERSE);
        binding.tvAlertTitle.startAnimation(pulse);

        // Vibrate SOS pattern
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            long[] pattern = {0, 300, 100, 300, 100, 800, 100, 300, 100, 300};
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
        }

        // Auto-dismiss countdown
        binding.btnDismiss.setOnClickListener(v -> finish());
        startCountdown();
    }

    private void startCountdown() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (countdown > 0) {
                    binding.btnDismiss.setText("DISMISS (" + countdown + ")");
                    countdown--;
                    handler.postDelayed(this, 1000);
                } else {
                    finish();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null) v.cancel();
    }
}
