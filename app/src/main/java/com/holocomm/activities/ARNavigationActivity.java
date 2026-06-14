package com.holocomm.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.holocomm.databinding.ActivityArNavigationBinding;

public class ARNavigationActivity extends AppCompatActivity {

    private ActivityArNavigationBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityArNavigationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String destination = getIntent().getStringExtra("destination");
        if (destination == null) destination = "Destination";

        binding.tvDestinationName.setText(destination);
        binding.ivBack.setOnClickListener(v -> finish());

        // The AR overlay in this activity focuses purely on navigation arrows
        binding.arOverlay.setMode(com.holocomm.ar.AROverlayView.MODE_NAVIGATION);
    }
}
