#!/usr/bin/env node

/**
 * Script Keep-Alive pour maintenir l'application Render active
 *
 * Ce script fait une requête HTTP toutes les 10 minutes pour éviter
 * que le service gratuit de Render ne se mette en veille après 15 minutes
 * d'inactivité.
 *
 * Usage: node keep-alive.js
 */

const https = require('https');

const APP_URL = 'https://miabefinance.onrender.com';
const PING_INTERVAL = 10 * 60 * 1000; // 10 minutes en millisecondes

let pingCount = 0;
let successCount = 0;
let errorCount = 0;

function formatDate() {
  return new Date().toISOString().replace('T', ' ').substring(0, 19);
}

function pingApplication() {
  pingCount++;
  console.log(`\n[${formatDate()}] Ping #${pingCount} - Envoi de la requête...`);

  https
    .get(`${APP_URL}/management/health`, res => {
      let data = '';

      res.on('data', chunk => {
        data += chunk;
      });

      res.on('end', () => {
        successCount++;
        console.log(`✓ Succès (${res.statusCode}) - L'application est active`);
        console.log(`  Stats: ${successCount} réussites, ${errorCount} échecs sur ${pingCount} tentatives`);
      });
    })
    .on('error', err => {
      errorCount++;
      console.error(`✗ Erreur: ${err.message}`);
      console.log(`  Stats: ${successCount} réussites, ${errorCount} échecs sur ${pingCount} tentatives`);
    });
}

console.log('========================================');
console.log('  Script Keep-Alive pour Miabefinance');
console.log('========================================');
console.log(`URL cible: ${APP_URL}`);
console.log(`Intervalle: ${PING_INTERVAL / 1000 / 60} minutes`);
console.log(`Démarré à: ${formatDate()}`);
console.log('========================================\n');
console.log('Appuyez sur Ctrl+C pour arrêter\n');

// Premier ping immédiat
pingApplication();

// Puis répéter toutes les 10 minutes
setInterval(pingApplication, PING_INTERVAL);

// Gestion propre de l'arrêt
process.on('SIGINT', () => {
  console.log('\n\n========================================');
  console.log('  Arrêt du script Keep-Alive');
  console.log('========================================');
  console.log(`Durée d'exécution: ${Math.floor((pingCount * PING_INTERVAL) / 1000 / 60)} minutes`);
  console.log(`Total de pings: ${pingCount}`);
  console.log(`Réussites: ${successCount}`);
  console.log(`Échecs: ${errorCount}`);
  console.log(`Taux de succès: ${pingCount > 0 ? Math.round((successCount / pingCount) * 100) : 0}%`);
  console.log('========================================\n');
  process.exit(0);
});
