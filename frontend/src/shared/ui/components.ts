/*
 * Remplaçants légers des composants bootstrap-vue utilisés par l'application.
 * Ils produisent le même HTML Bootstrap 4, sans la couche de compatibilité Vue 2.
 */
import {
  type PropType,
  type VNode,
  computed,
  defineComponent,
  h,
  inject,
  onBeforeUnmount,
  provide,
  reactive,
  ref,
  resolveComponent,
  watch,
} from 'vue';

const routerOrAnchor = (to: any, href: string | undefined, classes: any, attrs: Record<string, any>, children: any) => {
  if (to) {
    const RouterLink = resolveComponent('router-link') as any;
    return h(RouterLink, { to, class: classes, ...attrs }, () => children);
  }
  return h('a', { href: href ?? '#', class: classes, ...attrs }, children);
};

export const BButton = defineComponent({
  name: 'BButton',
  props: {
    variant: { type: String, default: 'secondary' },
    size: { type: String, default: undefined },
    block: { type: Boolean, default: false },
    pill: { type: Boolean, default: false },
    disabled: { type: Boolean, default: false },
    type: { type: String, default: 'button' },
    to: { type: [String, Object], default: undefined },
    href: { type: String, default: undefined },
  },
  setup(props, { slots }) {
    const classes = computed(() => [
      'btn',
      `btn-${props.variant}`,
      { [`btn-${props.size}`]: !!props.size, 'btn-block': props.block, 'rounded-pill': props.pill, disabled: props.disabled },
    ]);
    return () =>
      props.to || props.href
        ? routerOrAnchor(props.to, props.href, classes.value, { role: 'button' }, slots.default?.())
        : h('button', { type: props.type, class: classes.value, disabled: props.disabled }, slots.default?.());
  },
});

export const BBadge = defineComponent({
  name: 'BBadge',
  props: { variant: { type: String, default: 'secondary' }, pill: { type: Boolean, default: false } },
  setup(props, { slots }) {
    return () => h('span', { class: ['badge', `badge-${props.variant}`, { 'badge-pill': props.pill }] }, slots.default?.());
  },
});

export const BAlert = defineComponent({
  name: 'BAlert',
  props: {
    variant: { type: String, default: 'info' },
    show: { type: [Boolean, Number], default: false },
    dismissible: { type: Boolean, default: false },
  },
  emits: ['dismissed'],
  setup(props, { slots, emit }) {
    const closed = ref(false);
    watch(
      () => props.show,
      () => (closed.value = false),
    );
    return () =>
      props.show && !closed.value
        ? h('div', { class: ['alert', `alert-${props.variant}`, { 'alert-dismissible': props.dismissible }], role: 'alert' }, [
            slots.default?.(),
            props.dismissible
              ? h(
                  'button',
                  {
                    type: 'button',
                    class: 'close',
                    'aria-label': 'Fermer',
                    onClick: () => {
                      closed.value = true;
                      emit('dismissed');
                    },
                  },
                  '×',
                )
              : null,
          ])
        : null;
  },
});

export const BSpinner = defineComponent({
  name: 'BSpinner',
  props: { variant: { type: String, default: undefined }, label: { type: String, default: undefined }, small: Boolean },
  setup(props) {
    return () =>
      h('span', { class: ['spinner-border', { [`text-${props.variant}`]: !!props.variant, 'spinner-border-sm': props.small }], role: 'status' }, [
        props.label ? h('span', { class: 'sr-only' }, props.label) : null,
      ]);
  },
});

export const BLink = defineComponent({
  name: 'BLink',
  props: { to: { type: [String, Object], default: undefined }, href: { type: String, default: undefined } },
  setup(props, { slots }) {
    return () => routerOrAnchor(props.to, props.href, undefined, {}, slots.default?.());
  },
});

export const BCard = defineComponent({
  name: 'BCard',
  props: { title: { type: String, default: undefined } },
  setup(props, { slots }) {
    return () =>
      h('div', { class: 'card' }, [
        h('div', { class: 'card-body' }, [props.title ? h('h4', { class: 'card-title' }, props.title) : null, slots.default?.()]),
      ]);
  },
});

export const BForm = defineComponent({
  name: 'BForm',
  setup(_, { slots }) {
    return () => h('form', {}, slots.default?.());
  },
});

export const BFormInput = defineComponent({
  name: 'BFormInput',
  props: { modelValue: { type: [String, Number], default: '' }, type: { type: String, default: 'text' } },
  emits: ['update:modelValue'],
  setup(props, { emit }) {
    return () =>
      h('input', {
        class: 'form-control',
        type: props.type,
        value: props.modelValue,
        onInput: (e: Event) => emit('update:modelValue', (e.target as HTMLInputElement).value),
      });
  },
});

export const BFormCheckbox = defineComponent({
  name: 'BFormCheckbox',
  props: { modelValue: { type: Boolean, default: false }, id: { type: String, default: undefined }, name: String },
  emits: ['update:modelValue'],
  setup(props, { slots, emit }) {
    return () =>
      h('div', { class: 'custom-control custom-checkbox' }, [
        h('input', {
          type: 'checkbox',
          class: 'custom-control-input',
          id: props.id,
          name: props.name,
          checked: props.modelValue,
          onChange: (e: Event) => emit('update:modelValue', (e.target as HTMLInputElement).checked),
        }),
        h('label', { class: 'custom-control-label', for: props.id }, slots.default?.()),
      ]);
  },
});

/** Sélecteur de date : un champ HTML natif, valeur au format AAAA-MM-JJ. */
export const BFormDatepicker = defineComponent({
  name: 'BFormDatepicker',
  props: { modelValue: { type: [String, Date], default: '' }, name: String },
  emits: ['update:modelValue', 'context'],
  setup(props, { emit }) {
    const value = computed(() => {
      const v: any = props.modelValue;
      if (!v) return '';
      if (v instanceof Date) return v.toISOString().slice(0, 10);
      return String(v).slice(0, 10);
    });
    return () =>
      h('input', {
        type: 'date',
        class: 'form-control',
        name: props.name,
        value: value.value,
        onInput: (e: Event) => {
          const v = (e.target as HTMLInputElement).value;
          emit('update:modelValue', v);
          emit('context', { selectedYMD: v });
        },
      });
  },
});

export const BInputGroup = defineComponent({
  name: 'BInputGroup',
  setup(_, { slots }) {
    return () => h('div', { class: 'input-group' }, slots.default?.());
  },
});

export const BInputGroupPrepend = defineComponent({
  name: 'BInputGroupPrepend',
  setup(_, { slots }) {
    return () => h('div', { class: 'input-group-prepend' }, slots.default?.());
  },
});

/** Pagination Bootstrap ; v-model = numéro de page (commence à 1). */
export const BPagination = defineComponent({
  name: 'BPagination',
  props: {
    modelValue: { type: Number, default: 1 },
    totalRows: { type: Number, default: 0 },
    perPage: { type: Number, default: 20 },
    limit: { type: Number, default: 5 },
    size: { type: String, default: undefined },
    align: { type: String, default: undefined },
    pills: { type: Boolean, default: false },
  },
  emits: ['update:modelValue', 'change'],
  setup(props, { emit }) {
    const pages = computed(() => Math.max(1, Math.ceil(props.totalRows / props.perPage)));
    const go = (p: number) => {
      const page = Math.min(Math.max(1, p), pages.value);
      if (page !== props.modelValue) {
        emit('update:modelValue', page);
        emit('change', page);
      }
    };
    const visible = computed(() => {
      const half = Math.floor(props.limit / 2);
      let start = Math.max(1, props.modelValue - half);
      const end = Math.min(pages.value, start + props.limit - 1);
      start = Math.max(1, end - props.limit + 1);
      return Array.from({ length: end - start + 1 }, (_, i) => start + i);
    });
    const item = (label: string, page: number, disabled = false, active = false) =>
      h('li', { class: ['page-item', { disabled, active }] }, [
        h(
          'a',
          {
            class: 'page-link',
            href: '#',
            onClick: (e: Event) => {
              e.preventDefault();
              if (!disabled) go(page);
            },
          },
          label,
        ),
      ]);
    return () =>
      h(
        'ul',
        {
          class: [
            'pagination',
            { [`pagination-${props.size}`]: !!props.size, 'b-pagination-pills': props.pills },
            props.align === 'center' ? 'justify-content-center' : props.align === 'right' || props.align === 'end' ? 'justify-content-end' : '',
          ],
        },
        [
          item('«', 1, props.modelValue <= 1),
          item('‹', props.modelValue - 1, props.modelValue <= 1),
          ...visible.value.map(p => item(String(p), p, false, p === props.modelValue)),
          item('›', props.modelValue + 1, props.modelValue >= pages.value),
          item('»', pages.value, props.modelValue >= pages.value),
        ],
      );
  },
});

/* ---------- Onglets ---------- */
type TabEntry = { id: number; title: any; titleSlot?: () => VNode[] | undefined; classes: any };
let tabSeq = 0;

export const BTabs = defineComponent({
  name: 'BTabs',
  props: {
    modelValue: { type: Number, default: 0 },
    contentClass: { type: [String, Array, Object], default: undefined },
    fill: { type: Boolean, default: false },
    pills: { type: Boolean, default: false },
  },
  emits: ['update:modelValue', 'activate-tab'],
  setup(props, { slots, emit }) {
    const tabs = reactive<TabEntry[]>([]);
    const active = ref(props.modelValue);
    watch(
      () => props.modelValue,
      v => (active.value = v),
    );
    const select = (index: number) => {
      active.value = index;
      emit('update:modelValue', index);
      emit('activate-tab', index);
    };
    provide('bTabs', {
      register: (entry: TabEntry) => tabs.push(entry),
      unregister: (id: number) => {
        const i = tabs.findIndex(t => t.id === id);
        if (i >= 0) tabs.splice(i, 1);
      },
      isActive: (id: number) => tabs.findIndex(t => t.id === id) === active.value,
    });
    return () =>
      h('div', { class: 'tabs' }, [
        h(
          'ul',
          { class: ['nav', props.pills ? 'nav-pills' : 'nav-tabs', { 'nav-fill': props.fill }], role: 'tablist' },
          tabs.map((tab, index) =>
            h('li', { class: 'nav-item', key: tab.id }, [
              h(
                'a',
                {
                  class: ['nav-link', { active: index === active.value }],
                  href: '#',
                  role: 'tab',
                  onClick: (e: Event) => {
                    e.preventDefault();
                    select(index);
                  },
                },
                tab.titleSlot ? tab.titleSlot() : tab.title,
              ),
            ]),
          ),
        ),
        h('div', { class: ['tab-content', props.contentClass] }, slots.default?.()),
      ]);
  },
});

export const BTab = defineComponent({
  name: 'BTab',
  props: { title: { type: String, default: '' } },
  setup(props, { slots }) {
    const parent = inject<any>('bTabs');
    const id = ++tabSeq;
    parent?.register({ id, title: props.title, titleSlot: slots.title });
    onBeforeUnmount(() => parent?.unregister(id));
    return () => {
      const active = parent?.isActive(id);
      return h('div', { class: ['tab-pane', { active, show: active }], role: 'tabpanel' }, active ? slots.default?.() : null);
    };
  },
});

/* ---------- Tableau simple ---------- */
type Field = string | { key: string; label?: string; class?: string; thClass?: string; tdClass?: string };

export const BTable = defineComponent({
  name: 'BTable',
  props: {
    items: { type: Array as PropType<any[]>, default: () => [] },
    fields: { type: Array as PropType<Field[]>, default: undefined },
    striped: Boolean,
    hover: Boolean,
    small: Boolean,
    responsive: Boolean,
    theadClass: { type: [String, Array, Object], default: undefined },
  },
  setup(props, { slots }) {
    const columns = computed(() => {
      const fields = props.fields ?? (props.items[0] ? Object.keys(props.items[0]) : []);
      return fields.map(f => (typeof f === 'string' ? { key: f, label: f } : { label: f.key, ...f }));
    });
    const table = () =>
      h('table', { class: ['table', { 'table-striped': props.striped, 'table-hover': props.hover, 'table-sm': props.small }] }, [
        h('thead', { class: props.theadClass }, [h('tr', columns.value.map(c => h('th', { class: [c.class, c.thClass] }, c.label)))]),
        h(
          'tbody',
          props.items.map((item, index) =>
            h(
              'tr',
              columns.value.map(c => {
                const slot = slots[`cell(${c.key})`];
                const value = item[c.key];
                return h('td', { class: [c.class, c.tdClass] }, slot ? slot({ item, value, index, field: c }) : value);
              }),
            ),
          ),
        ),
      ]);
    return () => (props.responsive ? h('div', { class: 'table-responsive' }, [table()]) : table());
  },
});

/* ---------- Barre de navigation ---------- */
export const BNavbar = defineComponent({
  name: 'BNavbar',
  props: { type: { type: String, default: 'dark' }, toggleable: { type: String, default: 'md' }, variant: String },
  setup(props, { slots }) {
    const open = ref(false);
    provide('bNavbar', { open, toggle: () => (open.value = !open.value) });
    return () =>
      h(
        'nav',
        { class: ['navbar', `navbar-${props.type}`, `navbar-expand-${props.toggleable}`, props.variant ? `bg-${props.variant}` : ''] },
        slots.default?.(),
      );
  },
});

export const BNavbarBrand = defineComponent({
  name: 'BNavbarBrand',
  props: { to: { type: [String, Object], default: undefined } },
  setup(props, { slots }) {
    return () => routerOrAnchor(props.to, '#', 'navbar-brand', {}, slots.default?.());
  },
});

export const BNavbarToggle = defineComponent({
  name: 'BNavbarToggle',
  setup(_, { slots }) {
    const navbar = inject<any>('bNavbar');
    return () => h('button', { type: 'button', class: 'navbar-toggler', onClick: () => navbar?.toggle() }, slots.default?.());
  },
});

export const BCollapse = defineComponent({
  name: 'BCollapse',
  props: { isNav: Boolean },
  setup(props, { slots }) {
    const navbar = inject<any>('bNavbar', null);
    return () => h('div', { class: ['collapse', { 'navbar-collapse': props.isNav, show: navbar?.open.value }] }, slots.default?.());
  },
});

export const BNavbarNav = defineComponent({
  name: 'BNavbarNav',
  setup(_, { slots }) {
    return () => h('ul', { class: 'navbar-nav' }, slots.default?.());
  },
});

export const BNavItem = defineComponent({
  name: 'BNavItem',
  props: { to: { type: [String, Object], default: undefined }, href: String },
  setup(props, { slots }) {
    return () => h('li', { class: 'nav-item' }, [routerOrAnchor(props.to, props.href, 'nav-link', {}, slots.default?.())]);
  },
});

export const BNavItemDropdown = defineComponent({
  name: 'BNavItemDropdown',
  props: { right: Boolean, id: String },
  setup(props, { slots }) {
    const open = ref(false);
    const close = () => (open.value = false);
    const onDocClick = () => close();
    watch(open, value => {
      if (value) setTimeout(() => document.addEventListener('click', onDocClick, { once: true }));
    });
    onBeforeUnmount(() => document.removeEventListener('click', onDocClick));
    provide('bDropdown', { close });
    return () =>
      h('li', { class: ['nav-item', 'b-nav-dropdown', 'dropdown', { show: open.value }], id: props.id }, [
        h(
          'a',
          {
            class: 'nav-link dropdown-toggle',
            href: '#',
            role: 'button',
            'aria-haspopup': 'true',
            'aria-expanded': String(open.value),
            onClick: (e: Event) => {
              e.preventDefault();
              open.value = !open.value;
            },
          },
          slots['button-content']?.(),
        ),
        h('ul', { class: ['dropdown-menu', { 'dropdown-menu-right': props.right, show: open.value }] }, slots.default?.()),
      ]);
  },
});

export const BDropdownItem = defineComponent({
  name: 'BDropdownItem',
  props: { to: { type: [String, Object], default: undefined }, href: String, activeClass: String },
  emits: ['click'],
  setup(props, { slots, emit }) {
    const dropdown = inject<any>('bDropdown', null);
    const onClick = (e: Event) => {
      emit('click', e);
      dropdown?.close();
    };
    return () =>
      h('li', { role: 'presentation' }, [
        props.to
          ? h(resolveComponent('router-link') as any, { to: props.to, class: 'dropdown-item', activeClass: props.activeClass, onClick }, () =>
              slots.default?.(),
            )
          : h(
              'a',
              {
                class: 'dropdown-item',
                href: props.href ?? '#',
                onClick: (e: Event) => {
                  if (!props.href) e.preventDefault();
                  onClick(e);
                },
              },
              slots.default?.(),
            ),
      ]);
  },
});
