package com.artem.aretmecgsample;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.artem.aretmecgsample.databinding.ActivityDeviceSelectionBinding;

public class DeviceSelectionActivity extends AppCompatActivity {
    ActivityDeviceSelectionBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDeviceSelectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnEcg.setOnClickListener(view -> {
            Intent in = new Intent(DeviceSelectionActivity.this, SampleActivity.class);
            startActivity(in);
        });
        binding.btnMultiPara.setOnClickListener(view -> {
            Intent in = new Intent(DeviceSelectionActivity.this, SampleActivity.class);
            startActivity(in);
        });
    }
}