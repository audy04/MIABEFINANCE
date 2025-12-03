<template>
  <div class="page-layout">
    <SidebarGerant class="sidebar" />

    <div class="main-content">
      <div class="agence-list-container">
        <!-- Header Section -->
        <div class="list-header">
          <div class="header-content">
            <h2 class="page-title">
              <i class="fas fa-building"></i>
              <span v-text="t$('miabefinanceApp.agence.home.title')" id="agence-heading"></span>
            </h2>

            <div class="header-actions">
              <button class="btn btn-refresh" @click="handleSyncList" :disabled="isFetching" data-cy="refreshButton">
                <i class="fas fa-sync" :class="{ 'fa-spin': isFetching }"></i>
                <span v-text="t$('miabefinanceApp.agence.home.refreshListLabel')"></span>
              </button>

              <router-link :to="{ name: 'AgenceCreate' }" custom v-slot="{ navigate }">
                <button @click="navigate" class="btn btn-create" data-cy="entityCreateButton">
                  <i class="fas fa-plus"></i>
                  <span v-text="t$('miabefinanceApp.agence.home.createLabel')"></span>
                </button>
              </router-link>
            </div>
          </div>
        </div>

        <!-- Search Section -->
        <div class="search-section">
          <form name="searchForm" @submit.prevent="search(currentSearch)">
            <div class="search-box">
              <input
                type="text"
                class="search-input"
                name="currentSearch"
                id="currentSearch"
                :placeholder="t$('miabefinanceApp.agence.home.search')"
                v-model="currentSearch"
              />
              <button type="submit" class="search-btn">
                <i class="fas fa-search"></i>
                <span class="search-text">Rechercher</span>
              </button>
              <button type="button" class="clear-btn" @click="clear()" v-if="currentSearch">
                <i class="fas fa-times"></i>
              </button>
            </div>
          </form>
        </div>

        <!-- Empty State -->
        <div class="empty-state" v-if="!isFetching && agences && agences.length === 0">
          <i class="fas fa-inbox"></i>
          <p v-text="t$('miabefinanceApp.agence.home.notFound')"></p>
          <button class="btn btn-create" @click="$router.push({ name: 'AgenceCreate' })">
            <i class="fas fa-plus"></i> Créer une agence
          </button>
        </div>

        <!-- Agence Table -->
        <div class="agence-table-container" v-if="agences && agences.length > 0">
          <div class="table-responsive">
            <table class="agence-table">
              <thead>
                <tr>
                  <th scope="row" @click="changeOrder('nom')" :class="{ active: propOrder === 'nom' }">
                    <div class="th-content">
                      <span v-text="t$('miabefinanceApp.agence.nom')"></span>
                      <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'nom'"></jhi-sort-indicator>
                    </div>
                  </th>
                  <th scope="row" @click="changeOrder('localisation')" :class="{ active: propOrder === 'localisation' }">
                    <div class="th-content">
                      <span v-text="t$('miabefinanceApp.agence.localisation')"></span>
                      <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'localisation'"></jhi-sort-indicator>
                    </div>
                  </th>
                  <th scope="row" @click="changeOrder('codeAgence')" :class="{ active: propOrder === 'codeAgence' }">
                    <div class="th-content">
                      <span v-text="t$('miabefinanceApp.agence.codeAgence')"></span>
                      <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'codeAgence'"></jhi-sort-indicator>
                    </div>
                  </th>
                  <th scope="row" @click="changeOrder('contact')" :class="{ active: propOrder === 'contact' }">
                    <div class="th-content">
                      <span v-text="t$('miabefinanceApp.agence.contact')"></span>
                      <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'contact'"></jhi-sort-indicator>
                    </div>
                  </th>
                  <th scope="row" @click="changeOrder('ville')" :class="{ active: propOrder === 'ville' }">
                    <div class="th-content">
                      <span v-text="t$('miabefinanceApp.agence.ville')"></span>
                      <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'ville'"></jhi-sort-indicator>
                    </div>
                  </th>
                  <th scope="row" class="actions-header">
                    <span>Actions</span>
                  </th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="agence in agences" :key="agence.id" data-cy="entityTable" class="agence-row">
                  <td class="agence-name">{{ agence.nom }}</td>
                  <td>{{ agence.localisation }}</td>
                  <td class="code-agence">{{ agence.codeAgence }}</td>
                  <td>{{ agence.contact }}</td>
                  <td>{{ agence.ville }}</td>
                  <td class="actions-cell">
                    <div class="action-buttons">
                      <router-link :to="{ name: 'AgenceView', params: { agenceId: agence.id } }" custom v-slot="{ navigate }">
                        <button @click="navigate" class="btn-action btn-view" data-cy="entityDetailsButton" title="Détails">
                          <i class="fas fa-eye"></i>
                          <span class="btn-text">Détails</span>
                        </button>
                      </router-link>

                      <router-link :to="{ name: 'AgenceEdit', params: { agenceId: agence.id } }" custom v-slot="{ navigate }">
                        <button @click="navigate" class="btn-action btn-edit" data-cy="entityEditButton" title="Modifier">
                          <i class="fas fa-pencil-alt"></i>
                          <span class="btn-text">Modifier</span>
                        </button>
                      </router-link>

                      <button @click="prepareRemove(agence)" class="btn-action btn-delete" data-cy="entityDeleteButton" title="Supprimer">
                        <i class="fas fa-trash"></i>
                        <span class="btn-text">Supprimer</span>
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Pagination -->
        <div class="pagination-section" v-show="agences && agences.length > 0">
          <div class="pagination-info">
            <jhi-item-count :page="page" :total="queryCount" :itemsPerPage="itemsPerPage"></jhi-item-count>
          </div>
          <div class="pagination-controls">
            <b-pagination size="md" :total-rows="totalItems" v-model="page" :per-page="itemsPerPage" pills align="center"></b-pagination>
          </div>
        </div>

        <!-- Delete Confirmation Modal -->
        <b-modal ref="removeEntity" id="removeEntity" centered hide-header-close modal-class="confirmation-modal">
          <template #modal-header>
            <h5 class="modal-title">
              <i class="fas fa-exclamation-circle"></i>
              <span v-text="t$('entity.delete.title')"></span>
            </h5>
          </template>

          <div class="modal-body">
            <p v-text="t$('miabefinanceApp.agence.delete.question', { id: removeId })"></p>
          </div>

          <template #modal-footer>
            <div class="modal-footer-btns">
              <button type="button" class="btn btn-cancel" v-text="t$('entity.action.cancel')" @click="closeDialog()"></button>
              <button type="button" class="btn btn-confirm-delete" v-text="t$('entity.action.delete')" @click="removeAgence()"></button>
            </div>
          </template>
        </b-modal>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { type Ref, defineComponent, inject, onMounted, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';

import AgenceService from './agence.service';
import { type IAgence } from '@/shared/model/agence.model';
import { useAlertService } from '@/shared/alert/alert.service';
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'Agence',
  components: {
    SidebarGerant,
  },
  setup() {
    const { t: t$ } = useI18n();
    const agenceService = inject('agenceService', () => new AgenceService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const currentSearch = ref('');
    const itemsPerPage = ref(20);
    const queryCount: Ref<number> = ref(null);
    const page: Ref<number> = ref(1);
    const propOrder = ref('id');
    const reverse = ref(false);
    const totalItems = ref(0);

    const agences: Ref<IAgence[]> = ref([]);

    const isFetching = ref(false);

    const clear = () => {
      currentSearch.value = '';
      page.value = 1;
    };

    const sort = (): Array<any> => {
      const result = [`${propOrder.value},${reverse.value ? 'desc' : 'asc'}`];
      if (propOrder.value !== 'id') {
        result.push('id');
      }
      return result;
    };

    const retrieveAgences = async () => {
      isFetching.value = true;
      try {
        const paginationQuery = {
          page: page.value - 1,
          size: itemsPerPage.value,
          sort: sort(),
        };
        const res = currentSearch.value
          ? await agenceService().search(currentSearch.value, paginationQuery)
          : await agenceService().retrieve(paginationQuery);
        totalItems.value = Number(res.headers['x-total-count']);
        queryCount.value = totalItems.value;
        agences.value = res.data;
      } catch (err) {
        alertService.showHttpError(err.response);
      } finally {
        isFetching.value = false;
      }
    };

    const handleSyncList = () => {
      retrieveAgences();
    };

    onMounted(async () => {
      await retrieveAgences();
    });

    const search = query => {
      if (!query) {
        return clear();
      }
      currentSearch.value = query;
      retrieveAgences();
    };

    const removeId: Ref<number> = ref(null);
    const removeEntity = ref<any>(null);
    const prepareRemove = (instance: IAgence) => {
      removeId.value = instance.id;
      removeEntity.value.show();
    };
    const closeDialog = () => {
      removeEntity.value.hide();
    };
    const removeAgence = async () => {
      try {
        await agenceService().delete(removeId.value);
        const message = t$('miabefinanceApp.agence.deleted', { param: removeId.value }).toString();
        alertService.showInfo(message, { variant: 'danger' });
        removeId.value = null;
        retrieveAgences();
        closeDialog();
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    const changeOrder = (newOrder: string) => {
      if (propOrder.value === newOrder) {
        reverse.value = !reverse.value;
      } else {
        reverse.value = false;
      }
      propOrder.value = newOrder;
    };

    // Whenever order changes, reset the pagination
    watch([propOrder, reverse], async () => {
      if (page.value === 1) {
        // first page, retrieve new data
        await retrieveAgences();
      } else {
        // reset the pagination
        clear();
      }
    });

    // Whenever page changes, switch to the new page.
    watch(page, async () => {
      await retrieveAgences();
    });

    return {
      agences,
      handleSyncList,
      isFetching,
      retrieveAgences,
      clear,
      currentSearch,
      removeId,
      removeEntity,
      prepareRemove,
      closeDialog,
      removeAgence,
      itemsPerPage,
      queryCount,
      page,
      propOrder,
      reverse,
      totalItems,
      changeOrder,
      t$,
    };
  },
});
</script>

<style scoped>
/* Layout Styles */
.page-layout {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  position: relative;
}

.sidebar {
  width: 300px;
  position: fixed;
  left: 0;
  top: 0;
  height: 100vh;
  z-index: 1000;
}

.main-content {
  flex: 1;
  margin-left: 300px;
  padding: 0;
  min-height: 100vh;
  width: calc(100% - 300px);
  overflow-y: auto;
}

.agence-list-container {
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  padding: 2rem 2.5rem;
}

/* Header Styles */
.list-header {
  margin-bottom: 2rem;
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  padding: 2rem 2.5rem;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  position: relative;
  overflow: hidden;
}

.list-header::before {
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
  flex-wrap: wrap;
  gap: 1rem;
  position: relative;
  z-index: 2;
}

.page-title {
  font-size: 2rem;
  font-weight: 700;
  color: white;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.page-title i {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  padding: 1rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(253, 152, 34, 0.3);
}

.header-actions {
  display: flex;
  gap: 1rem;
}

.btn-refresh,
.btn-create {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
  border: none;
  cursor: pointer;
}

.btn-refresh {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.btn-refresh:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn-refresh:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-create {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(253, 152, 34, 0.3);
}

.btn-create:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(253, 152, 34, 0.4);
}

/* Search Section */
.search-section {
  margin-bottom: 2rem;
  background-color: white;
  padding: 2rem;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.search-box {
  display: flex;
  max-width: 700px;
  margin: 0 auto;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
  transition: all 0.3s;
}

.search-box:focus-within {
  border-color: #fd9822;
  box-shadow: 0 0 0 0.2rem rgba(253, 152, 34, 0.25);
}

.search-input {
  flex: 1;
  padding: 1rem 1.25rem;
  border: none;
  font-size: 1rem;
  outline: none;
  background-color: white;
}

.search-btn {
  padding: 0 1.5rem;
  border: none;
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-weight: 600;
}

.search-btn:hover {
  background: linear-gradient(135deg, #1a4d6d 0%, #0e2f45 100%);
  transform: translateX(-2px);
}

.search-text {
  display: inline-block;
}

.clear-btn {
  padding: 0 1.25rem;
  border: none;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.clear-btn:hover {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  transform: translateX(-2px);
}

/* Empty State */
.empty-state {
  text-align: center;
  padding: 4rem 3rem;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 2px dashed #cbd5e1;
  margin-bottom: 2rem;
}

.empty-state i {
  font-size: 4rem;
  margin-bottom: 1.5rem;
  color: #94a3b8;
}

.empty-state p {
  font-size: 1.2rem;
  margin: 0 0 2rem 0;
  color: #64748b;
  font-weight: 500;
}

/* Table Styles */
.agence-table-container {
  background-color: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(0, 0, 0, 0.05);
  overflow: hidden;
  margin-bottom: 2rem;
}

.agence-table {
  width: 100%;
  border-collapse: collapse;
}

.agence-table th {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  color: #0e2f45;
  font-weight: 600;
  text-align: left;
  padding: 1.25rem 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  text-transform: uppercase;
  font-size: 0.85rem;
  letter-spacing: 0.5px;
  user-select: none;
}

.agence-table th:hover {
  background: linear-gradient(135deg, rgba(14, 47, 69, 0.05) 0%, rgba(14, 47, 69, 0.08) 100%);
  color: #fd9822;
}

.agence-table th.active {
  background: linear-gradient(135deg, rgba(253, 152, 34, 0.1) 0%, rgba(253, 152, 34, 0.15) 100%);
  color: #fd9822;
}

.th-content {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-weight: 600;
}

.agence-table td {
  padding: 1.25rem 1rem;
  border-top: 1px solid rgba(0, 0, 0, 0.05);
  vertical-align: middle;
  transition: all 0.2s ease;
  color: #334155;
}

.agence-row {
  transition: all 0.2s ease;
}

.agence-row:hover {
  background: linear-gradient(135deg, rgba(253, 152, 34, 0.03) 0%, rgba(230, 137, 30, 0.03) 100%);
  transform: scale(1.002);
}

.agence-name {
  font-weight: 600;
  color: #0e2f45;
}

.code-agence {
  font-family: 'JetBrains Mono', 'Courier New', monospace;
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #1e40af;
  padding: 0.4rem 0.75rem;
  border-radius: 8px;
  display: inline-block;
  font-size: 0.9em;
  font-weight: 600;
  border: 1px solid #93c5fd;
}

/* Action Buttons */
.actions-cell {
  width: 200px;
  text-align: right;
}

.actions-header {
  text-align: center;
}

.action-buttons {
  display: flex;
  gap: 0.5rem;
  justify-content: flex-end;
  flex-wrap: wrap;
}

.btn-action {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  color: white;
  font-size: 0.85rem;
  font-weight: 600;
  white-space: nowrap;
}

.btn-text {
  display: none;
}

.btn-action i {
  font-size: 0.9rem;
}

.btn-view {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  box-shadow: 0 2px 8px rgba(14, 47, 69, 0.2);
}

.btn-view:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(14, 47, 69, 0.3);
}

.btn-edit {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  box-shadow: 0 2px 8px rgba(253, 152, 34, 0.2);
}

.btn-edit:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(253, 152, 34, 0.3);
}

.btn-delete {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.2);
}

.btn-delete:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

.btn-text {
  display: inline-block;
}

/* Pagination */
.pagination-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1.5rem;
  margin-top: 2rem;
  padding: 1.5rem;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.pagination-info {
  color: #64748b;
  font-size: 0.95rem;
  font-weight: 500;
}

/* Modal Styles */
.confirmation-modal .modal-header {
  border-bottom: none;
  padding-bottom: 0;
}

.confirmation-modal .modal-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #e53935;
}

.confirmation-modal .modal-body {
  text-align: center;
  padding: 2rem 1rem;
  font-size: 1.1rem;
}

.modal-footer-btns {
  display: flex;
  gap: 1rem;
  justify-content: center;
  width: 100%;
}

.btn-cancel {
  background-color: #f8f9fa;
  color: #6c757d;
  border: 1px solid #dee2e6;
  padding: 0.5rem 1.5rem;
  border-radius: 8px;
  transition: all 0.2s;
}

.btn-cancel:hover {
  background-color: #e9ecef;
}

.btn-confirm-delete {
  background-color: #e53935;
  color: white;
  border: none;
  padding: 0.5rem 1.5rem;
  border-radius: 8px;
  transition: all 0.2s;
}

.btn-confirm-delete:hover {
  background-color: #c62828;
}

/* Responsive Adjustments */
@media (max-width: 1024px) {
  .main-content {
    margin-left: 0;
    width: 100%;
  }

  .agence-list-container {
    padding: 1.5rem;
  }
}

@media (max-width: 768px) {
  .agence-list-container {
    padding: 1rem;
  }

  .list-header {
    padding: 1.5rem;
    border-radius: 12px;
  }

  .header-content {
    flex-direction: column;
    align-items: stretch;
  }

  .page-title {
    font-size: 1.5rem;
  }

  .header-actions {
    width: 100%;
    flex-direction: column;
  }

  .btn-refresh,
  .btn-create {
    width: 100%;
    justify-content: center;
  }

  .search-section {
    padding: 1.5rem;
  }

  .search-box {
    flex-direction: column;
    max-width: 100%;
  }

  .search-btn,
  .clear-btn {
    padding: 0.75rem;
  }

  .table-responsive {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }

  .agence-table {
    min-width: 800px;
  }

  .btn-text {
    display: none;
  }

  .action-buttons {
    gap: 0.3rem;
  }

  .btn-action {
    padding: 0.5rem;
  }

  .pagination-section {
    padding: 1rem;
  }

  .btn-text,
  .search-text {
    display: none;
  }

  .btn-action i {
    font-size: 1rem;
  }
}

@media (max-width: 480px) {
  .agence-list-container {
    padding: 0.5rem;
  }

  .list-header,
  .search-section,
  .empty-state,
  .agence-table-container,
  .pagination-section {
    border-radius: 12px;
  }

  .page-title {
    font-size: 1.2rem;
  }

  .page-title i {
    padding: 0.75rem;
    font-size: 1rem;
  }
}

@media (max-width: 576px) {
  .main-content {
    padding: 1rem;
  }

  .page-title {
    font-size: 1.5rem;
  }

  .search-box {
    flex-direction: column;
    border: none;
    background-color: transparent;
  }

  .search-input {
    border: 1px solid #e0e0e0;
    border-radius: 8px;
    margin-bottom: 0.5rem;
  }

  .search-btn,
  .clear-btn {
    border-radius: 8px;
    padding: 0.75rem;
    justify-content: center;
    width: 100%;
  }

  .modal-footer-btns {
    flex-direction: column;
  }

  .btn-cancel,
  .btn-confirm-delete {
    width: 100%;
  }
}
</style>
