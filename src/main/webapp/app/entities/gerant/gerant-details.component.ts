import { type Ref, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';

import GerantService from './gerant.service';
import { type IGerant } from '@/shared/model/gerant.model';
import { useAlertService } from '@/shared/alert/alert.service';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'GerantDetails',
  setup() {
    const gerantService = inject('gerantService', () => new GerantService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);
    const gerant: Ref<IGerant> = ref({});

    const retrieveGerant = async gerantId => {
      try {
        const res = await gerantService().find(gerantId);
        gerant.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    if (route.params?.gerantId) {
      retrieveGerant(route.params.gerantId);
    }

    return {
      alertService,
      gerant,

      previousState,
      t$: useI18n().t,
    };
  },
});
