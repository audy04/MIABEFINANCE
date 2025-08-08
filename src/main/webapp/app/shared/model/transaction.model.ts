import { type IClient } from '@/shared/model/client.model';
import { type ITontine } from '@/shared/model/tontine.model';
import { type IPret } from '@/shared/model/pret.model';

import { type TransactionType } from '@/shared/model/enumerations/transaction-type.model';
import { type ModePaiement } from '@/shared/model/enumerations/mode-paiement.model';
export interface ITransaction {
  id?: number;
  montant?: string;
  typeTransaction?: keyof typeof TransactionType;
  modePaiement?: keyof typeof ModePaiement;
  client?: IClient;
  tontine?: ITontine;
  pret?: IPret;
}

export class Transaction implements ITransaction {
  constructor(
    public id?: number,
    public montant?: string,
    public typeTransaction?: keyof typeof TransactionType,
    public modePaiement?: keyof typeof ModePaiement,
    public client?: IClient,
    public tontine?: ITontine,
    public pret?: IPret,
  ) {}
}
