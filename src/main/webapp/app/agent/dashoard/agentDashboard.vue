<template>
  <div class="agent-container">
    <!-- Sidebar -->
    <AgentSidebar />

    <!-- Contenu principal -->
    <div class="agent-content">
      <h2>Tableau de Bord Agent</h2>
      <div v-if="hasAgentAccess">
        <b-alert variant="success" show> Bienvenue, {{ currentUser.login }} (Agent) </b-alert>

        <!-- Widgets métier -->
        <div class="row">
          <div class="col-md-4">
            <StatCard title="Clients actifs" :value="stats.clients" icon="users" />
          </div>
          <div class="col-md-4">
            <StatCard title="Transactions (7j)" :value="stats.transactions" icon="exchange-alt" />
          </div>
        </div>
      </div>
      <div v-else>
        <b-alert variant="danger" show> Accès refusé - Réservé aux agents </b-alert>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useStore } from 'pinia';
import { useRouter } from 'vue-router';
import AgentSidebar from './AgentSidebar.vue';
import StatCard from '@/components/StatCard.vue';

const store = useStore();
const router = useRouter();
const $http = inject('$http'); // JHipster axios instance

const stats = ref({
  clients: 0,
  transactions: 0,
});

const currentUser = computed(() => store.getters.account);
const hasAgentAccess = computed(() => currentUser.value?.authorities?.includes('ROLE_AGENT'));

async function loadStats() {
  try {
    const response = await $http.get('/api/agent/stats');
    stats.value = response.data;
  } catch (error) {
    console.error('Erreur de chargement:', error);
  }
}

onMounted(async () => {
  if (!hasAgentAccess.value) {
    // Optionnel: redirection vers page non autorisée
    // router.push('/forbidden');
    return;
  }
  await loadStats();
});
</script>

<style scoped>
.agent-container {
  display: flex;
  min-height: 100vh;
}

.agent-content {
  flex: 1;
  padding: 20px;
}
</style>
