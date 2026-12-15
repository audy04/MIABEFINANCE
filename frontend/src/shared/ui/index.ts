import type { App, Directive } from 'vue';
import Swal from 'sweetalert2';
import BModal from './BModal.vue';
import * as components from './components';
import { showModal } from './modal-registry';

const VARIANT_ICONS: Record<string, 'success' | 'error' | 'warning' | 'info'> = {
  success: 'success',
  danger: 'error',
  warning: 'warning',
  info: 'info',
  primary: 'info',
};

/** Remplace this.$bvToast.toast(message, { title, variant }) */
const bvToast = {
  toast(message: string, options: { title?: string; variant?: string; autoHideDelay?: number } = {}) {
    Swal.fire({
      toast: true,
      position: 'top-end',
      showConfirmButton: false,
      timer: options.autoHideDelay ?? 4000,
      timerProgressBar: true,
      icon: VARIANT_ICONS[options.variant ?? 'info'] ?? 'info',
      title: options.title,
      text: message,
    });
  },
};

/** Remplace this.$bvModal.msgBoxConfirm(message, options) : renvoie true si l'utilisateur confirme. */
const bvModal = {
  async msgBoxConfirm(
    message: string,
    options: { title?: string; okTitle?: string; cancelTitle?: string; okVariant?: string } = {},
  ): Promise<boolean> {
    const result = await Swal.fire({
      title: options.title,
      text: message,
      icon: options.okVariant === 'danger' ? 'warning' : 'question',
      showCancelButton: true,
      confirmButtonText: options.okTitle ?? 'OK',
      cancelButtonText: options.cancelTitle ?? 'Annuler',
      confirmButtonColor: options.okVariant === 'danger' ? '#dc3545' : options.okVariant === 'success' ? '#28a745' : undefined,
      reverseButtons: true,
    });
    return result.isConfirmed;
  },
  show: showModal,
};

/** v-b-modal.monId ou v-b-modal="'monId'" : ouvre la fenêtre <b-modal id="monId"> au clic. */
const vBModal: Directive = {
  mounted(el, binding) {
    const ids = [...Object.keys(binding.modifiers), ...(typeof binding.value === 'string' ? [binding.value] : [])];
    el.addEventListener('click', () => ids.forEach(id => showModal(id)));
  },
};

export default {
  install(app: App) {
    app.component('BModal', BModal);
    Object.entries(components).forEach(([name, component]) => app.component(name, component));
    app.directive('b-modal', vBModal);
    app.config.globalProperties.$bvToast = bvToast;
    app.config.globalProperties.$bvModal = bvModal;
  },
};
