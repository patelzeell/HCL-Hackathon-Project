# Z Bank Credit Card System Architecture

## Scope
- `ZBankCreditCardService` handles application intake, card approval/issuance, and first-time PIN change.
- `ZBankCreditRatingService` calculates and stores credit scores, then publishes the rating result back to the card service.
- `ZBankNotificationService` is removed from the MVP because it is outside the current acceptance criteria.

## High-Level Design
```text
Postman
  -> Credit Card Service (8080)
       -> Kafka topic: customerapplicationevent
            -> Credit Rating Service (8081)
                 -> Kafka topic: customer-rating-results
                      -> Credit Card Service consumes result
```

## Service Responsibilities

### Credit Card Service
- Exposes JWT-authenticated APIs for application submission and application lookup.
- Stores applicant and application data in MySQL.
- Publishes application submitted events to Kafka.
- Consumes rating results from Kafka and approves/rejects applications.
- Generates card number, first-time PIN, and supports first-time login PIN reset.

### Credit Rating Service
- Exposes JWT-authenticated APIs for score evaluation and score lookup.
- Consumes application events from Kafka.
- Applies score rules:
  - already holds 2 or more cards -> `300`
  - salary > `200000` -> `500`
  - salary between `50000` and `200000` -> `150`
  - salary below `50000` -> `50`
  - if existing score is present, use it as-is
- Persists score decision and publishes the result event.

## Data Stores
- `zbank_creditcard` stores applicants, credit card applications, and issued cards.
- `banking_db` stores evaluated credit scores and decisions.
- Both use MySQL with `ddl-auto=update` for local development.

## Security
- Both services use JWT bearer authentication.
- Demo users are in-memory only:
  - `customer / customer123`
  - `admin / admin123`
- JWT secret is shared between both services for the local MVP.

## Core APIs
- `POST /api/v1/auth/token`
- `POST /api/v1/applications`
- `GET /api/v1/applications/{applicationId}`
- `POST /api/v1/credit-cards/first-login`
- `POST /api/v1/credit-scores/{applicationId}`

## Runtime Dependencies
- MySQL on `localhost:3306`
- Kafka on `localhost:9092`
- Zookeeper on `localhost:2181`

## Startup Order
1. `docker compose up -d`
2. Start `ZBankCreditCardService`
3. Start `ZBankCreditRatingService`
4. Use Postman to request JWT, submit application, and query status

## Notes
- Notification service is intentionally omitted until there is a real requirement for email/SMS/push delivery.
- A production version should replace in-memory users with a user store and use separate JWT signing per auth boundary.

## Certificate
- [View Certificate](assets/Zeel%20Patel_HCLTech-Certificate.pdf)
