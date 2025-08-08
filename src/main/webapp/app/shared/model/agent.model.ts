import { type IUser } from '@/shared/model/user.model';
import { type IAgence } from '@/shared/model/agence.model';

import { type SituationMatrimoniale } from '@/shared/model/enumerations/situation-matrimoniale.model';
export interface IAgent {
  id?: number;
  nom?: string;
  prenoms?: string;
  telephone?: string;
  email?: string;
  adresse?: string;
  situationMatrimoniale?: keyof typeof SituationMatrimoniale;
  lieuNaissance?: string;
  dateNaissance?: Date;
  user?: IUser;
  agence?: IAgence;
}

export class Agent implements IAgent {
  constructor(
    public id?: number,
    public nom?: string,
    public prenoms?: string,
    public telephone?: string,
    public email?: string,
    public adresse?: string,
    public situationMatrimoniale?: keyof typeof SituationMatrimoniale,
    public lieuNaissance?: string,
    public dateNaissance?: Date,
    public user?: IUser,
    public agence?: IAgence,
  ) {}
}
