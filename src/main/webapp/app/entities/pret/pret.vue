<template>
  <div>
    <h2 id="page-heading" data-cy="PretHeading">
      <span v-text="t$('miabefinanceApp.pret.home.title')" id="pret-heading"></span>
      <div class="d-flex justify-content-end">
        <button class="btn btn-info mr-2" @click="handleSyncList" :disabled="isFetching">
          <font-awesome-icon icon="sync" :spin="isFetching"></font-awesome-icon>
          <span v-text="t$('miabefinanceApp.pret.home.refreshListLabel')"></span>
        </button>
        <router-link :to="{ name: 'PretCreate' }" custom v-slot="{ navigate }">
          <button @click="navigate" id="jh-create-entity" data-cy="entityCreateButton" class="btn btn-primary jh-create-entity create-pret">
            <font-awesome-icon icon="plus"></font-awesome-icon>
            <span v-text="t$('miabefinanceApp.pret.home.createLabel')"></span>
          </button>
        </router-link>
      </div>
    </h2>
    <div class="row">
      <div class="col-sm-12">
        <form name="searchForm" class="form-inline" @submit.prevent="search(currentSearch)">
          <div class="input-group w-100 mt-3">
            <input
              type="text"
              class="form-control"
              name="currentSearch"
              id="currentSearch"
              :placeholder="t$('miabefinanceApp.pret.home.search')"
              v-model="currentSearch"
            />
            <button type="button" id="launch-search" class="btn btn-primary" @click="search(currentSearch)">
              <font-awesome-icon icon="search"></font-awesome-icon>
            </button>
            <button type="button" id="clear-search" class="btn btn-secondary" @click="clear()" v-if="currentSearch">
              <font-awesome-icon icon="trash"></font-awesome-icon>
            </button>
          </div>
        </form>
      </div>
    </div>
    <br />
    <div class="alert alert-warning" v-if="!isFetching && prets && prets.length === 0">
      <span v-text="t$('miabefinanceApp.pret.home.notFound')"></span>
    </div>
    <div class="table-responsive" v-if="prets && prets.length > 0">
      <table class="table table-striped" aria-describedby="prets">
        <thead>
          <tr>
            <th scope="row" @click="changeOrder('id')">
              <span v-text="t$('global.field.id')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'id'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('montant')">
              <span v-text="t$('miabefinanceApp.pret.montant')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'montant'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('datedemande')">
              <span v-text="t$('miabefinanceApp.pret.datedemande')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'datedemande'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('dateApproval')">
              <span v-text="t$('miabefinanceApp.pret.dateApproval')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'dateApproval'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('tauxInteret')">
              <span v-text="t$('miabefinanceApp.pret.tauxInteret')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'tauxInteret'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('duree')">
              <span v-text="t$('miabefinanceApp.pret.duree')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'duree'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('raison')">
              <span v-text="t$('miabefinanceApp.pret.raison')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'raison'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('garanties')">
              <span v-text="t$('miabefinanceApp.pret.garanties')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'garanties'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('statut')">
              <span v-text="t$('miabefinanceApp.pret.statut')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'statut'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('reference')">
              <span v-text="t$('miabefinanceApp.pret.reference')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'reference'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('client.nom')">
              <span v-text="t$('miabefinanceApp.pret.client')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'client.nom'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('agent.nom')">
              <span v-text="t$('miabefinanceApp.pret.agent')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'agent.nom'"></jhi-sort-indicator>
            </th>
            <th scope="row"></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="pret in prets" :key="pret.id" data-cy="entityTable">
            <td>
              <router-link :to="{ name: 'PretView', params: { pretId: pret.id } }">{{ pret.id }}</router-link>
            </td>
            <td>{{ pret.montant }}</td>
            <td>{{ pret.datedemande }}</td>
            <td>{{ pret.dateApproval }}</td>
            <td>{{ pret.tauxInteret }}</td>
            <td>{{ pret.duree }}</td>
            <td>{{ pret.raison }}</td>
            <td>{{ pret.garanties }}</td>
            <td v-text="t$('miabefinanceApp.StatutPret.' + pret.statut)"></td>
            <td>{{ pret.reference }}</td>
            <td>
              <div v-if="pret.client">
                <router-link :to="{ name: 'ClientView', params: { clientId: pret.client.id } }">{{ pret.client.nom }}</router-link>
              </div>
            </td>
            <td>
              <div v-if="pret.agent">
                <router-link :to="{ name: 'AgentView', params: { agentId: pret.agent.id } }">{{ pret.agent.nom }}</router-link>
              </div>
            </td>
            <td class="text-right">
              <div class="btn-group">
                <router-link :to="{ name: 'PretView', params: { pretId: pret.id } }" custom v-slot="{ navigate }">
                  <button @click="navigate" class="btn btn-info btn-sm details" data-cy="entityDetailsButton">
                    <font-awesome-icon icon="eye"></font-awesome-icon>
                    <span class="d-none d-md-inline" v-text="t$('entity.action.view')"></span>
                  </button>
                </router-link>
                <router-link :to="{ name: 'PretEdit', params: { pretId: pret.id } }" custom v-slot="{ navigate }">
                  <button @click="navigate" class="btn btn-primary btn-sm edit" data-cy="entityEditButton">
                    <font-awesome-icon icon="pencil-alt"></font-awesome-icon>
                    <span class="d-none d-md-inline" v-text="t$('entity.action.edit')"></span>
                  </button>
                </router-link>
                <b-button
                  @click="prepareRemove(pret)"
                  variant="danger"
                  class="btn btn-sm"
                  data-cy="entityDeleteButton"
                  v-b-modal.removeEntity
                >
                  <font-awesome-icon icon="times"></font-awesome-icon>
                  <span class="d-none d-md-inline" v-text="t$('entity.action.delete')"></span>
                </b-button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <b-modal ref="removeEntity" id="removeEntity">
      <template #modal-title>
        <span id="miabefinanceApp.pret.delete.question" data-cy="pretDeleteDialogHeading" v-text="t$('entity.delete.title')"></span>
      </template>
      <div class="modal-body">
        <p id="jhi-delete-pret-heading" v-text="t$('miabefinanceApp.pret.delete.question', { id: removeId })"></p>
      </div>
      <template #modal-footer>
        <div>
          <button type="button" class="btn btn-secondary" v-text="t$('entity.action.cancel')" @click="closeDialog()"></button>
          <button
            type="button"
            class="btn btn-primary"
            id="jhi-confirm-delete-pret"
            data-cy="entityConfirmDeleteButton"
            v-text="t$('entity.action.delete')"
            @click="removePret()"
          ></button>
        </div>
      </template>
    </b-modal>
    <div v-show="prets && prets.length > 0">
      <div class="row justify-content-center">
        <jhi-item-count :page="page" :total="queryCount" :itemsPerPage="itemsPerPage"></jhi-item-count>
      </div>
      <div class="row justify-content-center">
        <b-pagination size="md" :total-rows="totalItems" v-model="page" :per-page="itemsPerPage"></b-pagination>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./pret.component.ts"></script>
