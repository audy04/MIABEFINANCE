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
                <font-awesome-icon icon="search"></font-awesome-icon>
              </div>
              <div>
                <h1>Tontines disponibles</h1>
                <p>Rejoignez de nouvelles tontines et développez votre épargne</p>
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
              <h3>{{ tontinesDisponibles.length }}</h3>
              <p>Tontines disponibles</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="trending-up"></font-awesome-icon>
            </div>
          </div>
        </div>

        <div class="stat-card stat-secondary">
          <div class="stat-background">
            <div class="stat-wave"></div>
          </div>
          <div class="stat-content">
            <div class="stat-icon">
              <font-awesome-icon icon="users"></font-awesome-icon>
            </div>
            <div class="stat-info">
              <h3>{{ placesTotales }}</h3>
              <p>Places disponibles</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="user-plus"></font-awesome-icon>
            </div>
          </div>
        </div>

        <div class="stat-card stat-accent">
          <div class="stat-background">
            <div class="stat-wave"></div>
          </div>
          <div class="stat-content">
            <div class="stat-icon">
              <font-awesome-icon icon="clock"></font-awesome-icon>
            </div>
            <div class="stat-info">
              <h3>{{ nombreDemandesEnAttente }}</h3>
              <p>Demandes en attente</p>
            </div>
            <div class="stat-trend">
              <font-awesome-icon icon="hourglass-half"></font-awesome-icon>
            </div>
          </div>
        </div>
      </div>

      <!-- Section de recherche et filtres -->
      <div class="search-filters-section">
        <div class="search-container">
          <div class="search-input-wrapper">
            <font-awesome-icon icon="search" class="search-icon"></font-awesome-icon>
            <input type="text" class="search-input" placeholder="Rechercher une tontine par nom, code ou agence..." v-model="searchQuery" />
            <button v-if="searchQuery" class="clear-search" @click="searchQuery = ''">
              <font-awesome-icon icon="times"></font-awesome-icon>
            </button>
          </div>
        </div>

        <div class="filters-container">
          <div class="filter-group">
            <label class="filter-label">Filtrer par fréquence :</label>
            <div class="filter-chips">
              <button class="filter-chip" :class="{ active: filterFrequence === 'all' }" @click="filterFrequence = 'all'">
                <span class="chip-dot all"></span>
                Toutes
              </button>
              <button class="filter-chip" :class="{ active: filterFrequence === 'QUOTIDIEN' }" @click="filterFrequence = 'QUOTIDIEN'">
                <span class="chip-dot daily"></span>
                Quotidien
              </button>
              <button class="filter-chip" :class="{ active: filterFrequence === 'HEBDOMADAIRE' }" @click="filterFrequence = 'HEBDOMADAIRE'">
                <span class="chip-dot weekly"></span>
                Hebdomadaire
              </button>
              <button class="filter-chip" :class="{ active: filterFrequence === 'MENSUEL' }" @click="filterFrequence = 'MENSUEL'">
                <span class="chip-dot monthly"></span>
                Mensuel
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Contenu principal -->
      <div class="main-content">
        <!-- État de chargement -->
        <div v-if="isFetching" class="loading-state">
          <div class="loading-spinner">
            <div class="spinner"></div>
          </div>
          <p>Recherche des tontines disponibles...</p>
        </div>

        <!-- État vide -->
        <div v-else-if="filteredTontines.length === 0" class="empty-state">
          <div class="empty-icon">
            <font-awesome-icon icon="search"></font-awesome-icon>
          </div>
          <h3>Aucune tontine trouvée</h3>
          <p v-if="searchQuery">Aucune tontine ne correspond à votre recherche "{{ searchQuery }}"</p>
          <p v-else-if="filterFrequence !== 'all'">
            Aucune tontine {{ formatFrequence(filterFrequence).toLowerCase() }} disponible pour le moment.
          </p>
          <p v-else>Aucune tontine disponible pour le moment. Revenez plus tard pour découvrir de nouvelles opportunités.</p>
          <div class="empty-actions">
            <button
              class="btn-secondary"
              @click="
                searchQuery = '';
                filterFrequence = 'all';
              "
            >
              <font-awesome-icon icon="redo" class="mr-2"></font-awesome-icon>
              Réinitialiser les filtres
            </button>
          </div>
        </div>

        <!-- Grille des tontines disponibles -->
        <div v-else class="tontines-grid">
          <div
            v-for="tontine in filteredTontines"
            :key="tontine.id"
            class="tontine-card"
            :class="{ 'has-pending-request': tontine.demandeEnAttente }"
          >
            <!-- En-tête avec badge de places -->
            <div class="tontine-header">
              <div class="availability-badge">
                <font-awesome-icon icon="user-friends" class="mr-1"></font-awesome-icon>
                {{ tontine.placesDisponibles }} place{{ tontine.placesDisponibles > 1 ? 's' : '' }} disponible{{
                  tontine.placesDisponibles > 1 ? 's' : ''
                }}
              </div>
              <div class="tontine-actions">
                <button class="btn-action info" @click="showTontineDetails(tontine)" title="Voir les détails">
                  <font-awesome-icon icon="info-circle"></font-awesome-icon>
                </button>
              </div>
            </div>

            <!-- Corps de la carte -->
            <div class="tontine-body">
              <div class="tontine-title-section">
                <h3 class="tontine-name">{{ tontine.nom }}</h3>
                <span class="tontine-code">#{{ tontine.codeTontine }}</span>
              </div>

              <div class="tontine-description" v-if="tontine.description">
                <p>{{ tontine.description }}</p>
              </div>

              <!-- Statistiques principales -->
              <div class="tontine-stats">
                <div class="stat-row">
                  <div class="stat-item highlight">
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
                </div>

                <div class="stat-row">
                  <div class="stat-item">
                    <div class="stat-icon">
                      <font-awesome-icon icon="users"></font-awesome-icon>
                    </div>
                    <div class="stat-details">
                      <span class="stat-label">Participants</span>
                      <span class="stat-value"> {{ tontine.nombreParticipantsActuels }}/{{ tontine.nombreParticipantsMax }} </span>
                    </div>
                  </div>

                  <div class="stat-item">
                    <div class="stat-icon">
                      <font-awesome-icon icon="building"></font-awesome-icon>
                    </div>
                    <div class="stat-details">
                      <span class="stat-label">Agence</span>
                      <span class="stat-value">{{ tontine.nomAgence }}</span>
                    </div>
                  </div>
                </div>

                <div class="stat-row">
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

              <!-- Bannière demande en attente -->
              <div v-if="tontine.demandeEnAttente" class="pending-request-banner">
                <div class="banner-content">
                  <font-awesome-icon icon="clock" class="banner-icon"></font-awesome-icon>
                  <div class="banner-text">
                    <strong>Demande en attente</strong>
                    <span>Votre demande d'adhésion est en cours de traitement</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- Pied de carte avec CTA -->
            <div class="tontine-footer">
              <button
                class="btn-join"
                :class="{
                  pending: tontine.demandeEnAttente,
                  loading: demandeEnCours,
                }"
                @click="demanderAdhesion(tontine)"
                :disabled="demandeEnCours || tontine.demandeEnAttente"
              >
                <template v-if="tontine.demandeEnAttente">
                  <font-awesome-icon icon="clock" class="btn-icon"></font-awesome-icon>
                  Demande en attente
                </template>
                <template v-else>
                  <font-awesome-icon icon="user-plus" class="btn-icon"></font-awesome-icon>
                  Rejoindre cette tontine
                  <font-awesome-icon icon="chevron-right" class="btn-arrow"></font-awesome-icon>
                </template>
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

interface TontineDisponible {
  id: number;
  codeTontine: string;
  nom: string;
  description?: string;
  montantCotisation: number;
  frequence: string;
  dateDebut: string;
  dateFin?: string;
  statut: string;
  nombreParticipantsMax: number;
  nombreParticipantsActuels: number;
  placesDisponibles: number;
  nomAgence: string;
  demandeEnAttente: boolean;
}

export default defineComponent({
  name: 'TontinesDisponiblesClient',
  components: {
    SidebarClient,
  },
  setup() {
    const router = useRouter();

    const tontinesDisponibles = ref<TontineDisponible[]>([]);
    const isFetching = ref(false);
    const searchQuery = ref('');
    const filterFrequence = ref('all');
    const demandeEnCours = ref(false);
    const clientId = ref<number | null>(null);
    const nombreDemandesEnAttente = ref(0);

    const filteredTontines = computed(() => {
      let result = tontinesDisponibles.value;

      // Filtre par recherche
      if (searchQuery.value) {
        const query = searchQuery.value.toLowerCase();
        result = result.filter(
          t =>
            t.nom.toLowerCase().includes(query) ||
            t.codeTontine.toLowerCase().includes(query) ||
            t.nomAgence?.toLowerCase().includes(query),
        );
      }

      // Filtre par fréquence
      if (filterFrequence.value !== 'all') {
        result = result.filter(t => t.frequence === filterFrequence.value);
      }

      return result;
    });

    const placesTotales = computed(() => {
      return tontinesDisponibles.value.reduce((sum, t) => sum + t.placesDisponibles, 0);
    });

    const retrieveTontinesDisponibles = async () => {
      isFetching.value = true;
      try {
        // Simulation de données - À remplacer par votre appel API
        await new Promise(resolve => setTimeout(resolve, 1500));
        const response = await axios.get('/api/client/tontines-disponibles');
        tontinesDisponibles.value = response.data.tontinesDisponibles || [];
        clientId.value = response.data.clientId;
        nombreDemandesEnAttente.value = response.data.nombreDemandesEnAttente || 0;
      } catch (err) {
        console.error('Erreur lors de la récupération des tontines disponibles:', err);
        await Swal.fire({
          icon: 'error',
          title: 'Erreur',
          text: 'Erreur lors du chargement des tontines disponibles',
          background: '#fff',
          color: '#2c3e50',
          confirmButtonColor: '#fd9822',
        });
      } finally {
        isFetching.value = false;
      }
    };

    const handleSyncList = () => {
      retrieveTontinesDisponibles();
    };

    const showTontineDetails = (tontine: TontineDisponible) => {
      Swal.fire({
        title: tontine.nom,
        html: `
          <div style="text-align: left;">
            <p><strong>Code:</strong> ${tontine.codeTontine}</p>
            <p><strong>Cotisation:</strong> ${formatCurrency(tontine.montantCotisation)}</p>
            <p><strong>Fréquence:</strong> ${formatFrequence(tontine.frequence)}</p>
            <p><strong>Participants:</strong> ${tontine.nombreParticipantsActuels}/${tontine.nombreParticipantsMax}</p>
            <p><strong>Agence:</strong> ${tontine.nomAgence}</p>
            <p><strong>Début:</strong> ${formatDate(tontine.dateDebut)}</p>
            ${tontine.dateFin ? `<p><strong>Fin prévue:</strong> ${formatDate(tontine.dateFin)}</p>` : ''}
            ${tontine.description ? `<p><strong>Description:</strong> ${tontine.description}</p>` : ''}
          </div>
        `,
        icon: 'info',
        confirmButtonColor: '#fd9822',
        background: '#fff',
        color: '#2c3e50',
      });
    };

    const demanderAdhesion = async (tontine: TontineDisponible) => {
      if (tontine.demandeEnAttente) {
        return;
      }

      const result = await Swal.fire({
        title: "Demande d'adhésion",
        html: `
          <div style="text-align: center;">
            <div style="font-size: 3rem; color: #fd9822; margin-bottom: 1rem;">
              <font-awesome-icon icon="user-plus"></font-awesome-icon>
            </div>
            <p style="font-size: 1.2rem; margin-bottom: 0.5rem;"><strong>${tontine.nom}</strong></p>
            <p style="color: #7f8c8d; margin-bottom: 1.5rem;">Souhaitez-vous rejoindre cette tontine ?</p>
            <div style="background: #f8f9fa; padding: 1rem; border-radius: 10px; text-align: left;">
              <p style="margin: 0.3rem 0;"><strong>Cotisation:</strong> ${formatCurrency(tontine.montantCotisation)}</p>
              <p style="margin: 0.3rem 0;"><strong>Fréquence:</strong> ${formatFrequence(tontine.frequence)}</p>
              <p style="margin: 0.3rem 0;"><strong>Places disponibles:</strong> ${tontine.placesDisponibles}</p>
            </div>
          </div>
        `,
        icon: 'question',
        showCancelButton: true,
        confirmButtonColor: '#27ae60',
        cancelButtonColor: '#6c757d',
        confirmButtonText: 'Oui, envoyer la demande',
        cancelButtonText: 'Annuler',
        background: '#fff',
        color: '#2c3e50',
      });

      if (result.isConfirmed) {
        demandeEnCours.value = true;
        try {
          await axios.post(`/api/client/${clientId.value}/tontines/${tontine.id}/demande-adhesion`);

          await Swal.fire({
            title: 'Demande envoyée !',
            html: `
              <div style="text-align: center;">
                <div style="font-size: 4rem; color: #27ae60; margin-bottom: 1rem;">
                  <font-awesome-icon icon="check-circle"></font-awesome-icon>
                </div>
                <p style="font-size: 1.1rem;">Votre demande a été envoyée avec succès.</p>
                <p style="color: #7f8c8d;">Un agent traitera votre demande sous peu.</p>
              </div>
            `,
            confirmButtonColor: '#fd9822',
            background: '#fff',
            color: '#2c3e50',
          });

          // Recharger les données
          await retrieveTontinesDisponibles();
        } catch (error: any) {
          console.error('Erreur demande adhésion:', error);
          const message = error.response?.data?.message || "Erreur lors de l'envoi de la demande";
          await Swal.fire({
            icon: 'error',
            title: 'Erreur',
            text: message,
            confirmButtonColor: '#fd9822',
            background: '#fff',
            color: '#2c3e50',
          });
        } finally {
          demandeEnCours.value = false;
        }
      }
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
      const mapping: Record<string, string> = {
        QUOTIDIEN: 'Quotidien',
        HEBDOMADAIRE: 'Hebdomadaire',
        MENSUEL: 'Mensuel',
        TRIMESTRIEL: 'Trimestriel',
        ANNUEL: 'Annuel',
      };
      return mapping[frequence] || frequence;
    };

    onMounted(async () => {
      await retrieveTontinesDisponibles();
    });

    return {
      tontinesDisponibles,
      filteredTontines,
      isFetching,
      searchQuery,
      filterFrequence,
      demandeEnCours,
      placesTotales,
      nombreDemandesEnAttente,
      handleSyncList,
      demanderAdhesion,
      showTontineDetails,
      formatCurrency,
      formatDate,
      formatFrequence,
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

/* Recherche et Filtres */
.search-filters-section {
  background: white;
  margin: 0 2.5rem 2rem;
  padding: 2rem;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
}

.search-container {
  margin-bottom: 1.5rem;
}

.search-input-wrapper {
  position: relative;
  max-width: 600px;
  margin: 0 auto;
}

.search-icon {
  position: absolute;
  left: 1.2rem;
  top: 50%;
  transform: translateY(-50%);
  color: #7f8c8d;
  font-size: 1.1rem;
}

.search-input {
  width: 100%;
  padding: 1rem 1rem 1rem 3rem;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s ease;
  background: #f8f9fa;
}

.search-input:focus {
  outline: none;
  border-color: #fd9822;
  background: white;
  box-shadow: 0 0 0 3px rgba(253, 152, 34, 0.1);
}

.clear-search {
  position: absolute;
  right: 1rem;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #7f8c8d;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.clear-search:hover {
  background: #e2e8f0;
  color: #2c3e50;
}

.filters-container {
  border-top: 1px solid #e2e8f0;
  padding-top: 1.5rem;
}

.filter-group {
  text-align: center;
}

.filter-label {
  display: block;
  margin-bottom: 1rem;
  color: #2c3e50;
  font-weight: 600;
  font-size: 0.95rem;
}

.filter-chips {
  display: flex;
  gap: 0.75rem;
  justify-content: center;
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
  background: #6c757d;
}
.chip-dot.daily {
  background: #27ae60;
}
.chip-dot.weekly {
  background: #3498db;
}
.chip-dot.monthly {
  background: #fd9822;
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

.empty-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

.btn-secondary {
  background: #3498db;
  border: none;
  color: white;
  padding: 0.75rem 1.5rem;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.btn-secondary:hover {
  background: #2980b9;
  transform: translateY(-2px);
}

/* Grille des tontines */
.tontines-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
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

.tontine-card.has-pending-request {
  border-left: 4px solid #f39c12;
}

/* En-tête */
.tontine-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 1.5rem 1.5rem 1rem;
}

.availability-badge {
  background: linear-gradient(135deg, #27ae60, #229954);
  color: white;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 0.3rem;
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
  font-size: 0.9rem;
}

.btn-action.info:hover {
  background: #3498db;
  color: white;
  border-color: #3498db;
}

/* Corps */
.tontine-body {
  padding: 0 1.5rem 1.5rem;
}

.tontine-title-section {
  margin-bottom: 1.5rem;
}

.tontine-name {
  margin: 0 0 0.5rem 0;
  color: #2c3e50;
  font-size: 1.4rem;
  font-weight: 700;
  line-height: 1.3;
}

.tontine-code {
  color: #7f8c8d;
  font-size: 0.85rem;
  font-weight: 500;
  background: #f8f9fa;
  padding: 0.3rem 0.6rem;
  border-radius: 6px;
}

.tontine-description {
  background: #f8f9fa;
  padding: 1rem;
  border-radius: 12px;
  margin-bottom: 1.5rem;
  border-left: 3px solid #3498db;
}

.tontine-description p {
  margin: 0;
  color: #4a5568;
  font-size: 0.9rem;
  line-height: 1.5;
}

/* Statistiques */
.tontine-stats {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.stat-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.8rem;
  background: #f8f9fa;
  border-radius: 12px;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.stat-item:hover {
  background: #e9ecef;
  transform: translateX(5px);
  border-color: #e2e8f0;
}

.stat-item.highlight {
  background: linear-gradient(135deg, rgba(253, 152, 34, 0.1), rgba(253, 152, 34, 0.05));
  border-color: rgba(253, 152, 34, 0.2);
}

.stat-icon {
  width: 20px;
  display: flex;
  justify-content: center;
  color: #3498db;
  font-size: 1rem;
}

.stat-item.highlight .stat-icon {
  color: #fd9822;
}

.stat-details {
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: 0.7rem;
  color: #7f8c8d;
  text-transform: uppercase;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.stat-value {
  font-size: 0.9rem;
  color: #2c3e50;
  font-weight: 700;
}

/* Bannière demande en attente */
.pending-request-banner {
  background: linear-gradient(135deg, #fff3cd, #ffeaa7);
  border: 1px solid #ffeaa7;
  border-radius: 12px;
  padding: 1rem;
  margin-top: 1rem;
}

.banner-content {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.banner-icon {
  color: #f39c12;
  font-size: 1.2rem;
}

.banner-text {
  display: flex;
  flex-direction: column;
}

.banner-text strong {
  color: #e67e22;
  font-size: 0.9rem;
}

.banner-text span {
  color: #7d6608;
  font-size: 0.8rem;
}

/* Pied de carte */
.tontine-footer {
  padding: 1.5rem;
  background: #f8f9fa;
  border-top: 1px solid #e2e8f0;
}

.btn-join {
  width: 100%;
  background: linear-gradient(135deg, #27ae60, #229954);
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
  font-size: 1rem;
  position: relative;
  overflow: hidden;
}

.btn-join::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.btn-join:hover:not(:disabled):not(.pending)::before {
  left: 100%;
}

.btn-join:hover:not(:disabled):not(.pending) {
  background: linear-gradient(135deg, #229954, #27ae60);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(39, 174, 96, 0.3);
}

.btn-join.pending {
  background: #95a5a6;
  cursor: not-allowed;
}

.btn-join.loading {
  background: #bdc3c7;
  cursor: wait;
}

.btn-join:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-icon {
  font-size: 1rem;
}

.btn-arrow {
  font-size: 0.8rem;
  transition: transform 0.3s ease;
}

.btn-join:hover .btn-arrow {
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
    grid-template-columns: 1fr;
    padding: 1rem;
    gap: 1rem;
  }

  .search-filters-section {
    margin: 0 1rem 1rem;
    padding: 1.5rem;
  }

  .main-content {
    padding: 0 1rem 1rem;
  }

  .tontines-grid {
    grid-template-columns: 1fr;
  }

  .stat-row {
    grid-template-columns: 1fr;
  }

  .filter-chips {
    justify-content: stretch;
  }

  .filter-chip {
    flex: 1;
    justify-content: center;
    min-width: 120px;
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

  .empty-actions {
    flex-direction: column;
  }
}
</style>
