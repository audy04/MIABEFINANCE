import { vitest } from 'vitest';
import { type MountingOptions, shallowMount } from '@vue/test-utils';
import sinon, { type SinonStubbedInstance } from 'sinon';
import { type RouteLocation } from 'vue-router';

import PretDetails from './pret-details.vue';
import PretService from './pret.service';
import AlertService from '@/shared/alert/alert.service';

type PretDetailsComponentType = InstanceType<typeof PretDetails>;

let route: Partial<RouteLocation>;
const routerGoMock = vitest.fn();

vitest.mock('vue-router', () => ({
  useRoute: () => route,
  useRouter: () => ({ go: routerGoMock }),
}));

const pretSample = { id: 123 };

describe('Component Tests', () => {
  let alertService: AlertService;

  afterEach(() => {
    vitest.resetAllMocks();
  });

  describe('Pret Management Detail Component', () => {
    let pretServiceStub: SinonStubbedInstance<PretService>;
    let mountOptions: MountingOptions<PretDetailsComponentType>['global'];

    beforeEach(() => {
      route = {};
      pretServiceStub = sinon.createStubInstance<PretService>(PretService);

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
          pretService: () => pretServiceStub,
        },
      };
    });

    describe('Navigate to details', () => {
      it('Should call load all on init', async () => {
        // GIVEN
        pretServiceStub.find.resolves(pretSample);
        route = {
          params: {
            pretId: `${123}`,
          },
        };
        const wrapper = shallowMount(PretDetails, { global: mountOptions });
        const comp = wrapper.vm;
        // WHEN
        await comp.$nextTick();

        // THEN
        expect(comp.pret).toMatchObject(pretSample);
      });
    });

    describe('Previous state', () => {
      it('Should go previous state', async () => {
        pretServiceStub.find.resolves(pretSample);
        const wrapper = shallowMount(PretDetails, { global: mountOptions });
        const comp = wrapper.vm;
        await comp.$nextTick();

        comp.previousState();
        await comp.$nextTick();

        expect(routerGoMock).toHaveBeenCalledWith(-1);
      });
    });
  });
});
