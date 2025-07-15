<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <div v-if="pret">
        <h2 class="jh-entity-heading" data-cy="pretDetailsHeading">
          <span v-text="t$('miabefinanceApp.pret.detail.title')"></span> {{ pret.id }}
        </h2>
        <dl class="row jh-entity-details">
          <dt>
            <span v-text="t$('miabefinanceApp.pret.montant')"></span>
          </dt>
          <dd>
            <span>{{ pret.montant }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.pret.datedemande')"></span>
          </dt>
          <dd>
            <span>{{ pret.datedemande }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.pret.dateApproval')"></span>
          </dt>
          <dd>
            <span>{{ pret.dateApproval }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.pret.tauxInteret')"></span>
          </dt>
          <dd>
            <span>{{ pret.tauxInteret }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.pret.duree')"></span>
          </dt>
          <dd>
            <span>{{ pret.duree }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.pret.raison')"></span>
          </dt>
          <dd>
            <span>{{ pret.raison }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.pret.garanties')"></span>
          </dt>
          <dd>
            <span>{{ pret.garanties }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.pret.statut')"></span>
          </dt>
          <dd>
            <span v-text="t$('miabefinanceApp.StatutPret.' + pret.statut)"></span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.pret.reference')"></span>
          </dt>
          <dd>
            <span>{{ pret.reference }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.pret.client')"></span>
          </dt>
          <dd>
            <div v-if="pret.client">
              <router-link :to="{ name: 'ClientView', params: { clientId: pret.client.id } }">{{ pret.client.nom }}</router-link>
            </div>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.pret.agent')"></span>
          </dt>
          <dd>
            <div v-if="pret.agent">
              <router-link :to="{ name: 'AgentView', params: { agentId: pret.agent.id } }">{{ pret.agent.nom }}</router-link>
            </div>
          </dd>
        </dl>
        <button type="submit" @click.prevent="previousState()" class="btn btn-info" data-cy="entityDetailsBackButton">
          <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.back')"></span>
        </button>
        <router-link v-if="pret.id" :to="{ name: 'PretEdit', params: { pretId: pret.id } }" custom v-slot="{ navigate }">
          <button @click="navigate" class="btn btn-primary">
            <font-awesome-icon icon="pencil-alt"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.edit')"></span>
          </button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./pret-details.component.ts"></script>
