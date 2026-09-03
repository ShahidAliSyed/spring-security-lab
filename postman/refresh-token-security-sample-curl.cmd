# End-to-end refresh token demo for bank account access

# 1. Login and capture accessToken + refreshToken from the response
curl -X POST "http://localhost:8084/api/auth/login" ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"admin@retailbank.local\",\"password\":\"admin123\"}"

# 2. Access the protected bank account API with the short-lived access token
curl -X GET "http://localhost:8084/api/banking/accounts/me" ^
  -H "Authorization: Bearer REPLACE_WITH_ACCESS_TOKEN"

# 3. If the access token expires, confirm the next step for the demo
curl -X POST "http://localhost:8084/api/auth/refresh-guidance" ^
  -H "Content-Type: application/json" ^
  -d "{\"expiredAccessToken\":\"REPLACE_WITH_EXPIRED_ACCESS_TOKEN\",\"refreshToken\":\"REPLACE_WITH_REFRESH_TOKEN\"}"

# 4. Exchange refresh token for a new access token and rotated refresh token
curl -X POST "http://localhost:8084/api/auth/refresh" ^
  -H "Content-Type: application/json" ^
  -d "{\"refreshToken\":\"REPLACE_WITH_REFRESH_TOKEN\"}"

# 5. Retry the protected bank account API with the new access token
curl -X GET "http://localhost:8084/api/banking/accounts/me" ^
  -H "Authorization: Bearer REPLACE_WITH_NEW_ACCESS_TOKEN"
