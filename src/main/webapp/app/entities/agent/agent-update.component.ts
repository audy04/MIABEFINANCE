import { type Ref, computed, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import { useVuelidate } from '@vuelidate/core';

import AgentService from './agent.service';
import { useValidation } from '@/shared/composables';
import { useAlertService } from '@/shared/alert/alert.service';

import UserService from '@/entities/user/user.service';
import AgenceService from '@/entities/agence/agence.service';
import { type IAgence } from '@/shared/model/agence.model';
import { Agent, type IAgent } from '@/shared/model/agent.model';
import { SituationMatrimoniale } from '@/shared/model/enumerations/situation-matrimoniale.model';
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';

export default defineComponent({
  components: {
    SidebarGerant,
  },
  compatConfig: { MODE: 3 },
  name: 'AgentUpdate',
  setup() {
    const agentService = inject('agentService', () => new AgentService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const agent: Ref<IAgent> = ref(new Agent());
    const userService = inject('userService', () => new UserService());
    const users: Ref<Array<any>> = ref([]);

    const agenceService = inject('agenceService', () => new AgenceService());

    const agences: Ref<IAgence[]> = ref([]);
    const situationMatrimonialeValues: Ref<string[]> = ref(Object.keys(SituationMatrimoniale));
    const isSaving = ref(false);
    const currentLanguage = inject('currentLanguage', () => computed(() => navigator.language ?? 'fr'), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);

    const retrieveAgent = async agentId => {
      try {
        const res = await agentService().find(agentId);
        agent.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    if (route.params?.agentId) {
      retrieveAgent(route.params.agentId);
    }

    const initRelationships = () => {
      userService()
        .retrieve()
        .then(res => {
          users.value = res.data;
        });
      agenceService()
        .retrieve()
        .then(res => {
          agences.value = res.data;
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
      adresse: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      situationMatrimoniale: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      lieuNaissance: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      dateNaissance: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      user: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      agence: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      prets: {},
      clients: {},
    };
    const v$ = useVuelidate(validationRules, agent as any);
    v$.value.$validate();

    return {
      agentService,
      alertService,
      agent,
      previousState,
      situationMatrimonialeValues,
      isSaving,
      currentLanguage,
      users,
      agences,
      v$,
      t$,
    };
  },
  created(): void {},
  methods: {
    save(): void {
      this.isSaving = true;
      if (this.agent.id) {
        this.agentService()
          .update(this.agent)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showInfo(this.t$('miabefinanceApp.agent.updated', { param: param.id }));
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      } else {
        this.agentService()
          .create(this.agent)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showSuccess(this.t$('miabefinanceApp.agent.created', { param: param.id }).toString());
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      }
    },
  },
});
