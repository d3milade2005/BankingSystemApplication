# Banking System API Examples

Base URL: `http://localhost:8080`

## Authentication Endpoints

### 1. Register New User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.doe@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "phoneNumber": "+1234567890",
    "address": "123 Main St, New York, NY 10001"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "userId": 1,
  "email": "john.doe@example.com",
  "firstName": "John",
  "lastName": "Doe"
}
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.doe@example.com",
    "password": "password123"
  }'
```

## Account Endpoints (Require Authentication)

### 3. Create Account
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "accountType": "SAVINGS",
    "currency": "USD"
  }'
```

Response:
```json
{
  "id": 1,
  "accountNumber": "1234567890",
  "accountType": "SAVINGS",
  "balance": 0.00,
  "currency": "USD",
  "active": true,
  "createdAt": "2025-10-09T13:34:00"
}
```

### 4. Get All User Accounts
```bash
curl -X GET http://localhost:8080/api/accounts \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 5. Get Account Details
```bash
curl -X GET http://localhost:8080/api/accounts/1234567890 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Transaction Endpoints (Require Authentication)

### 6. Deposit Money
```bash
curl -X POST "http://localhost:8080/api/transactions/deposit?accountNumber=1234567890&amount=1000.00" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 7. Withdraw Money
```bash
curl -X POST "http://localhost:8080/api/transactions/withdraw?accountNumber=1234567890&amount=100.00" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 8. Transfer Money
```bash
curl -X POST http://localhost:8080/api/transactions/transfer \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "sourceAccountNumber": "1234567890",
    "destinationAccountNumber": "9876543210",
    "amount": 500.00,
    "description": "Payment for services"
  }'
```

Response:
```json
{
  "id": 1,
  "transactionReference": "TXN-A1B2C3D4E5F6",
  "sourceAccountNumber": "1234567890",
  "destinationAccountNumber": "9876543210",
  "amount": 500.00,
  "type": "TRANSFER",
  "status": "COMPLETED",
  "description": "Payment for services",
  "createdAt": "2025-10-09T13:35:00",
  "completedAt": "2025-10-09T13:35:01"
}
```

### 9. Get Account Transaction History
```bash
curl -X GET http://localhost:8080/api/transactions/account/1234567890 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Account Types
- `SAVINGS` - Savings account
- `CHECKING` - Checking account
- `BUSINESS` - Business account

## Transaction Types
- `DEPOSIT` - Money deposited into account
- `WITHDRAWAL` - Money withdrawn from account
- `TRANSFER` - Money transferred between accounts
- `PAYMENT` - Payment transaction

## Transaction Status
- `PENDING` - Transaction in progress
- `COMPLETED` - Transaction successfully completed
- `FAILED` - Transaction failed
- `REVERSED` - Transaction reversed