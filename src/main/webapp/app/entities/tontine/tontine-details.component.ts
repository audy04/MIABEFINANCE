import { type Ref, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';

import TontineService from './tontine.service';
import { type ITontine } from '@/shared/model/tontine.model';
import { useAlertService } from '@/shared/alert/alert.service';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'TontineDetails',
  setup() {
    const tontineService = inject('tontineService', () => new TontineService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);
    const tontine: Ref<ITontine> = ref({});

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

    return {
      alertService,
      tontine,

      previousState,
      t$: useI18n().t,
    };
  },
});
