import { type IUser } from '@/shared/model/user.model';
import { type IAgence } from '@/shared/model/agence.model';

export interface IAgent {
  id?: number;
  nom?: string;
  prenoms?: string;
  telephone?: string;
  email?: string;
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
    public user?: IUser,
    public agence?: IAgence,
  ) {}
}
