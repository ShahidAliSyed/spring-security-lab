#!/bin/bash

BASE_URL="http://localhost:8080"
ADMIN_USER="admin@example.com"
ADMIN_PASSWORD="admin123"

echo "1) Login"
curl -i -X POST "$BASE_URL/api/users/login" \
  -u "$ADMIN_USER:$ADMIN_PASSWORD"

echo ""
echo "2) Admin access review"
curl -i -u "$ADMIN_USER:$ADMIN_PASSWORD" \
  "$BASE_URL/api/users/admin/access-review"

echo ""
echo "3) Disabled accounts review"
curl -i -u "$ADMIN_USER:$ADMIN_PASSWORD" \
  "$BASE_URL/api/users/support/disabled-accounts"

echo ""
echo "4) Disable account"
curl -i -X POST "$BASE_URL/api/users/admin/disable-account" \
  -u "$ADMIN_USER:$ADMIN_PASSWORD" \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com"}'
