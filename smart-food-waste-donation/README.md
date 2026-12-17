# FoodBridge — Smart Food Waste Management & Donation System

A full-stack web platform built with **Spring Boot**, **MySQL**, **Spring Data JPA / Hibernate**, and **React (Vite)** to connect surplus food donors (restaurants, hostels, hotels, event organizers) with verified NGOs for timely food collection and waste reduction.

---

## Project Structure

```text
smart-food-waste-donation/
├── backend/                               # Spring Boot 3.4 REST API + JPA + MySQL
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/foodshare/
│       │   ├── FoodDonationApplication.java
│       │   ├── component/                 # @Component mapper & initial data seeder
│       │   ├── config/                    # CORS configuration for React
│       │   ├── controller/                # @RestController endpoints
│       │   ├── dto/                       # Request & Response DTOs with validation
│       │   ├── exception/                 # @RestControllerAdvice global error handler
│       │   ├── model/                     # JPA entities (Donor, NGO, Donation, CollectionRequest)
│       │   ├── repository/                # @Repository Spring Data JPA interfaces
│       │   └── service/                   # @Service business logic & transactions
│       ├── main/resources/application.properties
│       └── test/                          # End-to-end MockMvc integration test
├── frontend/                              # React 18 + Vite frontend
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/client.js                  # REST API client
│       ├── components/                    # Dashboard, NGO Marketplace, Donor Portal, Directory
│       ├── styles/app.css
│       └── utils/formatters.js
├── database/
│   └── food_donation_schema.sql           # Standalone MySQL DDL script
└── postman/
    └── Smart_Food_Waste_Donation_API.postman_collection.json
```

---

## Implemented Features

- **Donor & NGO Registration**: Separate registration flows with uniqueness checks on email and NGO registration number.
- **Surplus Food Posting**: Donors publish food item name, category, quantity (kg), estimated servings, pickup location, expiry timestamp, and storage notes.
- **NGO Marketplace**: NGOs browse non-expired available donations, filter by food category or search query, view expiry urgency, and submit food collection requests.
- **Donor Approval & Lifecycle Tracking**: Donors accept or reject NGO collection requests. Donation statuses transition cleanly through `Available` → `Requested` → `Accepted` → `Collected` (and rejecting a single pending request returns the donation to `Available`).
- **Impact Statistics Dashboard**: Real-time totals for donations, posted vs. collected quantities (kg), estimated meals saved, category breakdown, and active donors/NGOs.

---

## Prerequisites

- **Java 17+** (JDK 17 or higher)
- **Maven 3.8+**
- **MySQL 8.0+**
- **Node.js 18+** & **npm**

---

## Setup & Running Locally

### 1. Configure MySQL Database

Start your MySQL server and either run the provided SQL script or let Hibernate create the schema automatically:

```sql
SOURCE database/food_donation_schema.sql;
```

Update `backend/src/main/resources/application.properties` if your MySQL username or password differs from `root` / `root`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/food_donation_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
spring.datasource.username=root
spring.datasource.password=root
```

### 2. Start the Spring Boot Backend

```bash
cd backend
mvn spring-boot:run
```

The backend runs on `http://localhost:8080` and automatically seeds sample donors, NGOs, and donations on first startup when the database is empty (`app.seed-data=true`).

To run the automated integration test suite (uses an isolated H2 in-memory MySQL-mode database):

```bash
cd backend
mvn test
```

### 3. Start the React Frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser. Vite proxies `/api/*` requests directly to `http://localhost:8080`.

---

## REST API Reference

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/donors` | Register a new food donor |
| `GET` | `/api/donors` | List all registered donors |
| `POST` | `/api/ngos` | Register a new NGO |
| `GET` | `/api/ngos` | List all registered NGOs |
| `POST` | `/api/donations` | Post a new surplus food donation |
| `GET` | `/api/donations/available` | View available (non-expired) food donations |
| `GET` | `/api/donations` | List all donations (optional `?donorId=` and `?status=`) |
| `POST` | `/api/donations/{id}/request` | NGO requests collection of a donation |
| `PUT` | `/api/donations/{id}/status` | Update donation status (`Available`, `Requested`, `Accepted`, `Collected`, or `Rejected`) |
| `GET` | `/api/donations/statistics` | Fetch total donations, collected kg, servings saved, and category counts |
| `GET` | `/api/requests/ngo/{ngoId}` | List collection requests submitted by an NGO |

---

## Testing with Postman

Import `postman/Smart_Food_Waste_Donation_API.postman_collection.json` into Postman, ensure the Spring Boot server is running on port `8080`, and execute requests `1` through `10` sequentially to verify the complete donation workflow.
