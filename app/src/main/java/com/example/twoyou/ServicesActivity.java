package com.example.twoyou;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;

public class ServicesActivity extends AppCompatActivity {
    public static final String EXTRA_SERVICE = "extra_service";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_services);
        setTitle("Choose a service");

        // Service buttons
        findViewById(R.id.btnPlumber).setOnClickListener(v -> openProviders("Plumber"));
        findViewById(R.id.btnElectrician).setOnClickListener(v -> openProviders("Electrician"));
        findViewById(R.id.btnMechanic).setOnClickListener(v -> openProviders("Mechanic"));
        findViewById(R.id.btnTowing).setOnClickListener(v -> openProviders("Towing"));

        // 🧰 Fix it yourself (AI) button
        findViewById(R.id.btnDiy).setOnClickListener(v ->
                startActivity(new Intent(this, DiyChatActivity.class)));
    }

    private void openProviders(String service) {
        Intent i = new Intent(this, ProvidersActivity.class);
        i.putExtra(EXTRA_SERVICE, service);
        startActivity(i);
    }
}
