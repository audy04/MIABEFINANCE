import { vitest } from 'vitest';
import { type MountingOptions, shallowMount } from '@vue/test-utils';
import sinon, { type SinonStubbedInstance } from 'sinon';
import { type RouteLocation } from 'vue-router';

import GerantDetails from './gerant-details.vue';
import GerantService from './gerant.service';
import AlertService from '@/shared/alert/alert.service';

type GerantDetailsComponentType = InstanceType<typeof GerantDetails>;

let route: Partial<RouteLocation>;
const routerGoMock = vitest.fn();

vitest.mock('vue-router', () => ({
  useRoute: () => route,
  useRouter: () => ({ go: routerGoMock }),
}));

const gerantSample = { id: 123 };

describe('Component Tests', () => {
  let alertService: AlertService;

  afterEach(() => {
    vitest.resetAllMocks();
  });

  describe('Gerant Management Detail Component', () => {
    let gerantServiceStub: SinonStubbedInstance<GerantService>;
    let mountOptions: MountingOptions<GerantDetailsComponentType>['global'];

    beforeEach(() => {
      route = {};
      gerantServiceStub = sinon.createStubInstance<GerantService>(GerantService);

      alertService = new AlertService({
        i18n: { t: vitest.fn() } as any,
        bvToast: {
          toast: vitest.fn(),
        } as any,
      });

      mountOptions = {
        stubs: {
          'font-awesome-icon': true,
          'router-link': true,
        },
        provide: {
          alertService,
          gerantService: () => gerantServiceStub,
        },
      };
    });

    describe('Navigate to details', () => {
      it('Should call load all on init', async () => {
        // GIVEN
        gerantServiceStub.find.resolves(gerantSample);
        route = {
          params: {
            gerantId: `${123}`,
          },
        };
        const wrapper = shallowMount(GerantDetails, { global: mountOptions });
        const comp = wrapper.vm;
        // WHEN
        await comp.$nextTick();

        // THEN
        expect(comp.gerant).toMatchObject(gerantSample);
      });
    });

    describe('Previous state', () => {
      it('Should go previous state', async () => {
        gerantServiceStub.find.resolves(gerantSample);
        const wrapper = shallowMount(GerantDetails, { global: mountOptions });
        const comp = wrapper.vm;
        await comp.$nextTick();

        comp.previousState();
        await comp.$nextTick();

        expect(routerGoMock).toHaveBeenCalledWith(-1);
      });
    });
  });
});
