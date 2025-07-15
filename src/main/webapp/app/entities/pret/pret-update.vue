<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <form name="editForm" novalidate @submit.prevent="save()">
        <h2
          id="miabefinanceApp.pret.home.createOrEditLabel"
          data-cy="PretCreateUpdateHeading"
          v-text="t$('miabefinanceApp.pret.home.createOrEditLabel')"
        ></h2>
        <div>
          <div class="form-group" v-if="pret.id">
            <label for="id" v-text="t$('global.field.id')"></label>
            <input type="text" class="form-control" id="id" name="id" v-model="pret.id" readonly />
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.pret.montant')" for="pret-montant"></label>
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
              <small class="form-text text-danger" v-for="error of v$.montant.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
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
              <small class="form-text text-danger" v-for="error of v$.datedemande.$errors" :key="error.$uid">{{ error.$message }}</small>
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
              <small class="form-text text-danger" v-for="error of v$.dateApproval.$errors" :key="error.$uid">{{ error.$message }}</small>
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
              <small class="form-text text-danger" v-for="error of v$.tauxInteret.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.pret.duree')" for="pret-duree"></label>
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
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.pret.raison')" for="pret-raison"></label>
            <input
              type="text"
              class="form-control"
              name="raison"
              id="pret-raison"
              data-cy="raison"
              :class="{ valid: !v$.raison.$invalid, invalid: v$.raison.$invalid }"
              v-model="v$.raison.$model"
              required
            />
            <div v-if="v$.raison.$anyDirty && v$.raison.$invalid">
              <small class="form-text text-danger" v-for="error of v$.raison.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.pret.garanties')" for="pret-garanties"></label>
            <input
              type="text"
              class="form-control"
              name="garanties"
              id="pret-garanties"
              data-cy="garanties"
              :class="{ valid: !v$.garanties.$invalid, invalid: v$.garanties.$invalid }"
              v-model="v$.garanties.$model"
              required
            />
            <div v-if="v$.garanties.$anyDirty && v$.garanties.$invalid">
              <small class="form-text text-danger" v-for="error of v$.garanties.$errors" :key="error.$uid">{{ error.$message }}</small>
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
          </div>
          <div v-if="v$.client.$anyDirty && v$.client.$invalid">
            <small class="form-text text-danger" v-for="error of v$.client.$errors" :key="error.$uid">{{ error.$message }}</small>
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
          </div>
          <div v-if="v$.agent.$anyDirty && v$.agent.$invalid">
            <small class="form-text text-danger" v-for="error of v$.agent.$errors" :key="error.$uid">{{ error.$message }}</small>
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
            <font-awesome-icon icon="save"></font-awesome-icon>&nbsp;<span v-text="t$('entity.action.save')"></span>
          </button>
        </div>
      </form>
    </div>
  </div>
</template>
<script lang="ts" src="./pret-update.component.ts"></script>
