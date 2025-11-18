<template>
  <div class="page-layout">
    <SidebarAgent class="sidebar" />

    <div class="main-content">
      <div class="form-container">
        <div class="card form-card">
          <div class="card-header">
            <h2 class="form-title" id="miabefinanceApp.tontine.home.createOrEditLabel" data-cy="TontineCreateUpdateHeading">
              <i class="fas fa-hand-holding-usd"></i>
              {{ t$('miabefinanceApp.tontine.home.createOrEditLabel') }}
            </h2>
          </div>

          <div class="card-body">
            <form name="editForm" novalidate @submit.prevent="save()" class="needs-validation">
              <div class="form-grid">
                <!-- ID Field (hidden when creating) -->
                <div class="form-group animated-input" v-if="tontine.id">
                  <label for="id" v-text="t$('global.field.id')"></label>
                  <input type="text" class="form-control" id="id" name="id" v-model="tontine.id" readonly disabled />
                </div>

                <!-- Code Tontine Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="codeTontine"
                      id="tontine-codeTontine"
                      data-cy="codeTontine"
                      :class="{ 'is-valid': isFieldValid('codeTontine'), 'is-invalid': isFieldInvalid('codeTontine') }"
                      v-model="v$.codeTontine.$model"
                      required
                      placeholder=" "
                    />
                    <label for="tontine-codeTontine" v-text="t$('miabefinanceApp.tontine.codeTontine')"></label>
                    <div class="invalid-feedback" v-if="isFieldInvalid('codeTontine')">
                      <small v-for="error of v$.codeTontine.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Nom Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="nom"
                      id="tontine-nom"
                      data-cy="nom"
                      :class="{ 'is-valid': isFieldValid('nom'), 'is-invalid': isFieldInvalid('nom') }"
                      v-model="v$.nom.$model"
                      required
                      placeholder=" "
                    />
                    <label for="tontine-nom" v-text="t$('miabefinanceApp.tontine.nom')"></label>
                    <div class="invalid-feedback" v-if="isFieldInvalid('nom')">
                      <small v-for="error of v$.nom.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Description Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="description"
                      id="tontine-description"
                      data-cy="description"
                      :class="{ 'is-valid': isFieldValid('description'), 'is-invalid': isFieldInvalid('description') }"
                      v-model="v$.description.$model"
                      required
                      placeholder=" "
                    />
                    <label for="tontine-description" v-text="t$('miabefinanceApp.tontine.description')"></label>
                    <div class="invalid-feedback" v-if="isFieldInvalid('description')">
                      <small v-for="error of v$.description.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Montant Cotisation Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="number"
                      class="form-control"
                      name="montantCotisation"
                      id="tontine-montantCotisation"
                      data-cy="montantCotisation"
                      :class="{ 'is-valid': isFieldValid('montantCotisation'), 'is-invalid': isFieldInvalid('montantCotisation') }"
                      v-model.number="v$.montantCotisation.$model"
                      required
                      min="0"
                      step="0.01"
                      placeholder=" "
                    />
                    <label for="tontine-montantCotisation" v-text="t$('miabefinanceApp.tontine.montantCotisation')"></label>
                    <div class="invalid-feedback" v-if="isFieldInvalid('montantCotisation')">
                      <small v-for="error of v$.montantCotisation.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Nombre Max Participants Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="number"
                      class="form-control"
                      name="nombreMaxParticipants"
                      id="tontine-nombreMaxParticipants"
                      data-cy="nombreMaxParticipants"
                      :class="{ 'is-valid': isFieldValid('nombreMaxParticipants'), 'is-invalid': isFieldInvalid('nombreMaxParticipants') }"
                      v-model.number="v$.nombreMaxParticipants.$model"
                      required
                      min="2"
                      placeholder=" "
                    />
                    <label for="tontine-nombreMaxParticipants">Nombre Max Participants</label>
                    <div class="invalid-feedback" v-if="isFieldInvalid('nombreMaxParticipants')">
                      <small v-for="error of v$.nombreMaxParticipants.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Fréquence Field -->
                <div class="form-group">
                  <div class="select-wrapper">
                    <label class="select-label" v-text="t$('miabefinanceApp.tontine.frequence')"></label>
                    <select
                      class="form-select"
                      name="frequence"
                      id="tontine-frequence"
                      data-cy="frequence"
                      :class="{ 'is-valid': isFieldValid('frequence'), 'is-invalid': isFieldInvalid('frequence') }"
                      v-model="v$.frequence.$model"
                      required
                    >
                      <option value="" disabled selected>Sélectionnez une fréquence</option>
                      <option v-for="frequence in frequenceValues" :key="frequence" :value="frequence">
                        {{ t$('miabefinanceApp.Frequence.' + frequence) }}
                      </option>
                    </select>
                    <i class="fas fa-chevron-down select-arrow"></i>
                    <div class="invalid-feedback" v-if="isFieldInvalid('frequence')">
                      <small v-for="error of v$.frequence.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Date Début Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <label class="select-label" v-text="t$('miabefinanceApp.tontine.dateDebut')"></label>
                    <b-input-group>
                      <b-form-datepicker
                        v-model="v$.dateDebut.$model"
                        :locale="currentLanguage"
                        button-only
                        today-button
                        reset-button
                        close-button
                        class="form-control"
                        :class="{ 'is-valid': isFieldValid('dateDebut'), 'is-invalid': isFieldInvalid('dateDebut') }"
                      ></b-form-datepicker>
                      <b-form-input
                        id="tontine-dateDebut"
                        data-cy="dateDebut"
                        type="text"
                        class="form-control"
                        name="dateDebut"
                        :class="{ 'is-valid': isFieldValid('dateDebut'), 'is-invalid': isFieldInvalid('dateDebut') }"
                        v-model="v$.dateDebut.$model"
                        required
                        placeholder=" "
                      />
                    </b-input-group>
                    <div class="invalid-feedback" v-if="isFieldInvalid('dateDebut')">
                      <small v-for="error of v$.dateDebut.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Date Fin Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <label class="select-label" v-text="t$('miabefinanceApp.tontine.dateFin')"></label>
                    <b-input-group>
                      <b-form-datepicker
                        v-model="v$.dateFin.$model"
                        :locale="currentLanguage"
                        button-only
                        today-button
                        reset-button
                        close-button
                        class="form-control"
                        :class="{ 'is-valid': isFieldValid('dateFin'), 'is-invalid': isFieldInvalid('dateFin') }"
                      ></b-form-datepicker>
                      <b-form-input
                        id="tontine-dateFin"
                        data-cy="dateFin"
                        type="text"
                        class="form-control"
                        name="dateFin"
                        :class="{ 'is-valid': isFieldValid('dateFin'), 'is-invalid': isFieldInvalid('dateFin') }"
                        v-model="v$.dateFin.$model"
                        required
                        placeholder=" "
                      />
                    </b-input-group>
                    <div class="invalid-feedback" v-if="isFieldInvalid('dateFin')">
                      <small v-for="error of v$.dateFin.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Statut Field -->
                <div class="form-group">
                  <div class="select-wrapper">
                    <label class="select-label" v-text="t$('miabefinanceApp.tontine.statut')"></label>
                    <select
                      class="form-select"
                      name="statut"
                      id="tontine-statut"
                      data-cy="statut"
                      :class="{ 'is-valid': isFieldValid('statut'), 'is-invalid': isFieldInvalid('statut') }"
                      v-model="v$.statut.$model"
                      required
                    >
                      <option value="" disabled selected>Sélectionnez un statut</option>
                      <option v-for="statutTontine in statutTontineValues" :key="statutTontine" :value="statutTontine">
                        {{ t$('miabefinanceApp.StatutTontine.' + statutTontine) }}
                      </option>
                    </select>
                    <i class="fas fa-chevron-down select-arrow"></i>
                    <div class="invalid-feedback" v-if="isFieldInvalid('statut')">
                      <small v-for="error of v$.statut.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Agence Field -->
                <div class="form-group">
                  <div class="select-wrapper">
                    <label class="select-label" v-text="t$('miabefinanceApp.tontine.agence')"></label>
                    <select
                      class="form-select"
                      id="tontine-agence"
                      data-cy="agence"
                      name="agence"
                      v-model="tontine.agence"
                      required
                      :class="{ 'is-valid': isFieldValid('agence'), 'is-invalid': isFieldInvalid('agence') }"
                    >
                      <option :value="null" disabled selected>Sélectionnez une agence</option>
                      <option v-for="agenceOption in agences" :key="agenceOption.id" :value="agenceOption">
                        {{ agenceOption.codeAgence }} - {{ agenceOption.nom }}
                      </option>
                    </select>
                    <i class="fas fa-chevron-down select-arrow"></i>
                    <div class="invalid-feedback" v-if="isFieldInvalid('agence')">
                      <small v-for="error of v$.agence.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Clients Multi-Select Field -->
                <div class="form-group">
                  <div class="select-wrapper">
                    <label class="select-label" v-text="t$('miabefinanceApp.tontine.clients')"></label>
                    <select class="form-select" id="tontine-clients" data-cy="clients" multiple name="clients" v-model="tontine.clients">
                      <option v-for="clientOption in clients" :key="clientOption.id" :value="clientOption">
                        {{ clientOption.nom }} {{ clientOption.prenoms }}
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
import { type Ref, computed, defineComponent, inject, ref, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import { useVuelidate } from '@vuelidate/core';
import { required, decimal, minValue } from '@vuelidate/validators';

import TontineService from './tontine.service';
import { useAlertService } from '@/shared/alert/alert.service';

import AgenceService from '@/entities/agence/agence.service';
import { type IAgence } from '@/shared/model/agence.model';
import ClientService from '@/entities/client/client.service';
import { type IClient } from '@/shared/model/client.model';
import { Tontine, type ITontine } from '@/shared/model/tontine.model';
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'TontineUpdate',
  components: {
    SidebarAgent,
  },
  setup() {
    const tontineService = inject('tontineService', () => new TontineService());
    const alertService = inject('alertService', () => useAlertService(), true);

    // Initialiser avec des valeurs par défaut
    const tontine: Ref<ITontine> = ref({
      ...new Tontine(),
      codeTontine: '',
      nom: '',
      description: '',
      montantCotisation: 0,
      nombreMaxParticipants: 2,
      frequence: '',
      dateDebut: '',
      dateFin: '',
      statut: '',
      agence: null,
      clients: [],
    });

    const agenceService = inject('agenceService', () => new AgenceService());
    const agences: Ref<IAgence[]> = ref([]);
    const clientService = inject('clientService', () => new ClientService());
    const clients: Ref<IClient[]> = ref([]);
    const isSaving = ref(false);
    const currentLanguage = inject('currentLanguage', () => computed(() => navigator.language ?? 'fr'), true);

    const frequenceValues: Ref<string[]> = ref(['HEBDOMADAIRE', 'MENSUEL', 'TRIMESTRIEL', 'SEMESTRIEL', 'ANNUEL']);
    const statutTontineValues: Ref<string[]> = ref(['ACTIVE', 'SUSPENDUE', 'TERMINE']);

    const route = useRoute();
    const router = useRouter();

    const previousState = () => router.go(-1);

    const retrieveTontine = async (tontineId: string) => {
      try {
        const res = await tontineService().find(tontineId);
        tontine.value = {
          ...res,
          clients: res.clients || [],
        };
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    // Récupérer les données si on est en mode édition
    if (route.params?.tontineId) {
      retrieveTontine(route.params.tontineId as string);
    }

    const initRelationships = () => {
      agenceService()
        .retrieve()
        .then(res => {
          agences.value = res.data;
        })
        .catch(error => {
          console.error('Erreur lors du chargement des agences:', error);
        });

      clientService()
        .retrieve()
        .then(res => {
          clients.value = res.data;
        })
        .catch(error => {
          console.error('Erreur lors du chargement des clients:', error);
        });
    };

    initRelationships();

    const { t: t$ } = useI18n();

    // Règles de validation
    const validationRules = {
      codeTontine: {
        required,
      },
      nom: {
        required,
      },
      description: {
        required,
      },
      montantCotisation: {
        required,
        decimal,
        minValue: minValue(0),
      },
      nombreMaxParticipants: {
        required,
        minValue: minValue(2),
      },
      frequence: {
        required,
      },
      dateDebut: {
        required,
      },
      dateFin: {
        required,
      },
      statut: {
        required,
      },
      agence: {
        required,
      },
      clients: {},
    };

    const v$ = useVuelidate(validationRules, tontine);

    // Méthodes pour vérifier la validation des champs
    const isFieldValid = (fieldName: string) => {
      return v$.value[fieldName] && !v$.value[fieldName].$invalid;
    };

    const isFieldInvalid = (fieldName: string) => {
      return v$.value[fieldName] && v$.value[fieldName].$anyDirty && v$.value[fieldName].$invalid;
    };

    return {
      tontineService,
      alertService,
      tontine,
      previousState,
      frequenceValues,
      statutTontineValues,
      isSaving,
      currentLanguage,
      agences,
      clients,
      v$,
      t$,
      isFieldValid,
      isFieldInvalid,
    };
  },
  methods: {
    async save(): Promise<void> {
      // Déclencher la validation
      const isFormCorrect = await this.v$.$validate();

      if (!isFormCorrect) {
        this.alertService.showError('Veuillez corriger les erreurs dans le formulaire.');
        return;
      }

      this.isSaving = true;
      try {
        if (this.tontine.id) {
          const param = await this.tontineService().update(this.tontine);
          this.alertService.showInfo(this.t$('miabefinanceApp.tontine.updated', { param: param.id }));
        } else {
          const param = await this.tontineService().create(this.tontine);
          this.alertService.showSuccess(this.t$('miabefinanceApp.tontine.created', { param: param.id }).toString());
        }
        this.previousState();
      } catch (error) {
        this.alertService.showHttpError(error.response);
      } finally {
        this.isSaving = false;
      }
    },

    getSelected(selectedVals: any[], option: any, pkField: string = 'id'): any {
      if (selectedVals && selectedVals.length > 0) {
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
