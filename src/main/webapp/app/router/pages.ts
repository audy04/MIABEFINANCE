import path from 'path';

// jhipster-needle-add-entity-to-router-import - JHipster will import entities to the router here
const DashboardClient = () => import('@/Dashboard/client-dashboard.vue');
const DashboardAgent = () => import('@/Dashboard/agent-dashboard.vue');
const DashboardGerant = () => import('@/Dashboard/gerant-dashboard.vue');
const DashboardAdmin = () => import('@/Dashboard/admin-dashboard.vue');
const Rapport = () => import('@/Rapports/Rappports.vue');
export default [
  {
    path: '/dashboard-client',
    name: 'DashboardClient',
    component: DashboardClient,
  },
  {
    path: '/dashboard-agent',
    name: 'DashboardAgent',
    component: DashboardAgent,
  },
  {
    path: '/rapport',
    name: 'Rapport',
    component: Rapport,
  },
  {
    path: '/dashboard-admin',
    name: 'DashboardAdmin',
    component: DashboardAdmin,
  },
  {
    path: '/dashboard-gerant',
    name: 'DashboardGerant',
    component: DashboardGerant,
  },
  // jhipster-needle-add-entity-to-router - JHipster will add entities to the router here
];
