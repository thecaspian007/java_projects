# Retail WebApp

A Spring Boot online retail web application with RESTful APIs.

## Tech Stack
- Java 17
- Spring Boot 3.2
- Spring JDBC (JdbcTemplate)
- PostgreSQL / MySQL / H2
- Lombok

## Quick Start

### Development (H2 In-Memory DB)
```bash
./mvnw spring-boot:run
```
Application runs at: http://localhost:8080

### Using PostgreSQL (Supabase)
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

### Using MySQL
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

## API Endpoints

### Products
- `GET /api/products` - List all products
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create product
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product

### Customers
- `GET /api/customers` - List all customers
- `GET /api/customers/{id}` - Get customer by ID
- `POST /api/customers` - Register customer
- `PUT /api/customers/{id}` - Update customer

### Orders
- `GET /api/orders` - List all orders
- `GET /api/orders/{id}` - Get order by ID
- `POST /api/orders` - Create order
- `PUT /api/orders/{id}/status` - Update status

### Cart
- `GET /api/cart/{customerId}` - Get cart
- `POST /api/cart/add` - Add item
- `DELETE /api/cart/{customerId}/clear` - Clear cart

### Health
- `GET /api/health` - Health check

## Supabase Setup

1. Create a project at https://supabase.com
2. Get connection details from Settings > Database
3. Update `application-postgres.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://db.<project>.supabase.co:5432/postgres
   spring.datasource.username=postgres
   spring.datasource.password=<your-password>
   ```

## Deployment

### Railway
1. Push to GitHub
2. Connect Railway to repo
3. Add environment variables
4. Deploy

### Render
1. Create Web Service
2. Connect GitHub repo
3. Build command: `./mvnw clean package -DskipTests`
4. Start command: `java -jar target/*.jar`

## Project Structure
```
src/main/java/com/retailapp/
├── controller/      # REST endpoints
├── service/         # Business logic
├── dao/             # Data access (JDBC)
├── model/           # Domain entities
├── dto/             # Request/Response DTOs
├── factory/         # Object factories
├── processor/       # Business processors
├── command/         # Commands & handlers
├── exception/       # Exception handling
└── config/          # Configuration
```
