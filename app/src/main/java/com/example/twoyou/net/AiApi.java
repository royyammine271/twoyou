package com.example.twoyou.net;

import com.example.twoyou.net.dto.AssistReq;
import com.example.twoyou.net.dto.AssistResp;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AiApi {
    @POST("ai/assist")
    Call<AssistResp> assist(@Body AssistReq body);
}
