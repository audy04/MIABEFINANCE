<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <form name="editForm" novalidate @submit.prevent="save()">
        <h2
          id="miabefinanceApp.tontine.home.createOrEditLabel"
          data-cy="TontineCreateUpdateHeading"
          v-text="t$('miabefinanceApp.tontine.home.createOrEditLabel')"
        ></h2>
        <div>
          <div class="form-group" v-if="tontine.id">
            <label for="id" v-text="t$('global.field.id')"></label>
            <input type="text" class="form-control" id="id" name="id" v-model="tontine.id" readonly />
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.tontine.codeTontine')" for="tontine-codeTontine"></label>
            <input
              type="text"
              class="form-control"
              name="codeTontine"
              id="tontine-codeTontine"
              data-cy="codeTontine"
              :class="{ valid: !v$.codeTontine.$invalid, invalid: v$.codeTontine.$invalid }"
              v-model="v$.codeTontine.$model"
              required
            />
            <div v-if="v$.codeTontine.$anyDirty && v$.codeTontine.$invalid">
              <small class="form-text text-danger" v-for="error of v$.codeTontine.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.tontine.nom')" for="tontine-nom"></label>
            <input
              type="text"
              class="form-control"
              name="nom"
              id="tontine-nom"
              data-cy="nom"
              :class="{ valid: !v$.nom.$invalid, invalid: v$.nom.$invalid }"
              v-model="v$.nom.$model"
              required
            />
            <div v-if="v$.nom.$anyDirty && v$.nom.$invalid">
              <small class="form-text text-danger" v-for="error of v$.nom.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.tontine.description')" for="tontine-description"></label>
            <input
              type="text"
              class="form-control"
              name="description"
              id="tontine-description"
              data-cy="description"
              :class="{ valid: !v$.description.$invalid, invalid: v$.description.$invalid }"
              v-model="v$.description.$model"
              required
            />
            <div v-if="v$.description.$anyDirty && v$.description.$invalid">
              <small class="form-text text-danger" v-for="error of v$.description.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label
              class="form-control-label"
              v-text="t$('miabefinanceApp.tontine.montantCotisation')"
              for="tontine-montantCotisation"
            ></label>
            <input
              type="number"
              class="form-control"
              name="montantCotisation"
              id="tontine-montantCotisation"
              data-cy="montantCotisation"
              :class="{ valid: !v$.montantCotisation.$invalid, invalid: v$.montantCotisation.$invalid }"
              v-model.number="v$.montantCotisation.$model"
              required
            />
            <div v-if="v$.montantCotisation.$anyDirty && v$.montantCotisation.$invalid">
              <small class="form-text text-danger" v-for="error of v$.montantCotisation.$errors" :key="error.$uid">{{
                error.$message
              }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.tontine.frequence')" for="tontine-frequence"></label>
            <select
              class="form-control"
              name="frequence"
              :class="{ valid: !v$.frequence.$invalid, invalid: v$.frequence.$invalid }"
              v-model="v$.frequence.$model"
              id="tontine-frequence"
              data-cy="frequence"
              required
            >
              <option
                v-for="frequence in frequenceValues"
                :key="frequence"
                :value="frequence"
                :label="t$('miabefinanceApp.Frequence.' + frequence)"
              >
                {{ frequence }}
              </option>
            </select>
            <div v-if="v$.frequence.$anyDirty && v$.frequence.$invalid">
              <small class="form-text text-danger" v-for="error of v$.frequence.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.tontine.dateDebut')" for="tontine-dateDebut"></label>
            <b-input-group class="mb-3">
              <b-input-group-prepend>
                <b-form-datepicker
                  aria-controls="tontine-dateDebut"
                  v-model="v$.dateDebut.$model"
                  name="dateDebut"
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
                id="tontine-dateDebut"
                data-cy="dateDebut"
                type="text"
                class="form-control"
                name="dateDebut"
                :class="{ valid: !v$.dateDebut.$invalid, invalid: v$.dateDebut.$invalid }"
                v-model="v$.dateDebut.$model"
                required
              />
            </b-input-group>
            <div v-if="v$.dateDebut.$anyDirty && v$.dateDebut.$invalid">
              <small class="form-text text-danger" v-for="error of v$.dateDebut.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.tontine.dateFin')" for="tontine-dateFin"></label>
            <b-input-group class="mb-3">
              <b-input-group-prepend>
                <b-form-datepicker
                  aria-controls="tontine-dateFin"
                  v-model="v$.dateFin.$model"
                  name="dateFin"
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
                id="tontine-dateFin"
                data-cy="dateFin"
                type="text"
                class="form-control"
                name="dateFin"
                :class="{ valid: !v$.dateFin.$invalid, invalid: v$.dateFin.$invalid }"
                v-model="v$.dateFin.$model"
                required
              />
            </b-input-group>
            <div v-if="v$.dateFin.$anyDirty && v$.dateFin.$invalid">
              <small class="form-text text-danger" v-for="error of v$.dateFin.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.tontine.statut')" for="tontine-statut"></label>
            <select
              class="form-control"
              name="statut"
              :class="{ valid: !v$.statut.$invalid, invalid: v$.statut.$invalid }"
              v-model="v$.statut.$model"
              id="tontine-statut"
              data-cy="statut"
              required
            >
              <option
                v-for="statutTontine in statutTontineValues"
                :key="statutTontine"
                :value="statutTontine"
                :label="t$('miabefinanceApp.StatutTontine.' + statutTontine)"
              >
                {{ statutTontine }}
              </option>
            </select>
            <div v-if="v$.statut.$anyDirty && v$.statut.$invalid">
              <small class="form-text text-danger" v-for="error of v$.statut.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.tontine.agence')" for="tontine-agence"></label>
            <select class="form-control" id="tontine-agence" data-cy="agence" name="agence" v-model="tontine.agence" required>
              <option v-if="!tontine.agence" :value="null" selected></option>
              <option
                :value="tontine.agence && agenceOption.id === tontine.agence.id ? tontine.agence : agenceOption"
                v-for="agenceOption in agences"
                :key="agenceOption.id"
              >
                {{ agenceOption.codeAgence }}
              </option>
            </select>
          </div>
          <div v-if="v$.agence.$anyDirty && v$.agence.$invalid">
            <small class="form-text text-danger" v-for="error of v$.agence.$errors" :key="error.$uid">{{ error.$message }}</small>
          </div>
          <div class="form-group">
            <label v-text="t$('miabefinanceApp.tontine.clients')" for="tontine-clients"></label>
            <select
              class="form-control"
              id="tontine-clients"
              data-cy="clients"
              multiple
              name="clients"
              v-if="tontine.clients !== undefined"
              v-model="tontine.clients"
            >
              <option :value="getSelected(tontine.clients, clientOption, 'id')" v-for="clientOption in clients" :key="clientOption.id">
                {{ clientOption.nom }}
              </option>
            </select>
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
<script lang="ts" src="./tontine-update.component.ts"></script>
