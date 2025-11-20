<!-- src/components/sidebar/sidebar-client.vue -->
<template>
  <div class="sidebar">
    <ul>
      <li><router-link to="/dashboard-client">Accueil</router-link></li>
      <li><router-link to="/tontine">Voir les tontines</router-link></li>
      <li><router-link to="/pret/new">Demander un prêt</router-link></li>
      <li><router-link to="/transaction">Mes transactions</router-link></li>
      <li><router-link to="/account/settings">Paramètres</router-link></li>
    </ul>
  </div>
</template>

<script setup lang="ts">
// Logic for active menu can be added here if needed
</script>

<style scoped>
.sidebar {
  width: 200px;
  background-color: #0e2f45;
  color: white;
  padding: 1rem;
  height: 150vh;
}
.sidebar ul {
  list-style: none;
  padding: 0;
}
.sidebar li {
  margin-bottom: 1rem;
}
.sidebar a {
  color: white;
  text-decoration: none;
}
.sidebar a.router-link-exact-active {
  font-weight: bold;
  border-left: 4px solid #fd9822;
  padding-left: 0.5rem;
}
</style>
