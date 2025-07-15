<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <div v-if="transaction">
        <h2 class="jh-entity-heading" data-cy="transactionDetailsHeading">
          <span v-text="t$('miabefinanceApp.transaction.detail.title')"></span> {{ transaction.id }}
        </h2>
        <dl class="row jh-entity-details">
          <dt>
            <span v-text="t$('miabefinanceApp.transaction.montant')"></span>
          </dt>
          <dd>
            <span>{{ transaction.montant }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.transaction.dateTransaction')"></span>
          </dt>
          <dd>
            <span>{{ transaction.dateTransaction }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.transaction.typeTransaction')"></span>
          </dt>
          <dd>
            <span v-text="t$('miabefinanceApp.TransactionType.' + transaction.typeTransaction)"></span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.transaction.statut')"></span>
          </dt>
          <dd>
            <span v-text="t$('miabefinanceApp.StatutTransaction.' + transaction.statut)"></span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.transaction.frais')"></span>
          </dt>
          <dd>
            <span>{{ transaction.frais }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.transaction.reference')"></span>
          </dt>
          <dd>
            <span>{{ transaction.reference }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.transaction.modePaiement')"></span>
          </dt>
          <dd>
            <span v-text="t$('miabefinanceApp.ModePaiement.' + transaction.modePaiement)"></span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.transaction.client')"></span>
          </dt>
          <dd>
            <div v-if="transaction.client">
              <router-link :to="{ name: 'ClientView', params: { clientId: transaction.client.id } }">{{
                transaction.client.nom
              }}</router-link>
            </div>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.transaction.tontine')"></span>
          </dt>
          <dd>
            <div v-if="transaction.tontine">
              <router-link :to="{ name: 'TontineView', params: { tontineId: transaction.tontine.id } }">{{
                transaction.tontine.nom
              }}</router-link>
            </div>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.transaction.pret')"></span>
          </dt>
          <dd>
            <div v-if="transaction.pret">
              <router-link :to="{ name: 'PretView', params: { pretId: transaction.pret.id } }">{{ transaction.pret.montant }}</router-link>
            </div>
          </dd>
        </dl>
        <button type="submit" @click.prevent="previousState()" class="btn btn-info" data-cy="entityDetailsBackButton">
          <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.back')"></span>
        </button>
        <router-link
          v-if="transaction.id"
          :to="{ name: 'TransactionEdit', params: { transactionId: transaction.id } }"
          custom
          v-slot="{ navigate }"
        >
          <button @click="navigate" class="btn btn-primary">
            <font-awesome-icon icon="pencil-alt"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.edit')"></span>
          </button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./transaction-details.component.ts"></script>
