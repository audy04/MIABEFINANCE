import { createRouter as createVueRouter, createWebHistory } from 'vue-router';

const Home = () => import('@/core/home/home.vue');
const Error = () => import('@/core/error/error.vue');
import account from '@/router/account';
import admin from '@/router/admin';
import entities from '@/router/entities';
import pages from '@/router/pages';
import { useAccountStore } from '@/shared/config/store/account-store';
const DashboardClient = () => import('@/Dashboard/client-dashboard.vue');
const DashboardAgent = () => import('@/Dashboard/agent-dashboard.vue');
const DashboardGerant = () => import('@/Dashboard/gerant-dashboard.vue');

export const createRouter = () =>
  createVueRouter({
    history: createWebHistory(),
    routes: [
      {
        path: '/',
        name: 'Home',
        component: Home,
      },

      {
        path: '/forbidden',
        name: 'Forbidden',
        component: Error,
        meta: { error403: true },
      },

      {
        path: '/not-found',
        name: 'NotFound',
        component: Error,
        meta: { error404: true },
      },
      ...account,
      ...admin,
      entities,
      ...pages,
    ],
  });

const router = createRouter();

// Vérification d'accès
router.beforeEach(async (to, from, next) => {
  const accountStore = useAccountStore();

  if (to.meta.requiresAuth) {
    try {
      await accountStore.fetchAccount();

      if (!accountStore.authenticated) {
        return next('/login');
      }

      // Vérification des autorisations si spécifiées
      if (Array.isArray(to.meta.authorities)) {
        const hasAuthority = to.meta.authorities.some((auth: string) => accountStore.account?.authorities?.includes(auth));

        if (!hasAuthority) {
          return next('/forbidden');
        }
      }
    } catch (error) {
      return next('/login');
    }
  }

  next();
});

router.beforeResolve(async (to, from, next) => {
  if (!to.matched.length) {
    next({ path: '/not-found' });
    return;
  }
  next();
});

export default router;
