import { defHttp } from '/@/utils/http/axios';
import { useMethods } from '/@/hooks/system/useMethods';

enum Api {
  typeAll = '/insp/equipType/all',
  typeAdd = '/insp/equipType/add',
  typeEdit = '/insp/equipType/edit',
  typeDelete = '/insp/equipType/delete',
  equipList = '/insp/equipment/list',
  equipAdd = '/insp/equipment/add',
  equipEdit = '/insp/equipment/edit',
  equipDelete = '/insp/equipment/delete',
  equipById = '/insp/equipment/queryById',
  equipByCode = '/insp/equipment/queryByCode',
  checkItems = '/insp/checkItem/listByType',
  checkItemList = '/insp/checkItem/list',
  checkItemAdd = '/insp/checkItem/add',
  checkItemEdit = '/insp/checkItem/edit',
  checkItemDelete = '/insp/checkItem/delete',
  recordList = '/insp/record/list',
  recordSubmit = '/insp/record/submit',
  recordDetail = '/insp/record/detail',
  recordDelete = '/insp/record/delete',
  recordStats = '/insp/record/stats',
  recordExport = '/insp/record/exportXls',
  repairList = '/insp/repair/list',
  repairProgress = '/insp/repair/updateProgress',
  repairDelete = '/insp/repair/delete',
  repairExport = '/insp/repair/exportXls',
}

export const getEquipTypeAll = () => defHttp.get({ url: Api.typeAll });
export const saveOrUpdateEquipType = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.typeEdit : Api.typeAdd, params });
export const deleteEquipType = (params) =>
  defHttp.delete({ url: Api.typeDelete, params }, { joinParamsToUrl: true });

export const getEquipmentList = (params) => defHttp.get({ url: Api.equipList, params });
export const saveOrUpdateEquipment = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.equipEdit : Api.equipAdd, params });
export const deleteEquipment = (params) =>
  defHttp.delete({ url: Api.equipDelete, params }, { joinParamsToUrl: true });
export const getEquipmentById = (params) => defHttp.get({ url: Api.equipById, params });
export const getEquipmentByCode = (params) => defHttp.get({ url: Api.equipByCode, params });

export const getCheckItemsByType = (params) => defHttp.get({ url: Api.checkItems, params });
export const getCheckItemList = (params) => defHttp.get({ url: Api.checkItemList, params });
export const saveOrUpdateCheckItem = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.checkItemEdit : Api.checkItemAdd, params });
export const deleteCheckItem = (params) =>
  defHttp.delete({ url: Api.checkItemDelete, params }, { joinParamsToUrl: true });

export const getRecordList = (params) => defHttp.get({ url: Api.recordList, params });
export const submitInspection = (params) => defHttp.post({ url: Api.recordSubmit, params });
export const getRecordDetail = (params) => defHttp.get({ url: Api.recordDetail, params });
export const deleteRecord = (params) =>
  defHttp.delete({ url: Api.recordDelete, params }, { joinParamsToUrl: true });
export const getInspStats = (params?) => defHttp.get({ url: Api.recordStats, params });
export const getRecordExportUrl = Api.recordExport;

export const getRepairList = (params) => defHttp.get({ url: Api.repairList, params });
export const updateRepairProgress = (params) => defHttp.post({ url: Api.repairProgress, params });
export const deleteRepair = (params) =>
  defHttp.delete({ url: Api.repairDelete, params }, { joinParamsToUrl: true });
export const getRepairExportUrl = Api.repairExport;

export function exportRecordXls(name = '巡检记录', params = {}) {
  const { handleExportXls } = useMethods();
  return handleExportXls(name, Api.recordExport, params);
}
export function exportRepairXls(name = '异常维修工单', params = {}) {
  const { handleExportXls } = useMethods();
  return handleExportXls(name, Api.repairExport, params);
}
