# Salaar Store — Spring Boot Backend

## Tech Stack
- **Java 17** + Spring Boot 3.2
- **MySQL** (Railway managed)
- **Spring Security** + JWT auth
- **Spring Data JPA** + Hibernate

---

## API Endpoints

| Method | Endpoint              | Auth? | Description              |
|--------|-----------------------|-------|--------------------------|
| POST   | /api/auth/signup      | No    | Register new user        |
| POST   | /api/auth/login       | No    | Login, returns JWT token |
| GET    | /api/products         | No    | All products             |
| GET    | /api/products/{id}    | No    | Single product           |
| GET    | /api/orders           | Yes   | My orders (newest first) |
| GET    | /api/orders/{id}      | Yes   | Order with item details  |
| POST   | /api/orders           | Yes   | Place new order          |

---

## Database Tables

```
users          → id, name, email, password, created_at
products       → id, name, category, price, original_price, rating, reviews, stock, image, description
orders         → id, user_id, subtotal, shipping, total, status, created_at
order_details  → id, order_id, product_id, quantity, unit_price
```

**Indexes:**
- `users.email` (unique)
- `products.category`
- `orders.user_id`, `orders.created_at`, `orders.status`
- `order_details.order_id`, `order_details.product_id`

---

## Deploy to Railway

### 1. Create Railway project
1. Go to [railway.app](https://railway.app) → New Project
2. **Add a service** → MySQL  
3. **Add a service** → GitHub Repo (point to this backend repo)

### 2. Set environment variables on the Spring Boot service

| Variable         | Value (from Railway MySQL service)              |
|------------------|-------------------------------------------------|
| `DATABASE_URL`   | `jdbc:mysql://${{MySQL.RAILWAY_PRIVATE_DOMAIN}}:3306/railway?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `MYSQL_USER`     | `${{MySQL.MYSQLUSER}}`                          |
| `MYSQL_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}`                      |
| `JWT_SECRET`     | any random 32+ char string                      |
| `FRONTEND_URL`   | `https://your-app.vercel.app`                   |

> Railway reference syntax `${{MySQL.VAR}}` auto-injects MySQL service values.

### 3. Deploy
Railway auto-detects Maven and runs `mvn package` then starts the JAR.  
Health check URL: `https://your-service.railway.app/actuator/health`

---

## Connect Frontend

In `App.jsx`, replace localStorage auth with API calls:

```js
const API = "https://your-service.railway.app";

// Signup
const res = await fetch(`${API}/api/auth/signup`, {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ name, email, password })
});
const { token, name: userName } = await res.json();
localStorage.setItem("token", token);

// Authenticated request
const orders = await fetch(`${API}/api/orders`, {
  headers: { Authorization: `Bearer ${localStorage.getItem("token")}` }
}).then(r => r.json());
```
