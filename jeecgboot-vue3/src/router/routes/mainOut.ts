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
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】H5需登录，登录后回跳原路径-----------
  {
    path: '/insp-h5/equip',
    name: 'InspEquipH5',
    component: () => import('/@/views/insp/h5/EquipH5.vue'),
    meta: {
      title: '设备巡检',
    },
  },
  {
    path: '/insp-h5/pdb',
    name: 'InspPdbEquipH5',
    component: () => import('/@/views/insp/h5/PdbEquipH5.vue'),
    meta: {
      title: '配电箱巡检',
    },
  },
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】H5需登录，登录后回跳原路径-----------
  //update-end---author:hejg ---date:2026-08-11 for：【设备巡检】微信扫码H5档案页-----------
  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】H5扫码档案页（可匿名看档案）-----------
  {
    path: '/asset-h5/equip',
    name: 'AssetEquipH5',
    component: () => import('/@/views/asset/h5/EquipH5.vue'),
    meta: {
      title: '一物一码',
      ignoreAuth: true,
    },
  },
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】H5扫码档案页（可匿名看档案）-----------
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】H5工作台路由-----------
  {
    path: '/asset-h5/workbench',
    name: 'AssetWorkbenchH5',
    component: () => import('/@/views/asset/h5/WorkbenchH5.vue'),
    meta: {
      title: '一物一码工作台',
      ignoreAuth: true,
    },
  },
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】H5工作台路由-----------
];
export const mainOutRouteNames = mainOutRoutes.map((item) => item.name);
