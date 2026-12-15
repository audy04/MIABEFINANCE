<template>
  <div class="page-container">
    <SidebarClient v-if="isClient" />
    <div class="content-wrapper" :class="{ 'with-sidebar': isClient }">
      <div class="row justify-content-center">
        <div class="col-lg-10 col-12">
          <div class="form-header-card">
            <div class="header-icon-wrapper">
              <font-awesome-icon icon="hand-holding-usd" class="header-icon" />
            </div>
            <h2 class="form-title">
              <span v-if="isClient">Demande de Prêt</span>
              <span v-else v-text="t$('miabefinanceApp.pret.home.createOrEditLabel')"></span>
            </h2>
            <p class="form-subtitle" v-if="isClient">Remplissez ce formulaire pour soumettre votre demande de prêt</p>
          </div>

          <form name="editForm" novalidate @submit.prevent="save()" class="modern-form">
            <div>
              <div class="form-group" v-if="pret.id && !isClient">
                <label for="id" v-text="t$('global.field.id')"></label>
                <input type="text" class="form-control" id="id" name="id" v-model="pret.id" readonly />
              </div>

              <!-- Section 1: Documents d'identité -->
              <div v-if="isClient" class="form-section">
                <div class="section-header">
                  <div class="section-number">1</div>
                  <div class="section-title">
                    <h5>Documents d'identité</h5>
                    <p class="section-description">Fournissez vos documents d'identification</p>
                  </div>
                </div>
                <div class="section-body">
                  <div class="row">
                    <div class="col-md-6">
                      <div class="modern-form-group">
                        <label class="modern-label" for="pret-pieceIdentite">
                          <font-awesome-icon icon="id-card" class="label-icon" />
                          Pièce d'identité
                        </label>
                        <div class="file-upload-wrapper">
                          <input
                            type="file"
                            class="file-input"
                            id="pret-pieceIdentite"
                            name="pieceIdentite"
                            accept="image/*,.pdf"
                            @change="handleFileUpload($event, 'pieceIdentite')"
                          />
                          <label for="pret-pieceIdentite" class="file-upload-label">
                            <font-awesome-icon icon="cloud-upload-alt" />
                            <span>CNI, Passeport ou Permis</span>
                          </label>
                        </div>
                        <small class="form-hint">Format accepté: JPG, PNG, PDF</small>
                        <div v-if="pret.pieceIdentite" class="file-preview">
                          <img :src="pret.pieceIdentite" alt="Prévisualisation" class="preview-image" />
                          <button type="button" class="btn-remove-file" @click="pret.pieceIdentite = null">
                            <font-awesome-icon icon="times-circle" /> Supprimer
                          </button>
                        </div>
                      </div>
                    </div>
                    <div class="col-md-6">
                      <div class="modern-form-group">
                        <label class="modern-label" for="pret-photoIdentite">
                          <font-awesome-icon icon="camera" class="label-icon" />
                          Photo d'identité récente
                        </label>
                        <div class="file-upload-wrapper">
                          <input
                            type="file"
                            class="file-input"
                            id="pret-photoIdentite"
                            name="photoIdentite"
                            accept="image/*"
                            @change="handleFileUpload($event, 'photoIdentite')"
                          />
                          <label for="pret-photoIdentite" class="file-upload-label">
                            <font-awesome-icon icon="cloud-upload-alt" />
                            <span>Télécharger votre photo</span>
                          </label>
                        </div>
                        <small class="form-hint">Format accepté: JPG, PNG</small>
                        <div v-if="pret.photoIdentite" class="file-preview">
                          <img :src="pret.photoIdentite" alt="Prévisualisation" class="preview-image" />
                          <button type="button" class="btn-remove-file" @click="pret.photoIdentite = null">
                            <font-awesome-icon icon="times-circle" /> Supprimer
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Section 2: Détails du prêt -->
              <div class="form-section">
                <div class="section-header">
                  <div class="section-number" v-if="isClient">2</div>
                  <div class="section-title">
                    <h5>Détails du prêt</h5>
                    <p class="section-description">Informations sur le montant et l'utilisation</p>
                  </div>
                </div>
                <div class="section-body">
                  <div class="row">
                    <div class="col-md-6">
                      <div class="modern-form-group">
                        <label class="modern-label" for="pret-montant">
                          <font-awesome-icon icon="money-bill-wave" class="label-icon" />
                          Montant demandé <span class="required-star">*</span>
                        </label>
                        <div class="input-with-icon">
                          <span class="input-icon">FCFA</span>
                          <input
                            type="number"
                            class="modern-input"
                            name="montant"
                            id="pret-montant"
                            data-cy="montant"
                            :class="{
                              'is-valid': !v$.montant.$invalid && v$.montant.$anyDirty,
                              'is-invalid': v$.montant.$invalid && v$.montant.$anyDirty,
                            }"
                            v-model.number="v$.montant.$model"
                            placeholder="Ex: 500000"
                            required
                          />
                        </div>
                        <div v-if="v$.montant.$anyDirty && v$.montant.$invalid">
                          <small class="error-message" v-for="error of v$.montant.$errors" :key="error.$uid">
                            <font-awesome-icon icon="exclamation-circle" /> {{ error.$message }}
                          </small>
                        </div>
                      </div>
                    </div>
                    <div class="col-md-6">
                      <div class="modern-form-group">
                        <label class="modern-label" for="pret-duree">
                          <font-awesome-icon icon="calendar-alt" class="label-icon" />
                          Durée de remboursement <span class="required-star">*</span>
                        </label>
                        <div class="input-with-icon">
                          <span class="input-icon">Mois</span>
                          <input
                            type="number"
                            class="modern-input"
                            name="duree"
                            id="pret-duree"
                            data-cy="duree"
                            :class="{
                              'is-valid': !v$.duree.$invalid && v$.duree.$anyDirty,
                              'is-invalid': v$.duree.$invalid && v$.duree.$anyDirty,
                            }"
                            v-model.number="v$.duree.$model"
                            placeholder="Ex: 12"
                            required
                          />
                        </div>
                        <div v-if="v$.duree.$anyDirty && v$.duree.$invalid">
                          <small class="error-message" v-for="error of v$.duree.$errors" :key="error.$uid">
                            <font-awesome-icon icon="exclamation-circle" /> {{ error.$message }}
                          </small>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="modern-form-group">
                    <label class="modern-label" for="pret-raison">
                      <font-awesome-icon icon="clipboard-list" class="label-icon" />
                      Objectif du prêt <span class="required-star">*</span>
                    </label>
                    <textarea
                      class="modern-textarea"
                      name="raison"
                      id="pret-raison"
                      data-cy="raison"
                      rows="4"
                      :class="{
                        'is-valid': !v$.raison.$invalid && v$.raison.$anyDirty,
                        'is-invalid': v$.raison.$invalid && v$.raison.$anyDirty,
                      }"
                      v-model="v$.raison.$model"
                      required
                      placeholder="Décrivez en détail l'objectif de votre demande de prêt (développement d'activité, achat d'équipement, éducation...)
"
                    ></textarea>
                    <div v-if="v$.raison.$anyDirty && v$.raison.$invalid">
                      <small class="error-message" v-for="error of v$.raison.$errors" :key="error.$uid">
                        <font-awesome-icon icon="exclamation-circle" /> {{ error.$message }}
                      </small>
                    </div>
                  </div>
                  <div class="modern-form-group" v-if="isClient">
                    <label class="modern-label" for="pret-planRemboursement">
                      <font-awesome-icon icon="chart-line" class="label-icon" />
                      Plan de remboursement proposé
                    </label>
                    <textarea
                      class="modern-textarea"
                      name="planRemboursement"
                      id="pret-planRemboursement"
                      rows="4"
                      v-model="pret.planRemboursement"
                      placeholder="Décrivez votre plan de remboursement (ex: mensualités, fréquence, source de remboursement...)"
                    ></textarea>
                  </div>
                </div>
              </div>
              <!-- Section 3: Informations professionnelles -->
              <div v-if="isClient" class="form-section">
                <div class="section-header">
                  <div class="section-number">3</div>
                  <div class="section-title">
                    <h5>Informations professionnelles</h5>
                    <p class="section-description">Détails sur votre activité et vos revenus</p>
                  </div>
                </div>
                <div class="section-body">
                  <div class="row">
                    <div class="col-md-6">
                      <div class="modern-form-group">
                        <label class="modern-label" for="pret-profession">
                          <font-awesome-icon icon="briefcase" class="label-icon" />
                          Profession
                        </label>
                        <input
                          type="text"
                          class="modern-input"
                          name="profession"
                          id="pret-profession"
                          v-model="pret.profession"
                          placeholder="Ex: Enseignant, Commerçant, Agriculteur..."
                        />
                      </div>
                    </div>
                    <div class="col-md-6">
                      <div class="modern-form-group">
                        <label class="modern-label" for="pret-employeur">
                          <font-awesome-icon icon="building" class="label-icon" />
                          Employeur / Entreprise
                        </label>
                        <input
                          type="text"
                          class="modern-input"
                          name="employeur"
                          id="pret-employeur"
                          v-model="pret.employeur"
                          placeholder="Nom de votre employeur ou entreprise"
                        />
                      </div>
                    </div>
                  </div>
                  <div class="modern-form-group">
                    <label class="modern-label" for="pret-documentProfessionnel">
                      <font-awesome-icon icon="file-pdf" class="label-icon" />
                      Document professionnel
                    </label>
                    <div class="file-upload-wrapper">
                      <input
                        type="file"
                        class="file-input"
                        id="pret-documentProfessionnel"
                        name="documentProfessionnel"
                        accept=".pdf"
                        @change="handleFileUpload($event, 'documentProfessionnel')"
                      />
                      <label for="pret-documentProfessionnel" class="file-upload-label">
                        <font-awesome-icon icon="cloud-upload-alt" />
                        <span>Attestation de travail ou carte professionnelle</span>
                      </label>
                    </div>
                    <small class="form-hint">Format accepté: PDF uniquement</small>
                    <div v-if="pret.documentProfessionnel" class="file-preview">
                      <span class="file-info">Document téléchargé</span>
                      <button type="button" class="btn-remove-file" @click="pret.documentProfessionnel = null">
                        <font-awesome-icon icon="times-circle" /> Supprimer
                      </button>
                    </div>
                  </div>
                  <div class="row">
                    <div class="col-md-6">
                      <div class="modern-form-group">
                        <label class="modern-label" for="pret-revenusMensuels">
                          <font-awesome-icon icon="coins" class="label-icon" />
                          Revenus mensuels
                        </label>
                        <div class="input-with-icon">
                          <span class="input-icon">FCFA</span>
                          <input
                            type="number"
                            class="modern-input"
                            name="revenusMensuels"
                            id="pret-revenusMensuels"
                            v-model.number="pret.revenusMensuels"
                            placeholder="Ex: 150000"
                          />
                        </div>
                      </div>
                    </div>
                    <div class="col-md-6">
                      <div class="modern-form-group">
                        <label class="modern-label" for="pret-documentsRevenus">
                          <font-awesome-icon icon="file-invoice" class="label-icon" />
                          Documents de revenus
                        </label>
                        <div class="file-upload-wrapper">
                          <input
                            type="file"
                            class="file-input"
                            id="pret-documentsRevenus"
                            name="documentsRevenus"
                            accept=".pdf"
                            @change="handleFileUpload($event, 'documentsRevenus')"
                          />
                          <label for="pret-documentsRevenus" class="file-upload-label">
                            <font-awesome-icon icon="cloud-upload-alt" />
                            <span>Bulletins de salaire ou relevés</span>
                          </label>
                        </div>
                        <small class="form-hint">Format accepté: PDF uniquement</small>
                        <div v-if="pret.documentsRevenus" class="file-preview">
                          <span class="file-info">Document téléchargé</span>
                          <button type="button" class="btn-remove-file" @click="pret.documentsRevenus = null">
                            <font-awesome-icon icon="times-circle" /> Supprimer
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="modern-form-group">
                    <label class="modern-label" for="pret-autresRevenus">
                      <font-awesome-icon icon="seedling" class="label-icon" />
                      Autres sources de revenus
                    </label>
                    <textarea
                      class="modern-textarea"
                      name="autresRevenus"
                      id="pret-autresRevenus"
                      rows="3"
                      v-model="pret.autresRevenus"
                      placeholder="Décrivez vos autres sources de revenus (commerce, agriculture, location...)"
                    ></textarea>
                  </div>
                </div>
              </div>

              <!-- Section 4: Garanties et garants -->
              <div class="form-section">
                <div class="section-header">
                  <div class="section-number" v-if="isClient">4</div>
                  <div class="section-title">
                    <h5>Garanties et garants</h5>
                    <p class="section-description">Informations sur les garanties et les personnes garantes</p>
                  </div>
                </div>
                <div class="section-body">
                  <div class="modern-form-group">
                    <label class="modern-label" for="pret-garanties">
                      <font-awesome-icon icon="shield-alt" class="label-icon" />
                      Garanties proposées <span class="required-star">*</span>
                    </label>
                    <textarea
                      class="modern-textarea"
                      name="garanties"
                      id="pret-garanties"
                      data-cy="garanties"
                      rows="4"
                      :class="{
                        'is-valid': !v$.garanties.$invalid && v$.garanties.$anyDirty,
                        'is-invalid': v$.garanties.$invalid && v$.garanties.$anyDirty,
                      }"
                      v-model="v$.garanties.$model"
                      required
                      placeholder="Décrivez les garanties que vous proposez (caution, nantissement, biens en garantie...)"
                    ></textarea>
                    <div v-if="v$.garanties.$anyDirty && v$.garanties.$invalid">
                      <small class="error-message" v-for="error of v$.garanties.$errors" :key="error.$uid">
                        <font-awesome-icon icon="exclamation-circle" /> {{ error.$message }}
                      </small>
                    </div>
                  </div>

                  <div v-if="isClient">
                    <div class="garants-section-title">
                      <font-awesome-icon icon="users" />
                      <h6>Informations sur les garants</h6>
                    </div>
                    <div class="row">
                      <div class="col-md-6">
                        <div class="garant-card">
                          <div class="garant-card-header">
                            <font-awesome-icon icon="user-shield" />
                            <span>Garant 1</span>
                          </div>
                          <div class="garant-card-body">
                            <div class="modern-form-group">
                              <label class="modern-label" for="pret-nomGarant1">
                                <font-awesome-icon icon="user" class="label-icon" />
                                Nom complet
                              </label>
                              <input
                                type="text"
                                class="modern-input"
                                name="nomGarant1"
                                id="pret-nomGarant1"
                                v-model="pret.nomGarant1"
                                placeholder="Nom et prénom(s) du garant"
                              />
                            </div>
                            <div class="modern-form-group">
                              <label class="modern-label" for="pret-photoGarant1">
                                <font-awesome-icon icon="camera" class="label-icon" />
                                Photo d'identité
                              </label>
                              <div class="file-upload-wrapper compact">
                                <input
                                  type="file"
                                  class="file-input"
                                  id="pret-photoGarant1"
                                  name="photoGarant1"
                                  accept="image/*"
                                  @change="handleFileUpload($event, 'photoGarant1')"
                                />
                                <label for="pret-photoGarant1" class="file-upload-label">
                                  <font-awesome-icon icon="upload" />
                                  <span>Télécharger</span>
                                </label>
                              </div>
                              <div v-if="pret.photoGarant1" class="file-preview compact">
                                <img :src="pret.photoGarant1" alt="Photo Garant 1" class="preview-image-small" />
                                <button type="button" class="btn-remove-file-small" @click="pret.photoGarant1 = null">
                                  <font-awesome-icon icon="times-circle" />
                                </button>
                              </div>
                            </div>
                            <div class="modern-form-group">
                              <label class="modern-label" for="pret-cniGarant1">
                                <font-awesome-icon icon="id-card" class="label-icon" />
                                CNI du garant
                              </label>
                              <div class="file-upload-wrapper compact">
                                <input
                                  type="file"
                                  class="file-input"
                                  id="pret-cniGarant1"
                                  name="cniGarant1"
                                  accept="image/*,.pdf"
                                  @change="handleFileUpload($event, 'cniGarant1')"
                                />
                                <label for="pret-cniGarant1" class="file-upload-label">
                                  <font-awesome-icon icon="upload" />
                                  <span>Télécharger</span>
                                </label>
                              </div>
                              <div v-if="pret.cniGarant1" class="file-preview compact">
                                <img
                                  v-if="pret.cniGarant1.startsWith('data:image')"
                                  :src="pret.cniGarant1"
                                  alt="CNI Garant 1"
                                  class="preview-image-small"
                                />
                                <span v-else class="file-info">Document PDF téléchargé</span>
                                <button type="button" class="btn-remove-file-small" @click="pret.cniGarant1 = null">
                                  <font-awesome-icon icon="times-circle" />
                                </button>
                              </div>
                            </div>
                            <div class="modern-form-group">
                              <label class="modern-label" for="pret-telephoneGarant1">
                                <font-awesome-icon icon="phone" class="label-icon" />
                                Téléphone
                              </label>
                              <input
                                type="tel"
                                class="modern-input"
                                name="telephoneGarant1"
                                id="pret-telephoneGarant1"
                                v-model="pret.telephoneGarant1"
                                placeholder="Ex: +237 6XX XX XX XX"
                              />
                            </div>
                            <div class="modern-form-group">
                              <label class="modern-label" for="pret-emailGarant1">
                                <font-awesome-icon icon="envelope" class="label-icon" />
                                Email
                              </label>
                              <input
                                type="email"
                                class="modern-input"
                                name="emailGarant1"
                                id="pret-emailGarant1"
                                v-model="pret.emailGarant1"
                                placeholder="exemple@email.com"
                              />
                            </div>
                          </div>
                        </div>
                      </div>
                      <div class="col-md-6">
                        <div class="garant-card optional">
                          <div class="garant-card-header">
                            <font-awesome-icon icon="user-shield" />
                            <span>Garant 2 <small>(optionnel)</small></span>
                          </div>
                          <div class="garant-card-body">
                            <div class="modern-form-group">
                              <label class="modern-label" for="pret-nomGarant2">
                                <font-awesome-icon icon="user" class="label-icon" />
                                Nom complet
                              </label>
                              <input
                                type="text"
                                class="modern-input"
                                name="nomGarant2"
                                id="pret-nomGarant2"
                                v-model="pret.nomGarant2"
                                placeholder="Nom et prénom(s) du garant"
                              />
                            </div>
                            <div class="modern-form-group">
                              <label class="modern-label" for="pret-photoGarant2">
                                <font-awesome-icon icon="camera" class="label-icon" />
                                Photo d'identité
                              </label>
                              <div class="file-upload-wrapper compact">
                                <input
                                  type="file"
                                  class="file-input"
                                  id="pret-photoGarant2"
                                  name="photoGarant2"
                                  accept="image/*"
                                  @change="handleFileUpload($event, 'photoGarant2')"
                                />
                                <label for="pret-photoGarant2" class="file-upload-label">
                                  <font-awesome-icon icon="upload" />
                                  <span>Télécharger</span>
                                </label>
                              </div>
                              <div v-if="pret.photoGarant2" class="file-preview compact">
                                <img :src="pret.photoGarant2" alt="Photo Garant 2" class="preview-image-small" />
                                <button type="button" class="btn-remove-file-small" @click="pret.photoGarant2 = null">
                                  <font-awesome-icon icon="times-circle" />
                                </button>
                              </div>
                            </div>
                            <div class="modern-form-group">
                              <label class="modern-label" for="pret-cniGarant2">
                                <font-awesome-icon icon="id-card" class="label-icon" />
                                CNI du garant
                              </label>
                              <div class="file-upload-wrapper compact">
                                <input
                                  type="file"
                                  class="file-input"
                                  id="pret-cniGarant2"
                                  name="cniGarant2"
                                  accept="image/*,.pdf"
                                  @change="handleFileUpload($event, 'cniGarant2')"
                                />
                                <label for="pret-cniGarant2" class="file-upload-label">
                                  <font-awesome-icon icon="upload" />
                                  <span>Télécharger</span>
                                </label>
                              </div>
                              <div v-if="pret.cniGarant2" class="file-preview compact">
                                <img
                                  v-if="pret.cniGarant2.startsWith('data:image')"
                                  :src="pret.cniGarant2"
                                  alt="CNI Garant 2"
                                  class="preview-image-small"
                                />
                                <span v-else class="file-info">Document PDF téléchargé</span>
                                <button type="button" class="btn-remove-file-small" @click="pret.cniGarant2 = null">
                                  <font-awesome-icon icon="times-circle" />
                                </button>
                              </div>
                            </div>
                            <div class="modern-form-group">
                              <label class="modern-label" for="pret-telephoneGarant2">
                                <font-awesome-icon icon="phone" class="label-icon" />
                                Téléphone
                              </label>
                              <input
                                type="tel"
                                class="modern-input"
                                name="telephoneGarant2"
                                id="pret-telephoneGarant2"
                                v-model="pret.telephoneGarant2"
                                placeholder="Ex: +237 6XX XX XX XX"
                              />
                            </div>
                            <div class="modern-form-group">
                              <label class="modern-label" for="pret-emailGarant2">
                                <font-awesome-icon icon="envelope" class="label-icon" />
                                Email
                              </label>
                              <input
                                type="email"
                                class="modern-input"
                                name="emailGarant2"
                                id="pret-emailGarant2"
                                v-model="pret.emailGarant2"
                                placeholder="exemple@email.com"
                              />
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>

                    <div class="modern-form-group">
                      <label class="modern-label" for="pret-engagementGarants">
                        <font-awesome-icon icon="handshake" class="label-icon" />
                        Engagements des garants
                      </label>
                      <textarea
                        class="modern-textarea"
                        name="engagementGarants"
                        id="pret-engagementGarants"
                        rows="3"
                        v-model="pret.engagementGarants"
                        placeholder="Décrivez les engagements pris par les garants..."
                      ></textarea>
                    </div>

                    <div class="modern-form-group">
                      <label class="modern-label" for="pret-collateral">
                        <font-awesome-icon icon="warehouse" class="label-icon" />
                        Collatéral éventuel
                      </label>
                      <textarea
                        class="modern-textarea"
                        name="collateral"
                        id="pret-collateral"
                        rows="3"
                        v-model="pret.collateral"
                        placeholder="Listez les biens que vous proposez comme garantie (terrain, véhicule, équipement...)"
                      ></textarea>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Champs administratifs (pour agents uniquement) -->
              <div v-if="!isClient" class="card mb-4">
                <div class="card-header bg-secondary text-white">
                  <h5 class="mb-0">Informations administratives</h5>
                </div>
                <div class="card-body">
                  <div class="form-group">
                    <label class="form-control-label" v-text="t$('miabefinanceApp.pret.datedemande')" for="pret-datedemande"></label>
                    <b-input-group class="mb-3">
                      <b-input-group-prepend>
                        <b-form-datepicker
                          aria-controls="pret-datedemande"
                          v-model="v$.datedemande.$model"
                          name="datedemande"
                          class="form-control"
                          :locale="currentLanguage"
                          button-only
                          today-button
                          reset-button
                          close-button
                        >
                        </b-form-datepicker>
                      </b-input-group-prepend>
                      <b-form-input
                        id="pret-datedemande"
                        data-cy="datedemande"
                        type="text"
                        class="form-control"
                        name="datedemande"
                        :class="{ valid: !v$.datedemande.$invalid, invalid: v$.datedemande.$invalid }"
                        v-model="v$.datedemande.$model"
                        required
                      />
                    </b-input-group>
                    <div v-if="v$.datedemande.$anyDirty && v$.datedemande.$invalid">
                      <small class="form-text text-danger" v-for="error of v$.datedemande.$errors" :key="error.$uid">{{
                        error.$message
                      }}</small>
                    </div>
                  </div>
                  <div class="form-group">
                    <label class="form-control-label" v-text="t$('miabefinanceApp.pret.dateApproval')" for="pret-dateApproval"></label>
                    <b-input-group class="mb-3">
                      <b-input-group-prepend>
                        <b-form-datepicker
                          aria-controls="pret-dateApproval"
                          v-model="v$.dateApproval.$model"
                          name="dateApproval"
                          class="form-control"
                          :locale="currentLanguage"
                          button-only
                          today-button
                          reset-button
                          close-button
                        >
                        </b-form-datepicker>
                      </b-input-group-prepend>
                      <b-form-input
                        id="pret-dateApproval"
                        data-cy="dateApproval"
                        type="text"
                        class="form-control"
                        name="dateApproval"
                        :class="{ valid: !v$.dateApproval.$invalid, invalid: v$.dateApproval.$invalid }"
                        v-model="v$.dateApproval.$model"
                        required
                      />
                    </b-input-group>
                    <div v-if="v$.dateApproval.$anyDirty && v$.dateApproval.$invalid">
                      <small class="form-text text-danger" v-for="error of v$.dateApproval.$errors" :key="error.$uid">{{
                        error.$message
                      }}</small>
                    </div>
                  </div>
                  <div class="form-group">
                    <label class="form-control-label" v-text="t$('miabefinanceApp.pret.tauxInteret')" for="pret-tauxInteret"></label>
                    <input
                      type="number"
                      class="form-control"
                      name="tauxInteret"
                      id="pret-tauxInteret"
                      data-cy="tauxInteret"
                      :class="{ valid: !v$.tauxInteret.$invalid, invalid: v$.tauxInteret.$invalid }"
                      v-model.number="v$.tauxInteret.$model"
                      required
                    />
                    <div v-if="v$.tauxInteret.$anyDirty && v$.tauxInteret.$invalid">
                      <small class="form-text text-danger" v-for="error of v$.tauxInteret.$errors" :key="error.$uid">{{
                        error.$message
                      }}</small>
                    </div>
                  </div>
                  <div class="form-group">
                    <label class="form-control-label" v-text="t$('miabefinanceApp.pret.statut')" for="pret-statut"></label>
                    <select
                      class="form-control"
                      name="statut"
                      :class="{ valid: !v$.statut.$invalid, invalid: v$.statut.$invalid }"
                      v-model="v$.statut.$model"
                      id="pret-statut"
                      data-cy="statut"
                      required
                    >
                      <option
                        v-for="statutPret in statutPretValues"
                        :key="statutPret"
                        :value="statutPret"
                        :label="t$('miabefinanceApp.StatutPret.' + statutPret)"
                      >
                        {{ statutPret }}
                      </option>
                    </select>
                    <div v-if="v$.statut.$anyDirty && v$.statut.$invalid">
                      <small class="form-text text-danger" v-for="error of v$.statut.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                  <div class="form-group">
                    <label class="form-control-label" v-text="t$('miabefinanceApp.pret.reference')" for="pret-reference"></label>
                    <input
                      type="text"
                      class="form-control"
                      name="reference"
                      id="pret-reference"
                      data-cy="reference"
                      :class="{ valid: !v$.reference.$invalid, invalid: v$.reference.$invalid }"
                      v-model="v$.reference.$model"
                      required
                    />
                    <div v-if="v$.reference.$anyDirty && v$.reference.$invalid">
                      <small class="form-text text-danger" v-for="error of v$.reference.$errors" :key="error.$uid">{{
                        error.$message
                      }}</small>
                    </div>
                  </div>
                  <div class="form-group">
                    <label class="form-control-label" v-text="t$('miabefinanceApp.pret.client')" for="pret-client"></label>
                    <select class="form-control" id="pret-client" data-cy="client" name="client" v-model="pret.client" required>
                      <option v-if="!pret.client" :value="null" selected></option>
                      <option
                        :value="pret.client && clientOption.id === pret.client.id ? pret.client : clientOption"
                        v-for="clientOption in clients"
                        :key="clientOption.id"
                      >
                        {{ clientOption.nom }}
                      </option>
                    </select>
                    <div v-if="v$.client.$anyDirty && v$.client.$invalid">
                      <small class="form-text text-danger" v-for="error of v$.client.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                  <div class="form-group">
                    <label class="form-control-label" v-text="t$('miabefinanceApp.pret.agent')" for="pret-agent"></label>
                    <select class="form-control" id="pret-agent" data-cy="agent" name="agent" v-model="pret.agent" required>
                      <option v-if="!pret.agent" :value="null" selected></option>
                      <option
                        :value="pret.agent && agentOption.id === pret.agent.id ? pret.agent : agentOption"
                        v-for="agentOption in agents"
                        :key="agentOption.id"
                      >
                        {{ agentOption.nom }}
                      </option>
                    </select>
                    <div v-if="v$.agent.$anyDirty && v$.agent.$invalid">
                      <small class="form-text text-danger" v-for="error of v$.agent.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div class="form-actions">
              <button type="button" id="cancel-save" data-cy="entityCreateCancelButton" class="btn-cancel" @click="previousState()">
                <font-awesome-icon icon="times" />
                <span v-text="t$('entity.action.cancel')"></span>
              </button>
              <button
                type="submit"
                id="save-entity"
                data-cy="entityCreateSaveButton"
                :disabled="v$.$invalid || isSaving"
                class="btn-submit"
              >
                <font-awesome-icon :icon="isSaving ? 'spinner' : 'paper-plane'" :spin="isSaving" />
                <span v-if="isClient">Envoyer la demande</span>
                <span v-else v-text="t$('entity.action.save')"></span>
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>
<script lang="ts" src="./pret-update.component.ts"></script>
<style scoped>
/* =========================
   Variables & Base Styles
   ========================= */
.page-container {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
}

.content-wrapper {
  flex: 1;
  padding: 30px 20px;
  width: 100%;
}

.content-wrapper.with-sidebar {
  margin-left: 250px;
  width: calc(100% - 250px);
}

/* =========================
   Form Header Card
   ========================= */
.form-header-card {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  padding: 40px 30px;
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(255, 107, 53, 0.3);
  text-align: center;
  margin-bottom: 40px;
  position: relative;
  overflow: hidden;
}

.form-header-card::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
  animation: rotate 20s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.header-icon-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  margin-bottom: 20px;
  backdrop-filter: blur(10px);
  border: 3px solid rgba(255, 255, 255, 0.3);
}

.header-icon {
  font-size: 40px;
  color: #ffffff;
}

.form-title {
  color: #ffffff;
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 10px 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

.form-subtitle {
  color: rgba(255, 255, 255, 0.95);
  font-size: 16px;
  margin: 0;
  font-weight: 400;
}

/* =========================
   Modern Form Container
   ========================= */
.modern-form {
  background: transparent;
}

/* =========================
   Form Sections
   ========================= */
.form-section {
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin-bottom: 30px;
  overflow: hidden;
  transition:
    transform 0.3s ease,
    box-shadow 0.3s ease;
  border: 1px solid #e8ecf1;
}

.form-section:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.section-header {
  background: linear-gradient(135deg, #251a57 0%, #1976d2 100%);
  padding: 25px 30px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.section-number {
  min-width: 50px;
  height: 50px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
  color: #ffffff;
  border: 3px solid rgba(255, 255, 255, 0.4);
  backdrop-filter: blur(10px);
}

.section-title h5 {
  color: #ffffff;
  font-size: 22px;
  font-weight: 600;
  margin: 0 0 5px 0;
}

.section-description {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
  margin: 0;
}

.section-body {
  padding: 35px 30px;
}

/* =========================
   Modern Form Groups
   ========================= */
.modern-form-group {
  margin-bottom: 25px;
}

.modern-label {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 10px;
}

.label-icon {
  color: #ff8c42;
  font-size: 18px;
}

.required-star {
  color: #ff6b35;
  font-weight: 700;
  margin-left: 3px;
}

/* =========================
   Modern Inputs
   ========================= */
.modern-input,
.modern-textarea {
  width: 100%;
  padding: 14px 18px;
  border: 2px solid #e8ecf1;
  border-radius: 10px;
  font-size: 15px;
  color: #2c3e50;
  transition: all 0.3s ease;
  background: #f8f9fa;
}

.modern-input:focus,
.modern-textarea:focus {
  outline: none;
  border-color: #251a57;
  background: #ffffff;
  box-shadow: 0 0 0 4px rgba(33, 150, 243, 0.1);
}

.modern-input::placeholder,
.modern-textarea::placeholder {
  color: #95a5a6;
}

.modern-input.is-valid {
  border-color: #4caf50;
  background: #f1f8f4;
}

.modern-input.is-invalid {
  border-color: #ff6b35;
  background: #fff5f2;
}

.modern-textarea {
  resize: vertical;
  min-height: 120px;
}

/* =========================
   Input with Icon
   ========================= */
.input-with-icon {
  position: relative;
}

.input-with-icon .modern-input {
  padding-left: 90px;
}

.input-icon {
  position: absolute;
  left: 18px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 14px;
  font-weight: 600;
  color: #b7581d;
  background: rgba(255, 140, 66, 0.1);
  padding: 6px 12px;
  border-radius: 6px;
}

/* =========================
   File Upload Styling
   ========================= */
.file-upload-wrapper {
  position: relative;
  margin-bottom: 8px;
}

.file-input {
  position: absolute;
  left: -9999px;
  opacity: 0;
}

.file-upload-label {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 20px;
  border: 2px dashed #cbd5e0;
  border-radius: 10px;
  background: #f8f9fa;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #718096;
  font-weight: 500;
  font-size: 15px;
}

.file-upload-label:hover {
  border-color: #ff8c42;
  background: #fff5f0;
  color: #ff8c42;
}

.file-upload-label svg {
  font-size: 24px;
}

.form-hint {
  display: block;
  color: #718096;
  font-size: 13px;
  margin-top: 6px;
}

/* =========================
   File Preview
   ========================= */
.file-preview {
  margin-top: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;
}

.file-preview.compact {
  padding: 10px;
  margin-top: 10px;
}

.preview-image {
  max-height: 120px;
  max-width: 120px;
  border-radius: 8px;
  object-fit: cover;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.preview-image-small {
  max-height: 60px;
  max-width: 60px;
  border-radius: 6px;
  object-fit: cover;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.file-info {
  font-size: 13px;
  color: #2c3e50;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
}

.file-info::before {
  content: '📄';
  font-size: 18px;
}

.btn-remove-file {
  padding: 8px 16px;
  background: #ff6b35;
  color: #ffffff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.btn-remove-file:hover {
  background: #ff5722;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
}

.btn-remove-file-small {
  padding: 6px 10px;
  background: #ff6b35;
  color: #ffffff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 4px;
}

.btn-remove-file-small:hover {
  background: #ff5722;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(255, 107, 53, 0.3);
}

/* =========================
   Error Messages
   ========================= */
.error-message {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #ff6b35;
  font-size: 13px;
  margin-top: 8px;
  font-weight: 500;
}

/* =========================
   Form Actions (Buttons)
   ========================= */
.form-actions {
  display: flex;
  gap: 15px;
  justify-content: flex-end;
  margin-top: 40px;
  padding: 25px 30px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.btn-cancel,
.btn-submit {
  padding: 14px 32px;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 10px;
}

.btn-cancel {
  background: #e8ecf1;
  color: #64748b;
}

.btn-cancel:hover {
  background: #cbd5e0;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.btn-submit {
  background: linear-gradient(135deg, #ff8c42 0%, #ff6b35 100%);
  color: #ffffff;
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.3);
}

.btn-submit:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4);
}

.btn-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* =========================
   Garants Section Styling
   ========================= */
.garants-section-title {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 30px 0 20px 0;
  padding-bottom: 12px;
  border-bottom: 2px solid #e8ecf1;
}

.garants-section-title svg {
  font-size: 24px;
  color: #251a57;
}

.garants-section-title h6 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}

.garant-card {
  background: #f8f9fa;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 20px;
  border: 2px solid #e8ecf1;
  transition: all 0.3s ease;
}

.garant-card:hover {
  border-color: #251a57;
  box-shadow: 0 4px 15px rgba(33, 150, 243, 0.1);
}

.garant-card.optional {
  border-style: dashed;
}

.garant-card-header {
  background: linear-gradient(135deg, #251a57 0%, #1976d2 100%);
  padding: 15px 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  color: #ffffff;
  font-weight: 600;
  font-size: 16px;
}

.garant-card.optional .garant-card-header {
  background: linear-gradient(135deg, #251a57 0%, #64b5f6 100%);
}

.garant-card-header svg {
  font-size: 20px;
}

.garant-card-header small {
  font-size: 12px;
  opacity: 0.9;
  font-weight: 400;
}

.garant-card-body {
  padding: 20px;
}

/* =========================
   Compact File Upload
   ========================= */
.file-upload-wrapper.compact .file-upload-label {
  padding: 12px 16px;
  font-size: 14px;
  gap: 8px;
}

.file-upload-wrapper.compact .file-upload-label svg {
  font-size: 16px;
}

/* =========================
   Responsive Design
   ========================= */
@media (max-width: 768px) {
  .content-wrapper.with-sidebar {
    margin-left: 0;
    width: 100%;
  }

  .content-wrapper {
    padding: 20px 15px;
  }

  .form-header-card {
    padding: 30px 20px;
  }

  .form-title {
    font-size: 24px;
  }

  .form-subtitle {
    font-size: 14px;
  }

  .section-header {
    padding: 20px;
  }

  .section-body {
    padding: 25px 20px;
  }

  .section-title h5 {
    font-size: 18px;
  }

  .section-number {
    min-width: 40px;
    height: 40px;
    font-size: 20px;
  }

  .form-actions {
    flex-direction: column-reverse;
  }

  .btn-cancel,
  .btn-submit {
    width: 100%;
    justify-content: center;
  }

  .input-with-icon .modern-input {
    padding-left: 18px;
    padding-top: 45px;
  }

  .input-icon {
    left: 18px;
    top: 18px;
    transform: none;
  }
}

@media (max-width: 576px) {
  .header-icon-wrapper {
    width: 60px;
    height: 60px;
  }

  .header-icon {
    font-size: 30px;
  }

  .form-title {
    font-size: 20px;
  }
}
</style>
