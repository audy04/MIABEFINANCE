<template>
  <div class="page-layout">
    <SidebarAgent class="sidebar" />
    <div class="main-content">
      <div class="row justify-content-center">
        <div class="col-10">
          <div v-if="tontine">
            <div class="d-flex align-items-center mb-3">
              <button v-if="!isClient" class="btn btn-light btn-sm mr-3" @click="$router.go(-1)">
                <font-awesome-icon icon="arrow-left" class="mr-1"></font-awesome-icon>
                Retour
              </button>
              <h2 class="jh-entity-heading mb-0" data-cy="tontineDetailsHeading">
                <span v-text="t$('miabefinanceApp.tontine.detail.title')"></span>
              </h2>
            </div>
            <dl class="row jh-entity-details">
              <dt v-if="!isClient">
                <span v-text="t$('miabefinanceApp.tontine.codeTontine')"></span>
              </dt>
              <dd v-if="!isClient">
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
                  <span v-if="isClient">{{ tontine.agence.nom }}</span>
                  <router-link v-else :to="{ name: 'AgenceView', params: { agenceId: tontine.agence.id } }">{{
                    tontine.agence.codeAgence
                  }}</router-link>
                </div>
              </dd>
              <dt v-if="!isClient">
                <span v-text="t$('miabefinanceApp.tontine.clients')"></span>
              </dt>
              <dd v-if="!isClient">
                <span v-for="(clients, i) in tontine.clients" :key="clients.id"
                  >{{ i > 0 ? ', ' : '' }}
                  <router-link :to="{ name: 'ClientView', params: { clientId: clients.id } }">{{ clients.nom }}</router-link>
                </span>
              </dd>
            </dl>
            <button type="submit" @click.prevent="previousState()" class="btn btn-info" data-cy="entityDetailsBackButton">
              <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.back')"></span>
            </button>
            <button v-if="isClient && tontine.id" @click="effectuerDepot()" class="btn btn-success">
              <font-awesome-icon icon="money-bill-wave"></font-awesome-icon>&nbsp;<span>Effectuer le dépôt</span>
            </button>
            <router-link
              v-if="!isClient && tontine.id"
              :to="{ name: 'TontineEdit', params: { tontineId: tontine.id } }"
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
    </div>
  </div>
</template>

<script lang="ts" src="./tontine-details.component.ts"></script>

<style scoped>
.page-layout {
  display: flex;
  min-height: 100vh;
  background-color: #e4ecf5;
}

.sidebar {
  flex: 0 0 250px;
  background-color: #2c3e50;
  color: white;
  height: 100vh;
  position: sticky;
  top: 0;
  overflow-y: auto;
}

.main-content {
  flex: 1;
  overflow-x: hidden;
  padding: 2rem;
}
</style>
