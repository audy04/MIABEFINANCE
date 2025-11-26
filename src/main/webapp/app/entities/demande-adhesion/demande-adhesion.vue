<template>
  <div class="page-container">
    <SidebarAgent />
    <div class="content-container">
      <!-- Header Principal -->
      <div class="page-header">
        <div class="header-content">
          <div class="header-left">
            <button class="btn-back" @click="$router.go(-1)">
              <font-awesome-icon icon="arrow-left" class="mr-2"></font-awesome-icon>
              <span>Retour</span>
            </button>
            <div class="header-title">
              <div class="title-icon">
                <font-awesome-icon icon="user-check"></font-awesome-icon>
              </div>
              <h1>Demandes d'Adhésion</h1>
            </div>
          </div>
          <div class="header-actions">
            <button class="btn-refresh" @click="loadAll()" :disabled="isFetching" title="Actualiser la liste">
              <font-awesome-icon icon="sync" :spin="isFetching"></font-awesome-icon>
              <span>Actualiser</span>
            </button>
          </div>
        </div>
      </div>

      <!-- Carte Principale -->
      <div class="main-card">
        <div class="card-content">
          <!-- Barre de Filtre -->
          <div class="search-section">
            <div class="search-container">
              <div class="filter-group">
                <label>Filtrer par statut:</label>
                <select class="filter-select" v-model="selectedStatut" @change="filterByStatut">
                  <option value="">Tous les statuts</option>
                  <option value="EN_ATTENTE">En attente</option>
                  <option value="APPROUVEE">Approuvée</option>
                  <option value="REJETEE">Rejetée</option>
                </select>
              </div>
            </div>
          </div>

          <!-- Contenu -->
          <div class="content-section">
            <!-- État Vide -->
            <div class="empty-state" v-if="!isFetching && demandes && demandes.length === 0">
              <div class="empty-icon">
                <font-awesome-icon icon="user-check"></font-awesome-icon>
              </div>
              <h3>Aucune demande d'adhésion trouvée</h3>
              <p>Il n'y a actuellement aucune demande d'adhésion à traiter.</p>
            </div>

            <!-- Tableau -->
            <div class="table-container" v-if="demandes && demandes.length > 0">
              <div class="table-wrapper">
                <table class="data-table">
                  <thead>
                    <tr>
                      <th scope="col">Client</th>
                      <th scope="col">Tontine</th>
                      <th
                        scope="col"
                        @click="changeOrder('dateDemande')"
                        class="sortable-header"
                        :class="{ 'active-sort': propOrder === 'dateDemande' }"
                      >
                        <div class="header-content">
                          <span>Date Demande</span>
                          <jhi-sort-indicator
                            :current-order="propOrder"
                            :reverse="reverse"
                            :field-name="'dateDemande'"
                          ></jhi-sort-indicator>
                        </div>
                      </th>
                      <th scope="col">Statut</th>
                      <th scope="col">Date Traitement</th>
                      <th scope="col">Agent Traitant</th>
                      <th scope="col" class="actions-header">Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="demande in demandes" :key="demande.id" class="table-row">
                      <td>
                        <router-link
                          v-if="demande.client"
                          :to="{ name: 'ClientView', params: { clientId: demande.client.id } }"
                          class="client-link"
                        >
                          {{ demande.client.nom }} {{ demande.client.prenoms }}
                        </router-link>
                        <span v-else>-</span>
                      </td>
                      <td>
                        <router-link
                          v-if="demande.tontine"
                          :to="{ name: 'TontineView', params: { tontineId: demande.tontine.id } }"
                          class="client-link"
                        >
                          {{ demande.tontine.nom }}
                        </router-link>
                        <span v-else>-</span>
                      </td>
                      <td>{{ formatDate(demande.dateDemande) }}</td>
                      <td>
                        <span
                          class="status-badge"
                          :class="{
                            'status-warning': demande.statut === 'EN_ATTENTE',
                            'status-success': demande.statut === 'APPROUVEE',
                            'status-danger': demande.statut === 'REJETEE',
                          }"
                        >
                          {{ formatStatut(demande.statut) }}
                        </span>
                      </td>
                      <td>{{ formatDate(demande.dateTraitement) }}</td>
                      <td>
                        <span v-if="demande.agentTraitant"> {{ demande.agentTraitant.nom }} {{ demande.agentTraitant.prenoms }} </span>
                        <span v-else>-</span>
                      </td>
                      <td class="actions-cell">
                        <div class="action-buttons">
                          <router-link
                            :to="{ name: 'DemandeAdhesionView', params: { demandeAdhesionId: demande.id } }"
                            custom
                            v-slot="{ navigate }"
                          >
                            <button @click="navigate" class="btn-action btn-view" title="Voir">
                              <font-awesome-icon icon="eye"></font-awesome-icon>
                            </button>
                          </router-link>
                          <!-- Agent peut demander la suppression -->
                          <button
                            v-if="demande.statut === 'EN_ATTENTE' && isAgent && !demande.demandeSuppressionEnvoyee"
                            @click="prepareDeleteRequest(demande)"
                            class="btn-action btn-warning"
                            title="Demander suppression"
                          >
                            <font-awesome-icon icon="exclamation-circle"></font-awesome-icon>
                          </button>
                          <!-- Afficher si demande de suppression envoyée -->
                          <button
                            v-if="demande.demandeSuppressionEnvoyee && !demande.suppressionApprouvee"
                            class="btn-action btn-pending"
                            disabled
                            title="Demande de suppression en attente"
                          >
                            <font-awesome-icon icon="hourglass-half"></font-awesome-icon>
                          </button>
                          <!-- Seul le gérant peut supprimer -->
                          <button
                            v-if="demande.statut === 'EN_ATTENTE' && isGerant"
                            @click="prepareRemove(demande)"
                            class="btn-action btn-delete"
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
            </div>

            <!-- Pagination -->
            <div class="pagination-section" v-show="demandes && demandes.length > 0">
              <div class="pagination-content">
                <div class="pagination-info">
                  <jhi-item-count :page="page" :total="queryCount" :itemsPerPage="itemsPerPage"></jhi-item-count>
                </div>
                <div class="pagination-controls">
                  <b-pagination
                    v-model="page"
                    :total-rows="totalItems"
                    :per-page="itemsPerPage"
                    size="sm"
                    class="custom-pagination"
                  ></b-pagination>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal de Suppression -->
    <b-modal
      ref="removeEntity"
      id="removeEntity"
      centered
      hide-header-close
      header-class="modal-header-custom"
      footer-class="modal-footer-custom"
      body-class="modal-body-custom"
    >
      <template #modal-header>
        <div class="modal-title">
          <font-awesome-icon icon="exclamation-triangle" class="title-icon"></font-awesome-icon>
          <h5>Confirmation de suppression</h5>
        </div>
      </template>

      <template #default>
        <div class="modal-content">
          <div class="warning-icon">
            <font-awesome-icon icon="trash"></font-awesome-icon>
          </div>
          <div class="warning-text">
            <p>Êtes-vous sûr de vouloir supprimer cette demande d'adhésion ?</p>
            <p class="text-muted">Cette action est irréversible.</p>
          </div>
        </div>
      </template>

      <template #modal-footer>
        <div class="modal-actions">
          <button type="button" class="btn-cancel" @click="closeDialog()">Annuler</button>
          <button type="button" class="btn-confirm-delete" @click="removeDemande()">Supprimer</button>
        </div>
      </template>
    </b-modal>

    <!-- Modal de Demande de Suppression -->
    <b-modal
      ref="deleteRequestModal"
      id="deleteRequestModal"
      centered
      hide-header-close
      header-class="modal-header-custom"
      footer-class="modal-footer-custom"
      body-class="modal-body-custom"
    >
      <template #modal-header>
        <div class="modal-title">
          <font-awesome-icon icon="exclamation-circle" class="title-icon warning"></font-awesome-icon>
          <h5>Demande de suppression</h5>
        </div>
      </template>

      <template #default>
        <div class="modal-content-form">
          <p class="mb-3">Veuillez saisir le motif de la demande de suppression :</p>
          <textarea
            v-model="deleteRequestMotif"
            class="form-textarea"
            rows="4"
            placeholder="Ex: Information incorrecte, doublon, etc."
            required
          ></textarea>
        </div>
      </template>

      <template #modal-footer>
        <div class="modal-actions">
          <button type="button" class="btn-cancel" @click="closeDeleteRequestDialog()">Annuler</button>
          <button type="button" class="btn-confirm-warning" @click="sendDeleteRequest()">Envoyer la demande</button>
        </div>
      </template>
    </b-modal>
  </div>
</template>

<script lang="ts" src="./demande-adhesion.component.ts"></script>

<style scoped>
.page-container {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  position: relative;
}

.content-container {
  flex: 1;
  margin-left: 300px;
  padding: 0;
  min-height: 100vh;
  width: calc(100% - 300px);
  margin-top: 0;
}

/* Header */
.page-header {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  padding: 2rem 2.5rem;
  color: white;
  position: relative;
  overflow: hidden;
  margin-top: 0;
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
  gap: 0.5rem;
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

.header-title {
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

.header-title h1 {
  margin: 0;
  font-size: 2rem;
  font-weight: 700;
  background: linear-gradient(135deg, #fff 0%, #fd9822 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-actions {
  display: flex;
  gap: 1rem;
}

.btn-refresh {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: white;
  backdrop-filter: blur(10px);
}

.btn-refresh:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

.btn-refresh:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* Carte Principale */
.main-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
  overflow: hidden;
  margin: 2rem 2.5rem;
}

.card-content {
  padding: 0;
}

/* Section Recherche/Filtre */
.search-section {
  padding: 1.5rem;
  border-bottom: 1px solid #e2e8f0;
  background: #f8f9fa;
}

.search-container {
  display: flex;
  gap: 12px;
  max-width: 600px;
}

.filter-group {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-group label {
  font-weight: 600;
  color: #0e2f45;
  font-size: 0.95rem;
}

.filter-select {
  width: 100%;
  padding: 14px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s ease;
  background: white;
  color: #334155;
  font-weight: 500;
}

.filter-select:focus {
  outline: none;
  border-color: #1a4d6d;
  box-shadow: 0 0 0 3px rgba(26, 77, 109, 0.1);
}

/* Section Contenu */
.content-section {
  padding: 0;
}

/* État Vide */
.empty-state {
  padding: 80px 24px;
  text-align: center;
}

.empty-icon {
  width: 80px;
  height: 80px;
  background: rgba(253, 152, 34, 0.1);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24px;
  color: #fd9822;
  font-size: 2rem;
}

.empty-state h3 {
  color: #0e2f45;
  margin-bottom: 12px;
  font-weight: 700;
}

.empty-state p {
  color: #64748b;
  margin-bottom: 32px;
  font-size: 1.1rem;
}

/* Tableau */
.table-container {
  padding: 0;
}

.table-wrapper {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table thead {
  background: rgba(14, 47, 69, 0.05);
}

.data-table th {
  padding: 20px 16px;
  text-align: left;
  font-weight: 600;
  color: #0e2f45;
  border-bottom: 2px solid #1a4d6d;
}

.sortable-header {
  cursor: pointer;
  transition: background-color 0.3s ease;
  position: relative;
}

.sortable-header:hover {
  background: rgba(253, 152, 34, 0.1);
}

.active-sort {
  background: rgba(253, 152, 34, 0.15);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.actions-header {
  text-align: center;
}

.table-row {
  transition: all 0.3s ease;
  border-bottom: 1px solid #e5e7eb;
}

.table-row:hover {
  background: rgba(253, 152, 34, 0.05);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.data-table td {
  padding: 20px 16px;
  color: #334155;
}

/* Liens Client/Tontine */
.client-link {
  color: #1a4d6d;
  text-decoration: none;
  font-weight: 600;
  transition: color 0.3s ease;
}

.client-link:hover {
  color: #fd9822;
  text-decoration: underline;
}

/* Status Badges */
.status-badge {
  padding: 6px 12px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.875rem;
  display: inline-block;
}

.status-warning {
  background: #fef3c7;
  color: #92400e;
  border: 1px solid #fde68a;
}

.status-success {
  background: #d1fae5;
  color: #065f46;
  border: 1px solid #a7f3d0;
}

.status-danger {
  background: #fee2e2;
  color: #991b1b;
  border: 1px solid #fecaca;
}

/* Actions */
.actions-cell {
  text-align: center;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.btn-action {
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  color: white;
}

.btn-view {
  background: #1a4d6d;
}

.btn-edit {
  background: #fd9822;
}

.btn-delete {
  background: #dc2626;
}

.btn-warning {
  background: #f59e0b;
}

.btn-pending {
  background: #6b7280;
  cursor: not-allowed;
}

.btn-action:hover:not(:disabled) {
  transform: translateY(-2px) scale(1.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

/* Pagination */
.pagination-section {
  padding: 24px;
  border-top: 1px solid #e5e7eb;
  background: #f8f9fa;
}

.pagination-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-info {
  color: #64748b;
  font-weight: 500;
}

.custom-pagination :deep(.page-item .page-link) {
  border: none;
  color: #64748b;
  padding: 8px 16px;
  border-radius: 8px;
  margin: 0 4px;
  transition: all 0.3s ease;
}

.custom-pagination :deep(.page-item.active .page-link) {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
}

.custom-pagination :deep(.page-item:not(.active) .page-link:hover) {
  background: rgba(253, 152, 34, 0.1);
  color: #fd9822;
}

/* Modal */
.modal-header-custom {
  border-bottom: 2px solid rgba(253, 152, 34, 0.2);
  padding: 24px;
}

.modal-title {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #0e2f45;
}

.modal-title .title-icon {
  color: #dc2626;
  font-size: 1.5rem;
}

.modal-title .title-icon.warning {
  color: #f59e0b;
}

.modal-body-custom {
  padding: 32px 24px;
}

.modal-content {
  display: flex;
  align-items: center;
  gap: 20px;
  text-align: left;
}

.modal-content-form {
  text-align: left;
}

.modal-content-form p {
  color: #0e2f45;
  font-weight: 600;
  margin-bottom: 16px;
}

.form-textarea {
  width: 100%;
  padding: 14px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s ease;
  font-family: inherit;
  resize: vertical;
}

.form-textarea:focus {
  outline: none;
  border-color: #1a4d6d;
  box-shadow: 0 0 0 3px rgba(26, 77, 109, 0.1);
}

.warning-icon {
  width: 60px;
  height: 60px;
  background: #fef2f2;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #dc2626;
  font-size: 1.75rem;
}

.warning-text p {
  margin: 0;
  font-size: 1.1rem;
}

.warning-text p:first-child {
  color: #0e2f45;
  font-weight: 600;
  margin-bottom: 8px;
}

.modal-footer-custom {
  border-top: 2px solid rgba(253, 152, 34, 0.2);
  padding: 20px 24px;
}

.modal-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.btn-cancel,
.btn-confirm-delete,
.btn-confirm-warning {
  padding: 12px 24px;
  border: none;
  border-radius: 10px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-cancel {
  background: #f1f5f9;
  color: #64748b;
  border: 2px solid #e5e7eb;
}

.btn-cancel:hover {
  background: #e5e7eb;
  color: #334155;
}

.btn-confirm-delete {
  background: #dc2626;
  color: white;
  border: 2px solid #dc2626;
}

.btn-confirm-delete:hover {
  background: #b91c1c;
  border-color: #b91c1c;
  transform: translateY(-2px);
}

.btn-confirm-warning {
  background: #f59e0b;
  color: white;
  border: 2px solid #f59e0b;
}

.btn-confirm-warning:hover {
  background: #d97706;
  border-color: #d97706;
  transform: translateY(-2px);
}

/* Responsive */
@media (max-width: 1024px) {
  .content-container {
    margin-left: 0;
    padding: 0;
    width: 100%;
  }

  .page-header {
    padding: 1.5rem;
  }

  .main-card {
    margin: 1.5rem;
  }

  .header-content {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }

  .header-left {
    justify-content: space-between;
  }

  .search-container {
    flex-direction: column;
    max-width: 100%;
  }

  .action-buttons {
    flex-wrap: wrap;
  }

  .btn-action {
    width: 35px;
    height: 35px;
  }
}

@media (max-width: 768px) {
  .page-header {
    padding: 1rem;
  }

  .main-card {
    margin: 1rem;
  }

  .header-left {
    flex-direction: column;
    gap: 16px;
  }

  .header-title h1 {
    font-size: 1.5rem;
  }

  .data-table {
    font-size: 0.9rem;
  }

  .pagination-content {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }

  .modal-content {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }
}
</style>
