import { type IAgence } from '@/shared/model/agence.model';
import { type IClient } from '@/shared/model/client.model';
import { type IAgent } from '@/shared/model/agent.model';

import { type Frequence } from '@/shared/model/enumerations/frequence.model';
import { type StatutTontine } from '@/shared/model/enumerations/statut-tontine.model';
export interface ITontine {
  id?: number;
  codeTontine?: string;
  nom?: string;
  description?: string;
  montantCotisation?: number;
  frequence?: keyof typeof Frequence;
  dateDebut?: Date;
  dateFin?: Date;
  statut?: keyof typeof StatutTontine;
  nombreMaxParticipants?: number;
  agence?: IAgence;
  clients?: IClient[] | null;
  demandeSuppressionEnvoyee?: boolean | null;
  dateDemandeSuppression?: Date | null;
  motifDemandeSuppression?: string | null;
  suppressionApprouvee?: boolean | null;
  dateTraitementSuppression?: Date | null;
  motifRefusSuppression?: string | null;
  agentDemandeurSuppression?: IAgent | null;
}

export class Tontine implements ITontine {
  constructor(
    public id?: number,
    public codeTontine?: string,
    public nom?: string,
    public description?: string,
    public montantCotisation?: number,
    public frequence?: keyof typeof Frequence,
    public dateDebut?: Date,
    public dateFin?: Date,
    public statut?: keyof typeof StatutTontine,
    public nombreMaxParticipants?: number,
    public agence?: IAgence,
    public clients?: IClient[] | null,
    public demandeSuppressionEnvoyee?: boolean | null,
    public dateDemandeSuppression?: Date | null,
    public motifDemandeSuppression?: string | null,
    public suppressionApprouvee?: boolean | null,
    public dateTraitementSuppression?: Date | null,
    public motifRefusSuppression?: string | null,
    public agentDemandeurSuppression?: IAgent | null,
  ) {}
}
