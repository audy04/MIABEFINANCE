#!/bin/sh

echo "=== Database Configuration Debug ==="
echo "DATABASE_URL: $DATABASE_URL"
echo "SPRING_DATASOURCE_USERNAME: $SPRING_DATASOURCE_USERNAME"

# Convert postgres:// to jdbc:postgresql:// and add SSL
if [ -n "$DATABASE_URL" ]; then
  # Use shell parameter expansion to replace postgres:// with jdbc:postgresql://
  JDBC_URL="jdbc:postgresql://${DATABASE_URL#postgres://}"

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
