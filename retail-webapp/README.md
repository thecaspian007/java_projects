# 🛒 Retail WebApp

<div align="center">

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)

**A modern, production-ready Spring Boot online retail web application with RESTful APIs**

[Getting Started](#-quick-start) • [API Docs](#-api-endpoints) • [Architecture](#-architecture) • [Deploy](#-deployment)

</div>

---

## 🎨 UI Preview

<div align="center">

### Product Dashboard
<img src="docs/images/dashboard_ui.png" alt="Dashboard UI" width="700"/>

*Modern e-commerce dashboard with product catalog, search, and shopping cart*

### Checkout Experience
<img src="docs/images/checkout_ui.png" alt="Checkout UI" width="700"/>

*Sleek checkout interface with order summary and seamless payment flow*

</div>

---

## 🏗️ Architecture

<div align="center">
<img src="docs/images/architecture.png" alt="Architecture Diagram" width="650"/>
</div>

Our application follows a **clean layered architecture**:

| Layer | Responsibility |
|-------|----------------|
| 🎯 **Controller** | REST API endpoints & request handling |
| ⚙️ **Service** | Business logic & orchestration |
| 💾 **DAO** | Data access with JDBC Template |
| 📦 **Model** | Domain entities & DTOs |

---

## 🛠️ Tech Stack

| Category | Technologies |
|----------|-------------|
| **Backend** | Java 17, Spring Boot 3.2, Spring JDBC |
| **Database** | PostgreSQL, MySQL, H2 (dev) |
| **Build** | Maven |
| **Utilities** | Lombok, Jackson |

---

## 🚀 Quick Start

### Development Mode (H2 In-Memory)
```bash
./mvnw spring-boot:run
```
🌐 Application runs at: **http://localhost:8080**

### Production Profiles

<details>
<summary>🐘 PostgreSQL (Supabase)</summary>

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```
</details>

<details>
<summary>🐬 MySQL</summary>

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```
</details>

---

## 📡 API Endpoints

<div align="center">
<img src="docs/images/api_endpoints.png" alt="API Endpoints" width="600"/>
</div>

### 📦 Products
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/products` | List all products |
| `GET` | `/api/products/{id}` | Get product by ID |
| `POST` | `/api/products` | Create product |
| `PUT` | `/api/products/{id}` | Update product |
| `DELETE` | `/api/products/{id}` | Delete product |

### 👤 Customers
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/customers` | List all customers |
| `GET` | `/api/customers/{id}` | Get customer by ID |
| `POST` | `/api/customers` | Register customer |
| `PUT` | `/api/customers/{id}` | Update customer |

### 🛍️ Orders
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/orders` | List all orders |
| `GET` | `/api/orders/{id}` | Get order by ID |
| `POST` | `/api/orders` | Create order |
| `PUT` | `/api/orders/{id}/status` | Update status |

### 🛒 Cart
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/cart/{customerId}` | Get cart |
| `POST` | `/api/cart/add` | Add item |
| `DELETE` | `/api/cart/{customerId}/clear` | Clear cart |

### ❤️ Health
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/health` | Health check |

---

## 🗄️ Supabase Setup

1. 🌐 Create a project at [supabase.com](https://supabase.com)
2. 🔐 Get connection details from **Settings > Database**
3. ⚙️ Update `application-postgres.properties`:

```properties
spring.datasource.url=jdbc:postgresql://db.<project>.supabase.co:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=<your-password>
```

---

## 🚢 Deployment

<details>
<summary>🚂 Railway</summary>

1. Push to GitHub
2. Connect Railway to your repo
3. Add environment variables
4. Deploy! 🎉
</details>

<details>
<summary>🔲 Render</summary>

1. Create Web Service
2. Connect GitHub repo
3. **Build command:** `./mvnw clean package -DskipTests`
4. **Start command:** `java -jar target/*.jar`
</details>

---

## 📁 Project Structure

```
src/main/java/com/retailapp/
├── 🎯 controller/      # REST endpoints
├── ⚙️ service/         # Business logic
├── 💾 dao/             # Data access (JDBC)
├── 📦 model/           # Domain entities
├── 📋 dto/             # Request/Response DTOs
├── 🏭 factory/         # Object factories
├── 🔧 processor/       # Business processors
├── 📝 command/         # Commands & handlers
├── ⚠️ exception/       # Exception handling
└── ⚙️ config/          # Configuration
```

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

<div align="center">

**Made with ❤️ using Spring Boot**

⭐ Star this repo if you find it helpful!

</div>
