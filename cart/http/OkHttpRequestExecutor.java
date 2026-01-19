package org.cart.http;


import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

public class OkHttpRequestExecutor implements HttpRequestExecutor {

    OkHttpClient client;

    public OkHttpRequestExecutor(OkHttpClient client) {
        this.client = client;
    }

    @Override
    public String get(String url){
        Request request = new Request.Builder()
                .url(url)
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("HTTP request failed: " + response.code());
            }

            if (response.body() == null) {
                throw new RuntimeException("Empty response body");
            }

            return response.body().string();
        }
        catch (IOException ex) {
            throw new RuntimeException("Network error", ex);
        }
    }
}
