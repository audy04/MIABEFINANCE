#!/bin/sh

# Convert DATABASE_URL from postgres:// to jdbc:postgresql://
if [ -n "$DATABASE_URL" ]; then
  export SPRING_DATASOURCE_URL=$(echo $DATABASE_URL | sed 's/^postgres:\/\//jdbc:postgresql:\/\//')
fi

# Execute the main command
exec "$@"
