import { type IUser } from '@/shared/model/user.model';
import { type ITontine } from '@/shared/model/tontine.model';
import { type IAgent } from '@/shared/model/agent.model';

export interface IClient {
  id?: number;
  nom?: string;
  prenoms?: string;
  telephone?: string;
  email?: string;
  solde?: number;
  adresse?: string;
  user?: IUser | null;
  tontines?: ITontine[] | null;
  agent?: IAgent | null;
}

export class Client implements IClient {
  constructor(
    public id?: number,
    public nom?: string,
    public prenoms?: string,
    public telephone?: string,
    public email?: string,
    public solde?: number,
    public adresse?: string,
    public user?: IUser | null,
    public tontines?: ITontine[] | null,
    public agent?: IAgent | null,
  ) {}
}
