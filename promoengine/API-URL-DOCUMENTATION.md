## PromoEngineX REST API - URL Reference

This document lists **implemented** and **planned** REST endpoints for the Spring Boot backend.

Conventions:
- Request/response bodies are JSON.
- All secured endpoints require an `Authorization: Bearer <jwt>` header.
- Roles: `ADMIN`, `MERCHANDISER`, `MARKETING_MANAGER`, `STORE_MANAGER`, `CUSTOMER`.

---

### 1. Identity & Access Management

#### 1.1 Login
- **URL**: `POST /api/v1/auth/login`
- **Auth**: Public
- **Body**:
```json
{
  "email": "admin@promoengine.com",
  "password": "admin@123"
}
```
- **Response**:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "jwt-token",
    "name": "Admin User",
    "role": "ADMIN"
  }
}
```

#### 1.2 Customer Signup
- **URL**: `POST /api/v1/auth/customer/signup`
- **Auth**: Public
- **Body**:
```json
{
  "name": "Google User",
  "email": "customer@example.com",
  "password": "Secret@123",
  "age": 25,
  "phone": "9999999999"
}
```
- **Response**: `success=true` with `message: "Customer registered successfully"`.

#### 1.3 Admin – Create Staff User
- **URL**: `POST /api/v1/auth/admin/users`
- **Auth**: `ADMIN`
- **Body**:
```json
{
  "name": "Merch User",
  "email": "merch@promoengine.com",
  "password": "Merch@123",
  "role": "MERCHANDISER", // or MARKETING_MANAGER, STORE_MANAGER
  "phone": "9999999999"
}
```
- **Response**: `success=true`, user created.

---

### 2. Product & Category Mapping (Admin / Catalog)

#### 2.1 Create Category
- **URL**: `POST /api/v1/admin/catalog/categories`
- **Auth**: `ADMIN`
- **Body**:
```json
{
  "name": "Electronics",
  "parentCategoryId": null
}
```
- **Response**: Created `Category` record.

#### 2.2 Create Product
- **URL**: `POST /api/v1/admin/catalog/products`
- **Auth**: `ADMIN`
- **Body**:
```json
{
  "name": "Wireless Headphones",
  "sku": "WH-001",
  "categoryId": 1,
  "price": 299.99,
  "imageUrl": "https://..."
}
```
- **Response**: Created `Product` record.

#### 2.3 List Products (Backoffice)
- **URL**: `GET /api/v1/admin/catalog/products`
- **Auth**: `ADMIN`, `MERCHANDISER`, `MARKETING_MANAGER`, `STORE_MANAGER`
- **Query Params**: *(planned)* `?categoryId=...`, `?search=...`
- **Response**: List of products.

#### 2.4 List Products (Customer Shop)
- **URL**: `GET /api/v1/catalog/products`
- **Auth**: Public (Customer)
- **Query Params**: *(planned)* `?categoryId=...`, `?search=...`
- **Response**: List of products for shop UI.

---

### 3. Promotion & Discount Rule Management (Merchandiser)

#### 3.1 Create Promotion
- **URL**: `POST /api/v1/merchandising/promotions`
- **Auth**: `MERCHANDISER`
- **Body**:
```json
{
  "name": "Summer Sale 2026",
  "description": "20% off on select products",
  "discountType": "PERCENT",       // Flat / PERCENT / BOGO / MixMatch
  "discountValue": 20,
  "minQuantity": 1,
  "minAmount": 100.0,
  "startDate": "2026-03-08",
  "endDate": "2026-03-31",
  "productIds": [1, 2],
  "categoryIds": [1]
}
```
- **Response**: Promotion with `status = "PENDING"`. Store Managers receive a notification.

#### 3.2 List Promotions (Merchandiser view)
- **URL**: `GET /api/v1/merchandising/promotions`
- **Auth**: `MERCHANDISER`
- **Response**: List of promotions (currently pending list; can be extended with filters).

---

### 4. Campaign Management & Targeting / Coupon Management (Marketing)

#### 4.1 Create Campaign
- **URL**: `POST /api/v1/marketing/campaigns`
- **Auth**: `MARKETING_MANAGER`
- **Body**:
```json
{
  "name": "Spring Sale 2026",
  "description": "Targeting young adults",
  "channel": "APP",              // Email/SMS/App/InStore
  "startDate": "2026-03-10",
  "endDate": "2026-03-31",
  "minAge": 18,
  "maxAge": 30,
  "productIds": [1, 2],
  "categoryIds": [1]
}
```
- **Response**: Campaign with `status = "PENDING"`. Age range is stored in a Segment JSON.

#### 4.2 Create Coupon
- **URL**: `POST /api/v1/marketing/coupons`
- **Auth**: `MARKETING_MANAGER`
- **Body**:
```json
{
  "code": "SAVE20",
  "description": "20% off orders above $100",
  "discountType": "PERCENT",     // Flat / PERCENT
  "discountValue": 20,
  "usageLimit": 100,
  "minPurchaseAmount": 100.0,
  "maxDiscount": 100.0,
  "startDate": "2026-03-08",
  "endDate": "2026-03-31"
}
```
- **Response**: Coupon with `status = "PENDING"`. Store Managers notified for approval.

*(Planned)* Marketing listing endpoints:
- `GET /api/v1/marketing/campaigns` – list campaigns with status and basic metrics.
- `GET /api/v1/marketing/coupons` – list coupons with status and usage counts.

---

### 5. Store Manager – Approvals & Analytics

#### 5.1 List Pending Promotions
- **URL**: `GET /api/v1/store/approvals/promotions`
- **Auth**: `STORE_MANAGER`
- **Response**: Array of promotions with `status = "PENDING"`.

#### 5.2 Approve/Reject Promotion
- **URL**: `POST /api/v1/store/approvals/promotions/{id}`
- **Auth**: `STORE_MANAGER`
- **Query Params**:
  - `approve` (boolean, required) – `true` to approve, `false` to reject.
- **Response**: Updated promotion with new `status` (`APPROVED`/`REJECTED`).

#### 5.3 List Pending Campaigns
- **URL**: `GET /api/v1/store/approvals/campaigns`
- **Auth**: `STORE_MANAGER`
- **Response**: List of campaigns (PENDING).

#### 5.4 Approve/Reject Campaign
- **URL**: `POST /api/v1/store/approvals/campaigns/{id}?approve=true|false`
- **Auth**: `STORE_MANAGER`
- **Response**: Updated campaign.

#### 5.5 List Pending Coupons
- **URL**: `GET /api/v1/store/approvals/coupons`
- **Auth**: `STORE_MANAGER`
- **Response**: List of coupons (PENDING).

#### 5.6 Approve/Reject Coupon
- **URL**: `POST /api/v1/store/approvals/coupons/{id}?approve=true|false`
- **Auth**: `STORE_MANAGER`
- **Response**: Updated coupon.

#### 5.7 Notifications (planned)
- **URL**: `GET /api/v1/store/notifications`
- **Auth**: `STORE_MANAGER`
- **Response**: Unread notifications for dashboard header.

#### 5.8 Analytics (planned)
- **Example URLs** (to be backed by `Redemption` and `PromoReport` data):
  - `GET /api/v1/store/analytics/top-promotions`
  - `GET /api/v1/store/analytics/recent-redemptions`

---

### 6. Customer – Checkout & Redemption (planned)

These endpoints will power the **cart modal** and **order completion**:

#### 6.1 Price Preview / Checkout
- **URL**: `POST /api/v1/redemption/checkout`
- **Auth**: `CUSTOMER`
- **Body** (example):
```json
{
  "items": [
    { "productId": 1, "quantity": 1 },
    { "productId": 2, "quantity": 2 }
  ],
  "couponCode": "SAVE20"
}
```
- **Response** (planned shape):
```json
{
  "success": true,
  "message": "Checkout summary",
  "data": {
    "subtotal": 299.99,
    "promotionDiscount": 100.0,
    "couponDiscount": 100.0,
    "total": 99.99,
    "appliedPromotions": ["sale"],
    "appliedCoupon": "SAVE20"
  }
}
```

#### 6.2 Complete Purchase
- **URL**: `POST /api/v1/redemption/complete`
- **Auth**: `CUSTOMER`
- **Body**:
```json
{
  "checkoutId": "generated-from-previous-step",
  "paymentReference": "Razorpay/Stripe/Mock",
  "shippingAddress": "optional"
}
```
- **Response**:
  - Saves `Redemption` + `CouponRedemption` records for analytics.
  - Returns final order info for confirmation screen.

---

### 7. Configuration Notes (`application.properties` lines 18–31)

- `app.security.jwt.secret` – secret key used by `JwtTokenProvider` to sign JWT tokens. **Change this for production.**
- `app.security.jwt.expiration-ms` – token validity in milliseconds (default `3600000` = 1 hour).
- `app.frontend.url` – base URL for the Angular app (`http://localhost:4200`).
- Google OAuth placeholders:
  - `spring.security.oauth2.client.registration.google.client-id`
  - `spring.security.oauth2.client.registration.google.client-secret`
  - `spring.security.oauth2.client.registration.google.scope`
  - `spring.security.oauth2.client.registration.google.redirect-uri`
  - `spring.security.oauth2.client.registration.google.client-name`

These values should be replaced with real **Google OAuth client credentials** and will be used later to enable "Continue with Google" login on the customer UI.

