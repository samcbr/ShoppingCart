package org.cart.integration;

import com.sun.net.httpserver.HttpServer;
import org.cart.client.EqualExpertsPricingClient;
import org.cart.client.PricingClient;
import org.cart.domain.CartItem;
import org.cart.service.ShoppingCart;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ShoppingCartIntegrationTest {

    private PricingClient equalExpertsPricingClient;
    private HttpServer server;
    private String cornflakes;
    private String weetabix;

    @BeforeEach
    void setUp() throws IOException {
        equalExpertsPricingClient = new EqualExpertsPricingClient("http://localhost:8000/");
        server = HttpServer.create(new InetSocketAddress(8000), 0);
        server.start();
        cornflakes = "cornflakes";
        weetabix = "weetabix";
    }

    @AfterEach
    void afterEach() throws IOException {
        server.stop(0);
    }

    @Test
    void shouldAddToCart(){
        ensureMocks();
        ShoppingCart shoppingCart = new ShoppingCart(equalExpertsPricingClient);
        shoppingCart.addToCart(cornflakes, 1);
        shoppingCart.addToCart(cornflakes, 1);
        shoppingCart.addToCart(weetabix, 1);

        List<CartItem> cartItems = shoppingCart.getCartItems();
        List<CartItem> expectedCartItems = List.of(new CartItem(cornflakes, 2, new BigDecimal("2.52")), new CartItem(weetabix, 1, new BigDecimal("9.98")));

        assertEquals(expectedCartItems, cartItems);
        assertEquals(new BigDecimal("15.02") ,shoppingCart.getSubTotal());
        assertEquals(new BigDecimal("1.88") ,shoppingCart.getTaxPayable());
        assertEquals(new BigDecimal("16.90") ,shoppingCart.getTotalPayable());
    }

    private void ensureMocks() {
        server.createContext("/backend-take-home-test-data/cornflakes.json", exchange -> {
            String response =  "{\"price\": 2.52}";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        });

        server.createContext("/backend-take-home-test-data/weetabix.json", exchange -> {
            String response =  "{\"price\": 9.98}";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        });
    }
}
