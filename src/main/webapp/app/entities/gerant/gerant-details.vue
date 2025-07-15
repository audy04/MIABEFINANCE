<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <div v-if="gerant">
        <h2 class="jh-entity-heading" data-cy="gerantDetailsHeading">
          <span v-text="t$('miabefinanceApp.gerant.detail.title')"></span> {{ gerant.id }}
        </h2>
        <dl class="row jh-entity-details">
          <dt>
            <span v-text="t$('miabefinanceApp.gerant.nom')"></span>
          </dt>
          <dd>
            <span>{{ gerant.nom }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.gerant.prenoms')"></span>
          </dt>
          <dd>
            <span>{{ gerant.prenoms }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.gerant.email')"></span>
          </dt>
          <dd>
            <span>{{ gerant.email }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.gerant.telephone')"></span>
          </dt>
          <dd>
            <span>{{ gerant.telephone }}</span>
          </dd>
          <dt>
            <span v-text="t$('miabefinanceApp.gerant.user')"></span>
          </dt>
          <dd>
            {{ gerant.user ? gerant.user.login : '' }}
          </dd>
        </dl>
        <button type="submit" @click.prevent="previousState()" class="btn btn-info" data-cy="entityDetailsBackButton">
          <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.back')"></span>
        </button>
        <router-link v-if="gerant.id" :to="{ name: 'GerantEdit', params: { gerantId: gerant.id } }" custom v-slot="{ navigate }">
          <button @click="navigate" class="btn btn-primary">
            <font-awesome-icon icon="pencil-alt"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.edit')"></span>
          </button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./gerant-details.component.ts"></script>
