<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <div v-if="agent">
        <h2 class="jh-entity-heading" data-cy="agentDetailsHeading">
          <span v-text="t$('miabefinanceApp.agent.detail.title')"></span> {{ agent.id }}
        </h2>
        <dl class="row jh-entity-details">
          <dt>
            <span v-text="t$('miabefinanceApp.agent.nom')"></span>
          </dt>
          <dd>
            <span>{{ agent.nom }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agent.prenoms')"></span>
          </dt>
          <dd>
            <span>{{ agent.prenoms }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agent.telephone')"></span>
          </dt>
          <dd>
            <span>{{ agent.telephone }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agent.email')"></span>
          </dt>
          <dd>
            <span>{{ agent.email }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agent.adresse')"></span>
          </dt>
          <dd>
            <span>{{ agent.adresse }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agent.situationMatrimoniale')"></span>
          </dt>
          <dd>
            <span v-text="t$('miabefinanceApp.SituationMatrimoniale.' + agent.situationMatrimoniale)"></span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agent.lieuNaissance')"></span>
          </dt>
          <dd>
            <span>{{ agent.lieuNaissance }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agent.dateNaissance')"></span>
          </dt>
          <dd>
            <span>{{ agent.dateNaissance }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agent.user')"></span>
          </dt>
          <dd>
            {{ agent.user ? agent.user.login : '' }}
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agent.agence')"></span>
          </dt>
          <dd>
            <div v-if="agent.agence">
              <router-link :to="{ name: 'AgenceView', params: { agenceId: agent.agence.id } }">{{ agent.agence.nom }}</router-link>
            </div>
          </dd>
        </dl>
        <button type="submit" @click.prevent="previousState()" class="btn btn-info" data-cy="entityDetailsBackButton">
          <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.back')"></span>
        </button>
        <router-link v-if="agent.id" :to="{ name: 'AgentEdit', params: { agentId: agent.id } }" custom v-slot="{ navigate }">
          <button @click="navigate" class="btn btn-primary">
            <font-awesome-icon icon="pencil-alt"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.edit')"></span>
          </button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./agent-details.component.ts"></script>
