<template>
  <div class="row justify-content-center">
    <div class="col-8">
      <form name="editForm" novalidate @submit.prevent="save()">
        <h2
          id="miabefinanceApp.transaction.home.createOrEditLabel"
          data-cy="TransactionCreateUpdateHeading"
          v-text="t$('miabefinanceApp.transaction.home.createOrEditLabel')"
        ></h2>
        <div>
          <div class="form-group" v-if="transaction.id">
            <label for="id" v-text="t$('global.field.id')"></label>
            <input type="text" class="form-control" id="id" name="id" v-model="transaction.id" readonly />
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.transaction.montant')" for="transaction-montant"></label>
            <input
              type="text"
              class="form-control"
              name="montant"
              id="transaction-montant"
              data-cy="montant"
              :class="{ valid: !v$.montant.$invalid, invalid: v$.montant.$invalid }"
              v-model="v$.montant.$model"
              required
            />
            <div v-if="v$.montant.$anyDirty && v$.montant.$invalid">
              <small class="form-text text-danger" v-for="error of v$.montant.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label
              class="form-control-label"
              v-text="t$('miabefinanceApp.transaction.typeTransaction')"
              for="transaction-typeTransaction"
            ></label>
            <select
              class="form-control"
              name="typeTransaction"
              :class="{ valid: !v$.typeTransaction.$invalid, invalid: v$.typeTransaction.$invalid }"
              v-model="v$.typeTransaction.$model"
              id="transaction-typeTransaction"
              data-cy="typeTransaction"
              required
            >
              <option
                v-for="transactionType in transactionTypeValues"
                :key="transactionType"
                :value="transactionType"
                :label="t$('miabefinanceApp.TransactionType.' + transactionType)"
              >
                {{ transactionType }}
              </option>
            </select>
            <div v-if="v$.typeTransaction.$anyDirty && v$.typeTransaction.$invalid">
              <small class="form-text text-danger" v-for="error of v$.typeTransaction.$errors" :key="error.$uid">{{
                error.$message
              }}</small>
            </div>
          </div>
          <div class="form-group">
            <label
              class="form-control-label"
              v-text="t$('miabefinanceApp.transaction.modePaiement')"
              for="transaction-modePaiement"
            ></label>
            <select
              class="form-control"
              name="modePaiement"
              :class="{ valid: !v$.modePaiement.$invalid, invalid: v$.modePaiement.$invalid }"
              v-model="v$.modePaiement.$model"
              id="transaction-modePaiement"
              data-cy="modePaiement"
              required
            >
              <option
                v-for="modePaiement in modePaiementValues"
                :key="modePaiement"
                :value="modePaiement"
                :label="t$('miabefinanceApp.ModePaiement.' + modePaiement)"
              >
                {{ modePaiement }}
              </option>
            </select>
            <div v-if="v$.modePaiement.$anyDirty && v$.modePaiement.$invalid">
              <small class="form-text text-danger" v-for="error of v$.modePaiement.$errors" :key="error.$uid">{{ error.$message }}</small>
            </div>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.transaction.client')" for="transaction-client"></label>
            <select class="form-control" id="transaction-client" data-cy="client" name="client" v-model="transaction.client" required>
              <option v-if="!transaction.client" :value="null" selected></option>
              <option
                :value="transaction.client && clientOption.id === transaction.client.id ? transaction.client : clientOption"
                v-for="clientOption in clients"
                :key="clientOption.id"
              >
                {{ clientOption.nom }}
              </option>
            </select>
          </div>
          <div v-if="v$.client.$anyDirty && v$.client.$invalid">
            <small class="form-text text-danger" v-for="error of v$.client.$errors" :key="error.$uid">{{ error.$message }}</small>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.transaction.tontine')" for="transaction-tontine"></label>
            <select class="form-control" id="transaction-tontine" data-cy="tontine" name="tontine" v-model="transaction.tontine" required>
              <option v-if="!transaction.tontine" :value="null" selected></option>
              <option
                :value="transaction.tontine && tontineOption.id === transaction.tontine.id ? transaction.tontine : tontineOption"
                v-for="tontineOption in tontines"
                :key="tontineOption.id"
              >
                {{ tontineOption.nom }}
              </option>
            </select>
          </div>
          <div v-if="v$.tontine.$anyDirty && v$.tontine.$invalid">
            <small class="form-text text-danger" v-for="error of v$.tontine.$errors" :key="error.$uid">{{ error.$message }}</small>
          </div>
          <div class="form-group">
            <label class="form-control-label" v-text="t$('miabefinanceApp.transaction.pret')" for="transaction-pret"></label>
            <select class="form-control" id="transaction-pret" data-cy="pret" name="pret" v-model="transaction.pret" required>
              <option v-if="!transaction.pret" :value="null" selected></option>
              <option
                :value="transaction.pret && pretOption.id === transaction.pret.id ? transaction.pret : pretOption"
                v-for="pretOption in prets"
                :key="pretOption.id"
              >
                {{ pretOption.montant }}
              </option>
            </select>
          </div>
          <div v-if="v$.pret.$anyDirty && v$.pret.$invalid">
            <small class="form-text text-danger" v-for="error of v$.pret.$errors" :key="error.$uid">{{ error.$message }}</small>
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
<script lang="ts" src="./transaction-update.component.ts"></script>
