#!/usr/bin/env bash
set -euo pipefail

PRODUCTS_FILE="${1:-data/example-products.json}"
BASE_URL="${2:-http://localhost:8080}"
ENDPOINT="${BASE_URL%/}/products"

if [[ ! -f "$PRODUCTS_FILE" ]]; then
  echo "Products file not found: $PRODUCTS_FILE" >&2
  exit 1
fi

if ! command -v curl >/dev/null 2>&1; then
  echo "curl is required but was not found on PATH" >&2
  exit 1
fi

TOTAL="$(grep -c '^[[:space:]]*{' "$PRODUCTS_FILE" || true)"

if [[ "$TOTAL" -eq 0 ]]; then
  echo "No product objects found in $PRODUCTS_FILE" >&2
  exit 1
fi

echo "Loading $TOTAL products into $ENDPOINT"

INDEX=0
while IFS= read -r PRODUCT_JSON; do
  INDEX=$((INDEX + 1))

  RESPONSE="$(
    curl --fail --silent --show-error \
      --request POST \
      --header "Content-Type: application/json" \
      --data "$PRODUCT_JSON" \
      "$ENDPOINT"
  )"

  PRODUCT_ID="$(printf '%s\n' "$RESPONSE" | sed -n 's/.*"id":[[:space:]]*\([0-9][0-9]*\).*/\1/p')"
  PRODUCT_NAME="$(printf '%s\n' "$PRODUCT_JSON" | sed -n 's/.*"name":[[:space:]]*"\([^"]*\)".*/\1/p')"

  printf "%03d/%s saved product id=%s name=%s\n" "$INDEX" "$TOTAL" "$PRODUCT_ID" "$PRODUCT_NAME"
done < <(
  grep '^[[:space:]]*{' "$PRODUCTS_FILE" \
    | sed 's/^[[:space:]]*//' \
    | sed 's/,[[:space:]]*$//'
)

echo "Loaded $TOTAL products into $ENDPOINT"
