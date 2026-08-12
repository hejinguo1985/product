import { defHttp } from '/@/utils/http/axios';

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】产品型号API-----------
enum Api {
  list = '/asset/equipType/list',
  add = '/asset/equipType/add',
  edit = '/asset/equipType/edit',
  delete = '/asset/equipType/delete',
  deleteBatch = '/asset/equipType/deleteBatch',
  queryById = '/asset/equipType/queryById',
  listFields = '/asset/equipType/fields',
  addField = '/asset/equipType/fields/add',
  editField = '/asset/equipType/fields/edit',
  deleteField = '/asset/equipType/fields/delete',
}

export const listEquipType = (params) => defHttp.get({ url: Api.list, params });
export const getEquipTypeById = (params) => defHttp.get({ url: Api.queryById, params });
export const saveOrUpdateEquipType = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.edit : Api.add, params }, { successMessageMode: 'none' });
export const deleteEquipType = (params) =>
  defHttp.delete({ url: Api.delete, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
export const deleteBatchEquipType = (params) =>
  defHttp.delete({ url: Api.deleteBatch, params }, { joinParamsToUrl: true, successMessageMode: 'none' });

export const listFields = (params) => defHttp.get({ url: Api.listFields, params });
export const saveOrUpdateField = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.editField : Api.addField, params }, { successMessageMode: 'none' });
export const deleteField = (params) =>
  defHttp.delete({ url: Api.deleteField, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】产品型号API-----------
