import { defHttp } from '/@/utils/http/axios';

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】现场服务API-----------
enum Api {
  list = '/asset/service/list',
  listByEquip = '/asset/service/listByEquip',
  add = '/asset/service/add',
  delete = '/asset/service/delete',
  queryById = '/asset/service/queryById',
}

export const listService = (params) => defHttp.get({ url: Api.list, params });
export const listServiceByEquip = (params) => defHttp.get({ url: Api.listByEquip, params });
export const getServiceById = (params) => defHttp.get({ url: Api.queryById, params });
export const addServiceRecord = (params) =>
  defHttp.post({ url: Api.add, params }, { successMessageMode: 'none' });
export const deleteServiceRecord = (params) =>
  defHttp.delete({ url: Api.delete, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】现场服务API-----------
