import { type Ref, computed, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import { useVuelidate } from '@vuelidate/core';

import ClientService from './client.service';
import { useValidation } from '@/shared/composables';
import { useAlertService } from '@/shared/alert/alert.service';

import UserService from '@/entities/user/user.service';
import TontineService from '@/entities/tontine/tontine.service';
import { type ITontine } from '@/shared/model/tontine.model';
import AgentService from '@/entities/agent/agent.service';
import { type IAgent } from '@/shared/model/agent.model';
import { Client, type IClient } from '@/shared/model/client.model';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'ClientUpdate',
  setup() {
    const clientService = inject('clientService', () => new ClientService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const client: Ref<IClient> = ref(new Client());
    const userService = inject('userService', () => new UserService());
    const users: Ref<Array<any>> = ref([]);

    const tontineService = inject('tontineService', () => new TontineService());

    const tontines: Ref<ITontine[]> = ref([]);

    const agentService = inject('agentService', () => new AgentService());

    const agents: Ref<IAgent[]> = ref([]);
    const isSaving = ref(false);
    const currentLanguage = inject('currentLanguage', () => computed(() => navigator.language ?? 'fr'), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);

    const retrieveClient = async clientId => {
      try {
        const res = await clientService().find(clientId);
        client.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    if (route.params?.clientId) {
      retrieveClient(route.params.clientId);
    }

    const initRelationships = () => {
      userService()
        .retrieve()
        .then(res => {
          users.value = res.data;
        });
      tontineService()
        .retrieve()
        .then(res => {
          tontines.value = res.data;
        });
      agentService()
        .retrieve()
        .then(res => {
          agents.value = res.data;
        });
    };

    initRelationships();

    const { t: t$ } = useI18n();
    const validations = useValidation();
    const validationRules = {
      nom: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      prenoms: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      telephone: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      email: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      solde: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      adresse: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      user: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      tontines: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      prets: {},
      transactions: {},
      agent: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
    };
    const v$ = useVuelidate(validationRules, client as any);
    v$.value.$validate();

    return {
      clientService,
      alertService,
      client,
      previousState,
      isSaving,
      currentLanguage,
      users,
      tontines,
      agents,
      v$,
      t$,
    };
  },
  created(): void {
    this.client.tontines = [];
  },
  methods: {
    save(): void {
      this.isSaving = true;
      if (this.client.id) {
        this.clientService()
          .update(this.client)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showInfo(this.t$('miabefinanceApp.client.updated', { param: param.id }));
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      } else {
        this.clientService()
          .create(this.client)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showSuccess(this.t$('miabefinanceApp.client.created', { param: param.id }).toString());
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      }
    },

    getSelected(selectedVals, option, pkField = 'id'): any {
      if (selectedVals) {
        return selectedVals.find(value => option[pkField] === value[pkField]) ?? option;
      }
      return option;
    },
  },
});
