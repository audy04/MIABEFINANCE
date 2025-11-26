<template>
  <div class="page-layout">
    <SidebarAgent class="sidebar" />

    <div class="main-content">
      <!-- Header moderne -->
      <div class="page-header">
        <div class="header-content">
          <button class="btn-back" @click="previousState()">
            <font-awesome-icon icon="arrow-left"></font-awesome-icon>
            <span>Retour</span>
          </button>
          <div class="header-title">
            <div class="title-icon">
              <font-awesome-icon icon="hand-holding-usd"></font-awesome-icon>
            </div>
            <h1>{{ t$('miabefinanceApp.tontine.home.createOrEditLabel') }}</h1>
          </div>
        </div>
      </div>

      <div class="form-container">
        <div class="card form-card">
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
                    <small class="form-text text-muted">Format: TONT-2024-AB</small>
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

                <!-- Statut Field - Read only for new tontines -->
                <div class="form-group" v-if="tontine.id">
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
              </div>

              <!-- Action Buttons -->
              <div class="form-actions">
                <button type="button" id="cancel-save" data-cy="entityCreateCancelButton" class="btn-cancel" @click="previousState()">
                  <font-awesome-icon icon="times"></font-awesome-icon>
                  <span>{{ t$('entity.action.cancel') }}</span>
                </button>
                <button
                  type="submit"
                  id="save-entity"
                  data-cy="entityCreateSaveButton"
                  :disabled="v$.$invalid || isSaving"
                  class="btn-save"
                  :class="{ 'btn-loading': isSaving }"
                >
                  <span v-if="!isSaving">
                    <font-awesome-icon icon="save"></font-awesome-icon>
                    {{ t$('entity.action.save') }}
                  </span>
                  <span v-else>
                    <font-awesome-icon icon="spinner" spin></font-awesome-icon>
                    Enregistrement...
                  </span>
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
      statut: 'ACTIVE', // Statut automatiquement défini sur ACTIVE à la création
      agence: null,
      clients: [],
    });

    const agenceService = inject('agenceService', () => new AgenceService());
    const agences: Ref<IAgence[]> = ref([]);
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
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

/* Sidebar styles are defined in the SidebarAgent component */

.main-content {
  flex: 1;
  margin-left: 300px;
  padding: 0;
  overflow-y: auto;
  width: calc(100% - 300px);
}

/* Header */
.page-header {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  padding: 2rem 2.5rem;
  color: white;
  position: sticky;
  top: 0;
  overflow: hidden;
  margin-bottom: 2rem;
  z-index: 100;
}

.page-header::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(253, 152, 34, 0.1) 0%, transparent 70%);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 2rem;
  position: relative;
  z-index: 2;
}

.btn-back {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: white;
  padding: 0.75rem 1.25rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.btn-back:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateX(-5px);
}

.header-title {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.title-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(253, 152, 34, 0.3);
}

.title-icon svg {
  font-size: 1.8rem;
  color: white;
}

.header-title h1 {
  margin: 0;
  font-size: 2rem;
  font-weight: 700;
  background: linear-gradient(135deg, #fff 0%, #fd9822 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.form-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 2.5rem 2.5rem;
}

.form-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
  overflow: hidden;
}

.card-body {
  padding: 2.5rem;
  background-color: white;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.form-group {
  margin-bottom: 0;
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
  color: #64748b;
  font-weight: 500;
}

.floating-label input:focus ~ label,
.floating-label input:not(:placeholder-shown) ~ label {
  transform: translateY(-0.5rem) scale(0.85);
  padding: 0 0.25rem;
  background: rgb(254, 253, 253);
  color: #fd9822;
  font-weight: 400;
  height: 20px;
}

.form-control {
  padding: 1rem 0.75rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  width: 100%;
  transition: all 0.3s ease;
  font-size: 1rem;
  background: white;
  color: #334155;
}

.form-control:focus {
  outline: none;
  border-color: #1a4d6d;
  box-shadow: 0 0 0 3px rgba(26, 77, 109, 0.1);
}

.form-control:disabled {
  background-color: #f1f5f9;
  color: #94a3b8;
  cursor: not-allowed;
}

.is-valid {
  border-color: #16a34a !important;
}

.is-valid:focus {
  box-shadow: 0 0 0 3px rgba(34, 197, 94, 0.1) !important;
}

.is-invalid {
  border-color: #dc2626 !important;
}

.is-invalid:focus {
  box-shadow: 0 0 0 3px rgba(220, 38, 38, 0.1) !important;
}

.invalid-feedback {
  color: #dc2626;
  font-size: 0.875rem;
  margin-top: 0.5rem;
  display: block;
}

.form-text {
  display: block;
  margin-top: 0.5rem;
  font-size: 0.875rem;
}

.text-muted {
  color: #64748b;
}

.select-wrapper {
  position: relative;
}

.select-label {
  display: block;
  margin-bottom: 0.5rem;
  color: #0e2f45;
  font-weight: 600;
  font-size: 0.95rem;
}

.form-select {
  appearance: none;
  padding: 1rem 2.5rem 1rem 0.75rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  width: 100%;
  background-color: white;
  cursor: pointer;
  font-size: 1rem;
  color: #334155;
  transition: all 0.3s ease;
}

.form-select:focus {
  outline: none;
  border-color: #1a4d6d;
  box-shadow: 0 0 0 3px rgba(26, 77, 109, 0.1);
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
  color: #fd9822;
  font-size: 0.875rem;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 2px solid #e5e7eb;
}

.btn-cancel,
.btn-save {
  padding: 0.875rem 1.75rem;
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 0.75rem;
  border: none;
  cursor: pointer;
  font-size: 1rem;
}

.btn-cancel {
  background: #f1f5f9;
  color: #64748b;
  border: 2px solid #e5e7eb;
}

.btn-cancel:hover {
  background: #e5e7eb;
  color: #334155;
  transform: translateY(-2px);
}

.btn-save {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(253, 152, 34, 0.3);
}

.btn-save:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(253, 152, 34, 0.4);
}

.btn-save:disabled {
  background: #cbd5e1;
  color: #94a3b8;
  cursor: not-allowed;
  box-shadow: none;
  opacity: 0.6;
}

.btn-loading span {
  display: flex;
  align-items: center;
  gap: 0.75rem;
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

@media (max-width: 1024px) {
  .sidebar {
    width: 280px;
  }

  .main-content {
    margin-left: 280px;
    width: calc(100% - 280px);
  }

  .page-header {
    padding: 1.5rem 1.5rem;
  }

  .header-content {
    flex-wrap: wrap;
    gap: 1rem;
  }

  .form-container {
    padding: 0 1.5rem 1.5rem;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .page-layout {
    flex-direction: column;
  }

  .sidebar {
    position: relative;
    width: 100%;
    height: auto;
  }

  .main-content {
    margin-left: 0;
    width: 100%;
  }

  .page-header {
    padding: 1rem;
  }

  .header-title h1 {
    font-size: 1.5rem;
  }

  .title-icon {
    width: 50px;
    height: 50px;
  }

  .title-icon svg {
    font-size: 1.5rem;
  }

  .form-container {
    padding: 0 1rem 1rem;
  }

  .card-body {
    padding: 1.5rem;
  }

  .form-actions {
    flex-direction: column;
  }

  .btn-cancel,
  .btn-save {
    width: 100%;
    justify-content: center;
  }
}
</style>
