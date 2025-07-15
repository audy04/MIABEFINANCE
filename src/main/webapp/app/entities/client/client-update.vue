<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <form name="editForm" novalidate @submit.prevent="save()">
        <h2
          id="miabefinanceApp.client.home.createOrEditLabel"
          data-cy="ClientCreateUpdateHeading"
          v-text="t$('miabefinanceApp.client.home.createOrEditLabel')"
        ></h2>
        <div>
          <div class="form-group" v-if="client.id">
            <label for="id" v-text="t$('global.field.id')"></label>
            <input type="text" class="form-control" id="id" name="id" v-model="client.id" readonly />
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.client.nom')" for="client-nom"></label>
            <input
              type="text"
              class="form-control"
              name="nom"
              id="client-nom"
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
            <label class="form-control-label" v-text="t$('miabefinanceApp.client.prenoms')" for="client-prenoms"></label>
            <input
              type="text"
              class="form-control"
              name="prenoms"
              id="client-prenoms"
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
            <label class="form-control-label" v-text="t$('miabefinanceApp.client.telephone')" for="client-telephone"></label>
            <input
              type="text"
              class="form-control"
              name="telephone"
              id="client-telephone"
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
            <label class="form-control-label" v-text="t$('miabefinanceApp.client.email')" for="client-email"></label>
            <input
              type="text"
              class="form-control"
              name="email"
              id="client-email"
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
            <label class="form-control-label" v-text="t$('miabefinanceApp.client.solde')" for="client-solde"></label>
            <input
              type="number"
              class="form-control"
              name="solde"
              id="client-solde"
              data-cy="solde"
              :class="{ valid: !v$.solde.$invalid, invalid: v$.solde.$invalid }"
              v-model.number="v$.solde.$model"
              required
            />
            <div v-if="v$.solde.$anyDirty && v$.solde.$invalid">
              <small class="form-text text-danger" v-for="error of v$.solde.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.client.adresse')" for="client-adresse"></label>
            <input
              type="text"
              class="form-control"
              name="adresse"
              id="client-adresse"
              data-cy="adresse"
              :class="{ valid: !v$.adresse.$invalid, invalid: v$.adresse.$invalid }"
              v-model="v$.adresse.$model"
              required
            />
            <div v-if="v$.adresse.$anyDirty && v$.adresse.$invalid">
              <small class="form-text text-danger" v-for="error of v$.adresse.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.client.user')" for="client-user"></label>
            <select class="form-control" id="client-user" data-cy="user" name="user" v-model="client.user" required>
              <option v-if="!client.user" :value="null" selected></option>
              <option
                :value="client.user && userOption.id === client.user.id ? client.user : userOption"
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
            <label v-text="t$('miabefinanceApp.client.tontines')" for="client-tontines"></label>
            <select
              class="form-control"
              id="client-tontines"
              data-cy="tontines"
              multiple
              name="tontines"
              v-if="client.tontines !== undefined"
              v-model="client.tontines"
              required
            >
              <option :value="getSelected(client.tontines, tontineOption, 'id')" v-for="tontineOption in tontines" :key="tontineOption.id">
                {{ tontineOption.nom }}
              </option>
            </select>
          </div>
          <div v-if="v$.tontines.$anyDirty && v$.tontines.$invalid">
            <small class="form-text text-danger" v-for="error of v$.tontines.$errors" :key="error.$uid">{{ error.$message }}</small>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.client.agent')" for="client-agent"></label>
            <select class="form-control" id="client-agent" data-cy="agent" name="agent" v-model="client.agent" required>
              <option v-if="!client.agent" :value="null" selected></option>
              <option
                :value="client.agent && agentOption.id === client.agent.id ? client.agent : agentOption"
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
<script lang="ts" src="./client-update.component.ts"></script>
