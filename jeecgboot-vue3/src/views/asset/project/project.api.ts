import { defHttp } from '/@/utils/http/axios';

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】项目API-----------
enum Api {
  list = '/asset/project/list',
  add = '/asset/project/add',
  edit = '/asset/project/edit',
  delete = '/asset/project/delete',
  deleteBatch = '/asset/project/deleteBatch',
  queryById = '/asset/project/queryById',
}

export const listProject = (params) => defHttp.get({ url: Api.list, params });
export const getProjectById = (params) => defHttp.get({ url: Api.queryById, params });
export const saveOrUpdateProject = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.edit : Api.add, params }, { successMessageMode: 'none' });
export const deleteProject = (params) =>
  defHttp.delete({ url: Api.delete, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
export const deleteBatchProject = (params) =>
  defHttp.delete({ url: Api.deleteBatch, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】项目API-----------
