<template>
  <div class="page-container">
    <SidebarClient />
    <div class="paiement-succes-container">
      <div class="card success-card">
        <div class="card-body text-center">
          <div v-if="isLoading" class="loading-state">
            <div class="spinner-border text-primary" role="status">
              <span class="visually-hidden">Chargement...</span>
            </div>
            <p class="mt-3">Vérification du statut du paiement...</p>
          </div>

          <div v-else-if="paiementStatut === 'APPROUVE'" class="success-state">
            <div class="success-icon">
              <i class="bi bi-check-circle-fill"></i>
            </div>
            <h2 class="mt-4 mb-3">Paiement réussi !</h2>
            <p class="text-muted">Votre paiement a été effectué avec succès.</p>
            <div class="payment-details mt-4">
              <div class="detail-row">
                <span class="label">Montant :</span>
                <span class="value">{{ montant }} FCFA</span>
              </div>
              <div class="detail-row">
                <span class="label">Référence :</span>
                <span class="value">{{ reference }}</span>
              </div>
            </div>
            <div class="mt-4">
              <router-link to="/paiements/historique" class="btn btn-primary me-2">
                <i class="bi bi-list-ul me-2"></i>
                Voir l'historique
              </router-link>
              <router-link to="/dashboard-client" class="btn btn-secondary">
                <i class="bi bi-house-door me-2"></i>
                Retour au tableau de bord
              </router-link>
            </div>
          </div>

          <div v-else-if="paiementStatut === 'ECHOUE'" class="error-state">
            <div class="error-icon">
              <i class="bi bi-x-circle-fill"></i>
            </div>
            <h2 class="mt-4 mb-3">Paiement échoué</h2>
            <p class="text-danger">{{ messageErreur || "Le paiement n'a pas pu être complété." }}</p>
            <div class="mt-4">
              <router-link to="/paiements/depot" class="btn btn-primary me-2">
                <i class="bi bi-arrow-repeat me-2"></i>
                Réessayer
              </router-link>
              <router-link to="/dashboard-client" class="btn btn-secondary">
                <i class="bi bi-house-door me-2"></i>
                Retour au tableau de bord
              </router-link>
            </div>
          </div>

          <div v-else-if="paiementStatut === 'ANNULE'" class="warning-state">
            <div class="warning-icon">
              <i class="bi bi-exclamation-circle-fill"></i>
            </div>
            <h2 class="mt-4 mb-3">Paiement annulé</h2>
            <p class="text-warning">Vous avez annulé le paiement.</p>
            <div class="mt-4">
              <router-link to="/paiements/depot" class="btn btn-primary me-2">
                <i class="bi bi-arrow-repeat me-2"></i>
                Réessayer
              </router-link>
              <router-link to="/dashboard-client" class="btn btn-secondary">
                <i class="bi bi-house-door me-2"></i>
                Retour au tableau de bord
              </router-link>
            </div>
          </div>

          <div v-else class="pending-state">
            <div class="pending-icon">
              <i class="bi bi-clock-fill"></i>
            </div>
            <h2 class="mt-4 mb-3">Paiement en attente</h2>
            <p class="text-muted">Votre paiement est en cours de traitement.</p>
            <div class="mt-4">
              <button @click="verifierStatut" class="btn btn-primary me-2" :disabled="isLoading">
                <i class="bi bi-arrow-clockwise me-2"></i>
                Vérifier le statut
              </button>
              <router-link to="/dashboard-client" class="btn btn-secondary">
                <i class="bi bi-house-door me-2"></i>
                Retour au tableau de bord
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import SidebarClient from '@/Sidebar/sidebar-client.vue';
import axios from 'axios';

export default defineComponent({
  name: 'PaiementSucces',
  components: {
    SidebarClient,
  },
  setup() {
    const route = useRoute();
    const isLoading = ref(true);
    const paiementStatut = ref('');
    const montant = ref('');
    const reference = ref('');
    const messageErreur = ref('');

    const verifierStatut = async () => {
      isLoading.value = true;
      try {
        const transactionId = route.query.transaction_id || route.query.transactionId;

        if (!transactionId) {
          console.error('Aucun ID de transaction fourni');
          paiementStatut.value = 'ECHOUE';
          messageErreur.value = 'Aucun ID de transaction fourni';
          isLoading.value = false;
          return;
        }

        // Vérifier le statut du paiement
        const response = await axios.get(`/api/paiements/verifier/${transactionId}`);
        const paiement = response.data;

        paiementStatut.value = paiement.statut;
        montant.value = paiement.montant;
        reference.value = paiement.referenceExterne;
        messageErreur.value = paiement.messageErreur || '';
      } catch (error) {
        console.error('Erreur lors de la vérification du statut:', error);
        paiementStatut.value = 'ECHOUE';
        messageErreur.value = 'Impossible de vérifier le statut du paiement';
      } finally {
        isLoading.value = false;
      }
    };

    onMounted(() => {
      verifierStatut();
    });

    return {
      isLoading,
      paiementStatut,
      montant,
      reference,
      messageErreur,
      verifierStatut,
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

.paiement-succes-container {
  flex: 1;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  position: relative;
}

.paiement-succes-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 300px;
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  z-index: 0;
}

.success-card {
  max-width: 600px;
  width: 100%;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  position: relative;
  z-index: 1;
  overflow: hidden;
}

.card-body {
  padding: 3rem;
  background: white;
}

.success-icon {
  font-size: 5rem;
  color: #27ae60;
  animation: successPulse 1.5s ease-in-out;
}

@keyframes successPulse {
  0% {
    transform: scale(0);
    opacity: 0;
  }
  50% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

.error-icon {
  font-size: 5rem;
  color: #e74c3c;
  animation: errorShake 0.5s ease-in-out;
}

@keyframes errorShake {
  0%,
  100% {
    transform: translateX(0);
  }
  25% {
    transform: translateX(-10px);
  }
  75% {
    transform: translateX(10px);
  }
}

.warning-icon {
  font-size: 5rem;
  color: #f39c12;
}

.pending-icon {
  font-size: 5rem;
  color: #3498db;
  animation: pendingSpin 2s linear infinite;
}

@keyframes pendingSpin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

h2 {
  color: #0e2f45;
  font-weight: 700;
}

.payment-details {
  background: linear-gradient(135deg, #f8faff 0%, #e8eeff 100%);
  border: 2px solid #e8eeff;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: inset 0 2px 8px rgba(0, 0, 0, 0.05);
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 0;
  border-bottom: 1px solid rgba(226, 232, 240, 0.6);
}

.detail-row:last-child {
  border-bottom: none;
}

.label {
  font-weight: 600;
  color: #7f8c8d;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.value {
  font-weight: 700;
  color: #0e2f45;
  font-size: 1.1rem;
}

.btn {
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
  border: none;
}

.btn-primary {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(253, 152, 34, 0.3);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(253, 152, 34, 0.4);
}

.btn-secondary {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(14, 47, 69, 0.3);
}

.btn-secondary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(14, 47, 69, 0.4);
}

.loading-state {
  padding: 3rem 0;
}

.loading-state .spinner-border {
  width: 50px;
  height: 50px;
  border-width: 4px;
  border-color: #fd9822;
  border-right-color: transparent;
}

.success-state,
.error-state,
.warning-state,
.pending-state {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

h2 {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

@media (max-width: 768px) {
  .paiement-succes-container {
    padding: 1rem;
  }

  .paiement-succes-container::before {
    height: 200px;
  }

  .card-body {
    padding: 2rem 1.5rem;
  }

  .success-icon,
  .error-icon,
  .warning-icon,
  .pending-icon {
    font-size: 3.5rem;
  }

  h2 {
    font-size: 1.5rem;
  }

  .btn {
    width: 100%;
    margin-bottom: 0.5rem;
  }

  .me-2 {
    margin-right: 0 !important;
  }

  .payment-details {
    padding: 1rem;
  }

  .value {
    font-size: 1rem;
  }
}

@media (max-width: 576px) {
  .page-container {
    flex-direction: column;
  }

  .paiement-succes-container {
    padding: 1rem;
  }
}
</style>
