<template>
  <div>
    <h2 id="page-heading" data-cy="TontineHeading">
      <span v-text="t$('miabefinanceApp.tontine.home.title')" id="tontine-heading"></span>
      <div class="d-flex justify-content-end">
        <button class="btn btn-info mr-2" @click="handleSyncList" :disabled="isFetching">
          <font-awesome-icon icon="sync" :spin="isFetching"></font-awesome-icon>
          <span v-text="t$('miabefinanceApp.tontine.home.refreshListLabel')"></span>
        </button>
        <router-link :to="{ name: 'TontineCreate' }" custom v-slot="{ navigate }">
          <button
            @click="navigate"
            id="jh-create-entity"
            data-cy="entityCreateButton"
            class="btn btn-primary jh-create-entity create-tontine"
          >
            <font-awesome-icon icon="plus"></font-awesome-icon>
            <span v-text="t$('miabefinanceApp.tontine.home.createLabel')"></span>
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
              :placeholder="t$('miabefinanceApp.tontine.home.search')"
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
    <div class="alert alert-warning" v-if="!isFetching && tontines && tontines.length === 0">
      <span v-text="t$('miabefinanceApp.tontine.home.notFound')"></span>
    </div>
    <div class="table-responsive" v-if="tontines && tontines.length > 0">
      <table class="table table-striped" aria-describedby="tontines">
        <thead>
          <tr>
            <th scope="row" @click="changeOrder('id')">
              <span v-text="t$('global.field.id')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'id'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('codeTontine')">
              <span v-text="t$('miabefinanceApp.tontine.codeTontine')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'codeTontine'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('nom')">
              <span v-text="t$('miabefinanceApp.tontine.nom')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'nom'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('description')">
              <span v-text="t$('miabefinanceApp.tontine.description')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'description'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('montantCotisation')">
              <span v-text="t$('miabefinanceApp.tontine.montantCotisation')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'montantCotisation'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('frequence')">
              <span v-text="t$('miabefinanceApp.tontine.frequence')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'frequence'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('dateDebut')">
              <span v-text="t$('miabefinanceApp.tontine.dateDebut')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'dateDebut'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('dateFin')">
              <span v-text="t$('miabefinanceApp.tontine.dateFin')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'dateFin'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('statut')">
              <span v-text="t$('miabefinanceApp.tontine.statut')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'statut'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('agence.codeAgence')">
              <span v-text="t$('miabefinanceApp.tontine.agence')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'agence.codeAgence'"></jhi-sort-indicator>
            </th>
            <th scope="row"></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="tontine in tontines" :key="tontine.id" data-cy="entityTable">
            <td>
              <router-link :to="{ name: 'TontineView', params: { tontineId: tontine.id } }">{{ tontine.id }}</router-link>
            </td>
            <td>{{ tontine.codeTontine }}</td>
            <td>{{ tontine.nom }}</td>
            <td>{{ tontine.description }}</td>
            <td>{{ tontine.montantCotisation }}</td>
            <td v-text="t$('miabefinanceApp.Frequence.' + tontine.frequence)"></td>
            <td>{{ tontine.dateDebut }}</td>
            <td>{{ tontine.dateFin }}</td>
            <td v-text="t$('miabefinanceApp.StatutTontine.' + tontine.statut)"></td>
            <td>
              <div v-if="tontine.agence">
                <router-link :to="{ name: 'AgenceView', params: { agenceId: tontine.agence.id } }">{{
                  tontine.agence.codeAgence
                }}</router-link>
              </div>
            </td>
            <td class="text-right">
              <div class="btn-group">
                <router-link :to="{ name: 'TontineView', params: { tontineId: tontine.id } }" custom v-slot="{ navigate }">
                  <button @click="navigate" class="btn btn-info btn-sm details" data-cy="entityDetailsButton">
                    <font-awesome-icon icon="eye"></font-awesome-icon>
                    <span class="d-none d-md-inline" v-text="t$('entity.action.view')"></span>
                  </button>
                </router-link>
                <router-link :to="{ name: 'TontineEdit', params: { tontineId: tontine.id } }" custom v-slot="{ navigate }">
                  <button @click="navigate" class="btn btn-primary btn-sm edit" data-cy="entityEditButton">
                    <font-awesome-icon icon="pencil-alt"></font-awesome-icon>
                    <span class="d-none d-md-inline" v-text="t$('entity.action.edit')"></span>
                  </button>
                </router-link>
                <b-button
                  @click="prepareRemove(tontine)"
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
        <span id="miabefinanceApp.tontine.delete.question" data-cy="tontineDeleteDialogHeading" v-text="t$('entity.delete.title')"></span>
      </template>
      <div class="modal-body">
        <p id="jhi-delete-tontine-heading" v-text="t$('miabefinanceApp.tontine.delete.question', { id: removeId })"></p>
      </div>
      <template #modal-footer>
        <div>
          <button type="button" class="btn btn-secondary" v-text="t$('entity.action.cancel')" @click="closeDialog()"></button>
          <button
            type="button"
            class="btn btn-primary"
            id="jhi-confirm-delete-tontine"
            data-cy="entityConfirmDeleteButton"
            v-text="t$('entity.action.delete')"
            @click="removeTontine()"
          ></button>
        </div>
      </template>
    </b-modal>
    <div v-show="tontines && tontines.length > 0">
      <div class="row justify-content-center">
        <jhi-item-count :page="page" :total="queryCount" :itemsPerPage="itemsPerPage"></jhi-item-count>
      </div>
      <div class="row justify-content-center">
        <b-pagination size="md" :total-rows="totalItems" v-model="page" :per-page="itemsPerPage"></b-pagination>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./tontine.component.ts"></script>
