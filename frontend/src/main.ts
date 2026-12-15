import { computed, createApp, h, provide } from 'vue';
import { createPinia, storeToRefs } from 'pinia';
import axios from 'axios';

import App from './app.vue';
import router from './router';
import { useStore } from '@/store';
import { setupAxiosInterceptors } from '@/shared/config/axios-interceptor';
import { initFortAwesome, initI18N } from '@/shared/config/config';
import BootstrapLite from '@/shared/ui';
import ItemCountComponent from '@/shared/item-count.vue';
import SortIndicatorComponent from '@/shared/sort/sort-indicator.vue';
import { useLoginModal } from '@/account/login-modal';
import AccountService from '@/account/account.service';
import '@/shared/config/dayjs';

import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap-icons/font/bootstrap-icons.css';
import '@fortawesome/fontawesome-free/css/all.css';
import './content/scss/global.scss';
import './content/scss/vendor.scss';

const TOKEN_KEY = 'miabefinance-token';

axios.defaults.headers.common['Accept-Language'] = 'fr';

const pinia = createPinia();
const i18n = initI18N();

const app = createApp({
  setup() {
    const { hideLogin, showLogin } = useLoginModal();
    const store = useStore();
    const accountService = new AccountService(store);

    router.beforeResolve(async (to, from, next) => {
      // La fenêtre de connexion se ferme à chaque changement de page
      hideLogin();

      if (!store.authenticated) {
        await accountService.update();
      }
      if (to.meta?.authorities && (to.meta.authorities as string[]).length > 0) {
        const allowed = await accountService.hasAnyAuthorityAndCheckAuth(to.meta.authorities);
        if (!allowed && from.path !== '/forbidden') {
          next({ path: '/forbidden' });
          return;
        }
      }
      next();
    });

    setupAxiosInterceptors(
      (error: any) => {
        const url: string = error.response?.config?.url ?? '';
        const status = error.status || error.response?.status;
        if (status === 401) {
          if (!url.endsWith('api/account') && !url.endsWith('api/authenticate')) {
            const token = localStorage.getItem(TOKEN_KEY) || sessionStorage.getItem(TOKEN_KEY);
            if (!token) {
              store.logout();
              showLogin();
            }
          } else if (url.endsWith('api/account')) {
            // Jeton expiré ou invalide
            store.logout();
            showLogin();
          }
        }
        return Promise.reject(error);
      },
      (error: any) => Promise.reject(error),
    );

    const { authenticated } = storeToRefs(store);
    provide('authenticated', authenticated);
    provide(
      'currentUsername',
      computed(() => store.account?.login),
    );
    provide('accountService', accountService);
  },
  render: () => h(App),
});

initFortAwesome(app);

app
  .component('item-count', ItemCountComponent)
  .component('sort-indicator', SortIndicatorComponent)
  .use(BootstrapLite)
  .use(router)
  .use(pinia)
  .use(i18n)
  .mount('#app');
