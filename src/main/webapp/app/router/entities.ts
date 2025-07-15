import { Authority } from '@/shared/security/authority';
const Entities = () => import('@/entities/entities.vue');

const Agence = () => import('@/entities/agence/agence.vue');
const AgenceUpdate = () => import('@/entities/agence/agence-update.vue');
const AgenceDetails = () => import('@/entities/agence/agence-details.vue');

const Client = () => import('@/entities/client/client.vue');
const ClientUpdate = () => import('@/entities/client/client-update.vue');
const ClientDetails = () => import('@/entities/client/client-details.vue');

const Agent = () => import('@/entities/agent/agent.vue');
const AgentUpdate = () => import('@/entities/agent/agent-update.vue');
const AgentDetails = () => import('@/entities/agent/agent-details.vue');

const Gerant = () => import('@/entities/gerant/gerant.vue');
const GerantUpdate = () => import('@/entities/gerant/gerant-update.vue');
const GerantDetails = () => import('@/entities/gerant/gerant-details.vue');

const Transaction = () => import('@/entities/transaction/transaction.vue');
const TransactionUpdate = () => import('@/entities/transaction/transaction-update.vue');
const TransactionDetails = () => import('@/entities/transaction/transaction-details.vue');

const Pret = () => import('@/entities/pret/pret.vue');
const PretUpdate = () => import('@/entities/pret/pret-update.vue');
const PretDetails = () => import('@/entities/pret/pret-details.vue');

const Tontine = () => import('@/entities/tontine/tontine.vue');
const TontineUpdate = () => import('@/entities/tontine/tontine-update.vue');
const TontineDetails = () => import('@/entities/tontine/tontine-details.vue');

// jhipster-needle-add-entity-to-router-import - JHipster will import entities to the router here

export default {
  path: '/',
  component: Entities,
  children: [
    {
      path: 'agence',
      name: 'Agence',
      component: Agence,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'agence/new',
      name: 'AgenceCreate',
      component: AgenceUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'agence/:agenceId/edit',
      name: 'AgenceEdit',
      component: AgenceUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'agence/:agenceId/view',
      name: 'AgenceView',
      component: AgenceDetails,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'client',
      name: 'Client',
      component: Client,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'client/new',
      name: 'ClientCreate',
      component: ClientUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'client/:clientId/edit',
      name: 'ClientEdit',
      component: ClientUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'client/:clientId/view',
      name: 'ClientView',
      component: ClientDetails,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'agent',
      name: 'Agent',
      component: Agent,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'agent/new',
      name: 'AgentCreate',
      component: AgentUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'agent/:agentId/edit',
      name: 'AgentEdit',
      component: AgentUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'agent/:agentId/view',
      name: 'AgentView',
      component: AgentDetails,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'gerant',
      name: 'Gerant',
      component: Gerant,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'gerant/new',
      name: 'GerantCreate',
      component: GerantUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'gerant/:gerantId/edit',
      name: 'GerantEdit',
      component: GerantUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'gerant/:gerantId/view',
      name: 'GerantView',
      component: GerantDetails,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'transaction',
      name: 'Transaction',
      component: Transaction,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'transaction/new',
      name: 'TransactionCreate',
      component: TransactionUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'transaction/:transactionId/edit',
      name: 'TransactionEdit',
      component: TransactionUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'transaction/:transactionId/view',
      name: 'TransactionView',
      component: TransactionDetails,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'pret',
      name: 'Pret',
      component: Pret,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'pret/new',
      name: 'PretCreate',
      component: PretUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'pret/:pretId/edit',
      name: 'PretEdit',
      component: PretUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'pret/:pretId/view',
      name: 'PretView',
      component: PretDetails,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'tontine',
      name: 'Tontine',
      component: Tontine,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'tontine/new',
      name: 'TontineCreate',
      component: TontineUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'tontine/:tontineId/edit',
      name: 'TontineEdit',
      component: TontineUpdate,
      meta: { authorities: [Authority.USER] },
    },
    {
      path: 'tontine/:tontineId/view',
      name: 'TontineView',
      component: TontineDetails,
      meta: { authorities: [Authority.USER] },
    },
    // jhipster-needle-add-entity-to-router - JHipster will add entities to the router here
  ],
};
