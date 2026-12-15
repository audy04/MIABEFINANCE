import { NavigationGuardNext, RouteLocationNormalized } from 'vue-router';
import store from '@/store';

export const authorityCheck = async (to: RouteLocationNormalized, from: RouteLocationNormalized, next: NavigationGuardNext) => {
  if (to.meta?.authorities) {
    try {
      await store.dispatch('getAccount');
      const account = store.getters.account;

      if (!account || !to.meta.authorities.some((auth: string) => account.authorities.includes(auth))) {
        return next('/forbidden');
      }
    } catch (error) {
      console.error('Authorization check failed:', error);
      return next('/login');
    }
  }
  next();
};
import { NavigationGuardNext, RouteLocationNormalized } from 'vue-router';
import store from '@/store';

export const authorityCheck = async (to: RouteLocationNormalized, from: RouteLocationNormalized, next: NavigationGuardNext) => {
  if (to.meta?.authorities) {
    try {
      await store.dispatch('getAccount');
      const account = store.getters.account;

      if (!account || !to.meta.authorities.some((auth: string) => account.authorities.includes(auth))) {
        return next('/forbidden');
      }
    } catch (error) {
      console.error('Authorization check failed:', error);
      return next('/login');
    }
  }
  next();
};
