import { type Ref, computed, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import { useVuelidate } from '@vuelidate/core';

import TransactionService from './transaction.service';
import { useValidation } from '@/shared/composables';
import { useAlertService } from '@/shared/alert/alert.service';

import ClientService from '@/entities/client/client.service';
import { type IClient } from '@/shared/model/client.model';
import TontineService from '@/entities/tontine/tontine.service';
import { type ITontine } from '@/shared/model/tontine.model';
import PretService from '@/entities/pret/pret.service';
import { type IPret } from '@/shared/model/pret.model';
import { type ITransaction, Transaction } from '@/shared/model/transaction.model';
import { TransactionType } from '@/shared/model/enumerations/transaction-type.model';
import { StatutTransaction } from '@/shared/model/enumerations/statut-transaction.model';
import { ModePaiement } from '@/shared/model/enumerations/mode-paiement.model';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'TransactionUpdate',
  setup() {
    const transactionService = inject('transactionService', () => new TransactionService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const transaction: Ref<ITransaction> = ref(new Transaction());

    const clientService = inject('clientService', () => new ClientService());

    const clients: Ref<IClient[]> = ref([]);

    const tontineService = inject('tontineService', () => new TontineService());

    const tontines: Ref<ITontine[]> = ref([]);

    const pretService = inject('pretService', () => new PretService());

    const prets: Ref<IPret[]> = ref([]);
    const transactionTypeValues: Ref<string[]> = ref(Object.keys(TransactionType));
    const statutTransactionValues: Ref<string[]> = ref(Object.keys(StatutTransaction));
    const modePaiementValues: Ref<string[]> = ref(Object.keys(ModePaiement));
    const isSaving = ref(false);
    const currentLanguage = inject('currentLanguage', () => computed(() => navigator.language ?? 'fr'), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);

    const retrieveTransaction = async transactionId => {
      try {
        const res = await transactionService().find(transactionId);
        transaction.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    if (route.params?.transactionId) {
      retrieveTransaction(route.params.transactionId);
    }

    const initRelationships = () => {
      clientService()
        .retrieve()
        .then(res => {
          clients.value = res.data;
        });
      tontineService()
        .retrieve()
        .then(res => {
          tontines.value = res.data;
        });
      pretService()
        .retrieve()
        .then(res => {
          prets.value = res.data;
        });
    };

    initRelationships();

    const { t: t$ } = useI18n();
    const validations = useValidation();
    const validationRules = {
      montant: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      dateTransaction: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      typeTransaction: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      statut: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      frais: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      reference: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      modePaiement: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      client: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      tontine: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      pret: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
    };
    const v$ = useVuelidate(validationRules, transaction as any);
    v$.value.$validate();

    return {
      transactionService,
      alertService,
      transaction,
      previousState,
      transactionTypeValues,
      statutTransactionValues,
      modePaiementValues,
      isSaving,
      currentLanguage,
      clients,
      tontines,
      prets,
      v$,
      t$,
    };
  },
  created(): void {},
  methods: {
    save(): void {
      this.isSaving = true;
      if (this.transaction.id) {
        this.transactionService()
          .update(this.transaction)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showInfo(this.t$('miabefinanceApp.transaction.updated', { param: param.id }));
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      } else {
        this.transactionService()
          .create(this.transaction)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showSuccess(this.t$('miabefinanceApp.transaction.created', { param: param.id }).toString());
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      }
    },
  },
});
