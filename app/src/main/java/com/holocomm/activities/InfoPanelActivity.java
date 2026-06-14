package com.holocomm.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.holocomm.adapters.InfoCardAdapter;
import com.holocomm.databinding.ActivityInfoPanelBinding;
import com.holocomm.models.InfoCard;

import java.util.ArrayList;
import java.util.List;

public class InfoPanelActivity extends AppCompatActivity {

    private ActivityInfoPanelBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInfoPanelBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ivBack.setOnClickListener(v -> finish());

        List<InfoCard> cards = new ArrayList<>();
        cards.add(new InfoCard("🚌", "Bus Stop #14", "Route 42 → 3 min\nRoute 8  → 12 min\nRoute 15 → 21 min", "#00C853"));
        cards.add(new InfoCard("🏥", "City Hospital", "Emergency 24/7\nOPD: 8AM–8PM\nWaiting: ~12 min", "#FF5252"));
        cards.add(new InfoCard("✈", "Terminal 2", "Gate B6: Boarding\nGate B7: Closed\nGate B8: On Time", "#2196F3"));
        cards.add(new InfoCard("🌬", "Air Quality", "AQI: 45 – Good\nPM2.5: 12 µg/m³\nTemp: 31°C", "#00BCD4"));
        cards.add(new InfoCard("🛍", "CityMall", "Open: 10AM–10PM\nOffers: 3rd Floor\nFood: Ground Floor", "#FF9800"));
        cards.add(new InfoCard("🚇", "Metro Station", "Next train: 4 min\nLine 1 – Red\nCapacity: Normal", "#9C27B0"));

        binding.rvInfoCards.setLayoutManager(new LinearLayoutManager(this));
        binding.rvInfoCards.setAdapter(new InfoCardAdapter(cards));
    }
}
