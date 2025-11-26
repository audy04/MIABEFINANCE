<template>
  <div class="page-container">
    <SidebarClient />
    <div class="content-container">
      <!-- Header avec navigation -->
      <div class="page-header">
        <div class="header-content">
          <div class="header-left">
            <button class="btn-back" @click="$router.push('/dashboard-client')">
              <div class="btn-back-icon">
                <font-awesome-icon icon="arrow-left"></font-awesome-icon>
              </div>
              <span>Retour au tableau de bord</span>
            </button>
            <div class="page-title">
              <div class="title-icon">
                <font-awesome-icon icon="piggy-bank"></font-awesome-icon>
              </div>
              <div>
                <h1>Mes Tontines</h1>
                <p>Gérez vos participations aux tontines</p>
              </div>
            </div>
          </div>
          <button class="btn-refresh" @click="handleSyncList" :disabled="isFetching" :class="{ loading: isFetching }">
            <div class="refresh-icon">
              <font-awesome-icon icon="sync" :spin="isFetching"></font-awesome-icon>
            </div>
            <span>{{ isFetching ? 'Actualisation...' : 'Actualiser' }}</span>
          </button>
        </div>
      </div>

      <!-- Cartes de statistiques -->
      <div class="stats-container">
        <div class="stat-card stat-primary">
          <div class="stat-background">
            <div class="stat-wave"></div>
          </div>
          <div class="stat-content">
            <div class="stat-icon">
              <font-awesome-icon icon="check-circle"></font-awesome-icon>
            </div>
            <div class="stat-info">
              <h3>{{ tontinesActives }}</h3>
              <p>Tontines actives</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="chart-line"></font-awesome-icon>
            </div>
          </div>
        </div>

        <div class="stat-card stat-secondary">
          <div class="stat-background">
            <div class="stat-wave"></div>
          </div>
          <div class="stat-content">
            <div class="stat-icon">
              <font-awesome-icon icon="list"></font-awesome-icon>
            </div>
            <div class="stat-info">
              <h3>{{ totalTontines }}</h3>
              <p>Total de tontines</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="layer-group"></font-awesome-icon>
            </div>
          </div>
        </div>

        <div class="stat-card stat-accent">
          <div class="stat-background">
            <div class="stat-wave"></div>
          </div>
          <div class="stat-content">
            <div class="stat-icon">
              <font-awesome-icon icon="coins"></font-awesome-icon>
            </div>
            <div class="stat-info">
              <h3>{{ formatCurrency(cotisationTotale) }}</h3>
              <p>Cotisation totale</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="wallet"></font-awesome-icon>
            </div>
          </div>
        </div>
      </div>

      <!-- Contenu principal -->
      <div class="main-content">
        <!-- Filtres -->
        <div class="filters-section">
          <div class="filters-header">
            <h3>Filtrer par statut</h3>
            <div class="filter-count">{{ filteredTontines.length }} tontine(s) trouvée(s)</div>
          </div>
          <div class="filter-buttons">
            <button class="filter-btn" :class="{ active: filterStatut === 'all' }" @click="filterByStatut('all')">
              <span class="filter-dot all"></span>
              Toutes
            </button>
            <button class="filter-btn" :class="{ active: filterStatut === 'ACTIVE' }" @click="filterByStatut('ACTIVE')">
              <span class="filter-dot active"></span>
              Actives
            </button>
            <button class="filter-btn" :class="{ active: filterStatut === 'SUSPENDUE' }" @click="filterByStatut('SUSPENDUE')">
              <span class="filter-dot suspended"></span>
              Suspendues
            </button>
            <button class="filter-btn" :class="{ active: filterStatut === 'TERMINEE' }" @click="filterByStatut('TERMINEE')">
              <span class="filter-dot completed"></span>
              Terminées
            </button>
          </div>
        </div>

        <!-- État de chargement -->
        <div v-if="isFetching" class="loading-state">
          <div class="loading-spinner">
            <div class="spinner"></div>
          </div>
          <p>Chargement de vos tontines...</p>
        </div>

        <!-- État vide -->
        <div v-else-if="filteredTontines.length === 0" class="empty-state">
          <div class="empty-icon">
            <font-awesome-icon icon="piggy-bank"></font-awesome-icon>
          </div>
          <h3>Aucune tontine trouvée</h3>
          <p v-if="filterStatut === 'all'">Vous ne participez à aucune tontine pour le moment.</p>
          <p v-else>Aucune tontine {{ getStatutLabel(filterStatut).toLowerCase() }} trouvée.</p>
          <button class="btn-explore" @click="$router.push('/tontines-disponibles')">
            <font-awesome-icon icon="search" class="mr-2"></font-awesome-icon>
            Explorer les tontines disponibles
          </button>
        </div>

        <!-- Grille des tontines -->
        <div v-else class="tontines-grid">
          <div v-for="tontine in filteredTontines" :key="tontine.id" class="tontine-card" :class="`status-${tontine.statut.toLowerCase()}`">
            <div class="tontine-header">
              <div class="tontine-badge" :class="tontine.statut.toLowerCase()">
                {{ getStatutLabel(tontine.statut) }}
              </div>
              <div class="tontine-actions">
                <button class="btn-action" @click="viewTontineDetails(tontine.id)">
                  <font-awesome-icon icon="eye"></font-awesome-icon>
                </button>
              </div>
            </div>

            <div class="tontine-body">
              <div class="tontine-title">
                <h3>{{ tontine.nom }}</h3>
                <span class="tontine-code">#{{ tontine.codeTontine }}</span>
              </div>

              <div class="tontine-description" v-if="tontine.description">
                <p>{{ tontine.description }}</p>
              </div>

              <div class="tontine-stats">
                <div class="stat-item">
                  <div class="stat-icon">
                    <font-awesome-icon icon="money-bill-wave"></font-awesome-icon>
                  </div>
                  <div class="stat-details">
                    <span class="stat-label">Cotisation</span>
                    <span class="stat-value">{{ formatCurrency(tontine.montantCotisation) }}</span>
                  </div>
                </div>

                <div class="stat-item">
                  <div class="stat-icon">
                    <font-awesome-icon icon="calendar-alt"></font-awesome-icon>
                  </div>
                  <div class="stat-details">
                    <span class="stat-label">Fréquence</span>
                    <span class="stat-value">{{ formatFrequence(tontine.frequence) }}</span>
                  </div>
                </div>

                <div class="stat-item">
                  <div class="stat-icon">
                    <font-awesome-icon icon="calendar-check"></font-awesome-icon>
                  </div>
                  <div class="stat-details">
                    <span class="stat-label">Début</span>
                    <span class="stat-value">{{ formatDate(tontine.dateDebut) }}</span>
                  </div>
                </div>

                <div class="stat-item" v-if="tontine.dateFin">
                  <div class="stat-icon">
                    <font-awesome-icon icon="flag-checkered"></font-awesome-icon>
                  </div>
                  <div class="stat-details">
                    <span class="stat-label">Fin prévue</span>
                    <span class="stat-value">{{ formatDate(tontine.dateFin) }}</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="tontine-footer">
              <button class="btn-view-details" @click="viewTontineDetails(tontine.id)">
                <font-awesome-icon icon="chart-bar" class="mr-2"></font-awesome-icon>
                Voir le détail
                <font-awesome-icon icon="chevron-right" class="ml-2"></font-awesome-icon>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { computed, defineComponent, inject, ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import TontineService from './tontine.service';
import { type ITontine } from '@/shared/model/tontine.model';
import { useAlertService } from '@/shared/alert/alert.service';
import SidebarClient from '@/Sidebar/sidebar-client.vue';
import axios from 'axios';

export default defineComponent({
  name: 'MesTontinesClient',
  components: {
    SidebarClient,
  },
  setup() {
    const router = useRouter();
    const tontineService = inject('tontineService', () => new TontineService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const tontines = ref<ITontine[]>([]);
    const isFetching = ref(false);
    const filterStatut = ref('all');

    const filteredTontines = computed(() => {
      if (filterStatut.value === 'all') {
        return tontines.value;
      }
      return tontines.value.filter(t => t.statut === filterStatut.value);
    });

    const totalTontines = computed(() => tontines.value.length);

    const tontinesActives = computed(() => tontines.value.filter(t => t.statut === 'ACTIVE').length);

    const cotisationTotale = computed(() => {
      return tontines.value.filter(t => t.statut === 'ACTIVE').reduce((sum, t) => sum + (t.montantCotisation || 0), 0);
    });

    const retrieveMesTontines = async () => {
      isFetching.value = true;
      try {
        // Simulation de données - À remplacer par votre appel API
        await new Promise(resolve => setTimeout(resolve, 1000));
        const response = await axios.get('/api/client/mes-tontines');
        tontines.value = response.data || [];
      } catch (err) {
        console.error('Erreur lors de la récupération des tontines:', err);
        alertService.showHttpError(err.response);
      } finally {
        isFetching.value = false;
      }
    };

    const handleSyncList = () => {
      retrieveMesTontines();
    };

    const filterByStatut = (statut: string) => {
      filterStatut.value = statut;
    };

    const viewTontineDetails = (tontineId: number) => {
      router.push({ name: 'TontineView', params: { tontineId } });
    };

    const formatCurrency = (value: number) => {
      if (!value) return '0 FCFA';
      return new Intl.NumberFormat('fr-FR', {
        style: 'currency',
        currency: 'XOF',
        maximumFractionDigits: 0,
      })
        .format(value)
        .replace('XOF', 'FCFA');
    };

    const formatDate = (dateString: string) => {
      if (!dateString) return '-';
      return new Date(dateString).toLocaleDateString('fr-FR', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
      });
    };

    const formatFrequence = (frequence: string) => {
      const mapping = {
        QUOTIDIEN: 'Quotidien',
        HEBDOMADAIRE: 'Hebdomadaire',
        MENSUEL: 'Mensuel',
        TRIMESTRIEL: 'Trimestriel',
        ANNUEL: 'Annuel',
      };
      return mapping[frequence] || frequence;
    };

    const getStatutLabel = (statut: string) => {
      const mapping = {
        ACTIVE: 'Active',
        SUSPENDUE: 'Suspendue',
        TERMINEE: 'Terminée',
        all: 'Toutes',
      };
      return mapping[statut] || statut;
    };

    onMounted(async () => {
      await retrieveMesTontines();
    });

    return {
      tontines,
      filteredTontines,
      isFetching,
      filterStatut,
      totalTontines,
      tontinesActives,
      cotisationTotale,
      handleSyncList,
      filterByStatut,
      viewTontineDetails,
      formatCurrency,
      formatDate,
      formatFrequence,
      getStatutLabel,
    };
  },
});
</script>

<style scoped>
.page-container {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

.content-container {
  flex: 1;
  margin-left: 280px;
  padding: 0;
  min-height: 100vh;
}

/* Header */
.page-header {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  padding: 2rem 2.5rem;
  color: white;
  position: relative;
  overflow: hidden;
}

.page-header::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(253, 152, 34, 0.1) 0%, transparent 70%);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 2;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 2rem;
}

.btn-back {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: white;
  padding: 0.75rem 1.25rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.btn-back:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateX(-5px);
}

.btn-back-icon {
  width: 20px;
  display: flex;
  justify-content: center;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.title-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(253, 152, 34, 0.3);
}

.title-icon svg {
  font-size: 1.8rem;
  color: white;
}

.page-title h1 {
  margin: 0;
  font-size: 2rem;
  font-weight: 700;
  background: linear-gradient(135deg, #fff 0%, #fd9822 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-title p {
  margin: 0.25rem 0 0 0;
  color: rgba(255, 255, 255, 0.8);
  font-size: 0.95rem;
}

.btn-refresh {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border: none;
  color: white;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(253, 152, 34, 0.3);
}

.btn-refresh:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(253, 152, 34, 0.4);
}

.btn-refresh:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-refresh.loading {
  background: linear-gradient(135deg, #1a4d6d 0%, #0e2f45 100%);
}

.refresh-icon {
  width: 20px;
  display: flex;
  justify-content: center;
}

/* Statistiques */
.stats-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.5rem;
  padding: 2rem 2.5rem;
  margin-top: -1rem;
  position: relative;
  z-index: 10;
}

.stat-card {
  background: white;
  border-radius: 20px;
  padding: 2rem;
  position: relative;
  overflow: hidden;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.stat-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.12);
}

.stat-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  opacity: 0.05;
}

.stat-wave {
  width: 100%;
  height: 100%;
  background: linear-gradient(45deg, transparent 30%, currentColor 70%);
}

.stat-primary .stat-background {
  color: #27ae60;
}
.stat-secondary .stat-background {
  color: #3498db;
}
.stat-accent .stat-background {
  color: #fd9822;
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  z-index: 2;
}

.stat-icon {
  font-size: 3rem;
  opacity: 0.9;
}

.stat-primary .stat-icon {
  color: #27ae60;
}
.stat-secondary .stat-icon {
  color: #3498db;
}
.stat-accent .stat-icon {
  color: #fd9822;
}

.stat-info h3 {
  margin: 0;
  font-size: 2.5rem;
  font-weight: 800;
  color: #2c3e50;
}

.stat-info p {
  margin: 0.5rem 0 0 0;
  color: #7f8c8d;
  font-weight: 600;
  font-size: 0.9rem;
}

.stat-trend {
  color: rgba(255, 255, 255, 0.2);
  font-size: 2rem;
}

/* Contenu principal */
.main-content {
  padding: 0 2.5rem 2.5rem;
}

/* Filtres */
.filters-section {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  margin-bottom: 2rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
}

.filters-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.filters-header h3 {
  margin: 0;
  color: #2c3e50;
  font-weight: 600;
}

.filter-count {
  background: #fd9822;
  color: white;
  padding: 0.4rem 0.8rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
}

.filter-buttons {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.filter-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: #f8f9fa;
  border: 2px solid #e9ecef;
  color: #6c757d;
  padding: 0.75rem 1.25rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.filter-btn.active {
  background: white;
  border-color: #fd9822;
  color: #fd9822;
  box-shadow: 0 2px 10px rgba(253, 152, 34, 0.2);
}

.filter-btn:hover:not(.active) {
  border-color: #3498db;
  color: #3498db;
}

.filter-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.filter-dot.all {
  background: #6c757d;
}
.filter-dot.active {
  background: #27ae60;
}
.filter-dot.suspended {
  background: #f39c12;
}
.filter-dot.completed {
  background: #7f8c8d;
}

/* États */
.loading-state {
  text-align: center;
  padding: 4rem 2rem;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.loading-spinner {
  margin-bottom: 1.5rem;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #e2e8f0;
  border-top: 4px solid #fd9822;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.empty-icon {
  font-size: 4rem;
  color: #e2e8f0;
  margin-bottom: 1.5rem;
}

.empty-state h3 {
  color: #2c3e50;
  margin-bottom: 1rem;
}

.empty-state p {
  color: #7f8c8d;
  margin-bottom: 2rem;
}

.btn-explore {
  background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
  border: none;
  color: white;
  padding: 1rem 2rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(52, 152, 219, 0.3);
}

.btn-explore:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(52, 152, 219, 0.4);
}

/* Grille des tontines */
.tontines-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 1.5rem;
}

.tontine-card {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid #e2e8f0;
  position: relative;
}

.tontine-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(52, 152, 219, 0.15);
}

.tontine-card.status-active {
  border-top: 4px solid #27ae60;
}

.tontine-card.status-suspendue {
  border-top: 4px solid #f39c12;
}

.tontine-card.status-terminee {
  border-top: 4px solid #7f8c8d;
}

.tontine-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 1.5rem 1.5rem 1rem;
}

.tontine-badge {
  padding: 0.4rem 0.8rem;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
}

.tontine-badge.active {
  background: rgba(39, 174, 96, 0.1);
  color: #27ae60;
}

.tontine-badge.suspendue {
  background: rgba(243, 156, 18, 0.1);
  color: #f39c12;
}

.tontine-badge.terminee {
  background: rgba(127, 140, 141, 0.1);
  color: #7f8c8d;
}

.tontine-actions {
  display: flex;
  gap: 0.5rem;
}

.btn-action {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  color: #6c757d;
  padding: 0.5rem;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-action:hover {
  background: #fd9822;
  color: white;
  border-color: #fd9822;
}

.tontine-body {
  padding: 0 1.5rem 1.5rem;
}

.tontine-title {
  margin-bottom: 1rem;
}

.tontine-title h3 {
  margin: 0 0 0.25rem 0;
  color: #2c3e50;
  font-size: 1.3rem;
  font-weight: 700;
}

.tontine-code {
  color: #7f8c8d;
  font-size: 0.85rem;
  font-weight: 500;
}

.tontine-description {
  background: #f8f9fa;
  padding: 1rem;
  border-radius: 12px;
  margin-bottom: 1.5rem;
}

.tontine-description p {
  margin: 0;
  color: #4a5568;
  font-size: 0.9rem;
  line-height: 1.5;
}

.tontine-stats {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 0.75rem;
  background: #f8f9fa;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.stat-item:hover {
  background: #e9ecef;
  transform: translateX(5px);
}

.stat-icon {
  width: 20px;
  display: flex;
  justify-content: center;
  color: #3498db;
  font-size: 1rem;
}

.stat-details {
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: 0.75rem;
  color: #7f8c8d;
  text-transform: uppercase;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.stat-value {
  font-size: 0.95rem;
  color: #2c3e50;
  font-weight: 700;
}

.tontine-footer {
  padding: 1.5rem;
  background: #f8f9fa;
  border-top: 1px solid #e2e8f0;
}

.btn-view-details {
  width: 100%;
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  border: none;
  color: white;
  padding: 1rem 1.5rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.btn-view-details:hover {
  background: linear-gradient(135deg, #1a4d6d 0%, #0e2f45 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(14, 47, 69, 0.3);
}

/* Responsive */
@media (max-width: 768px) {
  .content-container {
    margin-left: 70px;
    padding: 0;
  }

  .page-header {
    padding: 1.5rem 1rem;
  }

  .header-content {
    flex-direction: column;
    gap: 1rem;
    align-items: flex-start;
  }

  .header-left {
    flex-direction: column;
    gap: 1rem;
    align-items: flex-start;
  }

  .page-title {
    gap: 0.75rem;
  }

  .title-icon {
    width: 50px;
    height: 50px;
  }

  .page-title h1 {
    font-size: 1.5rem;
  }

  .stats-container {
    grid-template-columns: 1fr;
    padding: 1rem;
    gap: 1rem;
  }

  .main-content {
    padding: 0 1rem 1rem;
  }

  .tontines-grid {
    grid-template-columns: 1fr;
  }

  .filter-buttons {
    justify-content: center;
  }
}

@media (max-width: 576px) {
  .content-container {
    margin-left: 0;
  }

  .tontine-card {
    margin: 0.5rem;
  }

  .stat-card {
    padding: 1.5rem;
  }

  .stat-info h3 {
    font-size: 2rem;
  }
}
</style>
