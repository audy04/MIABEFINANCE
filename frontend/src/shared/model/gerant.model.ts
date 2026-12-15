import { type IUser } from '@/shared/model/user.model';

export interface IGerant {
  id?: number;
  nom?: string;
  prenoms?: string;
  email?: string;
  telephone?: string;
  user?: IUser | null;
}

export class Gerant implements IGerant {
  constructor(
    public id?: number,
    public nom?: string,
    public prenoms?: string,
    public email?: string,
    public telephone?: string,
    public user?: IUser | null,
  ) {}
}
