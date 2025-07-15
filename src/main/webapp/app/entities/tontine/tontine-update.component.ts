import { type Ref, computed, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import { useVuelidate } from '@vuelidate/core';

import TontineService from './tontine.service';
import { useValidation } from '@/shared/composables';
import { useAlertService } from '@/shared/alert/alert.service';

import AgenceService from '@/entities/agence/agence.service';
import { type IAgence } from '@/shared/model/agence.model';
import ClientService from '@/entities/client/client.service';
import { type IClient } from '@/shared/model/client.model';
import { type ITontine, Tontine } from '@/shared/model/tontine.model';
import { Frequence } from '@/shared/model/enumerations/frequence.model';
import { StatutTontine } from '@/shared/model/enumerations/statut-tontine.model';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'TontineUpdate',
  setup() {
    const tontineService = inject('tontineService', () => new TontineService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const tontine: Ref<ITontine> = ref(new Tontine());

    const agenceService = inject('agenceService', () => new AgenceService());

    const agences: Ref<IAgence[]> = ref([]);

    const clientService = inject('clientService', () => new ClientService());

    const clients: Ref<IClient[]> = ref([]);
    const frequenceValues: Ref<string[]> = ref(Object.keys(Frequence));
    const statutTontineValues: Ref<string[]> = ref(Object.keys(StatutTontine));
    const isSaving = ref(false);
    const currentLanguage = inject('currentLanguage', () => computed(() => navigator.language ?? 'fr'), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);

    const retrieveTontine = async tontineId => {
      try {
        const res = await tontineService().find(tontineId);
        tontine.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    if (route.params?.tontineId) {
      retrieveTontine(route.params.tontineId);
    }

    const initRelationships = () => {
      agenceService()
        .retrieve()
        .then(res => {
          agences.value = res.data;
        });
      clientService()
        .retrieve()
        .then(res => {
          clients.value = res.data;
        });
    };

    initRelationships();

    const { t: t$ } = useI18n();
    const validations = useValidation();
    const validationRules = {
      codeTontine: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      nom: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      description: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      montantCotisation: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      frequence: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      dateDebut: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      dateFin: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      statut: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      agence: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      clients: {},
      transactions: {},
    };
    const v$ = useVuelidate(validationRules, tontine as any);
    v$.value.$validate();

    return {
      tontineService,
      alertService,
      tontine,
      previousState,
      frequenceValues,
      statutTontineValues,
      isSaving,
      currentLanguage,
      agences,
      clients,
      v$,
      t$,
    };
  },
  created(): void {
    this.tontine.clients = [];
  },
  methods: {
    save(): void {
      this.isSaving = true;
      if (this.tontine.id) {
        this.tontineService()
          .update(this.tontine)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showInfo(this.t$('miabefinanceApp.tontine.updated', { param: param.id }));
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      } else {
        this.tontineService()
          .create(this.tontine)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showSuccess(this.t$('miabefinanceApp.tontine.created', { param: param.id }).toString());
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
