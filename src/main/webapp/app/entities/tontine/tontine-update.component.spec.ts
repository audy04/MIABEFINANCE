import { vitest } from 'vitest';
import { type MountingOptions, shallowMount } from '@vue/test-utils';
import sinon, { type SinonStubbedInstance } from 'sinon';
import { type RouteLocation } from 'vue-router';

import TontineUpdate from './tontine-update.vue';
import TontineService from './tontine.service';
import AlertService from '@/shared/alert/alert.service';

import AgenceService from '@/entities/agence/agence.service';
import ClientService from '@/entities/client/client.service';

type TontineUpdateComponentType = InstanceType<typeof TontineUpdate>;

let route: Partial<RouteLocation>;
const routerGoMock = vitest.fn();

vitest.mock('vue-router', () => ({
  useRoute: () => route,
  useRouter: () => ({ go: routerGoMock }),
}));

const tontineSample = { id: 123 };

describe('Component Tests', () => {
  let mountOptions: MountingOptions<TontineUpdateComponentType>['global'];
  let alertService: AlertService;

  describe('Tontine Management Update Component', () => {
    let comp: TontineUpdateComponentType;
    let tontineServiceStub: SinonStubbedInstance<TontineService>;

    beforeEach(() => {
      route = {};
      tontineServiceStub = sinon.createStubInstance<TontineService>(TontineService);
      tontineServiceStub.retrieve.onFirstCall().resolves(Promise.resolve([]));

      alertService = new AlertService({
        i18n: { t: vitest.fn() } as any,
        bvToast: {
          toast: vitest.fn(),
        } as any,
      });

      mountOptions = {
        stubs: {
          'font-awesome-icon': true,
          'b-input-group': true,
          'b-input-group-prepend': true,
          'b-form-datepicker': true,
          'b-form-input': true,
        },
        provide: {
          alertService,
          tontineService: () => tontineServiceStub,
          agenceService: () =>
            sinon.createStubInstance<AgenceService>(AgenceService, {
              retrieve: sinon.stub().resolves({}),
            } as any),
          clientService: () =>
            sinon.createStubInstance<ClientService>(ClientService, {
              retrieve: sinon.stub().resolves({}),
            } as any),
        },
      };
    });

    afterEach(() => {
      vitest.resetAllMocks();
    });

    describe('save', () => {
      it('Should call update service on save for existing entity', async () => {
        // GIVEN
        const wrapper = shallowMount(TontineUpdate, { global: mountOptions });
        comp = wrapper.vm;
        comp.tontine = tontineSample;
        tontineServiceStub.update.resolves(tontineSample);

        // WHEN
        comp.save();
        await comp.$nextTick();

        // THEN
        expect(tontineServiceStub.update.calledWith(tontineSample)).toBeTruthy();
        expect(comp.isSaving).toEqual(false);
      });

      it('Should call create service on save for new entity', async () => {
        // GIVEN
        const entity = {};
        tontineServiceStub.create.resolves(entity);
        const wrapper = shallowMount(TontineUpdate, { global: mountOptions });
        comp = wrapper.vm;
        comp.tontine = entity;

        // WHEN
        comp.save();
        await comp.$nextTick();

        // THEN
        expect(tontineServiceStub.create.calledWith(entity)).toBeTruthy();
        expect(comp.isSaving).toEqual(false);
      });
    });

    describe('Before route enter', () => {
      it('Should retrieve data', async () => {
        // GIVEN
        tontineServiceStub.find.resolves(tontineSample);
        tontineServiceStub.retrieve.resolves([tontineSample]);

        // WHEN
        route = {
          params: {
            tontineId: `${tontineSample.id}`,
          },
        };
        const wrapper = shallowMount(TontineUpdate, { global: mountOptions });
        comp = wrapper.vm;
        await comp.$nextTick();

        // THEN
        expect(comp.tontine).toMatchObject(tontineSample);
      });
    });

    describe('Previous state', () => {
      it('Should go previous state', async () => {
        tontineServiceStub.find.resolves(tontineSample);
        const wrapper = shallowMount(TontineUpdate, { global: mountOptions });
        comp = wrapper.vm;
        await comp.$nextTick();

        comp.previousState();
        await comp.$nextTick();

        expect(routerGoMock).toHaveBeenCalledWith(-1);
      });
    });
  });
});
