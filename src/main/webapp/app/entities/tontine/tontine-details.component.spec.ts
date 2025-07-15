import { vitest } from 'vitest';
import { type MountingOptions, shallowMount } from '@vue/test-utils';
import sinon, { type SinonStubbedInstance } from 'sinon';
import { type RouteLocation } from 'vue-router';

import TontineDetails from './tontine-details.vue';
import TontineService from './tontine.service';
import AlertService from '@/shared/alert/alert.service';

type TontineDetailsComponentType = InstanceType<typeof TontineDetails>;

let route: Partial<RouteLocation>;
const routerGoMock = vitest.fn();

vitest.mock('vue-router', () => ({
  useRoute: () => route,
  useRouter: () => ({ go: routerGoMock }),
}));

const tontineSample = { id: 123 };

describe('Component Tests', () => {
  let alertService: AlertService;

  afterEach(() => {
    vitest.resetAllMocks();
  });

  describe('Tontine Management Detail Component', () => {
    let tontineServiceStub: SinonStubbedInstance<TontineService>;
    let mountOptions: MountingOptions<TontineDetailsComponentType>['global'];

    beforeEach(() => {
      route = {};
      tontineServiceStub = sinon.createStubInstance<TontineService>(TontineService);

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
          tontineService: () => tontineServiceStub,
        },
      };
    });

    describe('Navigate to details', () => {
      it('Should call load all on init', async () => {
        // GIVEN
        tontineServiceStub.find.resolves(tontineSample);
        route = {
          params: {
            tontineId: `${123}`,
          },
        };
        const wrapper = shallowMount(TontineDetails, { global: mountOptions });
        const comp = wrapper.vm;
        // WHEN
        await comp.$nextTick();

        // THEN
        expect(comp.tontine).toMatchObject(tontineSample);
      });
    });

    describe('Previous state', () => {
      it('Should go previous state', async () => {
        tontineServiceStub.find.resolves(tontineSample);
        const wrapper = shallowMount(TontineDetails, { global: mountOptions });
        const comp = wrapper.vm;
        await comp.$nextTick();

        comp.previousState();
        await comp.$nextTick();

        expect(routerGoMock).toHaveBeenCalledWith(-1);
      });
    });
  });
});
