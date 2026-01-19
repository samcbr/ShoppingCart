package org.cart.client;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.cart.domain.ProductDTO;
import org.cart.exception.PriceApiException;
import org.cart.exception.PriceNotFoundException;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class EqualExpertsPricingClient implements PricingClient{
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public EqualExpertsPricingClient(String baseUrl){
        this.httpClient = HttpClient.newBuilder().build();
        this.objectMapper = new ObjectMapper();
        this.baseUrl = baseUrl;
    }

    @Override
    public BigDecimal getPrice(String productName) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(baseUrl +
                "backend-take-home-test-data/" + productName + ".json")).GET().build();

        HttpResponse<String> response;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if(response.statusCode()==404){
                throw new PriceNotFoundException("Price not found for "+ productName);
            }

            if(response.statusCode()!=200){
                throw new PriceApiException("Failed to fetch price for " + productName +
                        ": HTTP " + response.statusCode());
            }

            ProductDTO productDTO =  objectMapper.readValue(response.body(), ProductDTO.class);

            return productDTO.price();
        }
        catch (JacksonException jacksonException){
            throw new PriceApiException("Failed to parse JSON response for " + productName,
                    jacksonException);
        }
        catch (IOException | InterruptedException exception){
            throw new PriceApiException("Network error", exception);
        }
    }
}
