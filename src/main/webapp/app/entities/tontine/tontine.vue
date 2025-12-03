<template>
  <div class="page-container">
    <SidebarClient v-if="isClient" />
    <SidebarGerant v-else-if="isGerant" />
    <SidebarAgent v-else-if="isAgent" />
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
                <font-awesome-icon icon="hand-holding-usd"></font-awesome-icon>
              </div>
              <h1 v-text="t$('miabefinanceApp.tontine.home.title')"></h1>
            </div>
          </div>
          <div class="header-actions">
            <button
              class="btn-refresh"
              @click="handleSyncList"
              :disabled="isFetching"
              v-tooltip="t$('miabefinanceApp.tontine.home.refreshListLabel')"
            >
              <font-awesome-icon icon="sync" :spin="isFetching"></font-awesome-icon>
              <span>Actualiser</span>
            </button>
            <router-link :to="{ name: 'TontineCreate' }" custom v-slot="{ navigate }">
              <button @click="navigate" class="btn-create" v-tooltip="t$('miabefinanceApp.tontine.home.createLabel')">
                <font-awesome-icon icon="plus"></font-awesome-icon>
                <span v-text="t$('miabefinanceApp.tontine.home.createLabel')"></span>
              </button>
            </router-link>
          </div>
        </div>
      </div>

      <!-- Carte Principale -->
      <div class="main-card">
        <div class="card-content">
          <!-- Barre de Recherche -->
          <div class="search-section">
            <div class="search-container">
              <div class="search-input-wrapper">
                <font-awesome-icon icon="search" class="search-icon"></font-awesome-icon>
                <input
                  type="text"
                  class="search-input"
                  :placeholder="t$('miabefinanceApp.tontine.home.search')"
                  v-model="currentSearch"
                  @keyup.enter="search(currentSearch)"
                />
                <button class="btn-clear" @click="clear()" v-if="currentSearch" v-tooltip="t$('entity.action.clear')">
                  <font-awesome-icon icon="times"></font-awesome-icon>
                </button>
              </div>
              <button class="btn-search" @click="search(currentSearch)">
                <span>Rechercher</span>
              </button>
            </div>
          </div>

          <!-- Contenu -->
          <div class="content-section">
            <!-- État Vide -->
            <div class="empty-state" v-if="!isFetching && tontines && tontines.length === 0">
              <div class="empty-icon">
                <font-awesome-icon icon="hand-holding-usd"></font-awesome-icon>
              </div>
              <h3>Aucune tontine trouvée</h3>
              <p v-text="t$('miabefinanceApp.tontine.home.notFound')"></p>
              <router-link :to="{ name: 'TontineCreate' }" custom v-slot="{ navigate }">
                <button @click="navigate" class="btn-create-large">
                  <font-awesome-icon icon="plus"></font-awesome-icon>
                  <span>Créer une tontine</span>
                </button>
              </router-link>
            </div>

            <!-- Tableau -->
            <div class="table-container" v-if="tontines && tontines.length > 0">
              <div class="table-wrapper">
                <table class="data-table">
                  <thead>
                    <tr>
                      <th
                        scope="col"
                        @click="changeOrder('codeTontine')"
                        class="sortable-header"
                        :class="{ 'active-sort': propOrder === 'codeTontine' }"
                      >
                        <div class="header-content">
                          <span v-text="t$('miabefinanceApp.tontine.codeTontine')"></span>
                          <jhi-sort-indicator
                            :current-order="propOrder"
                            :reverse="reverse"
                            :field-name="'codeTontine'"
                          ></jhi-sort-indicator>
                        </div>
                      </th>
                      <th scope="col" @click="changeOrder('nom')" class="sortable-header" :class="{ 'active-sort': propOrder === 'nom' }">
                        <div class="header-content">
                          <span v-text="t$('miabefinanceApp.tontine.nom')"></span>
                          <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'nom'"></jhi-sort-indicator>
                        </div>
                      </th>
                      <th scope="col" v-text="t$('miabefinanceApp.tontine.montantCotisation')"></th>
                      <th scope="col" v-text="t$('miabefinanceApp.tontine.frequence')"></th>
                      <th scope="col" v-text="t$('miabefinanceApp.tontine.dateDebut')"></th>
                      <th scope="col" v-text="t$('miabefinanceApp.tontine.dateFin')"></th>
                      <th scope="col" v-text="t$('miabefinanceApp.tontine.statut')"></th>
                      <th scope="col" class="actions-header">Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="tontine in tontines" :key="tontine.id" class="table-row">
                      <td class="code-cell">
                        <span class="code-badge">{{ tontine.codeTontine }}</span>
                      </td>
                      <td class="tontine-name">{{ tontine.nom }}</td>
                      <td class="amount-cell">{{ formatCurrency(tontine.montantCotisation) }} FCFA</td>
                      <td>
                        <span class="badge badge-frequence">
                          {{ t$('miabefinanceApp.Frequence.' + tontine.frequence) }}
                        </span>
                      </td>
                      <td>{{ formatDate(tontine.dateDebut) }}</td>
                      <td>{{ formatDate(tontine.dateFin) }}</td>
                      <td>
                        <span
                          class="badge badge-statut"
                          :class="{
                            'badge-active': tontine.statut === 'ACTIVE',
                            'badge-suspendue': tontine.statut === 'SUSPENDUE',
                            'badge-terminee': tontine.statut === 'TERMINEE',
                          }"
                        >
                          {{ t$('miabefinanceApp.StatutTontine.' + tontine.statut) }}
                        </span>
                      </td>
                      <td class="actions-cell">
                        <div class="action-buttons">
                          <router-link :to="{ name: 'TontineView', params: { tontineId: tontine.id } }" custom v-slot="{ navigate }">
                            <button @click="navigate" class="btn-action btn-view" v-tooltip="t$('entity.action.view')">
                              <font-awesome-icon icon="eye"></font-awesome-icon>
                            </button>
                          </router-link>
                          <router-link :to="{ name: 'TontineEdit', params: { tontineId: tontine.id } }" custom v-slot="{ navigate }">
                            <button @click="navigate" class="btn-action btn-edit" v-tooltip="t$('entity.action.edit')">
                              <font-awesome-icon icon="pencil-alt"></font-awesome-icon>
                            </button>
                          </router-link>
                          <!-- Agent peut demander la suppression -->
                          <button
                            v-if="isAgent && !tontine.demandeSuppressionEnvoyee"
                            @click="prepareDeleteRequest(tontine)"
                            class="btn-action btn-request"
                            title="Demander suppression"
                          >
                            <font-awesome-icon icon="exclamation-circle"></font-awesome-icon>
                          </button>
                          <!-- Afficher si demande de suppression envoyée -->
                          <button
                            v-if="tontine.demandeSuppressionEnvoyee && !tontine.suppressionApprouvee"
                            class="btn-action btn-pending"
                            disabled
                            title="Demande de suppression en attente"
                          >
                            <font-awesome-icon icon="hourglass-half"></font-awesome-icon>
                          </button>
                          <!-- Seul le gérant peut supprimer -->
                          <button
                            v-if="isGerant"
                            @click="prepareRemove(tontine)"
                            class="btn-action btn-delete"
                            v-tooltip="t$('entity.action.delete')"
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
            <div class="pagination-section" v-show="tontines && tontines.length > 0">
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
              <p v-text="t$('miabefinanceApp.tontine.delete.question', { id: removeId })"></p>
              <p class="text-muted">Cette action est irréversible.</p>
            </div>
          </div>
        </template>

        <template #modal-footer>
          <div class="modal-actions">
            <button type="button" class="btn-cancel" @click="closeDialog()" v-text="t$('entity.action.cancel')"></button>
            <button type="button" class="btn-confirm-delete" @click="removeTontine()" v-text="t$('entity.action.delete')"></button>
          </div>
        </template>
      </b-modal>

      <!-- Modal Demande de Suppression -->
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
            <font-awesome-icon icon="exclamation-circle" class="title-icon-warning"></font-awesome-icon>
            <h5>Demande de suppression</h5>
          </div>
        </template>

        <template #default>
          <div class="modal-request-content">
            <p class="mb-3">Veuillez saisir le motif de la demande de suppression :</p>
            <textarea
              v-model="deleteRequestMotif"
              class="form-control-custom"
              rows="4"
              placeholder="Ex: Information incorrecte, tontine annulée, etc."
              required
            ></textarea>
          </div>
        </template>

        <template #modal-footer>
          <div class="modal-actions">
            <button type="button" class="btn-cancel" @click="closeDeleteRequestDialog()">Annuler</button>
            <button type="button" class="btn-confirm-request" @click="sendDeleteRequest()">Envoyer la demande</button>
          </div>
        </template>
      </b-modal>
    </div>
  </div>
</template>

<script lang="ts">
import { computed, defineComponent, inject, ref, onMounted, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import TontineService from './tontine.service';
import { type ITontine } from '@/shared/model/tontine.model';
import { useAlertService } from '@/shared/alert/alert.service';
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';
import SidebarClient from '@/Sidebar/sidebar-client.vue';
import { useStore } from '@/store';

export default defineComponent({
  components: {
    SidebarAgent,
    SidebarGerant,
    SidebarClient,
  },
  setup() {
    const { t: t$ } = useI18n();
    const tontineService = inject('tontineService', () => new TontineService());
    const alertService = inject('alertService', () => useAlertService(), true);
    const store = useStore();

    // Vérifier si l'utilisateur est un client
    const isClient = computed(() => {
      return store.account?.authorities?.includes('ROLE_CLIENT') || false;
    });

    // Vérifier si l'utilisateur est un gérant (seuls les gérants peuvent supprimer)
    const isGerant = computed(() => {
      return store.account?.authorities?.includes('ROLE_GERANT') || false;
    });

    // Vérifier si l'utilisateur est un agent (peut demander la suppression)
    const isAgent = computed(() => {
      return store.account?.authorities?.includes('ROLE_AGENT') || false;
    });

    const currentSearch = ref('');
    const itemsPerPage = ref(10);
    const queryCount = ref(null);
    const page = ref(1);
    const propOrder = ref('codeTontine');
    const reverse = ref(false);
    const totalItems = ref(0);

    const tontines = ref<ITontine[]>([]);
    const isFetching = ref(false);
    const removeId = ref(null);
    const removeEntity = ref<any>(null);

    // Pour la demande de suppression
    const deleteRequestId = ref(null);
    const deleteRequestModal = ref<any>(null);
    const deleteRequestMotif = ref('');

    const retrieveTontines = async () => {
      isFetching.value = true;
      try {
        const paginationQuery = {
          page: page.value - 1,
          size: itemsPerPage.value,
          sort: sort(),
        };
        const res = currentSearch.value
          ? await tontineService().search(currentSearch.value, paginationQuery)
          : await tontineService().retrieve(paginationQuery);
        totalItems.value = Number(res.headers['x-total-count']);
        queryCount.value = totalItems.value;
        tontines.value = res.data;
      } catch (err) {
        alertService.showHttpError(err.response);
      } finally {
        isFetching.value = false;
      }
    };

    const handleSyncList = () => {
      retrieveTontines();
    };

    onMounted(async () => {
      await retrieveTontines();
    });

    const sort = (): Array<any> => {
      const result = [`${propOrder.value},${reverse.value ? 'desc' : 'asc'}`];
      if (propOrder.value !== 'id') {
        result.push('id');
      }
      return result;
    };

    const search = query => {
      if (!query) {
        return clear();
      }
      currentSearch.value = query;
      page.value = 1;
      retrieveTontines();
    };

    const clear = () => {
      currentSearch.value = '';
      page.value = 1;
      retrieveTontines();
    };

    const prepareRemove = (instance: ITontine) => {
      removeId.value = instance.id;
      removeEntity.value.show();
    };

    const closeDialog = () => {
      removeEntity.value.hide();
    };

    const removeTontine = async () => {
      try {
        await tontineService().delete(removeId.value);
        const message = t$('miabefinanceApp.tontine.deleted', { param: removeId.value }).toString();
        alertService.showInfo(message, { variant: 'success' });
        removeId.value = null;
        retrieveTontines();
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

    const formatCurrency = value => {
      return new Intl.NumberFormat('fr-FR', {
        style: 'currency',
        currency: 'XOF',
        maximumFractionDigits: 0,
      })
        .format(value)
        .replace('XOF', '');
    };

    const formatDate = dateString => {
      return new Date(dateString).toLocaleDateString('fr-FR');
    };

    const prepareDeleteRequest = (instance: ITontine) => {
      deleteRequestId.value = instance.id;
      deleteRequestMotif.value = '';
      deleteRequestModal.value.show();
    };

    const sendDeleteRequest = async () => {
      if (!deleteRequestMotif.value || deleteRequestMotif.value.trim() === '') {
        alertService.showError('Veuillez saisir un motif pour la demande de suppression.');
        return;
      }

      try {
        await tontineService().requestDeletion(deleteRequestId.value, deleteRequestMotif.value);
        alertService.showSuccess('Demande de suppression envoyée au gérant.');
        deleteRequestId.value = null;
        deleteRequestMotif.value = '';
        await retrieveTontines();
        closeDeleteRequestDialog();
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    const closeDeleteRequestDialog = () => {
      deleteRequestModal.value.hide();
    };

    watch([propOrder, reverse], async () => {
      if (page.value === 1) {
        await retrieveTontines();
      } else {
        page.value = 1;
      }
    });

    watch(page, async () => {
      await retrieveTontines();
    });

    return {
      tontines,
      handleSyncList,
      isFetching,
      retrieveTontines,
      clear,
      currentSearch,
      removeId,
      removeEntity,
      prepareRemove,
      closeDialog,
      removeTontine,
      itemsPerPage,
      queryCount,
      page,
      propOrder,
      reverse,
      totalItems,
      changeOrder,
      formatCurrency,
      formatDate,
      isClient,
      isGerant,
      isAgent,
      deleteRequestId,
      deleteRequestModal,
      deleteRequestMotif,
      prepareDeleteRequest,
      sendDeleteRequest,
      closeDeleteRequestDialog,
      search,
      t$,
    };
  },
});
</script>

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

.btn-refresh,
.btn-create {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
  cursor: pointer;
}

.btn-refresh {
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

.btn-create {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border: none;
  color: white;
  box-shadow: 0 4px 15px rgba(253, 152, 34, 0.3);
}

.btn-create:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(253, 152, 34, 0.4);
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

/* Section Recherche */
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

.search-input-wrapper {
  flex: 1;
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 16px;
  color: #64748b;
  z-index: 2;
}

.search-input {
  width: 100%;
  padding: 14px 16px 14px 48px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s ease;
  background: white;
}

.search-input:focus {
  outline: none;
  border-color: #1a4d6d;
  box-shadow: 0 0 0 3px rgba(26, 77, 109, 0.1);
}

.btn-clear {
  position: absolute;
  right: 12px;
  background: none;
  border: none;
  color: #64748b;
  cursor: pointer;
  padding: 4px;
  border-radius: 6px;
}

.btn-clear:hover {
  background: #f1f5f9;
  color: #334155;
}

.btn-search {
  padding: 14px 24px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-search:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(253, 152, 34, 0.3);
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

.btn-create-large {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 16px 32px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-weight: 600;
  font-size: 1.1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-create-large:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(253, 152, 34, 0.4);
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
  background: rgba(6, 3, 0, 0.1);
}

.active-sort {
  background: rgba(11, 7, 2, 0.15);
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

.code-cell {
  font-weight: 600;
}

.code-badge {
  display: inline-block;
  padding: 6px 12px;
  background: rgba(253, 152, 34, 0.1);
  color: #13100c;
  border-radius: 8px;
  font-weight: 700;
  font-size: 0.9rem;
}

.tontine-name {
  font-weight: 600;
  color: #0e2f45;
}

.amount-cell {
  font-weight: 600;
  color: #1a4d6d;
}

.badge {
  padding: 6px 12px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.85rem;
}

.badge-frequence {
  background: rgba(26, 77, 109, 0.1);
  color: #1a4d6d;
}

.badge-statut {
  font-weight: 700;
}

.badge-active {
  background: rgba(34, 197, 94, 0.1);
  color: #16a34a;
}

.badge-suspendue {
  background: rgba(253, 152, 34, 0.1);
  color: #fd9822;
}

.badge-terminee {
  background: rgba(220, 38, 38, 0.1);
  color: #dc2626;
}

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

.btn-request {
  background: #f59e0b;
}

.btn-pending {
  background: #6b7280;
  opacity: 0.6;
}

.btn-delete {
  background: #dc2626;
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

.modal-title .title-icon-warning {
  color: #fd9822;
  font-size: 1.5rem;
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

.modal-request-content p {
  color: #334155;
  font-weight: 500;
}

.form-control-custom {
  width: 100%;
  padding: 12px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 1rem;
  transition: all 0.3s ease;
  resize: vertical;
}

.form-control-custom:focus {
  outline: none;
  border-color: #fd9822;
  box-shadow: 0 0 0 3px rgba(253, 152, 34, 0.1);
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
.btn-confirm-request {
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

.btn-confirm-request {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
  border: none;
}

.btn-confirm-request:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(253, 152, 34, 0.3);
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
