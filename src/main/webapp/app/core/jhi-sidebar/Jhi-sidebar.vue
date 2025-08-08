<template>
  <nav
    class="sidebar"
    :class="{
      collapsed: isCollapsed,
      'loading-overlay': accountStore.loading,
    }"
    v-if="!accountStore.loading"
  >
    <div class="sidebar-header">
      <h4>Menu</h4>
      <button @click="toggleCollapse" class="toggle-btn">
        <font-awesome-icon :icon="isCollapsed ? 'angle-right' : 'angle-left'" />
      </button>
    </div>

    <!-- Menu Client -->
    <div v-if="hasAuthority('ROLE_USER')">
      <div class="sidebar-section">
        <h5>Espace Client</h5>
        <ul class="nav flex-column">
          <li class="nav-item">
            <router-link to="/client/solde" class="nav-link">
              <font-awesome-icon icon="wallet" />
              <span v-if="!isCollapsed">Mon Solde</span>
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/client/transactions" class="nav-link">
              <font-awesome-icon icon="exchange-alt" />
              <span v-if="!isCollapsed">Transactions</span>
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/client/tontines" class="nav-link">
              <font-awesome-icon icon="hand-holding-usd" />
              <span v-if="!isCollapsed">Tontines</span>
            </router-link>
          </li>
        </ul>
      </div>
    </div>

    <!-- Menu Agent -->
    <div v-if="hasAuthority('ROLE_AGENT')">
      <div class="sidebar-section">
        <h5>Espace Agent</h5>
        <ul class="nav flex-column">
          <li class="nav-item">
            <router-link to="/agent/clients" class="nav-link">
              <font-awesome-icon icon="users" />
              <span v-if="!isCollapsed">Clients</span>
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/agent/tontines" class="nav-link">
              <font-awesome-icon icon="hand-holding-usd" />
              <span v-if="!isCollapsed">Tontines</span>
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/agent/prets" class="nav-link">
              <font-awesome-icon icon="file-invoice-dollar" />
              <span v-if="!isCollapsed">Prêts</span>
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/agent/rapports" class="nav-link">
              <font-awesome-icon icon="chart-bar" />
              <span v-if="!isCollapsed">Rapports</span>
            </router-link>
          </li>
        </ul>
      </div>
    </div>

    <!-- Menu Gérant -->
    <div v-if="hasAuthority('ROLE_GERANT')">
      <div class="sidebar-section">
        <h5>Espace Gérant</h5>
        <ul class="nav flex-column">
          <li class="nav-item">
            <router-link to="/gerant/agences" class="nav-link">
              <font-awesome-icon icon="building" />
              <span v-if="!isCollapsed">Agences</span>
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/gerant/agents" class="nav-link">
              <font-awesome-icon icon="user-tie" />
              <span v-if="!isCollapsed">Agents</span>
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/gerant/rapports" class="nav-link">
              <font-awesome-icon icon="chart-pie" />
              <span v-if="!isCollapsed">Analyses</span>
            </router-link>
          </li>
        </ul>
      </div>
    </div>
  </nav>
</template>

<script lang="ts">
import { defineComponent, ref, computed } from 'vue';
import { useAccountStore } from '@/shared/config/store/account-store';

export default defineComponent({
  name: 'JhiSidebar',
  setup() {
    const accountStore = useAccountStore();
    const isCollapsed = ref(false);

    const hasAuthority = (authority: string): boolean => {
      return accountStore.account?.authorities?.includes(authority) ?? false;
    };

    const toggleCollapse = () => {
      isCollapsed.value = !isCollapsed.value;
    };

    return {
      accountStore,
      isCollapsed,
      hasAuthority,
      toggleCollapse,
    };
  },
});
</script>

<style scoped>
.sidebar {
  width: 250px;
  min-height: 100vh;
  background: #2c3e50;
  color: white;
  transition: width 0.3s ease;
  position: relative;
}

.sidebar.collapsed {
  width: 60px;
}

.loading-overlay::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 10;
}

.sidebar {
  width: 250px;
  min-height: 100vh;
  background: #2c3e50;
  color: white;
  transition: width 0.3s ease;
}

.sidebar.collapsed {
  width: 60px;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.toggle-btn {
  background: transparent;
  border: none;
  color: white;
  cursor: pointer;
}

.sidebar-section {
  padding: 1rem;
}

.sidebar-section h5 {
  font-size: 0.8rem;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 0.5rem;
}

.nav-link {
  color: rgba(255, 255, 255, 0.8);
  padding: 0.5rem 1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.nav-link:hover,
.router-link-exact-active {
  color: white;
  background: rgba(255, 255, 255, 0.1);
}

.nav-link span {
  transition: opacity 0.3s ease;
}

.sidebar.collapsed .nav-link span {
  opacity: 0;
  width: 0;
  display: none;
}

.sidebar.collapsed .sidebar-section h5 {
  opacity: 0;
}
</style>
