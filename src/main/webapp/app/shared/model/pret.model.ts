import { type IClient } from '@/shared/model/client.model';
import { type IAgent } from '@/shared/model/agent.model';

import { type StatutPret } from '@/shared/model/enumerations/statut-pret.model';
export interface IPret {
  id?: number;
  montant?: number;
  datedemande?: Date;
  dateApproval?: Date;
  tauxInteret?: number;
  duree?: number;
  raison?: string;
  garanties?: string;
  statut?: keyof typeof StatutPret;
  reference?: string;
  client?: IClient;
  agent?: IAgent;
}

export class Pret implements IPret {
  constructor(
    public id?: number,
    public montant?: number,
    public datedemande?: Date,
    public dateApproval?: Date,
    public tauxInteret?: number,
    public duree?: number,
    public raison?: string,
    public garanties?: string,
    public statut?: keyof typeof StatutPret,
    public reference?: string,
    public client?: IClient,
    public agent?: IAgent,
  ) {}
}
