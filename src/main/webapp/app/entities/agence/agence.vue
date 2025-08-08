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
  background-color: #f5f8fa;
}

.sidebar {
  flex: 0 0 250px;
  background-color: #2c3e50;
  color: white;
  height: 100vh;
  position: sticky;
  top: 0;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
  z-index: 100;
}

.main-content {
  flex: 1;
  padding: 2rem;
  overflow-y: auto;
}

.agence-list-container {
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

/* Header Styles */
.list-header {
  margin-bottom: 2rem;
  background-color: white;
  padding: 1.5rem;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
}

.page-title {
  font-size: 1.8rem;
  font-weight: 600;
  color: #2c3e50;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 0.75rem;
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
  padding: 0.75rem 1.25rem;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.2s ease;
  border: none;
  cursor: pointer;
}

.btn-refresh {
  background-color: #f8f9fa;
  color: #3498db;
  border: 1px solid #3498db;
}

.btn-refresh:hover:not(:disabled) {
  background-color: #e3f2fd;
  transform: translateY(-1px);
}

.btn-refresh:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-create {
  background-color: #3498db;
  color: white;
  box-shadow: 0 2px 5px rgba(52, 152, 219, 0.2);
}

.btn-create:hover {
  background-color: #2980b9;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.3);
}

/* Search Section */
.search-section {
  margin-bottom: 2rem;
  background-color: white;
  padding: 1.5rem;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.search-box {
  display: flex;
  max-width: 600px;
  margin: 0 auto;
  border-radius: 8px;
  overflow: hidden;
  background-color: #3498db;
  transition: all 0.3s;
}

.search-input {
  flex: 1;
  padding: 0.75rem 1rem;
  border: none;
  font-size: 1rem;
  outline: none;
  background-color: white;
}

.search-btn {
  padding: 0 1.25rem;
  border: none;
  background-color: #3498db;
  color: white;
  cursor: pointer;
  transition: background-color 0.3s;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.search-btn:hover {
  background-color: #2980b9;
}

.search-text {
  display: inline-block;
}

.clear-btn {
  padding: 0 1rem;
  border: none;
  background-color: #e74c3c;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.clear-btn:hover {
  background-color: #c0392b;
}

/* Empty State */
.empty-state {
  text-align: center;
  padding: 3rem;
  background-color: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  color: #7f8c8d;
  margin-bottom: 2rem;
}

.empty-state i {
  font-size: 3rem;
  margin-bottom: 1rem;
  color: #bdc3c7;
}

.empty-state p {
  font-size: 1.2rem;
  margin: 0 0 1.5rem 0;
}

/* Table Styles */
.agence-table-container {
  background-color: white;
  border-radius: 10px;
  box-shadow: 0 2px 15px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  margin-bottom: 2rem;
}

.agence-table {
  width: 100%;
  border-collapse: collapse;
}

.agence-table th {
  background-color: #f8f9fa;
  color: #2c3e50;
  font-weight: 600;
  text-align: left;
  padding: 1rem;
  cursor: pointer;
  transition: background-color 0.2s;
  border-bottom: 2px solid #e9ecef;
}

.agence-table th:hover {
  background-color: #f1f5f9;
}

.agence-table th.active {
  background-color: #e3f2fd;
  color: #3498db;
}

.th-content {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.agence-table td {
  padding: 1rem;
  border-top: 1px solid #f1f1f1;
  vertical-align: middle;
  transition: background-color 0.2s;
}

.agence-row:hover {
  background-color: #f8fafc;
}

.agence-name {
  font-weight: 500;
  color: #2c3e50;
}

.code-agence {
  font-family: 'Courier New', monospace;
  background-color: #f3f4f6;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  display: inline-block;
  font-size: 0.9em;
}

/* Action Buttons */
.actions-cell {
  width: 180px;
}

.action-buttons {
  display: flex;
  gap: 0.5rem;
  justify-content: flex-end;
}

.btn-action {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 0.8rem;
  border-radius: 20px;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
  color: white;
  font-size: 0.9rem;
  white-space: nowrap;
}

.btn-view {
  background-color: #3498db;
}

.btn-view:hover {
  background-color: #2980b9;
  transform: translateY(-1px);
}

.btn-edit {
  background-color: #f39c12;
}

.btn-edit:hover {
  background-color: #e67e22;
  transform: translateY(-1px);
}

.btn-delete {
  background-color: #e74c3c;
}

.btn-delete:hover {
  background-color: #c0392b;
  transform: translateY(-1px);
}

.btn-text {
  display: inline-block;
}

/* Pagination */
.pagination-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
  margin-top: 2rem;
}

.pagination-info {
  color: #7f8c8d;
  font-size: 0.9rem;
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
@media (max-width: 992px) {
  .page-layout {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
    height: auto;
    position: static;
  }

  .main-content {
    padding: 1.5rem;
  }

  .header-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 1.5rem;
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

  .agence-table {
    display: block;
    overflow-x: auto;
    white-space: nowrap;
  }

  .action-buttons {
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .btn-text,
  .search-text {
    display: none;
  }

  .btn-action {
    padding: 0.5rem;
    border-radius: 50%;
    width: 36px;
    height: 36px;
    justify-content: center;
  }

  .search-btn {
    padding: 0 0.75rem;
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
