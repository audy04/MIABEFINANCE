# Guide d'Intégration des Sidebars

## ✅ Changements Effectués

### 1. Sidebar Agent avec Accordéon

- ✅ Système accordéon implémenté (cliquer pour ouvrir/fermer les sous-menus)
- ✅ Animations smooth pour l'ouverture/fermeture
- ✅ Icônes chevron pour indiquer l'état (ouvert/fermé)
- ✅ Badge de notification pour demandes d'adhésion

### 2. Sidebar Client

- ✅ Créé et intégré dans `client-dashboard.vue`
- ✅ Import ajouté : `import SidebarClient from '../Sidebar/sidebar-client.vue'`
- ✅ Composant ajouté dans le template
- ✅ Margin-left ajusté pour le main-content (280px)

## 📋 À Faire (Instructions pour finaliser)

### 3. Sidebar Gérant - Ajouter l'Accordéon

Ouvrir `src/main/webapp/app/Sidebar/sidebar-gerant.vue` et :

#### A. Modifier le `<script>` :

```typescript
<script setup lang="ts">
import { ref, reactive } from 'vue';

const currentUser = ref('Gérant');
const demandesSuppressionCount = ref(0);
const demandesAdhesionCount = ref(0);
const totalAgences = ref(0);
const totalAgents = ref(0);

const openSections = reactive({
  agences: false,
  agents: false,
  tontines: false,
  prets: false,
  demandes: false,
  historique: false,
  rapports: false,
  admin: false,
  settings: false,
});

const toggleSection = (section: string) => {
  openSections[section] = !openSections[section];
};
</script>
```

#### B. Pour chaque section avec sous-menus, modifier le template :

**AVANT** :

```html
<div class="menu-section">
  <div class="section-title">
    <i class="bi bi-building"></i>
    <span>Agences</span>
  </div>
  <router-link to="/agence" class="menu-item">
    <i class="bi bi-buildings"></i>
    <span>Liste des agences</span>
  </router-link>
  <router-link to="/agence/new" class="menu-item">
    <i class="bi bi-building-add"></i>
    <span>Nouvelle agence</span>
  </router-link>
</div>
```

**APRÈS** :

```html
<div class="menu-section">
  <div class="section-title" @click="toggleSection('agences')">
    <i class="bi bi-building"></i>
    <span>Agences</span>
    <i class="bi toggle-icon" :class="openSections.agences ? 'bi-chevron-up' : 'bi-chevron-down'"></i>
  </div>
  <transition name="slide">
    <div v-show="openSections.agences" class="submenu">
      <router-link to="/agence" class="menu-item">
        <i class="bi bi-buildings"></i>
        <span>Liste des agences</span>
      </router-link>
      <router-link to="/agence/new" class="menu-item">
        <i class="bi bi-building-add"></i>
        <span>Nouvelle agence</span>
      </router-link>
    </div>
  </transition>
</div>
```

#### C. Ajouter les styles CSS (à la fin du `<style scoped>`) :

```css
.toggle-icon {
  margin-left: auto;
  font-size: 0.8rem;
  transition: transform 0.3s ease;
}

.submenu {
  overflow: hidden;
}

.section-title {
  cursor: pointer;
  user-select: none;
}

.section-title:hover {
  background: rgba(255, 193, 7, 0.1);
}

/* Animations */
.slide-enter-active,
.slide-leave-active {
  transition: all 0.3s ease;
}

.slide-enter-from {
  max-height: 0;
  opacity: 0;
}

.slide-enter-to {
  max-height: 500px;
  opacity: 1;
}

.slide-leave-from {
  max-height: 500px;
  opacity: 1;
}

.slide-leave-to {
  max-height: 0;
  opacity: 0;
}
```

### 4. Sidebar Client - Ajouter l'Accordéon

Même processus que le Gérant, mais avec les sections :

- `tontines`
- `prets`
- `transactions`
- `settings`
- `aide`

### 5. Intégration dans les Dashboards

#### Dashboard Gérant (`gerant-dashboard.vue`) :

**Imports** :

```javascript
import SidebarGerant from '../Sidebar/sidebar-gerant.vue';

export default {
  name: 'GerantDashboard',
  components: {
    SidebarGerant,
  },
  // ...
```

**Template** :

```html
<template>
  <div class="gerant-dashboard">
    <SidebarGerant />
    <div class="main-content">
      <!-- contenu existant -->
    </div>
  </div>
</template>
```

**CSS** :

```css
.main-content {
  flex-grow: 1;
  margin-left: 280px; /* Ajouter cette ligne */
  padding: 2rem;
  background-color: #f5f7fa;
}
```

#### Dashboard Agent (`agent-dashboard.vue`) :

Même chose :

- Import `SidebarAgent`
- Ajouter `<SidebarAgent />` dans le template
- Ajouter `margin-left: 280px;` au `.main-content`

## 🎨 Fonctionnalités des Sidebars

### Accordéon

- ✅ Cliquer sur une section pour ouvrir/fermer
- ✅ Animation smooth
- ✅ Icône chevron qui change de direction
- ✅ Une seule section peut être ouverte ou plusieurs

### Design

- ✅ Dégradés de couleurs par rôle :
  - Agent : Bleu/Orange (#0e2f45 → #1a4d6d, accents #fd9822)
  - Gérant : Bleu marine/Jaune (#1e3a5f → #2d5a7b, accents #ffc107)
  - Client : Vert (#2c5f2d → #3a7d3b, accents #4caf50)
- ✅ Icônes Bootstrap
- ✅ Badges de notification
- ✅ Responsive (se réduit en mode icône sur mobile)

### Navigation

- ✅ Indicateur visuel de la page active
- ✅ Effet hover élégant
- ✅ Footer avec info utilisateur
- ✅ Position fixe (reste visible au scroll)

## 🧪 Test

Après intégration :

1. Compiler : `./mvnw compile -DskipTests`
2. Lancer l'app
3. Se connecter avec chaque type d'utilisateur
4. Vérifier que le sidebar s'affiche
5. Tester l'accordéon (clic sur les sections)
6. Vérifier la navigation

## 📝 Notes

- Le sidebar a une largeur fixe de 280px
- En mode responsive (<768px), il se réduit à 70px (icônes seulement)
- Les badges de notification sont dynamiques (à connecter aux APIs)
