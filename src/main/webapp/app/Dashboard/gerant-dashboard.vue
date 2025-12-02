<!-- src/pages/dashboard/dashboard-gerant.vue -->
<template>
  <div class="dashboard-gerant">
    <SidebarGerant />

    <div class="main-content">
      <!-- Header amélioré -->
      <header class="dashboard-header">
        <div class="header-content">
          <div class="welcome-section">
            <h1 class="welcome-title">Tableau de bord <span class="highlight">Gérant</span></h1>
            <p class="subtitle">Gestion complète de votre organisation</p>
          </div>
          <div class="header-stats">
            <div class="header-stat">
              <div class="stat-value">{{ totalOrganisation }}</div>
              <div class="stat-label">Éléments totaux</div>
            </div>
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
          <p class="loading-text">Chargement des données de gestion...</p>
        </div>
      </div>

      <!-- Contenu principal -->
      <div v-else class="dashboard-content">
        <!-- Cartes de statistiques -->
        <div class="stats-summary">
          <div class="stat-card tontines-card clickable" @click="navigateTo('/tontine')">
            <div class="stat-background">
              <div class="wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-header">
                <h3>Tontines totales</h3>
              </div>
              <p class="stat-value">{{ tontines.length }}</p>
              <div class="stat-footer">
                <span class="stat-detail">Tontines actives</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-arrow-right"></i>
            </div>
          </div>

          <div class="stat-card agents-card clickable" @click="navigateTo('/agent')">
            <div class="stat-background">
              <div class="wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-header">
                <h3>Agents total</h3>
              </div>
              <p class="stat-value">{{ agents.length }}</p>
              <div class="stat-footer">
                <span class="stat-detail">Agents actifs</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-arrow-right"></i>
            </div>
          </div>

          <div class="stat-card clients-card clickable" @click="navigateTo('/client')">
            <div class="stat-background">
              <div class="wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-header">
                <h3>Clients total</h3>
              </div>
              <p class="stat-value">{{ clients.length }}</p>
              <div class="stat-footer">
                <span class="stat-detail">Clients enregistrés</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-arrow-right"></i>
            </div>
          </div>

          <div class="stat-card agences-card clickable" @click="navigateTo('/agence')">
            <div class="stat-background">
              <div class="wave"></div>
            </div>
            <div class="stat-content">
              <div class="stat-header">
                <h3>Agences total</h3>
              </div>
              <p class="stat-value">{{ agences.length }}</p>
              <div class="stat-footer">
                <span class="stat-detail">Agences gérées</span>
              </div>
            </div>
            <div class="stat-badge">
              <i class="fas fa-arrow-right"></i>
            </div>
          </div>
        </div>

        <!-- Section des demandes et historique -->
        <div class="charts-container">
          <!-- Section principale des demandes -->
          <div class="main-chart">
            <div class="chart-header">
              <h3 class="chart-title">Centre de décision</h3>
              <div class="chart-actions">
                <b-badge variant="warning" class="notification-badge"> {{ totalDemandesEnAttente }} en attente </b-badge>
              </div>
            </div>

            <b-tabs content-class="mt-3 custom-tabs" fill>
              <b-tab class="custom-tab">
                <template #title>
                  <div class="tab-title-content">
                    <i class="fas fa-trash-alt tab-icon"></i>
                    <span>Suppressions ({{ demandesSuppression.length }})</span>
                  </div>
                </template>
                <div class="table-container">
                  <div v-if="demandesSuppression && demandesSuppression.length > 0">
                    <table class="table table-striped table-hover custom-table">
                      <thead class="custom-thead">
                        <tr>
                          <th>Tontine</th>
                          <th>Motif</th>
                          <th>Date demande</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="demande in demandesSuppression" :key="demande.id">
                          <td>{{ demande.nom || '-' }}</td>
                          <td>{{ demande.motifDemandeSuppression || '-' }}</td>
                          <td>
                            <span class="date-value">{{ formatDate(demande.dateDemandeSuppression) }}</span>
                          </td>
                          <td>
                            <div class="action-buttons">
                              <b-button size="sm" variant="success" @click="approuverSuppression(demande)" class="action-btn approve">
                                <i class="fas fa-check"></i> Approuver
                              </b-button>
                              <b-button size="sm" variant="outline-danger" @click="rejeterSuppression(demande)" class="action-btn reject">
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
                    <p class="empty-text">Aucune demande de suppression en attente</p>
                  </div>
                </div>
              </b-tab>

              <b-tab class="custom-tab">
                <template #title>
                  <div class="tab-title-content">
                    <i class="fas fa-edit tab-icon"></i>
                    <span>Modifications ({{ demandesModification.length }})</span>
                  </div>
                </template>
                <div class="table-container">
                  <div v-if="demandesModification && demandesModification.length > 0">
                    <table class="table table-striped table-hover custom-table">
                      <thead class="custom-thead">
                        <tr>
                          <th>Tontine</th>
                          <th>Motif</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="demande in demandesModification" :key="demande.id">
                          <td>{{ demande.tontine?.nom || '-' }}</td>
                          <td>{{ demande.motif || '-' }}</td>
                          <td>
                            <div class="action-buttons">
                              <b-button size="sm" variant="success" @click="traiterModification(demande, true)" class="action-btn approve">
                                <i class="fas fa-check"></i> Approuver
                              </b-button>
                              <b-button
                                size="sm"
                                variant="outline-danger"
                                @click="traiterModification(demande, false)"
                                class="action-btn reject"
                              >
                                <i class="fas fa-times"></i> Rejeter
                              </b-button>
                            </div>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <div v-else class="empty-state">
                    <i class="fas fa-edit empty-icon"></i>
                    <p class="empty-text">Aucune demande de modification en attente</p>
                  </div>
                </div>
              </b-tab>

              <b-tab class="custom-tab">
                <template #title>
                  <div class="tab-title-content">
                    <i class="fas fa-user-slash tab-icon"></i>
                    <span>Désactivations ({{ demandesDesactivation.length }})</span>
                  </div>
                </template>
                <div class="table-container">
                  <div v-if="demandesDesactivation && demandesDesactivation.length > 0">
                    <table class="table table-striped table-hover custom-table">
                      <thead class="custom-thead">
                        <tr>
                          <th>Client</th>
                          <th>Motif</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="demande in demandesDesactivation" :key="demande.id">
                          <td>{{ demande.client?.nom || '-' }}</td>
                          <td>{{ demande.motif || '-' }}</td>
                          <td>
                            <div class="action-buttons">
                              <b-button size="sm" variant="success" @click="traiterDesactivation(demande, true)" class="action-btn approve">
                                <i class="fas fa-check"></i> Approuver
                              </b-button>
                              <b-button
                                size="sm"
                                variant="outline-danger"
                                @click="traiterDesactivation(demande, false)"
                                class="action-btn reject"
                              >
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
                    <p class="empty-text">Aucune demande de désactivation en attente</p>
                  </div>
                </div>
              </b-tab>

              <b-tab class="custom-tab">
                <template #title>
                  <div class="tab-title-content">
                    <i class="fas fa-history tab-icon"></i>
                    <span>Historique ({{ historiqueSuppressions.length }})</span>
                  </div>
                </template>
                <div class="table-container">
                  <div v-if="historiqueSuppressions && historiqueSuppressions.length > 0">
                    <table class="table table-striped table-hover custom-table">
                      <thead class="custom-thead">
                        <tr>
                          <th>Type</th>
                          <th>Nom</th>
                          <th>Détails</th>
                          <th>Agent demandeur</th>
                          <th>Motif</th>
                          <th>Date suppression</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="item in historiqueSuppressions" :key="item.id">
                          <td>{{ item.typeEntite || '-' }}</td>
                          <td>{{ item.nomEntite || '-' }}</td>
                          <td>
                            <span class="details-value">{{ item.detailsEntite || '-' }}</span>
                          </td>
                          <td>{{ item.agentDemandeur?.nom || '-' }}</td>
                          <td>{{ item.motifSuppression || '-' }}</td>
                          <td>
                            <span class="date-value">{{ formatDate(item.dateSuppression) }}</span>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <div v-else class="empty-state">
                    <i class="fas fa-history empty-icon"></i>
                    <p class="empty-text">Aucun historique de suppression</p>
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
                <button class="quick-access-item" @click="navigateTo('/tontine')">
                  <span>Gestion Tontines</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/agent')">
                  <span>Gestion Agents</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/client')">
                  <span>Gestion Clients</span>
                </button>
                <button class="quick-access-item" @click="navigateTo('/agence')">
                  <span>Gestion Agences</span>
                </button>
              </div>
            </div>

            <!-- Tontines récentes -->
            <div class="recent-tontines-card custom-card">
              <div class="card-header">
                <div class="card-header-flex">
                  <h3 class="card-title">Tontines récentes</h3>
                  <b-badge variant="primary" class="count-badge">{{ tontines.length }}</b-badge>
                </div>
              </div>
              <div class="tontines-list">
                <div v-for="tontine in tontines.slice(0, 5)" :key="tontine.id" class="tontine-item">
                  <div class="tontine-avatar">
                    <i class="fas fa-piggy-bank" :class="tontine.actif ? 'active' : 'inactive'"></i>
                  </div>
                  <div class="tontine-info">
                    <p class="tontine-name">{{ tontine.nom }}</p>
                    <div class="tontine-meta">
                      <b-badge :variant="tontine.actif ? 'success' : 'secondary'" class="status-badge">
                        {{ tontine.actif ? 'Active' : 'Inactive' }}
                      </b-badge>
                      <small class="tontine-detail">
                        {{ tontine.montantPeriodique ? formatCurrency(tontine.montantPeriodique) : '-' }}
                      </small>
                    </div>
                  </div>
                  <button class="view-btn" @click="navigateTo(`/tontine/${tontine.id}/view`)" title="Voir détails">
                    <i class="fas fa-eye"></i>
                  </button>
                </div>
                <div v-if="tontines.length === 0" class="empty-tontines">
                  <i class="fas fa-piggy-bank empty-icon"></i>
                  <p class="empty-text">Aucune tontine créée</p>
                </div>
              </div>
              <button v-if="tontines.length > 5" class="view-all-btn" @click="navigateTo('/tontine')">
                Voir toutes les tontines
                <i class="fas fa-arrow-right"></i>
              </button>
            </div>

            <!-- Statistiques rapides 
            <div class="quick-stats-card custom-card">
              <div class="card-header">
                <h3 class="card-title">
                  <i class="fas fa-chart-pie title-icon"></i>
                  Aperçu global
                </h3>
              </div>
              <div class="quick-stats">
                <div class="quick-stat">
                  <div class="stat-icon-container blue">
                    <i class="fas fa-piggy-bank"></i>
                  </div>
                  <div class="stat-info">
                    <div class="stat-number">{{ tontines.length }}</div>
                    <div class="stat-label">Tontines</div>
                  </div>
                </div>
                <div class="quick-stat">
                  <div class="stat-icon-container orange">
                    <i class="fas fa-user-tie"></i>
                  </div>
                  <div class="stat-info">
                    <div class="stat-number">{{ agents.length }}</div>
                    <div class="stat-label">Agents</div>
                  </div>
                </div>
                <div class="quick-stat">
                  <div class="stat-icon-container green">
                    <i class="fas fa-users"></i>
                  </div>
                  <div class="stat-info">
                    <div class="stat-number">{{ clients.length }}</div>
                    <div class="stat-label">Clients</div>
                  </div>
                </div>
                <div class="quick-stat">
                  <div class="stat-icon-container purple">
                    <i class="fas fa-building"></i>
                  </div>
                  <div class="stat-info">
                    <div class="stat-number">{{ agences.length }}</div>
                    <div class="stat-label">Agences</div>
                  </div>
                </div>
              </div>
            </div>-->
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';
import axios from 'axios';
import Swal from 'sweetalert2';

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
        { key: 'nom', label: 'Tontine', sortable: true },
        { key: 'motifDemandeSuppression', label: 'Motif' },
        { key: 'dateDemandeSuppression', label: 'Date demande', sortable: true },
        { key: 'actions', label: 'Actions' },
      ],
      historiqueFields: [
        { key: 'typeEntite', label: 'Type', sortable: true },
        { key: 'nomEntite', label: 'Nom', sortable: true },
        { key: 'detailsEntite', label: 'Détails' },
        { key: 'agentDemandeur.nom', label: 'Agent demandeur', sortable: true },
        { key: 'motifSuppression', label: 'Motif' },
        { key: 'dateSuppression', label: 'Date suppression', sortable: true },
      ],
      modificationFields: [
        { key: 'tontine.nom', label: 'Tontine', sortable: true },
        { key: 'motif', label: 'Motif' },
        { key: 'actions', label: 'Actions' },
      ],
      desactivationFields: [
        { key: 'client.nom', label: 'Client', sortable: true },
        { key: 'motif', label: 'Motif' },
        { key: 'actions', label: 'Actions' },
      ],
    };
  },
  computed: {
    totalDemandesEnAttente() {
      return this.demandesSuppression.length + this.demandesModification.length + this.demandesDesactivation.length;
    },
    totalOrganisation() {
      return this.tontines.length + this.agents.length + this.clients.length + this.agences.length;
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
      const confirmed = await this.$bvModal.msgBoxConfirm(
        `Êtes-vous sûr de vouloir approuver la suppression de "${tontine.nom}" ?\n\nCette action est irréversible.`,
        {
          title: 'Confirmation de suppression',
          okTitle: 'Approuver la suppression',
          cancelTitle: 'Annuler',
          okVariant: 'danger',
        },
      );

      if (confirmed) {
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
      }
    },
    async rejeterSuppression(tontine) {
      const { value: motifRefus } = await Swal.fire({
        title: `Refuser la suppression de ${tontine.nom}`,
        text: 'Veuillez indiquer le motif du refus :',
        input: 'textarea',
        inputPlaceholder: 'Motif du refus...',
        showCancelButton: true,
        confirmButtonText: 'Confirmer le refus',
        cancelButtonText: 'Annuler',
        confirmButtonColor: '#f59e0b',
        inputValidator: value => {
          if (!value) {
            return 'Vous devez indiquer un motif !';
          }
        },
      });

      if (motifRefus) {
        try {
          await axios.post(`/api/tontines/${tontine.id}/refuser-suppression`, null, {
            params: { motifRefus },
          });
          Swal.fire({
            title: 'Succès',
            text: 'Demande de suppression refusée',
            icon: 'success',
            confirmButtonColor: '#10b981',
          });
          await this.loadDashboardData();
        } catch (error) {
          console.error('Erreur rejet suppression:', error);
          Swal.fire({
            title: 'Erreur',
            text: 'Erreur lors du rejet de la suppression',
            icon: 'error',
            confirmButtonColor: '#ef4444',
          });
        }
      }
    },
    async traiterModification(demande, approuve) {
      const action = approuve ? 'approuver' : 'rejeter';
      const confirmed = await this.$bvModal.msgBoxConfirm(`Êtes-vous sûr de vouloir ${action} cette demande de modification ?`, {
        title: 'Confirmation',
        okTitle: approuve ? 'Approuver' : 'Rejeter',
        cancelTitle: 'Annuler',
        okVariant: approuve ? 'success' : 'danger',
      });

      if (confirmed) {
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
      }
    },
    async traiterDesactivation(demande, approuve) {
      const action = approuve ? 'approuver' : 'rejeter';
      const confirmed = await this.$bvModal.msgBoxConfirm(`Êtes-vous sûr de vouloir ${action} cette demande de désactivation ?`, {
        title: 'Confirmation',
        okTitle: approuve ? 'Approuver' : 'Rejeter',
        cancelTitle: 'Annuler',
        okVariant: approuve ? 'success' : 'danger',
      });

      if (confirmed) {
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
  align-items: center;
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

.header-stats {
  display: flex;
  align-items: center;
}

.header-stat {
  text-align: center;
  padding: 1rem;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  backdrop-filter: blur(10px);
}

.header-stat .stat-value {
  font-size: 2rem;
  font-weight: 800;
  color: #ffffff;
  margin-bottom: 0.25rem;
}

.header-stat .stat-label {
  color: rgba(255, 255, 255, 0.9);
  font-size: 0.9rem;
  font-weight: 500;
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
  border-top: 4px solid #2563eb;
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

.stat-card.tontines-card .stat-background {
  background: #2563eb;
}

.stat-card.agents-card .stat-background {
  background: #f59e0b;
}

.stat-card.clients-card .stat-background {
  background: #10b981;
}

.stat-card.agences-card .stat-background {
  background: #8b5cf6;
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

.stat-card.tontines-card .stat-title-icon {
  color: #2563eb;
}

.stat-card.agents-card .stat-title-icon {
  color: #f59e0b;
}

.stat-card.clients-card .stat-title-icon {
  color: #10b981;
}

.stat-card.agences-card .stat-title-icon {
  color: #8b5cf6;
}

.stat-value {
  font-size: 2.5rem;
  font-weight: 800;
  margin: 0.5rem 0;
  line-height: 1;
}

.stat-card.tontines-card .stat-value {
  color: #2563eb;
}

.stat-card.agents-card .stat-value {
  color: #f59e0b;
}

.stat-card.clients-card .stat-value {
  color: #10b981;
}

.stat-card.agences-card .stat-value {
  color: #8b5cf6;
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
  background: linear-gradient(135deg, #0e2f45 0%, #133f5d 100%);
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

.date-value {
  color: #6b7280;
  font-weight: 500;
}

.details-value {
  color: #6b7280;
  font-size: 0.9rem;
}

.action-buttons {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.action-btn.approve {
  background: #10b981;
  border: none;
  border-radius: 8px;
  font-weight: 500;
}

.action-btn.reject {
  border-color: #ef4444;
  color: #ef4444;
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
  color: white;
}

.access-icon.tontines {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
}

.access-icon.agents {
  background: linear-gradient(135deg, #f59e0b 0%, #f97316 100%);
}

.access-icon.clients {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
}

.access-icon.agences {
  background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%);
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
  background: #dbeafe;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #2563eb;
  font-size: 1rem;
}

.tontine-avatar .active {
  color: #10b981;
}

.tontine-avatar .inactive {
  color: #6b7280;
}

.tontine-info {
  flex-grow: 1;
}

.tontine-name {
  margin: 0;
  font-weight: 600;
  color: #374151;
}

.tontine-meta {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-top: 0.25rem;
}

.status-badge {
  font-size: 0.7rem;
  padding: 0.25rem 0.5rem;
}

.tontine-detail {
  color: #6b7280;
  font-size: 0.85rem;
}

.view-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #dbeafe;
  color: #2563eb;
}

.view-btn:hover {
  background: #2563eb;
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
  color: #2563eb;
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

/* Statistiques rapides */
.quick-stats {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.quick-stat {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  border-radius: 12px;
  background: #f3f4f6;
  transition: all 0.3s ease;
}

.quick-stat:hover {
  background: #dbeafe;
  transform: translateX(5px);
}

.stat-icon-container {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  color: white;
}

.stat-icon-container.blue {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
}

.stat-icon-container.orange {
  background: linear-gradient(135deg, #f59e0b 0%, #f97316 100%);
}

.stat-icon-container.green {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
}

.stat-icon-container.purple {
  background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%);
}

.stat-info {
  flex-grow: 1;
}

.stat-number {
  font-size: 1.5rem;
  font-weight: 700;
  color: #374151;
  line-height: 1;
}

.stat-label {
  font-size: 0.9rem;
  color: #6b7280;
  font-weight: 500;
}

/* Responsive */
@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    padding: 1rem;
  }

  .header-content {
    flex-direction: column;
    text-align: center;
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

  .tontine-meta {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
