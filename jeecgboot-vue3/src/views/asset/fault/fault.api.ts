import { defHttp } from '/@/utils/http/axios';

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】故障工单API-----------
enum Api {
  list = '/asset/fault/list',
  add = '/asset/fault/add',
  edit = '/asset/fault/edit',
  delete = '/asset/fault/delete',
  deleteBatch = '/asset/fault/deleteBatch',
  queryById = '/asset/fault/queryById',
  handle = '/asset/fault/handle',
  // H5/PC 评价：优先走 public（与扫码页一致）；PC 也可调 /asset/fault/rate
  rate = '/asset/public/fault/rate',
}

export const listFault = (params) => defHttp.get({ url: Api.list, params });
export const listFaultByEquip = (params) => defHttp.get({ url: '/asset/fault/listByEquip', params });
export const getFaultById = (params) => defHttp.get({ url: Api.queryById, params });
export const saveOrUpdateFault = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.edit : Api.add, params }, { successMessageMode: 'none' });
export const handleFault = (params) =>
  defHttp.post({ url: Api.handle, params }, { successMessageMode: 'none' });
export const rateFault = (data) =>
  defHttp.post({ url: Api.rate, data }, { successMessageMode: 'none' });
export const deleteFault = (params) =>
  defHttp.delete({ url: Api.delete, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
export const deleteBatchFault = (params) =>
  defHttp.delete({ url: Api.deleteBatch, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】故障工单API-----------
