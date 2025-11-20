<template>
  <div class="page-container">
    <SidebarAgent />
    <div class="content-container">
      <div class="card main-card">
        <div class="card-header bg-primary text-white">
          <div class="d-flex justify-content-between align-items-center">
            <div class="d-flex align-items-center">
              <button class="btn btn-light btn-sm mr-3" @click="$router.go(-1)">
                <font-awesome-icon icon="arrow-left" class="mr-1"></font-awesome-icon>
                Retour
              </button>
              <h2 class="mb-0">
                <font-awesome-icon icon="hand-holding-usd" class="mr-2"></font-awesome-icon>
                <span v-text="t$('miabefinanceApp.pret.home.title')"></span>
              </h2>
            </div>
            <div>
              <button
                class="btn btn-light btn-sm mr-2"
                @click="handleSyncList"
                :disabled="isFetching"
                v-tooltip="t$('miabefinanceApp.pret.home.refreshListLabel')"
              >
                <font-awesome-icon icon="sync" :spin="isFetching"></font-awesome-icon>
              </button>
              <router-link :to="{ name: 'PretCreate' }" custom v-slot="{ navigate }">
                <button @click="navigate" class="btn btn-success btn-sm" v-tooltip="t$('miabefinanceApp.pret.home.createLabel')">
                  <font-awesome-icon icon="plus"></font-awesome-icon>
                  <span class="d-none d-md-inline ml-1" v-text="t$('miabefinanceApp.pret.home.createLabel')"></span>
                </button>
              </router-link>
            </div>
          </div>
        </div>

        <div class="card-body">
          <div class="search-bar mb-4">
            <div class="input-group">
              <input
                type="text"
                class="form-control form-control-sm"
                :placeholder="t$('miabefinanceApp.pret.home.search')"
                v-model="currentSearch"
                @keyup.enter="search(currentSearch)"
              />
              <div class="input-group-append">
                <button class="btn btn-outline-primary" @click="search(currentSearch)">
                  <font-awesome-icon icon="search"></font-awesome-icon>
                </button>
                <button class="btn btn-outline-secondary" @click="clear()" v-if="currentSearch" v-tooltip="t$('entity.action.clear')">
                  <font-awesome-icon icon="times"></font-awesome-icon>
                </button>
              </div>
            </div>
          </div>

          <div class="alert alert-info" v-if="!isFetching && prets && prets.length === 0">
            <font-awesome-icon icon="info-circle" class="mr-2"></font-awesome-icon>
            <span v-text="t$('miabefinanceApp.pret.home.notFound')"></span>
          </div>

          <div class="table-responsive" v-if="prets && prets.length > 0">
            <table class="table table-hover table-striped">
              <thead class="thead-light">
                <tr>
                  <th
                    scope="col"
                    @click="changeOrder('reference')"
                    class="sortable-header"
                    :class="{ 'active-sort': propOrder === 'reference' }"
                  >
                    <span v-text="t$('miabefinanceApp.pret.reference')"></span>
                    <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'reference'"></jhi-sort-indicator>
                  </th>
                  <th
                    scope="col"
                    @click="changeOrder('montant')"
                    class="sortable-header"
                    :class="{ 'active-sort': propOrder === 'montant' }"
                  >
                    <span v-text="t$('miabefinanceApp.pret.montant')"></span>
                    <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'montant'"></jhi-sort-indicator>
                  </th>
                  <th scope="col" v-text="t$('miabefinanceApp.pret.client')"></th>
                  <th scope="col" v-text="t$('miabefinanceApp.pret.datedemande')"></th>
                  <th scope="col" v-text="t$('miabefinanceApp.pret.statut')"></th>
                  <th scope="col" v-text="t$('miabefinanceApp.pret.duree')"></th>
                  <th scope="col" v-text="t$('miabefinanceApp.pret.tauxInteret')"></th>
                  <th scope="col" class="text-center">Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="pret in prets" :key="pret.id" class="table-row-hover">
                  <td>{{ pret.reference }}</td>
                  <td>{{ formatCurrency(pret.montant) }}</td>
                  <td>
                    <div v-if="pret.client">
                      <router-link :to="{ name: 'ClientView', params: { clientId: pret.client.id } }">
                        {{ pret.client.nom }} {{ pret.client.prenoms }}
                      </router-link>
                    </div>
                  </td>
                  <td>{{ formatDate(pret.datedemande) }}</td>
                  <td>
                    <span
                      class="badge"
                      :class="{
                        'badge-warning': pret.statut === 'EN_ATTENTE',
                        'badge-success': pret.statut === 'APPROUVE',
                        'badge-danger': pret.statut === 'REJETE',
                        'badge-info': pret.statut === 'EN_COURS',
                        'badge-secondary': pret.statut === 'REMBOURSE',
                      }"
                    >
                      {{ t$('miabefinanceApp.StatutPret.' + pret.statut) }}
                    </span>
                  </td>
                  <td>{{ pret.duree }} mois</td>
                  <td>{{ pret.tauxInteret }}%</td>
                  <td class="text-center">
                    <div class="btn-group btn-group-sm" role="group">
                      <router-link :to="{ name: 'PretView', params: { pretId: pret.id } }" custom v-slot="{ navigate }">
                        <button @click="navigate" class="btn btn-info" v-tooltip="t$('entity.action.view')">
                          <font-awesome-icon icon="eye"></font-awesome-icon>
                        </button>
                      </router-link>
                      <!-- Les agents ne peuvent pas modifier ou supprimer, seulement approuver/rejeter -->
                      <router-link v-if="!isAgent" :to="{ name: 'PretEdit', params: { pretId: pret.id } }" custom v-slot="{ navigate }">
                        <button @click="navigate" class="btn btn-primary" v-tooltip="t$('entity.action.edit')">
                          <font-awesome-icon icon="pencil-alt"></font-awesome-icon>
                        </button>
                      </router-link>
                      <button v-if="!isAgent" @click="prepareRemove(pret)" class="btn btn-danger" v-tooltip="t$('entity.action.delete')">
                        <font-awesome-icon icon="trash"></font-awesome-icon>
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="row mt-4" v-show="prets && prets.length > 0">
            <div class="col-md-6">
              <jhi-item-count :page="page" :total="queryCount" :itemsPerPage="itemsPerPage"></jhi-item-count>
            </div>
            <div class="col-md-6">
              <div class="float-right">
                <b-pagination v-model="page" :total-rows="totalItems" :per-page="itemsPerPage" pills size="sm" class="my-0"></b-pagination>
              </div>
            </div>
          </div>
        </div>
      </div>

      <b-modal
        ref="removeEntity"
        id="removeEntity"
        centered
        title="Confirmation de suppression"
        title-class="h5 text-danger"
        header-bg-variant="light"
        footer-bg-variant="light"
      >
        <template #default>
          <div class="d-flex align-items-center">
            <font-awesome-icon icon="exclamation-triangle" class="mr-3 text-danger" size="2x"></font-awesome-icon>
            <span v-text="t$('miabefinanceApp.pret.delete.question', { id: removeId })"></span>
          </div>
        </template>
        <template #modal-footer>
          <div>
            <button type="button" class="btn btn-outline-secondary" @click="closeDialog()" v-text="t$('entity.action.cancel')"></button>
            <button type="button" class="btn btn-danger ml-2" @click="removePret()" v-text="t$('entity.action.delete')"></button>
          </div>
        </template>
      </b-modal>
    </div>
  </div>
</template>

<script lang="ts">
import { computed, defineComponent, inject, ref, onMounted, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import PretService from './pret.service';
import { type IPret } from '@/shared/model/pret.model';
import { useAlertService } from '@/shared/alert/alert.service';
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';
import { useStore } from '@/store';

export default defineComponent({
  components: {
    SidebarAgent,
  },
  setup() {
    const { t: t$ } = useI18n();
    const pretService = inject('pretService', () => new PretService());
    const alertService = inject('alertService', () => useAlertService(), true);
    const store = useStore();

    // Vérifier si l'utilisateur est un agent (les agents ne peuvent pas modifier/supprimer)
    const isAgent = computed(() => {
      return store.account?.authorities?.includes('ROLE_AGENT') || false;
    });

    const currentSearch = ref('');
    const itemsPerPage = ref(10);
    const queryCount = ref(null);
    const page = ref(1);
    const propOrder = ref('reference');
    const reverse = ref(false);
    const totalItems = ref(0);

    const prets = ref<IPret[]>([]);
    const isFetching = ref(false);
    const removeId = ref(null);
    const removeEntity = ref<any>(null);

    const retrievePrets = async () => {
      isFetching.value = true;
      try {
        const paginationQuery = {
          page: page.value - 1,
          size: itemsPerPage.value,
          sort: sort(),
        };
        const res = currentSearch.value
          ? await pretService().search(currentSearch.value, paginationQuery)
          : await pretService().retrieve(paginationQuery);
        totalItems.value = Number(res.headers['x-total-count']);
        queryCount.value = totalItems.value;
        prets.value = res.data;
      } catch (err) {
        alertService.showHttpError(err.response);
      } finally {
        isFetching.value = false;
      }
    };

    const handleSyncList = () => {
      retrievePrets();
    };

    onMounted(async () => {
      await retrievePrets();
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
      retrievePrets();
    };

    const clear = () => {
      currentSearch.value = '';
      page.value = 1;
      retrievePrets();
    };

    const prepareRemove = (instance: IPret) => {
      removeId.value = instance.id;
      removeEntity.value.show();
    };

    const closeDialog = () => {
      removeEntity.value.hide();
    };

    const removePret = async () => {
      try {
        await pretService().delete(removeId.value);
        const message = t$('miabefinanceApp.pret.deleted', { param: removeId.value }).toString();
        alertService.showInfo(message, { variant: 'success' });
        removeId.value = null;
        retrievePrets();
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

    watch([propOrder, reverse], async () => {
      if (page.value === 1) {
        await retrievePrets();
      } else {
        page.value = 1;
      }
    });

    watch(page, async () => {
      await retrievePrets();
    });

    return {
      prets,
      handleSyncList,
      isFetching,
      retrievePrets,
      clear,
      currentSearch,
      removeId,
      removeEntity,
      prepareRemove,
      closeDialog,
      removePret,
      itemsPerPage,
      queryCount,
      page,
      propOrder,
      reverse,
      totalItems,
      changeOrder,
      formatCurrency,
      formatDate,
      isAgent,
      t$,
    };
  },
});
</script>

<style scoped>
.page-container {
  display: flex;
  min-height: 100vh;
}

.content-container {
  flex: 1;
  padding: 20px;
  background-color: #f8f9fa;
}

.main-card {
  border-radius: 10px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: none;
}

.card-header {
  border-radius: 10px 10px 0 0 !important;
  padding: 15px 20px;
}

.sortable-header {
  cursor: pointer;
  transition: background-color 0.2s;
}

.sortable-header:hover {
  background-color: #f1f1f1;
}

.active-sort {
  background-color: #e9ecef;
}

.table-row-hover:hover {
  background-color: #f8f9fa;
}

.search-bar {
  max-width: 400px;
}

.badge {
  font-size: 0.85em;
  padding: 5px 8px;
}

.btn-group-sm > .btn {
  padding: 0.25rem 0.5rem;
  font-size: 0.765625rem;
}

@media (max-width: 768px) {
  .content-container {
    padding: 15px;
  }

  .btn-group {
    flex-direction: column;
  }

  .btn-group > .btn {
    margin-bottom: 5px;
    width: 100%;
  }
}
</style>
