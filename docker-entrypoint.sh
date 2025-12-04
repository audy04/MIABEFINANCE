#!/bin/sh

echo "=== Database Configuration Debug ==="
echo "DATABASE_URL: $DATABASE_URL"
echo "SPRING_DATASOURCE_USERNAME: $SPRING_DATASOURCE_USERNAME"

# Convert postgres:// or postgresql:// to jdbc:postgresql:// and add SSL
if [ -n "$DATABASE_URL" ]; then
  # Remove both postgres:// and postgresql:// prefixes
  CLEANED_URL="${DATABASE_URL#postgres://}"
  CLEANED_URL="${CLEANED_URL#postgresql://}"

  # Build JDBC URL
  JDBC_URL="jdbc:postgresql://${CLEANED_URL}"

  # Add SSL parameter
  case "$JDBC_URL" in
    *\?*)
      export SPRING_DATASOURCE_URL="${JDBC_URL}&sslmode=require"
      ;;
    *)
      export SPRING_DATASOURCE_URL="${JDBC_URL}?sslmode=require"
      ;;
  esac

  echo "SPRING_DATASOURCE_URL: $SPRING_DATASOURCE_URL"
else
  echo "ERROR: DATABASE_URL is not set!"
fi

echo "=== End Database Configuration ==="
echo ""

# Execute the main command
exec "$@"
