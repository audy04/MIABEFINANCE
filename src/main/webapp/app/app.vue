<template>
  <div id="app">
    <ribbon></ribbon>
    <div id="app-header">
      <jhi-navbar></jhi-navbar>
      <!-- <jhi-sidebar></jhi-sidebar>-->
    </div>
    <div class="container-fluid" :class="{ 'content-collapsed': sidebarCollapsed }">
      <div class="card jh-card">
        <router-view v-if="!accountStore.loading"></router-view>
        <div v-else class="text-center py-5">
          <b-spinner variant="primary" label="Loading..."></b-spinner>
        </div>
      </div>

      <b-modal id="login-page" v-model="loginModalOpen" hide-footer lazy no-close-on-backdrop>
        <template #modal-title>
          <span data-cy="loginTitle" id="login-title" v-text="t$('login.title')"></span>
        </template>
        <login-form @authentication-success="handleAuthSuccess"></login-form>
      </b-modal>

      <jhi-footer v-if="isHomePage"></jhi-footer>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, provide, ref, onMounted, computed } from 'vue';
import { useI18n } from 'vue-i18n';
import { storeToRefs } from 'pinia';
import { useRoute } from 'vue-router';

import { useLoginModal } from '@/account/login-modal';
import { useAccountStore } from '@/shared/config/store/account-store';
import LoginForm from '@/account/login-form/login-form.vue';
import Ribbon from '@/core/ribbon/ribbon.vue';
import JhiFooter from '@/core/jhi-footer/jhi-footer.vue';
import JhiNavbar from '@/core/jhi-navbar/jhi-navbar.vue';
import JhiSidebar from '@/core/jhi-sidebar/Jhi-sidebar.vue';
import { useAlertService } from '@/shared/alert/alert.service';
import '@/shared/config/dayjs';

export default defineComponent({
  name: 'App',
  components: {
    'jhi-navbar': JhiNavbar,
    'jhi-sidebar': JhiSidebar,
    'login-form': LoginForm,
    'jhi-footer': JhiFooter,
  },
  setup() {
    const accountStore = useAccountStore();
    const { loginModalOpen } = storeToRefs(useLoginModal());
    const sidebarCollapsed = ref(false);
    const alertService = useAlertService();
    const route = useRoute();

    provide('alertService', alertService);

    const handleAuthSuccess = () => {
      accountStore.fetchAccount();
    };

    // Vérifier si on est sur la page d'accueil
    const isHomePage = computed(() => {
      return route.name === 'Home' || route.path === '/' || route.path === '/home';
    });

    onMounted(async () => {
      try {
        await accountStore.fetchAccount();
      } catch (error) {
        alertService.showError('Failed to load account information');
      }
    });

    return {
      accountStore,
      loginModalOpen,
      sidebarCollapsed,
      handleAuthSuccess,
      isHomePage,
      t$: useI18n().t,
    };
  },
});
</script>

<style scoped>
#app {
  display: flex;
  flex-direction: column;
  min-height: 5vh;
}

#app-header {
  position: relative;
  z-index: 999;
}

.container-fluid {
  flex: 1;
  margin-top: -29px; /* Hauteur de la navbar */
  padding: 0px;
}

.content-collapsed {
  margin-left: 150px; /* Ajuster selon la largeur de votre sidebar réduit */
}

.jh-card {
  min-height: calc(10vh - 18px); /* Ajuster selon vos besoins */
}

@media (max-width: 768px) {
  .container-fluid {
    margin-left: 0 !important;
    padding-top: 0px;
  }
}

.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}
</style>
