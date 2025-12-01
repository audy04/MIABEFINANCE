<template>
  <div class="page-layout">
    <SidebarClient />
    <div class="main-content">
      <div class="depot-paiement-container">
        <div class="card">
          <div class="card-header">
            <div class="header-content">
              <div class="icon-wrapper">
                <i class="bi bi-cash-coin"></i>
              </div>
              <div class="header-text">
                <h4 class="mb-0">Effectuer un Dépôt</h4>
                <p class="subtitle">Complétez votre dépôt en toute sécurité</p>
              </div>
            </div>
          </div>
          <div class="card-body">
            <form @submit.prevent="effectuerDepot">
              <!-- Sélection de la tontine -->
              <div class="form-section">
                <label for="tontine" class="form-label">
                  <i class="bi bi-people-fill me-2"></i>
                  Tontine <span class="required">*</span>
                </label>
                <select v-model="paiement.tontineId" id="tontine" class="form-select" required>
                  <option value="">Sélectionner une tontine</option>
                  <option v-for="tontine in tontines" :key="tontine.id" :value="tontine.id">
                    {{ tontine.nom }} - {{ tontine.montantCotisation }} FCFA
                  </option>
                </select>
              </div>

              <!-- Montant -->
              <div class="form-section">
                <label for="montant" class="form-label">
                  <i class="bi bi-currency-exchange me-2"></i>
                  Montant (FCFA) <span class="required">*</span>
                </label>
                <div class="input-with-icon">
                  <input
                    v-model.number="paiement.montant"
                    type="number"
                    id="montant"
                    class="form-control"
                    placeholder="Entrer le montant"
                    required
                    min="100"
                  />
                  <span class="input-icon">FCFA</span>
                </div>
                <div class="form-hint">
                  <i class="bi bi-info-circle me-1"></i>
                  Montant minimum: 100 FCFA
                </div>
              </div>

              <!-- Numéro de téléphone -->
              <div class="form-section">
                <label for="telephone" class="form-label">
                  <i class="bi bi-phone me-2"></i>
                  Numéro de téléphone <span class="required">*</span>
                </label>
                <div class="input-with-icon">
                  <input
                    v-model="paiement.numeroTelephone"
                    type="tel"
                    id="telephone"
                    class="form-control"
                    placeholder="Ex: 90123456"
                    required
                    pattern="[0-9]{8}"
                  />
                  <span class="input-icon"><i class="bi bi-telephone"></i></span>
                </div>
                <div class="form-hint">
                  <i class="bi bi-info-circle me-1"></i>
                  Format: 8 chiffres (ex: 90123456)
                </div>
              </div>

              <!-- Description -->
              <div class="form-section">
                <label for="description" class="form-label">
                  <i class="bi bi-text-paragraph me-2"></i>
                  Description
                </label>
                <textarea
                  v-model="paiement.description"
                  id="description"
                  class="form-control"
                  rows="3"
                  placeholder="Description optionnelle du paiement"
                ></textarea>
              </div>

              <!-- Moyens de paiement acceptés -->
              <div class="payment-methods">
                <div class="methods-header">
                  <i class="bi bi-shield-check me-2"></i>
                  <strong>Moyens de paiement sécurisés</strong>
                </div>
                <div class="methods-grid">
                  <div class="method-item">
                    <div class="method-icon tmoney">T</div>
                    <span>T-Money</span>
                  </div>
                  <div class="method-item">
                    <div class="method-icon flooz">F</div>
                    <span>Flooz</span>
                  </div>
                  <div class="method-item">
                    <div class="method-icon card">
                      <i class="bi bi-credit-card"></i>
                    </div>
                    <span>Carte bancaire</span>
                  </div>
                </div>
              </div>

              <!-- Boutons -->
              <div class="actions-section">
                <button type="submit" class="btn btn-primary" :disabled="enCours">
                  <span v-if="enCours" class="spinner-border spinner-border-sm me-2" role="status"></span>
                  <i v-else class="bi bi-credit-card me-2"></i>
                  {{ enCours ? 'Traitement en cours...' : 'Payer avec FedaPay' }}
                </button>
                <button type="button" class="btn btn-secondary" @click="annuler">
                  <i class="bi bi-x-circle me-2"></i>
                  Annuler
                </button>
              </div>
            </form>
          </div>
        </div>

        <!-- Statut du paiement -->
        <div v-if="statutPaiement" class="status-container">
          <div :class="['status-alert', alertClass]" role="alert">
            <div class="status-icon">
              <i :class="statutPaiement.type === 'success' ? 'bi bi-check-circle' : 'bi bi-exclamation-circle'"></i>
            </div>
            <div class="status-content">
              <strong>{{ statutPaiement.titre }}</strong>
              <p class="mb-0">{{ statutPaiement.message }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import SidebarClient from '@/Sidebar/sidebar-client.vue';
import axios from 'axios';

export default defineComponent({
  name: 'DepotPaiement',
  components: {
    SidebarClient,
  },
  setup() {
    const route = useRoute();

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

    // Pré-remplir depuis les query params
    if (route.query?.tontineId) {
      paiement.value.tontineId = String(route.query.tontineId);
    }
    if (route.query?.montant) {
      paiement.value.montant = Number(route.query.montant);
    }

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

.depot-paiement-container {
  max-width: 600px;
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

.form-section {
  margin-bottom: 24px;
}

.form-label {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  font-size: 0.95rem;
}

.required {
  color: #e74c3c;
}

.form-select,
.form-control {
  border: 2px solid #e8eeff;
  border-radius: 10px;
  padding: 12px 16px;
  font-size: 0.95rem;
  transition: all 0.3s ease;
  background: #f8faff;
}

.form-select:focus,
.form-control:focus {
  border-color: #fd9822;
  box-shadow: 0 0 0 3px rgba(253, 152, 34, 0.1);
  background: #ffffff;
}

.input-with-icon {
  position: relative;
}

.input-with-icon .input-icon {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #7f8c8d;
  font-weight: 600;
}

.form-hint {
  font-size: 0.85rem;
  color: #7f8c8d;
  margin-top: 6px;
  display: flex;
  align-items: center;
}

.payment-methods {
  background: #f8faff;
  border: 2px solid #e8eeff;
  border-radius: 12px;
  padding: 20px;
  margin: 24px 0;
}

.methods-header {
  color: #2c3e50;
  font-size: 1rem;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

.methods-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 12px;
}

.method-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: white;
  border-radius: 8px;
  border: 1px solid #e8eeff;
  transition: transform 0.2s ease;
}

.method-item:hover {
  transform: translateY(-2px);
}

.method-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  color: white;
  font-size: 0.9rem;
}

.method-icon.tmoney {
  background: #fd9822;
}

.method-icon.flooz {
  background: #27ae60;
}

.method-icon.card {
  background: #2c3e50;
}

.actions-section {
  display: flex;
  gap: 12px;
  margin-top: 32px;
}

.btn {
  padding: 12px 24px;
  border-radius: 10px;
  font-weight: 600;
  border: none;
  transition: all 0.3s ease;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-primary {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(253, 152, 34, 0.4);
}

.btn-secondary {
  background: #f8f9fa;
  color: #6c757d;
  border: 2px solid #e8eeff;
}

.btn-secondary:hover {
  background: #e9ecef;
  transform: translateY(-2px);
}

.btn:disabled {
  opacity: 0.6;
  transform: none !important;
}

.status-container {
  margin-top: 20px;
}

.status-alert {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px;
  border-radius: 12px;
  border: none;
}

.alert-success {
  background: #d4edda;
  color: #155724;
  border-left: 4px solid #28a745;
}

.alert-danger {
  background: #f8d7da;
  color: #721c24;
  border-left: 4px solid #dc3545;
}

.status-icon {
  font-size: 1.5rem;
  flex-shrink: 0;
}

.status-content {
  flex: 1;
}

.status-content strong {
  display: block;
  margin-bottom: 4px;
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

  .depot-paiement-container {
    margin: 0;
  }

  .card-body {
    padding: 20px;
  }

  .header-content {
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }

  .actions-section {
    flex-direction: column;
  }

  .methods-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 576px) {
  .main-content {
    padding: 10px;
  }

  .depot-paiement-container {
    margin: 0;
  }
}
</style>
