package org.cart.service;

import org.cart.client.PricingClient;
import org.cart.domain.CartItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ShoppingCartTest {

    private ShoppingCart shoppingCart;
    private PricingClient pricingClient;
    private String cheerios;
    private String cornflakes;

    @BeforeEach
    void setUp() {
        pricingClient = mock(PricingClient.class);
        shoppingCart = new ShoppingCart(pricingClient);
        cheerios = "cheerios";
        cornflakes = "cornflakes";
    }

    @Test
    void shouldAddToCartFetchingPriceFromPricingService(){
        when(pricingClient.getPrice(cheerios)).thenReturn(new BigDecimal("20.00"));
        shoppingCart.addToCart(cheerios, 1);
        List<CartItem> cartItems = shoppingCart.getCartItems();

        List<CartItem> expectedCartItems = List.of(new CartItem(cheerios, 1, new BigDecimal("20.00")));
        assertEquals(expectedCartItems, cartItems);
        verify(pricingClient, times(1)).getPrice(cheerios);
    }

    @Test
    void shouldReturnEmptyListWhenCartIsEmpty(){
        assertTrue(shoppingCart.getCartItems().isEmpty());
    }

    @Test
    void shouldUpdateQuantityWhenAddingCartItemWithProductNameWhichIsAlreadyInCart(){
        when(pricingClient.getPrice(cheerios)).thenReturn(new BigDecimal("20.00"));

        shoppingCart.addToCart(cheerios, 1);
        shoppingCart.addToCart(cheerios, 2);


        List<CartItem> expectedCartItems = List.of(new CartItem(cheerios, 3, new BigDecimal("20.00")));

        assertEquals(expectedCartItems, shoppingCart.getCartItems());
    }

    @Test
    void shouldNotFetchPriceWhenAddingCartItemWithProductNameWhichIsAlreadyInCart(){
        when(pricingClient.getPrice(cheerios)).thenReturn(new BigDecimal("20.00"));

        shoppingCart.addToCart(cheerios, 1);
        shoppingCart.addToCart(cheerios, 2);


        List<CartItem> expectedCartItems = List.of(new CartItem(cheerios, 3, new BigDecimal("20.00")));

        assertEquals(expectedCartItems, shoppingCart.getCartItems());
        verify(pricingClient, times(1)).getPrice(cheerios);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenProductNameIsNull(){
        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, ()->shoppingCart.addToCart(null, 1));
        assertEquals("Product name cannot be null or empty", illegalArgumentException.getMessage());
        verify(pricingClient, times(0)).getPrice(null);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenProductNameIsEmpty(){
        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, ()->shoppingCart.addToCart("", 1));
        assertEquals("Product name cannot be null or empty", illegalArgumentException.getMessage());
        verify(pricingClient, times(0)).getPrice(null);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenProductNameIsOnlyWhiteSpaces(){
        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, ()->shoppingCart.addToCart("  ", 1));
        assertEquals("Product name cannot be null or empty", illegalArgumentException.getMessage());
        verify(pricingClient, times(0)).getPrice(null);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenQuantityIsLessThanZero(){
        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, ()->shoppingCart.addToCart(cheerios, -1));
        assertEquals("Quantity has to be greater than zero", illegalArgumentException.getMessage());
        verify(pricingClient, times(0)).getPrice(null);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenQuantityIsZero(){
        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, ()->shoppingCart.addToCart(cheerios, 0));
        assertEquals("Quantity has to be greater than zero", illegalArgumentException.getMessage());
        verify(pricingClient, times(0)).getPrice(null);
    }

    @Test
    void shouldRoundOffPriceForCartItemBeforeAddingToCartToTwoDecimalPlaces(){
        when(pricingClient.getPrice(cheerios)).thenReturn(new BigDecimal("20.1234"));
        shoppingCart.addToCart(cheerios, 1);
        List<CartItem> cartItems = shoppingCart.getCartItems();

        List<CartItem> expectedCartItems = List.of(new CartItem(cheerios, 1, new BigDecimal("20.12")));
        assertEquals(expectedCartItems, cartItems);
        verify(pricingClient, times(1)).getPrice(cheerios);
    }

    @Test
    void shouldRoundOffPriceForCartItemBeforeAddingToCartToTwoDecimalPlacesRoundingHalfwayUp(){
        when(pricingClient.getPrice(cheerios)).thenReturn(new BigDecimal("20.995"));
        shoppingCart.addToCart(cheerios, 1);
        List<CartItem> cartItems = shoppingCart.getCartItems();

        List<CartItem> expectedCartItems = List.of(new CartItem(cheerios, 1, new BigDecimal("21.00")));
        assertEquals(expectedCartItems, cartItems);
        verify(pricingClient, times(1)).getPrice(cheerios);
    }

    @Test
    void shouldReturn0SubTotalForEmptyCart(){
        assertEquals(new BigDecimal("0.00"), shoppingCart.getSubTotal());
    }

    @Test
    void shouldReturnSumOfPriceOfAllCartItems(){
        when(pricingClient.getPrice(cheerios)).thenReturn(new BigDecimal("20.00"));
        when(pricingClient.getPrice(cornflakes)).thenReturn(new BigDecimal("30.00"));

        shoppingCart.addToCart(cheerios, 2);
        shoppingCart.addToCart(cornflakes, 1);

        assertEquals(new BigDecimal("70.00"), shoppingCart.getSubTotal());
    }

    @Test
    void shouldReturnSumOfPriceOfAllCartItemsRoundedUpToTwoDecimalPlacesFollowingHalfUpRounding(){
        when(pricingClient.getPrice(cheerios)).thenReturn(new BigDecimal("20.126"));

        shoppingCart.addToCart(cheerios, 1);

        assertEquals(new BigDecimal("20.13"), shoppingCart.getSubTotal());
    }

    @Test
    void shouldReturnZeroTaxPayable(){
        assertEquals(new BigDecimal("0.00"), shoppingCart.getTaxPayable());
    }

    @Test
    void shouldReturnTaxPayableUptoTwoDecimalPlacesWithHalfUpRoundingStrategy(){
        when(pricingClient.getPrice(cheerios)).thenReturn(new BigDecimal("100.00"));

        shoppingCart.addToCart(cheerios, 2);

        assertEquals(new BigDecimal("25.00"), shoppingCart.getTaxPayable());
    }

    @Test
    void shouldReturnZeroTotalPayable(){
        assertEquals(new BigDecimal("0.00"), shoppingCart.getTotalPayable());
    }

    @Test
    void shouldReturnTotalPayableAsSubTotalPlusTax(){
        when(pricingClient.getPrice(cheerios)).thenReturn(new BigDecimal("100.00"));

        shoppingCart.addToCart(cheerios, 2);

        assertEquals(new BigDecimal("225.00"), shoppingCart.getTotalPayable());
    }
}
