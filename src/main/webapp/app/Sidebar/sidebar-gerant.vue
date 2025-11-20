<!-- src/components/sidebar/sidebar-gerant.vue -->
<template>
  <div class="sidebar">
    <ul>
      <li><router-link to="/dashboard-gerant">Accueil</router-link></li>
      <li><router-link to="/agence">Gérer les agences</router-link></li>
      <li><router-link to="/agent">Voir les agents</router-link></li>
      <li><router-link to="/demandes-suppression">Demandes de suppression</router-link></li>
      <li><router-link to="/rapport">Rapports financiers</router-link></li>
      <!-- Ajoute d'autres liens selon les responsabilités du gérant -->
    </ul>
  </div>
</template>

<script setup lang="ts">
// Tu peux ajouter une logique de menu actif si besoin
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
