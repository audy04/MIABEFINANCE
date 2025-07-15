import { vitest } from 'vitest';
import { type MountingOptions, shallowMount } from '@vue/test-utils';
import sinon, { type SinonStubbedInstance } from 'sinon';
import { type RouteLocation } from 'vue-router';

import PretUpdate from './pret-update.vue';
import PretService from './pret.service';
import AlertService from '@/shared/alert/alert.service';

import ClientService from '@/entities/client/client.service';
import AgentService from '@/entities/agent/agent.service';

type PretUpdateComponentType = InstanceType<typeof PretUpdate>;

let route: Partial<RouteLocation>;
const routerGoMock = vitest.fn();

vitest.mock('vue-router', () => ({
  useRoute: () => route,
  useRouter: () => ({ go: routerGoMock }),
}));

const pretSample = { id: 123 };

describe('Component Tests', () => {
  let mountOptions: MountingOptions<PretUpdateComponentType>['global'];
  let alertService: AlertService;

  describe('Pret Management Update Component', () => {
    let comp: PretUpdateComponentType;
    let pretServiceStub: SinonStubbedInstance<PretService>;

    beforeEach(() => {
      route = {};
      pretServiceStub = sinon.createStubInstance<PretService>(PretService);
      pretServiceStub.retrieve.onFirstCall().resolves(Promise.resolve([]));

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
          pretService: () => pretServiceStub,
          clientService: () =>
            sinon.createStubInstance<ClientService>(ClientService, {
              retrieve: sinon.stub().resolves({}),
            } as any),
          agentService: () =>
            sinon.createStubInstance<AgentService>(AgentService, {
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
        const wrapper = shallowMount(PretUpdate, { global: mountOptions });
        comp = wrapper.vm;
        comp.pret = pretSample;
        pretServiceStub.update.resolves(pretSample);

        // WHEN
        comp.save();
        await comp.$nextTick();

        // THEN
        expect(pretServiceStub.update.calledWith(pretSample)).toBeTruthy();
        expect(comp.isSaving).toEqual(false);
      });

      it('Should call create service on save for new entity', async () => {
        // GIVEN
        const entity = {};
        pretServiceStub.create.resolves(entity);
        const wrapper = shallowMount(PretUpdate, { global: mountOptions });
        comp = wrapper.vm;
        comp.pret = entity;

        // WHEN
        comp.save();
        await comp.$nextTick();

        // THEN
        expect(pretServiceStub.create.calledWith(entity)).toBeTruthy();
        expect(comp.isSaving).toEqual(false);
      });
    });

    describe('Before route enter', () => {
      it('Should retrieve data', async () => {
        // GIVEN
        pretServiceStub.find.resolves(pretSample);
        pretServiceStub.retrieve.resolves([pretSample]);

        // WHEN
        route = {
          params: {
            pretId: `${pretSample.id}`,
          },
        };
        const wrapper = shallowMount(PretUpdate, { global: mountOptions });
        comp = wrapper.vm;
        await comp.$nextTick();

        // THEN
        expect(comp.pret).toMatchObject(pretSample);
      });
    });

    describe('Previous state', () => {
      it('Should go previous state', async () => {
        pretServiceStub.find.resolves(pretSample);
        const wrapper = shallowMount(PretUpdate, { global: mountOptions });
        comp = wrapper.vm;
        await comp.$nextTick();

        comp.previousState();
        await comp.$nextTick();

        expect(routerGoMock).toHaveBeenCalledWith(-1);
      });
    });
  });
});
