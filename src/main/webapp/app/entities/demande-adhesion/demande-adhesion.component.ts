import { type Ref, defineComponent, inject, onMounted, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import DemandeAdhesionService from './demande-adhesion.service';
import { useDateFormat } from '@/shared/composables';
import { type IDemandeAdhesion } from '@/shared/model/demande-adhesion.model';
import useDataUtils from '@/shared/data/data-utils.service';
import { useAlertService } from '@/shared/alert/alert.service';

export default defineComponent({
  name: 'DemandeAdhesion',
  setup() {
    const dateFormat = useDateFormat();
    const dataUtils = useDataUtils();
    const demandeAdhesionService = inject('demandeAdhesionService', () => new DemandeAdhesionService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const itemsPerPage = ref(20);
    const queryCount: Ref<number> = ref(null);
    const page: Ref<number> = ref(1);
    const propOrder = ref('id');
    const reverse = ref(false);
    const totalItems = ref(0);
    const isFetching = ref(false);

    const demandes: Ref<IDemandeAdhesion[]> = ref([]);
    const removeId: Ref<number> = ref(null);
    const removeEntity = ref<any>(null);
    const selectedStatut = ref('');

    const loadAll = async () => {
      isFetching.value = true;
      try {
        const paginationQuery = {
          page: page.value - 1,
          size: itemsPerPage.value,
          sort: sort(),
        };

        let response;
        if (selectedStatut.value) {
          response = await demandeAdhesionService().retrieve({
            ...paginationQuery,
            'statut.equals': selectedStatut.value,
          });
        } else {
          response = await demandeAdhesionService().retrieve(paginationQuery);
        }

        totalItems.value = Number(response.headers['x-total-count']);
        queryCount.value = totalItems.value;
        demandes.value = response.data;
      } catch (err) {
        alertService.showHttpError(err.response);
      } finally {
        isFetching.value = false;
      }
    };

    const handleSyncList = () => {
      loadAll();
    };

    onMounted(async () => {
      await loadAll();
    });

    const sort = (): Array<string> => {
      const result = [`${propOrder.value},${reverse.value ? 'desc' : 'asc'}`];
      if (propOrder.value !== 'id') {
        result.push('id');
      }
      return result;
    };

    const changeOrder = (newOrder: string) => {
      if (propOrder.value === newOrder) {
        reverse.value = !reverse.value;
      } else {
        reverse.value = false;
      }
      propOrder.value = newOrder;
    };

    watch([page, propOrder, reverse], async () => {
      await loadAll();
    });

    const prepareRemove = (instance: IDemandeAdhesion) => {
      removeId.value = instance.id;
      removeEntity.value.show();
    };

    const removeDemande = async () => {
      try {
        await demandeAdhesionService().delete(removeId.value);
        alertService.showInfo(`Demande d'adhésion ${removeId.value} supprimée.`);
        removeId.value = null;
        await loadAll();
        closeDialog();
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    const closeDialog = () => {
      removeEntity.value.hide();
    };

    const formatDate = (date: string) => {
      if (!date) return '-';
      const options: Intl.DateTimeFormatOptions = { day: 'numeric', month: 'short', year: 'numeric' };
      return new Date(date).toLocaleDateString('fr-FR', options);
    };

    const formatStatut = (statut: string) => {
      const mapping: Record<string, string> = {
        EN_ATTENTE: 'En attente',
        APPROUVEE: 'Approuvée',
        REJETEE: 'Rejetée',
      };
      return mapping[statut] || statut;
    };

    const getStatutVariant = (statut: string) => {
      const variants: Record<string, string> = {
        EN_ATTENTE: 'warning',
        APPROUVEE: 'success',
        REJETEE: 'danger',
      };
      return variants[statut] || 'secondary';
    };

    const filterByStatut = () => {
      page.value = 1;
      loadAll();
    };

    return {
      demandes,
      handleSyncList,
      isFetching,
      loadAll,
      removeId,
      removeEntity,
      prepareRemove,
      closeDialog,
      removeDemande,
      itemsPerPage,
      queryCount,
      page,
      propOrder,
      reverse,
      totalItems,
      changeOrder,
      formatDate,
      formatStatut,
      getStatutVariant,
      selectedStatut,
      filterByStatut,
      ...dateFormat,
      ...dataUtils,
    };
  },
});
