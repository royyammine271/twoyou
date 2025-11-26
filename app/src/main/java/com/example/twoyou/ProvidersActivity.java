package com.example.twoyou;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.example.twoyou.net.ApiClient;
import com.example.twoyou.net.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProvidersActivity extends AppCompatActivity {

    public static final String EXTRA_SERVICE = "extra_service";

    private String service;
    private ListView listView;
    private ProgressBar progress;

    private ProvidersAdapter adapter;
    private final ArrayList<Provider> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_providers);

        service = getIntent().getStringExtra(EXTRA_SERVICE);
        if (service == null) service = "Service";
        setTitle(service + "s");

        listView = findViewById(R.id.listProviders);
        progress  = findViewById(R.id.progress); // ensure a ProgressBar with this id exists

        adapter = new ProvidersAdapter(this, items);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((AdapterView<?> parent, View view, int pos, long id) -> {
            Provider p = (Provider) adapter.getItem(pos);
            if (p == null) return;

            Intent i = new Intent(this, OrderTrackingActivity.class);
            i.putExtra("service", service);
            i.putExtra("provider_id", p.id);          // real backend id
            i.putExtra("provider_name", p.name);
            i.putExtra("price", p.pricePerHour);
            startActivity(i);
        });

        fetchProviders();
    }

    private void fetchProviders() {
        if (progress != null) progress.setVisibility(View.VISIBLE);
        listView.setEnabled(false);

        ApiService api = ApiClient.get(this);
        api.getProviders(service).enqueue(new Callback<List<ApiService.ProviderDTO>>() {
            @Override public void onResponse(Call<List<ApiService.ProviderDTO>> call,
                                             Response<List<ApiService.ProviderDTO>> resp) {
                if (progress != null) progress.setVisibility(View.GONE);
                listView.setEnabled(true);

                if (!resp.isSuccessful() || resp.body() == null) {
                    Toast.makeText(ProvidersActivity.this, "Failed: " + resp.code(), Toast.LENGTH_SHORT).show();
                    return;
                }

                items.clear();
                for (ApiService.ProviderDTO d : resp.body()) {
                    // primitives: no null checks
                    int    id    = d.id;
                    String name  = (d.name != null) ? d.name : "Provider";
                    double rate  = d.rating;
                    int    price = d.price_per_hour;

                    items.add(new Provider(id, name, rate, price));
                }
                adapter.notifyDataSetChanged();

                if (items.isEmpty()) {
                    Toast.makeText(ProvidersActivity.this, "No providers found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override public void onFailure(Call<List<ApiService.ProviderDTO>> call, Throwable t) {
                if (progress != null) progress.setVisibility(View.GONE);
                listView.setEnabled(true);
                Toast.makeText(ProvidersActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
