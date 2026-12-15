<template>
  <div class="page-layout">
    <SidebarClient v-if="isClient" />
    <SidebarGerant v-else-if="isGerant" />
    <SidebarAgent v-else-if="isAgent" />
    <div class="main-content">
      <div class="historique-paiements-container">
        <div class="card">
          <div class="card-header">
            <div class="header-content">
              <div class="icon-wrapper">
                <i class="bi bi-clock-history"></i>
              </div>
              <div class="header-text">
                <h4 class="mb-0">Historique des Paiements</h4>
                <p class="subtitle">Consultez l'historique de vos transactions</p>
              </div>
            </div>
          </div>
          <div class="card-body">
            <!-- Filtres -->
            <div class="filters-section">
              <div class="search-input-wrapper">
                <i class="bi bi-search search-icon"></i>
                <input v-model="recherche" type="text" class="search-input" placeholder="Rechercher par référence, tontine..." />
              </div>
              <div class="filter-select-wrapper">
                <i class="bi bi-filter filter-icon"></i>
                <select v-model="filtreStatut" class="filter-select">
                  <option value="">Tous les statuts</option>
                  <option value="APPROUVE">Approuvé</option>
                  <option value="EN_ATTENTE">En attente</option>
                  <option value="ECHOUE">Échoué</option>
                  <option value="ANNULE">Annulé</option>
                </select>
              </div>
            </div>

            <!-- Chargement -->
            <div v-if="chargement" class="text-center py-4">
              <div class="spinner-border text-primary" role="status">
                <span class="visually-hidden">Chargement...</span>
              </div>
            </div>

            <!-- Liste des paiements -->
            <div v-else-if="paiementsFiltres.length > 0" class="table-responsive">
              <table class="table table-hover">
                <thead>
                  <tr>
                    <th>Date</th>
                    <th v-if="afficherColonneClient">Client</th>
                    <th>Tontine</th>
                    <th>Montant</th>
                    <th>Moyen</th>
                    <th>Statut</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="paiement in paiementsFiltres" :key="paiement.id">
                    <td>{{ formatDate(paiement.dateCreation) }}</td>
                    <td v-if="afficherColonneClient">{{ formatNomClient(paiement) }}</td>
                    <td>{{ paiement.tontineNom || 'N/A' }}</td>
                    <td class="fw-bold">{{ formatMontant(paiement.montant) }} FCFA</td>
                    <td>{{ paiement.moyenPaiement || 'Mobile Money' }}</td>
                    <td>
                      <span :class="['badge', getStatutBadgeClass(paiement.statut)]">
                        {{ getStatutLabel(paiement.statut) }}
                      </span>
                    </td>
                    <td>
                      <button
                        v-if="paiement.statut === 'EN_ATTENTE'"
                        class="btn btn-sm btn-outline-primary"
                        @click="verifierStatut(paiement.transactionIdFedapay)"
                        title="Vérifier le statut"
                      >
                        <i class="bi bi-arrow-clockwise"></i>
                      </button>
                      <button class="btn btn-sm btn-outline-info ms-1" @click="afficherDetails(paiement)" title="Détails">
                        <i class="bi bi-eye"></i>
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <!-- Aucun paiement -->
            <div v-else class="text-center py-4 text-muted">
              <i class="bi bi-inbox" style="font-size: 3rem"></i>
              <p class="mt-2">Aucun paiement trouvé</p>
            </div>
          </div>
        </div>

        <!-- Modal de détails -->
        <div v-if="paiementSelectionne" class="modal fade show d-block" tabindex="-1" style="background: rgba(0, 0, 0, 0.5)">
          <div class="modal-dialog">
            <div class="modal-content">
              <div class="modal-header">
                <h5 class="modal-title">Détails du Paiement</h5>
                <button type="button" class="btn-close" @click="fermerDetails"></button>
              </div>
              <div class="modal-body">
                <dl class="row">
                  <dt class="col-sm-5">Référence:</dt>
                  <dd class="col-sm-7">{{ paiementSelectionne.referenceExterne }}</dd>

                  <dt class="col-sm-5">Montant:</dt>
                  <dd class="col-sm-7 fw-bold">{{ formatMontant(paiementSelectionne.montant) }} FCFA</dd>

                  <dt class="col-sm-5">Tontine:</dt>
                  <dd class="col-sm-7">{{ paiementSelectionne.tontineNom || 'N/A' }}</dd>

                  <dt class="col-sm-5">Date de création:</dt>
                  <dd class="col-sm-7">{{ formatDateComplete(paiementSelectionne.dateCreation) }}</dd>

                  <dt class="col-sm-5">Date de paiement:</dt>
                  <dd class="col-sm-7">
                    {{ paiementSelectionne.datePaiement ? formatDateComplete(paiementSelectionne.datePaiement) : 'N/A' }}
                  </dd>

                  <dt class="col-sm-5">Statut:</dt>
                  <dd class="col-sm-7">
                    <span :class="['badge', getStatutBadgeClass(paiementSelectionne.statut)]">
                      {{ getStatutLabel(paiementSelectionne.statut) }}
                    </span>
                  </dd>

                  <dt class="col-sm-5">Numéro de téléphone:</dt>
                  <dd class="col-sm-7">{{ paiementSelectionne.numeroTelephone || 'N/A' }}</dd>

                  <dt class="col-sm-5">Moyen de paiement:</dt>
                  <dd class="col-sm-7">{{ paiementSelectionne.moyenPaiement || 'Mobile Money' }}</dd>

                  <dt v-if="paiementSelectionne.description" class="col-sm-5">Description:</dt>
                  <dd v-if="paiementSelectionne.description" class="col-sm-7">{{ paiementSelectionne.description }}</dd>

                  <dt v-if="paiementSelectionne.messageErreur" class="col-sm-5">Message d'erreur:</dt>
                  <dd v-if="paiementSelectionne.messageErreur" class="col-sm-7 text-danger">
                    {{ paiementSelectionne.messageErreur }}
                  </dd>
                </dl>
              </div>
              <div class="modal-footer">
                <button type="button" class="btn btn-secondary" @click="fermerDetails">Fermer</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, computed, onMounted } from 'vue';
import SidebarClient from '@/Sidebar/sidebar-client.vue';
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';
import axios from 'axios';

export default defineComponent({
  name: 'HistoriquePaiements',
  components: {
    SidebarClient,
    SidebarGerant,
    SidebarAgent,
  },
  setup() {
    const paiements = ref([]);
    const chargement = ref(true);
    const recherche = ref('');
    const filtreStatut = ref('');
    const paiementSelectionne = ref(null);
    const afficherColonneClient = ref(false);
    const isClient = ref(false);
    const isGerant = ref(false);
    const isAgent = ref(false);

    const paiementsFiltres = computed(() => {
      let results = paiements.value;

      if (filtreStatut.value) {
        results = results.filter(p => p.statut === filtreStatut.value);
      }

      if (recherche.value) {
        const query = recherche.value.toLowerCase();
        results = results.filter(
          p =>
            p.referenceExterne?.toLowerCase().includes(query) ||
            p.tontineNom?.toLowerCase().includes(query) ||
            p.description?.toLowerCase().includes(query),
        );
      }

      return results;
    });

    const chargerPaiements = async () => {
      try {
        chargement.value = true;

        // Vérifier le rôle de l'utilisateur pour afficher ou non la colonne Client et le bon sidebar
        const accountResponse = await axios.get('/api/account');
        const authorities = accountResponse.data.authorities || [];

        isClient.value = authorities.includes('ROLE_CLIENT');
        isGerant.value = authorities.includes('ROLE_GERANT');
        isAgent.value = authorities.includes('ROLE_AGENT');

        afficherColonneClient.value = authorities.includes('ROLE_AGENT') || authorities.includes('ROLE_GERANT');

        // Utilise le endpoint filtré automatiquement selon le rôle (CLIENT, AGENT, GERANT)
        const response = await axios.get('/api/paiements');
        paiements.value = response.data;
      } catch (error) {
        console.error('Erreur lors du chargement des paiements:', error);
      } finally {
        chargement.value = false;
      }
    };

    const verifierStatut = async (transactionId: string) => {
      try {
        const response = await axios.get(`/api/paiements/verifier/${transactionId}`);
        const paiementMisAJour = response.data;

        // Mettre à jour le paiement dans la liste
        const index = paiements.value.findIndex(p => p.transactionIdFedapay === transactionId);
        if (index !== -1) {
          paiements.value[index] = paiementMisAJour;
        }
      } catch (error) {
        console.error('Erreur lors de la vérification du statut:', error);
      }
    };

    const afficherDetails = (paiement: any) => {
      paiementSelectionne.value = paiement;
    };

    const fermerDetails = () => {
      paiementSelectionne.value = null;
    };

    const formatDate = (dateString: string) => {
      if (!dateString) return 'N/A';
      const date = new Date(dateString);
      return date.toLocaleDateString('fr-FR');
    };

    const formatDateComplete = (dateString: string) => {
      if (!dateString) return 'N/A';
      const date = new Date(dateString);
      return date.toLocaleString('fr-FR');
    };

    const formatMontant = (montant: number) => {
      return new Intl.NumberFormat('fr-FR').format(montant);
    };

    const getStatutLabel = (statut: string) => {
      const labels = {
        EN_ATTENTE: 'En attente',
        APPROUVE: 'Approuvé',
        ECHOUE: 'Échoué',
        ANNULE: 'Annulé',
        REMBOURSE: 'Remboursé',
      };
      return labels[statut] || statut;
    };

    const getStatutBadgeClass = (statut: string) => {
      const classes = {
        EN_ATTENTE: 'bg-warning',
        APPROUVE: 'bg-success',
        ECHOUE: 'bg-danger',
        ANNULE: 'bg-secondary',
        REMBOURSE: 'bg-info',
      };
      return classes[statut] || 'bg-secondary';
    };

    const formatNomClient = (paiement: any) => {
      if (paiement.clientPrenoms && paiement.clientNom) {
        return `${paiement.clientPrenoms} ${paiement.clientNom}`;
      } else if (paiement.clientNom) {
        return paiement.clientNom;
      }
      return 'N/A';
    };

    onMounted(() => {
      chargerPaiements();
    });

    return {
      paiements,
      chargement,
      recherche,
      filtreStatut,
      paiementSelectionne,
      paiementsFiltres,
      afficherColonneClient,
      isClient,
      isGerant,
      isAgent,
      verifierStatut,
      afficherDetails,
      fermerDetails,
      formatDate,
      formatDateComplete,
      formatMontant,
      formatNomClient,
      getStatutLabel,
      getStatutBadgeClass,
    };
  },
});
</script>

<style scoped>
.page-layout {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

.main-content {
  flex: 1;
  margin-left: 280px; /* Ajustez cette valeur selon la largeur de votre sidebar */
  padding: 20px;
  overflow-x: auto;
}

.historique-paiements-container {
  max-width: 1400px;
  margin: 0 auto;
}

.card {
  border: none;
  border-radius: 20px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  background: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.card-header {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  color: white;
  padding: 24px;
  border-bottom: none;
  position: relative;
  overflow: hidden;
}

.card-header::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(253, 152, 34, 0.1) 0%, transparent 70%);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 16px;
  position: relative;
  z-index: 2;
}

.icon-wrapper {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  box-shadow: 0 8px 20px rgba(253, 152, 34, 0.3);
}

.header-text h4 {
  font-weight: 700;
  margin-bottom: 4px;
}

.subtitle {
  opacity: 0.9;
  margin-bottom: 0;
  font-size: 0.9rem;
}

.card-body {
  padding: 32px;
}

.filters-section {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 1rem;
  margin-bottom: 24px;
  padding: 20px;
  background: #f8faff;
  border-radius: 12px;
  border: 2px solid #e8eeff;
}

.search-input-wrapper,
.filter-select-wrapper {
  position: relative;
}

.search-icon,
.filter-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #7f8c8d;
  font-size: 1rem;
}

.search-input,
.filter-select {
  width: 100%;
  padding: 12px 16px 12px 46px;
  border: 2px solid #e8eeff;
  border-radius: 10px;
  font-size: 0.95rem;
  transition: all 0.3s ease;
  background: white;
}

.search-input:focus,
.filter-select:focus {
  border-color: #fd9822;
  box-shadow: 0 0 0 3px rgba(253, 152, 34, 0.1);
  outline: none;
}

.filter-select-wrapper {
  min-width: 200px;
}

.table-responsive {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.table {
  margin-bottom: 0;
  border-collapse: separate;
  border-spacing: 0;
}

.table thead {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  color: white;
}

.table thead th {
  padding: 16px;
  font-weight: 600;
  text-transform: uppercase;
  font-size: 0.85rem;
  letter-spacing: 0.5px;
  border: none;
}

.table tbody tr {
  transition: all 0.3s ease;
  border-bottom: 1px solid #e8eeff;
}

.table tbody tr:hover {
  background: #f8faff;
  transform: translateX(5px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.table tbody td {
  padding: 16px;
  vertical-align: middle;
  color: #2c3e50;
}

.badge {
  padding: 6px 12px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.8rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.bg-success {
  background: linear-gradient(135deg, #27ae60, #229954);
  color: white;
}

.bg-warning {
  background: linear-gradient(135deg, #f39c12, #e67e22);
  color: white;
}

.bg-danger {
  background: linear-gradient(135deg, #e74c3c, #c0392b);
  color: white;
}

.bg-secondary {
  background: linear-gradient(135deg, #95a5a6, #7f8c8d);
  color: white;
}

.bg-info {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
}

.btn-sm {
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 0.85rem;
  transition: all 0.3s ease;
}

.btn-outline-primary {
  border: 2px solid #fd9822;
  color: #fd9822;
}

.btn-outline-primary:hover {
  background: #fd9822;
  color: white;
  transform: translateY(-2px);
}

.btn-outline-info {
  border: 2px solid #3498db;
  color: #3498db;
}

.btn-outline-info:hover {
  background: #3498db;
  color: white;
  transform: translateY(-2px);
}

.text-center.py-4 {
  padding: 3rem 0;
  color: #7f8c8d;
}

.text-center.py-4 i {
  opacity: 0.5;
}

.spinner-border {
  width: 50px;
  height: 50px;
  border-width: 4px;
}

.modal.show {
  display: block;
}

.modal-content {
  border-radius: 16px;
  border: none;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.modal-header {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  color: white;
  border-bottom: none;
  padding: 20px 24px;
  border-radius: 16px 16px 0 0;
}

.modal-title {
  font-weight: 700;
}

.btn-close {
  filter: brightness(0) invert(1);
}

.modal-body {
  padding: 24px;
}

.modal-footer {
  border-top: 1px solid #e8eeff;
  padding: 16px 24px;
}

.modal-footer .btn-secondary {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border: none;
  color: white;
  padding: 10px 20px;
  border-radius: 10px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.modal-footer .btn-secondary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(253, 152, 34, 0.4);
}

.text-danger {
  color: #e74c3c !important;
}

/* Responsive */
@media (max-width: 1024px) {
  .main-content {
    margin-left: 250px;
  }
}

@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    padding: 15px;
  }

  .historique-paiements-container {
    margin: 0;
  }

  .card-body {
    padding: 20px;
  }

  .filters-section {
    grid-template-columns: 1fr;
    padding: 15px;
  }

  .filter-select-wrapper {
    min-width: auto;
  }

  .table-responsive {
    font-size: 0.85rem;
  }

  .table thead th,
  .table tbody td {
    padding: 12px 8px;
  }
}

@media (max-width: 576px) {
  .main-content {
    padding: 10px;
  }

  .header-content {
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }
}
</style>
