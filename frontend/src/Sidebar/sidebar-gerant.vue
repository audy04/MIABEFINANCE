<template>
  <div class="sidebar-gerant">
    <!-- Header avec effet de profondeur -->
    <div class="sidebar-header">
      <div class="logo-section">
        <div class="logo-icon">
          <img src="./miabefinance.jpg" alt="descrption" style="width: 40px; height: 40px; border-radius: 8px" />
        </div>
        <div class="logo-text">
          <h3>MIABEFINANCE</h3>
          <p>Espace Gérant</p>
        </div>
      </div>
    </div>

    <!-- Menu principal -->
    <div class="sidebar-menu">
      <!-- Dashboard -->
      <div class="menu-section">
        <router-link to="/dashboard-gerant" class="menu-item main-item">
          <div class="menu-icon">
            <i class="bi bi-house-door-fill"></i>
          </div>
          <span class="menu-text">Tableau de bord</span>
          <div class="active-indicator"></div>
        </router-link>
      </div>

      <!-- Gestion des Agences -->
      <div class="menu-section">
        <div class="section-title" @click="toggleSection('agences')">
          <div class="menu-icon">
            <i class="bi bi-building"></i>
          </div>
          <span class="menu-text">Agences</span>
          <i class="bi toggle-icon" :class="openSections.agences ? 'bi-chevron-up' : 'bi-chevron-down'"></i>
        </div>
        <transition name="slide">
          <div v-show="openSections.agences" class="submenu">
            <router-link to="/agence" class="menu-item">
              <div class="submenu-icon">
                <div class="dot"></div>
              </div>
              <span class="menu-text">Liste des agences</span>
            </router-link>
            <router-link to="/agence/new" class="menu-item highlight">
              <div class="submenu-icon">
                <div class="dot highlight"></div>
              </div>
              <span class="menu-text">Nouvelle agence</span>
              <i class="bi bi-plus-circle"></i>
            </router-link>
          </div>
        </transition>
      </div>

      <!-- Gestion des Agents -->
      <div class="menu-section">
        <div class="section-title" @click="toggleSection('agents')">
          <div class="menu-icon">
            <i class="bi bi-people-fill"></i>
          </div>
          <span class="menu-text">Agents</span>
          <i class="bi toggle-icon" :class="openSections.agents ? 'bi-chevron-up' : 'bi-chevron-down'"></i>
        </div>
        <transition name="slide">
          <div v-show="openSections.agents" class="submenu">
            <router-link to="/agent" class="menu-item">
              <div class="submenu-icon">
                <div class="dot"></div>
              </div>
              <span class="menu-text">Liste des agents</span>
            </router-link>
            <router-link to="/agent/new" class="menu-item highlight">
              <div class="submenu-icon">
                <div class="dot highlight"></div>
              </div>
              <span class="menu-text">Nouvel agent</span>
              <i class="bi bi-plus-circle"></i>
            </router-link>
          </div>
        </transition>
      </div>

      <!-- Clients -->
      <div class="menu-section">
        <router-link to="/client" class="menu-item main-item">
          <div class="menu-icon">
            <i class="bi bi-person-lines-fill"></i>
          </div>
          <span class="menu-text">Clients</span>
          <div class="active-indicator"></div>
        </router-link>
      </div>

      <!-- Gestion des Tontines -->
      <div class="menu-section">
        <div class="section-title" @click="toggleSection('tontines')">
          <div class="menu-icon">
            <i class="bi bi-cash-stack"></i>
          </div>
          <span class="menu-text">Tontines</span>
          <i class="bi toggle-icon" :class="openSections.tontines ? 'bi-chevron-up' : 'bi-chevron-down'"></i>
        </div>
        <transition name="slide">
          <div v-show="openSections.tontines" class="submenu">
            <router-link to="/tontine" class="menu-item">
              <div class="submenu-icon">
                <div class="dot"></div>
              </div>
              <span class="menu-text">Toutes les tontines</span>
            </router-link>
            <!-- <router-link to="/tontine/new" class="menu-item highlight">
              <div class="submenu-icon">
                <div class="dot highlight"></div>
              </div>
              <span class="menu-text">Créer une tontine</span>
              <i class="bi bi-plus-circle"></i>
            </router-link>-->
          </div>
        </transition>
      </div>

      <!-- Demandes & Validations -->
      <div class="menu-section">
        <div class="section-title" @click="toggleSection('demandes')">
          <div class="menu-icon">
            <i class="bi bi-clipboard-check"></i>
          </div>
          <span class="menu-text">Demandes</span>
          <div class="section-controls">
            <div class="count-badge" v-if="totalDemandes > 0">{{ totalDemandes }}</div>
            <i class="bi toggle-icon" :class="openSections.demandes ? 'bi-chevron-up' : 'bi-chevron-down'"></i>
          </div>
        </div>
        <transition name="slide">
          <div v-show="openSections.demandes" class="submenu">
            <router-link to="/demandes-suppression" class="menu-item">
              <div class="submenu-icon">
                <div class="dot"></div>
              </div>
              <span class="menu-text">Suppressions</span>
              <span v-if="demandesSuppressionCount > 0" class="notification-badge warning">{{ demandesSuppressionCount }}</span>
            </router-link>
            <!-- <router-link to="/demande-adhesion" class="menu-item">
              <div class="submenu-icon">
                <div class="dot"></div>
              </div>
              <span class="menu-text">Adhésions</span>
              <span v-if="demandesAdhesionCount > 0" class="notification-badge warning">{{ demandesAdhesionCount }}</span>
            </router-link>-->
          </div>
        </transition>
      </div>

      <!-- Paiements -->
      <div class="menu-section">
        <div class="section-title" @click="toggleSection('paiements')">
          <div class="menu-icon">
            <i class="bi bi-credit-card-2-front"></i>
          </div>
          <span class="menu-text">Paiements</span>
          <i class="bi toggle-icon" :class="openSections.paiements ? 'bi-chevron-up' : 'bi-chevron-down'"></i>
        </div>
        <transition name="slide">
          <div v-show="openSections.paiements" class="submenu">
            <router-link to="/paiements/historique" class="menu-item">
              <div class="submenu-icon">
                <div class="dot"></div>
              </div>
              <span class="menu-text">Historique des paiements</span>
            </router-link>
          </div>
        </transition>
      </div>

      <!-- Transactions - MASQUÉ TEMPORAIREMENT
      <div class="menu-section">
        <router-link to="/transaction" class="menu-item main-item">
          <div class="menu-icon">
            <i class="bi bi-arrow-left-right"></i>
          </div>
          <span class="menu-text">Transactions</span>
          <div class="active-indicator"></div>
        </router-link>
      </div>
      -->

      <!-- Rapports -->
      <div class="menu-section">
        <div class="section-title" @click="toggleSection('rapports')">
          <div class="menu-icon">
            <i class="bi bi-graph-up-arrow"></i>
          </div>
          <span class="menu-text">Rapports</span>
          <i class="bi toggle-icon" :class="openSections.rapports ? 'bi-chevron-up' : 'bi-chevron-down'"></i>
        </div>
        <transition name="slide">
          <div v-show="openSections.rapports" class="submenu">
            <router-link to="/rapport" class="menu-item">
              <div class="submenu-icon">
                <div class="dot"></div>
              </div>
              <span class="menu-text">Rapports financiers</span>
            </router-link>
          </div>
        </transition>
      </div>

      <!-- Mon Compte -->
      <div class="menu-section">
        <div class="section-title" @click="toggleSection('settings')">
          <div class="menu-icon">
            <i class="bi bi-person-gear"></i>
          </div>
          <span class="menu-text">Mon Compte</span>
          <i class="bi toggle-icon" :class="openSections.settings ? 'bi-chevron-up' : 'bi-chevron-down'"></i>
        </div>
        <transition name="slide">
          <div v-show="openSections.settings" class="submenu">
            <router-link to="/account/settings" class="menu-item">
              <div class="submenu-icon">
                <div class="dot"></div>
              </div>
              <span class="menu-text">Paramètres</span>
            </router-link>
            <router-link to="/account/password" class="menu-item">
              <div class="submenu-icon">
                <div class="dot"></div>
              </div>
              <span class="menu-text">Sécurité</span>
            </router-link>
          </div>
        </transition>
      </div>
    </div>

    <!-- Footer utilisateur -->
    <div class="sidebar-footer">
      <div class="user-card">
        <div class="user-avatar">
          <i class="bi bi-person-circle"></i>
        </div>
        <div class="user-info">
          <span class="user-name">{{ currentUser }}</span>
          <span class="user-status">En ligne</span>
        </div>
        <div class="user-actions">
          <i class="bi bi-box-arrow-right logout-icon" title="Déconnexion"></i>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue';
import axios from 'axios';

const currentUser = ref('Gérant');
const demandesSuppressionCount = ref(0);
const demandesAdhesionCount = ref(0);

const totalDemandes = computed(() => demandesSuppressionCount.value + demandesAdhesionCount.value);

const openSections = reactive({
  agences: true,
  agents: true,
  tontines: false,
  demandes: false,
  paiements: false,
  rapports: false,
  settings: false,
});

const toggleSection = (section: string) => {
  openSections[section] = !openSections[section];
};

const loadGerantInfo = async () => {
  try {
    const response = await axios.get('/api/account');
    const data = response.data;

    if (data) {
      currentUser.value = `${data.firstName || ''} ${data.lastName || ''}`.trim() || 'Gérant';
    }
  } catch (error) {
    console.error('Erreur lors du chargement des informations gérant:', error);
    currentUser.value = 'Gérant';
  }
};

onMounted(() => {
  loadGerantInfo();
});
</script>

<style scoped>
.sidebar-gerant {
  width: 300px;
  height: 100vh;
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 50%, #0e2f45 100%);
  color: white;
  display: flex;
  flex-direction: column;
  box-shadow:
    4px 0 20px rgba(0, 0, 0, 0.3),
    inset -1px 0 0 rgba(255, 255, 255, 0.1);
  position: fixed;
  left: 0;
  top: 0;
  overflow: hidden;
  z-index: 1000;
  font-family: 'Segoe UI', system-ui, sans-serif;
}

/* Header */
.sidebar-header {
  padding: 2rem 1.5rem 1.5rem;
  background: linear-gradient(135deg, rgba(253, 152, 34, 0.1) 0%, transparent 100%);
  border-bottom: 1px solid rgba(253, 152, 34, 0.2);
  position: relative;
  overflow: hidden;
}

.sidebar-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, #fd9822, transparent);
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.logo-icon {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(253, 152, 34, 0.3);
}

.logo-icon i {
  font-size: 1.8rem;
  color: white;
}

.logo-text h3 {
  margin: 0;
  font-size: 1.3rem;
  font-weight: 700;
  background: linear-gradient(135deg, #fd9822 0%, #fd9822 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.logo-text p {
  margin: 0.2rem 0 0 0;
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.7);
  font-weight: 400;
}

/* Menu */
.sidebar-menu {
  flex: 1;
  padding: 1.5rem 0;
  overflow-y: auto;
}

.menu-section {
  margin-bottom: 0.5rem;
  padding: 0 0.5rem;
}

/* Section Titles */
.section-title {
  padding: 1rem 1rem;
  display: flex;
  align-items: center;
  gap: 0.8rem;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 12px;
  margin: 0.2rem 0;
  position: relative;
  overflow: hidden;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: #fd9822;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.section-title:hover::before {
  opacity: 1;
}

.section-title:hover {
  background: rgba(253, 152, 34, 0.1);
  transform: translateX(4px);
}

.menu-icon {
  width: 20px;
  display: flex;
  justify-content: center;
}

.menu-icon i {
  font-size: 1.1rem;
  color: #fd9822;
}

.menu-text {
  font-size: 0.95rem;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.9);
  flex: 1;
}

.section-controls {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.count-badge {
  background: #fd9822;
  color: white;
  padding: 0.2rem 0.6rem;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 700;
  min-width: 20px;
  text-align: center;
}

.toggle-icon {
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.6);
  transition: transform 0.3s ease;
}

/* Menu Items */
.menu-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.9rem 1rem 0.9rem 2.5rem;
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 10px;
  margin: 0.1rem 0;
  position: relative;
  overflow: hidden;
}

.menu-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: #fd9822;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.menu-item:hover {
  background: rgba(253, 152, 34, 0.08);
  color: white;
  transform: translateX(4px);
}

.menu-item:hover::before {
  opacity: 1;
}

.menu-item.router-link-exact-active,
.menu-item.router-link-active {
  background: rgba(253, 152, 34, 0.15);
  color: white;
  font-weight: 600;
}

.menu-item.router-link-exact-active::before,
.menu-item.router-link-active::before {
  opacity: 1;
}

.menu-item.highlight {
  background: rgba(253, 152, 34, 0.2);
  color: #fd9822;
  font-weight: 600;
}

.menu-item.highlight:hover {
  background: rgba(253, 152, 34, 0.3);
}

/* Submenu Icons */
.submenu-icon {
  width: 16px;
  display: flex;
  justify-content: center;
}

.dot {
  width: 6px;
  height: 6px;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 50%;
  transition: all 0.3s ease;
}

.dot.highlight {
  background: #fd9822;
}

.menu-item:hover .dot {
  background: #fd9822;
  transform: scale(1.2);
}

/* Badges */
.notification-badge {
  background: #17a2b8;
  color: white;
  padding: 0.2rem 0.5rem;
  border-radius: 10px;
  font-size: 0.7rem;
  font-weight: 700;
  min-width: 20px;
  text-align: center;
}

.notification-badge.warning {
  background: #ffc107;
  color: #000;
}

/* Main Items */
.main-item {
  padding: 1rem 1.2rem;
  margin: 0.5rem 0;
  background: rgba(253, 152, 34, 0.05);
  border: 1px solid rgba(253, 152, 34, 0.1);
}

.main-item .menu-icon i {
  color: #fd9822;
}

.active-indicator {
  width: 6px;
  height: 6px;
  background: #fd9822;
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.menu-item.router-link-exact-active .active-indicator {
  opacity: 1;
}

/* Footer */
.sidebar-footer {
  padding: 1.5rem;
  background: rgba(0, 0, 0, 0.2);
  border-top: 1px solid rgba(253, 152, 34, 0.2);
}

.user-card {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 1rem;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.user-card:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(253, 152, 34, 0.3);
}

.user-avatar {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar i {
  font-size: 1.5rem;
  color: white;
}

.user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 0.9rem;
  font-weight: 600;
  color: white;
}

.user-status {
  font-size: 0.75rem;
  color: #17a2b8;
  font-weight: 500;
}

.logout-icon {
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.logout-icon:hover {
  color: #fd9822;
  background: rgba(253, 152, 34, 0.1);
}

/* Animations */
.slide-enter-active,
.slide-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.slide-enter-from {
  max-height: 0;
  opacity: 0;
  transform: translateY(-10px);
}

.slide-enter-to {
  max-height: 500px;
  opacity: 1;
  transform: translateY(0);
}

.slide-leave-from {
  max-height: 500px;
  opacity: 1;
  transform: translateY(0);
}

.slide-leave-to {
  max-height: 0;
  opacity: 0;
  transform: translateY(-10px);
}

/* Scrollbar */
.sidebar-gerant::-webkit-scrollbar,
.sidebar-menu::-webkit-scrollbar {
  width: 6px;
}

.sidebar-gerant::-webkit-scrollbar-track,
.sidebar-menu::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}

.sidebar-gerant::-webkit-scrollbar-thumb,
.sidebar-menu::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border-radius: 3px;
}

.sidebar-gerant::-webkit-scrollbar-thumb:hover,
.sidebar-menu::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #e6891e 0%, #fd9822 100%);
}

/* Responsive */
@media (max-width: 768px) {
  .sidebar-gerant {
    width: 80px;
  }

  .logo-text,
  .menu-text,
  .section-controls .count-badge,
  .user-info,
  .user-actions {
    display: none;
  }

  .menu-item {
    justify-content: center;
    padding: 1rem 0;
  }

  .section-title {
    justify-content: center;
    padding: 1rem 0.5rem;
  }

  .submenu .menu-item {
    padding: 0.8rem 0;
  }

  .user-card {
    justify-content: center;
    padding: 0.8rem;
  }
}
</style>
