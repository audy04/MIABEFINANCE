<template>
  <div class="historique-paiements-container">
    <div class="card">
      <div class="card-header bg-info text-white">
        <h4 class="mb-0">
          <i class="bi bi-clock-history me-2"></i>
          Historique des Paiements
        </h4>
      </div>
      <div class="card-body">
        <!-- Filtres -->
        <div class="row mb-3">
          <div class="col-md-6">
            <input v-model="recherche" type="text" class="form-control" placeholder="Rechercher..." />
          </div>
          <div class="col-md-6">
            <select v-model="filtreStatut" class="form-select">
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
</template>

<script lang="ts">
import { defineComponent, ref, computed, onMounted } from 'vue';
import axios from 'axios';

export default defineComponent({
  name: 'HistoriquePaiements',
  setup() {
    const paiements = ref([]);
    const chargement = ref(true);
    const recherche = ref('');
    const filtreStatut = ref('');
    const paiementSelectionne = ref(null);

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
        const userResponse = await axios.get('/api/account');
        const userId = userResponse.data.id;

        const response = await axios.get(`/api/paiements/client/${userId}`);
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
      verifierStatut,
      afficherDetails,
      fermerDetails,
      formatDate,
      formatDateComplete,
      formatMontant,
      getStatutLabel,
      getStatutBadgeClass,
    };
  },
});
</script>

<style scoped>
.historique-paiements-container {
  margin: 20px auto;
  max-width: 1200px;
}

.card {
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.table {
  margin-bottom: 0;
}

.modal.show {
  display: block;
}
</style>
