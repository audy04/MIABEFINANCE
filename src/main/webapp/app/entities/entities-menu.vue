<template>
  <div>
    <b-dropdown-item to="/agence">
      <font-awesome-icon icon="asterisk" />
      <span v-text="t$('global.menu.entities.agence')"></span>
    </b-dropdown-item>
    <b-dropdown-item to="/client">
      <font-awesome-icon icon="asterisk" />
      <span v-text="t$('global.menu.entities.client')"></span>
    </b-dropdown-item>
    <b-dropdown-item to="/agent">
      <font-awesome-icon icon="asterisk" />
      <span v-text="t$('global.menu.entities.agent')"></span>
    </b-dropdown-item>
    <b-dropdown-item to="/gerant">
      <font-awesome-icon icon="asterisk" />
      <span v-text="t$('global.menu.entities.gerant')"></span>
    </b-dropdown-item>
    <b-dropdown-item to="/transaction">
      <font-awesome-icon icon="asterisk" />
      <span v-text="t$('global.menu.entities.transaction')"></span>
    </b-dropdown-item>
    <b-dropdown-item to="/pret">
      <font-awesome-icon icon="asterisk" />
      <span v-text="t$('global.menu.entities.pret')"></span>
    </b-dropdown-item>
    <b-dropdown-item to="/tontine">
      <font-awesome-icon icon="asterisk" />
      <span v-text="t$('global.menu.entities.tontine')"></span>
    </b-dropdown-item>
    <b-dropdown-item to="/demande-adhesion">
      <font-awesome-icon icon="user-plus" />
      <span>Demandes d'Adhésion</span>
    </b-dropdown-item>
    <!-- jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here -->
  </div>
</template>

<script lang="ts" src="./entities-menu.component.ts"></script>
