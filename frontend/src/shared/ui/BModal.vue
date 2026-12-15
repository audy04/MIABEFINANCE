<template>
  <Teleport to="body">
    <template v-if="rendered">
      <div
        class="modal fade"
        :class="[{ show: visible }, modalClass]"
        :id="id"
        tabindex="-1"
        role="dialog"
        :style="{ display: visible ? 'block' : 'none' }"
        @mousedown.self="onBackdrop"
        @keydown.esc="hide('esc')"
      >
        <div class="modal-dialog" :class="dialogClasses" role="document">
          <div class="modal-content">
            <div v-if="!hideHeader" class="modal-header" :class="[headerClass, headerBgVariant ? `bg-${headerBgVariant}` : '']">
              <slot name="modal-header" :close="() => hide('headerclose')" :hide="hide">
                <h5 class="modal-title" :class="titleClass">
                  <slot name="modal-title">{{ title }}</slot>
                </h5>
                <button v-if="!hideHeaderClose" type="button" class="close" aria-label="Fermer" @click="hide('headerclose')">
                  <span aria-hidden="true">&times;</span>
                </button>
              </slot>
            </div>
            <div class="modal-body" :class="bodyClass">
              <slot></slot>
            </div>
            <div v-if="!hideFooter" class="modal-footer" :class="[footerClass, footerBgVariant ? `bg-${footerBgVariant}` : '']">
              <slot name="modal-footer" :ok="ok" :cancel="cancel" :hide="hide">
                <button v-if="!okOnly" type="button" class="btn btn-secondary" @click="cancel">{{ cancelTitle }}</button>
                <button type="button" class="btn" :class="`btn-${okVariant}`" @click="ok">{{ okTitle }}</button>
              </slot>
            </div>
          </div>
        </div>
      </div>
      <div v-if="visible" class="modal-backdrop fade show"></div>
    </template>
  </Teleport>
</template>

<script lang="ts">
// Remplaçant léger de <b-modal> (bootstrap-vue) : mêmes propriétés, slots et méthodes show() / hide().
import { computed, defineComponent, onBeforeUnmount, ref, watch } from 'vue';
import { registerModal, unregisterModal } from './modal-registry';

export default defineComponent({
  name: 'BModal',
  props: {
    id: { type: String, default: undefined },
    modelValue: { type: Boolean, default: false },
    title: { type: String, default: '' },
    titleClass: { type: [String, Array, Object], default: undefined },
    size: { type: String, default: undefined },
    centered: { type: Boolean, default: false },
    scrollable: { type: Boolean, default: false },
    lazy: { type: Boolean, default: false },
    hideHeader: { type: Boolean, default: false },
    hideFooter: { type: Boolean, default: false },
    hideHeaderClose: { type: Boolean, default: false },
    noCloseOnBackdrop: { type: Boolean, default: false },
    modalClass: { type: [String, Array, Object], default: undefined },
    headerClass: { type: [String, Array, Object], default: undefined },
    bodyClass: { type: [String, Array, Object], default: undefined },
    footerClass: { type: [String, Array, Object], default: undefined },
    headerBgVariant: { type: String, default: undefined },
    footerBgVariant: { type: String, default: undefined },
    okTitle: { type: String, default: 'OK' },
    okVariant: { type: String, default: 'primary' },
    okOnly: { type: Boolean, default: false },
    cancelTitle: { type: String, default: 'Annuler' },
  },
  emits: ['update:modelValue', 'show', 'shown', 'hide', 'hidden', 'ok', 'cancel'],
  setup(props, { emit }) {
    const visible = ref(props.modelValue);
    const rendered = computed(() => visible.value || !props.lazy);

    const dialogClasses = computed(() => ({
      [`modal-${props.size}`]: !!props.size,
      'modal-dialog-centered': props.centered,
      'modal-dialog-scrollable': props.scrollable,
    }));

    const show = () => {
      if (visible.value) return;
      emit('show');
      visible.value = true;
      document.body.classList.add('modal-open');
      emit('update:modelValue', true);
      emit('shown');
    };

    const hide = (trigger?: string) => {
      if (!visible.value) return;
      let prevented = false;
      emit('hide', { trigger, preventDefault: () => (prevented = true) });
      if (prevented) return;
      visible.value = false;
      document.body.classList.remove('modal-open');
      emit('update:modelValue', false);
      emit('hidden');
    };

    const toggle = () => (visible.value ? hide() : show());

    const ok = () => {
      let prevented = false;
      emit('ok', { preventDefault: () => (prevented = true) });
      if (!prevented) hide('ok');
    };

    const cancel = () => {
      emit('cancel');
      hide('cancel');
    };

    const onBackdrop = () => {
      if (!props.noCloseOnBackdrop) hide('backdrop');
    };

    watch(
      () => props.modelValue,
      value => (value ? show() : hide()),
    );

    const api = { show, hide, toggle };
    if (props.id) registerModal(props.id, api);
    onBeforeUnmount(() => {
      if (props.id) unregisterModal(props.id);
      if (visible.value) document.body.classList.remove('modal-open');
    });

    return { visible, rendered, dialogClasses, show, hide, toggle, ok, cancel, onBackdrop };
  },
});
</script>
