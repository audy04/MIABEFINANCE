<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <div v-if="client">
        <h2 class="jh-entity-heading" data-cy="clientDetailsHeading">
          <span v-text="t$('miabefinanceApp.client.detail.title')"></span> {{ client.id }}
        </h2>
        <dl class="row jh-entity-details">
          <dt>
            <span v-text="t$('miabefinanceApp.client.nom')"></span>
          </dt>
          <dd>
            <span>{{ client.nom }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.client.prenoms')"></span>
          </dt>
          <dd>
            <span>{{ client.prenoms }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.client.telephone')"></span>
          </dt>
          <dd>
            <span>{{ client.telephone }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.client.email')"></span>
          </dt>
          <dd>
            <span>{{ client.email }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.client.solde')"></span>
          </dt>
          <dd>
            <span>{{ client.solde }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.client.adresse')"></span>
          </dt>
          <dd>
            <span>{{ client.adresse }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.client.user')"></span>
          </dt>
          <dd>
            {{ client.user ? client.user.login : '' }}
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.client.tontines')"></span>
          </dt>
          <dd>
            <span v-for="(tontines, i) in client.tontines" :key="tontines.id"
              >{{ i > 0 ? ', ' : '' }}
              <router-link :to="{ name: 'TontineView', params: { tontineId: tontines.id } }">{{ tontines.nom }}</router-link>
            </span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.client.agent')"></span>
          </dt>
          <dd>
            <div v-if="client.agent">
              <router-link :to="{ name: 'AgentView', params: { agentId: client.agent.id } }">{{ client.agent.nom }}</router-link>
            </div>
          </dd>
        </dl>
        <button type="submit" @click.prevent="previousState()" class="btn btn-info" data-cy="entityDetailsBackButton">
          <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.back')"></span>
        </button>
        <router-link v-if="client.id" :to="{ name: 'ClientEdit', params: { clientId: client.id } }" custom v-slot="{ navigate }">
          <button @click="navigate" class="btn btn-primary">
            <font-awesome-icon icon="pencil-alt"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.edit')"></span>
          </button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./client-details.component.ts"></script>
