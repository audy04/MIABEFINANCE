<template>
  <div class="row justify-content-center">
    <div class="col-10">
      <form name="editForm" novalidate @submit.prevent="save()">
        <h2 id="miabefinanceApp.pret.home.createOrEditLabel" data-cy="PretCreateUpdateHeading">
          <span v-if="isClient">Demande de prêt</span>
          <span v-else v-text="t$('miabefinanceApp.pret.home.createOrEditLabel')"></span>
        </h2>
        <div>
          <div class="form-group" v-if="pret.id && !isClient">
            <label for="id" v-text="t$('global.field.id')"></label>
            <input type="text" class="form-control" id="id" name="id" v-model="pret.id" readonly />
          </div>

          <!-- Section 1: Documents d'identité -->
          <div v-if="isClient" class="card mb-4">
            <div class="card-header bg-primary text-white">
              <h5 class="mb-0">1. Documents d'identité</h5>
            </div>
            <div class="card-body">
              <div class="row">
                <div class="col-md-6">
                  <div class="form-group">
                    <label class="form-control-label" for="pret-pieceIdentite">
                      Pièce d'identité (CNI, passeport, permis de conduire)
                    </label>
                    <input
                      type="file"
                      class="form-control"
                      id="pret-pieceIdentite"
                      name="pieceIdentite"
                      accept="image/*,.pdf"
                      @change="handleFileUpload($event, 'pieceIdentite')"
                    />
                    <small class="form-text text-muted">Format accepté: JPG, PNG, PDF</small>
                    <div v-if="pret.pieceIdentite" class="mt-2">
                      <img :src="pret.pieceIdentite" alt="Prévisualisation" class="img-thumbnail" style="max-height: 150px" />
                      <button type="button" class="btn btn-sm btn-danger ml-2" @click="pret.pieceIdentite = null">
                        <font-awesome-icon icon="trash"></font-awesome-icon> Supprimer
                      </button>
                    </div>
                  </div>
                </div>
                <div class="col-md-6">
                  <div class="form-group">
                    <label class="form-control-label" for="pret-photoIdentite"> Photo d'identité récente </label>
                    <input
                      type="file"
                      class="form-control"
                      id="pret-photoIdentite"
                      name="photoIdentite"
                      accept="image/*"
                      @change="handleFileUpload($event, 'photoIdentite')"
                    />
                    <small class="form-text text-muted">Format accepté: JPG, PNG</small>
                    <div v-if="pret.photoIdentite" class="mt-2">
                      <img :src="pret.photoIdentite" alt="Prévisualisation" class="img-thumbnail" style="max-height: 150px" />
                      <button type="button" class="btn btn-sm btn-danger ml-2" @click="pret.photoIdentite = null">
                        <font-awesome-icon icon="trash"></font-awesome-icon> Supprimer
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Section 2: Détails du prêt -->
          <div class="card mb-4">
            <div class="card-header bg-primary text-white">
              <h5 class="mb-0">{{ isClient ? '2. ' : '' }}Détails du prêt</h5>
            </div>
            <div class="card-body">
              <div class="row">
                <div class="col-md-6">
                  <div class="form-group">
                    <label class="form-control-label" for="pret-montant"> Montant demandé (FCFA) <span class="text-danger">*</span> </label>
                    <input
                      type="number"
                      class="form-control"
                      name="montant"
                      id="pret-montant"
                      data-cy="montant"
                      :class="{ valid: !v$.montant.$invalid, invalid: v$.montant.$invalid }"
                      v-model.number="v$.montant.$model"
                      required
                    />
                    <div v-if="v$.montant.$anyDirty && v$.montant.$invalid">
                      <small class="form-text text-danger" v-for="error of v$.montant.$errors" :key="error.$uid">{{
                        error.$message
                      }}</small>
                    </div>
                  </div>
                </div>
                <div class="col-md-6">
                  <div class="form-group">
                    <label class="form-control-label" for="pret-duree">
                      Durée de remboursement souhaitée (mois) <span class="text-danger">*</span>
                    </label>
                    <input
                      type="number"
                      class="form-control"
                      name="duree"
                      id="pret-duree"
                      data-cy="duree"
                      :class="{ valid: !v$.duree.$invalid, invalid: v$.duree.$invalid }"
                      v-model.number="v$.duree.$model"
                      required
                    />
                    <div v-if="v$.duree.$anyDirty && v$.duree.$invalid">
                      <small class="form-text text-danger" v-for="error of v$.duree.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>
              </div>
              <div class="form-group">
                <label class="form-control-label" for="pret-raison">
                  Objectif du prêt (usage des fonds) <span class="text-danger">*</span>
                </label>
                <textarea
                  class="form-control"
                  name="raison"
                  id="pret-raison"
                  data-cy="raison"
                  rows="3"
                  :class="{ valid: !v$.raison.$invalid, invalid: v$.raison.$invalid }"
                  v-model="v$.raison.$model"
                  required
                  placeholder="Décrivez en détail l'objectif de votre demande de prêt..."
                ></textarea>
                <div v-if="v$.raison.$anyDirty && v$.raison.$invalid">
                  <small class="form-text text-danger" v-for="error of v$.raison.$errors" :key="error.$uid">{{ error.$message }}</small>
                </div>
              </div>
              <div class="form-group" v-if="isClient">
                <label class="form-control-label" for="pret-planRemboursement"> Plan de remboursement proposé </label>
                <textarea
                  class="form-control"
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
          <div v-if="isClient" class="card mb-4">
            <div class="card-header bg-primary text-white">
              <h5 class="mb-0">3. Informations professionnelles</h5>
            </div>
            <div class="card-body">
              <div class="row">
                <div class="col-md-6">
                  <div class="form-group">
                    <label class="form-control-label" for="pret-profession"> Profession </label>
                    <input
                      type="text"
                      class="form-control"
                      name="profession"
                      id="pret-profession"
                      v-model="pret.profession"
                      placeholder="Ex: Enseignant, Commerçant, Agriculteur..."
                    />
                  </div>
                </div>
                <div class="col-md-6">
                  <div class="form-group">
                    <label class="form-control-label" for="pret-employeur"> Employeur / Entreprise </label>
                    <input
                      type="text"
                      class="form-control"
                      name="employeur"
                      id="pret-employeur"
                      v-model="pret.employeur"
                      placeholder="Nom de votre employeur ou entreprise"
                    />
                  </div>
                </div>
              </div>
              <div class="form-group">
                <label class="form-control-label" for="pret-documentProfessionnel">
                  Document professionnel (attestation de travail, carte professionnelle)
                </label>
                <input
                  type="file"
                  class="form-control"
                  id="pret-documentProfessionnel"
                  name="documentProfessionnel"
                  accept=".pdf"
                  @change="handleFileUpload($event, 'documentProfessionnel')"
                />
                <small class="form-text text-muted">Format accepté: PDF uniquement</small>
              </div>
              <div class="row">
                <div class="col-md-6">
                  <div class="form-group">
                    <label class="form-control-label" for="pret-revenusMensuels"> Revenus mensuels (FCFA) </label>
                    <input
                      type="number"
                      class="form-control"
                      name="revenusMensuels"
                      id="pret-revenusMensuels"
                      v-model.number="pret.revenusMensuels"
                      placeholder="Montant en FCFA"
                    />
                  </div>
                </div>
                <div class="col-md-6">
                  <div class="form-group">
                    <label class="form-control-label" for="pret-documentsRevenus">
                      Documents de revenus (bulletins de salaire, relevés bancaires)
                    </label>
                    <input
                      type="file"
                      class="form-control"
                      id="pret-documentsRevenus"
                      name="documentsRevenus"
                      accept=".pdf"
                      @change="handleFileUpload($event, 'documentsRevenus')"
                    />
                    <small class="form-text text-muted">Format accepté: PDF uniquement</small>
                  </div>
                </div>
              </div>
              <div class="form-group">
                <label class="form-control-label" for="pret-autresRevenus"> Autres sources de revenus </label>
                <textarea
                  class="form-control"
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
          <div class="card mb-4">
            <div class="card-header bg-primary text-white">
              <h5 class="mb-0">{{ isClient ? '4. ' : '' }}Garanties et garants</h5>
            </div>
            <div class="card-body">
              <div class="form-group">
                <label class="form-control-label" for="pret-garanties">
                  Garanties proposées (caution, nantissement) <span class="text-danger">*</span>
                </label>
                <textarea
                  class="form-control"
                  name="garanties"
                  id="pret-garanties"
                  data-cy="garanties"
                  rows="3"
                  :class="{ valid: !v$.garanties.$invalid, invalid: v$.garanties.$invalid }"
                  v-model="v$.garanties.$model"
                  required
                  placeholder="Décrivez les garanties que vous proposez..."
                ></textarea>
                <div v-if="v$.garanties.$anyDirty && v$.garanties.$invalid">
                  <small class="form-text text-danger" v-for="error of v$.garanties.$errors" :key="error.$uid">{{ error.$message }}</small>
                </div>
              </div>

              <div v-if="isClient">
                <h6 class="mt-4 mb-3">Informations sur les garants</h6>
                <div class="row">
                  <div class="col-md-6">
                    <div class="card mb-3">
                      <div class="card-header">Garant 1</div>
                      <div class="card-body">
                        <div class="form-group">
                          <label class="form-control-label" for="pret-nomGarant1"> Nom complet du garant </label>
                          <input
                            type="text"
                            class="form-control"
                            name="nomGarant1"
                            id="pret-nomGarant1"
                            v-model="pret.nomGarant1"
                            placeholder="Nom et prénom(s) du garant"
                          />
                        </div>
                        <div class="form-group">
                          <label class="form-control-label" for="pret-photoGarant1"> Photo d'identité du garant </label>
                          <input
                            type="file"
                            class="form-control"
                            id="pret-photoGarant1"
                            name="photoGarant1"
                            accept="image/*"
                            @change="handleFileUpload($event, 'photoGarant1')"
                          />
                          <small class="form-text text-muted">Format accepté: JPG, PNG</small>
                        </div>
                        <div class="form-group">
                          <label class="form-control-label" for="pret-cniGarant1"> Photo de la carte d'identité (CNI) </label>
                          <input
                            type="file"
                            class="form-control"
                            id="pret-cniGarant1"
                            name="cniGarant1"
                            accept="image/*,.pdf"
                            @change="handleFileUpload($event, 'cniGarant1')"
                          />
                          <small class="form-text text-muted">Format accepté: JPG, PNG, PDF</small>
                        </div>
                        <div class="form-group">
                          <label class="form-control-label" for="pret-telephoneGarant1"> Numéro de téléphone </label>
                          <input
                            type="tel"
                            class="form-control"
                            name="telephoneGarant1"
                            id="pret-telephoneGarant1"
                            v-model="pret.telephoneGarant1"
                            placeholder="Ex: +237 6XX XX XX XX"
                          />
                        </div>
                        <div class="form-group">
                          <label class="form-control-label" for="pret-emailGarant1"> Email </label>
                          <input
                            type="email"
                            class="form-control"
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
                    <div class="card mb-3">
                      <div class="card-header">Garant 2 (optionnel)</div>
                      <div class="card-body">
                        <div class="form-group">
                          <label class="form-control-label" for="pret-nomGarant2"> Nom complet du garant </label>
                          <input
                            type="text"
                            class="form-control"
                            name="nomGarant2"
                            id="pret-nomGarant2"
                            v-model="pret.nomGarant2"
                            placeholder="Nom et prénom(s) du garant"
                          />
                        </div>
                        <div class="form-group">
                          <label class="form-control-label" for="pret-photoGarant2"> Photo d'identité du garant </label>
                          <input
                            type="file"
                            class="form-control"
                            id="pret-photoGarant2"
                            name="photoGarant2"
                            accept="image/*"
                            @change="handleFileUpload($event, 'photoGarant2')"
                          />
                          <small class="form-text text-muted">Format accepté: JPG, PNG</small>
                        </div>
                        <div class="form-group">
                          <label class="form-control-label" for="pret-cniGarant2"> Photo de la carte d'identité (CNI) </label>
                          <input
                            type="file"
                            class="form-control"
                            id="pret-cniGarant2"
                            name="cniGarant2"
                            accept="image/*,.pdf"
                            @change="handleFileUpload($event, 'cniGarant2')"
                          />
                          <small class="form-text text-muted">Format accepté: JPG, PNG, PDF</small>
                        </div>
                        <div class="form-group">
                          <label class="form-control-label" for="pret-telephoneGarant2"> Numéro de téléphone </label>
                          <input
                            type="tel"
                            class="form-control"
                            name="telephoneGarant2"
                            id="pret-telephoneGarant2"
                            v-model="pret.telephoneGarant2"
                            placeholder="Ex: +237 6XX XX XX XX"
                          />
                        </div>
                        <div class="form-group">
                          <label class="form-control-label" for="pret-emailGarant2"> Email </label>
                          <input
                            type="email"
                            class="form-control"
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

                <div class="form-group">
                  <label class="form-control-label" for="pret-engagementGarants"> Engagements des garants </label>
                  <textarea
                    class="form-control"
                    name="engagementGarants"
                    id="pret-engagementGarants"
                    rows="3"
                    v-model="pret.engagementGarants"
                    placeholder="Décrivez les engagements pris par les garants..."
                  ></textarea>
                </div>

                <div class="form-group">
                  <label class="form-control-label" for="pret-collateral"> Collatéral éventuel (biens en garantie) </label>
                  <textarea
                    class="form-control"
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
                  <small class="form-text text-danger" v-for="error of v$.reference.$errors" :key="error.$uid">{{ error.$message }}</small>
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
        <div>
          <button type="button" id="cancel-save" data-cy="entityCreateCancelButton" class="btn btn-secondary" @click="previousState()">
            <font-awesome-icon icon="ban"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.cancel')"></span>
          </button>
          <button
            type="submit"
            id="save-entity"
            data-cy="entityCreateSaveButton"
            :disabled="v$.$invalid || isSaving"
            class="btn btn-primary"
          >
            <font-awesome-icon icon="save"></font-awesome-icon>&nbsp;
            <span v-if="isClient">Envoyer la demande</span>
            <span v-else v-text="t$('entity.action.save')"></span>
          </button>
        </div>
      </form>
    </div>
  </div>
</template>
<script lang="ts" src="./pret-update.component.ts"></script>
