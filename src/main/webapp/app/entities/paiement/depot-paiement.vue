<template>
  <div class="depot-paiement-container">
    <div class="card">
      <div class="card-header bg-primary text-white">
        <h4 class="mb-0">
          <i class="bi bi-cash-coin me-2"></i>
          Effectuer un Dépôt
        </h4>
      </div>
      <div class="card-body">
        <form @submit.prevent="effectuerDepot">
          <!-- Sélection de la tontine -->
          <div class="mb-3">
            <label for="tontine" class="form-label">Tontine <span class="text-danger">*</span></label>
            <select v-model="paiement.tontineId" id="tontine" class="form-select" required>
              <option value="">Sélectionner une tontine</option>
              <option v-for="tontine in tontines" :key="tontine.id" :value="tontine.id">
                {{ tontine.nom }} - {{ tontine.montantPeriodique }} FCFA
              </option>
            </select>
          </div>

          <!-- Montant -->
          <div class="mb-3">
            <label for="montant" class="form-label">Montant (FCFA) <span class="text-danger">*</span></label>
            <input
              v-model.number="paiement.montant"
              type="number"
              id="montant"
              class="form-control"
              placeholder="Entrer le montant"
              required
              min="100"
            />
            <small class="form-text text-muted">Montant minimum: 100 FCFA</small>
          </div>

          <!-- Numéro de téléphone -->
          <div class="mb-3">
            <label for="telephone" class="form-label">Numéro de téléphone <span class="text-danger">*</span></label>
            <input
              v-model="paiement.numeroTelephone"
              type="tel"
              id="telephone"
              class="form-control"
              placeholder="Ex: 90123456"
              required
              pattern="[0-9]{8}"
            />
            <small class="form-text text-muted">Format: 8 chiffres (ex: 90123456)</small>
          </div>

          <!-- Description -->
          <div class="mb-3">
            <label for="description" class="form-label">Description</label>
            <textarea
              v-model="paiement.description"
              id="description"
              class="form-control"
              rows="3"
              placeholder="Description optionnelle du paiement"
            ></textarea>
          </div>

          <!-- Moyens de paiement acceptés -->
          <div class="alert alert-info">
            <strong>Moyens de paiement acceptés :</strong>
            <ul class="mb-0 mt-2">
              <li>T-Money (Togocom)</li>
              <li>Flooz (Moov Africa)</li>
              <li>Carte bancaire</li>
            </ul>
          </div>

          <!-- Boutons -->
          <div class="d-flex gap-2">
            <button type="submit" class="btn btn-primary" :disabled="enCours">
              <span v-if="enCours" class="spinner-border spinner-border-sm me-2" role="status"></span>
              <i v-else class="bi bi-credit-card me-2"></i>
              {{ enCours ? 'Traitement...' : 'Payer avec FedaPay' }}
            </button>
            <button type="button" class="btn btn-secondary" @click="annuler">Annuler</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Statut du paiement -->
    <div v-if="statutPaiement" class="mt-3">
      <div :class="['alert', alertClass]" role="alert">
        <strong>{{ statutPaiement.titre }}</strong>
        <p class="mb-0 mt-2">{{ statutPaiement.message }}</p>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, computed, onMounted } from 'vue';
import axios from 'axios';

export default defineComponent({
  name: 'DepotPaiement',
  setup() {
    const paiement = ref({
      montant: null,
      tontineId: '',
      numeroTelephone: '',
      description: '',
      clientId: null,
    });

    const tontines = ref([]);
    const enCours = ref(false);
    const statutPaiement = ref(null);

    const alertClass = computed(() => {
      if (!statutPaiement.value) return '';
      return statutPaiement.value.type === 'success' ? 'alert-success' : 'alert-danger';
    });

    const chargerTontines = async () => {
      try {
        // Récupérer l'utilisateur connecté
        const userResponse = await axios.get('/api/account');
        const userId = userResponse.data.id;

        // Récupérer les tontines du client
        const clientResponse = await axios.get(`/api/clients/${userId}`);
        tontines.value = clientResponse.data.tontines || [];
        paiement.value.clientId = userId;
      } catch (error) {
        console.error('Erreur lors du chargement des tontines:', error);
        statutPaiement.value = {
          type: 'error',
          titre: 'Erreur',
          message: 'Impossible de charger vos tontines.',
        };
      }
    };

    const effectuerDepot = async () => {
      enCours.value = true;
      statutPaiement.value = null;

      try {
        // Initier le paiement
        const response = await axios.post('/api/paiements/initier', paiement.value);
        const paiementData = response.data;

        // Rediriger vers la page de paiement FedaPay si l'URL est disponible
        if (paiementData.urlPaiement) {
          statutPaiement.value = {
            type: 'success',
            titre: 'Redirection vers la page de paiement...',
            message: 'Vous allez être redirigé vers FedaPay pour compléter votre paiement.',
          };

          // Redirection vers FedaPay après 1 seconde
          setTimeout(() => {
            window.location.href = paiementData.urlPaiement;
          }, 1000);
        } else {
          statutPaiement.value = {
            type: 'success',
            titre: 'Paiement initié avec succès !',
            message:
              'Veuillez composer le code USSD sur votre téléphone pour confirmer le paiement. Référence: ' + paiementData.referenceExterne,
          };

          // Vérifier le statut après 5 secondes
          setTimeout(() => verifierStatut(paiementData.transactionIdFedapay), 5000);
        }
      } catch (error) {
        console.error("Erreur lors de l'initiation du paiement:", error);
        statutPaiement.value = {
          type: 'error',
          titre: 'Échec du paiement',
          message: error.response?.data?.message || "Une erreur est survenue lors de l'initiation du paiement.",
        };
      } finally {
        enCours.value = false;
      }
    };

    const verifierStatut = async (transactionId: string) => {
      try {
        const response = await axios.get(`/api/paiements/verifier/${transactionId}`);
        const paiementData = response.data;

        if (paiementData.statut === 'APPROUVE') {
          statutPaiement.value = {
            type: 'success',
            titre: 'Paiement réussi !',
            message: 'Votre dépôt a été effectué avec succès.',
          };
        } else if (paiementData.statut === 'ECHOUE') {
          statutPaiement.value = {
            type: 'error',
            titre: 'Paiement échoué',
            message: paiementData.messageErreur || "Le paiement n'a pas pu être complété.",
          };
        }
      } catch (error) {
        console.error('Erreur lors de la vérification du statut:', error);
      }
    };

    const annuler = () => {
      paiement.value = {
        montant: null,
        tontineId: '',
        numeroTelephone: '',
        description: '',
        clientId: paiement.value.clientId,
      };
      statutPaiement.value = null;
    };

    onMounted(() => {
      chargerTontines();
    });

    return {
      paiement,
      tontines,
      enCours,
      statutPaiement,
      alertClass,
      effectuerDepot,
      annuler,
    };
  },
});
</script>

<style scoped>
.depot-paiement-container {
  max-width: 600px;
  margin: 20px auto;
}

.card {
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.card-header {
  border-radius: 0.25rem 0.25rem 0 0;
}

.form-label {
  font-weight: 500;
}

.alert ul {
  padding-left: 20px;
}
</style>
