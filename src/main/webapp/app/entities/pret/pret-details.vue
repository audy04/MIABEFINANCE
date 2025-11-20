<template>
  <div class="page-container">
    <SidebarAgent />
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
                  Détails de la demande de prêt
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

        <!-- Message/Justification de l'agent -->
        <div v-if="pret.justification" class="card main-card mb-4">
          <div class="card-header bg-info text-white">
            <h4 class="mb-0">
              <font-awesome-icon icon="comment" class="mr-2"></font-awesome-icon>
              {{ pret.statut === 'APPROUVE' ? 'Message de rendez-vous' : 'Justification du rejet' }}
            </h4>
          </div>
          <div class="card-body">
            <p class="mb-0" style="white-space: pre-line">{{ pret.justification }}</p>
          </div>
        </div>

        <!-- Informations générales -->
        <div class="card main-card mb-4">
          <div class="card-header bg-light">
            <h4 class="mb-0">
              <font-awesome-icon icon="info-circle" class="mr-2"></font-awesome-icon>
              Informations générales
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

                  <dt class="col-sm-5">Taux d'intérêt :</dt>
                  <dd class="col-sm-7">{{ pret.tauxInteret }}%</dd>
                </dl>
              </div>
              <div class="col-md-6">
                <dl class="row">
                  <dt class="col-sm-5">Date de demande :</dt>
                  <dd class="col-sm-7">{{ formatDate(pret.datedemande) }}</dd>

                  <dt class="col-sm-5">Date d'approbation :</dt>
                  <dd class="col-sm-7">{{ formatDate(pret.dateApproval) }}</dd>

                  <dt class="col-sm-5">Client :</dt>
                  <dd class="col-sm-7">
                    <router-link v-if="pret.client" :to="{ name: 'ClientView', params: { clientId: pret.client.id } }">
                      {{ pret.client.nom }} {{ pret.client.prenoms }}
                    </router-link>
                  </dd>

                  <dt class="col-sm-5">Agent :</dt>
                  <dd class="col-sm-7">
                    <router-link v-if="pret.agent" :to="{ name: 'AgentView', params: { agentId: pret.agent.id } }">
                      {{ pret.agent.nom }} {{ pret.agent.prenoms }}
                    </router-link>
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
              <h5 class="text-muted mb-2">Plan de remboursement :</h5>
              <p class="border p-3 bg-light rounded">{{ pret.planRemboursement }}</p>
            </div>
            <div v-if="pret.collateral" class="mt-3">
              <h5 class="text-muted mb-2">Collatéral :</h5>
              <p class="border p-3 bg-light rounded">{{ pret.collateral }}</p>
            </div>
          </div>
        </div>

        <!-- Documents d'identité -->
        <div class="card main-card mb-4">
          <div class="card-header bg-light">
            <h4 class="mb-0">
              <font-awesome-icon icon="id-card" class="mr-2"></font-awesome-icon>
              Documents d'identité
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
            <div v-if="!pret.pieceIdentite && !pret.photoIdentite" class="text-center text-muted py-4">
              <font-awesome-icon icon="folder-open" size="3x" class="mb-2"></font-awesome-icon>
              <p>Aucun document d'identité fourni</p>
            </div>
          </div>
        </div>

        <!-- Informations professionnelles -->
        <div class="card main-card mb-4">
          <div class="card-header bg-light">
            <h4 class="mb-0">
              <font-awesome-icon icon="briefcase" class="mr-2"></font-awesome-icon>
              Informations professionnelles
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
            <div class="row mt-3">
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

        <!-- Garants -->
        <div class="card main-card mb-4" v-if="pret.nomGarant1 || pret.nomGarant2">
          <div class="card-header bg-light">
            <h4 class="mb-0">
              <font-awesome-icon icon="users" class="mr-2"></font-awesome-icon>
              Informations sur les garants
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
            <div class="d-flex justify-content-between">
              <button type="button" @click="previousState()" class="btn btn-secondary">
                <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;Retour
              </button>
              <div>
                <!-- Les agents ne peuvent pas modifier, seulement approuver/rejeter -->
                <router-link
                  v-if="pret.id && !isAgent"
                  :to="{ name: 'PretEdit', params: { pretId: pret.id } }"
                  custom
                  v-slot="{ navigate }"
                >
                  <button @click="navigate" class="btn btn-primary mr-2">
                    <font-awesome-icon icon="pencil-alt"></font-awesome-icon>&nbsp;Modifier
                  </button>
                </router-link>
                <button v-if="pret.statut === 'EN_ATTENTE'" class="btn btn-success mr-2" @click="openApprovalModal">
                  <font-awesome-icon icon="check"></font-awesome-icon>&nbsp;Approuver
                </button>
                <button v-if="pret.statut === 'EN_ATTENTE'" class="btn btn-danger" @click="openRejectModal">
                  <font-awesome-icon icon="times"></font-awesome-icon>&nbsp;Rejeter
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal pour afficher les images en grand -->
      <b-modal ref="imageModal" size="xl" hide-footer title="Document">
        <img :src="selectedImage" class="img-fluid" alt="Document" />
      </b-modal>

      <!-- Modal d'approbation -->
      <b-modal
        ref="approvalModal"
        title="Approuver la demande de prêt"
        size="lg"
        @ok="approuverPret"
        ok-title="Approuver"
        ok-variant="success"
        cancel-title="Annuler"
      >
        <div class="form-group">
          <label for="appointmentMessage" class="font-weight-bold">Message de rendez-vous au client :</label>
          <p class="text-muted small">Donnez rendez-vous au client pour finaliser la demande (suggéré : dans une semaine)</p>
          <textarea
            id="appointmentMessage"
            v-model="appointmentMessage"
            class="form-control"
            rows="6"
            placeholder="Bonjour,&#10;&#10;Votre demande de prêt a été approuvée. Nous vous invitons à venir à notre agence le [DATE] à [HEURE] pour finaliser votre dossier.&#10;&#10;Merci de vous munir de vos documents originaux.&#10;&#10;Cordialement,"
            required
          ></textarea>
          <small class="form-text text-danger" v-if="showAppointmentError">Le message de rendez-vous est obligatoire</small>
        </div>
        <div class="alert alert-info mt-3">
          <font-awesome-icon icon="info-circle" class="mr-2"></font-awesome-icon>
          <strong>Note :</strong> Le client recevra ce message et pourra consulter les détails de son rendez-vous.
        </div>
      </b-modal>

      <!-- Modal de rejet -->
      <b-modal
        ref="rejectModal"
        title="Rejeter la demande de prêt"
        size="lg"
        @ok="rejeterPret"
        ok-title="Rejeter"
        ok-variant="danger"
        cancel-title="Annuler"
      >
        <div class="form-group">
          <label for="rejectReason" class="font-weight-bold">Justification du rejet :</label>
          <p class="text-muted small">Veuillez expliquer au client pourquoi sa demande a été rejetée</p>
          <textarea
            id="rejectReason"
            v-model="rejectReason"
            class="form-control"
            rows="6"
            placeholder="Exemple : Revenus insuffisants, documents manquants, garanties insuffisantes, etc."
            required
          ></textarea>
          <small class="form-text text-danger" v-if="showRejectError">La justification du rejet est obligatoire</small>
        </div>
        <div class="alert alert-warning mt-3">
          <font-awesome-icon icon="exclamation-triangle" class="mr-2"></font-awesome-icon>
          <strong>Attention :</strong> Cette action est définitive et le client sera informé de votre décision.
        </div>
      </b-modal>
    </div>
  </div>
</template>

<script lang="ts" src="./pret-details.component.ts"></script>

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
  max-width: 1400px;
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
