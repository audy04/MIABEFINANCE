import axios from 'axios';
import sinon from 'sinon';
import dayjs from 'dayjs';

import TontineService from './tontine.service';
import { DATE_FORMAT } from '@/shared/composables/date-format';
import { Tontine } from '@/shared/model/tontine.model';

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
  describe('Tontine Service', () => {
    let service: TontineService;
    let elemDefault;
    let currentDate: Date;

    beforeEach(() => {
      service = new TontineService();
      currentDate = new Date();
      elemDefault = new Tontine(123, 'AAAAAAA', 'AAAAAAA', 'AAAAAAA', 0, 'HEBDOMADAIRE', currentDate, currentDate, 'ACTIVE');
    });

    describe('Service methods', () => {
      it('should find an element', async () => {
        const returnedFromService = {
          dateDebut: dayjs(currentDate).format(DATE_FORMAT),
          dateFin: dayjs(currentDate).format(DATE_FORMAT),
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

      it('should create a Tontine', async () => {
        const returnedFromService = {
          id: 123,
          dateDebut: dayjs(currentDate).format(DATE_FORMAT),
          dateFin: dayjs(currentDate).format(DATE_FORMAT),
          ...elemDefault,
        };
        const expected = { dateDebut: currentDate, dateFin: currentDate, ...returnedFromService };

        axiosStub.post.resolves({ data: returnedFromService });
        return service.create({}).then(res => {
          expect(res).toMatchObject(expected);
        });
      });

      it('should not create a Tontine', async () => {
        axiosStub.post.rejects(error);

        return service
          .create({})
          .then()
          .catch(err => {
            expect(err).toMatchObject(error);
          });
      });

      it('should update a Tontine', async () => {
        const returnedFromService = {
          codeTontine: 'BBBBBB',
          nom: 'BBBBBB',
          description: 'BBBBBB',
          montantCotisation: 1,
          frequence: 'BBBBBB',
          dateDebut: dayjs(currentDate).format(DATE_FORMAT),
          dateFin: dayjs(currentDate).format(DATE_FORMAT),
          statut: 'BBBBBB',
          ...elemDefault,
        };

        const expected = { dateDebut: currentDate, dateFin: currentDate, ...returnedFromService };
        axiosStub.put.resolves({ data: returnedFromService });

        return service.update(expected).then(res => {
          expect(res).toMatchObject(expected);
        });
      });

      it('should not update a Tontine', async () => {
        axiosStub.put.rejects(error);

        return service
          .update({})
          .then()
          .catch(err => {
            expect(err).toMatchObject(error);
          });
      });

      it('should partial update a Tontine', async () => {
        const patchObject = {
          codeTontine: 'BBBBBB',
          nom: 'BBBBBB',
          description: 'BBBBBB',
          frequence: 'BBBBBB',
          dateDebut: dayjs(currentDate).format(DATE_FORMAT),
          ...new Tontine(),
        };
        const returnedFromService = Object.assign(patchObject, elemDefault);

        const expected = { dateDebut: currentDate, dateFin: currentDate, ...returnedFromService };
        axiosStub.patch.resolves({ data: returnedFromService });

        return service.partialUpdate(patchObject).then(res => {
          expect(res).toMatchObject(expected);
        });
      });

      it('should not partial update a Tontine', async () => {
        axiosStub.patch.rejects(error);

        return service
          .partialUpdate({})
          .then()
          .catch(err => {
            expect(err).toMatchObject(error);
          });
      });

      it('should return a list of Tontine', async () => {
        const returnedFromService = {
          codeTontine: 'BBBBBB',
          nom: 'BBBBBB',
          description: 'BBBBBB',
          montantCotisation: 1,
          frequence: 'BBBBBB',
          dateDebut: dayjs(currentDate).format(DATE_FORMAT),
          dateFin: dayjs(currentDate).format(DATE_FORMAT),
          statut: 'BBBBBB',
          ...elemDefault,
        };
        const expected = { dateDebut: currentDate, dateFin: currentDate, ...returnedFromService };
        axiosStub.get.resolves([returnedFromService]);
        return service.retrieve({ sort: {}, page: 0, size: 10 }).then(res => {
          expect(res).toContainEqual(expected);
        });
      });

      it('should not return a list of Tontine', async () => {
        axiosStub.get.rejects(error);

        return service
          .retrieve()
          .then()
          .catch(err => {
            expect(err).toMatchObject(error);
          });
      });

      it('should delete a Tontine', async () => {
        axiosStub.delete.resolves({ ok: true });
        return service.delete(123).then(res => {
          expect(res.ok).toBeTruthy();
        });
      });

      it('should not delete a Tontine', async () => {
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
