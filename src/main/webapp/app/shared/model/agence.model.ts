import { type IGerant } from '@/shared/model/gerant.model';

export interface IAgence {
  id?: number;
  nom?: string;
  localisation?: string;
  codeAgence?: string;
  contact?: string;
  ville?: string;
  gerant?: IGerant | null;
}

export class Agence implements IAgence {
  constructor(
    public id?: number,
    public nom?: string,
    public localisation?: string,
    public codeAgence?: string,
    public contact?: string,
    public ville?: string,
    public gerant?: IGerant | null,
  ) {}
}
