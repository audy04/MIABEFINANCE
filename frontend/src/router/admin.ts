import { Authority } from '@/shared/security/authority';

const UserManagementComponent = () => import('@/admin/user-management/user-management.vue');
const UserManagementViewComponent = () => import('@/admin/user-management/user-management-view.vue');
const UserManagementEditComponent = () => import('@/admin/user-management/user-management-edit.vue');

export default [
  {
    path: '/admin/user-management',
    name: 'User',
    component: UserManagementComponent,
    meta: { authorities: [Authority.ADMIN] },
  },
  {
    path: '/admin/user-management/new',
    name: 'UserCreate',
    component: UserManagementEditComponent,
    meta: { authorities: [Authority.ADMIN] },
  },
  {
    path: '/admin/user-management/:userId/edit',
    name: 'UserEdit',
    component: UserManagementEditComponent,
    meta: { authorities: [Authority.ADMIN] },
  },
  {
    path: '/admin/user-management/:userId/view',
    name: 'UserView',
    component: UserManagementViewComponent,
    meta: { authorities: [Authority.ADMIN] },
  },
];
