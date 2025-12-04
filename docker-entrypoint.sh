#!/bin/sh

echo "=== Database Configuration Debug ==="
echo "DATABASE_URL: $DATABASE_URL"
echo "SPRING_DATASOURCE_USERNAME: $SPRING_DATASOURCE_USERNAME"

# Convert postgres:// or postgresql:// to jdbc:postgresql:// and add SSL
if [ -n "$DATABASE_URL" ]; then
  # Remove both postgres:// and postgresql:// prefixes
  CLEANED_URL="${DATABASE_URL#postgres://}"
  CLEANED_URL="${CLEANED_URL#postgresql://}"

  # Remove credentials (username:password@) from the URL
  # Extract everything after the @ symbol
  HOST_AND_DB="${CLEANED_URL#*@}"

  # If hostname doesn't contain a dot (short hostname), add the Render suffix
  # This handles cross-region database connections
  case "$HOST_AND_DB" in
    *.*:*/*|*.*/*)
      # Already has full hostname with domain
      echo "Using full hostname from DATABASE_URL"
      ;;
    *)
      # Short hostname - need to add region suffix
      # Extract just the hostname part before any /
      DB_HOST="${HOST_AND_DB%%/*}"
      DB_NAME="${HOST_AND_DB#*/}"

      # Add the frankfurt-postgres.render.com suffix
      HOST_AND_DB="${DB_HOST}.frankfurt-postgres.render.com/${DB_NAME}"
      echo "Converted short hostname to full: $HOST_AND_DB"
      ;;
  esac

  # Ensure port is present - add :5432 if missing
  case "$HOST_AND_DB" in
    *:*/*)
      # Already has port
      ;;
    */*)
      # Missing port, add it before the /
      HOST_AND_DB="${HOST_AND_DB%%/*}:5432/${HOST_AND_DB#*/}"
      ;;
  esac

  echo "HOST_AND_DB after port check: $HOST_AND_DB"

  # Build JDBC URL without credentials (they're provided via separate env vars)
  JDBC_URL="jdbc:postgresql://${HOST_AND_DB}"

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
