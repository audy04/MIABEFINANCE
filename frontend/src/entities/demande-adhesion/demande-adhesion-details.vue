<template>
  <div class="page-container">
    <div class="content-container">
      <div class="card main-card">
        <div class="card-header bg-info text-white">
          <div class="d-flex justify-content-between align-items-center">
            <h2 class="mb-0">
              <font-awesome-icon icon="user-plus" class="mr-2"></font-awesome-icon>
              <span>Détails de la Demande d'Adhésion</span>
            </h2>
          </div>
        </div>

        <div class="card-body" v-if="demandeAdhesion">
          <div class="row">
            <div class="col-md-6">
              <dl class="jh-entity-details">
                <dt>ID</dt>
                <dd>{{ demandeAdhesion.id }}</dd>

                <dt>Date de Demande</dt>
                <dd>{{ formatDate(demandeAdhesion.dateDemande) }}</dd>

                <dt>Statut</dt>
                <dd>
                  <b-badge :variant="getStatutVariant(demandeAdhesion.statut)" class="p-2">
                    {{ formatStatut(demandeAdhesion.statut) }}
                  </b-badge>
                </dd>

                <dt>Date de Traitement</dt>
                <dd>{{ formatDate(demandeAdhesion.dateTraitement) }}</dd>
              </dl>
            </div>

            <div class="col-md-6">
              <dl class="jh-entity-details">
                <dt>Client</dt>
                <dd>
                  <div v-if="demandeAdhesion.client">
                    <router-link :to="{ name: 'ClientView', params: { clientId: demandeAdhesion.client.id } }">
                      {{ demandeAdhesion.client.nom }} {{ demandeAdhesion.client.prenoms }}
                    </router-link>
                    <br />
                    <small class="text-muted">{{ demandeAdhesion.client.email }}</small>
                  </div>
                  <span v-else>-</span>
                </dd>

                <dt>Tontine</dt>
                <dd>
                  <div v-if="demandeAdhesion.tontine">
                    <router-link :to="{ name: 'TontineView', params: { tontineId: demandeAdhesion.tontine.id } }">
                      {{ demandeAdhesion.tontine.nom }}
                    </router-link>
                    <br />
                    <small class="text-muted">Code: {{ demandeAdhesion.tontine.codeTontine }}</small>
                  </div>
                  <span v-else>-</span>
                </dd>

                <dt>Agent Traitant</dt>
                <dd>
                  <div v-if="demandeAdhesion.agentTraitant">
                    {{ demandeAdhesion.agentTraitant.nom }} {{ demandeAdhesion.agentTraitant.prenoms }}
                  </div>
                  <span v-else>Non encore traité</span>
                </dd>

                <dt v-if="demandeAdhesion.justificatif">Justificatif</dt>
                <dd v-if="demandeAdhesion.justificatif">
                  <div class="alert alert-info">{{ demandeAdhesion.justificatif }}</div>
                </dd>
              </dl>
            </div>
          </div>
        </div>

        <div class="card-footer">
          <button type="button" @click="previousState()" class="btn btn-secondary">
            <font-awesome-icon icon="arrow-left"></font-awesome-icon>&nbsp;<span>Retour</span>
          </button>
          <div v-if="demandeAdhesion.statut === 'EN_ATTENTE'" class="float-right">
            <button type="button" @click="approuver()" class="btn btn-success mr-2">
              <font-awesome-icon icon="check"></font-awesome-icon>&nbsp;<span>Approuver</span>
            </button>
            <button type="button" @click="rejeter()" class="btn btn-danger">
              <font-awesome-icon icon="times"></font-awesome-icon>&nbsp;<span>Rejeter</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, inject, ref, type Ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';
import Swal from 'sweetalert2';

import DemandeAdhesionService from './demande-adhesion.service';
import { type IDemandeAdhesion } from '@/shared/model/demande-adhesion.model';
import { useAlertService } from '@/shared/alert/alert.service';

export default defineComponent({
  name: 'DemandeAdhesionDetails',
  setup() {
    const route = useRoute();
    const router = useRouter();

    const demandeAdhesionService = inject('demandeAdhesionService', () => new DemandeAdhesionService());
    const alertService = inject('alertService', () => useAlertService(), true);

    const demandeAdhesion: Ref<IDemandeAdhesion> = ref({});
    const agentId: Ref<number | null> = ref(null);

    const loadAgentId = async () => {
      try {
        const accountResponse = await axios.get('/api/account');
        const agentsResponse = await axios.get('/api/agents');
        const agent = agentsResponse.data.find((a: any) => a.user?.login === accountResponse.data.login);
        if (agent) {
          agentId.value = agent.id;
        }
      } catch (error) {
        console.error('Erreur chargement agent:', error);
      }
    };

    const retrieveDemandeAdhesion = async (demandeAdhesionId: number) => {
      try {
        const res = await demandeAdhesionService().find(demandeAdhesionId);
        demandeAdhesion.value = res;
      } catch (error: any) {
        alertService.showHttpError(error.response);
      }
    };

    onMounted(async () => {
      await loadAgentId();
      if (route.params?.demandeAdhesionId) {
        await retrieveDemandeAdhesion(route.params.demandeAdhesionId as any);
      }
    });

    const previousState = () => router.go(-1);

    const approuver = async () => {
      if (!agentId.value) {
        alertService.showError('Agent non identifié');
        return;
      }

      const result = await Swal.fire({
        title: 'Approuver la demande',
        html: `<p>Voulez-vous approuver la demande d'adhésion de <strong>${demandeAdhesion.value.client?.nom}</strong> pour la tontine <strong>${demandeAdhesion.value.tontine?.nom}</strong> ?</p>`,
        icon: 'question',
        showCancelButton: true,
        confirmButtonText: 'Approuver',
        cancelButtonText: 'Annuler',
        confirmButtonColor: '#28a745',
        cancelButtonColor: '#6c757d',
      });

      if (result.isConfirmed) {
        try {
          await axios.put(`/api/agent/demandes-adhesion/${demandeAdhesion.value.id}/approuver`, null, {
            params: { agentId: agentId.value },
          });

          await Swal.fire({
            icon: 'success',
            title: 'Demande approuvée',
            text: "La demande d'adhésion a été approuvée avec succès. Le client a été ajouté à la tontine.",
            confirmButtonColor: '#28a745',
          });

          await retrieveDemandeAdhesion(route.params.demandeAdhesionId as any);
        } catch (error: any) {
          console.error('Erreur approbation:', error);
          await Swal.fire({
            icon: 'error',
            title: 'Erreur',
            text: "Une erreur s'est produite lors de l'approbation de la demande.",
            confirmButtonColor: '#dc3545',
          });
        }
      }
    };

    const rejeter = async () => {
      if (!agentId.value) {
        alertService.showError('Agent non identifié');
        return;
      }

      const result = await Swal.fire({
        title: 'Rejeter la demande',
        html: `<p>Veuillez indiquer le motif du rejet de la demande d'adhésion de <strong>${demandeAdhesion.value.client?.nom}</strong> :</p>`,
        input: 'textarea',
        inputPlaceholder: 'Saisir le motif du rejet...',
        inputAttributes: {
          'aria-label': 'Motif du rejet',
          rows: '4',
        },
        showCancelButton: true,
        confirmButtonText: 'Rejeter',
        cancelButtonText: 'Annuler',
        confirmButtonColor: '#dc3545',
        cancelButtonColor: '#6c757d',
        inputValidator: value => {
          if (!value || value.trim() === '') {
            return 'Le justificatif est obligatoire pour rejeter une demande !';
          }
          return null;
        },
      });

      if (result.isConfirmed && result.value) {
        try {
          await axios.put(`/api/agent/demandes-adhesion/${demandeAdhesion.value.id}/rejeter`, null, {
            params: {
              agentId: agentId.value,
              justificatif: result.value.trim(),
            },
          });

          await Swal.fire({
            icon: 'success',
            title: 'Demande rejetée',
            text: "La demande d'adhésion a été rejetée. Le justificatif a été envoyé au client.",
            confirmButtonColor: '#28a745',
          });

          await retrieveDemandeAdhesion(route.params.demandeAdhesionId as any);
        } catch (error: any) {
          console.error('Erreur rejet:', error);
          await Swal.fire({
            icon: 'error',
            title: 'Erreur',
            text: "Une erreur s'est produite lors du rejet de la demande.",
            confirmButtonColor: '#dc3545',
          });
        }
      }
    };

    const formatDate = (date: any) => {
      if (!date) return '-';
      const options: Intl.DateTimeFormatOptions = { day: 'numeric', month: 'long', year: 'numeric' };
      return new Date(date).toLocaleDateString('fr-FR', options);
    };

    const formatStatut = (statut: string) => {
      const mapping: Record<string, string> = {
        EN_ATTENTE: 'En attente',
        APPROUVEE: 'Approuvée',
        REJETEE: 'Rejetée',
      };
      return mapping[statut] || statut;
    };

    const getStatutVariant = (statut: string) => {
      const variants: Record<string, string> = {
        EN_ATTENTE: 'warning',
        APPROUVEE: 'success',
        REJETEE: 'danger',
      };
      return variants[statut] || 'secondary';
    };

    return {
      demandeAdhesion,
      previousState,
      approuver,
      rejeter,
      formatDate,
      formatStatut,
      getStatutVariant,
    };
  },
});
</script>

<style scoped>
.page-container {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.content-container {
  flex-grow: 1;
  padding: 2rem;
}

.main-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border: none;
}

.card-header {
  border-radius: 12px 12px 0 0 !important;
  padding: 1rem 1.5rem;
}

.jh-entity-details dt {
  font-weight: 600;
  color: #2c3e50;
  margin-top: 1rem;
}

.jh-entity-details dd {
  margin-bottom: 0.5rem;
}
</style>
