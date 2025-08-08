import { createRouter, createWebHistory } from 'vue-router';
import agentRoutes from '@/app/agent/agent.module.ts';
import { authorityCheck } from '@/shared/router/authority-check';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    ...agentRoutes,
    // ... autres routes
  ],
});

router.beforeEach(authorityCheck);

export default router;
