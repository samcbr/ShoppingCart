package org.cart.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.cart.exception.PriceLookupException;
import org.cart.http.HttpRequestExecutor;

import java.math.BigDecimal;

public class EqualExpertsPricingClient implements PricingClient {

    private final HttpRequestExecutor httpRequestExecutor;
    private final ObjectMapper objectMapper;

    public EqualExpertsPricingClient(HttpRequestExecutor httpRequestExecutor) {
        this.httpRequestExecutor = httpRequestExecutor;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public BigDecimal getPrice(String productName) {
        try {
            String body = httpRequestExecutor.get(getProductPricingUrl(productName));
            JsonNode json = objectMapper.readTree(body);

            if (!json.has("price")) {
                throw new PriceLookupException("Price missing for product: " + productName);
            }
            double price = json.get("price").asDouble();
            return BigDecimal.valueOf(price);
        }
        catch (PriceLookupException priceLookupException){
            throw priceLookupException;
        }
        catch (Exception e) {
            throw new PriceLookupException("Failed to fetch price for: " + productName, e);
        }
    }

    String getProductPricingUrl(String productName){
        String BASE_EQUAL_EXPERTS_URL = "https://equalexperts.github.io/backend-take-home-test-data/";
        return BASE_EQUAL_EXPERTS_URL + productName + ".json";
    }
}
