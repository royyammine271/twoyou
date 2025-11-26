package com.example.twoyou;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.twoyou.net.ApiClient;
import com.example.twoyou.net.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentActivity extends AppCompatActivity {

    private int backendOrderId = -1;
    private int price = 0; // hourly price we passed in extras

    private RatingBar ratingBar;
    private RadioGroup payGroup;
    private TextView tvTotal;
    private Button btnPay;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        backendOrderId = getIntent().getIntExtra("backend_order_id", -1);
        price          = getIntent().getIntExtra("price", 0);

        ratingBar = findViewById(R.id.ratingBar);
        payGroup  = findViewById(R.id.payGroup);          // two radios: cash, card
        tvTotal   = findViewById(R.id.tvTotal);           // shows e.g. $40.00
        btnPay    = findViewById(R.id.btnPay);

        tvTotal.setText(String.format("$%d.00", price));

        btnPay.setOnClickListener(v -> doCompleteAndPay());
    }

    private void doCompleteAndPay() {
        if (backendOrderId <= 0) {
            Toast.makeText(this, "Missing order id", Toast.LENGTH_SHORT).show();
            return;
        }
        int stars = Math.max(1, Math.round(ratingBar.getRating()));
        String method = (payGroup.getCheckedRadioButtonId() == R.id.rbCard) ? "card" : "cash";

        int amountCents = price * 100;
        int tipCents = 0; // extend with a tip field if you add one

        ApiService.OrderCompleteReq body = new ApiService.OrderCompleteReq(
                stars,           // rating
                method,          // payment_method: "cash" | "card"
                tipCents,        // tip_cents
                amountCents,     // amount_cents
                true             // paid
        );

        ApiClient.get(this).completeOrder(backendOrderId, body)
                .enqueue(new Callback<ApiService.OrderDTO>() {
                    @Override public void onResponse(Call<ApiService.OrderDTO> call, Response<ApiService.OrderDTO> resp) {
                        if (!resp.isSuccessful() || resp.body() == null) {
                            Toast.makeText(PaymentActivity.this, "Payment failed (" + resp.code() + ")", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Toast.makeText(PaymentActivity.this, "Thanks! Order completed.", Toast.LENGTH_SHORT).show();
                        // Return to home
                        Intent i = new Intent(PaymentActivity.this, ServicesActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                        finish();
                    }
                    @Override public void onFailure(Call<ApiService.OrderDTO> call, Throwable t) {
                        Toast.makeText(PaymentActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
