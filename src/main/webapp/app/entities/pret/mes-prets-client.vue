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
                <font-awesome-icon icon="hand-holding-usd"></font-awesome-icon>
              </div>
              <div>
                <h1>Mes Prêts</h1>
                <p>Gérez vos demandes de prêt et suivez vos remboursements</p>
              </div>
            </div>
          </div>
          <div class="header-actions">
            <button class="btn-refresh" @click="handleSyncList" :disabled="isFetching" :class="{ loading: isFetching }">
              <div class="refresh-icon">
                <font-awesome-icon icon="sync" :spin="isFetching"></font-awesome-icon>
              </div>
              <span>{{ isFetching ? 'Actualisation...' : 'Actualiser' }}</span>
            </button>
            <button class="btn-new-loan" @click="$router.push('/pret/new')">
              <div class="btn-plus-icon">
                <font-awesome-icon icon="plus"></font-awesome-icon>
              </div>
              <span>Nouvelle demande</span>
            </button>
          </div>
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
              <h3>{{ prets.length }}</h3>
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
              <h3>{{ pretsEnAttente }}</h3>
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
              <h3>{{ pretsApprouves }}</h3>
              <p>Approuvés</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="thumbs-up"></font-awesome-icon>
            </div>
          </div>
        </div>

        <div class="stat-card stat-accent">
          <div class="stat-background">
            <div class="stat-wave"></div>
          </div>
          <div class="stat-content">
            <div class="stat-icon">
              <font-awesome-icon icon="money-bill-wave"></font-awesome-icon>
            </div>
            <div class="stat-info">
              <h3>{{ formatCurrency(montantTotalApprouve) }}</h3>
              <p>Montant approuvé</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="chart-line"></font-awesome-icon>
            </div>
          </div>
        </div>
      </div>

      <!-- Filtres par statut -->
      <div class="filters-section">
        <div class="filters-header">
          <h3>Filtrer par statut</h3>
          <div class="results-count">{{ filteredPrets.length }} prêt(s) sur {{ prets.length }}</div>
        </div>
        <div class="filter-chips">
          <button class="filter-chip" :class="{ active: filterStatut === 'all' }" @click="filterStatut = 'all'">
            <span class="chip-dot all"></span>
            Tous
            <span class="chip-count">{{ prets.length }}</span>
          </button>
          <button class="filter-chip" :class="{ active: filterStatut === 'EN_ATTENTE' }" @click="filterStatut = 'EN_ATTENTE'">
            <span class="chip-dot pending"></span>
            En attente
            <span class="chip-count">{{ pretsEnAttente }}</span>
          </button>
          <button class="filter-chip" :class="{ active: filterStatut === 'APPROUVE' }" @click="filterStatut = 'APPROUVE'">
            <span class="chip-dot approved"></span>
            Approuvés
            <span class="chip-count">{{ pretsApprouves }}</span>
          </button>
          <button class="filter-chip" :class="{ active: filterStatut === 'REJETE' }" @click="filterStatut = 'REJETE'">
            <span class="chip-dot rejected"></span>
            Rejetés
            <span class="chip-count">{{ pretsRejetes }}</span>
          </button>
          <button class="filter-chip" :class="{ active: filterStatut === 'REMBOURSE' }" @click="filterStatut = 'REMBOURSE'">
            <span class="chip-dot repaid"></span>
            Remboursés
            <span class="chip-count">{{ pretsRembourses }}</span>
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
          <p>Chargement de vos prêts...</p>
        </div>

        <!-- État vide -->
        <div v-else-if="filteredPrets.length === 0" class="empty-state">
          <div class="empty-icon">
            <font-awesome-icon icon="hand-holding-usd"></font-awesome-icon>
          </div>
          <h3>Aucun prêt trouvé</h3>
          <p v-if="filterStatut === 'all'">Vous n'avez aucune demande de prêt pour le moment.</p>
          <p v-else>Aucun prêt {{ getStatutLabel(filterStatut).toLowerCase() }} trouvé.</p>
          <button class="btn-explore" @click="$router.push('/pret/new')">
            <font-awesome-icon icon="plus" class="mr-2"></font-awesome-icon>
            Faire ma première demande
          </button>
        </div>

        <!-- Grille des prêts -->
        <div v-else class="prets-grid">
          <div v-for="pret in filteredPrets" :key="pret.id" class="pret-card" :class="`status-${pret.statut.toLowerCase()}`">
            <!-- En-tête avec statut -->
            <div class="pret-header">
              <div class="status-badge" :class="pret.statut.toLowerCase()">
                <font-awesome-icon :icon="getStatusIcon(pret.statut)" class="mr-1"></font-awesome-icon>
                {{ formatStatut(pret.statut) }}
              </div>
              <div class="pret-reference">Réf: {{ pret.reference }}</div>
            </div>

            <!-- Corps de la carte -->
            <div class="pret-body">
              <!-- Montant principal -->
              <div class="loan-amount-section">
                <h3 class="loan-amount">{{ formatCurrency(pret.montant) }}</h3>
                <div class="loan-purpose">
                  <font-awesome-icon icon="comment" class="purpose-icon"></font-awesome-icon>
                  <span>{{ pret.raison }}</span>
                </div>
              </div>

              <!-- Détails du prêt -->
              <div class="loan-details">
                <div class="detail-row">
                  <div class="detail-item">
                    <div class="detail-icon">
                      <font-awesome-icon icon="calendar-alt"></font-awesome-icon>
                    </div>
                    <div class="detail-content">
                      <span class="detail-label">Durée</span>
                      <span class="detail-value">{{ pret.duree }} mois</span>
                    </div>
                  </div>
                  <div class="detail-item">
                    <div class="detail-icon">
                      <font-awesome-icon icon="percentage"></font-awesome-icon>
                    </div>
                    <div class="detail-content">
                      <span class="detail-label">Taux d'intérêt</span>
                      <span class="detail-value">{{ pret.tauxInteret }}%</span>
                    </div>
                  </div>
                </div>

                <div class="detail-row">
                  <div class="detail-item highlight">
                    <div class="detail-icon">
                      <font-awesome-icon icon="calculator"></font-awesome-icon>
                    </div>
                    <div class="detail-content">
                      <span class="detail-label">Total à rembourser</span>
                      <span class="detail-value total-amount">{{ formatCurrency(calculateMontantTotal(pret)) }}</span>
                    </div>
                  </div>
                </div>

                <!-- Date limite pour les prêts approuvés -->
                <div v-if="pret.statut === 'APPROUVE' && pret.dateLimiteRemboursement" class="deadline-section">
                  <div class="deadline-content">
                    <font-awesome-icon icon="calendar-times" class="deadline-icon"></font-awesome-icon>
                    <div>
                      <span class="deadline-label">Date limite de remboursement</span>
                      <span class="deadline-date">{{ formatDate(pret.dateLimiteRemboursement) }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Timeline de la demande -->
              <div class="loan-timeline">
                <div class="timeline-item completed">
                  <div class="timeline-dot"></div>
                  <div class="timeline-content">
                    <span class="timeline-title">Demande envoyée</span>
                    <span class="timeline-date">{{ formatRelativeDate(pret.datedemande) }}</span>
                  </div>
                </div>

                <div class="timeline-item" :class="getTimelineStatus(pret, 'processing')">
                  <div class="timeline-dot"></div>
                  <div class="timeline-content">
                    <span class="timeline-title">En traitement</span>
                    <span class="timeline-date" v-if="pret.datetraitement">
                      {{ formatRelativeDate(pret.datetraitement) }}
                    </span>
                  </div>
                </div>

                <div class="timeline-item" :class="getTimelineStatus(pret, 'final')">
                  <div class="timeline-dot"></div>
                  <div class="timeline-content">
                    <span class="timeline-title">{{ getFinalStatusLabel(pret.statut) }}</span>
                    <span class="timeline-date" v-if="pret.datetraitement">
                      {{ formatRelativeDate(pret.datetraitement) }}
                    </span>
                  </div>
                </div>
              </div>

              <!-- Informations supplémentaires -->
              <div class="additional-info">
                <div v-if="pret.agentTraitant" class="info-item">
                  <font-awesome-icon icon="user-tie" class="info-icon"></font-awesome-icon>
                  <div class="info-content">
                    <span class="info-label">Traité par</span>
                    <span class="info-value">{{ pret.agentTraitant.nom }} {{ pret.agentTraitant.prenoms }}</span>
                  </div>
                </div>

                <div v-if="pret.datetraitement" class="info-item">
                  <font-awesome-icon icon="calendar-check" class="info-icon"></font-awesome-icon>
                  <div class="info-content">
                    <span class="info-label">Date de traitement</span>
                    <span class="info-value">{{ formatDate(pret.datetraitement) }}</span>
                  </div>
                </div>
              </div>

              <!-- Messages de statut -->
              <div v-if="pret.justification" class="status-message" :class="getMessageType(pret.statut)">
                <div class="message-header">
                  <font-awesome-icon :icon="getMessageIcon(pret.statut)" class="message-icon"></font-awesome-icon>
                  <strong>{{ getMessageTitle(pret.statut) }}</strong>
                </div>
                <p class="message-content">{{ pret.justification }}</p>
              </div>

              <div v-else-if="pret.statut === 'EN_ATTENTE'" class="status-message warning">
                <div class="message-header">
                  <font-awesome-icon icon="clock" class="message-icon"></font-awesome-icon>
                  <strong>En attente de traitement</strong>
                </div>
                <p class="message-content">Votre demande est en cours de traitement. Vous serez notifié dès qu'elle sera traitée.</p>
              </div>
            </div>

            <!-- Actions -->
            <div class="pret-footer">
              <button class="btn-view-details" @click="viewPretDetails(pret.id)">
                <font-awesome-icon icon="chart-bar" class="btn-icon"></font-awesome-icon>
                Voir le détail
                <font-awesome-icon icon="chevron-right" class="btn-arrow"></font-awesome-icon>
              </button>

              <button class="btn-new-request" @click="createNewRequest(pret)" v-if="pret.statut === 'REJETE'">
                <font-awesome-icon icon="redo" class="btn-icon"></font-awesome-icon>
                Nouvelle demande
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

interface Pret {
  id: number;
  reference: string;
  montant: number;
  duree: number;
  tauxInteret: number;
  raison: string;
  datedemande: string;
  datetraitement?: string;
  dateLimiteRemboursement?: string;
  statut: string;
  justification?: string;
  agentTraitant?: Agent;
}

export default defineComponent({
  name: 'MesPretsClient',
  components: {
    SidebarClient,
  },
  setup() {
    const router = useRouter();

    const prets = ref<Pret[]>([]);
    const isFetching = ref(false);
    const filterStatut = ref('all');

    const filteredPrets = computed(() => {
      if (filterStatut.value === 'all') {
        return prets.value;
      }
      return prets.value.filter(p => p.statut === filterStatut.value);
    });

    const pretsEnAttente = computed(() => prets.value.filter(p => p.statut === 'EN_ATTENTE').length);

    const pretsApprouves = computed(() => prets.value.filter(p => p.statut === 'APPROUVE').length);

    const pretsRejetes = computed(() => prets.value.filter(p => p.statut === 'REJETE').length);

    const pretsRembourses = computed(() => prets.value.filter(p => p.statut === 'REMBOURSE').length);

    const montantTotalApprouve = computed(() => {
      return prets.value.filter(p => p.statut === 'APPROUVE').reduce((sum, p) => sum + (p.montant || 0), 0);
    });

    const retrievePrets = async () => {
      isFetching.value = true;
      try {
        // Simulation de données - À remplacer par votre appel API
        await new Promise(resolve => setTimeout(resolve, 1200));
        const response = await axios.get('/api/client/mes-prets');
        prets.value = response.data || [];
      } catch (err) {
        console.error('Erreur lors de la récupération des prêts:', err);
        await Swal.fire({
          icon: 'error',
          title: 'Erreur',
          text: 'Erreur lors du chargement de vos demandes de prêt',
          background: '#fff',
          color: '#2c3e50',
          confirmButtonColor: '#fd9822',
        });
      } finally {
        isFetching.value = false;
      }
    };

    const handleSyncList = () => {
      retrievePrets();
    };

    const viewPretDetails = (pretId: number) => {
      router.push({ name: 'PretViewClient', params: { pretId } });
    };

    const createNewRequest = (pret: Pret) => {
      // Pré-remplir le formulaire avec les données du prêt rejeté
      router.push({
        path: '/pret/new',
        query: {
          montant: pret.montant,
          duree: pret.duree,
          raison: pret.raison,
        },
      });
    };

    const calculateMontantTotal = (pret: Pret) => {
      const montantInteret = (pret.montant * pret.tauxInteret) / 100;
      return pret.montant + montantInteret;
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

    const formatStatut = (statut: string) => {
      const mapping: Record<string, string> = {
        EN_ATTENTE: 'En attente',
        APPROUVE: 'Approuvé',
        REJETE: 'Rejeté',
        REMBOURSE: 'Remboursé',
      };
      return mapping[statut] || statut;
    };

    const getStatutLabel = (statut: string) => {
      return formatStatut(statut);
    };

    const getStatusIcon = (statut: string) => {
      const icons: Record<string, string> = {
        EN_ATTENTE: 'clock',
        APPROUVE: 'check-circle',
        REJETE: 'times-circle',
        REMBOURSE: 'receipt',
      };
      return icons[statut] || 'question-circle';
    };

    const getTimelineStatus = (pret: Pret, step: string) => {
      if (step === 'processing') {
        return pret.statut !== 'EN_ATTENTE' ? 'completed' : 'current';
      }
      if (step === 'final') {
        if (pret.statut === 'EN_ATTENTE') return 'pending';
        return pret.statut === 'APPROUVE' ? 'completed success' : pret.statut === 'REMBOURSE' ? 'completed info' : 'completed error';
      }
      return 'pending';
    };

    const getFinalStatusLabel = (statut: string) => {
      const labels: Record<string, string> = {
        EN_ATTENTE: 'En attente',
        APPROUVE: 'Approuvé',
        REJETE: 'Rejeté',
        REMBOURSE: 'Remboursé',
      };
      return labels[statut] || 'Terminé';
    };

    const getMessageType = (statut: string) => {
      const types: Record<string, string> = {
        APPROUVE: 'success',
        REJETE: 'error',
        REMBOURSE: 'info',
      };
      return types[statut] || 'warning';
    };

    const getMessageIcon = (statut: string) => {
      const icons: Record<string, string> = {
        APPROUVE: 'check-circle',
        REJETE: 'exclamation-triangle',
        REMBOURSE: 'info-circle',
      };
      return icons[statut] || 'info-circle';
    };

    const getMessageTitle = (statut: string) => {
      const titles: Record<string, string> = {
        APPROUVE: 'Commentaire',
        REJETE: 'Motif du rejet',
        REMBOURSE: 'Information',
      };
      return titles[statut] || 'Message';
    };

    onMounted(async () => {
      await retrievePrets();
    });

    return {
      prets,
      filteredPrets,
      isFetching,
      filterStatut,
      pretsEnAttente,
      pretsApprouves,
      pretsRejetes,
      pretsRembourses,
      montantTotalApprouve,
      handleSyncList,
      viewPretDetails,
      createNewRequest,
      calculateMontantTotal,
      formatCurrency,
      formatDate,
      formatRelativeDate,
      formatStatut,
      getStatutLabel,
      getStatusIcon,
      getTimelineStatus,
      getFinalStatusLabel,
      getMessageType,
      getMessageIcon,
      getMessageTitle,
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

.header-actions {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.btn-refresh {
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
  font-weight: 500;
  backdrop-filter: blur(10px);
}

.btn-refresh:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

.btn-refresh:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-refresh.loading {
  background: rgba(255, 255, 255, 0.05);
}

.refresh-icon {
  width: 20px;
  display: flex;
  justify-content: center;
}

.btn-new-loan {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  background: linear-gradient(135deg, #27ae60, #229954);
  border: none;
  color: white;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(39, 174, 96, 0.3);
}

.btn-new-loan:hover {
  background: linear-gradient(135deg, #229954, #27ae60);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(39, 174, 96, 0.4);
}

.btn-plus-icon {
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
.stat-accent .stat-background {
  color: #9b59b6;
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
.stat-accent .stat-icon {
  color: #9b59b6;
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
.chip-dot.repaid {
  background: #9b59b6;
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
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border: none;
  color: white;
  padding: 1rem 2rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(253, 152, 34, 0.3);
}

.btn-explore:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(253, 152, 34, 0.4);
}

/* Grille des prêts */
.prets-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(480px, 1fr));
  gap: 1.5rem;
}

.pret-card {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid #e2e8f0;
  position: relative;
}

.pret-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(52, 152, 219, 0.15);
}

.pret-card.status-en_attente {
  border-left: 4px solid #fd9822;
}

.pret-card.status_approuve {
  border-left: 4px solid #27ae60;
}

.pret-card.status_rejete {
  border-left: 4px solid #e74c3c;
}

.pret-card.status_rembourse {
  border-left: 4px solid #9b59b6;
}

/* En-tête */
.pret-header {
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

.status-badge.approuve {
  background: rgba(39, 174, 96, 0.1);
  color: #27ae60;
}

.status-badge.rejete {
  background: rgba(231, 76, 60, 0.1);
  color: #e74c3c;
}

.status-badge.rembourse {
  background: rgba(155, 89, 182, 0.1);
  color: #9b59b6;
}

.pret-reference {
  color: #7f8c8d;
  font-size: 0.85rem;
  font-weight: 500;
  background: #f8f9fa;
  padding: 0.3rem 0.6rem;
  border-radius: 6px;
}

/* Corps */
.pret-body {
  padding: 1.5rem;
}

/* Section montant */
.loan-amount-section {
  text-align: center;
  margin-bottom: 1.5rem;
  padding-bottom: 1.5rem;
  border-bottom: 2px solid #e2e8f0;
}

.loan-amount {
  margin: 0 0 1rem 0;
  font-size: 2.5rem;
  font-weight: 800;
  color: #2c3e50;
  background: linear-gradient(135deg, #3498db, #2980b9);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.loan-purpose {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  color: #4a5568;
  font-size: 0.95rem;
  font-weight: 500;
}

.purpose-icon {
  color: #fd9822;
  font-size: 1rem;
}

/* Détails du prêt */
.loan-details {
  margin-bottom: 1.5rem;
}

.detail-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
  margin-bottom: 1rem;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.8rem;
  background: #f8f9fa;
  border-radius: 12px;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.detail-item:hover {
  background: #e9ecef;
  transform: translateX(5px);
  border-color: #e2e8f0;
}

.detail-item.highlight {
  background: linear-gradient(135deg, rgba(253, 152, 34, 0.1), rgba(253, 152, 34, 0.05));
  border-color: rgba(253, 152, 34, 0.2);
  grid-column: 1 / -1;
}

.detail-icon {
  width: 20px;
  display: flex;
  justify-content: center;
  color: #3498db;
  font-size: 1rem;
}

.detail-item.highlight .detail-icon {
  color: #fd9822;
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
  font-weight: 700;
}

.detail-value.total-amount {
  color: #e74c3c;
  font-size: 1rem;
}

/* Date limite */
.deadline-section {
  background: linear-gradient(135deg, #fff3cd, #ffeaa7);
  border: 1px solid #ffeaa7;
  border-radius: 12px;
  padding: 1rem;
  margin-top: 1rem;
}

.deadline-content {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.deadline-icon {
  color: #f39c12;
  font-size: 1.2rem;
}

.deadline-label {
  display: block;
  font-size: 0.8rem;
  color: #7d6608;
  font-weight: 600;
}

.deadline-date {
  display: block;
  font-size: 0.9rem;
  color: #e67e22;
  font-weight: 700;
}

/* Timeline */
.loan-timeline {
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

.timeline-item.completed.info .timeline-dot {
  background: #9b59b6;
  border-color: #9b59b6;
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

/* Informations supplémentaires */
.additional-info {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
  margin: 1.5rem 0;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.8rem;
  background: #f8f9fa;
  border-radius: 10px;
}

.info-icon {
  color: #3498db;
  font-size: 1rem;
  width: 16px;
  text-align: center;
}

.info-content {
  display: flex;
  flex-direction: column;
}

.info-label {
  font-size: 0.75rem;
  color: #7f8c8d;
  text-transform: uppercase;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.info-value {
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

.status-message.info {
  background: rgba(52, 152, 219, 0.1);
  border: 1px solid rgba(52, 152, 219, 0.2);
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
.status-message.info .message-icon {
  color: #3498db;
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
.pret-footer {
  padding: 1.5rem;
  background: #f8f9fa;
  border-top: 1px solid #e2e8f0;
  display: flex;
  gap: 0.75rem;
}

.btn-view-details {
  flex: 1;
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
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

.btn-view-details:hover {
  background: linear-gradient(135deg, #1a4d6d 0%, #0e2f45 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(14, 47, 69, 0.3);
}

.btn-new-request {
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

.btn-new-request:hover {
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

.btn-view-details:hover .btn-arrow {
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

  .header-actions {
    width: 100%;
    justify-content: space-between;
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

  .prets-grid {
    grid-template-columns: 1fr;
  }

  .detail-row {
    grid-template-columns: 1fr;
  }

  .filter-chips {
    flex-direction: column;
  }

  .filter-chip {
    justify-content: space-between;
  }

  .pret-footer {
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

  .pret-card {
    margin: 0.5rem;
  }

  .stat-card {
    padding: 1.5rem;
  }

  .stat-info h3 {
    font-size: 2rem;
  }

  .loan-amount {
    font-size: 2rem;
  }
}
</style>
