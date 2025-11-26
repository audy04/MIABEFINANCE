import { type Ref, computed, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import { useVuelidate } from '@vuelidate/core';
import axios from 'axios';

import PretService from './pret.service';
import { useValidation } from '@/shared/composables';
import { useAlertService } from '@/shared/alert/alert.service';

import ClientService from '@/entities/client/client.service';
import { type IClient } from '@/shared/model/client.model';
import AgentService from '@/entities/agent/agent.service';
import { type IAgent } from '@/shared/model/agent.model';
import { type IPret, Pret } from '@/shared/model/pret.model';
import { StatutPret } from '@/shared/model/enumerations/statut-pret.model';
import { useStore } from '@/store';
import SidebarClient from '@/Sidebar/sidebar-client.vue';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'PretUpdate',
  components: {
    SidebarClient,
  },
  setup() {
    const pretService = inject('pretService', () => new PretService());
    const alertService = inject('alertService', () => useAlertService(), true);
    const store = useStore();

    const pret: Ref<IPret> = ref(new Pret());

    const clientService = inject('clientService', () => new ClientService());

    const clients: Ref<IClient[]> = ref([]);

    const agentService = inject('agentService', () => new AgentService());

    const agents: Ref<IAgent[]> = ref([]);
    const statutPretValues: Ref<string[]> = ref(Object.keys(StatutPret));
    const isSaving = ref(false);
    const currentLanguage = inject('currentLanguage', () => computed(() => navigator.language ?? 'fr'), true);

    const route = useRoute();
    const router = useRouter();

    const isClient = computed(() => {
      return store.account?.authorities?.includes('ROLE_CLIENT') || false;
    });

    const previousState = () => router.go(-1);

    const retrievePret = async pretId => {
      try {
        const res = await pretService().find(pretId);
        pret.value = res;
      } catch (error) {
        alertService.showHttpError(error.response);
      }
    };

    if (route.params?.pretId) {
      retrievePret(route.params.pretId);
    }

    const initRelationships = () => {
      clientService()
        .retrieve()
        .then(res => {
          clients.value = res.data;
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

    // Validations conditionnelles selon le rôle
    const validationRules = computed(() => {
      if (isClient.value) {
        // Validations simplifiées pour les clients
        return {
          montant: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          duree: {
            required: validations.required(t$('entity.validation.required').toString()),
            integer: validations.integer(t$('entity.validation.number').toString()),
            min: validations.minValue(t$('entity.validation.min', { min: 1 }).toString(), 1),
          },
          raison: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          garanties: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          datedemande: {},
          dateApproval: {},
          tauxInteret: {},
          statut: {},
          reference: {},
          client: {},
          agent: {},
          transactions: {},
        };
      } else {
        // Validations complètes pour les agents
        return {
          montant: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          datedemande: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          dateApproval: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          tauxInteret: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          duree: {
            required: validations.required(t$('entity.validation.required').toString()),
            integer: validations.integer(t$('entity.validation.number').toString()),
            min: validations.minValue(t$('entity.validation.min', { min: 1 }).toString(), 1),
          },
          raison: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          garanties: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          statut: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          reference: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          client: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          agent: {
            required: validations.required(t$('entity.validation.required').toString()),
          },
          transactions: {},
        };
      }
    });

    const v$ = useVuelidate(validationRules, pret as any);
    v$.value.$validate();

    return {
      pretService,
      alertService,
      pret,
      previousState,
      statutPretValues,
      isSaving,
      currentLanguage,
      clients,
      agents,
      isClient,
      v$,
      t$,
    };
  },
  created(): void {},
  methods: {
    handleFileUpload(event: Event, fieldName: string): void {
      const target = event.target as HTMLInputElement;
      const file = target.files?.[0];

      if (!file) {
        return;
      }

      // Validation de la taille du fichier (max 5MB)
      const maxSize = 5 * 1024 * 1024; // 5MB
      if (file.size > maxSize) {
        this.alertService.showError('Le fichier est trop volumineux. Taille maximale: 5MB');
        target.value = '';
        return;
      }

      // Convertir le fichier en base64
      const reader = new FileReader();
      reader.onload = e => {
        const base64 = e.target?.result as string;
        // Stocker le fichier en base64 dans le modèle
        (this.pret as any)[fieldName] = base64;
      };

      reader.onerror = () => {
        this.alertService.showError('Erreur lors de la lecture du fichier');
        target.value = '';
      };

      reader.readAsDataURL(file);
    },

    save(): void {
      this.isSaving = true;
      if (this.pret.id) {
        this.pretService()
          .update(this.pret)
          .then(param => {
            this.isSaving = false;
            this.previousState();
            this.alertService.showInfo(this.t$('miabefinanceApp.pret.updated', { param: param.id }));
          })
          .catch(error => {
            this.isSaving = false;
            this.alertService.showHttpError(error.response);
          });
      } else {
        // Utiliser l'endpoint client si c'est un client
        if (this.isClient) {
          axios
            .post('/api/client/pret', this.pret)
            .then(response => {
              this.isSaving = false;
              this.alertService.showSuccess('Votre demande de prêt a été envoyée avec succès. Elle sera traitée par un agent.');
              // Rediriger vers le dashboard client au lieu de '/'
              this.$router.push('/dashboard-client');
            })
            .catch(error => {
              this.isSaving = false;
              this.alertService.showHttpError(error.response);
            });
        } else {
          this.pretService()
            .create(this.pret)
            .then(param => {
              this.isSaving = false;
              this.previousState();
              this.alertService.showSuccess(this.t$('miabefinanceApp.pret.created', { param: param.id }).toString());
            })
            .catch(error => {
              this.isSaving = false;
              this.alertService.showHttpError(error.response);
            });
        }
      }
    },
  },
});
