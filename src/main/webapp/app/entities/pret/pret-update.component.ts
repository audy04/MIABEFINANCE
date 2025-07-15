import { type Ref, computed, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import { useVuelidate } from '@vuelidate/core';

import PretService from './pret.service';
import { useValidation } from '@/shared/composables';
import { useAlertService } from '@/shared/alert/alert.service';

import ClientService from '@/entities/client/client.service';
import { type IClient } from '@/shared/model/client.model';
import AgentService from '@/entities/agent/agent.service';
import { type IAgent } from '@/shared/model/agent.model';
import { type IPret, Pret } from '@/shared/model/pret.model';
import { StatutPret } from '@/shared/model/enumerations/statut-pret.model';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'PretUpdate',
  setup() {
    const pretService = inject('pretService', () => new PretService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const pret: Ref<IPret> = ref(new Pret());

    const clientService = inject('clientService', () => new ClientService());

    const clients: Ref<IClient[]> = ref([]);

    const agentService = inject('agentService', () => new AgentService());

    const agents: Ref<IAgent[]> = ref([]);
    const statutPretValues: Ref<string[]> = ref(Object.keys(StatutPret));
    const isSaving = ref(false);
    const currentLanguage = inject('currentLanguage', () => computed(() => navigator.language ?? 'fr'), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);

    const retrievePret = async pretId => {
      try {
        const res = await pretService().find(pretId);
        pret.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    if (route.params?.pretId) {
      retrievePret(route.params.pretId);
    }

    const initRelationships = () => {
      clientService()
        .retrieve()
        .then(res => {
          clients.value = res.data;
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
      montant: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      datedemande: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      dateApproval: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      tauxInteret: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      duree: {
        required: validations.required(t$('entity.validation.required').toString()),
        integer: validations.integer(t$('entity.validation.number').toString()),
        min: validations.minValue(t$('entity.validation.min', { min: 1 }).toString(), 1),
      },
      raison: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      garanties: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      statut: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      reference: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      client: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      agent: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      transactions: {},
    };
    const v$ = useVuelidate(validationRules, pret as any);
    v$.value.$validate();

    return {
      pretService,
      alertService,
      pret,
      previousState,
      statutPretValues,
      isSaving,
      currentLanguage,
      clients,
      agents,
      v$,
      t$,
    };
  },
  created(): void {},
  methods: {
    save(): void {
      this.isSaving = true;
      if (this.pret.id) {
        this.pretService()
          .update(this.pret)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showInfo(this.t$('miabefinanceApp.pret.updated', { param: param.id }));
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      } else {
        this.pretService()
          .create(this.pret)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showSuccess(this.t$('miabefinanceApp.pret.created', { param: param.id }).toString());
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      }
    },
  },
});
