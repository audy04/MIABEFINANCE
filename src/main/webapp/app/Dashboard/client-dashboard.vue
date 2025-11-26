<template>
  <div class="client-dashboard">
    <SidebarClient />
    <div class="main-content">
      <!-- Header du dashboard -->
      <header class="dashboard-header">
        <div class="header-content">
          <div class="welcome-section">
            <div class="welcome-badge">
              <i class="fas fa-calendar-check"></i>
              <span>{{ getCurrentGreeting() }}</span>
            </div>
            <h1>
              <span class="highlight">{{ dashboardData.prenoms }} {{ dashboardData.nom }}</span> !
            </h1>
            <p class="subtitle">Votre tableau de bord financier en temps réel</p>
          </div>
          <div v-if="dashboardData.solde !== undefined" class="account-info">
            <div class="account-card">
              <div class="account-icon">
                <i class="fas fa-wallet"></i>
              </div>
              <div class="account-details">
                <span class="account-label">Solde actuel</span>
                <h3>{{ formatCurrency(dashboardData.solde || 0) }}</h3>
              </div>
            </div>
            <div class="account-card">
              <div class="account-icon">
                <i class="fas fa-envelope"></i>
              </div>
              <div class="account-details">
                <span class="account-label">Email</span>
                <p>{{ dashboardData.email }}</p>
              </div>
            </div>
          </div>
        </div>
      </header>

      <!-- Indicateur de chargement -->
      <div v-if="loading" class="loading-container">
        <div class="loading-spinner">
          <div class="spinner-circle"></div>
        </div>
        <p>Chargement de vos données...</p>
      </div>

      <!-- Message d'erreur si pas de données -->
      <div v-else-if="!dashboardData.clientId" class="alert-container">
        <div class="alert-card warning">
          <div class="alert-icon">
            <i class="fas fa-exclamation-triangle"></i>
          </div>
          <div class="alert-content">
            <h4>Aucune donnée de compte disponible</h4>
            <p>Veuillez contacter votre agent pour plus d'informations.</p>
          </div>
          <button class="alert-action">
            <i class="fas fa-phone"></i>
            Contacter
          </button>
        </div>
      </div>

      <!-- Contenu principal du dashboard -->
      <div v-else class="dashboard-content">
        <!-- Cartes de statistiques -->
        <div class="stats-summary">
          <!-- Carte Tontines inscrites -->
          <div class="stat-card tontines-card clickable" @click="scrollToMesTontines">
            <div class="stat-background">
              <div class="stat-wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-icon">
                <i class="fas fa-users"></i>
              </div>
              <div class="stat-info">
                <h3>Mes Tontines</h3>
                <p class="stat-value">{{ dashboardData.nombreTontinesInscrit || 0 }}</p>
                <span class="stat-detail">Tontines actives</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-chevron-right"></i>
            </div>
          </div>

          <!-- Carte Tontines disponibles -->
          <div class="stat-card available-card clickable" @click="scrollToTontinesDisponibles">
            <div class="stat-background">
              <div class="stat-wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-icon">
                <i class="fas fa-search-plus"></i>
              </div>
              <div class="stat-info">
                <h3>Tontines disponibles</h3>
                <p class="stat-value">{{ dashboardData.tontinesDisponibles?.length || 0 }}</p>
                <span class="stat-detail">Nouvelles opportunités</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-plus-circle"></i>
            </div>
          </div>

          <!-- Carte Demandes en attente -->
          <div class="stat-card pending-card clickable" @click="scrollToTontinesDisponibles">
            <div class="stat-background">
              <div class="stat-wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-icon">
                <i class="fas fa-clock"></i>
              </div>
              <div class="stat-info">
                <h3>En attente</h3>
                <p class="stat-value">{{ dashboardData.nombreDemandesEnAttente || 0 }}</p>
                <span class="stat-detail">Demandes en cours</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-hourglass-half"></i>
            </div>
          </div>

          <!-- Carte Prêts -->
          <div class="stat-card loans-card clickable" @click="scrollToMesPrets">
            <div class="stat-background">
              <div class="stat-wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-icon">
                <i class="fas fa-hand-holding-usd"></i>
              </div>
              <div class="stat-info">
                <h3>Mes Prêts</h3>
                <p class="stat-value">{{ dashboardData.mesPrets?.length || 0 }}</p>
                <span class="stat-detail">{{ dashboardData.nombrePretsEnAttente || 0 }} en attente</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-file-invoice-dollar"></i>
            </div>
          </div>

          <!-- Carte Statut -->
          <div class="stat-card status-card">
            <div class="stat-background">
              <div class="stat-wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-icon">
                <i class="fas fa-check-circle"></i>
              </div>
              <div class="stat-info">
                <h3>Statut du compte</h3>
                <p class="stat-value">Actif</p>
                <span class="stat-detail">Compte en règle</span>
              </div>
            </div>
            <div class="status-indicator active"></div>
          </div>
        </div>

        <!-- Graphiques de visualisation -->
        <div class="charts-container">
          <!-- Graphe circulaire -->
          <div class="section-container chart-section" ref="mesTontinesSection">
            <div class="section-header">
              <div class="section-title">
                <i class="fas fa-chart-pie"></i>
                <h3>Répartition de mes activités</h3>
              </div>
            </div>
            <div class="chart-wrapper">
              <canvas ref="pieChart"></canvas>
            </div>
            <div class="chart-legend">
              <div class="legend-item">
                <span class="legend-color tontines"></span>
                <span>Tontines actives: {{ dashboardData.mesTontines?.length || 0 }}</span>
              </div>
              <div class="legend-item">
                <span class="legend-color prets"></span>
                <span>Prêts en cours: {{ dashboardData.mesPrets?.length || 0 }}</span>
              </div>
              <div class="legend-item">
                <span class="legend-color demandes"></span>
                <span>Demandes en attente: {{ dashboardData.nombreDemandesEnAttente || 0 }}</span>
              </div>
            </div>
          </div>

          <!-- Histogramme -->
          <div class="section-container chart-section" ref="mesPretSection">
            <div class="section-header">
              <div class="section-title">
                <i class="fas fa-chart-bar"></i>
                <h3>Analyse financière</h3>
              </div>
              <button class="btn-primary" @click="navigateTo('/pret/new')">
                <i class="fas fa-plus"></i>
                Nouvelle demande
              </button>
            </div>
            <div class="chart-wrapper">
              <canvas ref="barChart"></canvas>
            </div>
            <div class="chart-info">
              <div class="info-card">
                <i class="fas fa-coins"></i>
                <div>
                  <span class="info-label">Total cotisations</span>
                  <span class="info-value">{{ formatCurrency(calculateTotalCotisations()) }}</span>
                </div>
              </div>
              <div class="info-card">
                <i class="fas fa-hand-holding-usd"></i>
                <div>
                  <span class="info-label">Total prêts</span>
                  <span class="info-value">{{ formatCurrency(calculateTotalPrets()) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import Swal from 'sweetalert2';
import SidebarClient from '../Sidebar/sidebar-client.vue';
import { Chart, registerables } from 'chart.js';

// Enregistrer tous les composants de Chart.js
Chart.register(...registerables);

export default {
  name: 'ClientDashboard',
  components: {
    SidebarClient,
  },

  data() {
    return {
      loading: true,
      dashboardData: {},
      demandeEnCours: false,
      pieChartInstance: null,
      barChartInstance: null,
    };
  },
  async mounted() {
    await this.loadDashboardData();
  },
  beforeUnmount() {
    // Nettoyer les instances de graphiques
    if (this.pieChartInstance) {
      this.pieChartInstance.destroy();
    }
    if (this.barChartInstance) {
      this.barChartInstance.destroy();
    }
  },
  methods: {
    async loadDashboardData() {
      try {
        const response = await axios.get('/api/client/dashboard');
        this.dashboardData = response.data || {};
      } catch (error) {
        console.error('Erreur chargement dashboard:', error);
        Swal.fire({
          icon: 'error',
          title: 'Erreur',
          text: 'Erreur lors du chargement des données du dashboard',
          confirmButtonColor: '#FF6B35',
        });
      } finally {
        this.loading = false;

        // Créer les graphiques après que loading soit false et le DOM mis à jour
        await this.$nextTick();
        setTimeout(() => {
          this.createPieChart();
          this.createBarChart();
        }, 100);
      }
    },
    createPieChart() {
      console.log('Création du graphique circulaire...');

      if (this.pieChartInstance) {
        this.pieChartInstance.destroy();
      }

      const canvas = this.$refs.pieChart;
      if (!canvas) {
        console.error('❌ Canvas pieChart non trouvé dans le DOM');
        return;
      }

      console.log('✅ Canvas pieChart trouvé');

      // Obtenir le contexte 2D du canvas
      const ctx = canvas.getContext('2d');
      if (!ctx) {
        console.error("❌ Impossible d'obtenir le contexte 2D du canvas");
        return;
      }

      const tontines = this.dashboardData.mesTontines?.length || 0;
      const prets = this.dashboardData.mesPrets?.length || 0;
      const demandes = this.dashboardData.nombreDemandesEnAttente || 0;

      console.log('Données:', { tontines, prets, demandes });

      // Si toutes les valeurs sont à 0, mettre une valeur par défaut pour afficher le graphique
      const hasData = tontines > 0 || prets > 0 || demandes > 0;
      const data = hasData ? [tontines, prets, demandes] : [1, 1, 1];

      console.log('Données du graphique:', data);

      this.pieChartInstance = new Chart(ctx, {
        type: 'doughnut',
        data: {
          labels: ['Tontines actives', 'Prêts en cours', 'Demandes en attente'],
          datasets: [
            {
              data: data,
              backgroundColor: ['#0ea5e9', '#8b5cf6', '#f59e0b'],
              borderColor: ['#ffffff', '#ffffff', '#ffffff'],
              borderWidth: 3,
            },
          ],
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              display: false,
            },
            tooltip: {
              enabled: hasData,
              backgroundColor: 'rgba(0, 0, 0, 0.8)',
              padding: 12,
              titleFont: {
                size: 14,
                weight: 'bold',
              },
              bodyFont: {
                size: 13,
              },
              callbacks: {
                label: function (context) {
                  const label = context.label || '';
                  const value = hasData ? context.parsed : 0;
                  const total = context.dataset.data.reduce((a, b) => a + b, 0);
                  const percentage = total > 0 ? ((context.parsed / total) * 100).toFixed(1) : 0;
                  return `${label}: ${value} (${percentage}%)`;
                },
              },
            },
          },
          cutout: '65%',
        },
      });

      console.log('✅ Graphique circulaire créé avec succès');
    },
    createBarChart() {
      console.log("Création de l'histogramme...");

      if (this.barChartInstance) {
        this.barChartInstance.destroy();
      }

      const canvas = this.$refs.barChart;
      if (!canvas) {
        console.error('❌ Canvas barChart non trouvé dans le DOM');
        return;
      }

      console.log('✅ Canvas barChart trouvé');

      // Obtenir le contexte 2D du canvas
      const ctx = canvas.getContext('2d');
      if (!ctx) {
        console.error("❌ Impossible d'obtenir le contexte 2D du canvas");
        return;
      }

      const totalCotisations = this.calculateTotalCotisations();
      const totalPrets = this.calculateTotalPrets();
      const solde = this.dashboardData.solde || 0;

      console.log('Données financières:', { totalCotisations, totalPrets, solde });

      // Si toutes les valeurs sont à 0, mettre des valeurs par défaut pour voir les couleurs
      const hasData = totalCotisations > 0 || totalPrets > 0 || solde > 0;
      const cotisationsData = hasData ? totalCotisations : 100000;
      const pretsData = hasData ? totalPrets : 50000;
      const soldeData = hasData ? solde : 75000;

      console.log("Données de l'histogramme:", [cotisationsData, pretsData, soldeData]);

      this.barChartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
          labels: ['Cotisations', 'Prêts', 'Solde actuel'],
          datasets: [
            {
              label: 'Montant (FCFA)',
              data: [cotisationsData, pretsData, soldeData],
              backgroundColor: ['#0ea5e9', '#8b5cf6', '#10b981'],
              borderColor: ['#0284c7', '#7c3aed', '#059669'],
              borderWidth: 2,
              borderRadius: 10,
              barThickness: 60,
            },
          ],
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              display: false,
            },
            tooltip: {
              enabled: hasData,
              backgroundColor: 'rgba(0, 0, 0, 0.8)',
              padding: 12,
              titleFont: {
                size: 14,
                weight: 'bold',
              },
              bodyFont: {
                size: 13,
              },
              callbacks: {
                label: function (context) {
                  const value = hasData ? context.parsed.y : 0;
                  return `Montant: ${new Intl.NumberFormat('fr-FR', {
                    style: 'currency',
                    currency: 'XOF',
                    maximumFractionDigits: 0,
                  })
                    .format(value)
                    .replace('XOF', 'FCFA')}`;
                },
              },
            },
          },
          scales: {
            y: {
              beginAtZero: true,
              grid: {
                color: 'rgba(0, 0, 0, 0.05)',
                drawBorder: false,
              },
              ticks: {
                color: '#6b7280',
                font: {
                  size: 12,
                },
                callback: function (value) {
                  if (value === 0) return '0';
                  return (
                    new Intl.NumberFormat('fr-FR', {
                      notation: 'compact',
                      compactDisplay: 'short',
                    }).format(value) + ' FCFA'
                  );
                },
              },
            },
            x: {
              grid: {
                display: false,
                drawBorder: false,
              },
              ticks: {
                color: '#6b7280',
                font: {
                  size: 12,
                  weight: '500',
                },
              },
            },
          },
        },
      });

      console.log('✅ Histogramme créé avec succès');
    },
    calculateTotalCotisations() {
      if (!this.dashboardData.mesTontines) return 0;
      return this.dashboardData.mesTontines.reduce((total, tontine) => {
        return total + (tontine.montantCotisation || 0);
      }, 0);
    },
    calculateTotalPrets() {
      if (!this.dashboardData.mesPrets) return 0;
      return this.dashboardData.mesPrets.reduce((total, pret) => {
        return total + (pret.montant || 0);
      }, 0);
    },
    async demanderAdhesion(tontine) {
      const result = await Swal.fire({
        title: 'Confirmer la demande',
        html: `
          <div class="swal-custom">
            <i class="fas fa-user-plus swal-icon"></i>
            <p>Voulez-vous envoyer une demande d'adhésion pour la tontine <strong>"${tontine.nom}"</strong> ?</p>
          </div>
        `,
        icon: 'question',
        showCancelButton: true,
        confirmButtonColor: '#FF6B35',
        cancelButtonColor: '#6c757d',
        confirmButtonText: 'Envoyer la demande',
        cancelButtonText: 'Annuler',
        customClass: {
          popup: 'swal-popup-custom',
        },
      });

      if (result.isConfirmed) {
        this.demandeEnCours = true;
        try {
          await axios.post(`/api/client/${this.dashboardData.clientId}/tontines/${tontine.id}/demande-adhesion`);

          await Swal.fire({
            icon: 'success',
            title: 'Demande envoyée',
            text: "Votre demande d'adhésion a été envoyée avec succès. Elle sera traitée par un agent.",
            confirmButtonColor: '#FF6B35',
          });

          // Recharger les données
          await this.loadDashboardData();
        } catch (error) {
          console.error('Erreur demande adhésion:', error);
          const message = error.response?.data?.message || "Erreur lors de l'envoi de la demande";
          await Swal.fire({
            icon: 'error',
            title: 'Erreur',
            text: message,
            confirmButtonColor: '#FF6B35',
          });
        } finally {
          this.demandeEnCours = false;
        }
      }
    },
    formatCurrency(value) {
      if (!value) return '0 FCFA';
      return new Intl.NumberFormat('fr-FR', {
        style: 'currency',
        currency: 'XOF',
        maximumFractionDigits: 0,
      })
        .format(value)
        .replace('XOF', 'FCFA');
    },
    formatDate(dateString) {
      if (!dateString) return '-';
      const options = { day: 'numeric', month: 'long', year: 'numeric' };
      return new Date(dateString).toLocaleDateString('fr-FR', options);
    },
    formatFrequence(frequence) {
      const mapping = {
        QUOTIDIEN: 'Quotidien',
        HEBDOMADAIRE: 'Hebdomadaire',
        MENSUEL: 'Mensuel',
        TRIMESTRIEL: 'Trimestriel',
        ANNUEL: 'Annuel',
      };
      return mapping[frequence] || frequence;
    },
    formatStatut(statut) {
      const mapping = {
        EN_ATTENTE: 'En attente',
        APPROUVEE: 'Approuvée',
        REJETEE: 'Rejetée',
      };
      return mapping[statut] || statut;
    },
    getStatutVariant(statut) {
      const variants = {
        EN_ATTENTE: 'warning',
        APPROUVEE: 'success',
        REJETEE: 'danger',
      };
      return variants[statut] || 'secondary';
    },
    getStatutClass(statut) {
      return `statut-${statut.toLowerCase()}`;
    },
    getStatutIcon(statut) {
      const icons = {
        EN_ATTENTE: 'fas fa-clock',
        APPROUVEE: 'fas fa-check-circle',
        REJETEE: 'fas fa-times-circle',
      };
      return icons[statut] || 'fas fa-question-circle';
    },
    formatPretStatut(statut) {
      const mapping = {
        EN_ATTENTE: 'En attente',
        APPROUVE: 'Approuvé',
        REJETE: 'Rejeté',
        REMBOURSE: 'Remboursé',
      };
      return mapping[statut] || statut;
    },
    getPretStatutVariant(statut) {
      const variants = {
        EN_ATTENTE: 'warning',
        APPROUVE: 'success',
        REJETE: 'danger',
        REMBOURSE: 'info',
      };
      return variants[statut] || 'secondary';
    },
    getPretStatutClass(statut) {
      return `pret-statut-${statut.toLowerCase()}`;
    },
    getPretStatutIcon(statut) {
      const icons = {
        EN_ATTENTE: 'fas fa-clock',
        APPROUVE: 'fas fa-check-circle',
        REJETE: 'fas fa-times-circle',
        REMBOURSE: 'fas fa-flag-checkered',
      };
      return icons[statut] || 'fas fa-question-circle';
    },
    scrollToMesPrets() {
      const element = this.$refs.mesPretSection;
      if (element) {
        element.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    },
    scrollToTontinesDisponibles() {
      const element = this.$refs.tontinesDisponiblesSection;
      if (element) {
        element.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    },
    scrollToMesTontines() {
      const element = this.$refs.mesTontinesSection;
      if (element) {
        element.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    },
    navigateTo(route) {
      this.$router.push(route);
    },
    getCurrentGreeting() {
      const hour = new Date().getHours();
      if (hour < 12) return 'Bonne matinée';
      if (hour < 18) return 'Bon après-midi';
      return 'Bonsoir';
    },
  },
};
</script>

<style scoped>
/* Variables de couleurs */
:root {
  --primary-blue: #1e40af;
  --secondary-blue: #3b82f6;
  --light-blue: #dbeafe;
  --primary-orange: #ff6b35;
  --secondary-orange: #ff8c42;
  --light-orange: #ffe4d6;
  --dark-gray: #1f2937;
  --medium-gray: #6b7280;
  --light-gray: #f3f4f6;
  --white: #ffffff;
  --success: #10b981;
  --warning: #f59e0b;
  --danger: #ef4444;
  --info: #3b82f6;
}

/* Structure principale */
.client-dashboard {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, var(--light-blue) 0%, #f0f9ff 50%, var(--light-gray) 100%);
  font-family: 'Inter', 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.main-content {
  flex-grow: 1;
  margin-left: 280px;
  padding: 2rem;
  background: transparent;
}

/* Header du dashboard */
.dashboard-header {
  margin-bottom: 2rem;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 2rem;
}

.welcome-section {
  flex: 1;
  min-width: 300px;
}

.welcome-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: var(--white);
  padding: 0.5rem 1rem;
  border-radius: 50px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  margin-bottom: 1rem;
  font-size: 0.9rem;
  color: var(--primary-blue);
  font-weight: 500;
}

.welcome-badge i {
  color: var(--primary-orange);
}

.welcome-section h1 {
  color: var(--dark-gray);
  font-weight: 700;
  margin-bottom: 0.5rem;
  font-size: 2.2rem;
  line-height: 1.2;
}

.welcome-section .highlight {
  color: var(--primary-orange);
  background: linear-gradient(135deg, var(--primary-orange), var(--secondary-orange));
  -webkit-background-clip: text;
  -webkit-text-fill-color: var(--primary-orange);
}

.welcome-section .subtitle {
  color: var(--medium-gray);
  font-size: 1.1rem;
  margin: 0;
}

.account-info {
  display: flex;
  gap: 1.5rem;
  flex-wrap: wrap;
}

.account-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  background: var(--white);
  padding: 1.5rem;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  min-width: 250px;
  transition: transform 0.3s ease;
}

.account-card:hover {
  transform: translateY(-5px);
}

.account-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--primary-blue), var(--secondary-blue));
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--white);
  font-size: 1.2rem;
}

.account-details {
  flex: 1;
}

.account-label {
  color: var(--medium-gray);
  font-size: 0.9rem;
  display: block;
  margin-bottom: 0.3rem;
}

.account-details h3 {
  color: var(--dark-gray);
  font-size: 1.5rem;
  margin: 0;
  font-weight: 700;
}

.account-details p {
  color: var(--primary-blue);
  font-weight: 600;
  margin: 0;
  font-size: 1rem;
}

/* Indicateur de chargement */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
  text-align: center;
}

.loading-spinner {
  margin-bottom: 1.5rem;
}

.spinner-circle {
  width: 60px;
  height: 60px;
  border: 4px solid var(--light-blue);
  border-top: 4px solid var(--primary-orange);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.loading-container p {
  color: var(--medium-gray);
  font-size: 1.1rem;
}

/* Alertes */
.alert-container {
  margin-bottom: 2rem;
}

.alert-card {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  background: var(--white);
  padding: 1.5rem;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border-left: 4px solid var(--warning);
}

.alert-card.warning {
  border-left-color: var(--warning);
}

.alert-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  background: var(--light-orange);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--warning);
  font-size: 1.2rem;
}

.alert-content {
  flex: 1;
}

.alert-content h4 {
  color: var(--dark-gray);
  margin: 0 0 0.5rem 0;
  font-size: 1.2rem;
}

.alert-content p {
  color: var(--medium-gray);
  margin: 0;
}

.alert-action {
  background: var(--primary-orange);
  color: var(--white);
  border: none;
  padding: 0.7rem 1.5rem;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.alert-action:hover {
  background: var(--secondary-orange);
  transform: translateY(-2px);
}

/* Cartes de statistiques */
.stats-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  position: relative;
  border-radius: 20px;
  padding: 1.5rem;
  color: var(--white);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  transition: all 0.4s ease;
  overflow: hidden;
  cursor: pointer;
  min-height: 140px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
}

.stat-card.clickable:hover .stat-badge {
  transform: translateX(5px);
}

.stat-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1;
}

.stat-wave {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 50%;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.1));
  border-radius: 0 0 20px 20px;
}

.stat-content {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  gap: 1rem;
  flex: 1;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
}

.stat-info h3 {
  font-size: 1rem;
  margin: 0 0 0.5rem 0;
  font-weight: 500;
  opacity: 0.9;
}

.stat-value {
  font-size: 2rem;
  font-weight: 700;
  margin: 0;
  line-height: 1;
}

.stat-detail {
  font-size: 0.85rem;
  opacity: 0.8;
  display: block;
  margin-top: 0.3rem;
}

.stat-badge {
  position: relative;
  z-index: 2;
  font-size: 1.5rem;
  opacity: 0.7;
  transition: transform 0.3s ease;
}

.status-indicator {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: rgba(255, 255, 255, 0.2);
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.9rem;
  font-weight: 500;
}

.status-indicator.active {
  background: rgba(16, 185, 129, 0.3);
}

/* Couleurs des cartes de statistiques */
.tontines-card {
  background: linear-gradient(135deg, #0ea5e9, #0284c7);
}

.available-card {
  background: linear-gradient(135deg, var(--success), #10155f);
}

.pending-card {
  background: linear-gradient(135deg, var(--warning), #d97706);
}

.loans-card {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
}

.status-card {
  background: linear-gradient(135deg, #10b981, #059669);
}

/* Sections */
.section-container {
  background: rgb(236, 236, 250);
  border-radius: 20px;
  padding: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin-bottom: 2rem;
  transition: transform 0.3s ease;
}

.section-container:hover {
  transform: translateY(-5px);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.section-title i {
  font-size: 1.5rem;
  color: var(--primary-orange);
}

.section-title h3 {
  color: var(--dark-gray);
  margin: 0;
  font-size: 1.4rem;
  font-weight: 600;
}

.section-badge {
  background: var(--light-blue);
  color: var(--primary-blue);
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-weight: 600;
  font-size: 0.9rem;
}

/* Grilles */
.demandes-grid,
.tontines-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 1.5rem;
}

/* Cartes de demande */
.demande-card {
  border-radius: 16px;
  padding: 1.5rem;
  background: var(--white);
  border: 1px solid #d3dff8;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.demande-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.demande-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: var(--primary-blue);
}

.demande-card.statut-approvee::before {
  background: var(--success);
}

.demande-card.statut-rejetee::before {
  background: var(--danger);
}

.demande-card.pret-item::before {
  background: var(--primary-orange);
}

.demande-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.demande-title {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  flex: 1;
}

.demande-title i {
  color: var(--primary-blue);
  font-size: 1.2rem;
}

.demande-title h4 {
  margin: 0;
  color: var(--dark-gray);
  font-size: 1.1rem;
  font-weight: 600;
}

.demande-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.demande-badge.warning {
  background: #fef3c7;
  color: #d97706;
}

.demande-badge.success {
  background: #d1fae5;
  color: #059669;
}

.demande-badge.danger {
  background: #fee2e2;
  color: #dc2626;
}

.demande-badge.info {
  background: #dbeafe;
  color: var(--primary-blue);
}

.demande-body {
  margin-bottom: 1rem;
}

.demande-info {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 0.8rem;
}

.info-item i {
  color: var(--medium-gray);
  font-size: 0.9rem;
  margin-top: 0.2rem;
  min-width: 16px;
}

.info-item span {
  color: var(--medium-gray);
  font-size: 0.9rem;
  line-height: 1.4;
}

.info-item.full-width {
  width: 100%;
}

.justificatif-box {
  background: #fef3c7;
  border-left: 4px solid var(--warning);
  padding: 1rem;
  margin-top: 1rem;
  border-radius: 8px;
}

.justificatif-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #92400e;
  font-size: 0.9rem;
  margin-bottom: 0.5rem;
}

.justificatif-text {
  color: #92400e;
  margin: 0;
  font-size: 0.9rem;
  line-height: 1.5;
}

.approval-message {
  display: flex;
  align-items: flex-start;
  gap: 0.8rem;
  background: #d1fae5;
  border-left: 4px solid var(--success);
  padding: 1rem;
  margin-top: 1rem;
  border-radius: 8px;
}

.approval-message i {
  color: var(--success);
  font-size: 1rem;
  margin-top: 0.1rem;
}

.approval-content {
  flex: 1;
}

.approval-content span {
  color: #065f46;
  font-weight: 500;
  font-size: 0.9rem;
}

.approval-details {
  margin-top: 0.5rem;
  padding: 0.8rem;
  background: var(--white);
  border-radius: 6px;
  border: 1px solid #a7f3d0;
}

.approval-details small {
  color: #047857;
  line-height: 1.4;
}

.demande-actions {
  margin-top: 1rem;
}

/* Cartes de tontine */
.tontine-card {
  border-radius: 16px;
  padding: 1.5rem;
  background: var(--white);
  border: 1px solid #b9caed;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
}

.tontine-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.tontine-card.my-tontine {
  border-left: 4px solid var(--primary-orange);
}

.tontine-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.tontine-title {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  flex: 1;
}

.tontine-title i {
  color: var(--primary-orange);
  font-size: 1.2rem;
}

.tontine-title h4 {
  margin: 0;
  color: var(--dark-gray);
  font-size: 1.1rem;
  font-weight: 600;
}

.tontine-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: var(--light-blue);
  color: var(--primary-blue);
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.tontine-body {
  flex: 1;
  margin-bottom: 1rem;
}

.tontine-info {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
  margin-bottom: 1rem;
}

.tontine-description {
  background: var(--light-gray);
  padding: 1rem;
  border-radius: 8px;
  margin: 0;
}

.tontine-description p {
  margin: 0;
  color: var(--medium-gray);
  font-size: 0.9rem;
  line-height: 1.5;
  font-style: italic;
}

.tontine-actions {
  margin-top: auto;
}

/* Boutons */
.btn-primary {
  background: linear-gradient(135deg, var(--primary-orange), var(--secondary-orange));
  color: var(--white);
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.3);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4);
}

.join-btn {
  width: 100%;
  padding: 0.8rem;
  background: linear-gradient(135deg, var(--primary-blue), var(--secondary-blue));
  color: var(--white);
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.join-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
}

.join-btn:disabled {
  background: var(--medium-gray);
  cursor: not-allowed;
  transform: none;
}

.btn-pending {
  background: var(--medium-gray) !important;
  cursor: not-allowed !important;
}

.view-details-btn {
  width: 100%;
  padding: 0.8rem;
  background: var(--white);
  color: var(--primary-blue);
  border: 2px solid var(--primary-blue);
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.view-details-btn:hover {
  background: var(--primary-blue);
  color: var(--white);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
}

/* États vides */
.empty-state {
  text-align: center;
  padding: 3rem 2rem;
}

.empty-icon {
  font-size: 4rem;
  color: #cbd5e0;
  margin-bottom: 1.5rem;
}

.empty-state h4 {
  color: var(--dark-gray);
  margin-bottom: 0.5rem;
  font-size: 1.3rem;
}

.empty-state p {
  color: var(--medium-gray);
  margin-bottom: 1.5rem;
  font-size: 1rem;
}

/* Actions rapides */
.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.5rem;
  background: var(--white);
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: left;
}

.action-btn:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  border-color: var(--primary-blue);
}

.action-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  background: var(--light-blue);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary-blue);
  font-size: 1.3rem;
}

.action-btn span {
  flex: 1;
  margin-left: 1rem;
  color: var(--dark-gray);
  font-weight: 500;
  font-size: 1rem;
}

.action-arrow {
  color: var(--medium-gray);
  font-size: 0.9rem;
  transition: transform 0.3s ease;
}

.action-btn:hover .action-arrow {
  transform: translateX(5px);
  color: var(--primary-orange);
}

/* Conteneur des graphiques */
.charts-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(450px, 1fr));
  gap: 2rem;
  margin-bottom: 2rem;
}

.chart-section {
  display: flex;
  flex-direction: column;
}

.chart-wrapper {
  padding: 2rem;
  background: #ffffff;
  border-radius: 12px;
  margin-bottom: 1.5rem;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 350px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.chart-wrapper canvas {
  width: 100% !important;
  height: 100% !important;
}

/* Légende du graphique circulaire */
.chart-legend {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  padding: 1.5rem;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  font-size: 1rem;
  color: var(--dark-gray);
}

.legend-color {
  width: 20px;
  height: 20px;
  border-radius: 4px;
  flex-shrink: 0;
}

.legend-color.tontines {
  background: #0ea5e9;
}

.legend-color.prets {
  background: #8b5cf6;
}

.legend-color.demandes {
  background: #f59e0b;
}

/* Info cards sous l'histogramme */
.chart-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
}

.info-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  background: #ffffff;
  padding: 1.5rem;
  border-radius: 12px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.info-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.info-card i {
  font-size: 2rem;
  color: var(--primary-orange);
}

.info-card > div {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.info-label {
  font-size: 0.9rem;
  color: var(--medium-gray);
  font-weight: 500;
}

.info-value {
  font-size: 1.3rem;
  color: var(--dark-gray);
  font-weight: 700;
}

/* Responsive */
@media (max-width: 1200px) {
  .main-content {
    margin-left: 0;
  }

  .charts-container {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .main-content {
    padding: 1rem;
  }

  .header-content {
    flex-direction: column;
  }

  .account-info {
    width: 100%;
    justify-content: stretch;
  }

  .account-card {
    flex: 1;
    min-width: auto;
  }

  .stats-summary {
    grid-template-columns: 1fr;
  }

  .demandes-grid,
  .tontines-grid {
    grid-template-columns: 1fr;
  }

  .actions-grid {
    grid-template-columns: 1fr;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }

  .demande-header,
  .tontine-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }

  .demande-badge,
  .tontine-badge {
    align-self: flex-start;
  }

  .charts-container {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }

  .chart-wrapper {
    padding: 1rem;
    height: 280px;
  }

  .chart-info {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 576px) {
  .welcome-section h1 {
    font-size: 1.8rem;
  }

  .account-info {
    flex-direction: column;
  }

  .stat-card {
    min-height: 120px;
    padding: 1rem;
  }

  .stat-value {
    font-size: 1.5rem;
  }

  .section-container {
    padding: 1.5rem;
  }

  .charts-container {
    grid-template-columns: 1fr;
  }

  .chart-wrapper {
    padding: 0.5rem;
    height: 220px;
  }

  .legend-item {
    font-size: 0.9rem;
  }

  .info-card {
    padding: 1rem;
  }

  .info-card i {
    font-size: 1.5rem;
  }

  .info-value {
    font-size: 1.1rem;
  }
}

/* Styles pour SweetAlert2 personnalisés */
:deep(.swal-popup-custom) {
  border-radius: 20px;
  padding: 2rem;
}

:deep(.swal-custom) {
  text-align: center;
}

:deep(.swal-icon) {
  font-size: 3rem;
  color: var(--primary-orange);
  margin-bottom: 1rem;
}
</style>
