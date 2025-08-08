<template>
  <div class="page-layout">
    <SidebarGerant class="sidebar" />

    <div class="main-content">
      <div class="form-container">
        <div class="card form-card">
          <div class="card-header">
            <h2 class="form-title" id="miabefinanceApp.agent.home.createOrEditLabel" data-cy="AgentCreateUpdateHeading">
              <i class="fas fa-user-tie"></i>
              {{ t$('miabefinanceApp.agent.home.createOrEditLabel') }}
            </h2>
          </div>

          <div class="card-body">
            <form name="editForm" novalidate @submit.prevent="save()" class="needs-validation">
              <div class="form-grid">
                <!-- ID Field (hidden when creating) -->
                <div class="form-group animated-input" v-if="agent.id">
                  <div class="floating-label">
                    <input type="text" class="form-control" id="id" name="id" v-model="agent.id" readonly disabled placeholder=" " />
                    <label for="id" v-text="t$('global.field.id')"></label>
                  </div>
                </div>

                <!-- Nom Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="nom"
                      id="agent-nom"
                      data-cy="nom"
                      :class="{ 'is-valid': !v$.nom.$invalid, 'is-invalid': v$.nom.$invalid }"
                      v-model="v$.nom.$model"
                      required
                      placeholder=" "
                      @blur="v$.nom.$touch()"
                    />
                    <label for="agent-nom" v-text="t$('miabefinanceApp.agent.nom')"></label>
                    <div class="invalid-feedback" v-if="v$.nom.$anyDirty && v$.nom.$invalid">
                      <small v-for="error of v$.nom.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Prénoms Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="prenoms"
                      id="agent-prenoms"
                      data-cy="prenoms"
                      :class="{ 'is-valid': !v$.prenoms.$invalid, 'is-invalid': v$.prenoms.$invalid }"
                      v-model="v$.prenoms.$model"
                      required
                      placeholder=" "
                      @blur="v$.prenoms.$touch()"
                    />
                    <label for="agent-prenoms" v-text="t$('miabefinanceApp.agent.prenoms')"></label>
                    <div class="invalid-feedback" v-if="v$.prenoms.$anyDirty && v$.prenoms.$invalid">
                      <small v-for="error of v$.prenoms.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Téléphone Field -->
                <div class="form-group animated-input">
                  <div class="floating-label with-icon">
                    <i class="input-icon fas fa-phone"></i>
                    <input
                      type="text"
                      class="form-control"
                      name="telephone"
                      id="agent-telephone"
                      data-cy="telephone"
                      :class="{ 'is-valid': !v$.telephone.$invalid, 'is-invalid': v$.telephone.$invalid }"
                      v-model="v$.telephone.$model"
                      required
                      placeholder=" "
                      @blur="v$.telephone.$touch()"
                    />
                    <label for="agent-telephone" v-text="t$('miabefinanceApp.agent.telephone')"></label>
                    <div class="invalid-feedback" v-if="v$.telephone.$anyDirty && v$.telephone.$invalid">
                      <small v-for="error of v$.telephone.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Email Field -->
                <div class="form-group animated-input">
                  <div class="floating-label with-icon">
                    <i class="input-icon fas fa-envelope"></i>
                    <input
                      type="email"
                      class="form-control"
                      name="email"
                      id="agent-email"
                      data-cy="email"
                      :class="{ 'is-valid': !v$.email.$invalid, 'is-invalid': v$.email.$invalid }"
                      v-model="v$.email.$model"
                      required
                      placeholder=" "
                      @blur="v$.email.$touch()"
                    />
                    <label for="agent-email" v-text="t$('miabefinanceApp.agent.email')"></label>
                    <div class="invalid-feedback" v-if="v$.email.$anyDirty && v$.email.$invalid">
                      <small v-for="error of v$.email.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Adresse Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="adresse"
                      id="agent-adresse"
                      data-cy="adresse"
                      :class="{ 'is-valid': !v$.adresse.$invalid, 'is-invalid': v$.adresse.$invalid }"
                      v-model="v$.adresse.$model"
                      required
                      placeholder=" "
                      @blur="v$.adresse.$touch()"
                    />
                    <label for="agent-adresse" v-text="t$('miabefinanceApp.agent.adresse')"></label>
                    <div class="invalid-feedback" v-if="v$.adresse.$anyDirty && v$.adresse.$invalid">
                      <small v-for="error of v$.adresse.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Situation Matrimoniale Field -->
                <div class="form-group">
                  <div class="select-wrapper">
                    <label class="select-label" v-text="t$('miabefinanceApp.agent.situationMatrimoniale')"></label>
                    <select
                      class="form-select"
                      id="agent-situationMatrimoniale"
                      data-cy="situationMatrimoniale"
                      :class="{ 'is-valid': !v$.situationMatrimoniale.$invalid, 'is-invalid': v$.situationMatrimoniale.$invalid }"
                      v-model="v$.situationMatrimoniale.$model"
                      required
                      @blur="v$.situationMatrimoniale.$touch()"
                    >
                      <option value="" disabled selected>Sélectionnez une situation</option>
                      <option
                        v-for="situationMatrimoniale in situationMatrimonialeValues"
                        :key="situationMatrimoniale"
                        :value="situationMatrimoniale"
                      >
                        {{ t$('miabefinanceApp.SituationMatrimoniale.' + situationMatrimoniale) }}
                      </option>
                    </select>
                    <i class="fas fa-chevron-down select-arrow"></i>
                    <div class="invalid-feedback" v-if="v$.situationMatrimoniale.$anyDirty && v$.situationMatrimoniale.$invalid">
                      <small v-for="error of v$.situationMatrimoniale.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Lieu de Naissance Field -->
                <div class="form-group animated-input">
                  <div class="floating-label">
                    <input
                      type="text"
                      class="form-control"
                      name="lieuNaissance"
                      id="agent-lieuNaissance"
                      data-cy="lieuNaissance"
                      :class="{ 'is-valid': !v$.lieuNaissance.$invalid, 'is-invalid': v$.lieuNaissance.$invalid }"
                      v-model="v$.lieuNaissance.$model"
                      required
                      placeholder=" "
                      @blur="v$.lieuNaissance.$touch()"
                    />
                    <label for="agent-lieuNaissance" v-text="t$('miabefinanceApp.agent.lieuNaissance')"></label>
                    <div class="invalid-feedback" v-if="v$.lieuNaissance.$anyDirty && v$.lieuNaissance.$invalid">
                      <small v-for="error of v$.lieuNaissance.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Date de Naissance Field -->
                <div class="form-group">
                  <label class="select-label" v-text="t$('miabefinanceApp.agent.dateNaissance')"></label>
                  <div class="datepicker-wrapper">
                    <b-form-datepicker
                      v-model="v$.dateNaissance.$model"
                      :class="{ 'is-valid': !v$.dateNaissance.$invalid, 'is-invalid': v$.dateNaissance.$invalid }"
                      :locale="currentLanguage"
                      button-only
                      today-button
                      reset-button
                      close-button
                      @context="onDatepickerContext"
                      class="form-control datepicker-input"
                    ></b-form-datepicker>
                    <input
                      type="text"
                      class="form-control date-input"
                      id="agent-dateNaissance"
                      data-cy="dateNaissance"
                      :class="{ 'is-valid': !v$.dateNaissance.$invalid, 'is-invalid': v$.dateNaissance.$invalid }"
                      v-model="v$.dateNaissance.$model"
                      required
                      @blur="v$.dateNaissance.$touch()"
                      readonly
                    />
                    <div class="invalid-feedback" v-if="v$.dateNaissance.$anyDirty && v$.dateNaissance.$invalid">
                      <small v-for="error of v$.dateNaissance.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- User Field -->
                <div class="form-group">
                  <div class="select-wrapper">
                    <label class="select-label" v-text="t$('miabefinanceApp.agent.user')"></label>
                    <select
                      class="form-select"
                      id="agent-user"
                      data-cy="user"
                      :class="{ 'is-valid': !v$.user.$invalid, 'is-invalid': v$.user.$invalid }"
                      v-model="agent.user"
                      required
                      @blur="v$.user.$touch()"
                    >
                      <option value="" disabled selected>Sélectionnez un utilisateur</option>
                      <option v-for="userOption in users" :key="userOption.id" :value="userOption">
                        {{ userOption.login }}
                      </option>
                    </select>
                    <i class="fas fa-chevron-down select-arrow"></i>
                    <div class="invalid-feedback" v-if="v$.user.$anyDirty && v$.user.$invalid">
                      <small v-for="error of v$.user.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
                  </div>
                </div>

                <!-- Agence Field -->
                <div class="form-group">
                  <div class="select-wrapper">
                    <label class="select-label" v-text="t$('miabefinanceApp.agent.agence')"></label>
                    <select
                      class="form-select"
                      id="agent-agence"
                      data-cy="agence"
                      :class="{ 'is-valid': !v$.agence.$invalid, 'is-invalid': v$.agence.$invalid }"
                      v-model="agent.agence"
                      required
                      @blur="v$.agence.$touch()"
                    >
                      <option value="" disabled selected>Sélectionnez une agence</option>
                      <option v-for="agenceOption in agences" :key="agenceOption.id" :value="agenceOption">
                        {{ agenceOption.nom }}
                      </option>
                    </select>
                    <i class="fas fa-chevron-down select-arrow"></i>
                    <div class="invalid-feedback" v-if="v$.agence.$anyDirty && v$.agence.$invalid">
                      <small v-for="error of v$.agence.$errors" :key="error.$uid">{{ error.$message }}</small>
                    </div>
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

<script lang="ts" src="./agent-update.component.ts"></script>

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

.floating-label.with-icon label {
  left: 2rem;
}

.floating-label.with-icon .input-icon {
  position: absolute;
  left: 0.75rem;
  top: 50%;
  transform: translateY(-50%);
  color: #6c757d;
}

.floating-label input:focus ~ label,
.floating-label input:not(:placeholder-shown) ~ label {
  transform: translateY(-0.5rem) scale(0.8);
  padding: 0 0.25rem;
  height: 1px;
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

.floating-label.with-icon input {
  padding-left: 2.5rem;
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

.datepicker-wrapper {
  position: relative;
}

.datepicker-input {
  position: absolute;
  left: 0;
  top: 0;
  width: 40px;
  height: 100%;
  opacity: 0;
  cursor: pointer;
}

.date-input {
  padding-left: 3rem;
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
