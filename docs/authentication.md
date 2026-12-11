# Authentication foundation

Register using POST /api/v1/auth/register with JSON displayName, email and password.
Passwords must be 12–72 characters and at most 72 UTF-8 bytes. A successful
registration returns HTTP 201 and creates the trader plus INR 100000.00 virtual
account in one database transaction. Login with POST /api/v1/auth/login using
email and password. Use its accessToken as `Authorization: Bearer <token>` for
GET /api/v1/auth/me. Tokens expire in 15 minutes. Registration does not issue a
session or token. Public market and health endpoints remain accessible.

The runtime needs a Base64-encoded randomly generated secret of at least 32 bytes
in TRADEFLOW_JWT_SECRET, plus the three database environment variables described
in database-foundation.md. The H2 test profile uses a public dummy key only in
src/test/resources. Never activate the test profile in deployment. Do not commit
credentials or tokens, and do not share them in chat.

Before public deployment: verify PostgreSQL with a dedicated development database,
add login/registration rate limiting, configure explicit CORS for the frontend,
use HTTPS, review secret rotation, and complete security tests. There is no
refresh token, revocation, email verification or password reset yet. Do not use
persistent browser localStorage for tokens; frontend token handling is deferred.
Only simulated cash exists; no order execution or real money is implemented.
