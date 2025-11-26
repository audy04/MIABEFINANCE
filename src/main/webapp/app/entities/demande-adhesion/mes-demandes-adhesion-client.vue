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
                <font-awesome-icon icon="envelope-open-text"></font-awesome-icon>
              </div>
              <div>
                <h1>Mes demandes d'adhésion</h1>
                <p>Suivez l'état de vos demandes de participation aux tontines</p>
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
              <font-awesome-icon icon="list"></font-awesome-icon>
            </div>
            <div class="stat-info">
              <h3>{{ demandes.length }}</h3>
              <p>Total demandes</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="file-alt"></font-awesome-icon>
            </div>
          </div>
        </div>

        <div class="stat-card stat-warning">
          <div class="stat-background">
            <div class="stat-wave"></div>
          </div>
          <div class="stat-content">
            <div class="stat-icon">
              <font-awesome-icon icon="clock"></font-awesome-icon>
            </div>
            <div class="stat-info">
              <h3>{{ demandesEnAttente }}</h3>
              <p>En attente</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="hourglass-half"></font-awesome-icon>
            </div>
          </div>
        </div>

        <div class="stat-card stat-success">
          <div class="stat-background">
            <div class="stat-wave"></div>
          </div>
          <div class="stat-content">
            <div class="stat-icon">
              <font-awesome-icon icon="check-circle"></font-awesome-icon>
            </div>
            <div class="stat-info">
              <h3>{{ demandesApprouvees }}</h3>
              <p>Approuvées</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="thumbs-up"></font-awesome-icon>
            </div>
          </div>
        </div>

        <div class="stat-card stat-danger">
          <div class="stat-background">
            <div class="stat-wave"></div>
          </div>
          <div class="stat-content">
            <div class="stat-icon">
              <font-awesome-icon icon="times-circle"></font-awesome-icon>
            </div>
            <div class="stat-info">
              <h3>{{ demandesRejetees }}</h3>
              <p>Rejetées</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="exclamation-triangle"></font-awesome-icon>
            </div>
          </div>
        </div>
      </div>

      <!-- Filtres par statut -->
      <div class="filters-section">
        <div class="filters-header">
          <h3>Filtrer par statut</h3>
          <div class="results-count">{{ filteredDemandes.length }} demande(s) sur {{ demandes.length }}</div>
        </div>
        <div class="filter-chips">
          <button class="filter-chip" :class="{ active: filterStatut === 'all' }" @click="filterStatut = 'all'">
            <span class="chip-dot all"></span>
            Toutes
            <span class="chip-count">{{ demandes.length }}</span>
          </button>
          <button class="filter-chip" :class="{ active: filterStatut === 'EN_ATTENTE' }" @click="filterStatut = 'EN_ATTENTE'">
            <span class="chip-dot pending"></span>
            En attente
            <span class="chip-count">{{ demandesEnAttente }}</span>
          </button>
          <button class="filter-chip" :class="{ active: filterStatut === 'APPROUVEE' }" @click="filterStatut = 'APPROUVEE'">
            <span class="chip-dot approved"></span>
            Approuvées
            <span class="chip-count">{{ demandesApprouvees }}</span>
          </button>
          <button class="filter-chip" :class="{ active: filterStatut === 'REJETEE' }" @click="filterStatut = 'REJETEE'">
            <span class="chip-dot rejected"></span>
            Rejetées
            <span class="chip-count">{{ demandesRejetees }}</span>
          </button>
        </div>
      </div>

      <!-- Contenu principal -->
      <div class="main-content">
        <!-- État de chargement -->
        <div v-if="isFetching" class="loading-state">
          <div class="loading-spinner">
            <div class="spinner"></div>
          </div>
          <p>Chargement de vos demandes...</p>
        </div>

        <!-- État vide -->
        <div v-else-if="filteredDemandes.length === 0" class="empty-state">
          <div class="empty-icon">
            <font-awesome-icon icon="envelope-open"></font-awesome-icon>
          </div>
          <h3>Aucune demande trouvée</h3>
          <p v-if="filterStatut === 'all'">Vous n'avez aucune demande d'adhésion pour le moment.</p>
          <p v-else>Aucune demande {{ getStatutLabel(filterStatut).toLowerCase() }} trouvée.</p>
          <button class="btn-explore" @click="$router.push('/tontines-disponibles')">
            <font-awesome-icon icon="search" class="mr-2"></font-awesome-icon>
            Explorer les tontines disponibles
          </button>
        </div>

        <!-- Grille des demandes -->
        <div v-else class="demandes-grid">
          <div v-for="demande in filteredDemandes" :key="demande.id" class="demande-card" :class="`status-${demande.statut.toLowerCase()}`">
            <!-- En-tête avec statut -->
            <div class="demande-header">
              <div class="status-badge" :class="demande.statut.toLowerCase()">
                <font-awesome-icon :icon="getStatusIcon(demande.statut)" class="mr-1"></font-awesome-icon>
                {{ formatStatut(demande.statut) }}
              </div>
              <div class="demande-date">
                {{ formatRelativeDate(demande.dateDemande) }}
              </div>
            </div>

            <!-- Corps de la carte -->
            <div class="demande-body">
              <div class="tontine-info">
                <h3 class="tontine-name">{{ demande.tontine?.nom || 'Tontine inconnue' }}</h3>
                <div class="tontine-details">
                  <span class="tontine-code">#{{ demande.tontine?.codeTontine }}</span>
                  <div class="tontine-stats">
                    <div class="tontine-stat">
                      <font-awesome-icon icon="money-bill-wave" class="stat-icon"></font-awesome-icon>
                      <span>{{ formatCurrency(demande.tontine?.montantCotisation) }}</span>
                    </div>
                    <div class="tontine-stat">
                      <font-awesome-icon icon="calendar-alt" class="stat-icon"></font-awesome-icon>
                      <span>{{ formatFrequence(demande.tontine?.frequence) }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Timeline de la demande -->
              <div class="demande-timeline">
                <div class="timeline-item completed">
                  <div class="timeline-dot"></div>
                  <div class="timeline-content">
                    <span class="timeline-title">Demande envoyée</span>
                    <span class="timeline-date">{{ formatDate(demande.dateDemande) }}</span>
                  </div>
                </div>

                <div class="timeline-item" :class="getTimelineStatus(demande, 'processing')">
                  <div class="timeline-dot"></div>
                  <div class="timeline-content">
                    <span class="timeline-title">En traitement</span>
                    <span class="timeline-date" v-if="demande.dateTraitement">
                      {{ formatDate(demande.dateTraitement) }}
                    </span>
                  </div>
                </div>

                <div class="timeline-item" :class="getTimelineStatus(demande, 'final')">
                  <div class="timeline-dot"></div>
                  <div class="timeline-content">
                    <span class="timeline-title">{{ getFinalStatusLabel(demande.statut) }}</span>
                    <span class="timeline-date" v-if="demande.dateTraitement">
                      {{ formatDate(demande.dateTraitement) }}
                    </span>
                  </div>
                </div>
              </div>

              <!-- Informations supplémentaires -->
              <div class="demande-details">
                <div v-if="demande.agentTraitant" class="detail-item">
                  <font-awesome-icon icon="user-tie" class="detail-icon"></font-awesome-icon>
                  <div class="detail-content">
                    <span class="detail-label">Traité par</span>
                    <span class="detail-value">{{ demande.agentTraitant.nom }} {{ demande.agentTraitant.prenoms }}</span>
                  </div>
                </div>

                <div v-if="demande.dateTraitement" class="detail-item">
                  <font-awesome-icon icon="calendar-check" class="detail-icon"></font-awesome-icon>
                  <div class="detail-content">
                    <span class="detail-label">Date de traitement</span>
                    <span class="detail-value">{{ formatDate(demande.dateTraitement) }}</span>
                  </div>
                </div>
              </div>

              <!-- Messages de statut -->
              <div v-if="demande.statut === 'REJETEE' && demande.justificatif" class="status-message error">
                <div class="message-header">
                  <font-awesome-icon icon="exclamation-triangle" class="message-icon"></font-awesome-icon>
                  <strong>Motif du rejet</strong>
                </div>
                <p class="message-content">{{ demande.justificatif }}</p>
              </div>

              <div v-else-if="demande.statut === 'APPROUVEE'" class="status-message success">
                <div class="message-header">
                  <font-awesome-icon icon="check-circle" class="message-icon"></font-awesome-icon>
                  <strong>Félicitations !</strong>
                </div>
                <p class="message-content">Votre demande a été approuvée. Vous êtes maintenant membre de cette tontine.</p>
              </div>

              <div v-else-if="demande.statut === 'EN_ATTENTE'" class="status-message warning">
                <div class="message-header">
                  <font-awesome-icon icon="clock" class="message-icon"></font-awesome-icon>
                  <strong>En attente de traitement</strong>
                </div>
                <p class="message-content">Votre demande est en cours de traitement. Vous serez notifié dès qu'elle sera traitée.</p>
              </div>
            </div>

            <!-- Actions -->
            <div class="demande-footer">
              <button
                class="btn-view-tontine"
                @click="viewTontineDetails(demande.tontine?.id)"
                v-if="demande.tontine"
                :disabled="demande.statut === 'REJETEE'"
              >
                <font-awesome-icon icon="eye" class="btn-icon"></font-awesome-icon>
                Voir la tontine
                <font-awesome-icon icon="chevron-right" class="btn-arrow"></font-awesome-icon>
              </button>

              <button class="btn-retry" @click="retryDemande(demande)" v-if="demande.statut === 'REJETEE'">
                <font-awesome-icon icon="redo" class="btn-icon"></font-awesome-icon>
                Refaire une demande
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { computed, defineComponent, ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import SidebarClient from '@/Sidebar/sidebar-client.vue';
import axios from 'axios';
import Swal from 'sweetalert2';

interface Agent {
  id: number;
  nom: string;
  prenoms: string;
}

interface Tontine {
  id: number;
  codeTontine: string;
  nom: string;
  montantCotisation: number;
  frequence: string;
}

interface DemandeAdhesion {
  id: number;
  dateDemande: string;
  dateTraitement?: string;
  statut: string;
  justificatif?: string;
  tontine?: Tontine;
  agentTraitant?: Agent;
}

export default defineComponent({
  name: 'MesDemandesAdhesionClient',
  components: {
    SidebarClient,
  },
  setup() {
    const router = useRouter();

    const demandes = ref<DemandeAdhesion[]>([]);
    const isFetching = ref(false);
    const filterStatut = ref('all');

    const filteredDemandes = computed(() => {
      if (filterStatut.value === 'all') {
        return demandes.value;
      }
      return demandes.value.filter(d => d.statut === filterStatut.value);
    });

    const demandesEnAttente = computed(() => demandes.value.filter(d => d.statut === 'EN_ATTENTE').length);

    const demandesApprouvees = computed(() => demandes.value.filter(d => d.statut === 'APPROUVEE').length);

    const demandesRejetees = computed(() => demandes.value.filter(d => d.statut === 'REJETEE').length);

    const retrieveDemandes = async () => {
      isFetching.value = true;
      try {
        // Simulation de données - À remplacer par votre appel API
        await new Promise(resolve => setTimeout(resolve, 1200));
        const response = await axios.get('/api/client/mes-demandes-adhesion');
        demandes.value = response.data || [];
      } catch (err) {
        console.error('Erreur lors de la récupération des demandes:', err);
        await Swal.fire({
          icon: 'error',
          title: 'Erreur',
          text: "Erreur lors du chargement de vos demandes d'adhésion",
          background: '#fff',
          color: '#2c3e50',
          confirmButtonColor: '#fd9822',
        });
      } finally {
        isFetching.value = false;
      }
    };

    const handleSyncList = () => {
      retrieveDemandes();
    };

    const viewTontineDetails = (tontineId?: number) => {
      if (tontineId) {
        router.push({ name: 'TontineView', params: { tontineId } });
      }
    };

    const retryDemande = async (demande: DemandeAdhesion) => {
      if (!demande.tontine) return;

      const result = await Swal.fire({
        title: 'Refaire une demande',
        html: `
          <div style="text-align: center;">
            <div style="font-size: 3rem; color: #fd9822; margin-bottom: 1rem;">
              <font-awesome-icon icon="redo"></font-awesome-icon>
            </div>
            <p style="font-size: 1.1rem;">Souhaitez-vous refaire une demande pour :</p>
            <p style="font-size: 1.2rem; font-weight: 600; margin: 1rem 0;">${demande.tontine.nom}</p>
            <div style="background: #f8f9fa; padding: 1rem; border-radius: 10px; text-align: left;">
              <p style="margin: 0.3rem 0;"><strong>Cotisation:</strong> ${formatCurrency(demande.tontine.montantCotisation)}</p>
              <p style="margin: 0.3rem 0;"><strong>Fréquence:</strong> ${formatFrequence(demande.tontine.frequence)}</p>
            </div>
          </div>
        `,
        icon: 'question',
        showCancelButton: true,
        confirmButtonColor: '#fd9822',
        cancelButtonColor: '#6c757d',
        confirmButtonText: 'Oui, refaire la demande',
        cancelButtonText: 'Annuler',
        background: '#fff',
        color: '#2c3e50',
      });

      if (result.isConfirmed) {
        // Logique pour refaire la demande
        await Swal.fire({
          title: 'Demande envoyée !',
          text: 'Votre nouvelle demande a été envoyée avec succès.',
          icon: 'success',
          confirmButtonColor: '#fd9822',
          background: '#fff',
          color: '#2c3e50',
        });
        await retrieveDemandes();
      }
    };

    const formatCurrency = (value?: number) => {
      if (!value) return '0 FCFA';
      return new Intl.NumberFormat('fr-FR', {
        style: 'currency',
        currency: 'XOF',
        maximumFractionDigits: 0,
      })
        .format(value)
        .replace('XOF', 'FCFA');
    };

    const formatDate = (dateString?: string) => {
      if (!dateString) return '-';
      return new Date(dateString).toLocaleDateString('fr-FR', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
      });
    };

    const formatRelativeDate = (dateString: string) => {
      const date = new Date(dateString);
      const now = new Date();
      const diffTime = Math.abs(now.getTime() - date.getTime());
      const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));

      if (diffDays === 1) return 'Hier';
      if (diffDays === 0) return "Aujourd'hui";
      if (diffDays < 7) return `Il y a ${diffDays} jours`;
      if (diffDays < 30) return `Il y a ${Math.floor(diffDays / 7)} semaines`;
      return formatDate(dateString);
    };

    const formatFrequence = (frequence?: string) => {
      if (!frequence) return '-';
      const mapping: Record<string, string> = {
        QUOTIDIEN: 'Quotidien',
        HEBDOMADAIRE: 'Hebdomadaire',
        MENSUEL: 'Mensuel',
        TRIMESTRIEL: 'Trimestriel',
        ANNUEL: 'Annuel',
      };
      return mapping[frequence] || frequence;
    };

    const formatStatut = (statut: string) => {
      const mapping: Record<string, string> = {
        EN_ATTENTE: 'En attente',
        APPROUVEE: 'Approuvée',
        REJETEE: 'Rejetée',
      };
      return mapping[statut] || statut;
    };

    const getStatutLabel = (statut: string) => {
      return formatStatut(statut);
    };

    const getStatusIcon = (statut: string) => {
      const icons: Record<string, string> = {
        EN_ATTENTE: 'clock',
        APPROUVEE: 'check-circle',
        REJETEE: 'times-circle',
      };
      return icons[statut] || 'question-circle';
    };

    const getTimelineStatus = (demande: DemandeAdhesion, step: string) => {
      if (step === 'processing') {
        return demande.statut !== 'EN_ATTENTE' ? 'completed' : 'current';
      }
      if (step === 'final') {
        if (demande.statut === 'EN_ATTENTE') return 'pending';
        return demande.statut === 'APPROUVEE' ? 'completed success' : 'completed error';
      }
      return 'pending';
    };

    const getFinalStatusLabel = (statut: string) => {
      const labels: Record<string, string> = {
        EN_ATTENTE: 'En attente',
        APPROUVEE: 'Approuvée',
        REJETEE: 'Rejetée',
      };
      return labels[statut] || 'Terminée';
    };

    onMounted(async () => {
      await retrieveDemandes();
    });

    return {
      demandes,
      filteredDemandes,
      isFetching,
      filterStatut,
      demandesEnAttente,
      demandesApprouvees,
      demandesRejetees,
      handleSyncList,
      viewTontineDetails,
      retryDemande,
      formatCurrency,
      formatDate,
      formatRelativeDate,
      formatFrequence,
      formatStatut,
      getStatutLabel,
      getStatusIcon,
      getTimelineStatus,
      getFinalStatusLabel,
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
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.5rem;
  padding: 2rem 2.5rem;
  margin-top: -1rem;
  position: relative;
  z-index: 10;
}

.stat-card {
  background: white;
  border-radius: 20px;
  padding: 1.5rem;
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
  color: #3498db;
}
.stat-warning .stat-background {
  color: #fd9822;
}
.stat-success .stat-background {
  color: #27ae60;
}
.stat-danger .stat-background {
  color: #e74c3c;
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  z-index: 2;
}

.stat-icon {
  font-size: 2.5rem;
  opacity: 0.9;
}

.stat-primary .stat-icon {
  color: #3498db;
}
.stat-warning .stat-icon {
  color: #fd9822;
}
.stat-success .stat-icon {
  color: #27ae60;
}
.stat-danger .stat-icon {
  color: #e74c3c;
}

.stat-info h3 {
  margin: 0;
  font-size: 2.2rem;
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
  font-size: 1.8rem;
}

/* Filtres */
.filters-section {
  background: white;
  margin: 0 2.5rem 2rem;
  padding: 1.5rem 2rem;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
}

.filters-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.filters-header h3 {
  margin: 0;
  color: #2c3e50;
  font-weight: 600;
  font-size: 1.1rem;
}

.results-count {
  background: #3498db;
  color: white;
  padding: 0.4rem 0.8rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
}

.filter-chips {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.filter-chip {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: #f8f9fa;
  border: 2px solid #e9ecef;
  color: #6c757d;
  padding: 0.75rem 1.25rem;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
  font-size: 0.9rem;
}

.filter-chip.active {
  background: white;
  border-color: #fd9822;
  color: #fd9822;
  box-shadow: 0 2px 10px rgba(253, 152, 34, 0.2);
}

.filter-chip:hover:not(.active) {
  border-color: #3498db;
  color: #3498db;
}

.chip-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.chip-dot.all {
  background: #3498db;
}
.chip-dot.pending {
  background: #fd9822;
}
.chip-dot.approved {
  background: #27ae60;
}
.chip-dot.rejected {
  background: #e74c3c;
}

.chip-count {
  background: rgba(0, 0, 0, 0.1);
  color: inherit;
  padding: 0.2rem 0.5rem;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 700;
  min-width: 24px;
  text-align: center;
}

.filter-chip.active .chip-count {
  background: rgba(253, 152, 34, 0.2);
}

/* Contenu principal */
.main-content {
  padding: 0 2.5rem 2.5rem;
}

/* États */
.loading-state {
  text-align: center;
  padding: 4rem 2rem;
  background: white;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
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
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.empty-icon {
  font-size: 4rem;
  color: #e2e8f0;
  margin-bottom: 1.5rem;
}

.empty-state h3 {
  color: #2c3e50;
  margin-bottom: 1rem;
  font-size: 1.5rem;
}

.empty-state p {
  color: #7f8c8d;
  margin-bottom: 2rem;
  font-size: 1.1rem;
  max-width: 500px;
  margin-left: auto;
  margin-right: auto;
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

/* Grille des demandes */
.demandes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(450px, 1fr));
  gap: 1.5rem;
}

.demande-card {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid #e2e8f0;
  position: relative;
}

.demande-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(52, 152, 219, 0.15);
}

.demande-card.status-en_attente {
  border-left: 4px solid #fd9822;
}

.demande-card.status_approuvee {
  border-left: 4px solid #27ae60;
}

.demande-card.status_rejetee {
  border-left: 4px solid #e74c3c;
}

/* En-tête */
.demande-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 1.5rem 1rem;
  background: linear-gradient(135deg, #f8f9fa, #e9ecef);
}

.status-badge {
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.status-badge.en_attente {
  background: rgba(253, 152, 34, 0.1);
  color: #e6891e;
}

.status-badge.approuvee {
  background: rgba(39, 174, 96, 0.1);
  color: #27ae60;
}

.status-badge.rejetee {
  background: rgba(231, 76, 60, 0.1);
  color: #e74c3c;
}

.demande-date {
  color: #7f8c8d;
  font-size: 0.85rem;
  font-weight: 500;
}

/* Corps */
.demande-body {
  padding: 1.5rem;
}

.tontine-info {
  margin-bottom: 1.5rem;
}

.tontine-name {
  margin: 0 0 0.5rem 0;
  color: #2c3e50;
  font-size: 1.3rem;
  font-weight: 700;
  line-height: 1.3;
}

.tontine-details {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.tontine-code {
  color: #7f8c8d;
  font-size: 0.85rem;
  font-weight: 500;
  background: #f8f9fa;
  padding: 0.3rem 0.6rem;
  border-radius: 6px;
  align-self: flex-start;
}

.tontine-stats {
  display: flex;
  gap: 1rem;
}

.tontine-stat {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #4a5568;
  font-size: 0.9rem;
  font-weight: 500;
}

.tontine-stat .stat-icon {
  font-size: 0.9rem;
  color: #3498db;
}

/* Timeline */
.demande-timeline {
  margin: 1.5rem 0;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 12px;
}

.timeline-item {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  margin-bottom: 1rem;
  position: relative;
}

.timeline-item:last-child {
  margin-bottom: 0;
}

.timeline-item.completed .timeline-dot {
  background: #27ae60;
  border-color: #27ae60;
}

.timeline-item.current .timeline-dot {
  background: #fd9822;
  border-color: #fd9822;
  animation: pulse 2s infinite;
}

.timeline-item.pending .timeline-dot {
  background: #bdc3c7;
  border-color: #bdc3c7;
}

.timeline-item.completed.success .timeline-dot {
  background: #27ae60;
  border-color: #27ae60;
}

.timeline-item.completed.error .timeline-dot {
  background: #e74c3c;
  border-color: #e74c3c;
}

.timeline-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2px solid #bdc3c7;
  flex-shrink: 0;
  margin-top: 0.3rem;
  position: relative;
  z-index: 2;
}

.timeline-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.timeline-title {
  font-weight: 600;
  color: #2c3e50;
  font-size: 0.9rem;
}

.timeline-date {
  color: #7f8c8d;
  font-size: 0.8rem;
  margin-top: 0.2rem;
}

@keyframes pulse {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
  }
}

/* Détails supplémentaires */
.demande-details {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
  margin: 1.5rem 0;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.8rem;
  background: #f8f9fa;
  border-radius: 10px;
}

.detail-icon {
  color: #3498db;
  font-size: 1rem;
  width: 16px;
  text-align: center;
}

.detail-content {
  display: flex;
  flex-direction: column;
}

.detail-label {
  font-size: 0.75rem;
  color: #7f8c8d;
  text-transform: uppercase;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.detail-value {
  font-size: 0.9rem;
  color: #2c3e50;
  font-weight: 600;
}

/* Messages de statut */
.status-message {
  padding: 1rem;
  border-radius: 12px;
  margin: 1rem 0;
}

.status-message.success {
  background: rgba(39, 174, 96, 0.1);
  border: 1px solid rgba(39, 174, 96, 0.2);
}

.status-message.warning {
  background: rgba(253, 152, 34, 0.1);
  border: 1px solid rgba(253, 152, 34, 0.2);
}

.status-message.error {
  background: rgba(231, 76, 60, 0.1);
  border: 1px solid rgba(231, 76, 60, 0.2);
}

.message-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
}

.message-icon {
  font-size: 1rem;
}

.status-message.success .message-icon {
  color: #27ae60;
}
.status-message.warning .message-icon {
  color: #fd9822;
}
.status-message.error .message-icon {
  color: #e74c3c;
}

.message-header strong {
  color: #2c3e50;
  font-size: 0.95rem;
}

.message-content {
  margin: 0;
  color: #4a5568;
  font-size: 0.9rem;
  line-height: 1.4;
}

/* Actions */
.demande-footer {
  padding: 1.5rem;
  background: #f8f9fa;
  border-top: 1px solid #e2e8f0;
  display: flex;
  gap: 0.75rem;
}

.btn-view-tontine {
  flex: 1;
  background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
  border: none;
  color: white;
  padding: 0.75rem 1rem;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  font-size: 0.9rem;
}

.btn-view-tontine:hover:not(:disabled) {
  background: linear-gradient(135deg, #2980b9 0%, #3498db 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(52, 152, 219, 0.3);
}

.btn-view-tontine:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.btn-retry {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border: none;
  color: white;
  padding: 0.75rem 1rem;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  font-size: 0.9rem;
  white-space: nowrap;
}

.btn-retry:hover {
  background: linear-gradient(135deg, #e6891e 0%, #fd9822 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(253, 152, 34, 0.3);
}

.btn-icon {
  font-size: 0.9rem;
}

.btn-arrow {
  font-size: 0.8rem;
  transition: transform 0.3s ease;
}

.btn-view-tontine:hover .btn-arrow {
  transform: translateX(3px);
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
    grid-template-columns: repeat(2, 1fr);
    padding: 1rem;
    gap: 1rem;
  }

  .filters-section {
    margin: 0 1rem 1rem;
    padding: 1.5rem;
  }

  .main-content {
    padding: 0 1rem 1rem;
  }

  .demandes-grid {
    grid-template-columns: 1fr;
  }

  .filter-chips {
    flex-direction: column;
  }

  .filter-chip {
    justify-content: space-between;
  }

  .tontine-stats {
    flex-direction: column;
    gap: 0.5rem;
  }

  .demande-footer {
    flex-direction: column;
  }
}

@media (max-width: 576px) {
  .content-container {
    margin-left: 0;
  }

  .stats-container {
    grid-template-columns: 1fr;
  }

  .demande-card {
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
