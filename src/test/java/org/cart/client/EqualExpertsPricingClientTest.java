package org.cart.client;

import com.sun.net.httpserver.HttpServer;
import org.cart.exception.PriceApiException;
import org.cart.exception.PriceNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EqualExpertsPricingClientTest {

    private String cheerios;
    private EqualExpertsPricingClient equalExpertsPricingClient;
    private HttpServer server;

    @BeforeEach
    void setUp() throws IOException {
        cheerios = "cheerios";
        equalExpertsPricingClient = new EqualExpertsPricingClient("http://localhost:8000/");
        server = HttpServer.create(new InetSocketAddress(8000), 0);
        server.start();
    }

    @AfterEach
    void afterEach() {
        server.stop(0);
    }

    @Test
    void shouldGetPriceByProductName() {
        server.createContext("/backend-take-home-test-data/cheerios.json", exchange -> {
            String response =  "{\"price\": 3.99}";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        });
        BigDecimal price = equalExpertsPricingClient.getPrice(cheerios);
        assertEquals(new BigDecimal("3.99"), price);
    }

    @Test
    void shouldThrowPriceApiExceptionIfJsonIsInvalid() {
        server.createContext("/backend-take-home-test-data/cheerios.json", exchange -> {
            String response = "{invalid}";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        });
        PriceApiException priceApiException = assertThrows(PriceApiException.class , ()-> equalExpertsPricingClient.getPrice(cheerios));

        assertEquals("Failed to parse JSON response for " + cheerios, priceApiException.getMessage());
    }

    @Test
    void shouldThrowPriceApiExceptionIfPriceIsMissingInResponse() {
        server.createContext("/backend-take-home-test-data/cheerios.json", exchange -> {
            String response = "{\"title\": \"cheerios\"}";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        });
        PriceApiException priceApiException = assertThrows(PriceApiException.class , ()-> equalExpertsPricingClient.getPrice(cheerios));

        assertEquals("Price cannot be null or negative", priceApiException.getCause().getCause().getMessage());
    }

    @Test
    void shouldThrowPriceApiExceptionIfPriceIsNegative() {
        server.createContext("/backend-take-home-test-data/cheerios.json", exchange -> {
            String response =  "{\"price\": -3.99}";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        });
        PriceApiException priceApiException = assertThrows(PriceApiException.class , ()-> equalExpertsPricingClient.getPrice(cheerios));

        assertEquals("Price cannot be null or negative", priceApiException.getCause().getCause().getMessage());
    }

    @Test
    void shouldThrowPricingApiExceptionIfNetworkError() {
        server.stop(0);
        PriceApiException priceApiException = assertThrows(PriceApiException.class , ()-> equalExpertsPricingClient.getPrice(cheerios));

        assertEquals("Network error", priceApiException.getMessage());
    }

    @Test
    void shouldThrowPriceNotFoundExceptionIfResponseStatus404() {
        server.createContext("/backend-take-home-test-data/cheerios.json", exchange -> {
            String response = "{\"price\": 3.99}";
            exchange.sendResponseHeaders(404, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        });

        PriceNotFoundException priceNotFoundException = assertThrows(PriceNotFoundException.class , ()-> equalExpertsPricingClient.getPrice(cheerios));

        assertEquals("Price not found for "+ cheerios, priceNotFoundException.getMessage());
    }

    @Test
    void shouldThrowPriceApiExceptionIfResponseStatusOtherThan200And404() {
        server.createContext("/backend-take-home-test-data/cheerios.json", exchange -> {
            String response = "{\"price\": 3.99}";
            exchange.sendResponseHeaders(400, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        });

        PriceApiException priceApiException = assertThrows(PriceApiException.class , ()-> equalExpertsPricingClient.getPrice(cheerios));

        assertEquals("Failed to fetch price for "+ cheerios + ": HTTP 400", priceApiException.getMessage());
    }
}
