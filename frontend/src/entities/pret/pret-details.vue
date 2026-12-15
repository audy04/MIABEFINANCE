<template>
  <div class="page-container">
    <SidebarAgent />
    <div class="content-container">
      <div v-if="pret" class="pret-details-container">
        <!-- Header Principal -->
        <div class="page-header">
          <div class="header-content">
            <div class="header-left">
              <button class="btn-back" @click="previousState()">
                <font-awesome-icon icon="arrow-left" class="mr-2"></font-awesome-icon>
                <span>Retour</span>
              </button>
              <div class="header-title">
                <div class="title-icon">
                  <font-awesome-icon icon="hand-holding-usd"></font-awesome-icon>
                </div>
                <h1>Détails de la demande de prêt</h1>
              </div>
            </div>
            <div class="header-right">
              <span
                class="status-badge"
                :class="{
                  'status-warning': pret.statut === 'EN_ATTENTE',
                  'status-success': pret.statut === 'APPROUVE',
                  'status-danger': pret.statut === 'REJETE',
                  'status-info': pret.statut === 'EN_COURS',
                  'status-secondary': pret.statut === 'REMBOURSE',
                }"
              >
                {{ t$('miabefinanceApp.StatutPret.' + pret.statut) }}
              </span>
            </div>
          </div>
        </div>

        <!-- Message/Justification de l'agent -->
        <div v-if="pret.justification" class="info-card mb-4">
          <div class="section-header">
            <div class="section-title">
              <font-awesome-icon icon="comment" class="section-icon"></font-awesome-icon>
              <h3>{{ pret.statut === 'APPROUVE' ? 'Message de rendez-vous' : 'Justification du rejet' }}</h3>
            </div>
          </div>
          <div class="card-content">
            <p class="mb-0" style="white-space: pre-line">{{ pret.justification }}</p>
          </div>
        </div>

        <!-- Informations générales -->
        <div class="info-card mb-4">
          <div class="section-header">
            <div class="section-title">
              <font-awesome-icon icon="info-circle" class="section-icon"></font-awesome-icon>
              <h3>Informations générales</h3>
            </div>
          </div>
          <div class="card-content">
            <div class="row">
              <div class="col-md-6">
                <div class="info-row">
                  <span class="info-label">Référence :</span>
                  <span class="info-value"
                    ><strong>{{ pret.reference }}</strong></span
                  >
                </div>
                <div class="info-row">
                  <span class="info-label">Montant demandé :</span>
                  <span class="info-value text-primary"
                    ><strong>{{ formatCurrency(pret.montant) }}</strong></span
                  >
                </div>
                <div class="info-row">
                  <span class="info-label">Durée :</span>
                  <span class="info-value">{{ pret.duree }} mois</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Taux d'intérêt :</span>
                  <span class="info-value">{{ pret.tauxInteret }}%</span>
                </div>
              </div>
              <div class="col-md-6">
                <div class="info-row">
                  <span class="info-label">Date de demande :</span>
                  <span class="info-value">{{ formatDate(pret.datedemande) }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Date d'approbation :</span>
                  <span class="info-value">{{ formatDate(pret.dateApproval) }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Client :</span>
                  <span class="info-value">
                    <router-link v-if="pret.client" :to="{ name: 'ClientView', params: { clientId: pret.client.id } }" class="link-primary">
                      {{ pret.client.nom }} {{ pret.client.prenoms }}
                    </router-link>
                  </span>
                </div>
                <div class="info-row">
                  <span class="info-label">Agent :</span>
                  <span class="info-value">
                    <router-link v-if="pret.agent" :to="{ name: 'AgentView', params: { agentId: pret.agent.id } }" class="link-primary">
                      {{ pret.agent.nom }} {{ pret.agent.prenoms }}
                    </router-link>
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Raison et Garanties -->
        <div class="info-card mb-4">
          <div class="section-header">
            <div class="section-title">
              <font-awesome-icon icon="file-alt" class="section-icon"></font-awesome-icon>
              <h3>Raison du prêt et garanties</h3>
            </div>
          </div>
          <div class="card-content">
            <div class="row">
              <div class="col-md-6">
                <div class="info-subsection">
                  <h5 class="subsection-title">Raison du prêt :</h5>
                  <p class="subsection-content">{{ pret.raison || 'Non spécifié' }}</p>
                </div>
              </div>
              <div class="col-md-6">
                <div class="info-subsection">
                  <h5 class="subsection-title">Garanties proposées :</h5>
                  <p class="subsection-content">{{ pret.garanties || 'Non spécifié' }}</p>
                </div>
              </div>
            </div>
            <div v-if="pret.planRemboursement" class="info-subsection mt-3">
              <h5 class="subsection-title">Plan de remboursement :</h5>
              <p class="subsection-content">{{ pret.planRemboursement }}</p>
            </div>
            <div v-if="pret.collateral" class="info-subsection mt-3">
              <h5 class="subsection-title">Collatéral :</h5>
              <p class="subsection-content">{{ pret.collateral }}</p>
            </div>
          </div>
        </div>

        <!-- Documents d'identité -->
        <div class="info-card mb-4">
          <div class="section-header">
            <div class="section-title">
              <font-awesome-icon icon="id-card" class="section-icon"></font-awesome-icon>
              <h3>Documents d'identité</h3>
            </div>
          </div>
          <div class="card-content">
            <div class="row">
              <div class="col-md-6" v-if="pret.pieceIdentite">
                <h5 class="subsection-title mb-3">Pièce d'identité</h5>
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
                  class="btn-download mt-2 w-100"
                  @click="downloadDocument(pret.pieceIdentite, 'piece_identite_' + pret.reference + '.jpg')"
                >
                  <font-awesome-icon icon="download" class="mr-1"></font-awesome-icon>
                  Télécharger
                </button>
              </div>
              <div class="col-md-6" v-if="pret.photoIdentite">
                <h5 class="subsection-title mb-3">Photo d'identité</h5>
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
                  class="btn-download mt-2 w-100"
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
        <div class="info-card mb-4">
          <div class="section-header">
            <div class="section-title">
              <font-awesome-icon icon="briefcase" class="section-icon"></font-awesome-icon>
              <h3>Informations professionnelles</h3>
            </div>
          </div>
          <div class="card-content">
            <div class="row">
              <div class="col-md-6">
                <div class="info-row">
                  <span class="info-label">Profession :</span>
                  <span class="info-value">{{ pret.profession || 'Non spécifié' }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Employeur :</span>
                  <span class="info-value">{{ pret.employeur || 'Non spécifié' }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Revenus mensuels :</span>
                  <span class="info-value">
                    <strong v-if="pret.revenusMensuels" class="text-success">{{ formatCurrency(pret.revenusMensuels) }}</strong>
                    <span v-else>Non spécifié</span>
                  </span>
                </div>
              </div>
              <div class="col-md-6">
                <div class="info-subsection">
                  <h5 class="subsection-title mb-2">Autres revenus :</h5>
                  <p class="subsection-content">{{ pret.autresRevenus || 'Non spécifié' }}</p>
                </div>
              </div>
            </div>

            <!-- Documents professionnels et de revenus -->
            <div class="row mt-3">
              <div class="col-md-6" v-if="pret.documentProfessionnel">
                <h5 class="subsection-title mb-3">Document professionnel</h5>
                <div v-if="isPDF(pret.documentProfessionnel)" class="pdf-preview border rounded p-4 text-center bg-light">
                  <font-awesome-icon icon="file-pdf" size="4x" class="text-danger mb-3"></font-awesome-icon>
                  <p class="mb-2">Document PDF</p>
                  <button class="btn-primary-action" @click="openPDFModal(pret.documentProfessionnel)">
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
                  class="btn-download mt-2 w-100"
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
                <h5 class="subsection-title mb-3">Documents de revenus</h5>
                <div v-if="isPDF(pret.documentsRevenus)" class="pdf-preview border rounded p-4 text-center bg-light">
                  <font-awesome-icon icon="file-pdf" size="4x" class="text-danger mb-3"></font-awesome-icon>
                  <p class="mb-2">Document PDF</p>
                  <button class="btn-primary-action" @click="openPDFModal(pret.documentsRevenus)">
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
                  class="btn-download mt-2 w-100"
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
        <div class="info-card mb-4" v-if="pret.nomGarant1 || pret.nomGarant2">
          <div class="section-header">
            <div class="section-title">
              <font-awesome-icon icon="users" class="section-icon"></font-awesome-icon>
              <h3>Informations sur les garants</h3>
            </div>
          </div>
          <div class="card-content">
            <!-- Garant 1 -->
            <div v-if="pret.nomGarant1" class="garant-section mb-4">
              <h5 class="garant-title mb-3">
                <font-awesome-icon icon="user" class="mr-2"></font-awesome-icon>
                Garant 1
              </h5>
              <div class="row">
                <div class="col-md-6">
                  <div class="info-row">
                    <span class="info-label">Nom :</span>
                    <span class="info-value">{{ pret.nomGarant1 }}</span>
                  </div>
                  <div class="info-row">
                    <span class="info-label">Téléphone :</span>
                    <span class="info-value">{{ pret.telephoneGarant1 || 'Non spécifié' }}</span>
                  </div>
                  <div class="info-row">
                    <span class="info-label">Email :</span>
                    <span class="info-value">{{ pret.emailGarant1 || 'Non spécifié' }}</span>
                  </div>
                </div>
                <div class="col-md-6">
                  <div class="row">
                    <div class="col-md-6" v-if="pret.photoGarant1">
                      <h6 class="subsection-title mb-2">Photo</h6>
                      <img
                        :src="pret.photoGarant1"
                        alt="Photo garant 1"
                        class="img-thumbnail"
                        @click="openImageModal(pret.photoGarant1)"
                        @error="handleImageError($event)"
                        style="cursor: pointer; max-height: 150px"
                      />
                      <button
                        class="btn-download mt-1 w-100"
                        @click="downloadDocument(pret.photoGarant1, 'photo_garant1_' + pret.reference + '.jpg')"
                      >
                        <font-awesome-icon icon="download"></font-awesome-icon>
                      </button>
                    </div>
                    <div class="col-md-6" v-if="pret.cniGarant1">
                      <h6 class="subsection-title mb-2">CNI</h6>
                      <img
                        :src="pret.cniGarant1"
                        alt="CNI garant 1"
                        class="img-thumbnail"
                        @click="openImageModal(pret.cniGarant1)"
                        @error="handleImageError($event)"
                        style="cursor: pointer; max-height: 150px"
                      />
                      <button
                        class="btn-download mt-1 w-100"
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
              <h5 class="garant-title mb-3">
                <font-awesome-icon icon="user" class="mr-2"></font-awesome-icon>
                Garant 2
              </h5>
              <div class="row">
                <div class="col-md-6">
                  <div class="info-row">
                    <span class="info-label">Nom :</span>
                    <span class="info-value">{{ pret.nomGarant2 }}</span>
                  </div>
                  <div class="info-row">
                    <span class="info-label">Téléphone :</span>
                    <span class="info-value">{{ pret.telephoneGarant2 || 'Non spécifié' }}</span>
                  </div>
                  <div class="info-row">
                    <span class="info-label">Email :</span>
                    <span class="info-value">{{ pret.emailGarant2 || 'Non spécifié' }}</span>
                  </div>
                </div>
                <div class="col-md-6">
                  <div class="row">
                    <div class="col-md-6" v-if="pret.photoGarant2">
                      <h6 class="subsection-title mb-2">Photo</h6>
                      <img
                        :src="pret.photoGarant2"
                        alt="Photo garant 2"
                        class="img-thumbnail"
                        @click="openImageModal(pret.photoGarant2)"
                        @error="handleImageError($event)"
                        style="cursor: pointer; max-height: 150px"
                      />
                      <button
                        class="btn-download mt-1 w-100"
                        @click="downloadDocument(pret.photoGarant2, 'photo_garant2_' + pret.reference + '.jpg')"
                      >
                        <font-awesome-icon icon="download"></font-awesome-icon>
                      </button>
                    </div>
                    <div class="col-md-6" v-if="pret.cniGarant2">
                      <h6 class="subsection-title mb-2">CNI</h6>
                      <img
                        :src="pret.cniGarant2"
                        alt="CNI garant 2"
                        class="img-thumbnail"
                        @click="openImageModal(pret.cniGarant2)"
                        @error="handleImageError($event)"
                        style="cursor: pointer; max-height: 150px"
                      />
                      <button
                        class="btn-download mt-1 w-100"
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
            <div v-if="pret.engagementGarants" class="info-subsection mt-4">
              <h5 class="subsection-title mb-2">Engagement des garants :</h5>
              <p class="subsection-content">{{ pret.engagementGarants }}</p>
            </div>
          </div>
        </div>

        <!-- Actions -->
        <div class="actions-footer">
          <div class="footer-content">
            <button type="button" @click="previousState()" class="btn-action-secondary">
              <font-awesome-icon icon="arrow-left" class="mr-2"></font-awesome-icon>
              <span>Retour</span>
            </button>
            <div class="footer-actions">
              <!-- Les agents ne peuvent pas modifier, seulement approuver/rejeter -->
              <router-link v-if="pret.id && !isAgent" :to="{ name: 'PretEdit', params: { pretId: pret.id } }" custom v-slot="{ navigate }">
                <button @click="navigate" class="btn-action-primary mr-2">
                  <font-awesome-icon icon="pencil-alt" class="mr-2"></font-awesome-icon>
                  <span>Modifier</span>
                </button>
              </router-link>
              <button v-if="pret.statut === 'EN_ATTENTE'" class="btn-action-success mr-2" @click="openApprovalModal">
                <font-awesome-icon icon="check" class="mr-2"></font-awesome-icon>
                <span>Approuver</span>
              </button>
              <button v-if="pret.statut === 'EN_ATTENTE'" class="btn-action-danger" @click="openRejectModal">
                <font-awesome-icon icon="times" class="mr-2"></font-awesome-icon>
                <span>Rejeter</span>
              </button>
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
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  position: relative;
}

.content-container {
  flex: 1;
  margin-left: 300px;
  padding: 0;
  min-height: 100vh;
  width: calc(100% - 300px);
}

.pret-details-container {
  max-width: 1400px;
  margin: 0 auto;
  padding-bottom: 2rem;
}

/* Header Principal */
.page-header {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  padding: 2rem 2.5rem;
  color: white;
  position: relative;
  overflow: hidden;
  margin-top: 0;
}

.page-header::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(253, 152, 34, 0.1) 0%, transparent 70%);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 2;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 2rem;
}

.btn-back {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: white;
  padding: 0.75rem 1.25rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.btn-back:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateX(-5px);
}

.header-title {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.title-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(253, 152, 34, 0.3);
}

.title-icon svg {
  font-size: 1.8rem;
  color: white;
}

.header-title h1 {
  margin: 0;
  font-size: 2rem;
  font-weight: 700;
  background: linear-gradient(135deg, #fff 0%, #fd9822 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-right {
  display: flex;
  align-items: center;
}

/* Status Badge */
.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
  font-size: 1.1rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.status-warning {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: white;
}

.status-success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
}

.status-danger {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
}

.status-info {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
}

.status-secondary {
  background: linear-gradient(135deg, #6b7280 0%, #4b5563 100%);
  color: white;
}

/* Info Cards */
.info-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
  overflow: hidden;
  margin: 2rem 2.5rem 0 2.5rem;
}

.section-header {
  background: linear-gradient(135deg, rgba(14, 47, 69, 0.05) 0%, rgba(26, 77, 109, 0.05) 100%);
  padding: 1.5rem 2rem;
  border-bottom: 2px solid #e2e8f0;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.section-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1.2rem;
}

.section-title h3 {
  margin: 0;
  font-size: 1.4rem;
  font-weight: 700;
  color: #0e2f45;
}

.card-content {
  padding: 2rem;
}

/* Info Rows */
.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 0;
  border-bottom: 1px solid #e2e8f0;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  font-weight: 600;
  color: #64748b;
  font-size: 0.95rem;
  min-width: 150px;
}

.info-value {
  flex: 1;
  color: #0e2f45;
  font-size: 1rem;
  text-align: right;
}

/* Subsections */
.info-subsection {
  margin-bottom: 1.5rem;
}

.subsection-title {
  font-weight: 600;
  color: #64748b;
  font-size: 1rem;
  margin-bottom: 0.5rem;
}

.subsection-content {
  background: #f8f9fa;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
  color: #334155;
  margin: 0;
}

/* Document Preview */
.document-preview {
  position: relative;
  overflow: hidden;
  border-radius: 12px;
  background-color: #f8f9fa;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.document-preview img {
  width: 100%;
  height: auto;
  transition: transform 0.3s ease;
}

.document-preview img:hover {
  transform: scale(1.05);
}

.img-thumbnail {
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.img-thumbnail:hover {
  border-color: #fd9822;
  box-shadow: 0 4px 12px rgba(253, 152, 34, 0.3);
}

/* Garants Section */
.garant-section {
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 1.5rem;
  background: linear-gradient(135deg, #fafafa 0%, #f8f9fa 100%);
}

.garant-title {
  color: #1a4d6d;
  font-weight: 700;
  font-size: 1.2rem;
  margin-bottom: 1rem;
}

/* Buttons */
.btn-download {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: linear-gradient(135deg, #1a4d6d 0%, #0e2f45 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.9rem;
}

.btn-download:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(26, 77, 109, 0.3);
}

.btn-primary-action {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.9rem;
}

.btn-primary-action:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(253, 152, 34, 0.3);
}

/* Actions Footer */
.actions-footer {
  background: white;
  border-top: 2px solid #e2e8f0;
  padding: 1.5rem 2.5rem;
  margin-top: 2rem;
  box-shadow: 0 -4px 15px rgba(0, 0, 0, 0.05);
}

.footer-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1400px;
  margin: 0 auto;
}

.footer-actions {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.btn-action-secondary,
.btn-action-primary,
.btn-action-success,
.btn-action-danger {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  font-size: 1rem;
}

.btn-action-secondary {
  background: #f1f5f9;
  color: #64748b;
  border: 2px solid #e5e7eb;
}

.btn-action-secondary:hover {
  background: #e5e7eb;
  color: #334155;
}

.btn-action-primary {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(253, 152, 34, 0.3);
}

.btn-action-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(253, 152, 34, 0.4);
}

.btn-action-success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}

.btn-action-success:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(16, 185, 129, 0.4);
}

.btn-action-danger {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

.btn-action-danger:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(239, 68, 68, 0.4);
}

/* Links */
.link-primary {
  color: #1a4d6d;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s ease;
}

.link-primary:hover {
  color: #fd9822;
  text-decoration: underline;
}

/* Responsive */
@media (max-width: 1024px) {
  .content-container {
    margin-left: 0;
    width: 100%;
  }

  .page-header,
  .info-card {
    margin-left: 1.5rem;
    margin-right: 1.5rem;
  }

  .actions-footer {
    padding: 1.5rem;
  }
}

@media (max-width: 768px) {
  .page-header {
    padding: 1.5rem;
    margin-left: 1rem;
    margin-right: 1rem;
  }

  .header-content {
    flex-direction: column;
    gap: 1rem;
    align-items: stretch;
  }

  .header-left {
    flex-direction: column;
    gap: 1rem;
  }

  .header-title h1 {
    font-size: 1.5rem;
  }

  .info-card {
    margin: 1rem;
  }

  .card-content {
    padding: 1.5rem;
  }

  .section-header {
    padding: 1rem;
  }

  .info-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }

  .info-value {
    text-align: left;
  }

  .footer-content {
    flex-direction: column;
    gap: 1rem;
  }

  .footer-actions {
    width: 100%;
    flex-direction: column;
  }

  .btn-action-secondary,
  .btn-action-primary,
  .btn-action-success,
  .btn-action-danger {
    width: 100%;
    justify-content: center;
  }

  .col-md-6 {
    margin-bottom: 1rem;
  }
}
</style>
