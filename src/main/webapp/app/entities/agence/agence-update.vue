<template>
  <div class="page-layout">
    <SidebarGerant class="sidebar" />

    <div class="main-content">
      <div class="form-container">
        <div class="card form-card">
          <div class="card-header">
            <h2 class="form-title" id="miabefinanceApp.agence.home.createOrEditLabel" data-cy="AgenceCreateUpdateHeading">
              <i class="fas fa-building"></i>
              {{ t$('miabefinanceApp.agence.home.createOrEditLabel') }}
            </h2>
          </div>

          <div class="card-body">
            <form name="editForm" novalidate @submit.prevent="save()" class="needs-validation">
              <div class="form-grid">
                <!-- ID Field (hidden when creating) -->
                <div class="form-group animated-input" v-if="agence.id">
                  <label for="id" v-text="t$('global.field.id')"></label>
                  <input type="text" class="form-control" id="id" name="id" v-model="agence.id" readonly disabled />
                </div>

                <!-- Nom Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="nom"
                      id="agence-nom"
                      data-cy="nom"
                      :class="{ 'is-valid': !v$.nom.$invalid, 'is-invalid': v$.nom.$invalid }"
                      v-model="v$.nom.$model"
                      required
                      placeholder=" "
                    />
                    <label for="agence-nom" v-text="t$('miabefinanceApp.agence.nom')"></label>
                    <div class="invalid-feedback" v-if="v$.nom.$anyDirty && v$.nom.$invalid">
                      <small v-for="error of v$.nom.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Localisation Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="localisation"
                      id="agence-localisation"
                      data-cy="localisation"
                      :class="{ 'is-valid': !v$.localisation.$invalid, 'is-invalid': v$.localisation.$invalid }"
                      v-model="v$.localisation.$model"
                      required
                      placeholder=" "
                    />
                    <label for="agence-localisation" v-text="t$('miabefinanceApp.agence.localisation')"></label>
                    <div class="invalid-feedback" v-if="v$.localisation.$anyDirty && v$.localisation.$invalid">
                      <small v-for="error of v$.localisation.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Code Agence Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="codeAgence"
                      id="agence-codeAgence"
                      data-cy="codeAgence"
                      :class="{ 'is-valid': !v$.codeAgence.$invalid, 'is-invalid': v$.codeAgence.$invalid }"
                      v-model="v$.codeAgence.$model"
                      required
                      placeholder=" "
                    />
                    <label for="agence-codeAgence" v-text="t$('miabefinanceApp.agence.codeAgence')"></label>
                    <div class="invalid-feedback" v-if="v$.codeAgence.$anyDirty && v$.codeAgence.$invalid">
                      <small v-for="error of v$.codeAgence.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Contact Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="contact"
                      id="agence-contact"
                      data-cy="contact"
                      :class="{ 'is-valid': !v$.contact.$invalid, 'is-invalid': v$.contact.$invalid }"
                      v-model="v$.contact.$model"
                      required
                      placeholder=" "
                    />
                    <label for="agence-contact" v-text="t$('miabefinanceApp.agence.contact')"></label>
                    <div class="invalid-feedback" v-if="v$.contact.$anyDirty && v$.contact.$invalid">
                      <small v-for="error of v$.contact.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Ville Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="ville"
                      id="agence-ville"
                      data-cy="ville"
                      :class="{ 'is-valid': !v$.ville.$invalid, 'is-invalid': v$.ville.$invalid }"
                      v-model="v$.ville.$model"
                      required
                      placeholder=" "
                    />
                    <label for="agence-ville" v-text="t$('miabefinanceApp.agence.ville')"></label>
                    <div class="invalid-feedback" v-if="v$.ville.$anyDirty && v$.ville.$invalid">
                      <small v-for="error of v$.ville.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Gérant Select Field -->
                <div class="form-group">
                  <div class="select-wrapper">
                    <label class="select-label" v-text="t$('miabefinanceApp.agence.gerant')"></label>
                    <select class="form-select" id="agence-gerant" data-cy="gerant" name="gerant" v-model="agence.gerant">
                      <option :value="null" disabled selected>Sélectionnez un gérant</option>
                      <option
                        :value="agence.gerant && gerantOption.id === agence.gerant.id ? agence.gerant : gerantOption"
                        v-for="gerantOption in gerants"
                        :key="gerantOption.id"
                      >
                        {{ gerantOption.nom }}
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

import AgenceService from './agence.service';
import { useValidation } from '@/shared/composables';
import { useAlertService } from '@/shared/alert/alert.service';

import GerantService from '@/entities/gerant/gerant.service';
import { type IGerant } from '@/shared/model/gerant.model';
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';

import { Agence, type IAgence } from '@/shared/model/agence.model';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'AgenceUpdate',
  components: {
    SidebarGerant,
  },
  setup() {
    const agenceService = inject('agenceService', () => new AgenceService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const agence: Ref<IAgence> = ref(new Agence());

    const gerantService = inject('gerantService', () => new GerantService());

    const gerants: Ref<IGerant[]> = ref([]);
    const isSaving = ref(false);
    const currentLanguage = inject('currentLanguage', () => computed(() => navigator.language ?? 'fr'), true);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);

    const retrieveAgence = async agenceId => {
      try {
        const res = await agenceService().find(agenceId);
        agence.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    if (route.params?.agenceId) {
      retrieveAgence(route.params.agenceId);
    }

    const initRelationships = () => {
      gerantService()
        .retrieve()
        .then(res => {
          gerants.value = res.data;
        });
    };

    initRelationships();

    const { t: t$ } = useI18n();
    const validations = useValidation();
    const validationRules = {
      nom: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      localisation: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      codeAgence: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      contact: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      ville: {
        required: validations.required(t$('entity.validation.required').toString()),
      },
      agents: {},
      gerant: {},
      tontines: {},
    };
    const v$ = useVuelidate(validationRules, agence as any);
    v$.value.$validate();

    return {
      agenceService,
      alertService,
      agence,
      previousState,
      isSaving,
      currentLanguage,
      gerants,
      v$,
      t$,
    };
  },
  created(): void {},
  methods: {
    save(): void {
      this.isSaving = true;
      if (this.agence.id) {
        this.agenceService()
          .update(this.agence)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showInfo(this.t$('miabefinanceApp.agence.updated', { param: param.id }));
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      } else {
        this.agenceService()
          .create(this.agence)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showSuccess(this.t$('miabefinanceApp.agence.created', { param: param.id }).toString());
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      }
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
