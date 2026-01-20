# Backend-Spring

## E-Commerce Backend API

A minimal e-commerce backend built with **Spring Boot** and **MongoDB**, featuring product management, cart operations, order processing, and simulated payment handling with webhook callbacks.

---

## Overview

This backend system implements core e-commerce functionality:

- Product catalog management
- Shopping cart operations  
- Order creation from cart
- Payment processing with async webhook callbacks
- Automatic order status updates

The payment system simulates real-world payment gateways (like Razorpay or Stripe) by using asynchronous webhook callbacks.

---

## Tech Stack

| Component | Technology |
|-----------|------------|
| Framework | Spring Boot 4.x |
| Database | MongoDB |
| ORM | Spring Data MongoDB |
| Build Tool | Maven |
| HTTP Client | RestTemplate |
| Language | Java 17 |

---

## Project Structure

```
com.example.ecommerce
├── EcommerceApplication.java
├── config/
│   └── RestTemplateConfig.java
├── controller/
│   ├── ProductController.java
│   ├── CartController.java
│   ├── OrderController.java
│   └── PaymentController.java
├── service/
│   ├── ProductService.java
│   ├── CartService.java
│   ├── OrderService.java
│   ├── PaymentService.java
│   └── MockPaymentClient.java
├── repository/
│   ├── ProductRepository.java
│   ├── CartRepository.java
│   ├── OrderRepository.java
│   ├── OrderItemRepository.java
│   └── PaymentRepository.java
├── model/
│   ├── User.java
│   ├── Product.java
│   ├── CartItem.java
│   ├── Order.java
│   ├── OrderItem.java
│   └── Payment.java
├── dto/
│   ├── AddToCartRequest.java
│   ├── CreateOrderRequest.java
│   ├── PaymentRequest.java
│   └── PaymentWebhookRequest.java
└── webhook/
    └── PaymentWebhookController.java
```

---

## Data Model

### Collections

| Collection | Description |
|------------|-------------|
| products | Product catalog |
| cart_items | User shopping carts |
| orders | Customer orders |
| order_items | Items within orders |
| payments | Payment records |

### Relationships

- User → CartItems (1:N)
- User → Orders (1:N)  
- Order → OrderItems (1:N)
- Order → Payment (1:1)
- Product → CartItems / OrderItems (1:N)

---

## API Reference

### Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create new product |
| GET | `/api/products` | List all products |

**Create Product Request:**
```json
{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000,
  "stock": 10
}
```

### Cart

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/cart/add` | Add item to cart |
| GET | `/api/cart/{userId}` | View user's cart |
| DELETE | `/api/cart/{userId}/clear` | Clear cart |

**Add to Cart Request:**
```json
{
  "userId": "user123",
  "productId": "prod-uuid",
  "quantity": 2
}
```

### Orders

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order from cart |
| GET | `/api/orders/{orderId}` | Get order details |

**Create Order Request:**
```json
{
  "userId": "user123"
}
```

### Payments

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments/create` | Initiate payment |

**Payment Request:**
```json
{
  "orderId": "order-uuid",
  "amount": 100000
}
```

### Webhooks (Internal)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/webhooks/payment` | Payment callback handler |

---

## Payment Flow

1. Client initiates payment via `POST /api/payments/create`
2. Payment record created with status `PENDING`
3. Mock payment processor runs in background
4. After 3 seconds, webhook callback is triggered
5. Payment status updated to `SUCCESS`
6. Order status updated to `PAID`

```
Client → PaymentController → PaymentService → MockPaymentClient
                                                    ↓
                                              (3 sec delay)
                                                    ↓
WebhookController ← HTTP callback ← MockPaymentClient
      ↓
PaymentService.updatePaymentStatus()
      ↓
OrderService.changeOrderStatus()
```

---

## Order Workflow

1. Create products in catalog
2. Add items to cart
3. Review cart contents
4. Place order (converts cart to order)
5. Start payment process
6. Wait for webhook confirmation
7. Order marked as paid

---

## Configuration

**application.yml**
```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017
      database: ecommerce_db

server:
  port: 8080
```

---

## Running the Application

### Prerequisites

- Java 17+
- MongoDB (running on localhost:27017)
- Maven

### Build & Run

```bash
cd backend-spring

# Build project
./mvnw clean package

# Run application
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`

---

## Testing with Postman

### Suggested Test Flow

1. **Create a product**
   ```
   POST /api/products
   ```

2. **List products** (copy product ID)
   ```
   GET /api/products
   ```

3. **Add to cart**
   ```
   POST /api/cart/add
   ```

4. **View cart**
   ```
   GET /api/cart/{userId}
   ```

5. **Create order** (copy order ID)
   ```
   POST /api/orders
   ```

6. **Initiate payment**
   ```
   POST /api/payments/create
   ```

7. **Wait 3 seconds**, then verify order status
   ```
   GET /api/orders/{orderId}
   ```

   Order status should be `PAID`.

---

## Key Implementation Details

### Stock Management
- Stock checked when adding to cart
- Re-verified during order creation
- Decremented atomically after order placed

### Cart Upsert
- Adding existing product increases quantity
- No duplicate cart entries per user/product

### ID Generation
- All entities use UUID strings
- Generated in service layer

### Validation
- Request DTOs use Bean Validation
- Constraints: `@NotBlank`, `@NotNull`, `@Min`, `@Positive`

---

## Service Methods

### ProductService
| Method | Description |
|--------|-------------|
| `saveProduct(Product)` | Create new product |
| `fetchAllProducts()` | Get all products |
| `findProductById(String)` | Get product by ID |
| `decrementStock(String, int)` | Reduce product stock |

### CartService
| Method | Description |
|--------|-------------|
| `addItemToCart(AddToCartRequest)` | Add/update cart item |
| `getCartByUserId(String)` | Get user's cart |
| `clearUserCart(String)` | Remove all cart items |

### OrderService
| Method | Description |
|--------|-------------|
| `placeOrder(String)` | Create order from cart |
| `findOrderById(String)` | Get order details |
| `changeOrderStatus(String, String)` | Update order status |

### PaymentService
| Method | Description |
|--------|-------------|
| `initiatePayment(PaymentRequest)` | Start payment process |
| `findPaymentByOrderId(String)` | Get payment by order |
| `updatePaymentStatus(String, String)` | Update payment status |

---

## Notes

- Authentication not implemented (userId passed explicitly)
- Payment processing is simulated via mock client
- Webhook pattern mirrors real payment gateway behavior
- Designed for demonstration and evaluation purposes

---

## License

This project is for educational purposes.
