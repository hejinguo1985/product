/**
The routing of this file will not show the layout.
It is an independent new page.
the contents of the file still need to log in to access
 */
import type { AppRouteModule } from '/@/router/types';

// test
// http:ip:port/main-out
export const mainOutRoutes: AppRouteModule[] = [
  {
    path: '/main-out',
    name: 'MainOut',
    component: () => import('/@/views/demo/main-out/index.vue'),
    meta: {
      title: 'MainOut',
      ignoreAuth: true,
    },
  },
  //update-begin---author:hejg ---date:2026-08-11 for：【设备巡检】微信扫码H5档案页-----------
  {
    path: '/insp-h5/equip',
    name: 'InspEquipH5',
    component: () => import('/@/views/insp/h5/EquipH5.vue'),
    meta: {
      title: '设备档案',
      ignoreAuth: true,
    },
  },
  //update-end---author:hejg ---date:2026-08-11 for：【设备巡检】微信扫码H5档案页-----------
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
  {
    path: '/insp-h5/pdb',
    name: 'InspPdbEquipH5',
    component: () => import('/@/views/insp/h5/PdbEquipH5.vue'),
    meta: {
      title: '配电箱档案',
      ignoreAuth: true,
    },
  },
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
];
export const mainOutRouteNames = mainOutRoutes.map((item) => item.name);
