<template>
  <div class="page-layout">
    <SidebarGerant class="sidebar" />
    <div class="main-content">
      <div class="page-container">
        <div class="content-container">
          <div class="card main-card">
            <div class="card-header bg-danger text-white">
              <div class="d-flex justify-content-between align-items-center">
                <div class="d-flex align-items-center">
                  <button class="btn btn-light btn-sm mr-3" @click="$router.go(-1)">
                    <font-awesome-icon icon="arrow-left" class="mr-1"></font-awesome-icon>
                    Retour
                  </button>
                  <h2 class="mb-0">
                    <font-awesome-icon icon="trash-alt" class="mr-2"></font-awesome-icon>
                    <span>Demandes de Suppression</span>
                  </h2>
                </div>
                <div>
                  <button class="btn btn-light btn-sm mr-2" @click="loadAll()" :disabled="isFetching">
                    <font-awesome-icon icon="sync" :spin="isFetching"></font-awesome-icon>
                  </button>
                </div>
              </div>
            </div>

            <div class="card-body">
              <!-- Tabs pour switcher entre demandes en attente et historique -->
              <ul class="nav nav-tabs mb-4">
                <li class="nav-item">
                  <a class="nav-link" :class="{ active: activeTab === 'pending' }" @click="activeTab = 'pending'" href="#">
                    En attente <span class="badge badge-warning ml-1">{{ demandesEnAttente.length }}</span>
                  </a>
                </li>
                <li class="nav-item">
                  <a class="nav-link" :class="{ active: activeTab === 'history' }" @click="activeTab = 'history'" href="#">
                    Historique <span class="badge badge-secondary ml-1">{{ historique.length }}</span>
                  </a>
                </li>
              </ul>

              <!-- Demandes en attente -->
              <div v-if="activeTab === 'pending'">
                <div class="alert alert-info" v-if="!isFetching && demandesEnAttente.length === 0">
                  <font-awesome-icon icon="info-circle" class="mr-2"></font-awesome-icon>
                  <span>Aucune demande de suppression en attente</span>
                </div>

                <div class="table-responsive" v-if="demandesEnAttente.length > 0">
                  <table class="table table-hover table-striped">
                    <thead class="thead-light">
                      <tr>
                        <th>Type</th>
                        <th>Identifiant</th>
                        <th>Agent demandeur</th>
                        <th>Date demande</th>
                        <th>Motif</th>
                        <th class="text-center">Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="demande in demandesEnAttente" :key="demande.id + '-' + demande.type">
                        <td>
                          <span class="badge" :class="demande.type === 'DEMANDE_ADHESION' ? 'badge-primary' : 'badge-info'">
                            {{ formatType(demande.type) }}
                          </span>
                        </td>
                        <td>{{ demande.nom || demande.id }}</td>
                        <td>
                          <span v-if="demande.agentDemandeurSuppression">
                            {{ demande.agentDemandeurSuppression.nom }} {{ demande.agentDemandeurSuppression.prenoms }}
                          </span>
                          <span v-else>-</span>
                        </td>
                        <td>{{ formatDate(demande.dateDemandeSuppression) }}</td>
                        <td>{{ demande.motifDemandeSuppression }}</td>
                        <td class="text-center">
                          <div class="btn-group btn-group-sm">
                            <button @click="prepareApprove(demande)" class="btn btn-success" title="Approuver et supprimer">
                              <font-awesome-icon icon="check"></font-awesome-icon>
                            </button>
                            <button @click="prepareReject(demande)" class="btn btn-danger" title="Refuser">
                              <font-awesome-icon icon="times"></font-awesome-icon>
                            </button>
                          </div>
                        </td>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </div>

              <!-- Historique -->
              <div v-if="activeTab === 'history'">
                <div class="alert alert-info" v-if="!isFetching && historique.length === 0">
                  <font-awesome-icon icon="info-circle" class="mr-2"></font-awesome-icon>
                  <span>Aucun historique de demande de suppression</span>
                </div>

                <div class="table-responsive" v-if="historique.length > 0">
                  <table class="table table-hover table-striped">
                    <thead class="thead-light">
                      <tr>
                        <th>Type</th>
                        <th>Identifiant</th>
                        <th>Agent demandeur</th>
                        <th>Date demande</th>
                        <th>Motif demande</th>
                        <th>Statut</th>
                        <th>Date traitement</th>
                        <th>Motif refus</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="demande in historique" :key="demande.id + '-' + demande.type">
                        <td>
                          <span class="badge" :class="demande.type === 'DEMANDE_ADHESION' ? 'badge-primary' : 'badge-info'">
                            {{ formatType(demande.type) }}
                          </span>
                        </td>
                        <td>{{ demande.nom || demande.id }}</td>
                        <td>
                          <span v-if="demande.agentDemandeurSuppression">
                            {{ demande.agentDemandeurSuppression.nom }} {{ demande.agentDemandeurSuppression.prenoms }}
                          </span>
                          <span v-else>-</span>
                        </td>
                        <td>{{ formatDate(demande.dateDemandeSuppression) }}</td>
                        <td>{{ demande.motifDemandeSuppression }}</td>
                        <td>
                          <span class="badge" :class="demande.suppressionApprouvee ? 'badge-success' : 'badge-danger'">
                            {{ demande.suppressionApprouvee ? 'Approuvée' : 'Refusée' }}
                          </span>
                        </td>
                        <td>{{ formatDate(demande.dateTraitementSuppression) }}</td>
                        <td>{{ demande.motifRefusSuppression || '-' }}</td>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          </div>

          <!-- Modal d'approbation -->
          <b-modal ref="approveModal" id="approveModal" centered title="Confirmer l'approbation" title-class="h5 text-success">
            <template #default>
              <div class="d-flex align-items-center">
                <font-awesome-icon icon="check-circle" class="mr-3 text-success" size="2x"></font-awesome-icon>
                <span>Êtes-vous sûr de vouloir approuver cette demande de suppression ? L'entité sera définitivement supprimée.</span>
              </div>
            </template>
            <template #modal-footer>
              <div>
                <button type="button" class="btn btn-outline-secondary" @click="closeApproveDialog()">Annuler</button>
                <button type="button" class="btn btn-success ml-2" @click="approveDeletion()">Approuver et Supprimer</button>
              </div>
            </template>
          </b-modal>

          <!-- Modal de refus -->
          <b-modal ref="rejectModal" id="rejectModal" centered title="Refuser la demande" title-class="h5 text-danger">
            <template #default>
              <div>
                <p class="mb-3">Veuillez saisir le motif du refus :</p>
                <textarea
                  v-model="motifRefus"
                  class="form-control"
                  rows="4"
                  placeholder="Ex: Données nécessaires, etc."
                  required
                ></textarea>
              </div>
            </template>
            <template #modal-footer>
              <div>
                <button type="button" class="btn btn-outline-secondary" @click="closeRejectDialog()">Annuler</button>
                <button type="button" class="btn btn-danger ml-2" @click="rejectDeletion()">Refuser</button>
              </div>
            </template>
          </b-modal>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./demandes-suppression-gerant.component.ts"></script>

<style scoped>
.page-layout {
  display: flex;
  min-height: 100vh;
  background-color: #e4ecf5;
}

.sidebar {
  flex: 0 0 250px;
  background-color: #2c3e50;
  color: white;
  height: 100vh;
  position: sticky;
  top: 0;
  overflow-y: auto;
}

.main-content {
  flex: 1;
  overflow-x: hidden;
}

.page-container {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.content-container {
  flex-grow: 1;
  padding: 2rem;
}

.main-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border: none;
}

.card-header {
  border-radius: 12px 12px 0 0 !important;
  padding: 1rem 1.5rem;
}

.card-body {
  padding: 1.5rem;
}

.table th {
  border-top: none;
  font-weight: 600;
  color: #2c3e50;
}

.nav-link {
  cursor: pointer;
}
</style>
