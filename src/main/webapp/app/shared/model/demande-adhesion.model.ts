import { type IClient } from '@/shared/model/client.model';
import { type ITontine } from '@/shared/model/tontine.model';
import { type IAgent } from '@/shared/model/agent.model';

export interface IDemandeAdhesion {
  id?: number;
  dateDemande?: Date | null;
  dateTraitement?: Date | null;
  statut?: string | null;
  client?: IClient | null;
  tontine?: ITontine | null;
  agentTraitant?: IAgent | null;
}

export class DemandeAdhesion implements IDemandeAdhesion {
  constructor(
    public id?: number,
    public dateDemande?: Date | null,
    public dateTraitement?: Date | null,
    public statut?: string | null,
    public client?: IClient | null,
    public tontine?: ITontine | null,
    public agentTraitant?: IAgent | null,
  ) {}
}
