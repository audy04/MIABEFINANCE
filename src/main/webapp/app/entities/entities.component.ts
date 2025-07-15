import { defineComponent, provide } from 'vue';

import AgenceService from './agence/agence.service';
import ClientService from './client/client.service';
import AgentService from './agent/agent.service';
import GerantService from './gerant/gerant.service';
import TransactionService from './transaction/transaction.service';
import PretService from './pret/pret.service';
import TontineService from './tontine/tontine.service';
import UserService from '@/entities/user/user.service';
// jhipster-needle-add-entity-service-to-entities-component-import - JHipster will import entities services here

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'Entities',
  setup() {
    provide('userService', () => new UserService());
    provide('agenceService', () => new AgenceService());
    provide('clientService', () => new ClientService());
    provide('agentService', () => new AgentService());
    provide('gerantService', () => new GerantService());
    provide('transactionService', () => new TransactionService());
    provide('pretService', () => new PretService());
    provide('tontineService', () => new TontineService());
    // jhipster-needle-add-entity-service-to-entities-component - JHipster will import entities services here
  },
});
