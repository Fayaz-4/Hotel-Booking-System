# AI Search and Chatbot Postman Test Plan

## 1. AI Search (`POST /api/search/ai`)

1. Obtain a JWT access token via `POST /api/auth/login`.
2. Create a POST request to `http://localhost:8080/api/search/ai` with:
   - Headers:
     - `Authorization: Bearer <JWT>`
     - `Content-Type: application/json`
   - Body:
     ```json
     { "query": "cheap hotels in Mumbai under 3000 next weekend" }
     ```
3. Verify:
   - HTTP status is 200.
   - Response is a JSON array of hotel search results.
4. Try another query:
   ```json
   { "query": "2 adults in Chennai for 1 night under 2000" }
   ```
5. Temporarily set an invalid `ai.api.key` and repeat step 2:
   - The request should still return either:
     - A rule-based search result, or
     - A 400 error if no city could be parsed (fallback behavior).

## 2. Chatbot (`POST /api/chat`)

1. Create a POST request to `http://localhost:8080/api/chat` with:
   - Headers:
     - `Content-Type: application/json`
   - Body:
     ```json
     { "message": "Explain what JWT is in simple terms" }
     ```
2. Verify:
   - HTTP status is 200.
   - `reply` contains a clear explanation of JWT.
3. Ask for policies:
   ```json
   { "message": "What is the hotel check-in time?" }
   ```
4. For booking-specific questions:
   - Login and get a JWT.
   - Create a booking and note its `id`.
   - Call:
     ```json
     { "message": "Please cancel this booking", "bookingId": <id> }
     ```
   - Include the `Authorization: Bearer <JWT>` header.
   - Verify that the booking is cancelled or an explanatory error is returned.
5. Temporarily set an invalid `ai.api.key` and repeat step 1:
   - Chat should return a polite offline reply explaining that the AI service is unavailable, but still provide guidance based on local rules.

