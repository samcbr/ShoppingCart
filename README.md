# Shopping Cart

A simple, well-tested shopping cart implementation that integrates with the Equal Experts pricing API to calculate cart totals including tax.

## Features

- ✅ Add products to cart with automatic quantity aggregation
- ✅ Automatic price retrieval from Equal Experts pricing API
- ✅ Calculate subtotal, tax (12.5%), and total payable
- ✅ Precise financial calculations using BigDecimal
- ✅ Proper rounding to 2 decimal places (HALF_UP)
- ✅ Immutable domain objects using Java records
- ✅ Comprehensive input validation
- ✅ Custom exception hierarchy for better error handling
- ✅ Integration and unit tests

## Project Structure

```
src/
├── main/java/org/cart/
│   ├── client/
│   │   ├── PricingClient.java                 # Price fetching interface
│   │   └── EqualExpertsPricingClient.java     # Equal Experts API implementation
│   │
│   ├── domain/
│   │   ├── CartItem.java                      # Immutable cart item record
│   │   └── ProductDTO.java                    # API response DTO
│   │
│   ├── exception/
│   │   ├── PriceApiException.java             # Generic API errors
│   │   └── PriceNotFoundException.java        # 404 errors
│   │
│   └── service/
│       └── ShoppingCart.java                  # Cart business logic
│
└── test/java/org/cart/
    ├── client/
    │   └── EqualExpertsPricingClientTest.java # Client unit tests
    ├── integration/
    │   └── ShoppingCartIntegrationTest.java   # End-to-end tests
    └── service/
        └── ShoppingCartTest.java              # Cart unit tests
```

## Requirements

- **Java 17+** (uses records feature)

## Dependencies

### Runtime
- **Jackson Databind** - JSON parsing
- **Java HTTP Client** (built-in to JDK 11+)

### Test
- **JUnit 5** - Testing framework
- **Mockito** - Mocking framework
- **HttpServer** (built-in to JDK) - Integration testing

## Installation & Build

```bash

# Build the project
./gradlew build

# Run tests
./gradlew test

# Run tests with detailed output
./gradlew test --info

# Clean and build
./gradlew clean build
```

## Usage

### Basic Example

```java
// Setup
String baseUrl = "https://equalexperts.github.io/";
PricingClient pricingClient = new EqualExpertsPricingClient(baseUrl);
ShoppingCart cart = new ShoppingCart(pricingClient);

// Add products to cart
cart.addToCart("cornflakes", 1);
cart.addToCart("cornflakes", 1);  // Quantity aggregates to 2
cart.addToCart("weetabix", 1);

// Get cart state
List<CartItem> items = cart.getCartItems();
BigDecimal subtotal = cart.getSubTotal();      // 15.02
BigDecimal tax = cart.getTaxPayable();         // 1.88
BigDecimal total = cart.getTotalPayable();     // 16.90
```

### Available Products

The Equal Experts pricing API provides the following products:
- `cheerios`
- `cornflakes`
- `frosties`
- `shreddies`
- `weetabix`

## API Reference

### ShoppingCart

#### `void addToCart(String productName, int quantity)`
Adds a product to the cart. If the product already exists, the quantity is increased.

**Parameters:**
- `productName` - Name of the product (e.g., "cornflakes")
- `quantity` - Quantity to add (must be > 0)

**Throws:**
- `IllegalArgumentException` - If productName is null/empty or quantity ≤ 0
- `PriceNotFoundException` - If product not found (HTTP 404)
- `PriceApiException` - If API call fails or response is invalid

**Example:**
```java
cart.addToCart("cornflakes", 2);
```

#### `List<CartItem> getCartItems()`
- Returns a list of all items in the cart.
**Returns:** Defensive copy of cart items

**Example:**
```java
List<CartItem> items = cart.getCartItems();
for (CartItem item : items) {
    System.out.println(item.productName() + ": " + item.quantity());
}
```

#### `BigDecimal getSubTotal()`
- Calculates the cart subtotal (sum of all item totals).
**Returns:** Subtotal rounded to 2 decimal places


#### `BigDecimal getTaxPayable()`
- Calculates the tax amount (12.5% of subtotal).
**Returns:** Tax amount rounded to 2 decimal places


#### `BigDecimal getTotalPayable()`
- Calculates the total amount (subtotal + tax).
**Returns:** Total amount rounded to 2 decimal places


### PricingClient

#### `BigDecimal getPrice(String productName)`
- Fetches the price for a product from the API.

**Parameters:**
- `productName` - Name of the product

**Returns:** Product price as BigDecimal

**Throws:**
- `IllegalArgumentException` - If productName is null/empty
- `PriceNotFoundException` - If product not found (HTTP 404)
- `PriceApiException` - If network error, invalid JSON, or missing price

## Exception Hierarchy

```
RuntimeException
├── IllegalArgumentException          # Invalid input (null, empty, negative)
├── PriceNotFoundException            # Product not found (404)
└── PriceApiException                 # API/network errors
    ├── Network errors (IOException)
    ├── JSON parsing errors
    ├── HTTP errors (500, 400, etc.)
    └── Missing price in response
```

### Exception Handling Examples

```java
try {
    cart.addToCart("cornflakes", 1);
} catch (IllegalArgumentException e) {
    // Invalid input - fix your code
    System.err.println("Invalid input: " + e.getMessage());
} catch (PriceNotFoundException e) {
    // Product doesn't exist
    System.err.println("Product not found: " + e.getMessage());
} catch (PriceApiException e) {
    // API error - retry or show error
    System.err.println("API error: " + e.getMessage());
}
```

## Testing

### Running Tests

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests EqualExpertsPricingClientTest

# Run with coverage
./gradlew test jacocoTestReport
```

### Test Structure

**Unit Tests:**
- `EqualExpertsPricingClientTest` - Tests pricing client with mock HTTP server
- `ShoppingCartTest` - Tests cart logic with mocked pricing client

**Integration Tests:**
- `ShoppingCartIntegrationTest` - End-to-end test with real HTTP communication

### Example Test

```java
@Test
void shouldMatchRequirementExample() {
    // Mock pricing responses
    when(pricingClient.getPrice("cornflakes")).thenReturn(new BigDecimal("2.52"));
    when(pricingClient.getPrice("weetabix")).thenReturn(new BigDecimal("9.98"));
    
    // Execute scenario
    cart.addToCart("cornflakes", 1);
    cart.addToCart("cornflakes", 1);
    cart.addToCart("weetabix", 1);
    
    // Verify results
    assertEquals(new BigDecimal("15.02"), cart.getSubTotal());
    assertEquals(new BigDecimal("1.88"), cart.getTaxPayable());
    assertEquals(new BigDecimal("16.90"), cart.getTotalPayable());
}
```

## Design Decisions

### 1. **BigDecimal for Financial Calculations**
Using `BigDecimal` instead of `double` to avoid floating-point precision errors.

```java
// Precise calculation
BigDecimal price = new BigDecimal("2.52");
BigDecimal quantity = BigDecimal.valueOf(2);
BigDecimal total = price.multiply(quantity);  // Exactly 5.04
```

### 2. **Records for Immutability**
Using Java 16+ records for immutable domain objects.

```java
public record CartItem(String productName, int quantity, BigDecimal price) {
    // Immutable by default
    // Auto-generated equals, hashCode, toString
}
```

### 3. **Custom Exception Hierarchy**
Clear distinction between different error types for better error handling.

- `PriceNotFoundException` - Product doesn't exist
- `PriceApiException` - Technical failures

### 4. **Defensive Copying**
Returning defensive copies to prevent external modification.

```java
public List<CartItem> getCartItems() {
    return new ArrayList<>(this.cartItems.values());
}
```

### 5. **Input Validation**
Comprehensive validation at domain boundaries.

```java
public record ProductDTO(String title, BigDecimal price) {
    public ProductDTO {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be null or negative");
        }
    }
}
```

### 6. **Dependency Injection**
Constructor injection for testability and flexibility.

```java
public ShoppingCart(PricingClient pricingClient) {
    this.pricingClient = pricingClient;
}
```

## Known Issues & Limitations

1. **Tax Rate is Fixed** - Currently hardcoded to 12.5%
2. **No Persistence** - Cart state is in-memory only

## Requirements Specification

This implementation fulfills the following requirements:

### 1. Add Product to Cart
- ✅ Specify product name and quantity
- ✅ Retrieve price from pricing API
- ✅ Cart state available

### 2. Calculate State
- ✅ Cart subtotal (sum of all items)
- ✅ Tax payable (12.5% of subtotal)
- ✅ Total payable (subtotal + tax)
- ✅ Totals rounded to 2 decimal places

### 3. Example Scenario Validation
```
Input:
- Add 1 × cornflakes @ 2.52
- Add 1 × cornflakes @ 2.52
- Add 1 × weetabix @ 9.98

Output:
- Cart contains 2 × cornflakes ✅
- Cart contains 1 × weetabix ✅
- Subtotal = 15.02 ✅
- Tax = 1.88 ✅
- Total = 16.90 ✅
```

## Code Style

- Follow standard Java naming conventions
- Use records for immutable data
- Validate all inputs
- Write comprehensive tests
- Keep methods focused and small
- Use meaningful variable names

## AI Usage

### Specific Use Cases 

#### 1. Documentation
- AI was used to generate documentation for this project

#### 2. EqualExpertsPricingClientTest
- AI was used to generate tests for this client using http client and http server for mocking requests

#### 3. Pair programming
- AI was used as a pair to ensure clean code and architecture. Some naming decisions were given as an input from AI

### Percentage of Code Generated by AI
- Percentage of code generated through AI would be around 10 to 20 percent. AI was used more like a pair programmer.

### How AI-Generated Code Was Reviewed
- AI code was reviewed with an extensive testing suite and local sanity.
- End to end integration test was also added to ensure all requirements are met.
