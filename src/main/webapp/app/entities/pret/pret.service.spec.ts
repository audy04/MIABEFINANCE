import axios from 'axios';
import sinon from 'sinon';
import dayjs from 'dayjs';

import PretService from './pret.service';
import { DATE_FORMAT } from '@/shared/composables/date-format';
import { Pret } from '@/shared/model/pret.model';

const error = {
  response: {
    status: null,
    data: {
      type: null,
    },
  },
};

const axiosStub = {
  get: sinon.stub(axios, 'get'),
  post: sinon.stub(axios, 'post'),
  put: sinon.stub(axios, 'put'),
  patch: sinon.stub(axios, 'patch'),
  delete: sinon.stub(axios, 'delete'),
};

describe('Service Tests', () => {
  describe('Pret Service', () => {
    let service: PretService;
    let elemDefault;
    let currentDate: Date;

    beforeEach(() => {
      service = new PretService();
      currentDate = new Date();
      elemDefault = new Pret(123, 0, currentDate, currentDate, 0, 0, 'AAAAAAA', 'AAAAAAA', 'EN_ATTENTE', 'AAAAAAA');
    });

    describe('Service methods', () => {
      it('should find an element', async () => {
        const returnedFromService = {
          datedemande: dayjs(currentDate).format(DATE_FORMAT),
          dateApproval: dayjs(currentDate).format(DATE_FORMAT),
          ...elemDefault,
        };
        axiosStub.get.resolves({ data: returnedFromService });

        return service.find(123).then(res => {
          expect(res).toMatchObject(elemDefault);
        });
      });

      it('should not find an element', async () => {
        axiosStub.get.rejects(error);
        return service
          .find(123)
          .then()
          .catch(err => {
            expect(err).toMatchObject(error);
          });
      });

      it('should create a Pret', async () => {
        const returnedFromService = {
          id: 123,
          datedemande: dayjs(currentDate).format(DATE_FORMAT),
          dateApproval: dayjs(currentDate).format(DATE_FORMAT),
          ...elemDefault,
        };
        const expected = { datedemande: currentDate, dateApproval: currentDate, ...returnedFromService };

        axiosStub.post.resolves({ data: returnedFromService });
        return service.create({}).then(res => {
          expect(res).toMatchObject(expected);
        });
      });

      it('should not create a Pret', async () => {
        axiosStub.post.rejects(error);

        return service
          .create({})
          .then()
          .catch(err => {
            expect(err).toMatchObject(error);
          });
      });

      it('should update a Pret', async () => {
        const returnedFromService = {
          montant: 1,
          datedemande: dayjs(currentDate).format(DATE_FORMAT),
          dateApproval: dayjs(currentDate).format(DATE_FORMAT),
          tauxInteret: 1,
          duree: 1,
          raison: 'BBBBBB',
          garanties: 'BBBBBB',
          statut: 'BBBBBB',
          reference: 'BBBBBB',
          ...elemDefault,
        };

        const expected = { datedemande: currentDate, dateApproval: currentDate, ...returnedFromService };
        axiosStub.put.resolves({ data: returnedFromService });

        return service.update(expected).then(res => {
          expect(res).toMatchObject(expected);
        });
      });

      it('should not update a Pret', async () => {
        axiosStub.put.rejects(error);

        return service
          .update({})
          .then()
          .catch(err => {
            expect(err).toMatchObject(error);
          });
      });

      it('should partial update a Pret', async () => {
        const patchObject = {
          montant: 1,
          datedemande: dayjs(currentDate).format(DATE_FORMAT),
          dateApproval: dayjs(currentDate).format(DATE_FORMAT),
          tauxInteret: 1,
          raison: 'BBBBBB',
          reference: 'BBBBBB',
          ...new Pret(),
        };
        const returnedFromService = Object.assign(patchObject, elemDefault);

        const expected = { datedemande: currentDate, dateApproval: currentDate, ...returnedFromService };
        axiosStub.patch.resolves({ data: returnedFromService });

        return service.partialUpdate(patchObject).then(res => {
          expect(res).toMatchObject(expected);
        });
      });

      it('should not partial update a Pret', async () => {
        axiosStub.patch.rejects(error);

        return service
          .partialUpdate({})
          .then()
          .catch(err => {
            expect(err).toMatchObject(error);
          });
      });

      it('should return a list of Pret', async () => {
        const returnedFromService = {
          montant: 1,
          datedemande: dayjs(currentDate).format(DATE_FORMAT),
          dateApproval: dayjs(currentDate).format(DATE_FORMAT),
          tauxInteret: 1,
          duree: 1,
          raison: 'BBBBBB',
          garanties: 'BBBBBB',
          statut: 'BBBBBB',
          reference: 'BBBBBB',
          ...elemDefault,
        };
        const expected = { datedemande: currentDate, dateApproval: currentDate, ...returnedFromService };
        axiosStub.get.resolves([returnedFromService]);
        return service.retrieve({ sort: {}, page: 0, size: 10 }).then(res => {
          expect(res).toContainEqual(expected);
        });
      });

      it('should not return a list of Pret', async () => {
        axiosStub.get.rejects(error);

        return service
          .retrieve()
          .then()
          .catch(err => {
            expect(err).toMatchObject(error);
          });
      });

      it('should delete a Pret', async () => {
        axiosStub.delete.resolves({ ok: true });
        return service.delete(123).then(res => {
          expect(res.ok).toBeTruthy();
        });
      });

      it('should not delete a Pret', async () => {
        axiosStub.delete.rejects(error);

        return service
          .delete(123)
          .then()
          .catch(err => {
            expect(err).toMatchObject(error);
          });
      });
    });
  });
});
