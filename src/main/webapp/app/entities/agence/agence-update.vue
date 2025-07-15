<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <form name="editForm" novalidate @submit.prevent="save()">
        <h2
          id="miabefinanceApp.agence.home.createOrEditLabel"
          data-cy="AgenceCreateUpdateHeading"
          v-text="t$('miabefinanceApp.agence.home.createOrEditLabel')"
        ></h2>
        <div>
          <div class="form-group" v-if="agence.id">
            <label for="id" v-text="t$('global.field.id')"></label>
            <input type="text" class="form-control" id="id" name="id" v-model="agence.id" readonly />
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.agence.nom')" for="agence-nom"></label>
            <input
              type="text"
              class="form-control"
              name="nom"
              id="agence-nom"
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
            <label class="form-control-label" v-text="t$('miabefinanceApp.agence.localisation')" for="agence-localisation"></label>
            <input
              type="text"
              class="form-control"
              name="localisation"
              id="agence-localisation"
              data-cy="localisation"
              :class="{ valid: !v$.localisation.$invalid, invalid: v$.localisation.$invalid }"
              v-model="v$.localisation.$model"
              required
            />
            <div v-if="v$.localisation.$anyDirty && v$.localisation.$invalid">
              <small class="form-text text-danger" v-for="error of v$.localisation.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.agence.codeAgence')" for="agence-codeAgence"></label>
            <input
              type="text"
              class="form-control"
              name="codeAgence"
              id="agence-codeAgence"
              data-cy="codeAgence"
              :class="{ valid: !v$.codeAgence.$invalid, invalid: v$.codeAgence.$invalid }"
              v-model="v$.codeAgence.$model"
              required
            />
            <div v-if="v$.codeAgence.$anyDirty && v$.codeAgence.$invalid">
              <small class="form-text text-danger" v-for="error of v$.codeAgence.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.agence.contact')" for="agence-contact"></label>
            <input
              type="text"
              class="form-control"
              name="contact"
              id="agence-contact"
              data-cy="contact"
              :class="{ valid: !v$.contact.$invalid, invalid: v$.contact.$invalid }"
              v-model="v$.contact.$model"
              required
            />
            <div v-if="v$.contact.$anyDirty && v$.contact.$invalid">
              <small class="form-text text-danger" v-for="error of v$.contact.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.agence.ville')" for="agence-ville"></label>
            <input
              type="text"
              class="form-control"
              name="ville"
              id="agence-ville"
              data-cy="ville"
              :class="{ valid: !v$.ville.$invalid, invalid: v$.ville.$invalid }"
              v-model="v$.ville.$model"
              required
            />
            <div v-if="v$.ville.$anyDirty && v$.ville.$invalid">
              <small class="form-text text-danger" v-for="error of v$.ville.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.agence.gerant')" for="agence-gerant"></label>
            <select class="form-control" id="agence-gerant" data-cy="gerant" name="gerant" v-model="agence.gerant">
              <option :value="null"></option>
              <option
                :value="agence.gerant && gerantOption.id === agence.gerant.id ? agence.gerant : gerantOption"
                v-for="gerantOption in gerants"
                :key="gerantOption.id"
              >
                {{ gerantOption.nom }}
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
<script lang="ts" src="./agence-update.component.ts"></script>
