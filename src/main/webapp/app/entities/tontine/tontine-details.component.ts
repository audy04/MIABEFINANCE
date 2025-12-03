import { type Ref, defineComponent, inject, ref, computed } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';

import TontineService from './tontine.service';
import { type ITontine } from '@/shared/model/tontine.model';
import { useAlertService } from '@/shared/alert/alert.service';
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';
import SidebarClient from '@/Sidebar/sidebar-client.vue';
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';
import { useStore } from '@/store';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'TontineDetails',
  components: {
    SidebarAgent,
    SidebarClient,
    SidebarGerant,
  },
  setup() {
    const tontineService = inject('tontineService', () => new TontineService());
    const alertService = inject('alertService', () => useAlertService(), true);
    const store = useStore();

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);
    const tontine: Ref<ITontine> = ref({});

    const isClient = computed(() => {
      return store.account?.authorities?.includes('ROLE_CLIENT') || false;
    });

    const isGerant = computed(() => {
      return store.account?.authorities?.includes('ROLE_GERANT') || false;
    });

    const isAgent = computed(() => {
      return store.account?.authorities?.includes('ROLE_AGENT') || false;
    });

    const retrieveTontine = async tontineId => {
      try {
        const res = await tontineService().find(tontineId);
        tontine.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    const effectuerDepot = () => {
      // Rediriger vers la page de paiement avec l'ID de la tontine et le montant
      router.push({
        name: 'DepotPaiement',
        query: {
          tontineId: tontine.value.id,
          montant: tontine.value.montantCotisation,
        },
      });
    };

    if (route.params?.tontineId) {
      retrieveTontine(route.params.tontineId);
    }

    return {
      alertService,
      tontine,
      isClient,
      isGerant,
      isAgent,
      previousState,
      effectuerDepot,
      t$: useI18n().t,
    };
  },
});
