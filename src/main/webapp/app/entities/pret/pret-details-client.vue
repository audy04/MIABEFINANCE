<template>
  <div class="page-container">
    <SidebarClient />
    <div class="content-container">
      <div v-if="pret" class="pret-details-container">
        <!-- Header -->
        <div class="card main-card mb-4">
          <div class="card-header bg-primary text-white">
            <div class="d-flex justify-content-between align-items-center">
              <div class="d-flex align-items-center">
                <button class="btn btn-light btn-sm mr-3" @click="previousState()">
                  <font-awesome-icon icon="arrow-left" class="mr-1"></font-awesome-icon>
                  Retour
                </button>
                <h2 class="mb-0">
                  <font-awesome-icon icon="hand-holding-usd" class="mr-2"></font-awesome-icon>
                  Détails de ma demande de prêt
                </h2>
              </div>
              <div>
                <span
                  class="badge badge-lg"
                  :class="{
                    'badge-warning': pret.statut === 'EN_ATTENTE',
                    'badge-success': pret.statut === 'APPROUVE',
                    'badge-danger': pret.statut === 'REJETE',
                    'badge-info': pret.statut === 'EN_COURS',
                    'badge-secondary': pret.statut === 'REMBOURSE',
                  }"
                >
                  {{ t$('miabefinanceApp.StatutPret.' + pret.statut) }}
                </span>
              </div>
            </div>
          </div>
        </div>

        <!-- Message de l'agent (si approuvé ou rejeté) -->
        <div v-if="pret.justification && (pret.statut === 'APPROUVE' || pret.statut === 'REJETE')" class="card main-card mb-4">
          <div class="card-header" :class="pret.statut === 'APPROUVE' ? 'bg-success text-white' : 'bg-danger text-white'">
            <h4 class="mb-0">
              <font-awesome-icon :icon="pret.statut === 'APPROUVE' ? 'check-circle' : 'times-circle'" class="mr-2"></font-awesome-icon>
              {{ pret.statut === 'APPROUVE' ? 'Votre demande est approuvée !' : 'Votre demande a été rejetée' }}
            </h4>
          </div>
          <div class="card-body">
            <div v-if="pret.statut === 'APPROUVE'" class="mb-3">
              <h5 class="text-success mb-3">
                <font-awesome-icon icon="calendar-check" class="mr-2"></font-awesome-icon>
                Information importante
              </h5>
            </div>
            <div v-else class="mb-3">
              <h5 class="text-danger mb-3">
                <font-awesome-icon icon="info-circle" class="mr-2"></font-awesome-icon>
                Raison du rejet
              </h5>
            </div>
            <p class="message-text" style="white-space: pre-line">{{ pret.justification }}</p>
          </div>
        </div>

        <!-- Informations de base -->
        <div class="card main-card mb-4">
          <div class="card-header bg-light">
            <h4 class="mb-0">
              <font-awesome-icon icon="info-circle" class="mr-2"></font-awesome-icon>
              Informations de ma demande
            </h4>
          </div>
          <div class="card-body">
            <div class="row">
              <div class="col-md-6">
                <dl class="row">
                  <dt class="col-sm-5">Référence :</dt>
                  <dd class="col-sm-7">
                    <strong>{{ pret.reference }}</strong>
                  </dd>

                  <dt class="col-sm-5">Montant demandé :</dt>
                  <dd class="col-sm-7">
                    <strong class="text-primary">{{ formatCurrency(pret.montant) }}</strong>
                  </dd>

                  <dt class="col-sm-5">Durée :</dt>
                  <dd class="col-sm-7">{{ pret.duree }} mois</dd>
                </dl>
              </div>
              <div class="col-md-6">
                <dl class="row">
                  <dt class="col-sm-5">Date de demande :</dt>
                  <dd class="col-sm-7">{{ formatDate(pret.datedemande) }}</dd>

                  <dt class="col-sm-5">Statut :</dt>
                  <dd class="col-sm-7">
                    <span
                      class="badge"
                      :class="{
                        'badge-warning': pret.statut === 'EN_ATTENTE',
                        'badge-success': pret.statut === 'APPROUVE',
                        'badge-danger': pret.statut === 'REJETE',
                        'badge-info': pret.statut === 'EN_COURS',
                        'badge-secondary': pret.statut === 'REMBOURSE',
                      }"
                    >
                      {{ t$('miabefinanceApp.StatutPret.' + pret.statut) }}
                    </span>
                  </dd>
                </dl>
              </div>
            </div>
          </div>
        </div>

        <!-- Raison et Garanties -->
        <div class="card main-card mb-4">
          <div class="card-header bg-light">
            <h4 class="mb-0">
              <font-awesome-icon icon="file-alt" class="mr-2"></font-awesome-icon>
              Raison du prêt et garanties
            </h4>
          </div>
          <div class="card-body">
            <div class="row">
              <div class="col-md-6">
                <h5 class="text-muted mb-2">Raison du prêt :</h5>
                <p class="border p-3 bg-light rounded">{{ pret.raison || 'Non spécifié' }}</p>
              </div>
              <div class="col-md-6">
                <h5 class="text-muted mb-2">Garanties proposées :</h5>
                <p class="border p-3 bg-light rounded">{{ pret.garanties || 'Non spécifié' }}</p>
              </div>
            </div>
            <div v-if="pret.planRemboursement" class="mt-3">
              <h5 class="text-muted mb-2">Plan de remboursement proposé :</h5>
              <p class="border p-3 bg-light rounded">{{ pret.planRemboursement }}</p>
            </div>
            <div v-if="pret.collateral" class="mt-3">
              <h5 class="text-muted mb-2">Collatéral :</h5>
              <p class="border p-3 bg-light rounded">{{ pret.collateral }}</p>
            </div>
          </div>
        </div>

        <!-- Documents d'identité fournis -->
        <div class="card main-card mb-4" v-if="pret.pieceIdentite || pret.photoIdentite">
          <div class="card-header bg-light">
            <h4 class="mb-0">
              <font-awesome-icon icon="id-card" class="mr-2"></font-awesome-icon>
              Mes documents d'identité
            </h4>
          </div>
          <div class="card-body">
            <div class="row">
              <div class="col-md-6" v-if="pret.pieceIdentite">
                <h5 class="text-muted mb-3">Pièce d'identité</h5>
                <div class="document-preview">
                  <img
                    :src="pret.pieceIdentite"
                    alt="Pièce d'identité"
                    class="img-fluid rounded shadow-sm"
                    @click="openImageModal(pret.pieceIdentite)"
                    @error="handleImageError($event)"
                    style="cursor: pointer"
                  />
                </div>
                <button
                  class="btn btn-sm btn-outline-primary mt-2 w-100"
                  @click="downloadDocument(pret.pieceIdentite, 'piece_identite_' + pret.reference + '.jpg')"
                >
                  <font-awesome-icon icon="download" class="mr-1"></font-awesome-icon>
                  Télécharger
                </button>
              </div>
              <div class="col-md-6" v-if="pret.photoIdentite">
                <h5 class="text-muted mb-3">Photo d'identité</h5>
                <div class="document-preview">
                  <img
                    :src="pret.photoIdentite"
                    alt="Photo d'identité"
                    class="img-fluid rounded shadow-sm"
                    @click="openImageModal(pret.photoIdentite)"
                    @error="handleImageError($event)"
                    style="cursor: pointer"
                  />
                </div>
                <button
                  class="btn btn-sm btn-outline-primary mt-2 w-100"
                  @click="downloadDocument(pret.photoIdentite, 'photo_identite_' + pret.reference + '.jpg')"
                >
                  <font-awesome-icon icon="download" class="mr-1"></font-awesome-icon>
                  Télécharger
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Informations professionnelles -->
        <div
          class="card main-card mb-4"
          v-if="
            pret.profession ||
            pret.employeur ||
            pret.revenusMensuels ||
            pret.autresRevenus ||
            pret.documentProfessionnel ||
            pret.documentsRevenus
          "
        >
          <div class="card-header bg-light">
            <h4 class="mb-0">
              <font-awesome-icon icon="briefcase" class="mr-2"></font-awesome-icon>
              Mes informations professionnelles
            </h4>
          </div>
          <div class="card-body">
            <div class="row">
              <div class="col-md-6">
                <dl class="row">
                  <dt class="col-sm-5">Profession :</dt>
                  <dd class="col-sm-7">{{ pret.profession || 'Non spécifié' }}</dd>

                  <dt class="col-sm-5">Employeur :</dt>
                  <dd class="col-sm-7">{{ pret.employeur || 'Non spécifié' }}</dd>

                  <dt class="col-sm-5">Revenus mensuels :</dt>
                  <dd class="col-sm-7">
                    <strong v-if="pret.revenusMensuels" class="text-success">{{ formatCurrency(pret.revenusMensuels) }}</strong>
                    <span v-else>Non spécifié</span>
                  </dd>
                </dl>
              </div>
              <div class="col-md-6">
                <h5 class="text-muted mb-2">Autres revenus :</h5>
                <p class="border p-3 bg-light rounded">{{ pret.autresRevenus || 'Non spécifié' }}</p>
              </div>
            </div>

            <!-- Documents professionnels et de revenus -->
            <div class="row mt-3" v-if="pret.documentProfessionnel || pret.documentsRevenus">
              <div class="col-md-6" v-if="pret.documentProfessionnel">
                <h5 class="text-muted mb-3">Document professionnel</h5>
                <div v-if="isPDF(pret.documentProfessionnel)" class="pdf-preview border rounded p-4 text-center bg-light">
                  <font-awesome-icon icon="file-pdf" size="4x" class="text-danger mb-3"></font-awesome-icon>
                  <p class="mb-2">Document PDF</p>
                  <button class="btn btn-sm btn-primary" @click="openPDFModal(pret.documentProfessionnel)">
                    <font-awesome-icon icon="eye" class="mr-1"></font-awesome-icon>
                    Visualiser
                  </button>
                </div>
                <div v-else class="document-preview">
                  <img
                    :src="pret.documentProfessionnel"
                    alt="Document professionnel"
                    class="img-fluid rounded shadow-sm"
                    @click="openImageModal(pret.documentProfessionnel)"
                    @error="handleImageError($event)"
                    style="cursor: pointer"
                  />
                </div>
                <button
                  class="btn btn-sm btn-outline-primary mt-2 w-100"
                  @click="
                    downloadDocument(
                      pret.documentProfessionnel,
                      'document_professionnel_' + pret.reference + (isPDF(pret.documentProfessionnel) ? '.pdf' : '.jpg'),
                    )
                  "
                >
                  <font-awesome-icon icon="download" class="mr-1"></font-awesome-icon>
                  Télécharger
                </button>
              </div>
              <div class="col-md-6" v-if="pret.documentsRevenus">
                <h5 class="text-muted mb-3">Documents de revenus</h5>
                <div v-if="isPDF(pret.documentsRevenus)" class="pdf-preview border rounded p-4 text-center bg-light">
                  <font-awesome-icon icon="file-pdf" size="4x" class="text-danger mb-3"></font-awesome-icon>
                  <p class="mb-2">Document PDF</p>
                  <button class="btn btn-sm btn-primary" @click="openPDFModal(pret.documentsRevenus)">
                    <font-awesome-icon icon="eye" class="mr-1"></font-awesome-icon>
                    Visualiser
                  </button>
                </div>
                <div v-else class="document-preview">
                  <img
                    :src="pret.documentsRevenus"
                    alt="Documents de revenus"
                    class="img-fluid rounded shadow-sm"
                    @click="openImageModal(pret.documentsRevenus)"
                    @error="handleImageError($event)"
                    style="cursor: pointer"
                  />
                </div>
                <button
                  class="btn btn-sm btn-outline-primary mt-2 w-100"
                  @click="
                    downloadDocument(
                      pret.documentsRevenus,
                      'documents_revenus_' + pret.reference + (isPDF(pret.documentsRevenus) ? '.pdf' : '.jpg'),
                    )
                  "
                >
                  <font-awesome-icon icon="download" class="mr-1"></font-awesome-icon>
                  Télécharger
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Mes garants -->
        <div class="card main-card mb-4" v-if="pret.nomGarant1 || pret.nomGarant2">
          <div class="card-header bg-light">
            <h4 class="mb-0">
              <font-awesome-icon icon="users" class="mr-2"></font-awesome-icon>
              Mes garants
            </h4>
          </div>
          <div class="card-body">
            <!-- Garant 1 -->
            <div v-if="pret.nomGarant1" class="garant-section mb-4">
              <h5 class="text-primary mb-3">
                <font-awesome-icon icon="user" class="mr-2"></font-awesome-icon>
                Garant 1
              </h5>
              <div class="row">
                <div class="col-md-6">
                  <dl class="row">
                    <dt class="col-sm-5">Nom :</dt>
                    <dd class="col-sm-7">{{ pret.nomGarant1 }}</dd>

                    <dt class="col-sm-5">Téléphone :</dt>
                    <dd class="col-sm-7">{{ pret.telephoneGarant1 || 'Non spécifié' }}</dd>

                    <dt class="col-sm-5">Email :</dt>
                    <dd class="col-sm-7">{{ pret.emailGarant1 || 'Non spécifié' }}</dd>
                  </dl>
                </div>
                <div class="col-md-6">
                  <div class="row">
                    <div class="col-md-6" v-if="pret.photoGarant1">
                      <h6 class="text-muted mb-2">Photo</h6>
                      <img
                        :src="pret.photoGarant1"
                        alt="Photo garant 1"
                        class="img-thumbnail"
                        @click="openImageModal(pret.photoGarant1)"
                        @error="handleImageError($event)"
                        style="cursor: pointer; max-height: 150px"
                      />
                      <button
                        class="btn btn-sm btn-outline-primary mt-1 w-100"
                        @click="downloadDocument(pret.photoGarant1, 'photo_garant1_' + pret.reference + '.jpg')"
                      >
                        <font-awesome-icon icon="download"></font-awesome-icon>
                      </button>
                    </div>
                    <div class="col-md-6" v-if="pret.cniGarant1">
                      <h6 class="text-muted mb-2">CNI</h6>
                      <img
                        :src="pret.cniGarant1"
                        alt="CNI garant 1"
                        class="img-thumbnail"
                        @click="openImageModal(pret.cniGarant1)"
                        @error="handleImageError($event)"
                        style="cursor: pointer; max-height: 150px"
                      />
                      <button
                        class="btn btn-sm btn-outline-primary mt-1 w-100"
                        @click="downloadDocument(pret.cniGarant1, 'cni_garant1_' + pret.reference + '.jpg')"
                      >
                        <font-awesome-icon icon="download"></font-awesome-icon>
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- Garant 2 -->
            <div v-if="pret.nomGarant2" class="garant-section">
              <h5 class="text-primary mb-3">
                <font-awesome-icon icon="user" class="mr-2"></font-awesome-icon>
                Garant 2
              </h5>
              <div class="row">
                <div class="col-md-6">
                  <dl class="row">
                    <dt class="col-sm-5">Nom :</dt>
                    <dd class="col-sm-7">{{ pret.nomGarant2 }}</dd>

                    <dt class="col-sm-5">Téléphone :</dt>
                    <dd class="col-sm-7">{{ pret.telephoneGarant2 || 'Non spécifié' }}</dd>

                    <dt class="col-sm-5">Email :</dt>
                    <dd class="col-sm-7">{{ pret.emailGarant2 || 'Non spécifié' }}</dd>
                  </dl>
                </div>
                <div class="col-md-6">
                  <div class="row">
                    <div class="col-md-6" v-if="pret.photoGarant2">
                      <h6 class="text-muted mb-2">Photo</h6>
                      <img
                        :src="pret.photoGarant2"
                        alt="Photo garant 2"
                        class="img-thumbnail"
                        @click="openImageModal(pret.photoGarant2)"
                        @error="handleImageError($event)"
                        style="cursor: pointer; max-height: 150px"
                      />
                      <button
                        class="btn btn-sm btn-outline-primary mt-1 w-100"
                        @click="downloadDocument(pret.photoGarant2, 'photo_garant2_' + pret.reference + '.jpg')"
                      >
                        <font-awesome-icon icon="download"></font-awesome-icon>
                      </button>
                    </div>
                    <div class="col-md-6" v-if="pret.cniGarant2">
                      <h6 class="text-muted mb-2">CNI</h6>
                      <img
                        :src="pret.cniGarant2"
                        alt="CNI garant 2"
                        class="img-thumbnail"
                        @click="openImageModal(pret.cniGarant2)"
                        @error="handleImageError($event)"
                        style="cursor: pointer; max-height: 150px"
                      />
                      <button
                        class="btn btn-sm btn-outline-primary mt-1 w-100"
                        @click="downloadDocument(pret.cniGarant2, 'cni_garant2_' + pret.reference + '.jpg')"
                      >
                        <font-awesome-icon icon="download"></font-awesome-icon>
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- Engagement des garants -->
            <div v-if="pret.engagementGarants" class="mt-4">
              <h5 class="text-muted mb-2">Engagement des garants :</h5>
              <p class="border p-3 bg-light rounded">{{ pret.engagementGarants }}</p>
            </div>
          </div>
        </div>

        <!-- Actions -->
        <div class="card main-card">
          <div class="card-body">
            <div class="d-flex justify-content-start">
              <button type="button" @click="previousState()" class="btn btn-secondary">
                <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;Retour
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal pour afficher les images en grand -->
      <b-modal ref="imageModal" size="xl" hide-footer title="Document">
        <img :src="selectedImage" class="img-fluid" alt="Document" />
      </b-modal>
    </div>
  </div>
</template>

<script lang="ts">
import { type Ref, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';

import PretService from './pret.service';
import { type IPret } from '@/shared/model/pret.model';
import { useAlertService } from '@/shared/alert/alert.service';
import SidebarClient from '@/Sidebar/sidebar-client.vue';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'PretDetailsClient',
  components: {
    SidebarClient,
  },
  setup() {
    const pretService = inject('pretService', () => new PretService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);
    const pret: Ref<IPret> = ref({});
    const selectedImage: Ref<string> = ref('');
    const imageModal: Ref<any> = ref(null);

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
      t$: useI18n().t,
    };
  },
});
</script>

<style scoped>
.page-container {
  display: flex;
  min-height: 100vh;
}

.content-container {
  flex: 1;
  padding: 20px;
  background-color: #f8f9fa;
}

.main-card {
  border-radius: 10px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: none;
}

.card-header {
  border-radius: 10px 10px 0 0 !important;
  padding: 15px 20px;
}

.pret-details-container {
  max-width: 1200px;
  margin: 0 auto;
}

.badge-lg {
  font-size: 1.1em;
  padding: 8px 15px;
}

dl {
  margin-bottom: 0;
}

dt {
  font-weight: 600;
  color: #6c757d;
}

dd {
  margin-bottom: 0.5rem;
}

.message-text {
  background-color: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #007bff;
  font-size: 1.05em;
  line-height: 1.6;
}

.document-preview {
  position: relative;
  overflow: hidden;
  border-radius: 8px;
  background-color: #f8f9fa;
}

.document-preview img {
  width: 100%;
  height: auto;
  transition: transform 0.3s ease;
}

.document-preview img:hover {
  transform: scale(1.05);
}

.garant-section {
  border: 1px solid #dee2e6;
  border-radius: 8px;
  padding: 20px;
  background-color: #fafafa;
}

.img-thumbnail {
  border: 2px solid #dee2e6;
  transition: all 0.3s ease;
}

.img-thumbnail:hover {
  border-color: #007bff;
  box-shadow: 0 4px 8px rgba(0, 123, 255, 0.2);
}

@media (max-width: 768px) {
  .content-container {
    padding: 15px;
  }

  .pret-details-container {
    padding: 0;
  }

  .col-md-6 {
    margin-bottom: 15px;
  }
}
</style>
