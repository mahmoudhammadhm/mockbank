# Mock Bank API (for the app developer)

A fake bank. It holds virtual cards and balances and answers one question: *can this card pay this amount?*
No real money. Use only the test cards below.

## Connection

| | |
|---|---|
| Base URL | `http://<HOST>:8080/api/v1` (the owner tells you the address) |
| Auth | Header `X-API-Key: <key>` on every request (the owner gives you the key) |
| Format | JSON in, JSON out. Amounts are numbers with at most 2 decimals, in EGP |
| Server to server | Call this API from your backend. Do not ship the API key inside a mobile app |

Without a valid key you get `401`.

## Test cards (expiry 12/2030, balances reset only when the owner resets the database)

| Card number | CVV | Start balance | Use it to test |
|---|---|---|---|
| 4111111111111111 | 123 | 5000.00 | A normal successful payment |
| 4242424242424242 | 456 | 250.00 | Payments that eventually run out of money |
| 5555555555554444 | 789 | 10.00 | `INSUFFICIENT_FUNDS` (try paying 50) |
| 4000000000000002 | 321 | 1000.00 | `CARD_BLOCKED` (this card is blocked) |

## Pay

`POST /payments` with the header `Idempotency-Key: <unique value per payment, max 100 chars>`

```json
{
  "cardNumber": "4111111111111111",
  "expiryMonth": 12,
  "expiryYear": 2030,
  "cvv": "123",
  "amount": 200.00,
  "description": "Coffee"
}
```

Approved, HTTP `200`:
```json
{ "transactionId": "5f1c...", "status": "SUCCESS", "reasonCode": null,
  "amount": 200.00, "currency": "EGP", "createdAt": "2026-12-05T10:15:30Z" }
```

Declined, HTTP `422`:
```json
{ "transactionId": "9a2e...", "status": "FAILED", "reasonCode": "INSUFFICIENT_FUNDS",
  "amount": 50.00, "currency": "EGP", "createdAt": "2026-12-05T10:16:02Z" }
```

| reasonCode | Meaning |
|---|---|
| `INVALID_CARD_DETAILS` | Unknown card, wrong expiry or wrong CVV. One code for all three on purpose |
| `CARD_BLOCKED` | The card is blocked |
| `CARD_EXPIRED` | The card expired |
| `INSUFFICIENT_FUNDS` | Balance is lower than the amount |

`transactionId` is `null` when the card number is unknown (there is no card to record it on).

### Idempotency (no double charge)

Send a new `Idempotency-Key` for every new payment. If your request times out, **retry with the same key**:
you get the original result back and the card is charged once. Reusing a key for a different card or amount
returns `409 IDEMPOTENCY_KEY_REUSED`.

## Cards and history

The `id` of a card (a UUID) is returned when a card is created. For the test cards it is printed in the
server log at startup (`Seeded test card ending 1111, id ...`).

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/cards` | Create a card: `cardNumber`, `cardholderName`, `expiryMonth`, `expiryYear`, `cvv`, `balance` |
| `GET` | `/cards/{id}` | Masked number, status and **balance** |
| `POST` | `/cards/{id}/block` and `/unblock` | Block or unblock |
| `POST` | `/cards/{id}/topups` | Add money: `{ "amount": 100.00, "description": "..." }`. `Idempotency-Key` is optional |
| `GET` | `/cards/{id}/transactions?page=0&size=20` | History, newest first |
| `GET` | `/transactions/{transactionId}` | One transaction |

`GET /cards/{id}` example:
```json
{ "id": "a3f9...", "maskedCardNumber": "**** **** **** 1111", "cardholderName": "Ahmed Test",
  "expiryMonth": 12, "expiryYear": 2030, "balance": 4800.00, "currency": "EGP",
  "status": "ACTIVE", "createdAt": "2026-12-05T09:00:00Z" }
```

## Errors (anything that is not a payment decision)

```json
{ "status": 400, "code": "VALIDATION_ERROR", "message": "amount: must be greater than or equal to 0.01",
  "timestamp": "2026-12-05T10:20:00Z" }
```

| HTTP | Meaning |
|---|---|
| 400 | Bad request body, missing `Idempotency-Key`, bad id |
| 401 | Missing or wrong `X-API-Key` |
| 404 | Card or transaction not found |
| 409 | Card already exists, or `Idempotency-Key` reused for a different request |
| 422 | Business rule (for example a payment decline, or topping up a blocked card) |
| 500 | A bug on the bank side: tell the owner |

## Limits

- Card number: exactly 16 digits. CVV: exactly 3 digits.
- Amount per payment or top-up: 0.01 to 1,000,000.00.
- Page size: 1 to 100.
