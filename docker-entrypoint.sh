#!/bin/sh

# Build JDBC URL from individual database properties
if [ -n "$DB_HOST" ] && [ -n "$DB_PORT" ] && [ -n "$DB_NAME" ]; then
  export SPRING_DATASOURCE_URL="jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}"
  echo "Database URL configured: jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}"
fi

# Execute the main command
exec "$@"
