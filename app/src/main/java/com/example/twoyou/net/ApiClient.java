package com.example.twoyou.net;

import android.content.Context;
import com.example.twoyou.BuildConfig;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    private static volatile Retrofit retrofit;
    private static volatile ApiService apiService;
    private static volatile AiApi aiService;

    private ApiClient() {}

    /** Build (or reuse) the shared Retrofit instance */
    private static Retrofit retrofit() {
        Retrofit local = retrofit;
        if (local != null) return local;

        synchronized (ApiClient.class) {
            if (retrofit == null) {
                HttpLoggingInterceptor log = new HttpLoggingInterceptor();
                log.setLevel(HttpLoggingInterceptor.Level.BODY);

                OkHttpClient client = new OkHttpClient.Builder()
                        .addInterceptor(log)
                        .connectTimeout(20, TimeUnit.SECONDS)
                        .readTimeout(30, TimeUnit.SECONDS)
                        .writeTimeout(30, TimeUnit.SECONDS)
                        .retryOnConnectionFailure(true)
                        .build();

                String base = BuildConfig.API_BASE_URL;
                if (!base.endsWith("/")) base += "/";

                retrofit = new Retrofit.Builder()
                        .baseUrl(base)
                        .addConverterFactory(GsonConverterFactory.create())
                        .client(client)
                        .build();
            }
            return retrofit;
        }
    }

    /** REST endpoints (providers, orders, etc.) */
    public static ApiService get(Context ctx) {
        ApiService local = apiService;
        if (local != null) return local;
        synchronized (ApiClient.class) {
            if (apiService == null) {
                apiService = retrofit().create(ApiService.class);
            }
            return apiService;
        }
    }

    /** AI assistant endpoint (/ai/assist) */
    public static AiApi getAi(Context ctx) {
        AiApi local = aiService;
        if (local != null) return local;
        synchronized (ApiClient.class) {
            if (aiService == null) {
                aiService = retrofit().create(AiApi.class);
            }
            return aiService;
        }
    }

    /** Optional: swap base URL at runtime (resets both services) */
    public static synchronized void setBaseUrl(String url) {
        String base = url.endsWith("/") ? url : url + "/";
        HttpLoggingInterceptor log = new HttpLoggingInterceptor();
        log.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(log)
                .build();

        retrofit = new Retrofit.Builder()
                .baseUrl(base)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();

        apiService = null;
        aiService  = null;
    }
}
