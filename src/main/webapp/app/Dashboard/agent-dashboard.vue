<!-- src/pages/dashboard/dashboard-agent.vue -->
<template>
  <div class="dashboard-agent">
    <SidebarAgent />

    <div class="main-content">
      <header class="dashboard-header">
        <h2>
          Bienvenue, <span class="highlight">{{ agentName }}</span> !
        </h2>
        <p class="subtitle">Votre tableau de bord opérationnel</p>
        <div class="quick-actions">
          <b-button variant="primary" @click="showDepositModal"> <i class="fas fa-plus-circle mr-2"></i>Nouveau dépôt </b-button>
          <b-button variant="outline-primary" @click="showWithdrawalModal">
            <i class="fas fa-exchange-alt mr-2"></i>Effectuer un retrait
          </b-button>
          <b-button variant="outline-success" @click="showClientModal"> <i class="fas fa-user-plus mr-2"></i>Ajouter client </b-button>
        </div>
      </header>

      <div v-if="loading" class="text-center">
        <b-spinner label="Chargement..."></b-spinner>
      </div>

      <div v-else>
        <div class="stats-summary">
          <div class="stat-card blue-gradient clickable" @click="navigateTo('/client')">
            <div class="stat-content">
              <h3>Clients attribués</h3>
              <p class="stat-value">{{ dashboardData.nombreClientsGeres || 0 }}</p>
              <span class="stat-detail"> <i class="fas fa-user-check mr-1"></i> Clients sous votre gestion </span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-users"></i>
            </div>
          </div>

          <div class="stat-card yellow-gradient clickable" @click="navigateTo('/pret')">
            <div class="stat-content">
              <h3>Prêts en attente</h3>
              <p class="stat-value">{{ demandesPret.length }}</p>
              <span class="stat-detail"> <i class="fas fa-calendar-day mr-1"></i> Demandes à traiter </span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-hand-holding-usd"></i>
            </div>
          </div>

          <div class="stat-card green-gradient clickable" @click="navigateTo('/demande-adhesion')">
            <div class="stat-content">
              <h3>Demandes d'adhésion</h3>
              <p class="stat-value">{{ demandesAdhesion.length }}</p>
              <span class="stat-detail"> <i class="fas fa-user-plus mr-1"></i> À traiter </span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-user-check"></i>
            </div>
          </div>

          <div class="stat-card blue-light clickable" @click="navigateTo('/tontine')">
            <div class="stat-content">
              <h3>Tontines actives</h3>
              <p class="stat-value">{{ tontines.length }}</p>
              <span class="stat-detail"> <i class="fas fa-piggy-bank mr-1"></i> Tontines gérées </span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-coins"></i>
            </div>
          </div>
        </div>

        <div class="charts-container">
          <div class="main-chart" ref="demandesSection">
            <h3 class="chart-title">Demandes à traiter</h3>
            <b-tabs content-class="mt-3" ref="demandeTabs" v-model="activeTabIndex">
              <b-tab title="Demandes de prêt">
                <div class="table-responsive">
                  <b-table v-if="demandesPret.length > 0" striped hover :items="demandesPret" :fields="pretFields" class="pret-table">
                    <template #cell(montant)="data">
                      <span class="font-weight-bold">{{ formatCurrency(data.value) }}</span>
                    </template>
                    <template #cell(actions)="data">
                      <b-button size="sm" variant="success" @click="traiterPret(data.item, true)" class="mr-1">
                        <i class="fas fa-check"></i> Approuver
                      </b-button>
                      <b-button size="sm" variant="danger" @click="traiterPret(data.item, false)">
                        <i class="fas fa-times"></i> Rejeter
                      </b-button>
                    </template>
                  </b-table>
                  <div v-else class="text-center text-muted py-4">Aucune demande de prêt en attente</div>
                </div>
              </b-tab>

              <b-tab title="Demandes d'adhésion">
                <div class="table-responsive">
                  <b-table v-if="demandesAdhesion.length > 0" striped hover :items="demandesAdhesion" :fields="adhesionFields">
                    <template #cell(dateDemande)="data">
                      {{ formatDate(data.value) }}
                    </template>
                    <template #cell(actions)="data">
                      <b-button size="sm" variant="success" @click="approuverAdhesion(data.item)" class="mr-1">
                        <i class="fas fa-check"></i> Approuver
                      </b-button>
                      <b-button size="sm" variant="danger" @click="rejeterAdhesion(data.item)">
                        <i class="fas fa-times"></i> Rejeter
                      </b-button>
                    </template>
                  </b-table>
                  <div v-else class="text-center text-muted py-4">Aucune demande d'adhésion en attente</div>
                </div>
              </b-tab>

              <b-tab title="Suppressions approuvées">
                <div class="table-responsive">
                  <b-table
                    v-if="suppressionsApprouvees.length > 0"
                    striped
                    hover
                    :items="suppressionsApprouvees"
                    :fields="suppressionFields"
                  >
                    <template #cell(dateDemandeSuppression)="data">
                      {{ formatDate(data.value) }}
                    </template>
                    <template #cell(dateTraitementSuppression)="data">
                      {{ formatDate(data.value) }}
                    </template>
                    <template #cell(actions)="data">
                      <b-button size="sm" variant="danger" @click="validerSuppressionDefinitive(data.item)">
                        <i class="fas fa-check-double"></i> Valider suppression
                      </b-button>
                    </template>
                  </b-table>
                  <div v-else class="text-center text-muted py-4">Aucune suppression approuvée en attente</div>
                </div>
              </b-tab>
            </b-tabs>
          </div>

          <div class="secondary-section">
            <div class="quick-access-card">
              <h3 class="card-title">Accès rapide</h3>
              <div class="quick-access-grid">
                <button class="quick-access-item" @click="navigateTo('/client')">
                  <i class="fas fa-user-friends"></i>
                  <span>Gestion Clients</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/transaction')">
                  <i class="fas fa-exchange-alt"></i>
                  <span>Transactions</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/tontine')">
                  <i class="fas fa-piggy-bank"></i>
                  <span>Tontines</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/pret')">
                  <i class="fas fa-hand-holding-usd"></i>
                  <span>Prêts</span>
                </button>
              </div>
            </div>

            <div class="tontines-card">
              <div class="card-header-flex">
                <h3 class="card-title">Mes Tontines</h3>
                <b-badge variant="primary">{{ tontines.length }}</b-badge>
              </div>
              <div class="tontines-list">
                <div v-for="tontine in tontines.slice(0, 5)" :key="tontine.id" class="tontine-item">
                  <div class="tontine-info">
                    <p class="tontine-name">{{ tontine.nom }}</p>
                    <small class="tontine-detail">
                      {{ tontine.montantCotisation ? formatCurrency(tontine.montantCotisation) : '-' }} / période
                    </small>
                  </div>
                  <div class="tontine-actions">
                    <button class="view-btn" @click="navigateTo(`/tontine/${tontine.id}/view`)" title="Voir détails">
                      <i class="fas fa-eye"></i>
                    </button>
                    <button class="delete-btn" @click="demanderSuppression(tontine)" title="Demander suppression">
                      <i class="fas fa-trash"></i>
                    </button>
                  </div>
                </div>
                <div v-if="tontines.length === 0" class="text-center text-muted py-3">Aucune tontine</div>
              </div>
              <button v-if="tontines.length > 5" class="view-all-btn" @click="navigateTo('/tontine')">Voir toutes les tontines</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Modals would be added here -->
  </div>
</template>

<script>
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';
import axios from 'axios';

export default {
  name: 'AgentDashboard',
  components: {
    SidebarAgent,
  },
  data() {
    return {
      agentName: '',
      agentId: null,
      loading: true,
      dashboardData: {},
      demandesPret: [],
      demandesAdhesion: [],
      suppressionsApprouvees: [],
      tontines: [],
      activeTabIndex: 0,
      pretFields: [
        { key: 'montant', label: 'Montant' },
        { key: 'duree', label: 'Durée (mois)' },
        { key: 'client.nom', label: 'Client' },
        { key: 'actions', label: 'Actions' },
      ],
      adhesionFields: [
        { key: 'client.nom', label: 'Client' },
        { key: 'client.prenoms', label: 'Prénoms' },
        { key: 'tontine.nom', label: 'Tontine' },
        { key: 'dateDemande', label: 'Date' },
        { key: 'actions', label: 'Actions' },
      ],
      suppressionFields: [
        { key: 'nom', label: 'Tontine' },
        { key: 'motifDemandeSuppression', label: 'Motif demande' },
        { key: 'dateDemandeSuppression', label: 'Date demande' },
        { key: 'dateTraitementSuppression', label: 'Date approbation' },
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
        // Get current user info from account store
        const response = await axios.get('/api/account');
        this.agentName = response.data.firstName + ' ' + response.data.lastName;

        // Get agent ID from the user login
        const agentResponse = await axios.get(`/api/agents`);
        const agent = agentResponse.data.find(a => a.user?.login === response.data.login);
        if (agent) {
          this.agentId = agent.id;
        }
      } catch (error) {
        console.error('Erreur chargement utilisateur:', error);
      }
    },
    async loadDashboardData() {
      if (!this.agentId) {
        this.loading = false;
        return;
      }

      try {
        // Load dashboard
        const dashboardResponse = await axios.get(`/api/agent/dashboard/${this.agentId}`);
        this.dashboardData = dashboardResponse.data;

        // Load demandes de prêt
        const pretResponse = await axios.get(`/api/agent/demandes-pret/${this.agentId}`);
        this.demandesPret = pretResponse.data;

        // Load demandes d'adhésion
        const adhesionResponse = await axios.get(`/api/agent/demandes-adhesion/${this.agentId}`);
        this.demandesAdhesion = adhesionResponse.data;

        // Load suppressions approuvées en attente de validation agent
        const suppressionsResponse = await axios.get('/api/tontines/suppressions-approuvees-en-attente');
        this.suppressionsApprouvees = suppressionsResponse.data;

        // Load tontines
        const tontineResponse = await axios.get(`/api/agent/tontines`, {
          params: { agentId: this.agentId },
        });
        this.tontines = tontineResponse.data;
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
    async traiterPret(pret, accepte) {
      const justification = await this.$bvModal.msgBoxConfirm(
        `Êtes-vous sûr de vouloir ${accepte ? 'approuver' : 'rejeter'} cette demande de prêt ?`,
        {
          title: 'Confirmation',
          okTitle: 'Confirmer',
          cancelTitle: 'Annuler',
        },
      );

      if (justification) {
        try {
          await axios.put(`/api/agent/demandes-pret/${pret.id}/traiter`, null, {
            params: {
              agentId: this.agentId,
              accepte: accepte,
              justification: accepte ? 'Demande approuvée' : 'Demande rejetée',
            },
          });

          this.$bvToast.toast(`Demande ${accepte ? 'approuvée' : 'rejetée'} avec succès`, {
            title: 'Succès',
            variant: 'success',
            solid: true,
          });

          await this.loadDashboardData();
        } catch (error) {
          console.error('Erreur traitement prêt:', error);
          this.$bvToast.toast('Erreur lors du traitement de la demande', {
            title: 'Erreur',
            variant: 'danger',
            solid: true,
          });
        }
      }
    },
    async approuverAdhesion(demande) {
      const confirmed = await this.$bvModal.msgBoxConfirm(
        `Voulez-vous approuver la demande d'adhésion de ${demande.client?.nom || 'ce client'} pour la tontine ${demande.tontine?.nom || ''} ?`,
        {
          title: 'Confirmation',
          okTitle: 'Approuver',
          cancelTitle: 'Annuler',
          okVariant: 'success',
        },
      );

      if (confirmed) {
        try {
          await axios.put(`/api/agent/demandes-adhesion/${demande.id}/approuver`, null, {
            params: { agentId: this.agentId },
          });

          this.$bvToast.toast("Demande d'adhésion approuvée avec succès", {
            title: 'Succès',
            variant: 'success',
            solid: true,
          });

          await this.loadDashboardData();
        } catch (error) {
          console.error('Erreur approbation adhésion:', error);
          this.$bvToast.toast("Erreur lors de l'approbation", {
            title: 'Erreur',
            variant: 'danger',
            solid: true,
          });
        }
      }
    },
    async rejeterAdhesion(demande) {
      const justificatif = await this.$bvModal.msgBoxPrompt(
        `Veuillez indiquer le motif du rejet de la demande d'adhésion de ${demande.client?.nom || 'ce client'} :`,
        {
          title: 'Rejeter la demande',
          okTitle: 'Rejeter',
          cancelTitle: 'Annuler',
          okVariant: 'danger',
          inputAttrs: {
            placeholder: 'Motif du rejet...',
            required: true,
          },
        },
      );

      if (justificatif && justificatif.trim()) {
        try {
          await axios.put(`/api/agent/demandes-adhesion/${demande.id}/rejeter`, null, {
            params: {
              agentId: this.agentId,
              justificatif: justificatif.trim(),
            },
          });

          this.$bvToast.toast("Demande d'adhésion rejetée. Le justificatif a été envoyé au client.", {
            title: 'Succès',
            variant: 'success',
            solid: true,
          });

          await this.loadDashboardData();
        } catch (error) {
          console.error('Erreur rejet adhésion:', error);
          this.$bvToast.toast('Erreur lors du rejet', {
            title: 'Erreur',
            variant: 'danger',
            solid: true,
          });
        }
      } else if (justificatif !== null) {
        this.$bvToast.toast('Le justificatif est obligatoire pour rejeter une demande', {
          title: 'Erreur',
          variant: 'warning',
          solid: true,
        });
      }
    },
    async demanderSuppression(tontine) {
      const motif = await this.$bvModal.msgBoxPrompt('Motif de la demande de suppression:', {
        title: `Demander la suppression de ${tontine.nom}`,
        okTitle: 'Envoyer la demande',
        cancelTitle: 'Annuler',
        okVariant: 'warning',
      });

      if (motif) {
        try {
          await axios.post(`/api/tontines/${tontine.id}/demander-suppression`, null, {
            params: {
              motif: motif,
            },
          });

          this.$bvToast.toast('Demande de suppression envoyée au gérant', {
            title: 'Succès',
            variant: 'success',
            solid: true,
          });

          await this.loadDashboardData();
        } catch (error) {
          console.error('Erreur demande suppression:', error);
          this.$bvToast.toast('Erreur lors de la demande de suppression', {
            title: 'Erreur',
            variant: 'danger',
            solid: true,
          });
        }
      }
    },
    async validerSuppressionDefinitive(tontine) {
      const confirmed = await this.$bvModal.msgBoxConfirm(
        `Êtes-vous sûr de vouloir confirmer la suppression définitive de "${tontine.nom}" ?\n\nATTENTION : Cette action est irréversible et supprimera toutes les données associées (transactions, adhésions, etc.).`,
        {
          title: 'Confirmation de suppression définitive',
          okTitle: 'Confirmer la suppression',
          cancelTitle: 'Annuler',
          okVariant: 'danger',
          footerClass: 'p-2',
          hideHeaderClose: false,
          centered: true,
        },
      );

      if (confirmed) {
        try {
          await axios.post(`/api/tontines/${tontine.id}/valider-suppression-agent`);

          this.$bvToast.toast('La tontine a été supprimée définitivement', {
            title: 'Suppression effectuée',
            variant: 'success',
            solid: true,
          });

          await this.loadDashboardData();
        } catch (error) {
          console.error('Erreur validation suppression:', error);
          this.$bvToast.toast('Erreur lors de la validation de la suppression', {
            title: 'Erreur',
            variant: 'danger',
            solid: true,
          });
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
      const options = { day: 'numeric', month: 'short', year: 'numeric' };
      return new Date(dateString).toLocaleDateString('fr-FR', options);
    },
    showDepositModal() {
      // Implementation for deposit modal
      this.$router.push('/transaction/new');
    },
    showWithdrawalModal() {
      // Implementation for withdrawal modal
      this.$router.push('/transaction/new');
    },
    showClientModal() {
      // Implementation for client modal
      this.$router.push('/client/new');
    },
    navigateTo(route) {
      this.$router.push(route);
    },
  },
};
</script>

<style scoped>
.dashboard-agent {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.main-content {
  flex-grow: 1;
  margin-left: 300px;
  padding: 2rem;
  background-color: #f5f7fa;
}

.dashboard-header {
  margin-bottom: 2rem;
  margin-top: 0;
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
  margin-bottom: 1.5rem;
}

.quick-actions {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.quick-actions .btn {
  border-radius: 8px;
  padding: 0.5rem 1.2rem;
  font-weight: 500;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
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
  font-size: 0.85rem;
  opacity: 0.8;
  display: flex;
  align-items: center;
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

.green-gradient {
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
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
.tontines-card {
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

.tontine-actions {
  display: flex;
  gap: 0.5rem;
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

.delete-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #fde8e8;
  border: none;
  color: #e74c3c;
  cursor: pointer;
  transition: all 0.2s;
}

.delete-btn:hover {
  background-color: #e74c3c;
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
