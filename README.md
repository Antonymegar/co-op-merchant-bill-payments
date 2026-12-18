# Merchant Bill Payment API

A simple Spring Boot REST API that allows customers to pay merchant bills from their bank accounts.

## Features

- Register customer, merchant, and bank fee accounts.
- Pay merchant bills.
- Deduct a fixed KES 30 transaction charge from the customer.
- Credit the merchant with the bill amount and the bank fee account with the transaction charge.
- Retrieve a customer's five most recent bill payments.
- Validate incoming requests and return consistent error responses.

## Technology

- Java
- Spring Boot
- Spring Data JPA
- MySQL
- Maven
- Jakarta Bean Validation

## Prerequisites

## Make sure you have the following installed:

- Java (the version configured for this project)
- Maven, or use the included Maven Wrapper (`mvnw` / `mvnw.cmd`)
- MySQL

## Getting Started

### 1. Create the database

Create a MySQL database for the application. For example:

```sql
CREATE DATABASE merchant_bill_payment;
```

### 2. Configure the database connection

Open `src/main/resources/application.properties` and configure your MySQL connection:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/merchant_bill_payment
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

bank.transaction.charge=30.00
bank.fee-account-number=9000000001
```

Replace the database username and password with your local MySQL credentials. Keep the fee account number consistent with the bank fee account you register through the API.

### 3. Start the application

From the project root directory, run one of the following commands.

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

**Windows:**

```bash
mvnw.cmd spring-boot:run
```

If Maven is installed globally, you can instead run:

```bash
mvn spring-boot:run
```

The API will be available at: <http://localhost:8080>

## API Endpoints

All request bodies should be sent as raw JSON in Postman with the header:

```
Content-Type: application/json
```

### 1. Register an account

Creates a customer, merchant, or bank fee account.

- **Method:** `POST`
- **URL:** `http://localhost:8080/api/accounts`
- **Success:** `201 Created`

**Customer request:**

```json
{
  "accountNumber": "1000012345",
  "accountName": "John Kamau",
  "accountType": "CUSTOMER",
  "openingBalance": 15000.00
}
```

**Merchant request:**

```json
{
  "accountNumber": "2000012345",
  "accountName": "Nairobi Water Services",
  "accountType": "MERCHANT",
  "openingBalance": 0.00
}
```

**Bank fee account request:**

```json
{
  "accountNumber": "9000000001",
  "accountName": "Bank Transaction Fee Account",
  "accountType": "BANK_FEE",
  "openingBalance": 0.00
}
```

Register the bank fee account once before making payments. Its account number must match `bank.fee-account-number` in `application.properties`.

### 2. Make a bill payment

Debits the customer by the bill amount plus the KES 30 charge. The merchant receives the bill amount, and the bank fee account receives the charge.

- **Method:** `POST`
- **URL:** `http://localhost:8080/api/bill-payments`
- **Success:** `201 Created`

**Request:**

```json
{
  "customerAccountNumber": "1000012345",
  "merchantAccountNumber": "2000012345",
  "billAmount": 2500.00,
  "description": "Nairobi Water bill payment"
}
```

The transaction charge and fee account are configured by the application; they are not supplied in the request.

**Expected balance movement:**

| Account          | Debit / Credit | Amount       |
| ---------------- | -------------- | ------------ |
| Customer         | Debit          | KES 2,530.00 |
| Merchant         | Credit         | KES 2,500.00 |
| Bank fee account | Credit         | KES 30.00    |

The payment is processed in a database transaction. If the payment fails, the account balance changes are rolled back.

### 3. Get a mini statement

Returns the customer's current balance and up to five most recent bill payments.

- **Method:** `POST`
- **URL:** `http://localhost:8080/api/mini-statements`
- **Success:** `200 OK`

**Request:**

```json
{
  "accountNumber": "1000012345"
}
```

## Suggested Postman Testing Order

1. Register the customer account.
2. Register the merchant account.
3. Register the bank fee account.
4. Make a bill payment.
5. Retrieve the customer's mini statement.

## Use the same account numbers in the payment request that you used when registering the accounts.

## Common Error Responses

| HTTP status               | Meaning                                | Example                              |
| ------------------------- | -------------------------------------- | ------------------------------------ |
| 400 Bad Request           | Invalid input or business rule failure | Insufficient funds or invalid amount |
| 404 Not Found             | Requested account does not exist       | Unknown account number               |
| 409 Conflict              | Database constraint conflict           | Duplicate account number             |
| 500 Internal Server Error | Unexpected server error                | Unhandled application error          |

**Example error response:**

```json
{
  "status": 400,
  "message": "Insufficient account balance",
  "timestamp": "2026-12-18T14:00:00"
}
```

## Notes

- Account types are `CUSTOMER`, `MERCHANT`, and `BANK_FEE`.
- The transaction charge is configured in `application.properties`.
- The mini statement currently lists bill payments only; it is not a complete account ledger.
- This project is an API exercise and does not currently implement authentication or authorization.