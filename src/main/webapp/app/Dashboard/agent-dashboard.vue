<!-- src/pages/dashboard/dashboard-agent.vue -->
<template>
  <div class="dashboard-agent">
    <SidebarAgent />

    <div class="main-content">
      <!-- Header amélioré -->
      <header class="dashboard-header">
        <div class="header-content">
          <div class="welcome-section">
            <h1 class="welcome-title">
              Bon retour, <span class="highlight">{{ agentName }}</span> !
            </h1>
            <p class="subtitle">Votre tableau de bord opérationnel</p>
          </div>
          <div class="quick-actions">
            <b-button variant="primary" class="action-btn primary" @click="showDepositModal">
              <div class="btn-content">
                <i class="fas fa-plus-circle btn-icon"></i>
                <span>Nouveau dépôt</span>
              </div>
            </b-button>
            <b-button variant="outline-primary" class="action-btn secondary" @click="showWithdrawalModal">
              <div class="btn-content">
                <i class="fas fa-exchange-alt btn-icon"></i>
                <span>Effectuer un retrait</span>
              </div>
            </b-button>
            <b-button variant="outline-success" class="action-btn success" @click="showClientModal">
              <div class="btn-content">
                <i class="fas fa-user-plus btn-icon"></i>
                <span>Ajouter client</span>
              </div>
            </b-button>
          </div>
        </div>
        <div class="header-decoration">
          <div class="decoration-circle circle-1"></div>
          <div class="decoration-circle circle-2"></div>
          <div class="decoration-circle circle-3"></div>
        </div>
      </header>

      <!-- Loader amélioré -->
      <div v-if="loading" class="loading-container">
        <div class="loader-wrapper">
          <div class="spinner"></div>
          <p class="loading-text">Chargement de vos données...</p>
        </div>
      </div>

      <!-- Contenu principal -->
      <div v-else class="dashboard-content">
        <!-- Cartes de statistiques -->
        <div class="stats-summary">
          <div class="stat-card clients-card clickable" @click="navigateTo('/client')">
            <div class="stat-background">
              <div class="wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-header">
                <h3>Clients attribués</h3>
              </div>
              <p class="stat-value">{{ dashboardData.nombreClientsGeres || 0 }}</p>
              <div class="stat-footer">
                <span class="stat-detail">Clients sous votre gestion</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-arrow-right"></i>
            </div>
          </div>

          <div class="stat-card loans-card clickable" @click="navigateTo('/pret')">
            <div class="stat-background">
              <div class="wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-header">
                <h3>Prêts en attente</h3>
              </div>
              <p class="stat-value">{{ demandesPret.length }}</p>
              <div class="stat-footer">
                <span class="stat-detail">Demandes à traiter</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-arrow-right"></i>
            </div>
          </div>

          <div class="stat-card adhesion-card clickable" @click="navigateTo('/demande-adhesion')">
            <div class="stat-background">
              <div class="wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-header">
                <h3>Demandes d'adhésion</h3>
              </div>
              <p class="stat-value">{{ demandesAdhesion.length }}</p>
              <div class="stat-footer">
                <span class="stat-detail">En attente de traitement</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-arrow-right"></i>
            </div>
          </div>

          <div class="stat-card tontines-card clickable" @click="navigateTo('/tontine')">
            <div class="stat-background">
              <div class="wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-header">
                <h3>Tontines actives</h3>
              </div>
              <p class="stat-value">{{ tontines.length }}</p>
              <div class="stat-footer">
                <span class="stat-detail">Tontines gérées</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-arrow-right"></i>
            </div>
          </div>
        </div>

        <!-- Section des graphiques et tableaux -->
        <div class="charts-container">
          <!-- Section principale des demandes -->
          <div class="main-chart" ref="demandesSection">
            <div class="chart-header">
              <h3 class="chart-title">Demandes à traiter</h3>
              <div class="chart-actions">
                <b-badge variant="primary" class="notification-badge">
                  {{ totalDemandesEnAttente }}
                </b-badge>
              </div>
            </div>

            <b-tabs content-class="mt-3 custom-tabs" ref="demandeTabs" v-model="activeTabIndex">
              <b-tab title="Demandes de prêt" class="custom-tab">
                <template #title>
                  <div class="tab-title-content">
                    <i class="fas fa-hand-holding-usd tab-icon"></i>
                    <span>Prêts ({{ demandesPret.length }})</span>
                  </div>
                </template>
                <div class="table-container">
                  <div v-if="demandesPret && demandesPret.length > 0">
                    <table class="table table-striped table-hover custom-table">
                      <thead class="custom-thead">
                        <tr>
                          <th>Montant</th>
                          <th>Durée (mois)</th>
                          <th>Client</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="pret in demandesPret" :key="pret.id">
                          <td>
                            <span class="amount-value">{{ formatCurrency(pret.montant) }}</span>
                          </td>
                          <td>{{ pret.duree }}</td>
                          <td>{{ pret.client?.nom || '-' }} {{ pret.client?.prenoms || '' }}</td>
                          <td>
                            <div class="action-buttons">
                              <b-button size="sm" variant="success" @click="traiterPret(pret, true)" class="action-btn approve">
                                <i class="fas fa-check"></i> Approuver
                              </b-button>
                              <b-button size="sm" variant="outline-danger" @click="traiterPret(pret, false)" class="action-btn reject">
                                <i class="fas fa-times"></i> Rejeter
                              </b-button>
                            </div>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <div v-else class="empty-state">
                    <i class="fas fa-check-circle empty-icon"></i>
                    <p class="empty-text">Aucune demande de prêt en attente</p>
                  </div>
                </div>
              </b-tab>

              <b-tab title="Demandes d'adhésion" class="custom-tab">
                <template #title>
                  <div class="tab-title-content">
                    <i class="fas fa-user-plus tab-icon"></i>
                    <span>Adhésions ({{ demandesAdhesion.length }})</span>
                  </div>
                </template>
                <div class="table-container">
                  <div v-if="demandesAdhesion && demandesAdhesion.length > 0">
                    <table class="table table-striped table-hover custom-table">
                      <thead class="custom-thead">
                        <tr>
                          <th>Client</th>
                          <th>Prénoms</th>
                          <th>Tontine</th>
                          <th>Date</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="demande in demandesAdhesion" :key="demande.id">
                          <td>{{ demande.client?.nom || '-' }}</td>
                          <td>{{ demande.client?.prenoms || '-' }}</td>
                          <td>{{ demande.tontine?.nom || '-' }}</td>
                          <td>
                            <span class="date-value">{{ formatDate(demande.dateDemande) }}</span>
                          </td>
                          <td>
                            <div class="action-buttons">
                              <b-button size="sm" variant="success" @click="approuverAdhesion(demande)" class="action-btn approve">
                                <i class="fas fa-check"></i> Approuver
                              </b-button>
                              <b-button size="sm" variant="outline-danger" @click="rejeterAdhesion(demande)" class="action-btn reject">
                                <i class="fas fa-times"></i> Rejeter
                              </b-button>
                            </div>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <div v-else class="empty-state">
                    <i class="fas fa-user-check empty-icon"></i>
                    <p class="empty-text">Aucune demande d'adhésion en attente</p>
                  </div>
                </div>
              </b-tab>

              <b-tab title="Suppressions approuvées" class="custom-tab">
                <template #title>
                  <div class="tab-title-content">
                    <i class="fas fa-trash-alt tab-icon"></i>
                    <span>Suppressions ({{ suppressionsApprouvees.length }})</span>
                  </div>
                </template>
                <div class="table-container">
                  <b-table
                    v-if="suppressionsApprouvees.length > 0"
                    striped
                    hover
                    :items="suppressionsApprouvees"
                    :fields="suppressionFields"
                    class="custom-table"
                    thead-class="custom-thead"
                  >
                    <template #cell(dateDemandeSuppression)="data">
                      <span class="date-value">{{ formatDate(data.value) }}</span>
                    </template>
                    <template #cell(dateTraitementSuppression)="data">
                      <span class="date-value">{{ formatDate(data.value) }}</span>
                    </template>
                    <template #cell(actions)="data">
                      <b-button size="sm" variant="danger" @click="validerSuppressionDefinitive(data.item)" class="action-btn delete">
                        <i class="fas fa-check-double"></i> Valider suppression
                      </b-button>
                    </template>
                  </b-table>
                  <div v-else class="empty-state">
                    <i class="fas fa-trash empty-icon"></i>
                    <p class="empty-text">Aucune suppression approuvée en attente</p>
                  </div>
                </div>
              </b-tab>
            </b-tabs>
          </div>

          <!-- Section secondaire -->
          <div class="secondary-section">
            <!-- Accès rapide -->
            <div class="quick-access-card custom-card">
              <div class="card-header">
                <h3 class="card-title">Accès rapide</h3>
              </div>
              <div class="quick-access-grid">
                <button class="quick-access-item" @click="navigateTo('/client')">
                  <span>Gestion Clients</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/transaction')">
                  <span>Transactions</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/tontine')">
                  <span>Tontines</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/pret')">
                  <span>Prêts</span>
                </button>
              </div>
            </div>

            <!-- Tontines -->
            <div class="tontines-card custom-card">
              <div class="card-header">
                <div class="card-header-flex">
                  <h3 class="card-title">Mes Tontines</h3>
                  <b-badge variant="primary" class="count-badge">{{ tontines.length }}</b-badge>
                </div>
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
                <div v-if="tontines.length === 0" class="empty-tontines">
                  <i class="fas fa-piggy-bank empty-icon"></i>
                  <p class="empty-text">Aucune tontine active</p>
                </div>
              </div>
              <button v-if="tontines.length > 5" class="view-all-btn" @click="navigateTo('/tontine')">
                Voir toutes les tontines
                <i class="fas fa-arrow-right"></i>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';
import axios from 'axios';
import Swal from 'sweetalert2';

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
        { key: 'montant', label: 'Montant', sortable: true },
        { key: 'duree', label: 'Durée (mois)', sortable: true },
        { key: 'client', label: 'Client', sortable: false },
        { key: 'actions', label: 'Actions' },
      ],
      adhesionFields: [
        { key: 'clientNom', label: 'Client', sortable: false },
        { key: 'clientPrenoms', label: 'Prénoms', sortable: false },
        { key: 'tontineNom', label: 'Tontine', sortable: false },
        { key: 'dateDemande', label: 'Date', sortable: true },
        { key: 'actions', label: 'Actions' },
      ],
      suppressionFields: [
        { key: 'nom', label: 'Tontine', sortable: true },
        { key: 'motifDemandeSuppression', label: 'Motif demande' },
        { key: 'dateDemandeSuppression', label: 'Date demande', sortable: true },
        { key: 'dateTraitementSuppression', label: 'Date approbation', sortable: true },
        { key: 'actions', label: 'Actions' },
      ],
    };
  },
  computed: {
    totalDemandesEnAttente() {
      return this.demandesPret.length + this.demandesAdhesion.length + this.suppressionsApprouvees.length;
    },
  },
  async mounted() {
    await this.loadUserInfo();
    await this.loadDashboardData();
  },
  methods: {
    async loadUserInfo() {
      try {
        const response = await axios.get('/api/account');
        this.agentName = response.data.firstName + ' ' + response.data.lastName;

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
        const dashboardResponse = await axios.get(`/api/agent/dashboard/${this.agentId}`);
        this.dashboardData = dashboardResponse.data;

        const pretResponse = await axios.get(`/api/agent/demandes-pret/${this.agentId}`);
        this.demandesPret = pretResponse.data;

        const adhesionResponse = await axios.get(`/api/agent/demandes-adhesion/${this.agentId}`);
        this.demandesAdhesion = adhesionResponse.data;

        const suppressionsResponse = await axios.get('/api/tontines/suppressions-approuvees-en-attente');
        this.suppressionsApprouvees = suppressionsResponse.data;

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
      const { value: justificatif } = await Swal.fire({
        title: 'Rejeter la demande',
        text: `Veuillez indiquer le motif du rejet de la demande d'adhésion de ${demande.client?.nom || 'ce client'} :`,
        input: 'textarea',
        inputPlaceholder: 'Motif du rejet...',
        showCancelButton: true,
        confirmButtonText: 'Rejeter',
        cancelButtonText: 'Annuler',
        confirmButtonColor: '#ef4444',
        inputValidator: value => {
          if (!value || !value.trim()) {
            return 'Le justificatif est obligatoire pour rejeter une demande !';
          }
        },
      });

      if (justificatif && justificatif.trim()) {
        try {
          await axios.put(`/api/agent/demandes-adhesion/${demande.id}/rejeter`, null, {
            params: {
              agentId: this.agentId,
              justificatif: justificatif.trim(),
            },
          });

          Swal.fire({
            title: 'Succès',
            text: "Demande d'adhésion rejetée. Le justificatif a été envoyé au client.",
            icon: 'success',
            confirmButtonColor: '#10b981',
          });

          await this.loadDashboardData();
        } catch (error) {
          console.error('Erreur rejet adhésion:', error);
          Swal.fire({
            title: 'Erreur',
            text: 'Erreur lors du rejet',
            icon: 'error',
            confirmButtonColor: '#ef4444',
          });
        }
      }
    },
    async demanderSuppression(tontine) {
      const { value: motif } = await Swal.fire({
        title: `Demander la suppression de ${tontine.nom}`,
        text: 'Motif de la demande de suppression:',
        input: 'textarea',
        inputPlaceholder: 'Indiquez le motif...',
        showCancelButton: true,
        confirmButtonText: 'Envoyer la demande',
        cancelButtonText: 'Annuler',
        confirmButtonColor: '#f59e0b',
        inputValidator: value => {
          if (!value) {
            return 'Vous devez indiquer un motif !';
          }
        },
      });

      if (motif) {
        try {
          await axios.post(`/api/tontines/${tontine.id}/demander-suppression`, null, {
            params: {
              motif: motif,
            },
          });

          Swal.fire({
            title: 'Succès',
            text: 'Demande de suppression envoyée au gérant',
            icon: 'success',
            confirmButtonColor: '#10b981',
          });

          await this.loadDashboardData();
        } catch (error) {
          console.error('Erreur demande suppression:', error);
          Swal.fire({
            title: 'Erreur',
            text: 'Erreur lors de la demande de suppression',
            icon: 'error',
            confirmButtonColor: '#ef4444',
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
      this.$router.push('/transaction/new');
    },
    showWithdrawalModal() {
      this.$router.push('/transaction/new');
    },
    showClientModal() {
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
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  font-family: 'Inter', 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.main-content {
  flex-grow: 1;
  margin-left: 280px;
  padding: 2rem;
  background: transparent;
}

/* Header amélioré */
.dashboard-header {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 50%);
  border-radius: 16px;
  padding: 2rem;
  margin-bottom: 2rem;
  position: relative;
  overflow: hidden;
  box-shadow: 0 10px 25px rgba(37, 99, 235, 0.2);
}

.header-content {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 1.5rem;
}

.welcome-title {
  color: #ffffff;
  font-weight: 700;
  margin-bottom: 0.5rem;
  font-size: 2rem;
}

.welcome-title .highlight {
  color: #f59e0b;
  text-shadow: 0 2px 4px rgba(245, 158, 11, 0.3);
}

.subtitle {
  color: rgba(255, 255, 255, 0.9);
  font-size: 1.1rem;
  margin: 0;
}

.quick-actions {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.action-btn {
  border-radius: 12px;
  padding: 0.75rem 1.5rem;
  font-weight: 600;
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.action-btn.primary {
  background: linear-gradient(135deg, #f59e0b 0%, #f97316 100%);
  color: white;
}

.action-btn.secondary {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.action-btn.success {
  background: transparent;
  color: white;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.2);
}

.btn-content {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-icon {
  font-size: 1rem;
}

/* Décoration header */
.header-decoration {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  overflow: hidden;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 120px;
  height: 120px;
  top: -40px;
  right: -40px;
}

.circle-2 {
  width: 80px;
  height: 80px;
  bottom: -20px;
  right: 100px;
}

.circle-3 {
  width: 60px;
  height: 60px;
  bottom: 40px;
  right: 200px;
}

/* Loader amélioré */
.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.loader-wrapper {
  text-align: center;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #dbeafe;
  border-top: 4px solid #0e2f45;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.loading-text {
  color: #6b7280;
  font-weight: 500;
}

/* Cartes de statistiques */
.stats-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 1.5rem;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  opacity: 0.05;
}

.stat-card.clients-card .stat-background {
  background: #0e2f45;
}

.stat-card.loans-card .stat-background {
  background: #f59e0b;
}

.stat-card.adhesion-card .stat-background {
  background: #10b981;
}

.stat-card.tontines-card .stat-background {
  background: #3b82f6;
}

.wave {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 30px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
}

.stat-content {
  position: relative;
  z-index: 2;
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.stat-header h3 {
  font-size: 0.9rem;
  font-weight: 600;
  color: #6b7280;
  margin: 0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-title-icon {
  font-size: 1.2rem;
  opacity: 0.7;
}

.stat-card.clients-card .stat-title-icon {
  color: #2563eb;
}

.stat-card.loans-card .stat-title-icon {
  color: #f59e0b;
}

.stat-card.adhesion-card .stat-title-icon {
  color: #10b981;
}

.stat-card.tontines-card .stat-title-icon {
  color: #3b82f6;
}

.stat-value {
  font-size: 2.5rem;
  font-weight: 800;
  margin: 0.5rem 0;
  line-height: 1;
}

.stat-card.clients-card .stat-value {
  color: #2563eb;
}

.stat-card.loans-card .stat-value {
  color: #f59e0b;
}

.stat-card.adhesion-card .stat-value {
  color: #10b981;
}

.stat-card.tontines-card .stat-value {
  color: #3b82f6;
}

.stat-footer {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-top: 1rem;
}

.footer-icon {
  font-size: 0.8rem;
  opacity: 0.7;
}

.stat-detail {
  font-size: 0.85rem;
  color: #6b7280;
  font-weight: 500;
}

.stat-badge {
  position: absolute;
  top: 1rem;
  right: 1rem;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.9);
  color: #374151;
  font-size: 0.8rem;
  transition: all 0.3s ease;
}

.stat-card:hover .stat-badge {
  transform: translateX(3px);
}

/* Section des graphiques */
.charts-container {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

@media (max-width: 1200px) {
  .charts-container {
    grid-template-columns: 1fr;
  }
}

/* Cartes personnalisées */
.custom-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.main-chart {
  background: #ffffff;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.chart-title {
  color: #374151;
  margin: 0;
  font-size: 1.3rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.title-icon {
  color: #2563eb;
}

.notification-badge {
  background: #f59e0b;
  border-radius: 20px;
  padding: 0.35rem 0.75rem;
  font-weight: 600;
}

/* Tabs personnalisées */
.custom-tabs {
  border: none;
}

.custom-tab .tab-title-content {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  font-weight: 600;
}

.tab-icon {
  font-size: 0.9rem;
  opacity: 0.8;
}

/* Tables personnalisées */
.table-container {
  border-radius: 12px;
  overflow: hidden;
}

.custom-table {
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.custom-thead {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 50%);
}

.custom-thead th {
  color: white;
  font-weight: 600;
  border: none;
  padding: 1rem;
}

.custom-table td {
  padding: 1rem;
  vertical-align: middle;
  border-color: rgba(0, 0, 0, 0.05);
}

.amount-value {
  font-weight: 700;
  color: #2563eb;
}

.date-value {
  color: #6b7280;
  font-weight: 500;
}

.action-buttons {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.action-btn.approve {
  background: #db7815;
  border: none;
  border-radius: 8px;
  font-weight: 500;
}

.action-btn.reject {
  border-color: #3d0ced;
  color: #e4820a;
  border-radius: 8px;
  font-weight: 500;
}

.action-btn.delete {
  background: #0e0b1d;
  border: none;
  border-radius: 8px;
  font-weight: 500;
}

/* États vides */
.empty-state {
  text-align: center;
  padding: 3rem 2rem;
  color: #6b7280;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.empty-text {
  font-size: 1.1rem;
  margin: 0;
  font-weight: 500;
}

/* Accès rapide */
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
  padding: 1.5rem 1rem;
  border-radius: 12px;
  background: #f3f4f6;
  border: 2px solid transparent;
  transition: all 0.3s ease;
  cursor: pointer;
  text-decoration: none;
  color: inherit;
}

.quick-access-item:hover {
  background: #ffffff;
  border-color: #2563eb;
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(37, 99, 235, 0.15);
}

.access-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 1rem;
  font-size: 1.5rem;
}

.access-icon.clients {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  color: white;
}

.access-icon.transactions {
  background: linear-gradient(135deg, #f59e0b 0%, #f97316 100%);
  color: white;
}

.access-icon.tontines {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
  color: white;
}

.access-icon.loans {
  background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%);
  color: white;
}

.quick-access-item span {
  font-weight: 600;
  color: #374151;
  text-align: center;
}

/* Liste des tontines */
.tontines-list {
  max-height: 300px;
  overflow-y: auto;
  margin-bottom: 1rem;
}

.tontine-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  border-radius: 12px;
  background: #f3f4f6;
  margin-bottom: 0.75rem;
  transition: all 0.3s ease;
}

.tontine-item:hover {
  background: #dbeafe;
  transform: translateX(5px);
}

.tontine-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1rem;
}

.tontine-info {
  flex-grow: 1;
}

.tontine-name {
  margin: 0;
  font-weight: 600;
  color: #374151;
}

.tontine-detail {
  color: #6b7280;
  font-size: 0.85rem;
}

.tontine-actions {
  display: flex;
  gap: 0.5rem;
}

.view-btn,
.delete-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.view-btn {
  background: #dbeafe;
  color: #0e2f45;
}

.view-btn:hover {
  background: #2563eb;
  color: white;
}

.delete-btn {
  background: #fef2f2;
  color: #31314f;
}

.delete-btn:hover {
  background: #2e2e75;
  color: white;
}

.empty-tontines {
  text-align: center;
  padding: 2rem;
  color: #6b7280;
}

.view-all-btn {
  width: 100%;
  padding: 0.75rem;
  background: transparent;
  border: 2px solid #dbeafe;
  color: #0e2f45;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.view-all-btn:hover {
  background: #dbeafe;
  transform: translateY(-2px);
}

.count-badge {
  background: #f59e0b;
  border-radius: 20px;
  padding: 0.35rem 0.75rem;
  font-weight: 600;
}

/* Responsive */
@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    padding: 1rem;
  }

  .header-content {
    flex-direction: column;
  }

  .quick-actions {
    width: 100%;
    justify-content: center;
  }

  .stats-summary {
    grid-template-columns: 1fr;
  }

  .quick-access-grid {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    flex-direction: column;
  }
}
</style>
