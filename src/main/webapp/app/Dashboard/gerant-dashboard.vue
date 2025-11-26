<!-- src/pages/dashboard/dashboard-gerant.vue -->
<template>
  <div class="dashboard-gerant">
    <SidebarGerant />

    <div class="main-content">
      <header class="dashboard-header">
        <h2>Bienvenue, <span class="highlight">Gérant</span> !</h2>
        <p class="subtitle">Tableau de bord de gestion de votre organisation</p>
      </header>

      <div v-if="loading" class="text-center">
        <b-spinner label="Chargement..."></b-spinner>
      </div>

      <div v-else>
        <div class="stats-summary">
          <div class="stat-card blue-gradient clickable" @click="navigateTo('/tontine')">
            <div class="stat-content">
              <h3>Total Tontines</h3>
              <p class="stat-value">{{ tontines.length }}</p>
              <span class="stat-detail"> <i class="fas fa-piggy-bank mr-1"></i> Tontines actives </span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-piggy-bank"></i>
            </div>
          </div>

          <div class="stat-card yellow-gradient clickable" @click="navigateTo('/agent')">
            <div class="stat-content">
              <h3>Total Agents</h3>
              <p class="stat-value">{{ agents.length }}</p>
              <span class="stat-detail"> <i class="fas fa-user-tie mr-1"></i> Agents actifs </span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-users"></i>
            </div>
          </div>

          <div class="stat-card blue-light clickable" @click="navigateTo('/client')">
            <div class="stat-content">
              <h3>Total Clients</h3>
              <p class="stat-value">{{ clients.length }}</p>
              <span class="stat-detail"> <i class="fas fa-user-check mr-1"></i> Clients enregistrés </span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-user-friends"></i>
            </div>
          </div>

          <div class="stat-card yellow-light clickable" @click="navigateTo('/agence')">
            <div class="stat-content">
              <h3>Total Agences</h3>
              <p class="stat-value">{{ agences.length }}</p>
              <span class="stat-detail"> <i class="fas fa-building mr-1"></i> Agences gérées </span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-building"></i>
            </div>
          </div>
        </div>

        <div class="charts-container">
          <div class="main-chart">
            <h3 class="chart-title">Demandes en attente</h3>
            <div class="table-responsive">
              <b-tabs content-class="mt-3">
                <b-tab title="Demandes de suppression" active>
                  <b-table
                    v-if="demandesSuppression.length > 0"
                    striped
                    hover
                    :items="demandesSuppression"
                    :fields="suppressionFields"
                    small
                  >
                    <template #cell(actions)="data">
                      <b-button size="sm" variant="success" @click="approuverSuppression(data.item)" class="mr-1">
                        <i class="fas fa-check"></i> Approuver
                      </b-button>
                      <b-button size="sm" variant="danger" @click="rejeterSuppression(data.item)">
                        <i class="fas fa-times"></i> Rejeter
                      </b-button>
                    </template>
                  </b-table>
                  <div v-else class="text-center text-muted py-3">Aucune demande de suppression en attente</div>
                </b-tab>

                <b-tab title="Demandes de modification">
                  <b-table
                    v-if="demandesModification.length > 0"
                    striped
                    hover
                    :items="demandesModification"
                    :fields="modificationFields"
                    small
                  >
                    <template #cell(actions)="data">
                      <b-button size="sm" variant="success" @click="traiterModification(data.item, true)" class="mr-1">
                        <i class="fas fa-check"></i> Approuver
                      </b-button>
                      <b-button size="sm" variant="danger" @click="traiterModification(data.item, false)">
                        <i class="fas fa-times"></i> Rejeter
                      </b-button>
                    </template>
                  </b-table>
                  <div v-else class="text-center text-muted py-3">Aucune demande de modification en attente</div>
                </b-tab>

                <b-tab title="Demandes de désactivation">
                  <b-table
                    v-if="demandesDesactivation.length > 0"
                    striped
                    hover
                    :items="demandesDesactivation"
                    :fields="desactivationFields"
                    small
                  >
                    <template #cell(actions)="data">
                      <b-button size="sm" variant="success" @click="traiterDesactivation(data.item, true)" class="mr-1">
                        <i class="fas fa-check"></i> Approuver
                      </b-button>
                      <b-button size="sm" variant="danger" @click="traiterDesactivation(data.item, false)">
                        <i class="fas fa-times"></i> Rejeter
                      </b-button>
                    </template>
                  </b-table>
                  <div v-else class="text-center text-muted py-3">Aucune demande de désactivation en attente</div>
                </b-tab>

                <b-tab title="Historique des suppressions">
                  <b-table
                    v-if="historiqueSuppressions.length > 0"
                    striped
                    hover
                    :items="historiqueSuppressions"
                    :fields="historiqueFields"
                    small
                  >
                    <template #cell(dateSuppression)="data">
                      {{ formatDate(data.value) }}
                    </template>
                  </b-table>
                  <div v-else class="text-center text-muted py-3">Aucun historique de suppression</div>
                </b-tab>
              </b-tabs>
            </div>
          </div>

          <div class="secondary-section">
            <div class="quick-access-card">
              <h3 class="card-title">Accès rapide</h3>
              <div class="quick-access-grid">
                <button class="quick-access-item" @click="navigateTo('/tontine')">
                  <i class="fas fa-piggy-bank"></i>
                  <span>Tontines</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/agent')">
                  <i class="fas fa-user-tie"></i>
                  <span>Agents</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/client')">
                  <i class="fas fa-users"></i>
                  <span>Clients</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/agence')">
                  <i class="fas fa-building"></i>
                  <span>Agences</span>
                </button>
              </div>
            </div>

            <div class="recent-tontines-card">
              <div class="card-header-flex">
                <h3 class="card-title">Tontines récentes</h3>
                <b-badge variant="primary">{{ tontines.length }}</b-badge>
              </div>
              <div class="tontines-list">
                <div v-for="tontine in tontines.slice(0, 5)" :key="tontine.id" class="tontine-item">
                  <div class="tontine-info">
                    <p class="tontine-name">{{ tontine.nom }}</p>
                    <small class="tontine-detail">
                      {{ tontine.actif ? 'Active' : 'Inactive' }} -
                      {{ tontine.montantPeriodique ? formatCurrency(tontine.montantPeriodique) : '-' }}
                    </small>
                  </div>
                  <button class="view-btn" @click="navigateTo(`/tontine/${tontine.id}/view`)">
                    <i class="fas fa-eye"></i>
                  </button>
                </div>
                <div v-if="tontines.length === 0" class="text-center text-muted py-3">Aucune tontine</div>
              </div>
              <button v-if="tontines.length > 5" class="view-all-btn" @click="navigateTo('/tontine')">Voir toutes les tontines</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';
import axios from 'axios';

export default {
  name: 'GerantDashboard',
  components: {
    SidebarGerant,
  },
  data() {
    return {
      loading: true,
      gerantId: null,
      tontines: [],
      agents: [],
      clients: [],
      agences: [],
      demandesSuppression: [],
      demandesModification: [],
      demandesDesactivation: [],
      historiqueSuppressions: [],
      suppressionFields: [
        { key: 'id', label: 'ID' },
        { key: 'nom', label: 'Tontine' },
        { key: 'motifDemandeSuppression', label: 'Motif' },
        { key: 'dateDemandeSuppression', label: 'Date demande' },
        { key: 'actions', label: 'Actions' },
      ],
      historiqueFields: [
        { key: 'typeEntite', label: 'Type' },
        { key: 'nomEntite', label: 'Nom' },
        { key: 'detailsEntite', label: 'Détails' },
        { key: 'agentDemandeur.nom', label: 'Agent demandeur' },
        { key: 'motifSuppression', label: 'Motif' },
        { key: 'dateSuppression', label: 'Date suppression' },
      ],
      modificationFields: [
        { key: 'id', label: 'ID' },
        { key: 'tontine.nom', label: 'Tontine' },
        { key: 'motif', label: 'Motif' },
        { key: 'actions', label: 'Actions' },
      ],
      desactivationFields: [
        { key: 'id', label: 'ID' },
        { key: 'client.nom', label: 'Client' },
        { key: 'motif', label: 'Motif' },
        { key: 'actions', label: 'Actions' },
      ],
    };
  },
  async mounted() {
    await this.loadUserInfo();
    await this.loadDashboardData();
  },
  methods: {
    async loadUserInfo() {
      try {
        const response = await axios.get('/api/account');
        // Get gerant ID from the user login
        const gerantResponse = await axios.get(`/api/gerants`);
        const gerant = gerantResponse.data.find(g => g.user?.login === response.data.login);
        if (gerant) {
          this.gerantId = gerant.id;
        }
      } catch (error) {
        console.error('Erreur chargement utilisateur:', error);
      }
    },
    async loadDashboardData() {
      try {
        // Load all data in parallel
        const [tontinesRes, agentsRes, clientsRes, agencesRes, demandesSupRes, demandesModRes, demandesDesRes, historiqueRes] =
          await Promise.all([
            axios.get('/api/gerant/tontines'),
            axios.get('/api/gerant/agents'),
            axios.get('/api/gerant/clients'),
            axios.get('/api/gerant/agences'),
            axios.get('/api/tontines/demandes-suppression-en-attente'),
            axios.get('/api/gerant/demandes-modification'),
            axios.get('/api/gerant/demandes-desactivation'),
            axios.get('/api/historique-supressions/all'),
          ]);

        this.tontines = tontinesRes.data || [];
        this.agents = agentsRes.data || [];
        this.clients = clientsRes.data || [];
        this.agences = agencesRes.data || [];
        this.demandesSuppression = demandesSupRes.data || [];
        this.demandesModification = demandesModRes.data || [];
        this.demandesDesactivation = demandesDesRes.data || [];
        this.historiqueSuppressions = historiqueRes.data || [];
      } catch (error) {
        console.error('Erreur chargement dashboard:', error);
        this.$bvToast.toast('Erreur lors du chargement des données', {
          title: 'Erreur',
          variant: 'danger',
          solid: true,
        });
      } finally {
        this.loading = false;
      }
    },
    async approuverSuppression(tontine) {
      try {
        await axios.post(`/api/tontines/${tontine.id}/approuver-suppression`);
        this.$bvToast.toast('Demande de suppression approuvée et tontine supprimée', {
          title: 'Succès',
          variant: 'success',
          solid: true,
        });
        await this.loadDashboardData();
      } catch (error) {
        console.error('Erreur approbation suppression:', error);
        this.$bvToast.toast("Erreur lors de l'approbation de la suppression", {
          title: 'Erreur',
          variant: 'danger',
          solid: true,
        });
      }
    },
    async rejeterSuppression(tontine) {
      const motifRefus = prompt('Veuillez entrer le motif du refus:');
      if (!motifRefus) {
        return;
      }
      try {
        await axios.post(`/api/tontines/${tontine.id}/refuser-suppression`, null, {
          params: { motifRefus },
        });
        this.$bvToast.toast('Demande de suppression refusée', {
          title: 'Succès',
          variant: 'success',
          solid: true,
        });
        await this.loadDashboardData();
      } catch (error) {
        console.error('Erreur rejet suppression:', error);
        this.$bvToast.toast('Erreur lors du rejet de la suppression', {
          title: 'Erreur',
          variant: 'danger',
          solid: true,
        });
      }
    },
    async traiterModification(demande, approuve) {
      try {
        await axios.put(`/api/gerant/demandes-modification/${demande.id}/traiter`, null, {
          params: {
            gerantId: this.gerantId,
            approuve: approuve,
          },
        });

        this.$bvToast.toast(`Demande ${approuve ? 'approuvée' : 'rejetée'}`, {
          title: 'Succès',
          variant: 'success',
          solid: true,
        });

        await this.loadDashboardData();
      } catch (error) {
        console.error('Erreur traitement modification:', error);
        this.$bvToast.toast('Erreur lors du traitement', {
          title: 'Erreur',
          variant: 'danger',
          solid: true,
        });
      }
    },
    async traiterDesactivation(demande, approuve) {
      try {
        await axios.put(`/api/gerant/demandes-desactivation/${demande.id}/traiter`, null, {
          params: {
            gerantId: this.gerantId,
            approuve: approuve,
          },
        });

        this.$bvToast.toast(`Demande ${approuve ? 'approuvée' : 'rejetée'}`, {
          title: 'Succès',
          variant: 'success',
          solid: true,
        });

        await this.loadDashboardData();
      } catch (error) {
        console.error('Erreur traitement désactivation:', error);
        this.$bvToast.toast('Erreur lors du traitement', {
          title: 'Erreur',
          variant: 'danger',
          solid: true,
        });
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
      const options = { day: 'numeric', month: 'short', year: 'numeric' };
      return new Date(dateString).toLocaleDateString('fr-FR', options);
    },
    navigateTo(route) {
      this.$router.push(route);
    },
  },
};
</script>

<style scoped>
.dashboard-gerant {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.main-content {
  flex-grow: 1;
  margin-left: 280px;
  padding: 2rem;
  background-color: #f5f7fa;
}

.dashboard-header {
  margin-bottom: 2rem;
}

.dashboard-header h2 {
  color: #4887b1;
  font-weight: 700;
  margin-bottom: 0.5rem;
  font-size: 1.8rem;
}

.dashboard-header .highlight {
  color: #f1c40f;
}

.subtitle {
  color: #7f8c8d;
  font-size: 1.1rem;
}

.stats-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  border-radius: 12px;
  padding: 1.5rem;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease;
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-card.clickable:hover {
  transform: translateY(-5px) scale(1.02);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.stat-content h3 {
  font-size: 1rem;
  margin-bottom: 0.5rem;
  font-weight: 500;
  opacity: 0.9;
}

.stat-value {
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.stat-detail {
  font-size: 0.9rem;
  font-weight: 500;
}

.stat-icon {
  font-size: 2.5rem;
  opacity: 0.2;
}

.blue-gradient {
  background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
}

.yellow-gradient {
  background: linear-gradient(135deg, #f1c40f 0%, #f39c12 100%);
}

.blue-light {
  background: #e8f4fc;
  color: #3498db;
}

.blue-light .stat-detail {
  color: #3498db !important;
}

.yellow-light {
  background: #fef9e7;
  color: #d35400;
}

.yellow-light .stat-detail {
  color: #d35400 !important;
}

.charts-container {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

@media (max-width: 992px) {
  .charts-container {
    grid-template-columns: 1fr;
  }
}

.main-chart {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.chart-title {
  color: #3498db;
  margin-bottom: 1rem;
  font-size: 1.2rem;
  font-weight: 600;
}

.secondary-section {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.quick-access-card,
.recent-tontines-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.card-title {
  color: #3498db;
  margin-bottom: 1.2rem;
  font-size: 1.1rem;
  font-weight: 600;
}

.card-header-flex {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.2rem;
}

.quick-access-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.quick-access-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1.5rem 0.5rem;
  border-radius: 8px;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
  cursor: pointer;
}

.quick-access-item:hover {
  background-color: #e8f4fc;
  transform: translateY(-3px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.2);
}

.quick-access-item i {
  font-size: 1.8rem;
  color: #3498db;
  margin-bottom: 0.8rem;
}

.quick-access-item span {
  color: #4a5568;
  font-weight: 500;
  font-size: 0.9rem;
}

.tontines-list {
  max-height: 300px;
  overflow-y: auto;
}

.tontine-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.8rem 0;
  border-bottom: 1px solid #edf2f7;
}

.tontine-info {
  flex-grow: 1;
}

.tontine-name {
  margin: 0;
  font-weight: 500;
  color: #2d3748;
}

.tontine-detail {
  color: #718096;
  font-size: 0.85rem;
}

.view-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #e8f4fc;
  border: none;
  color: #3498db;
  cursor: pointer;
  transition: all 0.2s;
}

.view-btn:hover {
  background-color: #3498db;
  color: white;
}

.view-all-btn {
  width: 100%;
  padding: 0.5rem;
  margin-top: 1rem;
  background: none;
  border: none;
  color: #3498db;
  font-weight: 500;
  cursor: pointer;
  transition: color 0.2s;
}

.view-all-btn:hover {
  color: #2980b9;
}
</style>
