export interface DevUserInfo {
  homePath?: string;
  id: number;
  password: string;
  realName: string;
  roles: string[];
  username: string;
}

export const DEV_USERS: DevUserInfo[] = [
  {
    id: 1,
    password: '123456',
    realName: 'Admin',
    roles: ['admin'],
    username: 'admin',
    homePath: '/home',
  },
];

export const DEV_ACCESS_CODES = [
  {
    codes: ['home:view'],
    username: 'admin',
  },
];

export const DEV_MENUS = [
  {
    username: 'admin',
    menus: [
      {
        meta: {
          affixTab: true,
          icon: 'lucide:home',
          order: 0,
          title: 'page.home.title',
        },
        name: 'Home',
        path: '/home',
        component: '/home/index',
      },
    ],
  },
];
