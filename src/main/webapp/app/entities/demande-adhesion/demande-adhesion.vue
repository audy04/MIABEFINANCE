<template>
  <div class="page-layout">
    <SidebarAgent class="sidebar" />
    <div class="main-content">
      <div class="page-container">
        <div class="content-container">
          <div class="card main-card">
            <div class="card-header bg-success text-white">
              <div class="d-flex justify-content-between align-items-center">
                <div class="d-flex align-items-center">
                  <button class="btn btn-light btn-sm mr-3" @click="$router.go(-1)">
                    <font-awesome-icon icon="arrow-left" class="mr-1"></font-awesome-icon>
                    Retour
                  </button>
                  <h2 class="mb-0">
                    <font-awesome-icon icon="user-plus" class="mr-2"></font-awesome-icon>
                    <span>Demandes d'Adhésion</span>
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
              <div class="filter-bar mb-4">
                <div class="row">
                  <div class="col-md-4">
                    <label>Filtrer par statut:</label>
                    <select class="form-control form-control-sm" v-model="selectedStatut" @change="filterByStatut">
                      <option value="">Tous les statuts</option>
                      <option value="EN_ATTENTE">En attente</option>
                      <option value="APPROUVEE">Approuvée</option>
                      <option value="REJETEE">Rejetée</option>
                    </select>
                  </div>
                </div>
              </div>

              <div class="alert alert-info" v-if="!isFetching && demandes && demandes.length === 0">
                <font-awesome-icon icon="info-circle" class="mr-2"></font-awesome-icon>
                <span>Aucune demande d'adhésion trouvée</span>
              </div>

              <div class="table-responsive" v-if="demandes && demandes.length > 0">
                <table class="table table-hover table-striped">
                  <thead class="thead-light">
                    <tr>
                      <th scope="col">Client</th>
                      <th scope="col">Tontine</th>
                      <th scope="col" @click="changeOrder('dateDemande')" class="sortable-header">
                        <span>Date Demande</span>
                        <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'dateDemande'"></jhi-sort-indicator>
                      </th>
                      <th scope="col">Statut</th>
                      <th scope="col">Date Traitement</th>
                      <th scope="col">Agent Traitant</th>
                      <th scope="col" class="text-center">Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="demande in demandes" :key="demande.id" class="table-row-hover">
                      <td>
                        <router-link
                          v-if="demande.client"
                          :to="{ name: 'ClientView', params: { clientId: demande.client.id } }"
                          class="text-primary"
                        >
                          {{ demande.client.nom }} {{ demande.client.prenoms }}
                        </router-link>
                        <span v-else>-</span>
                      </td>
                      <td>
                        <router-link
                          v-if="demande.tontine"
                          :to="{ name: 'TontineView', params: { tontineId: demande.tontine.id } }"
                          class="text-primary"
                        >
                          {{ demande.tontine.nom }}
                        </router-link>
                        <span v-else>-</span>
                      </td>
                      <td>{{ formatDate(demande.dateDemande) }}</td>
                      <td>
                        <b-badge :variant="getStatutVariant(demande.statut)">
                          {{ formatStatut(demande.statut) }}
                        </b-badge>
                      </td>
                      <td>{{ formatDate(demande.dateTraitement) }}</td>
                      <td>
                        <span v-if="demande.agentTraitant"> {{ demande.agentTraitant.nom }} {{ demande.agentTraitant.prenoms }} </span>
                        <span v-else>-</span>
                      </td>
                      <td class="text-center">
                        <div class="btn-group btn-group-sm" role="group">
                          <router-link
                            :to="{ name: 'DemandeAdhesionView', params: { demandeAdhesionId: demande.id } }"
                            custom
                            v-slot="{ navigate }"
                          >
                            <button @click="navigate" class="btn btn-info" title="Voir">
                              <font-awesome-icon icon="eye"></font-awesome-icon>
                            </button>
                          </router-link>
                          <!-- Agent peut demander la suppression -->
                          <button
                            v-if="demande.statut === 'EN_ATTENTE' && isAgent && !demande.demandeSuppressionEnvoyee"
                            @click="prepareDeleteRequest(demande)"
                            class="btn btn-warning"
                            title="Demander suppression"
                          >
                            <font-awesome-icon icon="exclamation-circle"></font-awesome-icon>
                          </button>
                          <!-- Afficher si demande de suppression envoyée -->
                          <button
                            v-if="demande.demandeSuppressionEnvoyee && !demande.suppressionApprouvee"
                            class="btn btn-secondary"
                            disabled
                            title="Demande de suppression en attente"
                          >
                            <font-awesome-icon icon="hourglass-half"></font-awesome-icon>
                          </button>
                          <!-- Seul le gérant peut supprimer -->
                          <button
                            v-if="demande.statut === 'EN_ATTENTE' && isGerant"
                            @click="prepareRemove(demande)"
                            class="btn btn-danger"
                            title="Supprimer"
                          >
                            <font-awesome-icon icon="trash"></font-awesome-icon>
                          </button>
                        </div>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>

              <div class="row mt-4" v-show="demandes && demandes.length > 0">
                <div class="col-md-6">
                  <jhi-item-count :page="page" :total="queryCount" :itemsPerPage="itemsPerPage"></jhi-item-count>
                </div>
                <div class="col-md-6">
                  <div class="float-right">
                    <b-pagination
                      v-model="page"
                      :total-rows="totalItems"
                      :per-page="itemsPerPage"
                      pills
                      size="sm"
                      class="my-0"
                    ></b-pagination>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <b-modal ref="removeEntity" id="removeEntity" centered title="Confirmation de suppression" title-class="h5 text-danger">
            <template #default>
              <div class="d-flex align-items-center">
                <font-awesome-icon icon="exclamation-triangle" class="mr-3 text-danger" size="2x"></font-awesome-icon>
                <span>Êtes-vous sûr de vouloir supprimer cette demande d'adhésion ?</span>
              </div>
            </template>
            <template #modal-footer>
              <div>
                <button type="button" class="btn btn-outline-secondary" @click="closeDialog()">Annuler</button>
                <button type="button" class="btn btn-danger ml-2" @click="removeDemande()">Supprimer</button>
              </div>
            </template>
          </b-modal>

          <b-modal ref="deleteRequestModal" id="deleteRequestModal" centered title="Demande de suppression" title-class="h5 text-warning">
            <template #default>
              <div>
                <p class="mb-3">Veuillez saisir le motif de la demande de suppression :</p>
                <textarea
                  v-model="deleteRequestMotif"
                  class="form-control"
                  rows="4"
                  placeholder="Ex: Information incorrecte, doublon, etc."
                  required
                ></textarea>
              </div>
            </template>
            <template #modal-footer>
              <div>
                <button type="button" class="btn btn-outline-secondary" @click="closeDeleteRequestDialog()">Annuler</button>
                <button type="button" class="btn btn-warning ml-2" @click="sendDeleteRequest()">Envoyer la demande</button>
              </div>
            </template>
          </b-modal>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./demande-adhesion.component.ts"></script>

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

.sortable-header {
  cursor: pointer;
  user-select: none;
}

.sortable-header:hover {
  background-color: #e9ecef;
}

.table-row-hover:hover {
  background-color: #e8f4fc !important;
}

.filter-bar {
  background-color: #f8f9fa;
  padding: 1rem;
  border-radius: 8px;
}
</style>
