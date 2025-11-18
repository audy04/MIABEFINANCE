<template>
  <div class="page-layout">
    <SidebarAgent class="sidebar" />

    <div class="main-content">
      <div class="form-container">
        <div class="card form-card">
          <div class="card-header">
            <h2 class="form-title" id="miabefinanceApp.client.home.createOrEditLabel" data-cy="ClientCreateUpdateHeading">
              <i class="fas fa-user"></i>
              {{ t$('miabefinanceApp.client.home.createOrEditLabel') }}
            </h2>
          </div>

          <div class="card-body">
            <form name="editForm" novalidate @submit.prevent="save()" class="needs-validation">
              <div class="form-grid">
                <!-- ID Field (hidden when creating) -->
                <div class="form-group animated-input" v-if="client.id">
                  <label for="id" v-text="t$('global.field.id')"></label>
                  <input type="text" class="form-control" id="id" name="id" v-model="client.id" readonly disabled />
                </div>

                <!-- Nom Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="nom"
                      id="client-nom"
                      data-cy="nom"
                      :class="{ 'is-valid': !v$.nom.$invalid, 'is-invalid': v$.nom.$invalid }"
                      v-model="v$.nom.$model"
                      required
                      placeholder=" "
                    />
                    <label for="client-nom" v-text="t$('miabefinanceApp.client.nom')"></label>
                    <div class="invalid-feedback" v-if="v$.nom.$anyDirty && v$.nom.$invalid">
                      <small v-for="error of v$.nom.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- PrÃƒÆ’Ã‚Â©noms Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="prenoms"
                      id="client-prenoms"
                      data-cy="prenoms"
                      :class="{ 'is-valid': !v$.prenoms.$invalid, 'is-invalid': v$.prenoms.$invalid }"
                      v-model="v$.prenoms.$model"
                      required
                      placeholder=" "
                    />
                    <label for="client-prenoms" v-text="t$('miabefinanceApp.client.prenoms')"></label>
                    <div class="invalid-feedback" v-if="v$.prenoms.$anyDirty && v$.prenoms.$invalid">
                      <small v-for="error of v$.prenoms.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- TÃƒÆ’Ã‚Â©lÃƒÆ’Ã‚Â©phone Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="telephone"
                      id="client-telephone"
                      data-cy="telephone"
                      :class="{ 'is-valid': !v$.telephone.$invalid, 'is-invalid': v$.telephone.$invalid }"
                      v-model="v$.telephone.$model"
                      required
                      placeholder=" "
                    />
                    <label for="client-telephone" v-text="t$('miabefinanceApp.client.telephone')"></label>
                    <div class="invalid-feedback" v-if="v$.telephone.$anyDirty && v$.telephone.$invalid">
                      <small v-for="error of v$.telephone.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Email Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="email"
                      class="form-control"
                      name="email"
                      id="client-email"
                      data-cy="email"
                      :class="{ 'is-valid': !v$.email.$invalid, 'is-invalid': v$.email.$invalid }"
                      v-model="v$.email.$model"
                      required
                      placeholder=" "
                    />
                    <label for="client-email" v-text="t$('miabefinanceApp.client.email')"></label>
                    <div class="invalid-feedback" v-if="v$.email.$anyDirty && v$.email.$invalid">
                      <small v-for="error of v$.email.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Solde Field (read-only, auto-initialized to 0) -->
                <div class="form-group animated-input" v-if="client.id">
                  <div class="floating-label">
                    <input
                      type="number"
                      class="form-control"
                      name="solde"
                      id="client-solde"
                      data-cy="solde"
                      v-model.number="client.solde"
                      readonly
                      placeholder=" "
                    />
                    <label for="client-solde" v-text="t$('miabefinanceApp.client.solde')"></label>
                  </div>
                  <small class="form-text text-muted">Le solde est initialisÃƒÂ© ÃƒÂ  0 lors de la crÃƒÂ©ation</small>
                </div>

                <!-- Adresse Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="adresse"
                      id="client-adresse"
                      data-cy="adresse"
                      :class="{ 'is-valid': !v$.adresse.$invalid, 'is-invalid': v$.adresse.$invalid }"
                      v-model="v$.adresse.$model"
                      required
                      placeholder=" "
                    />
                    <label for="client-adresse" v-text="t$('miabefinanceApp.client.adresse')"></label>
                    <div class="invalid-feedback" v-if="v$.adresse.$anyDirty && v$.adresse.$invalid">
                      <small v-for="error of v$.adresse.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Numero Compte Field (read-only, auto-generated) -->
                <div class="form-group animated-input" v-if="client.id && client.numeroCompte">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="numeroCompte"
                      id="client-numeroCompte"
                      data-cy="numeroCompte"
                      v-model="client.numeroCompte"
                      readonly
                      disabled
                      placeholder=" "
                    />
                    <label for="client-numeroCompte">NumÃƒÆ’Ã‚Â©ro de Compte</label>
                  </div>
                  <small class="form-text text-muted"
                    >Le numÃƒÆ’Ã‚Â©ro de compte est gÃƒÆ’Ã‚Â©nÃƒÆ’Ã‚Â©rÃƒÆ’Ã‚Â© automatiquement lors de la crÃƒÆ’Ã‚Â©ation</small
                  >
                </div>

                <!-- Actif Field -->
                <div class="form-group animated-input" v-if="client.id">
                  <div class="form-check form-switch">
                    <input class="form-check-input" type="checkbox" id="client-actif" name="actif" v-model="client.actif" />
                    <label class="form-check-label" for="client-actif"> Client Actif </label>
                  </div>
                  <small class="form-text text-muted">
                    {{ client.actif ? 'Le client peut effectuer des opÃƒÆ’Ã‚Â©rations' : 'Le client est dÃƒÆ’Ã‚Â©sactivÃƒÆ’Ã‚Â©' }}
                  </small>
                </div>

                <!-- User Select Field -->
                <div class="form-group">
                  <div class="select-wrapper">
                    <label class="select-label" v-text="t$('miabefinanceApp.client.user')"></label>
                    <select class="form-select" id="client-user" data-cy="user" name="user" v-model="client.user">
                      <option :value="null" disabled selected>SÃƒÆ’Ã‚Â©lectionnez un utilisateur</option>
                      <option
                        :value="client.user && userOption.id === client.user.id ? client.user : userOption"
                        v-for="userOption in users"
                        :key="userOption.id"
                      >
                        {{ userOption.login }}
                      </option>
                    </select>
                    <i class="fas fa-chevron-down select-arrow"></i>
                  </div>
                </div>

                <!-- Tontines: Les clients feront eux-mÃªmes une demande d'adhÃ©sion -->
                <!-- Le champ tontines est retirÃ© du formulaire de crÃ©ation -->

                <!-- Agent Select Field -->
                <div class="form-group">
                  <div class="select-wrapper">
                    <label class="select-label" v-text="t$('miabefinanceApp.client.agent')"></label>
                    <select class="form-select" id="client-agent" data-cy="agent" name="agent" v-model="client.agent">
                      <option :value="null" disabled selected>SÃƒÆ’Ã‚Â©lectionnez un agent</option>
                      <option
                        :value="client.agent && agentOption.id === client.agent.id ? client.agent : agentOption"
                        v-for="agentOption in agents"
                        :key="agentOption.id"
                      >
                        {{ agentOption.nom }}
                      </option>
                    </select>
                    <i class="fas fa-chevron-down select-arrow"></i>
                  </div>
                </div>
              </div>

              <!-- Action Buttons -->
              <div class="form-actions">
                <button
                  type="button"
                  id="cancel-save"
                  data-cy="entityCreateCancelButton"
                  class="btn btn-outline-secondary cancel-btn"
                  @click="previousState()"
                >
                  <i class="fas fa-times"></i> {{ t$('entity.action.cancel') }}
                </button>
                <button
                  type="submit"
                  id="save-entity"
                  data-cy="entityCreateSaveButton"
                  :disabled="v$.$invalid || isSaving"
                  class="btn btn-primary save-btn"
                  :class="{ 'btn-loading': isSaving }"
                >
                  <span v-if="!isSaving"><i class="fas fa-save"></i> {{ t$('entity.action.save') }}</span>
                  <span v-else><i class="fas fa-spinner fa-spin"></i> Enregistrement...</span>
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { type Ref, computed, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import { useVuelidate } from '@vuelidate/core';

import ClientService from './client.service';
import { useValidation } from '@/shared/composables';
import { useAlertService } from '@/shared/alert/alert.service';

import UserService from '@/entities/user/user.service';
import TontineService from '@/entities/tontine/tontine.service';
import { type ITontine } from '@/shared/model/tontine.model';
import AgentService from '@/entities/agent/agent.service';
import { type IAgent } from '@/shared/model/agent.model';
import { Client, type IClient } from '@/shared/model/client.model';
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'ClientUpdate',
  components: {
    SidebarAgent,
  },
  setup() {
    const clientService = inject('clientService', () => new ClientService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const client: Ref<IClient> = ref(new Client());
    const userService = inject('userService', () => new UserService());
    const users: Ref<Array<any>> = ref([]);

    const tontineService = inject('tontineService', () => new TontineService());
    const tontines: Ref<ITontine[]> = ref([]);

    const agentService = inject('agentService', () => new AgentService());
    const agents: Ref<IAgent[]> = ref([]);
    const isSaving = ref(false);
    const currentLanguage = inject('currentLanguage', () => computed(() => navigator.language ?? 'fr'), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);

    const retrieveClient = async clientId => {
      try {
        const res = await clientService().find(clientId);
        client.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    if (route.params?.clientId) {
      retrieveClient(route.params.clientId);
    }

    const initRelationships = () => {
      userService()
        .retrieve()
        .then(res => {
          users.value = res.data;
        });
      tontineService()
        .retrieve()
        .then(res => {
          tontines.value = res.data;
        });
      agentService()
        .retrieve()
        .then(res => {
          agents.value = res.data;
        });
    };

    initRelationships();

    const { t: t$ } = useI18n();
    const validations = useValidation();
    const validationRules = {
      nom: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      prenoms: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      telephone: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      email: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      solde: {},
      adresse: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      user: {},
      tontines: {},
      prets: {},
      transactions: {},
      agent: {},
    };
    const v$ = useVuelidate(validationRules, client as any);
    v$.value.$validate();

    return {
      clientService,
      alertService,
      client,
      previousState,
      isSaving,
      currentLanguage,
      users,
      tontines,
      agents,
      v$,
      t$,
    };
  },
  created(): void {
    this.client.tontines = [];
    // Initialiser le solde à 0 par défaut pour les nouveaux clients
    if (!this.client.id) {
      this.client.solde = 0;
    }
  },
  methods: {
    save(): void {
      this.isSaving = true;
      if (this.client.id) {
        this.clientService()
          .update(this.client)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showInfo(this.t$('miabefinanceApp.client.updated', { param: param.id }));
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      } else {
        this.clientService()
          .create(this.client)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showSuccess(this.t$('miabefinanceApp.client.created', { param: param.id }).toString());
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      }
    },

    getSelected(selectedVals, option, pkField = 'id'): any {
      if (selectedVals) {
        return selectedVals.find(value => option[pkField] === value[pkField]) ?? option;
      }
      return option;
    },
  },
});
</script>

<style scoped>
.page-layout {
  display: flex;
  min-height: 100vh;
  background-color: #e4ecf5;
}

.sidebar {
  flex: 0 0 250px;
  background-color: #2c3e50;
  color: white;
  height: 100vh;
  position: sticky;
  top: 0;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
}

.main-content {
  flex: 1;
  padding: 2rem;
  overflow-y: auto;
}

.form-container {
  max-width: 900px;
  margin: 0 auto;
}

.form-card {
  border: none;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.card-header {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
  padding: 1.5rem;
}

.form-title {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.card-body {
  padding: 2rem;
  background-color: white;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.floating-label {
  position: relative;
}

.floating-label label {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  padding: 1rem 0.75rem;
  pointer-events: none;
  transform-origin: 0 0;
  transition: all 0.2s ease;
  color: #6c757d;
}

.floating-label input:focus ~ label,
.floating-label input:not(:placeholder-shown) ~ label {
  transform: translateY(-0.5rem) scale(0.8);
  padding: 0 0.25rem;
  background: white;
  color: #3498db;
}

.form-control {
  padding: 1rem 0.75rem;
  border: 1px solid #ced4da;
  border-radius: 8px;
  width: 100%;
  transition:
    border-color 0.15s ease-in-out,
    box-shadow 0.15s ease-in-out;
}

.form-control:focus {
  border-color: #3498db;
  box-shadow: 0 0 0 0.25rem rgba(52, 152, 219, 0.25);
}

.is-invalid {
  border-color: #e74c3c;
}

.is-invalid:focus {
  box-shadow: 0 0 0 0.25rem rgba(231, 76, 60, 0.25);
}

.invalid-feedback {
  color: #e74c3c;
  font-size: 0.875rem;
  margin-top: 0.25rem;
}

.select-wrapper {
  position: relative;
}

.select-label {
  display: block;
  margin-bottom: 0.5rem;
  color: #495057;
  font-weight: 500;
}

.form-select {
  appearance: none;
  padding: 1rem 2.5rem 1rem 0.75rem;
  border: 1px solid #ced4da;
  border-radius: 8px;
  width: 100%;
  background-color: white;
  cursor: pointer;
}

.form-select[multiple] {
  height: auto;
  padding: 0.75rem;
}

.select-arrow {
  position: absolute;
  right: 1rem;
  top: 50%;
  transform: translateY(-50%);
  pointer-events: none;
  color: #6c757d;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 2rem;
}

.btn {
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.2s ease;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  border: none;
  cursor: pointer;
}

.btn-primary {
  background-color: #3498db;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background-color: #2980b9;
}

.btn-primary:disabled {
  background-color: #bdc3c7;
  cursor: not-allowed;
}

.btn-outline-secondary {
  background-color: transparent;
  border: 1px solid #6c757d;
  color: #6c757d;
}

.btn-outline-secondary:hover {
  background-color: #f8f9fa;
}

.btn-loading span {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.animated-input {
  animation: fadeIn 0.3s ease forwards;
}

.animated-input:nth-child(1) {
  animation-delay: 0.1s;
}
.animated-input:nth-child(2) {
  animation-delay: 0.2s;
}
.animated-input:nth-child(3) {
  animation-delay: 0.3s;
}
.animated-input:nth-child(4) {
  animation-delay: 0.4s;
}
.animated-input:nth-child(5) {
  animation-delay: 0.5s;
}
.animated-input:nth-child(6) {
  animation-delay: 0.6s;
}
.animated-input:nth-child(7) {
  animation-delay: 0.7s;
}
.animated-input:nth-child(8) {
  animation-delay: 0.8s;
}

@media (max-width: 768px) {
  .page-layout {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
    height: 150px;
    position: relative;
  }

  .main-content {
    padding: 1rem;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .form-actions {
    flex-direction: column;
  }

  .btn {
    width: 100%;
    justify-content: center;
  }
}
</style>
