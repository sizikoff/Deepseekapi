package com.amicus.deepseekapi;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

/**
 * Created by sizik on 22.11.2025.
 */
public interface DeepSeekAPI {
    @Headers({"Content-Type: application/json","Authorization: Bearer sk-1af524033245423f9bf4e550e71129b9"})
    @POST ("v1/chat/completions")
    Call<ChatResponse> sendMessage(@Body ChatRequest request);
}
