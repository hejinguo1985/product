import { defHttp } from '/@/utils/http/axios';

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户API-----------
enum Api {
  list = '/asset/customer/list',
  add = '/asset/customer/add',
  edit = '/asset/customer/edit',
  delete = '/asset/customer/delete',
  deleteBatch = '/asset/customer/deleteBatch',
  queryById = '/asset/customer/queryById',
  listContacts = '/asset/customer/contacts',
  saveContact = '/asset/customer/contacts',
  deleteContact = '/asset/customer/contacts/delete',
}

export const listCustomer = (params) => defHttp.get({ url: Api.list, params });
export const getCustomerById = (params) => defHttp.get({ url: Api.queryById, params });
export const saveOrUpdateCustomer = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.edit : Api.add, params }, { successMessageMode: 'none' });
export const deleteCustomer = (params) =>
  defHttp.delete({ url: Api.delete, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
export const deleteBatchCustomer = (params) =>
  defHttp.delete({ url: Api.deleteBatch, params }, { joinParamsToUrl: true, successMessageMode: 'none' });

export const listContacts = (params) => defHttp.get({ url: Api.listContacts, params });
export const saveOrUpdateContact = (params, _isUpdate) =>
  defHttp.post({ url: Api.saveContact, params }, { successMessageMode: 'none' });
export const deleteContact = (params) =>
  defHttp.delete({ url: Api.deleteContact, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户API-----------
