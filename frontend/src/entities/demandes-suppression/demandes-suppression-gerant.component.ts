import { computed, defineComponent, inject, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import DemandeAdhesionService from '../demande-adhesion/demande-adhesion.service';
import TontineService from '../tontine/tontine.service';
import { useAlertService } from '@/shared/alert/alert.service';
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';
import { useStore } from '@/store';

export default defineComponent({
  name: 'DemandesSuppressionGerant',
  components: {
    SidebarGerant,
  },
  setup() {
    const demandeAdhesionService = inject('demandeAdhesionService', () => new DemandeAdhesionService());
    const tontineService = inject('tontineService', () => new TontineService());
    const alertService = inject('alertService', () => useAlertService(), true);
    const router = useRouter();
    const store = useStore();

    const activeTab = ref('pending');
    const isFetching = ref(false);
    const demandesEnAttente = ref<any[]>([]);
    const historique = ref<any[]>([]);

    const selectedDemande = ref<any>(null);
    const motifRefus = ref('');
    const approveModal = ref<any>(null);
    const rejectModal = ref<any>(null);

    const isGerant = computed(() => {
      return store.account?.authorities?.includes('ROLE_GERANT') || false;
    });

    const loadAll = async () => {
      isFetching.value = true;
      try {
        // Charger les demandes d'adhésion en attente
        const demandesAdhesionEnAttente = await demandeAdhesionService().getDemandesSuppressionEnAttente();
        const demandesAdhesionFormatted = demandesAdhesionEnAttente.data.map(d => ({
          ...d,
          type: 'DEMANDE_ADHESION',
          nom: d.client ? `${d.client.nom} ${d.client.prenoms}` : 'Demande #' + d.id,
        }));

        // Charger les tontines en attente
        const tontinesEnAttente = await tontineService().getDemandesSuppressionEnAttente();
        const tontinesFormatted = tontinesEnAttente.data.map(t => ({
          ...t,
          type: 'TONTINE',
          nom: t.nom,
        }));

        demandesEnAttente.value = [...demandesAdhesionFormatted, ...tontinesFormatted];

        // Charger l'historique
        const demandesAdhesionHistorique = await demandeAdhesionService().getHistoriqueSuppression();
        const demandesAdhesionHistoriqueFormatted = demandesAdhesionHistorique.data.map(d => ({
          ...d,
          type: 'DEMANDE_ADHESION',
          nom: d.client ? `${d.client.nom} ${d.client.prenoms}` : 'Demande #' + d.id,
        }));

        const tontinesHistorique = await tontineService().getHistoriqueSuppression();
        const tontinesHistoriqueFormatted = tontinesHistorique.data.map(t => ({
          ...t,
          type: 'TONTINE',
          nom: t.nom,
        }));

        historique.value = [...demandesAdhesionHistoriqueFormatted, ...tontinesHistoriqueFormatted];
      } catch (err) {
        alertService.showHttpError(err.response);
      } finally {
        isFetching.value = false;
      }
    };

    onMounted(async () => {
      if (!isGerant.value) {
        alertService.showError('Accès refusé : Réservé aux gérants uniquement');
        router.push('/');
        return;
      }
      await loadAll();
    });

    const prepareApprove = (demande: any) => {
      selectedDemande.value = demande;
      approveModal.value.show();
    };

    const approveDeletion = async () => {
      try {
        if (selectedDemande.value.type === 'DEMANDE_ADHESION') {
          await demandeAdhesionService().approveDeletion(selectedDemande.value.id);
        } else {
          await tontineService().approveDeletion(selectedDemande.value.id);
        }
        alertService.showSuccess('Demande approuvée et entité supprimée.');
        await loadAll();
        closeApproveDialog();
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    const prepareReject = (demande: any) => {
      selectedDemande.value = demande;
      motifRefus.value = '';
      rejectModal.value.show();
    };

    const rejectDeletion = async () => {
      if (!motifRefus.value || motifRefus.value.trim() === '') {
        alertService.showError('Veuillez saisir un motif de refus.');
        return;
      }

      try {
        if (selectedDemande.value.type === 'DEMANDE_ADHESION') {
          await demandeAdhesionService().rejectDeletion(selectedDemande.value.id, motifRefus.value);
        } else {
          await tontineService().rejectDeletion(selectedDemande.value.id, motifRefus.value);
        }
        alertService.showSuccess('Demande refusée.');
        await loadAll();
        closeRejectDialog();
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    const closeApproveDialog = () => {
      approveModal.value.hide();
    };

    const closeRejectDialog = () => {
      rejectModal.value.hide();
    };

    const formatDate = (date: string) => {
      if (!date) return '-';
      const options: Intl.DateTimeFormatOptions = { day: 'numeric', month: 'short', year: 'numeric' };
      return new Date(date).toLocaleDateString('fr-FR', options);
    };

    const formatType = (type: string) => {
      const mapping: Record<string, string> = {
        DEMANDE_ADHESION: 'Demande Adhésion',
        TONTINE: 'Tontine',
      };
      return mapping[type] || type;
    };

    return {
      activeTab,
      isFetching,
      demandesEnAttente,
      historique,
      selectedDemande,
      motifRefus,
      approveModal,
      rejectModal,
      loadAll,
      prepareApprove,
      approveDeletion,
      prepareReject,
      rejectDeletion,
      closeApproveDialog,
      closeRejectDialog,
      formatDate,
      formatType,
      isGerant,
    };
  },
});
