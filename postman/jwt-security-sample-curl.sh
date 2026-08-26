#!/bin/bash

BASE_URL="http://localhost:8080"
EMAIL="admin@example.com"
PASSWORD="Password@123"
TOKEN="<paste-jwt-token-here>"
DOCUMENT_ID="1"

echo "1) Get JWT token"
curl -i -X POST "$BASE_URL/api/jwt-security/auth/authToken" \
  -H "Content-Type: application/json" \
  -d "{
    \"email\": \"$EMAIL\",
    \"password\": \"$PASSWORD\"
  }"

echo ""
echo "2) List documents"
curl -i "$BASE_URL/api/jwt-security/documents" \
  -H "Authorization: Bearer $TOKEN"

echo ""
echo "3) Get document by id"
curl -i "$BASE_URL/api/jwt-security/documents/$DOCUMENT_ID" \
  -H "Authorization: Bearer $TOKEN"

echo ""
echo "4) Create document"
curl -i -X POST "$BASE_URL/api/jwt-security/documents" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fileName": "salary-slip.pdf",
    "documentType": "PAYSLIP",
    "description": "August salary slip",
    "storagePath": "docs/payroll/august-salary-slip.pdf"
  }'

echo ""
echo "5) Delete document"
curl -i -X DELETE "$BASE_URL/api/jwt-security/documents/$DOCUMENT_ID" \
  -H "Authorization: Bearer $TOKEN"
