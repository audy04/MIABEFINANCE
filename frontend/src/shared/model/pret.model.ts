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
  justification?: string;
  pieceIdentite?: string;
  photoIdentite?: string;
  planRemboursement?: string;
  profession?: string;
  employeur?: string;
  documentProfessionnel?: string;
  revenusMensuels?: number;
  documentsRevenus?: string;
  autresRevenus?: string;
  nomGarant1?: string;
  photoGarant1?: string;
  cniGarant1?: string;
  telephoneGarant1?: string;
  emailGarant1?: string;
  nomGarant2?: string;
  photoGarant2?: string;
  cniGarant2?: string;
  telephoneGarant2?: string;
  emailGarant2?: string;
  engagementGarants?: string;
  collateral?: string;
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
    public justification?: string,
    public pieceIdentite?: string,
    public photoIdentite?: string,
    public planRemboursement?: string,
    public profession?: string,
    public employeur?: string,
    public documentProfessionnel?: string,
    public revenusMensuels?: number,
    public documentsRevenus?: string,
    public autresRevenus?: string,
    public nomGarant1?: string,
    public photoGarant1?: string,
    public cniGarant1?: string,
    public telephoneGarant1?: string,
    public emailGarant1?: string,
    public nomGarant2?: string,
    public photoGarant2?: string,
    public cniGarant2?: string,
    public telephoneGarant2?: string,
    public emailGarant2?: string,
    public engagementGarants?: string,
    public collateral?: string,
    public client?: IClient,
    public agent?: IAgent,
  ) {}
}
