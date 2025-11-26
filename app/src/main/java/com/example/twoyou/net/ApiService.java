package com.example.twoyou.net;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // -------- DTOs (must match backend JSON) --------
    public static class ProviderDTO {
        public int id;
        public String name;
        public String service;
        public double rating;
        public int price_per_hour;
        public double lat;
        public double lng;
    }

    public static class CreateOrderReq {
        public String service;
        public int provider_id;
        public Double user_lat;
        public Double user_lng;

        public CreateOrderReq(String s, int pid, Double la, Double ln) {
            this.service = s;
            this.provider_id = pid;
            this.user_lat = la;
            this.user_lng = ln;
        }
    }

    // Matches OrderOut (including new rating/payment fields)
    public static class OrderDTO {
        public int id;
        public String service;
        public String status;
        public int eta_sec;
        public Double user_lat;
        public Double user_lng;
        public ProviderDTO provider;

        // NEW fields (may be null if not set yet)
        public Integer rating;            // 1..5
        public String  payment_method;    // "cash" | "card"
        public Integer tip_cents;         // e.g., 500 = $5.00
        public Integer amount_cents;      // e.g., 3500 = $35.00
        public Boolean paid;              // true if payment confirmed
    }

    // Body for /orders/{oid}/complete
    public static class OrderCompleteReq {
        public Integer rating;          // optional
        public String  payment_method;  // optional
        public Integer tip_cents;       // optional
        public Integer amount_cents;    // optional
        public Boolean paid;            // optional

        public OrderCompleteReq() {}
        public OrderCompleteReq(Integer rating, String payment_method,
                                Integer tip_cents, Integer amount_cents, Boolean paid) {
            this.rating = rating;
            this.payment_method = payment_method;
            this.tip_cents = tip_cents;
            this.amount_cents = amount_cents;
            this.paid = paid;
        }
    }

    // (Optional) status body if you ever call /orders/{oid}/status
    public static class StatusBody {
        public String status;
        public StatusBody(String s) { this.status = s; }
    }

    // -------- Endpoints --------
    @GET("providers")
    Call<List<ProviderDTO>> getProviders(@Query("service") String service);

    @POST("orders")
    Call<OrderDTO> createOrder(@Body CreateOrderReq body);

    @GET("orders/{oid}")
    Call<OrderDTO> getOrder(@Path("oid") int oid);

    // Mark done + rate/pay
    @POST("orders/{oid}/complete")
    Call<OrderDTO> completeOrder(@Path("oid") int oid, @Body OrderCompleteReq body);

    // (Optional) update status (Pending/Confirmed/Cancelled/Done)
    @POST("orders/{oid}/status")
    Call<Void> setStatus(@Path("oid") int oid, @Body StatusBody body);
}
