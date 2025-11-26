package com.example.twoyou;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.twoyou.data.AppDatabase;
import com.example.twoyou.data.MessageEntity;
import com.example.twoyou.data.OrderDao;
import com.example.twoyou.net.ApiClient;
import com.example.twoyou.net.ApiService;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderTrackingActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int REQ_LOC = 101;

    private TextView tvTitle, tvEta, tvAddress, tvProvider, tvPrice;
    private ListView chatList;
    private EditText etMessage;
    private Button btnSend, btnConfirm, btnCancel, btnOpenMaps;
    private ChatAdapter chatAdapter;
    private final ArrayList<String> chatMessages = new ArrayList<>();

    private GoogleMap gmap;
    private FusedLocationProviderClient fused;
    private LatLng userLatLng;
    private final LatLng providerLatLng = new LatLng(33.8960, 35.4794);

    private int etaSeconds = 14 * 60 + 30;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            int m = Math.max(0, etaSeconds / 60), s = Math.max(0, etaSeconds % 60);
            tvEta.setText(String.format(Locale.US, "%02d:%02d", m, s));
            if (etaSeconds > 0) { etaSeconds--; handler.postDelayed(this, 1000); }
            else tvEta.setText("Arrived");
        }
    };

    // Local/intent state
    private long orderId = -1L;     // local Room id (optional, for chat history)
    private int providerId = -1;    // backend provider id
    private String service, providerName;
    private int price;

    // Backend order id (set after /orders)
    private Integer backendOrderId = null;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_order_tracking);

        tvTitle   = findViewById(R.id.tvTitle);
        tvEta     = findViewById(R.id.tvEta);
        tvAddress = findViewById(R.id.tvAddress);
        tvProvider= findViewById(R.id.tvProvider);
        tvPrice   = findViewById(R.id.tvPrice);

        chatList   = findViewById(R.id.chatList);
        etMessage  = findViewById(R.id.etMessage);
        btnSend    = findViewById(R.id.btnSend);
        btnConfirm = findViewById(R.id.btnConfirm);
        btnCancel  = findViewById(R.id.btnCancel);
        btnOpenMaps= findViewById(R.id.btnOpenMaps);

        // Intent extras
        orderId      = getIntent().getLongExtra("order_id", -1L);
        providerId   = getIntent().getIntExtra("provider_id", -1);
        service      = getIntent().getStringExtra("service");
        providerName = getIntent().getStringExtra("provider_name");
        price        = getIntent().getIntExtra("price", 0);

        tvTitle.setText((service == null ? "Service" : service) + " on the way");
        tvProvider.setText(providerName != null ? providerName : "Provider");
        tvPrice.setText("$" + price + "/hr");
        tvAddress.setText("Hamra, Beirut • Near AUB Gate");

        chatAdapter = new ChatAdapter(this, chatMessages);
        chatList.setAdapter(chatAdapter);
        addMsg("System", "Sharing live location. Calculating ETA...", true);

        fused = LocationServices.getFusedLocationProviderClient(this);
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        btnSend.setOnClickListener(v -> {
            String msg = etMessage.getText().toString().trim();
            if (msg.isEmpty()) return;
            addMsg("You", msg, true);
            etMessage.setText("");
            new Handler(Looper.getMainLooper()).postDelayed(
                    () -> addMsg(providerName != null ? providerName : "Provider", "On my way 👍", true), 1200
            );
        });

        // Confirm → creates backend order; then button becomes “Mark Complete”
        btnConfirm.setOnClickListener(v -> {
            if (backendOrderId == null) confirmOrderWithBackend();
            else showCompleteDialog();
        });

        btnCancel.setOnClickListener(v -> {
            Toast.makeText(this, "Order cancelled", Toast.LENGTH_SHORT).show();
            addMsg("System", "Order cancelled.", true);
            setOrderStatusAsync("Cancelled");
            finish();
        });

        btnOpenMaps.setOnClickListener(v -> openInGoogleMaps());
    }

    @Override protected void onResume() { super.onResume(); handler.post(tick); }
    @Override protected void onPause()  { super.onPause();  handler.removeCallbacks(tick); }

    // --- Backend: create order ---
    private void confirmOrderWithBackend() {
        if (providerId <= 0) {
            Toast.makeText(this, "Missing provider id", Toast.LENGTH_SHORT).show();
            return;
        }
        Double lat = (userLatLng != null) ? userLatLng.latitude : 33.895;
        Double lng = (userLatLng != null) ? userLatLng.longitude : 35.481;

        ApiService.CreateOrderReq body = new ApiService.CreateOrderReq(
                (service != null ? service : "Service"),
                providerId, lat, lng
        );

        ApiService api = ApiClient.get(this);
        api.createOrder(body).enqueue(new Callback<ApiService.OrderDTO>() {
            @Override public void onResponse(Call<ApiService.OrderDTO> call, Response<ApiService.OrderDTO> resp) {
                if (!resp.isSuccessful() || resp.body() == null) {
                    Toast.makeText(OrderTrackingActivity.this, "Order failed (" + resp.code() + ")", Toast.LENGTH_SHORT).show();
                    return;
                }
                ApiService.OrderDTO od = resp.body();
                backendOrderId = od.id;

                if (od.eta_sec > 0) {
                    etaSeconds = od.eta_sec;
                    tvEta.setText(String.format(Locale.US, "%02d:%02d", etaSeconds/60, etaSeconds%60));
                }

                addMsg("System", "Order created: #" + od.id + " • ETA ~ " + Math.max(1, od.eta_sec/60) + " min", true);
                Toast.makeText(OrderTrackingActivity.this, "Order confirmed", Toast.LENGTH_SHORT).show();
                setOrderStatusAsync("Confirmed");

                // Switch button role
                btnConfirm.setText("Mark Complete");
            }

            @Override public void onFailure(Call<ApiService.OrderDTO> call, Throwable t) {
                Toast.makeText(OrderTrackingActivity.this, "API error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // --- Complete flow: rating + payment method ---
    private void showCompleteDialog() {
        if (backendOrderId == null) return;

        final String[] starsLabels = new String[]{"★★★★★ 5", "★★★★ 4", "★★★ 3", "★★ 2", "★ 1"};
        final int[] selectedStars = {5};  // default 5
        new AlertDialog.Builder(this)
                .setTitle("Rate the service")
                .setSingleChoiceItems(starsLabels, 0, (d, which) -> selectedStars[0] = 5 - which)
                .setPositiveButton("Next", (d, w) -> showPaymentDialog(selectedStars[0]))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showPaymentDialog(int rating) {
        final String[] payOpts = new String[]{"cash", "card"};
        final int[] selectedPay = {0};
        new AlertDialog.Builder(this)
                .setTitle("Payment method")
                .setSingleChoiceItems(payOpts, 0, (d, idx) -> selectedPay[0] = idx)
                .setPositiveButton("Confirm", (d, w) -> completeOrder(rating, payOpts[selectedPay[0]]))
                .setNegativeButton("Back", (d, w) -> showCompleteDialog())
                .show();
    }

    private void completeOrder(int rating, String paymentMethod) {
        if (backendOrderId == null) return;

        ApiService.OrderCompleteReq body = new ApiService.OrderCompleteReq(
                rating, paymentMethod,
                /*tip_cents*/ 0,
                /*amount_cents*/ price * 100,
                /*paid*/ true
        );

        ApiClient.get(this).completeOrder(backendOrderId, body)
                .enqueue(new Callback<ApiService.OrderDTO>() {
                    @Override public void onResponse(Call<ApiService.OrderDTO> call, Response<ApiService.OrderDTO> resp) {
                        if (!resp.isSuccessful() || resp.body() == null) {
                            Toast.makeText(OrderTrackingActivity.this, "Complete failed (" + resp.code() + ")", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        addMsg("System", "Job completed. Rating: " + rating + " • Paid by " + paymentMethod, true);
                        Toast.makeText(OrderTrackingActivity.this, "Thanks for your feedback!", Toast.LENGTH_SHORT).show();
                        btnConfirm.setEnabled(false);
                        btnConfirm.setText("Completed");
                    }

                    @Override public void onFailure(Call<ApiService.OrderDTO> call, Throwable t) {
                        Toast.makeText(OrderTrackingActivity.this, "API error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void addMsg(String who, String text, boolean persist) {
        chatMessages.add(who + ": " + text);
        chatAdapter.notifyDataSetChanged();
        chatList.post(() -> chatList.setSelection(chatAdapter.getCount() - 1));

        if (!persist || orderId <= 0) return;
        new Thread(() -> {
            try {
                MessageEntity m = new MessageEntity();
                m.orderId = orderId;
                m.sender  = who;
                m.text    = text;
                m.ts      = System.currentTimeMillis();
                AppDatabase.get(this).dao().insertMessage(m);
            } catch (Throwable ignored) {}
        }).start();
    }

    // --- Map & location ---
    @Override public void onMapReady(@NonNull GoogleMap googleMap) {
        gmap = googleMap;
        gmap.getUiSettings().setZoomControlsEnabled(true);
        requestLocation();
    }

    private void requestLocation() {
        boolean fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (!fine && !coarse) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOC);
            return;
        }
        fetchLocation();
    }

    private void fetchLocation() {
        fused.getLastLocation().addOnSuccessListener(loc -> {
            if (loc != null) {
                userLatLng = new LatLng(loc.getLatitude(), loc.getLongitude());
            } else {
                userLatLng = new LatLng(33.8950, 35.4810); // fallback Beirut
            }
            updateMapAndEta();
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Location error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }

    private void updateMapAndEta() {
        if (gmap == null || userLatLng == null) return;

        gmap.clear();
        gmap.addMarker(new MarkerOptions().position(userLatLng).title("You"));
        gmap.addMarker(new MarkerOptions().position(providerLatLng)
                .title(providerName != null ? providerName : "Provider"));

        LatLng mid = new LatLng(
                (userLatLng.latitude + providerLatLng.latitude) / 2.0,
                (userLatLng.longitude + providerLatLng.longitude) / 2.0
        );
        gmap.moveCamera(CameraUpdateFactory.newLatLngZoom(mid, 13f));

        float[] res = new float[1];
        Location.distanceBetween(userLatLng.latitude, userLatLng.longitude,
                providerLatLng.latitude, providerLatLng.longitude, res);
        double km = res[0] / 1000.0;
        double hours = km / 25.0;  // ~25 km/h city
        etaSeconds = Math.max(60, (int) (hours * 3600));
        tvEta.setText(String.format(Locale.US, "%02d:%02d", etaSeconds / 60, etaSeconds % 60));

        addMsg("System", String.format(Locale.US,
                "%s is %.1f km away. ETA ~ %d min.",
                providerName != null ? providerName : "Provider",
                km, Math.max(1, etaSeconds / 60)), false);
    }

    private void openInGoogleMaps() {
        if (userLatLng == null) {
            Toast.makeText(this, "Waiting for location…", Toast.LENGTH_SHORT).show();
            return;
        }
        String uri = String.format(Locale.US,
                "https://www.google.com/maps/dir/?api=1&origin=%f,%f&destination=%f,%f&travelmode=driving",
                userLatLng.latitude, userLatLng.longitude,
                providerLatLng.latitude, providerLatLng.longitude);

        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        i.setPackage("com.google.android.apps.maps");
        if (i.resolveActivity(getPackageManager()) == null) i.setPackage(null);
        startActivity(i);
    }

    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] perms, @NonNull int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        if (code == REQ_LOC && res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) {
            fetchLocation();
        } else {
            Toast.makeText(this, "Location permission denied.", Toast.LENGTH_SHORT).show();
        }
    }

    private void setOrderStatusAsync(String status) {
        if (orderId <= 0) return;
        new Thread(() -> {
            try {
                OrderDao dao = AppDatabase.get(this).dao();
                dao.setStatus(orderId, status);
            } catch (Throwable ignored) {}
        }).start();
    }
}
