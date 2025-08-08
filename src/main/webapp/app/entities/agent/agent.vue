<template>
  <div class="page-container">
    <SidebarGerant />
    <div class="content-container">
      <div class="card main-card">
        <div class="card-header bg-primary text-white">
          <div class="d-flex justify-content-between align-items-center">
            <h2 class="mb-0">
              <font-awesome-icon icon="user-tie" class="mr-2"></font-awesome-icon>
              <span v-text="t$('miabefinanceApp.agent.home.title')"></span>
            </h2>
            <div>
              <button
                class="btn btn-light btn-sm mr-2"
                @click="handleSyncList"
                :disabled="isFetching"
                v-tooltip="t$('miabefinanceApp.agent.home.refreshListLabel')"
              >
                <font-awesome-icon icon="sync" :spin="isFetching"></font-awesome-icon>
              </button>
              <router-link :to="{ name: 'AgentCreate' }" custom v-slot="{ navigate }">
                <button @click="navigate" class="btn btn-success btn-sm" v-tooltip="t$('miabefinanceApp.agent.home.createLabel')">
                  <font-awesome-icon icon="plus"></font-awesome-icon>
                  <span class="d-none d-md-inline ml-1" v-text="t$('miabefinanceApp.agent.home.createLabel')"></span>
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
                :placeholder="t$('miabefinanceApp.agent.home.search')"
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

          <div class="alert alert-info" v-if="!isFetching && agents && agents.length === 0">
            <font-awesome-icon icon="info-circle" class="mr-2"></font-awesome-icon>
            <span v-text="t$('miabefinanceApp.agent.home.notFound')"></span>
          </div>

          <div class="table-responsive" v-if="agents && agents.length > 0">
            <table class="table table-hover table-striped">
              <thead class="thead-light">
                <tr>
                  <th scope="col" @click="changeOrder('id')" class="sortable-header" :class="{ 'active-sort': propOrder === 'id' }">
                    <span v-text="t$('global.field.id')"></span>
                    <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'id'"></jhi-sort-indicator>
                  </th>
                  <th scope="col" @click="changeOrder('nom')" class="sortable-header" :class="{ 'active-sort': propOrder === 'nom' }">
                    <span v-text="t$('miabefinanceApp.agent.nom')"></span>
                    <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'nom'"></jhi-sort-indicator>
                  </th>
                  <th
                    scope="col"
                    @click="changeOrder('prenoms')"
                    class="sortable-header"
                    :class="{ 'active-sort': propOrder === 'prenoms' }"
                  >
                    <span v-text="t$('miabefinanceApp.agent.prenoms')"></span>
                    <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'prenoms'"></jhi-sort-indicator>
                  </th>
                  <th scope="col" v-text="t$('miabefinanceApp.agent.telephone')"></th>
                  <th scope="col" v-text="t$('miabefinanceApp.agent.email')"></th>
                  <th scope="col" v-text="t$('miabefinanceApp.agent.situationMatrimoniale')"></th>
                  <th scope="col" class="text-center">Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="agent in agents" :key="agent.id" class="table-row-hover">
                  <td class="font-weight-bold">{{ agent.id }}</td>
                  <td>{{ agent.nom }}</td>
                  <td>{{ agent.prenoms }}</td>
                  <td>
                    <a :href="'tel:' + agent.telephone" class="text-primary">
                      {{ agent.telephone }}
                    </a>
                  </td>
                  <td>
                    <a :href="'mailto:' + agent.email" class="text-primary">
                      {{ agent.email }}
                    </a>
                  </td>
                  <td>
                    <span
                      class="badge"
                      :class="{
                        'badge-primary': agent.situationMatrimoniale === 'CELIBATAIRE',
                        'badge-success': agent.situationMatrimoniale === 'MARIE',
                        'badge-warning': agent.situationMatrimoniale === 'DIVORCE',
                        'badge-danger': agent.situationMatrimoniale === 'VEUF',
                      }"
                    >
                      {{ t$('miabefinanceApp.SituationMatrimoniale.' + agent.situationMatrimoniale) }}
                    </span>
                  </td>
                  <td class="text-center">
                    <div class="btn-group btn-group-sm" role="group">
                      <router-link :to="{ name: 'AgentView', params: { agentId: agent.id } }" custom v-slot="{ navigate }">
                        <button @click="navigate" class="btn btn-info" v-tooltip="t$('entity.action.view')">
                          <font-awesome-icon icon="eye"></font-awesome-icon>
                        </button>
                      </router-link>
                      <router-link :to="{ name: 'AgentEdit', params: { agentId: agent.id } }" custom v-slot="{ navigate }">
                        <button @click="navigate" class="btn btn-primary" v-tooltip="t$('entity.action.edit')">
                          <font-awesome-icon icon="pencil-alt"></font-awesome-icon>
                        </button>
                      </router-link>
                      <button @click="prepareRemove(agent)" class="btn btn-danger" v-tooltip="t$('entity.action.delete')">
                        <font-awesome-icon icon="trash"></font-awesome-icon>
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="row mt-4" v-show="agents && agents.length > 0">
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
            <span v-text="t$('miabefinanceApp.agent.delete.question', { id: removeId })"></span>
          </div>
        </template>
        <template #modal-footer>
          <div>
            <button type="button" class="btn btn-outline-secondary" @click="closeDialog()" v-text="t$('entity.action.cancel')"></button>
            <button type="button" class="btn btn-danger ml-2" @click="removeAgent()" v-text="t$('entity.action.delete')"></button>
          </div>
        </template>
      </b-modal>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, inject, ref, onMounted, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import AgentService from './agent.service';
import { type IAgent } from '@/shared/model/agent.model';
import { useAlertService } from '@/shared/alert/alert.service';
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';

export default defineComponent({
  components: {
    SidebarGerant,
  },
  setup() {
    const { t: t$ } = useI18n();
    const agentService = inject('agentService', () => new AgentService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const currentSearch = ref('');
    const itemsPerPage = ref(10);
    const queryCount = ref(null);
    const page = ref(1);
    const propOrder = ref('id');
    const reverse = ref(false);
    const totalItems = ref(0);

    const agents = ref<IAgent[]>([]);
    const isFetching = ref(false);
    const removeId = ref(null);
    const removeEntity = ref<any>(null);

    const retrieveAgents = async () => {
      isFetching.value = true;
      try {
        const paginationQuery = {
          page: page.value - 1,
          size: itemsPerPage.value,
          sort: sort(),
        };
        const res = currentSearch.value
          ? await agentService().search(currentSearch.value, paginationQuery)
          : await agentService().retrieve(paginationQuery);
        totalItems.value = Number(res.headers['x-total-count']);
        queryCount.value = totalItems.value;
        agents.value = res.data;
      } catch (err) {
        alertService.showHttpError(err.response);
      } finally {
        isFetching.value = false;
      }
    };

    const handleSyncList = () => {
      retrieveAgents();
    };

    onMounted(async () => {
      await retrieveAgents();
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
      retrieveAgents();
    };

    const clear = () => {
      currentSearch.value = '';
      page.value = 1;
      retrieveAgents();
    };

    const prepareRemove = (instance: IAgent) => {
      removeId.value = instance.id;
      removeEntity.value.show();
    };

    const closeDialog = () => {
      removeEntity.value.hide();
    };

    const removeAgent = async () => {
      try {
        await agentService().delete(removeId.value);
        const message = t$('miabefinanceApp.agent.deleted', { param: removeId.value }).toString();
        alertService.showInfo(message, { variant: 'success' });
        removeId.value = null;
        retrieveAgents();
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

    watch([propOrder, reverse], async () => {
      if (page.value === 1) {
        await retrieveAgents();
      } else {
        page.value = 1;
      }
    });

    watch(page, async () => {
      await retrieveAgents();
    });

    return {
      agents,
      handleSyncList,
      isFetching,
      retrieveAgents,
      clear,
      currentSearch,
      removeId,
      removeEntity,
      prepareRemove,
      closeDialog,
      removeAgent,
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
