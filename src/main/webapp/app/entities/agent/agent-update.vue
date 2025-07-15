<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <form name="editForm" novalidate @submit.prevent="save()">
        <h2
          id="miabefinanceApp.agent.home.createOrEditLabel"
          data-cy="AgentCreateUpdateHeading"
          v-text="t$('miabefinanceApp.agent.home.createOrEditLabel')"
        ></h2>
        <div>
          <div class="form-group" v-if="agent.id">
            <label for="id" v-text="t$('global.field.id')"></label>
            <input type="text" class="form-control" id="id" name="id" v-model="agent.id" readonly />
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.agent.nom')" for="agent-nom"></label>
            <input
              type="text"
              class="form-control"
              name="nom"
              id="agent-nom"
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
            <label class="form-control-label" v-text="t$('miabefinanceApp.agent.prenoms')" for="agent-prenoms"></label>
            <input
              type="text"
              class="form-control"
              name="prenoms"
              id="agent-prenoms"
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
            <label class="form-control-label" v-text="t$('miabefinanceApp.agent.telephone')" for="agent-telephone"></label>
            <input
              type="text"
              class="form-control"
              name="telephone"
              id="agent-telephone"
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
            <label class="form-control-label" v-text="t$('miabefinanceApp.agent.email')" for="agent-email"></label>
            <input
              type="text"
              class="form-control"
              name="email"
              id="agent-email"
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
            <label class="form-control-label" v-text="t$('miabefinanceApp.agent.user')" for="agent-user"></label>
            <select class="form-control" id="agent-user" data-cy="user" name="user" v-model="agent.user" required>
              <option v-if="!agent.user" :value="null" selected></option>
              <option
                :value="agent.user && userOption.id === agent.user.id ? agent.user : userOption"
                v-for="userOption in users"
                :key="userOption.id"
              >
                {{ userOption.login }}
              </option>
            </select>
          </div>
          <div v-if="v$.user.$anyDirty && v$.user.$invalid">
            <small class="form-text text-danger" v-for="error of v$.user.$errors" :key="error.$uid">{{ error.$message }}</small>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.agent.agence')" for="agent-agence"></label>
            <select class="form-control" id="agent-agence" data-cy="agence" name="agence" v-model="agent.agence" required>
              <option v-if="!agent.agence" :value="null" selected></option>
              <option
                :value="agent.agence && agenceOption.id === agent.agence.id ? agent.agence : agenceOption"
                v-for="agenceOption in agences"
                :key="agenceOption.id"
              >
                {{ agenceOption.nom }}
              </option>
            </select>
          </div>
          <div v-if="v$.agence.$anyDirty && v$.agence.$invalid">
            <small class="form-text text-danger" v-for="error of v$.agence.$errors" :key="error.$uid">{{ error.$message }}</small>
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
<script lang="ts" src="./agent-update.component.ts"></script>
