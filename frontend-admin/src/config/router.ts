export const routerConfig = {
  historyMode: import.meta.env.VITE_ROUTER_HISTORY || 'history',
  defaultHomePath: '/home',
  keepAlive: true,
  progress: true,
  transition: {
    enable: true,
    name: 'fade-slide',
  },
};
