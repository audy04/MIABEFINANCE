<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <div v-if="tontine">
        <h2 class="jh-entity-heading" data-cy="tontineDetailsHeading">
          <span v-text="t$('miabefinanceApp.tontine.detail.title')"></span> {{ tontine.id }}
        </h2>
        <dl class="row jh-entity-details">
          <dt>
            <span v-text="t$('miabefinanceApp.tontine.codeTontine')"></span>
          </dt>
          <dd>
            <span>{{ tontine.codeTontine }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.tontine.nom')"></span>
          </dt>
          <dd>
            <span>{{ tontine.nom }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.tontine.description')"></span>
          </dt>
          <dd>
            <span>{{ tontine.description }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.tontine.montantCotisation')"></span>
          </dt>
          <dd>
            <span>{{ tontine.montantCotisation }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.tontine.frequence')"></span>
          </dt>
          <dd>
            <span v-text="t$('miabefinanceApp.Frequence.' + tontine.frequence)"></span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.tontine.dateDebut')"></span>
          </dt>
          <dd>
            <span>{{ tontine.dateDebut }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.tontine.dateFin')"></span>
          </dt>
          <dd>
            <span>{{ tontine.dateFin }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.tontine.statut')"></span>
          </dt>
          <dd>
            <span v-text="t$('miabefinanceApp.StatutTontine.' + tontine.statut)"></span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.tontine.agence')"></span>
          </dt>
          <dd>
            <div v-if="tontine.agence">
              <router-link :to="{ name: 'AgenceView', params: { agenceId: tontine.agence.id } }">{{
                tontine.agence.codeAgence
              }}</router-link>
            </div>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.tontine.clients')"></span>
          </dt>
          <dd>
            <span v-for="(clients, i) in tontine.clients" :key="clients.id"
              >{{ i > 0 ? ', ' : '' }}
              <router-link :to="{ name: 'ClientView', params: { clientId: clients.id } }">{{ clients.nom }}</router-link>
            </span>
          </dd>
        </dl>
        <button type="submit" @click.prevent="previousState()" class="btn btn-info" data-cy="entityDetailsBackButton">
          <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.back')"></span>
        </button>
        <router-link v-if="tontine.id" :to="{ name: 'TontineEdit', params: { tontineId: tontine.id } }" custom v-slot="{ navigate }">
          <button @click="navigate" class="btn btn-primary">
            <font-awesome-icon icon="pencil-alt"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.edit')"></span>
          </button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./tontine-details.component.ts"></script>
