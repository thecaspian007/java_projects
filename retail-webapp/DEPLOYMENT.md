# Deployment Guide for Retail WebApp

## 1. Supabase Database Setup (FREE PostgreSQL)

### Step 1: Create Supabase Account
1. Go to https://supabase.com
2. Sign up with GitHub/Email
3. Create a new project

### Step 2: Get Connection Details
1. Go to **Settings** > **Database**
2. Find the connection string section
3. Copy the **JDBC** connection string (looks like):
   ```
   jdbc:postgresql://db.<project-ref>.supabase.co:5432/postgres
   ```

### Step 3: Configure Your App
Update `src/main/resources/application-postgres.properties`:
```properties
spring.datasource.url=jdbc:postgresql://db.YOUR-PROJECT-REF.supabase.co:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=YOUR_DATABASE_PASSWORD
spring.datasource.driver-class-name=org.postgresql.Driver
```

### Step 4: Create Tables
1. Go to Supabase **SQL Editor**
2. Copy content from `src/main/resources/schema.sql`
3. Run the queries

---

## 2. Railway Deployment (FREE $5/month credits)

### Step 1: Prepare for Deployment
1. Push your code to GitHub:
   ```bash
   cd /Users/sumeet/java_projects/retail-webapp
   git init
   git add .
   git commit -m "Initial commit - Retail WebApp"
   git remote add origin https://github.com/YOUR_USERNAME/retail-webapp.git
   git push -u origin main
   ```

### Step 2: Deploy on Railway
1. Go to https://railway.app
2. Sign in with GitHub
3. Click **New Project** > **Deploy from GitHub repo**
4. Select your `retail-webapp` repository
5. Railway will auto-detect Java/Maven

### Step 3: Configure Environment Variables
In Railway project settings, add:
```
SPRING_PROFILES_ACTIVE=postgres
SPRING_DATASOURCE_URL=jdbc:postgresql://db.xxx.supabase.co:5432/postgres
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_supabase_password
```

### Step 4: Access Your API
After deployment, Railway provides a URL like:
```
https://retail-webapp-production.up.railway.app
```

Your endpoints will be:
- `GET https://your-app.up.railway.app/api/health`
- `GET https://your-app.up.railway.app/api/products`
- `POST https://your-app.up.railway.app/api/orders`

---

## 3. Render Deployment (Alternative FREE option)

### Step 1: Create Web Service
1. Go to https://render.com
2. New > Web Service
3. Connect your GitHub repository

### Step 2: Configuration
- **Build Command**: `./mvnw clean package -DskipTests`
- **Start Command**: `java -jar target/retail-webapp-1.0.0.jar`
- **Environment**: Add same environment variables as Railway

---

## 4. Fly.io Deployment (Advanced FREE option)

### Step 1: Install Fly CLI
```bash
brew install flyctl
flyctl auth login
```

### Step 2: Create Dockerfile
Create `Dockerfile` in project root:
```dockerfile
FROM eclipse-temurin:17-jre
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Step 3: Deploy
```bash
flyctl launch
flyctl secrets set SPRING_PROFILES_ACTIVE=postgres
flyctl secrets set SPRING_DATASOURCE_URL=jdbc:postgresql://...
flyctl deploy
```

---

## 5. Testing Deployed API

### Using curl
```bash
# Health check
curl https://your-app.railway.app/api/health

# Get products
curl https://your-app.railway.app/api/products

# Create order
curl -X POST https://your-app.railway.app/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "items": [{"productId": 1, "quantity": 2}],
    "shippingAddress": "123 Main St",
    "paymentMethod": "CREDIT_CARD"
  }'
```

### Using Postman/Insomnia
Import the base URL and test all endpoints.

---

## Cost Summary

| Service | Free Tier |
|---------|-----------|
| **Supabase** | 500MB database forever free |
| **Railway** | $5 credits/month |
| **Render** | Free (sleeps after 15 min inactivity) |
| **Fly.io** | 3 VMs free |

**Total for basic setup: $0/month** ✅
