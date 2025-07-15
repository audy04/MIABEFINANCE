import { vitest } from 'vitest';
import { type MountingOptions, shallowMount } from '@vue/test-utils';
import sinon, { type SinonStubbedInstance } from 'sinon';
import { type RouteLocation } from 'vue-router';

import GerantUpdate from './gerant-update.vue';
import GerantService from './gerant.service';
import AlertService from '@/shared/alert/alert.service';

import UserService from '@/entities/user/user.service';

type GerantUpdateComponentType = InstanceType<typeof GerantUpdate>;

let route: Partial<RouteLocation>;
const routerGoMock = vitest.fn();

vitest.mock('vue-router', () => ({
  useRoute: () => route,
  useRouter: () => ({ go: routerGoMock }),
}));

const gerantSample = { id: 123 };

describe('Component Tests', () => {
  let mountOptions: MountingOptions<GerantUpdateComponentType>['global'];
  let alertService: AlertService;

  describe('Gerant Management Update Component', () => {
    let comp: GerantUpdateComponentType;
    let gerantServiceStub: SinonStubbedInstance<GerantService>;

    beforeEach(() => {
      route = {};
      gerantServiceStub = sinon.createStubInstance<GerantService>(GerantService);
      gerantServiceStub.retrieve.onFirstCall().resolves(Promise.resolve([]));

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
          gerantService: () => gerantServiceStub,

          userService: () =>
            sinon.createStubInstance<UserService>(UserService, {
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
        const wrapper = shallowMount(GerantUpdate, { global: mountOptions });
        comp = wrapper.vm;
        comp.gerant = gerantSample;
        gerantServiceStub.update.resolves(gerantSample);

        // WHEN
        comp.save();
        await comp.$nextTick();

        // THEN
        expect(gerantServiceStub.update.calledWith(gerantSample)).toBeTruthy();
        expect(comp.isSaving).toEqual(false);
      });

      it('Should call create service on save for new entity', async () => {
        // GIVEN
        const entity = {};
        gerantServiceStub.create.resolves(entity);
        const wrapper = shallowMount(GerantUpdate, { global: mountOptions });
        comp = wrapper.vm;
        comp.gerant = entity;

        // WHEN
        comp.save();
        await comp.$nextTick();

        // THEN
        expect(gerantServiceStub.create.calledWith(entity)).toBeTruthy();
        expect(comp.isSaving).toEqual(false);
      });
    });

    describe('Before route enter', () => {
      it('Should retrieve data', async () => {
        // GIVEN
        gerantServiceStub.find.resolves(gerantSample);
        gerantServiceStub.retrieve.resolves([gerantSample]);

        // WHEN
        route = {
          params: {
            gerantId: `${gerantSample.id}`,
          },
        };
        const wrapper = shallowMount(GerantUpdate, { global: mountOptions });
        comp = wrapper.vm;
        await comp.$nextTick();

        // THEN
        expect(comp.gerant).toMatchObject(gerantSample);
      });
    });

    describe('Previous state', () => {
      it('Should go previous state', async () => {
        gerantServiceStub.find.resolves(gerantSample);
        const wrapper = shallowMount(GerantUpdate, { global: mountOptions });
        comp = wrapper.vm;
        await comp.$nextTick();

        comp.previousState();
        await comp.$nextTick();

        expect(routerGoMock).toHaveBeenCalledWith(-1);
      });
    });
  });
});
