<template>
  <div class="rapports-container">
    <SidebarAgent />
    <div class="content-wrapper">
      <div class="page-header">
        <h2><font-awesome-icon icon="chart-bar" class="mr-2"></font-awesome-icon>Génération de Rapports</h2>
        <p class="subtitle">Générez des rapports d'activité pour les agents, gérants ou des rapports financiers globaux</p>
      </div>

      <div class="row">
        <!-- Rapport Agent -->
        <div class="col-md-4 mb-4">
          <div class="rapport-card">
            <div class="card-icon agent-icon">
              <font-awesome-icon icon="user-tie" size="2x"></font-awesome-icon>
            </div>
            <h4>Rapport Agent</h4>
            <p class="card-description">Rapport d'activité détaillé pour un agent spécifique</p>
            <div class="form-group">
              <label>Sélectionner l'agent:</label>
              <select v-model="selectedAgentId" class="form-control form-control-sm">
                <option :value="null">-- Choisir un agent --</option>
                <option v-for="agent in agents" :key="agent.id" :value="agent.id">{{ agent.nom }} {{ agent.prenoms }}</option>
              </select>
            </div>
            <div class="form-group">
              <label>Date début:</label>
              <input type="date" v-model="agentDateDebut" class="form-control form-control-sm" />
            </div>
            <div class="form-group">
              <label>Date fin:</label>
              <input type="date" v-model="agentDateFin" class="form-control form-control-sm" />
            </div>
            <button class="btn btn-primary btn-block" @click="generateAgentReport" :disabled="!canGenerateAgentReport || generatingReport">
              <font-awesome-icon v-if="generatingReport" icon="spinner" spin class="mr-1"></font-awesome-icon>
              <font-awesome-icon v-else icon="file-alt" class="mr-1"></font-awesome-icon>
              Générer le rapport
            </button>
          </div>
        </div>

        <!-- Rapport Gérant -->
        <div class="col-md-4 mb-4">
          <div class="rapport-card">
            <div class="card-icon gerant-icon">
              <font-awesome-icon icon="user-shield" size="2x"></font-awesome-icon>
            </div>
            <h4>Rapport Gérant</h4>
            <p class="card-description">Rapport d'activité complet pour un gérant</p>
            <div class="form-group">
              <label>Sélectionner le gérant:</label>
              <select v-model="selectedGerantId" class="form-control form-control-sm">
                <option :value="null">-- Choisir un gérant --</option>
                <option v-for="gerant in gerants" :key="gerant.id" :value="gerant.id">{{ gerant.nom }} {{ gerant.prenoms }}</option>
              </select>
            </div>
            <div class="form-group">
              <label>Date début:</label>
              <input type="date" v-model="gerantDateDebut" class="form-control form-control-sm" />
            </div>
            <div class="form-group">
              <label>Date fin:</label>
              <input type="date" v-model="gerantDateFin" class="form-control form-control-sm" />
            </div>
            <button
              class="btn btn-success btn-block"
              @click="generateGerantReport"
              :disabled="!canGenerateGerantReport || generatingReport"
            >
              <font-awesome-icon v-if="generatingReport" icon="spinner" spin class="mr-1"></font-awesome-icon>
              <font-awesome-icon v-else icon="file-alt" class="mr-1"></font-awesome-icon>
              Générer le rapport
            </button>
          </div>
        </div>

        <!-- Rapport Financier -->
        <div class="col-md-4 mb-4">
          <div class="rapport-card">
            <div class="card-icon financier-icon">
              <font-awesome-icon icon="chart-line" size="2x"></font-awesome-icon>
            </div>
            <h4>Rapport Financier</h4>
            <p class="card-description">Rapport financier global de l'organisation</p>
            <div class="form-group">
              <label>Date début:</label>
              <input type="date" v-model="financierDateDebut" class="form-control form-control-sm" />
            </div>
            <div class="form-group">
              <label>Date fin:</label>
              <input type="date" v-model="financierDateFin" class="form-control form-control-sm" />
            </div>
            <button
              class="btn btn-warning btn-block"
              @click="generateFinancialReport"
              :disabled="!canGenerateFinancialReport || generatingReport"
            >
              <font-awesome-icon v-if="generatingReport" icon="spinner" spin class="mr-1"></font-awesome-icon>
              <font-awesome-icon v-else icon="file-alt" class="mr-1"></font-awesome-icon>
              Générer le rapport
            </button>
          </div>
        </div>
      </div>

      <!-- Historique des rapports -->
      <div class="rapports-history mt-4">
        <div class="card">
          <div class="card-header bg-light">
            <h5 class="mb-0">
              <font-awesome-icon icon="history" class="mr-2"></font-awesome-icon>
              Historique des rapports générés
            </h5>
          </div>
          <div class="card-body">
            <div v-if="loadingHistory" class="text-center py-4">
              <b-spinner label="Chargement..."></b-spinner>
            </div>
            <div v-else-if="rapportsHistory.length === 0" class="text-center text-muted py-4">
              <font-awesome-icon icon="inbox" size="2x" class="mb-2"></font-awesome-icon>
              <p>Aucun rapport généré pour le moment</p>
            </div>
            <div v-else class="table-responsive">
              <table class="table table-hover">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Type</th>
                    <th>Date de génération</th>
                    <th>Période</th>
                    <th>Contenu</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="rapport in rapportsHistory" :key="rapport.id">
                    <td>{{ rapport.id }}</td>
                    <td>
                      <b-badge :variant="getTypeVariant(rapport.typeRapport)">
                        {{ formatType(rapport.typeRapport) }}
                      </b-badge>
                    </td>
                    <td>{{ formatDate(rapport.dateGeneration) }}</td>
                    <td>{{ formatDate(rapport.dateDebut) }} - {{ formatDate(rapport.dateFin) }}</td>
                    <td>
                      <button class="btn btn-sm btn-outline-info" @click="showRapportContent(rapport)">
                        <font-awesome-icon icon="eye"></font-awesome-icon> Voir
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal pour afficher le contenu du rapport -->
      <b-modal v-model="showContentModal" size="lg" title="Contenu du Rapport" ok-only ok-title="Fermer">
        <pre class="rapport-content">{{ selectedRapportContent }}</pre>
      </b-modal>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';

export default {
  name: 'Rapport',
  components: {
    SidebarAgent,
  },
  data() {
    return {
      // Agent report
      selectedAgentId: null,
      agentDateDebut: '',
      agentDateFin: '',
      agents: [],

      // Gérant report
      selectedGerantId: null,
      gerantDateDebut: '',
      gerantDateFin: '',
      gerants: [],

      // Financial report
      financierDateDebut: '',
      financierDateFin: '',

      // History
      rapportsHistory: [],
      loadingHistory: false,

      // UI state
      generatingReport: false,
      showContentModal: false,
      selectedRapportContent: '',
    };
  },
  computed: {
    canGenerateAgentReport() {
      return this.selectedAgentId && this.agentDateDebut && this.agentDateFin;
    },
    canGenerateGerantReport() {
      return this.selectedGerantId && this.gerantDateDebut && this.gerantDateFin;
    },
    canGenerateFinancialReport() {
      return this.financierDateDebut && this.financierDateFin;
    },
  },
  async mounted() {
    await this.loadAgents();
    await this.loadGerants();
    await this.loadRapportsHistory();
  },
  methods: {
    async loadAgents() {
      try {
        const response = await axios.get('/api/agents');
        this.agents = response.data;
      } catch (error) {
        console.error('Erreur chargement agents:', error);
      }
    },
    async loadGerants() {
      try {
        const response = await axios.get('/api/gerants');
        this.gerants = response.data;
      } catch (error) {
        console.error('Erreur chargement gérants:', error);
      }
    },
    async loadRapportsHistory() {
      this.loadingHistory = true;
      try {
        // Charger l'historique des rapports pour l'utilisateur connecté
        const accountResponse = await axios.get('/api/account');
        const userLogin = accountResponse.data.login;

        // Essayer de charger les rapports de l'agent ou du gérant connecté
        let rapports = [];
        try {
          const agentResponse = await axios.get('/api/agents');
          const agent = agentResponse.data.find(a => a.user?.login === userLogin);
          if (agent) {
            const response = await axios.get(`/api/rapports/agent/${agent.id}`);
            rapports = response.data;
          }
        } catch (e) {
          // Not an agent
        }

        if (rapports.length === 0) {
          try {
            const gerantResponse = await axios.get('/api/gerants');
            const gerant = gerantResponse.data.find(g => g.user?.login === userLogin);
            if (gerant) {
              const response = await axios.get(`/api/rapports/gerant/${gerant.id}`);
              rapports = response.data;
            }
          } catch (e) {
            // Not a gérant
          }
        }

        this.rapportsHistory = rapports;
      } catch (error) {
        console.error('Erreur chargement historique:', error);
      } finally {
        this.loadingHistory = false;
      }
    },
    async generateAgentReport() {
      this.generatingReport = true;
      try {
        const response = await axios.post(`/api/rapports/agent/${this.selectedAgentId}`, null, {
          params: {
            dateDebut: this.agentDateDebut,
            dateFin: this.agentDateFin,
          },
        });

        this.$bvToast.toast('Rapport agent généré avec succès!', {
          title: 'Succès',
          variant: 'success',
          solid: true,
        });

        await this.loadRapportsHistory();
      } catch (error) {
        console.error('Erreur génération rapport agent:', error);
        this.$bvToast.toast('Erreur lors de la génération du rapport', {
          title: 'Erreur',
          variant: 'danger',
          solid: true,
        });
      } finally {
        this.generatingReport = false;
      }
    },
    async generateGerantReport() {
      this.generatingReport = true;
      try {
        const response = await axios.post(`/api/rapports/gerant/${this.selectedGerantId}`, null, {
          params: {
            dateDebut: this.gerantDateDebut,
            dateFin: this.gerantDateFin,
          },
        });

        this.$bvToast.toast('Rapport gérant généré avec succès!', {
          title: 'Succès',
          variant: 'success',
          solid: true,
        });

        await this.loadRapportsHistory();
      } catch (error) {
        console.error('Erreur génération rapport gérant:', error);
        this.$bvToast.toast('Erreur lors de la génération du rapport', {
          title: 'Erreur',
          variant: 'danger',
          solid: true,
        });
      } finally {
        this.generatingReport = false;
      }
    },
    async generateFinancialReport() {
      this.generatingReport = true;
      try {
        const response = await axios.post('/api/rapports/financier', null, {
          params: {
            dateDebut: this.financierDateDebut,
            dateFin: this.financierDateFin,
          },
        });

        this.$bvToast.toast('Rapport financier généré avec succès!', {
          title: 'Succès',
          variant: 'success',
          solid: true,
        });

        await this.loadRapportsHistory();
      } catch (error) {
        console.error('Erreur génération rapport financier:', error);
        this.$bvToast.toast('Erreur lors de la génération du rapport', {
          title: 'Erreur',
          variant: 'danger',
          solid: true,
        });
      } finally {
        this.generatingReport = false;
      }
    },
    formatDate(dateString) {
      if (!dateString) return '-';
      const options = { day: 'numeric', month: 'short', year: 'numeric' };
      return new Date(dateString).toLocaleDateString('fr-FR', options);
    },
    formatType(type) {
      const mapping = {
        AGENT: 'Agent',
        GERANT: 'Gérant',
        FINANCIER: 'Financier',
      };
      return mapping[type] || type;
    },
    getTypeVariant(type) {
      const variants = {
        AGENT: 'primary',
        GERANT: 'success',
        FINANCIER: 'warning',
      };
      return variants[type] || 'secondary';
    },
    showRapportContent(rapport) {
      this.selectedRapportContent = rapport.contenu || 'Aucun contenu disponible';
      this.showContentModal = true;
    },
  },
};
</script>

<style scoped>
.rapports-container {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.content-wrapper {
  flex: 1;
  margin-left: 300px;
  padding: 2rem;
  max-width: 1400px;
  width: calc(100% - 300px);
}

.page-header {
  margin-bottom: 2rem;
}

.page-header h2 {
  color: #2c3e50;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.subtitle {
  color: #7f8c8d;
  font-size: 1.1rem;
}

.rapport-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  height: 100%;
  display: flex;
  flex-direction: column;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 1rem;
  color: white;
}

.agent-icon {
  background: linear-gradient(135deg, #3498db, #2980b9);
}

.gerant-icon {
  background: linear-gradient(135deg, #27ae60, #2ecc71);
}

.financier-icon {
  background: linear-gradient(135deg, #f39c12, #f1c40f);
}

.rapport-card h4 {
  color: #2c3e50;
  font-weight: 600;
  margin-bottom: 0.5rem;
}

.card-description {
  color: #7f8c8d;
  font-size: 0.9rem;
  margin-bottom: 1rem;
}

.rapport-card .form-group {
  margin-bottom: 1rem;
}

.rapport-card label {
  font-size: 0.85rem;
  font-weight: 500;
  color: #4a5568;
}

.rapport-card .btn-block {
  margin-top: auto;
}

.rapports-history .card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border: none;
}

.rapport-content {
  background-color: #f8f9fa;
  padding: 1rem;
  border-radius: 8px;
  white-space: pre-wrap;
  word-wrap: break-word;
  max-height: 400px;
  overflow-y: auto;
}
</style>
