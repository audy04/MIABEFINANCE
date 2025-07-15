import { type Ref, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';

import PretService from './pret.service';
import { type IPret } from '@/shared/model/pret.model';
import { useAlertService } from '@/shared/alert/alert.service';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'PretDetails',
  setup() {
    const pretService = inject('pretService', () => new PretService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);
    const pret: Ref<IPret> = ref({});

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

    return {
      alertService,
      pret,

      previousState,
      t$: useI18n().t,
    };
  },
});
