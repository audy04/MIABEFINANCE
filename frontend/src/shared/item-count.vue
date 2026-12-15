<template>
  <div class="info item-count">
    <span v-text="t$('global.item-count', { first, second, total })"></span>
  </div>
</template>

<script lang="ts" src="./item-count.component.ts"></script>
