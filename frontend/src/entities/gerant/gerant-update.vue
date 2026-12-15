<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <form name="editForm" novalidate @submit.prevent="save()">
        <h2
          id="miabefinanceApp.gerant.home.createOrEditLabel"
          data-cy="GerantCreateUpdateHeading"
          v-text="t$('miabefinanceApp.gerant.home.createOrEditLabel')"
        ></h2>
        <div>
          <div class="form-group" v-if="gerant.id">
            <label for="id" v-text="t$('global.field.id')"></label>
            <input type="text" class="form-control" id="id" name="id" v-model="gerant.id" readonly />
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.gerant.nom')" for="gerant-nom"></label>
            <input
              type="text"
              class="form-control"
              name="nom"
              id="gerant-nom"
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
            <label class="form-control-label" v-text="t$('miabefinanceApp.gerant.prenoms')" for="gerant-prenoms"></label>
            <input
              type="text"
              class="form-control"
              name="prenoms"
              id="gerant-prenoms"
              data-cy="prenoms"
              :class="{ valid: !v$.prenoms.$invalid, invalid: v$.prenoms.$invalid }"
              v-model="v$.prenoms.$model"
              required
            />
            <div v-if="v$.prenoms.$anyDirty && v$.prenoms.$invalid">
              <small class="form-text text-danger" v-for="error of v$.prenoms.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.gerant.email')" for="gerant-email"></label>
            <input
              type="text"
              class="form-control"
              name="email"
              id="gerant-email"
              data-cy="email"
              :class="{ valid: !v$.email.$invalid, invalid: v$.email.$invalid }"
              v-model="v$.email.$model"
              required
            />
            <div v-if="v$.email.$anyDirty && v$.email.$invalid">
              <small class="form-text text-danger" v-for="error of v$.email.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.gerant.telephone')" for="gerant-telephone"></label>
            <input
              type="text"
              class="form-control"
              name="telephone"
              id="gerant-telephone"
              data-cy="telephone"
              :class="{ valid: !v$.telephone.$invalid, invalid: v$.telephone.$invalid }"
              v-model="v$.telephone.$model"
              required
            />
            <div v-if="v$.telephone.$anyDirty && v$.telephone.$invalid">
              <small class="form-text text-danger" v-for="error of v$.telephone.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.gerant.user')" for="gerant-user"></label>
            <select class="form-control" id="gerant-user" data-cy="user" name="user" v-model="gerant.user">
              <option :value="null"></option>
              <option
                :value="gerant.user && userOption.id === gerant.user.id ? gerant.user : userOption"
                v-for="userOption in users"
                :key="userOption.id"
              >
                {{ userOption.login }}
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
<script lang="ts" src="./gerant-update.component.ts"></script>
