#!/bin/bash

echo "========================================"
echo "Build de production - MiabeFinance"
echo "========================================"
echo ""

echo "Nettoyage des anciens builds..."
./mvnw clean

echo ""
echo "Build de l'application avec le profil production..."
./mvnw package -Pprod -DskipTests

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo "Build réussi !"
    echo "Le fichier JAR est dans : target/"
    echo "========================================"
else
    echo ""
    echo "========================================"
    echo "ERREUR lors du build !"
    echo "========================================"
    exit 1
fi
