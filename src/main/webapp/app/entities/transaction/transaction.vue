<template>
  <div>
    <h2 id="page-heading" data-cy="TransactionHeading">
      <span v-text="t$('miabefinanceApp.transaction.home.title')" id="transaction-heading"></span>
      <div class="d-flex justify-content-end">
        <button class="btn btn-info mr-2" @click="handleSyncList" :disabled="isFetching">
          <font-awesome-icon icon="sync" :spin="isFetching"></font-awesome-icon>
          <span v-text="t$('miabefinanceApp.transaction.home.refreshListLabel')"></span>
        </button>
        <router-link :to="{ name: 'TransactionCreate' }" custom v-slot="{ navigate }">
          <button
            @click="navigate"
            id="jh-create-entity"
            data-cy="entityCreateButton"
            class="btn btn-primary jh-create-entity create-transaction"
          >
            <font-awesome-icon icon="plus"></font-awesome-icon>
            <span v-text="t$('miabefinanceApp.transaction.home.createLabel')"></span>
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
              :placeholder="t$('miabefinanceApp.transaction.home.search')"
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
    <div class="alert alert-warning" v-if="!isFetching && transactions && transactions.length === 0">
      <span v-text="t$('miabefinanceApp.transaction.home.notFound')"></span>
    </div>
    <div class="table-responsive" v-if="transactions && transactions.length > 0">
      <table class="table table-striped" aria-describedby="transactions">
        <thead>
          <tr>
            <th scope="row" @click="changeOrder('id')">
              <span v-text="t$('global.field.id')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'id'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('montant')">
              <span v-text="t$('miabefinanceApp.transaction.montant')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'montant'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('dateTransaction')">
              <span v-text="t$('miabefinanceApp.transaction.dateTransaction')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'dateTransaction'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('typeTransaction')">
              <span v-text="t$('miabefinanceApp.transaction.typeTransaction')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'typeTransaction'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('statut')">
              <span v-text="t$('miabefinanceApp.transaction.statut')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'statut'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('frais')">
              <span v-text="t$('miabefinanceApp.transaction.frais')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'frais'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('reference')">
              <span v-text="t$('miabefinanceApp.transaction.reference')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'reference'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('modePaiement')">
              <span v-text="t$('miabefinanceApp.transaction.modePaiement')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'modePaiement'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('client.nom')">
              <span v-text="t$('miabefinanceApp.transaction.client')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'client.nom'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('tontine.nom')">
              <span v-text="t$('miabefinanceApp.transaction.tontine')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'tontine.nom'"></jhi-sort-indicator>
            </th>
            <th scope="row" @click="changeOrder('pret.montant')">
              <span v-text="t$('miabefinanceApp.transaction.pret')"></span>
              <jhi-sort-indicator :current-order="propOrder" :reverse="reverse" :field-name="'pret.montant'"></jhi-sort-indicator>
            </th>
            <th scope="row"></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="transaction in transactions" :key="transaction.id" data-cy="entityTable">
            <td>
              <router-link :to="{ name: 'TransactionView', params: { transactionId: transaction.id } }">{{ transaction.id }}</router-link>
            </td>
            <td>{{ transaction.montant }}</td>
            <td>{{ transaction.dateTransaction }}</td>
            <td v-text="t$('miabefinanceApp.TransactionType.' + transaction.typeTransaction)"></td>
            <td v-text="t$('miabefinanceApp.StatutTransaction.' + transaction.statut)"></td>
            <td>{{ transaction.frais }}</td>
            <td>{{ transaction.reference }}</td>
            <td v-text="t$('miabefinanceApp.ModePaiement.' + transaction.modePaiement)"></td>
            <td>
              <div v-if="transaction.client">
                <router-link :to="{ name: 'ClientView', params: { clientId: transaction.client.id } }">{{
                  transaction.client.nom
                }}</router-link>
              </div>
            </td>
            <td>
              <div v-if="transaction.tontine">
                <router-link :to="{ name: 'TontineView', params: { tontineId: transaction.tontine.id } }">{{
                  transaction.tontine.nom
                }}</router-link>
              </div>
            </td>
            <td>
              <div v-if="transaction.pret">
                <router-link :to="{ name: 'PretView', params: { pretId: transaction.pret.id } }">{{
                  transaction.pret.montant
                }}</router-link>
              </div>
            </td>
            <td class="text-right">
              <div class="btn-group">
                <router-link :to="{ name: 'TransactionView', params: { transactionId: transaction.id } }" custom v-slot="{ navigate }">
                  <button @click="navigate" class="btn btn-info btn-sm details" data-cy="entityDetailsButton">
                    <font-awesome-icon icon="eye"></font-awesome-icon>
                    <span class="d-none d-md-inline" v-text="t$('entity.action.view')"></span>
                  </button>
                </router-link>
                <router-link :to="{ name: 'TransactionEdit', params: { transactionId: transaction.id } }" custom v-slot="{ navigate }">
                  <button @click="navigate" class="btn btn-primary btn-sm edit" data-cy="entityEditButton">
                    <font-awesome-icon icon="pencil-alt"></font-awesome-icon>
                    <span class="d-none d-md-inline" v-text="t$('entity.action.edit')"></span>
                  </button>
                </router-link>
                <b-button
                  @click="prepareRemove(transaction)"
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
        <span
          id="miabefinanceApp.transaction.delete.question"
          data-cy="transactionDeleteDialogHeading"
          v-text="t$('entity.delete.title')"
        ></span>
      </template>
      <div class="modal-body">
        <p id="jhi-delete-transaction-heading" v-text="t$('miabefinanceApp.transaction.delete.question', { id: removeId })"></p>
      </div>
      <template #modal-footer>
        <div>
          <button type="button" class="btn btn-secondary" v-text="t$('entity.action.cancel')" @click="closeDialog()"></button>
          <button
            type="button"
            class="btn btn-primary"
            id="jhi-confirm-delete-transaction"
            data-cy="entityConfirmDeleteButton"
            v-text="t$('entity.action.delete')"
            @click="removeTransaction()"
          ></button>
        </div>
      </template>
    </b-modal>
    <div v-show="transactions && transactions.length > 0">
      <div class="row justify-content-center">
        <jhi-item-count :page="page" :total="queryCount" :itemsPerPage="itemsPerPage"></jhi-item-count>
      </div>
      <div class="row justify-content-center">
        <b-pagination size="md" :total-rows="totalItems" v-model="page" :per-page="itemsPerPage"></b-pagination>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./transaction.component.ts"></script>
