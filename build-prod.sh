#!/bin/bash

# Script de build de production pour MIABEFINANCE
# Usage: ./build-prod.sh [docker|jar]

set -e

echo "========================================="
echo "  MIABEFINANCE - Build de Production"
echo "========================================="
echo ""

BUILD_TYPE=${1:-jar}

# Couleurs pour les messages
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Fonction pour afficher les messages
info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Vérifier les prérequis
check_prerequisites() {
    info "Vérification des prérequis..."

    # Vérifier Java
    if ! command -v java &> /dev/null; then
        error "Java n'est pas installé. Installez Java 17 ou supérieur."
        exit 1
    fi

    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -lt 17 ]; then
        error "Java 17 ou supérieur est requis. Version actuelle: $JAVA_VERSION"
        exit 1
    fi
    info "Java version: $(java -version 2>&1 | head -n 1)"

    # Vérifier Node.js
    if ! command -v node &> /dev/null; then
        error "Node.js n'est pas installé. Installez Node.js 22.15.0 ou supérieur."
        exit 1
    fi
    info "Node version: $(node --version)"

    # Vérifier npm
    if ! command -v npm &> /dev/null; then
        error "npm n'est pas installé."
        exit 1
    fi
    info "npm version: $(npm --version)"

    # Vérifier Maven
    if ! command -v ./mvnw &> /dev/null; then
        error "Maven wrapper (mvnw) non trouvé."
        exit 1
    fi

    # Vérifier Docker si build docker
    if [ "$BUILD_TYPE" == "docker" ]; then
        if ! command -v docker &> /dev/null; then
            error "Docker n'est pas installé."
            exit 1
        fi
        info "Docker version: $(docker --version)"
    fi
}

# Nettoyer les builds précédents
clean_previous_builds() {
    info "Nettoyage des builds précédents..."
    npm run cleanup
    info "Nettoyage terminé ✓"
}

# Installer les dépendances
install_dependencies() {
    info "Installation des dépendances Node.js..."
    npm install
    info "Dépendances installées ✓"
}

# Build du frontend
build_frontend() {
    info "Build du frontend en mode production..."
    npm run build
    info "Frontend buildé ✓"
}

# Build du backend avec Maven
build_backend() {
    info "Build du backend avec Maven (profil prod)..."
    ./mvnw -Pprod clean verify -DskipTests
    info "Backend buildé ✓"
}

# Build de l'image Docker
build_docker_image() {
    info "Création de l'image Docker..."
    npm run java:docker:prod
    info "Image Docker créée ✓"
}

# Afficher les instructions post-build
show_instructions() {
    echo ""
    echo "========================================="
    echo "  Build terminé avec succès ! ✓"
    echo "========================================="
    echo ""

    if [ "$BUILD_TYPE" == "jar" ]; then
        info "Le fichier JAR est disponible dans: target/miabefinance-0.0.1-SNAPSHOT.jar"
        echo ""
        echo "Pour démarrer l'application:"
        echo "  java -jar target/miabefinance-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod"
        echo ""
        echo "Avec variables d'environnement:"
        echo "  SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/miabefinance \\"
        echo "  SPRING_DATASOURCE_USERNAME=miabefinance \\"
        echo "  SPRING_DATASOURCE_PASSWORD=votre_mot_de_passe \\"
        echo "  java -jar target/miabefinance-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod"
    else
        info "L'image Docker a été créée: miabefinance:latest"
        echo ""
        echo "Pour démarrer avec Docker Compose:"
        echo "  1. Copiez .env.prod.example vers .env.prod"
        echo "  2. Modifiez .env.prod avec vos configurations"
        echo "  3. Lancez: docker-compose --env-file .env.prod -f docker-compose.prod.yml up -d"
    fi

    echo ""
    warning "N'oubliez pas de:"
    echo "  - Configurer PostgreSQL"
    echo "  - Configurer Elasticsearch"
    echo "  - Définir les variables d'environnement de production"
    echo "  - Changer les clés FedaPay en mode live"
    echo "  - Générer une nouvelle clé JWT sécurisée"
    echo ""
    echo "Consultez DEPLOYMENT.md pour plus de détails."
}

# Main
main() {
    info "Type de build: $BUILD_TYPE"
    echo ""

    check_prerequisites
    clean_previous_builds
    install_dependencies
    build_frontend
    build_backend

    if [ "$BUILD_TYPE" == "docker" ]; then
        build_docker_image
    fi

    show_instructions
}

# Exécution
main
