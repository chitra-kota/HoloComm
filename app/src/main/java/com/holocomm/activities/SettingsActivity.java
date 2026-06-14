package com.holocomm.activities;

import android.os.Bundle;
import android.widget.SeekBar;
import androidx.appcompat.app.AppCompatActivity;
import com.holocomm.databinding.ActivitySettingsBinding;
import com.holocomm.utils.PrefsHelper;

public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;
    private PrefsHelper prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = new PrefsHelper(this);

        binding.ivBack.setOnClickListener(v -> finish());

        // Load saved prefs
        binding.switchNavArrows.setChecked(prefs.getBoolean("nav_arrows", true));
        binding.switchInfoBubbles.setChecked(prefs.getBoolean("info_bubbles", true));
        binding.switchAlertMode.setChecked(prefs.getBoolean("alert_mode", true));
        binding.switchCompass.setChecked(prefs.getBoolean("compass", true));
        binding.switchHud.setChecked(prefs.getBoolean("hud", true));
        binding.seekOverlayOpacity.setProgress(prefs.getInt("overlay_opacity", 80));

        // Save on change
        binding.switchNavArrows.setOnCheckedChangeListener((v, c) -> prefs.setBoolean("nav_arrows", c));
        binding.switchInfoBubbles.setOnCheckedChangeListener((v, c) -> prefs.setBoolean("info_bubbles", c));
        binding.switchAlertMode.setOnCheckedChangeListener((v, c) -> prefs.setBoolean("alert_mode", c));
        binding.switchCompass.setOnCheckedChangeListener((v, c) -> prefs.setBoolean("compass", c));
        binding.switchHud.setOnCheckedChangeListener((v, c) -> prefs.setBoolean("hud", c));
        binding.seekOverlayOpacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar sb, int p, boolean u) {
                prefs.setInt("overlay_opacity", p);
                binding.tvOpacityValue.setText(p + "%");
            }
            public void onStartTrackingTouch(SeekBar sb) {}
            public void onStopTrackingTouch(SeekBar sb) {}
        });
        binding.tvOpacityValue.setText(prefs.getInt("overlay_opacity", 80) + "%");
    }
}
