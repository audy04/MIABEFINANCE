<template>
  <div class="client-dashboard">
    <div class="main-content">
      <header class="dashboard-header">
        <div class="welcome-section">
          <h2>
            Bonjour, <span class="highlight">{{ dashboardData.prenoms }} {{ dashboardData.nom }}</span> !
          </h2>
          <p class="subtitle">Votre tableau de bord financier</p>
        </div>
        <div v-if="dashboardData.solde !== undefined" class="account-info">
          <div class="account-balance">
            <span>Solde actuel</span>
            <h3>{{ formatCurrency(dashboardData.solde || 0) }}</h3>
          </div>
          <div class="account-number">
            <span>Email</span>
            <p>{{ dashboardData.email }}</p>
          </div>
        </div>
      </header>

      <div v-if="loading" class="text-center">
        <b-spinner label="Chargement..."></b-spinner>
      </div>

      <div v-else-if="!dashboardData.clientId" class="alert alert-warning">
        <h4>Aucune donnée de compte disponible</h4>
        <p>Veuillez contacter votre agent pour plus d'informations.</p>
      </div>

      <div v-else>
        <div class="stats-summary">
          <!-- Carte Tontines inscrites -->
          <div class="stat-card balance-card clickable" @click="scrollToMesTontines">
            <div class="stat-content">
              <h3><i class="fas fa-piggy-bank"></i> Mes Tontines</h3>
              <p class="stat-value">{{ dashboardData.nombreTontinesInscrit || 0 }}</p>
              <span class="stat-detail">Tontines auxquelles vous participez</span>
            </div>
          </div>

          <!-- Carte Tontines disponibles -->
          <div class="stat-card deposits-card clickable" @click="scrollToTontinesDisponibles">
            <div class="stat-content">
              <h3><i class="fas fa-search"></i> Tontines disponibles</h3>
              <p class="stat-value">{{ dashboardData.tontinesDisponibles?.length || 0 }}</p>
              <span class="stat-detail">Tontines ouvertes aux inscriptions</span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-plus-circle"></i>
            </div>
          </div>

          <!-- Carte Demandes en attente -->
          <div class="stat-card loans-card clickable" @click="scrollToTontinesDisponibles">
            <div class="stat-content">
              <h3><i class="fas fa-clock"></i> Demandes en attente</h3>
              <p class="stat-value">{{ dashboardData.nombreDemandesEnAttente || 0 }}</p>
              <span class="stat-detail">Demandes d'adhésion en cours</span>
            </div>
          </div>

          <!-- Carte Prêts -->
          <div class="stat-card pret-card clickable" @click="scrollToMesPrets">
            <div class="stat-content">
              <h3><i class="fas fa-hand-holding-usd"></i> Mes Prêts</h3>
              <p class="stat-value">{{ dashboardData.mesPrets?.length || 0 }}</p>
              <span class="stat-detail">{{ dashboardData.nombrePretsEnAttente || 0 }} en attente</span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-file-invoice-dollar"></i>
            </div>
          </div>

          <!-- Carte Statut -->
          <div class="stat-card blue-light">
            <div class="stat-content">
              <h3><i class="fas fa-check-circle"></i> Statut du compte</h3>
              <p class="stat-value">Actif</p>
              <span class="stat-detail">Compte en règle</span>
            </div>
            <div class="stat-icon">
              <i class="fas fa-user-check"></i>
            </div>
          </div>
        </div>

        <!-- Mes demandes d'adhésion -->
        <div v-if="dashboardData.mesDemandesAdhesion && dashboardData.mesDemandesAdhesion.length > 0" class="tontines-section">
          <h3>Mes demandes d'adhésion</h3>
          <div class="demandes-grid">
            <div v-for="demande in dashboardData.mesDemandesAdhesion" :key="demande.id" class="demande-card">
              <div class="demande-header">
                <h4>{{ demande.tontine?.nom || 'Tontine inconnue' }}</h4>
                <b-badge :variant="getStatutVariant(demande.statut)">
                  {{ formatStatut(demande.statut) }}
                </b-badge>
              </div>
              <div class="demande-body">
                <p><strong>Date de demande:</strong> {{ formatDate(demande.dateDemande) }}</p>
                <p v-if="demande.dateTraitement"><strong>Date de traitement:</strong> {{ formatDate(demande.dateTraitement) }}</p>
                <p v-if="demande.agentTraitant">
                  <strong>Agent:</strong> {{ demande.agentTraitant.nom }} {{ demande.agentTraitant.prenoms }}
                </p>
                <div v-if="demande.statut === 'REJETEE' && demande.justificatif" class="justificatif-box">
                  <p class="justificatif-label">
                    <strong><i class="fas fa-info-circle"></i> Motif du rejet:</strong>
                  </p>
                  <p class="justificatif-text">{{ demande.justificatif }}</p>
                </div>
                <div v-if="demande.statut === 'APPROUVEE'" class="approval-message">
                  <i class="fas fa-check-circle"></i> Votre demande a été approuvée ! Vous êtes maintenant membre de cette tontine.
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Tontines disponibles -->
        <div class="tontines-section" ref="tontinesDisponiblesSection">
          <h3>Tontines disponibles</h3>
          <div v-if="dashboardData.tontinesDisponibles && dashboardData.tontinesDisponibles.length > 0" class="tontines-grid">
            <div v-for="tontine in dashboardData.tontinesDisponibles" :key="tontine.id" class="tontine-card">
              <div class="tontine-header">
                <h4>{{ tontine.nom }}</h4>
                <b-badge variant="info"> {{ tontine.placesDisponibles }} places </b-badge>
              </div>
              <div class="tontine-body">
                <p><strong>Cotisation:</strong> {{ formatCurrency(tontine.montantCotisation || 0) }}</p>
                <p><strong>Fréquence:</strong> {{ formatFrequence(tontine.frequence) }}</p>
                <p><strong>Agence:</strong> {{ tontine.nomAgence }}</p>
                <p v-if="tontine.dateDebut"><strong>Début:</strong> {{ formatDate(tontine.dateDebut) }}</p>
                <p v-if="tontine.description" class="tontine-description">{{ tontine.description }}</p>
              </div>
              <button
                class="join-btn"
                :class="{ 'btn-pending': tontine.demandeEnAttente }"
                @click="demanderAdhesion(tontine)"
                :disabled="demandeEnCours || tontine.demandeEnAttente"
              >
                <i v-if="!tontine.demandeEnAttente" class="fas fa-user-plus mr-1"></i>
                <i v-else class="fas fa-clock mr-1"></i>
                {{ tontine.demandeEnAttente ? 'Traitement en cours' : 'Demander à rejoindre' }}
              </button>
            </div>
          </div>
          <div v-else class="empty-state">
            <i class="fas fa-search empty-icon"></i>
            <p>Aucune tontine disponible pour le moment</p>
          </div>
        </div>

        <!-- Mes Tontines -->
        <div class="tontines-section" ref="mesTontinesSection">
          <h3>Mes Tontines</h3>
          <div v-if="dashboardData.mesTontines && dashboardData.mesTontines.length > 0" class="tontines-grid">
            <div v-for="tontine in dashboardData.mesTontines" :key="tontine.id" class="tontine-card my-tontine">
              <div class="tontine-header">
                <h4>{{ tontine.nom }}</h4>
                <b-badge :variant="tontine.actif ? 'success' : 'secondary'">
                  {{ tontine.actif ? 'Actif' : 'Inactif' }}
                </b-badge>
              </div>
              <div class="tontine-body">
                <p><strong>Cotisation:</strong> {{ formatCurrency(tontine.montantCotisation || 0) }}</p>
                <p><strong>Fréquence:</strong> {{ formatFrequence(tontine.frequence) }}</p>
              </div>
              <button class="view-details-btn" @click="navigateTo(`/tontine/${tontine.id}/view`)">
                <i class="fas fa-eye mr-1"></i> Détails
              </button>
            </div>
          </div>
          <div v-else class="empty-state">
            <i class="fas fa-piggy-bank empty-icon"></i>
            <p>Vous ne participez à aucune tontine pour le moment</p>
          </div>
        </div>

        <!-- Mes Prêts -->
        <div class="tontines-section" ref="mesPretSection">
          <div class="d-flex justify-content-between align-items-center mb-3">
            <h3 class="mb-0">Mes Prêts</h3>
            <button class="btn btn-success btn-sm" @click="navigateTo('/pret/new')">
              <i class="fas fa-plus mr-1"></i>
              Effectuer une demande
            </button>
          </div>
          <div v-if="dashboardData.mesPrets && dashboardData.mesPrets.length > 0" class="demandes-grid">
            <div v-for="pret in dashboardData.mesPrets" :key="pret.id" class="demande-card pret-item">
              <div class="demande-header">
                <h4>Prêt de {{ formatCurrency(pret.montant || 0) }}</h4>
                <b-badge :variant="getPretStatutVariant(pret.statut)">
                  {{ formatPretStatut(pret.statut) }}
                </b-badge>
              </div>
              <div class="demande-body">
                <p><strong>Date de demande:</strong> {{ formatDate(pret.datedemande) }}</p>
                <p><strong>Durée:</strong> {{ pret.duree }} mois</p>
                <p><strong>Taux d'intérêt:</strong> {{ pret.tauxInteret }}%</p>
                <p><strong>Raison:</strong> {{ pret.raison }}</p>
                <div v-if="pret.statut === 'REJETE' && pret.justification" class="justificatif-box">
                  <p class="justificatif-label">
                    <strong><i class="fas fa-info-circle"></i> Motif du rejet:</strong>
                  </p>
                  <p class="justificatif-text">{{ pret.justification }}</p>
                </div>
                <div v-if="pret.statut === 'APPROUVE' && pret.justification" class="approval-message">
                  <i class="fas fa-check-circle"></i> Votre demande de prêt a été approuvée !
                  <div class="mt-2 p-2 bg-white rounded" style="border-left: 3px solid #28a745">
                    <small style="white-space: pre-line">{{ pret.justification }}</small>
                  </div>
                </div>
              </div>
              <button class="view-details-btn" @click="navigateTo(`/pret/${pret.id}/view-client`)">
                <i class="fas fa-eye mr-1"></i> Voir les détails
              </button>
            </div>
          </div>
          <div v-else class="empty-state">
            <i class="fas fa-hand-holding-usd empty-icon"></i>
            <p>Vous n'avez aucune demande de prêt pour le moment</p>
            <button class="btn btn-success" @click="navigateTo('/pret/new')">
              <i class="fas fa-plus mr-1"></i>
              Effectuer ma première demande
            </button>
          </div>
        </div>

        <!-- Quick Actions -->
        <div class="quick-actions">
          <h3>Actions rapides</h3>
          <div class="actions-grid">
            <button class="action-btn" @click="navigateTo('/tontine')">
              <i class="fas fa-piggy-bank"></i>
              <span>Voir les tontines</span>
            </button>
            <button class="action-btn" @click="navigateTo('/pret')">
              <i class="fas fa-hand-holding-usd"></i>
              <span>Mes prêts</span>
            </button>
            <button class="action-btn" @click="navigateTo('/transaction')">
              <i class="fas fa-history"></i>
              <span>Historique</span>
            </button>
            <button class="action-btn" @click="navigateTo('/account/settings')">
              <i class="fas fa-cog"></i>
              <span>Paramètres</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import Swal from 'sweetalert2';

export default {
  name: 'ClientDashboard',

  data() {
    return {
      loading: true,
      dashboardData: {},
      demandeEnCours: false,
    };
  },
  async mounted() {
    await this.loadDashboardData();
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
        });
      } finally {
        this.loading = false;
      }
    },
    async demanderAdhesion(tontine) {
      const result = await Swal.fire({
        title: 'Confirmer la demande',
        text: `Voulez-vous envoyer une demande d'adhésion pour la tontine "${tontine.nom}" ?`,
        icon: 'question',
        showCancelButton: true,
        confirmButtonColor: '#3498db',
        cancelButtonColor: '#6c757d',
        confirmButtonText: 'Envoyer la demande',
        cancelButtonText: 'Annuler',
      });

      if (result.isConfirmed) {
        this.demandeEnCours = true;
        try {
          await axios.post(`/api/client/${this.dashboardData.clientId}/tontines/${tontine.id}/demande-adhesion`);

          await Swal.fire({
            icon: 'success',
            title: 'Demande envoyée',
            text: "Votre demande d'adhésion a été envoyée avec succès. Elle sera traitée par un agent.",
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
  },
};
</script>

<style scoped>
.client-dashboard {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.main-content {
  flex-grow: 1;
  padding: 2rem;
  background-color: #f5f7fa;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  flex-wrap: wrap;
}

.welcome-section h2 {
  color: #2c3e50;
  font-weight: 700;
  margin-bottom: 0.5rem;
  font-size: 1.8rem;
}

.welcome-section .highlight {
  color: #3498db;
}

.welcome-section .subtitle {
  color: #7f8c8d;
  font-size: 1.1rem;
}

.account-info {
  display: flex;
  gap: 2rem;
  align-items: center;
}

.account-balance,
.account-number {
  text-align: right;
}

.account-balance span,
.account-number span {
  color: #7f8c8d;
  font-size: 0.9rem;
}

.account-balance h3 {
  color: #2c3e50;
  font-size: 1.8rem;
  margin: 0;
}

.account-number p {
  color: #3498db;
  font-weight: 600;
  margin: 0;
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
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease;
  display: flex;
  justify-content: space-between;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-card.clickable:hover {
  transform: translateY(-5px) scale(1.02);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.stat-content {
  flex: 1;
}

.stat-content h3 {
  font-size: 1rem;
  margin-bottom: 1rem;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.stat-value {
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.stat-detail {
  font-size: 0.85rem;
  opacity: 0.9;
  display: block;
  margin-top: 0.5rem;
}

.stat-icon {
  font-size: 2.5rem;
  opacity: 0.2;
  display: flex;
  align-items: center;
}

/* Card Colors */
.balance-card {
  background: linear-gradient(135deg, #3498db, #2980b9);
}

.deposits-card {
  background: linear-gradient(135deg, #2ecc71, #27ae60);
}

.loans-card {
  background: linear-gradient(135deg, #f39c12, #d35400);
}

.pret-card {
  background: linear-gradient(135deg, #9b59b6, #8e44ad);
}

.blue-light {
  background: #e8f4fc;
  color: #3498db;
}

.blue-light .stat-detail {
  color: #3498db !important;
}

.tontines-section {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 2rem;
}

.tontines-section h3 {
  color: #2c3e50;
  margin-bottom: 1.5rem;
  font-size: 1.3rem;
}

.tontines-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1.5rem;
}

.demandes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 1.5rem;
}

.demande-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 1.2rem;
  background-color: #f8f9fa;
  transition: all 0.3s ease;
}

.demande-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.2);
}

.demande-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.demande-header h4 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.1rem;
}

.demande-body p {
  margin: 0.5rem 0;
  color: #4a5568;
  font-size: 0.9rem;
}

.justificatif-box {
  background-color: #fff3cd;
  border-left: 4px solid #ffc107;
  padding: 1rem;
  margin-top: 1rem;
  border-radius: 4px;
}

.justificatif-label {
  color: #856404;
  margin-bottom: 0.5rem;
  font-size: 0.95rem;
}

.justificatif-label i {
  margin-right: 0.3rem;
}

.justificatif-text {
  color: #856404;
  font-style: italic;
  margin: 0;
  line-height: 1.5;
}

.approval-message {
  background-color: #d4edda;
  border-left: 4px solid #28a745;
  padding: 1rem;
  margin-top: 1rem;
  border-radius: 4px;
  color: #155724;
  font-size: 0.9rem;
}

.approval-message i {
  margin-right: 0.5rem;
  color: #28a745;
}

.tontine-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 1.2rem;
  background-color: #f8f9fa;
  transition: all 0.3s ease;
}

.tontine-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.2);
}

.tontine-card.my-tontine {
  border-left: 4px solid #3498db;
}

.tontine-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.tontine-header h4 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.1rem;
}

.tontine-body p {
  margin: 0.5rem 0;
  color: #4a5568;
  font-size: 0.9rem;
}

.tontine-description {
  font-style: italic;
  color: #718096 !important;
  margin-top: 0.5rem !important;
}

.join-btn {
  width: 100%;
  padding: 0.5rem;
  margin-top: 1rem;
  background-color: #27ae60;
  color: white;
  border: none;
  border-radius: 6px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.join-btn:hover:not(:disabled) {
  background-color: #219a52;
}

.join-btn:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}

.btn-pending {
  background-color: #95a5a6 !important;
  cursor: not-allowed !important;
}

.btn-pending:hover {
  background-color: #95a5a6 !important;
}

.view-details-btn {
  width: 100%;
  padding: 0.5rem;
  margin-top: 1rem;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.view-details-btn:hover {
  background-color: #2980b9;
}

.empty-state {
  text-align: center;
  padding: 3rem 1rem;
}

.empty-icon {
  font-size: 3rem;
  color: #cbd5e0;
  margin-bottom: 1rem;
}

.empty-state p {
  color: #718096;
  margin-bottom: 1.5rem;
}

.quick-actions {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.quick-actions h3 {
  color: #2c3e50;
  margin-top: 0;
  margin-bottom: 1.5rem;
  font-size: 1.2rem;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 1rem;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1.5rem 0.5rem;
  border-radius: 8px;
  background-color: #f8f9fa;
  border: 1px solid #e0e0e0;
  transition: all 0.3s ease;
  cursor: pointer;
}

.action-btn:hover {
  background-color: #e8f4fc;
  transform: translateY(-3px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.2);
}

.action-btn i {
  font-size: 1.8rem;
  color: #3498db;
  margin-bottom: 0.8rem;
}

.action-btn span {
  color: #4a5568;
  font-weight: 500;
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }

  .account-info {
    width: 100%;
    justify-content: space-between;
  }

  .stats-summary {
    grid-template-columns: 1fr 1fr;
  }

  .actions-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 576px) {
  .main-content {
    padding: 1rem;
  }

  .stats-summary {
    grid-template-columns: 1fr;
  }

  .account-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
}
</style>
