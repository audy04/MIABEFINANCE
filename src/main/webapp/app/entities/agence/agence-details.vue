<template>
  <div class="row justify-content-center">
    <SidebarGerant />
    <div class="col-8">
      <div v-if="agence">
        <h2 class="jh-entity-heading" data-cy="agenceDetailsHeading">
          <span v-text="t$('miabefinanceApp.agence.detail.title')"></span> {{ agence.id }}
        </h2>
        <dl class="row jh-entity-details">
          <dt>
            <span v-text="t$('miabefinanceApp.agence.nom')"></span>
          </dt>
          <dd>
            <span>{{ agence.nom }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agence.localisation')"></span>
          </dt>
          <dd>
            <span>{{ agence.localisation }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agence.codeAgence')"></span>
          </dt>
          <dd>
            <span>{{ agence.codeAgence }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agence.contact')"></span>
          </dt>
          <dd>
            <span>{{ agence.contact }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agence.ville')"></span>
          </dt>
          <dd>
            <span>{{ agence.ville }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.agence.gerant')"></span>
          </dt>
          <dd>
            <div v-if="agence.gerant">
              <router-link :to="{ name: 'GerantView', params: { gerantId: agence.gerant.id } }">{{ agence.gerant.nom }}</router-link>
            </div>
          </dd>
        </dl>
        <button type="submit" @click.prevent="previousState()" class="btn btn-info" data-cy="entityDetailsBackButton">
          <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.back')"></span>
        </button>
        <router-link v-if="agence.id" :to="{ name: 'AgenceEdit', params: { agenceId: agence.id } }" custom v-slot="{ navigate }">
          <button @click="navigate" class="btn btn-primary">
            <font-awesome-icon icon="pencil-alt"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.edit')"></span>
          </button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./agence-details.component.ts"></script>
