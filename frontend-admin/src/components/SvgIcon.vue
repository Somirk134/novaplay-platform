<script setup lang="ts">
defineProps<{
  name: string;
}>();

const paths: Record<string, string> = {
  home: '<path d="M3 11.5 12 4l9 7.5v8a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1v-8Z"/>',
  order: '<path d="M7 3h10l2 3v15H5V6l2-3Z"/><path d="M8 8h8M8 12h8M8 16h5"/>',
  wallet: '<path d="M4 7h16v12H4V7Z"/><path d="M16 12h5v4h-5a2 2 0 0 1 0-4Z"/><path d="M6 7V5h11"/>',
  companion: '<path d="M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8Z"/><path d="M4 21a8 8 0 0 1 16 0"/>',
  studio: '<path d="M4 20h16V8l-8-5-8 5v12Z"/><path d="M9 20v-6h6v6M7 10h2M15 10h2"/>',
  game: '<path d="M6 9h12a4 4 0 0 1 3 6.7 2.5 2.5 0 0 1-4-.6l-.5-1.1h-9L7 15.1a2.5 2.5 0 0 1-4 .6A4 4 0 0 1 6 9Z"/><path d="M8 12v4M6 14h4M16.5 13.5h.1M18.5 15.5h.1"/>',
  shield: '<path d="M12 3 20 6v6c0 5-3.4 8-8 9-4.6-1-8-4-8-9V6l8-3Z"/><path d="m9 12 2 2 4-5"/>',
  chat: '<path d="M4 5h16v10H8l-4 4V5Z"/><path d="M8 9h8M8 12h5"/>',
  gift: '<path d="M4 9h16v12H4V9Z"/><path d="M3 9h18V6H3v3ZM12 6v15"/><path d="M8 6a2 2 0 1 1 4 0M16 6a2 2 0 1 0-4 0"/>',
  gear: '<path d="M12 15.5a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7Z"/><path d="m19 13.5 2-1.5-2-1.5-.6-1.5.8-2.4-2.5-1.4-1.8 1.7-1.6-.3L12 4H9l-.3 2.6-1.6.3-1.8-1.7-2.5 1.4.8 2.4-.6 1.5L1 12l2 1.5.6 1.5-.8 2.4 2.5 1.4 1.8-1.7 1.6.3L9 20h3l.3-2.6 1.6-.3 1.8 1.7 2.5-1.4-.8-2.4.6-1.5Z"/>',
  search: '<path d="M10.5 18a7.5 7.5 0 1 1 5.3-12.8A7.5 7.5 0 0 1 10.5 18Z"/><path d="m16 16 5 5"/>',
  bell: '<path d="M18 16v-5a6 6 0 0 0-12 0v5l-2 2h16l-2-2Z"/><path d="M10 21h4"/>',
  mail: '<path d="M4 6h16v12H4V6Z"/><path d="m4 7 8 6 8-6"/>',
  refresh: '<path d="M20 6v5h-5"/><path d="M4 18v-5h5"/><path d="M19 11a7 7 0 0 0-12-4M5 13a7 7 0 0 0 12 4"/>',
  plus: '<path d="M12 5v14M5 12h14"/>'
};
</script>

<template>
  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" v-html="paths[name] || paths.gear" />
</template>
