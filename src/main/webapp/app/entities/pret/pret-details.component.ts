import { type Ref, computed, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';

import PretService from './pret.service';
import { type IPret } from '@/shared/model/pret.model';
import { useAlertService } from '@/shared/alert/alert.service';
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';
import { useStore } from '@/store';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'PretDetails',
  components: {
    SidebarAgent,
  },
  setup() {
    const pretService = inject('pretService', () => new PretService());
    const alertService = inject('alertService', () => useAlertService(), true);
    const store = useStore();

    const route = useRoute();
    const router = useRouter();

    // Vérifier si l'utilisateur est un agent (les agents ne peuvent pas modifier)
    const isAgent = computed(() => {
      return store.account?.authorities?.includes('ROLE_AGENT') || false;
    });

    const previousState = () => router.go(-1);
    const pret: Ref<IPret> = ref({});
    const selectedImage: Ref<string> = ref('');
    const imageModal: Ref<any> = ref(null);
    const approvalModal: Ref<any> = ref(null);
    const rejectModal: Ref<any> = ref(null);

    // Données des modaux
    const appointmentMessage: Ref<string> = ref('');
    const rejectReason: Ref<string> = ref('');
    const showAppointmentError: Ref<boolean> = ref(false);
    const showRejectError: Ref<boolean> = ref(false);

    const retrievePret = async pretId => {
      try {
        const res = await pretService().find(pretId);
        pret.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    const formatCurrency = value => {
      if (!value) return '-';
      return (
        new Intl.NumberFormat('fr-FR', {
          style: 'currency',
          currency: 'XOF',
          maximumFractionDigits: 0,
        })
          .format(value)
          .replace('XOF', '') + ' FCFA'
      );
    };

    const formatDate = dateString => {
      if (!dateString) return '-';
      return new Date(dateString).toLocaleDateString('fr-FR', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
      });
    };

    const openImageModal = (imageUrl: string) => {
      selectedImage.value = imageUrl;
      imageModal.value.show();
    };

    const handleImageError = (event: Event) => {
      const img = event.target as HTMLImageElement;
      console.error("Erreur de chargement de l'image:", img.src);
      img.src =
        'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjE0IiBmaWxsPSIjOTk5IiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+SW1hZ2Ugbm9uIGRpc3BvbmlibGU8L3RleHQ+PC9zdmc+';
      img.style.cursor = 'default';
      alertService.showError("Impossible de charger l'image. Le document n'est peut-être pas au bon format.");
    };

    const isPDF = (base64Data: string): boolean => {
      return base64Data && base64Data.startsWith('data:application/pdf');
    };

    const downloadDocument = (base64Data: string, filename: string) => {
      try {
        // Créer un lien de téléchargement
        const link = document.createElement('a');
        link.href = base64Data;
        link.download = filename;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        alertService.showInfo('Document téléchargé avec succès', { variant: 'success' });
      } catch (error) {
        console.error('Erreur lors du téléchargement:', error);
        alertService.showError('Erreur lors du téléchargement du document');
      }
    };

    const openPDFModal = (pdfData: string) => {
      // Ouvrir le PDF dans un nouvel onglet
      const newWindow = window.open();
      if (newWindow) {
        newWindow.document.write(`
          <html>
            <head>
              <title>Document PDF</title>
              <style>
                body { margin: 0; }
                iframe { border: none; width: 100%; height: 100vh; }
              </style>
            </head>
            <body>
              <iframe src="${pdfData}"></iframe>
            </body>
          </html>
        `);
      }
    };

    const openApprovalModal = () => {
      // Calculer la date dans 7 jours
      const appointmentDate = new Date();
      appointmentDate.setDate(appointmentDate.getDate() + 7);
      const formattedDate = appointmentDate.toLocaleDateString('fr-FR', {
        weekday: 'long',
        year: 'numeric',
        month: 'long',
        day: 'numeric',
      });

      // Pré-remplir le message avec la date calculée
      appointmentMessage.value = `Bonjour ${pret.value.client?.nom || ''} ${pret.value.client?.prenoms || ''},

Nous avons le plaisir de vous informer que votre demande de prêt a été approuvée.

Nous vous invitons à venir à notre agence le ${formattedDate} à 10h00 pour finaliser votre dossier et signer les documents nécessaires.

Merci de vous munir de :
- Vos documents d'identité originaux
- Les documents de vos garants
- Tout autre document mentionné dans votre demande

Cordialement,
${pret.value.agent?.nom || ''} ${pret.value.agent?.prenoms || ''}
Agent - MiabeFinance`;

      showAppointmentError.value = false;
      approvalModal.value.show();
    };

    const openRejectModal = () => {
      rejectReason.value = '';
      showRejectError.value = false;
      rejectModal.value.show();
    };

    const approuverPret = async (bvModalEvent: any) => {
      // Empêcher la fermeture automatique du modal
      bvModalEvent.preventDefault();

      if (!appointmentMessage.value || appointmentMessage.value.trim() === '') {
        showAppointmentError.value = true;
        return;
      }

      showAppointmentError.value = false;

      try {
        // Créer un objet avec tous les champs nécessaires
        const updatedPret = {
          id: pret.value.id,
          montant: pret.value.montant,
          datedemande: pret.value.datedemande,
          dateApproval: new Date().toISOString().split('T')[0],
          tauxInteret: pret.value.tauxInteret,
          duree: pret.value.duree,
          raison: pret.value.raison,
          garanties: pret.value.garanties,
          statut: 'APPROUVE',
          reference: pret.value.reference,
          justification: appointmentMessage.value,
          client: pret.value.client,
          agent: pret.value.agent,
          // Copier tous les autres champs optionnels
          pieceIdentite: pret.value.pieceIdentite,
          photoIdentite: pret.value.photoIdentite,
          planRemboursement: pret.value.planRemboursement,
          profession: pret.value.profession,
          employeur: pret.value.employeur,
          documentProfessionnel: pret.value.documentProfessionnel,
          revenusMensuels: pret.value.revenusMensuels,
          documentsRevenus: pret.value.documentsRevenus,
          autresRevenus: pret.value.autresRevenus,
          nomGarant1: pret.value.nomGarant1,
          photoGarant1: pret.value.photoGarant1,
          cniGarant1: pret.value.cniGarant1,
          telephoneGarant1: pret.value.telephoneGarant1,
          emailGarant1: pret.value.emailGarant1,
          nomGarant2: pret.value.nomGarant2,
          photoGarant2: pret.value.photoGarant2,
          cniGarant2: pret.value.cniGarant2,
          telephoneGarant2: pret.value.telephoneGarant2,
          emailGarant2: pret.value.emailGarant2,
          engagementGarants: pret.value.engagementGarants,
          collateral: pret.value.collateral,
        };

        const result = await pretService().update(updatedPret);
        pret.value = result;

        // Fermer le modal après succès
        approvalModal.value.hide();
        alertService.showInfo('Le prêt a été approuvé avec succès. Le client a été informé du rendez-vous.', { variant: 'success' });
      } catch (error) {
        console.error("Erreur lors de l'approbation:", error);
        alertService.showHttpError(error.response);
      }
    };

    const rejeterPret = async (bvModalEvent: any) => {
      // Empêcher la fermeture automatique du modal
      bvModalEvent.preventDefault();

      if (!rejectReason.value || rejectReason.value.trim() === '') {
        showRejectError.value = true;
        return;
      }

      showRejectError.value = false;

      try {
        // Créer un objet avec tous les champs nécessaires
        const updatedPret = {
          id: pret.value.id,
          montant: pret.value.montant,
          datedemande: pret.value.datedemande,
          dateApproval: pret.value.dateApproval,
          tauxInteret: pret.value.tauxInteret,
          duree: pret.value.duree,
          raison: pret.value.raison,
          garanties: pret.value.garanties,
          statut: 'REJETE',
          reference: pret.value.reference,
          justification: rejectReason.value,
          client: pret.value.client,
          agent: pret.value.agent,
          // Copier tous les autres champs optionnels
          pieceIdentite: pret.value.pieceIdentite,
          photoIdentite: pret.value.photoIdentite,
          planRemboursement: pret.value.planRemboursement,
          profession: pret.value.profession,
          employeur: pret.value.employeur,
          documentProfessionnel: pret.value.documentProfessionnel,
          revenusMensuels: pret.value.revenusMensuels,
          documentsRevenus: pret.value.documentsRevenus,
          autresRevenus: pret.value.autresRevenus,
          nomGarant1: pret.value.nomGarant1,
          photoGarant1: pret.value.photoGarant1,
          cniGarant1: pret.value.cniGarant1,
          telephoneGarant1: pret.value.telephoneGarant1,
          emailGarant1: pret.value.emailGarant1,
          nomGarant2: pret.value.nomGarant2,
          photoGarant2: pret.value.photoGarant2,
          cniGarant2: pret.value.cniGarant2,
          telephoneGarant2: pret.value.telephoneGarant2,
          emailGarant2: pret.value.emailGarant2,
          engagementGarants: pret.value.engagementGarants,
          collateral: pret.value.collateral,
        };

        const result = await pretService().update(updatedPret);
        pret.value = result;

        // Fermer le modal après succès
        rejectModal.value.hide();
        alertService.showInfo('Le prêt a été rejeté. Le client a été informé de la décision.', { variant: 'warning' });
      } catch (error) {
        console.error('Erreur lors du rejet:', error);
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
      formatCurrency,
      formatDate,
      openImageModal,
      handleImageError,
      downloadDocument,
      isPDF,
      openPDFModal,
      selectedImage,
      imageModal,
      approvalModal,
      rejectModal,
      openApprovalModal,
      openRejectModal,
      approuverPret,
      rejeterPret,
      appointmentMessage,
      rejectReason,
      showAppointmentError,
      showRejectError,
      isAgent,
      t$: useI18n().t,
    };
  },
});
