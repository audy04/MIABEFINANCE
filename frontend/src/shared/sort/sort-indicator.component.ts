import { defineComponent } from 'vue';

export default defineComponent({
  name: 'SortIndicatorComponent',
  props: {
    currentOrder: String,
    fieldName: String,
    reverse: Boolean,
  },
});
