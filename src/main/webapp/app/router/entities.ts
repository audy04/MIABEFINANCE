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
const PretDetailsClient = () => import('@/entities/pret/pret-details-client.vue');
const MesPretsClient = () => import('@/entities/pret/mes-prets-client.vue');

const Tontine = () => import('@/entities/tontine/tontine.vue');
const TontineUpdate = () => import('@/entities/tontine/tontine-update.vue');
const TontineDetails = () => import('@/entities/tontine/tontine-details.vue');
const MesTontinesClient = () => import('@/entities/tontine/mes-tontines-client.vue');
const TontinesDisponiblesClient = () => import('@/entities/tontine/tontines-disponibles-client.vue');

const DemandeAdhesion = () => import('@/entities/demande-adhesion/demande-adhesion.vue');
const DemandeAdhesionDetails = () => import('@/entities/demande-adhesion/demande-adhesion-details.vue');
const MesDemandesAdhesionClient = () => import('@/entities/demande-adhesion/mes-demandes-adhesion-client.vue');

const DemandesSuppressionGerant = () => import('@/entities/demandes-suppression/demandes-suppression-gerant.vue');

const DepotPaiement = () => import('@/entities/paiement/depot-paiement.vue');
const HistoriquePaiements = () => import('@/entities/paiement/historique-paiements.vue');
const PaiementSucces = () => import('@/entities/paiement/paiement-succes.vue');

// jhipster-needle-add-entity-to-router-import - JHipster will import entities to the router here

export default {
  path: '/',
  component: Entities,
  children: [
    {
      path: 'agence',
      name: 'Agence',
      component: Agence,
      meta: { authorities: [Authority.GERANT] },
    },
    {
      path: 'agence/new',
      name: 'AgenceCreate',
      component: AgenceUpdate,
      meta: { authorities: [Authority.GERANT] },
    },
    {
      path: 'agence/:agenceId/edit',
      name: 'AgenceEdit',
      component: AgenceUpdate,
      meta: { authorities: [Authority.GERANT] },
    },
    {
      path: 'agence/:agenceId/view',
      name: 'AgenceView',
      component: AgenceDetails,
      meta: { authorities: [Authority.GERANT] },
    },
    {
      path: 'client',
      name: 'Client',
      component: Client,
      meta: { authorities: [Authority.AGENT, Authority.GERANT] },
    },
    {
      path: 'client/new',
      name: 'ClientCreate',
      component: ClientUpdate,
      meta: { authorities: [Authority.AGENT] },
    },
    {
      path: 'client/:clientId/edit',
      name: 'ClientEdit',
      component: ClientUpdate,
      meta: { authorities: [Authority.AGENT] },
    },
    {
      path: 'client/:clientId/view',
      name: 'ClientView',
      component: ClientDetails,
      meta: { authorities: [Authority.AGENT, Authority.GERANT] },
    },
    {
      path: 'agent',
      name: 'Agent',
      component: Agent,
      meta: { authorities: [Authority.GERANT] },
    },
    {
      path: 'agent/new',
      name: 'AgentCreate',
      component: AgentUpdate,
      meta: { authorities: [Authority.GERANT] },
    },
    {
      path: 'agent/:agentId/edit',
      name: 'AgentEdit',
      component: AgentUpdate,
      meta: { authorities: [Authority.GERANT] },
    },
    {
      path: 'agent/:agentId/view',
      name: 'AgentView',
      component: AgentDetails,
      meta: { authorities: [Authority.GERANT] },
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
      meta: { authorities: [Authority.ADMIN] },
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
      meta: { authorities: [Authority.CLIENT, Authority.AGENT, Authority.GERANT] },
    },
    {
      path: 'transaction/new',
      name: 'TransactionCreate',
      component: TransactionUpdate,
      meta: { authorities: [Authority.CLIENT] },
    },
    {
      path: 'transaction/:transactionId/edit',
      name: 'TransactionEdit',
      component: TransactionUpdate,
      meta: { authorities: [Authority.ADMIN] },
    },
    {
      path: 'transaction/:transactionId/view',
      name: 'TransactionView',
      component: TransactionDetails,
      meta: { authorities: [Authority.CLIENT, Authority.AGENT] },
    },
    {
      path: 'pret',
      name: 'Pret',
      component: Pret,
      meta: { authorities: [Authority.AGENT] },
    },
    {
      path: 'pret/new',
      name: 'PretCreate',
      component: PretUpdate,
      meta: { authorities: [Authority.AGENT, Authority.CLIENT] },
    },
    {
      path: 'pret/:pretId/edit',
      name: 'PretEdit',
      component: PretUpdate,
      meta: { authorities: [Authority.ADMIN] }, // Seul l'admin peut modifier (pas l'agent)
    },
    {
      path: 'pret/:pretId/view',
      name: 'PretView',
      component: PretDetails,
      meta: { authorities: [Authority.AGENT] },
    },
    {
      path: 'pret/:pretId/view-client',
      name: 'PretViewClient',
      component: PretDetailsClient,
      meta: { authorities: [Authority.CLIENT] },
    },
    {
      path: 'mes-prets',
      name: 'MesPretsClient',
      component: MesPretsClient,
      meta: { authorities: [Authority.CLIENT] },
    },
    {
      path: 'tontine',
      name: 'Tontine',
      component: Tontine,
      meta: { authorities: [Authority.AGENT, Authority.GERANT] },
    },
    {
      path: 'tontine/new',
      name: 'TontineCreate',
      component: TontineUpdate,
      meta: { authorities: [Authority.AGENT] },
    },
    {
      path: 'tontine/:tontineId/edit',
      name: 'TontineEdit',
      component: TontineUpdate,
      meta: { authorities: [Authority.AGENT] },
    },
    {
      path: 'tontine/:tontineId/view',
      name: 'TontineView',
      component: TontineDetails,
      meta: { authorities: [Authority.CLIENT, Authority.GERANT, Authority.AGENT] },
    },
    {
      path: 'mes-tontines',
      name: 'MesTontinesClient',
      component: MesTontinesClient,
      meta: { authorities: [Authority.CLIENT] },
    },
    {
      path: 'tontines-disponibles',
      name: 'TontinesDisponiblesClient',
      component: TontinesDisponiblesClient,
      meta: { authorities: [Authority.CLIENT] },
    },
    {
      path: 'demande-adhesion',
      name: 'DemandeAdhesion',
      component: DemandeAdhesion,
      meta: { authorities: [Authority.AGENT, Authority.GERANT] },
    },
    {
      path: 'demande-adhesion/:demandeAdhesionId/view',
      name: 'DemandeAdhesionView',
      component: DemandeAdhesionDetails,
      meta: { authorities: [Authority.AGENT, Authority.GERANT] },
    },
    {
      path: 'mes-demandes-adhesion',
      name: 'MesDemandesAdhesionClient',
      component: MesDemandesAdhesionClient,
      meta: { authorities: [Authority.CLIENT] },
    },
    {
      path: 'paiements/depot',
      name: 'DepotPaiement',
      component: DepotPaiement,
      meta: { authorities: [Authority.CLIENT] },
    },
    {
      path: 'paiements/historique',
      name: 'HistoriquePaiements',
      component: HistoriquePaiements,
      meta: { authorities: [Authority.CLIENT, Authority.AGENT, Authority.GERANT] },
    },
    {
      path: 'paiement-succes',
      name: 'PaiementSucces',
      component: PaiementSucces,
      // Route publique - pas d'authentification requise
    },
    {
      path: 'demandes-suppression',
      name: 'DemandesSuppressionGerant',
      component: DemandesSuppressionGerant,
      meta: { authorities: [Authority.GERANT] },
    },
    // jhipster-needle-add-entity-to-router - JHipster will add entities to the router here
  ],
};
