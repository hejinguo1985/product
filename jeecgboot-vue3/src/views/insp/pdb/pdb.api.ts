import { defHttp } from '/@/utils/http/axios';
import { useMethods } from '/@/hooks/system/useMethods';

enum Api {
  equipList = '/insp/pdb/equip/list',
  equipAdd = '/insp/pdb/equip/add',
  equipEdit = '/insp/pdb/equip/edit',
  equipDelete = '/insp/pdb/equip/delete',
  equipById = '/insp/pdb/equip/queryById',
  equipByCode = '/insp/pdb/equip/queryByCode',
  checkItemList = '/insp/pdb/checkItem/list',
  checkItemAdd = '/insp/pdb/checkItem/add',
  checkItemEdit = '/insp/pdb/checkItem/edit',
  checkItemDelete = '/insp/pdb/checkItem/delete',
  recordList = '/insp/pdb/record/list',
  recordSubmit = '/insp/pdb/record/submit',
  recordDetail = '/insp/pdb/record/detail',
  recordDelete = '/insp/pdb/record/delete',
  recordStats = '/insp/pdb/record/stats',
  recordExport = '/insp/pdb/record/exportXls',
  repairList = '/insp/pdb/repair/list',
  repairProgress = '/insp/pdb/repair/updateProgress',
  repairDelete = '/insp/pdb/repair/delete',
  repairExport = '/insp/pdb/repair/exportXls',
}

//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立API-----------
export const getEquipmentList = (params) => defHttp.get({ url: Api.equipList, params });
export const saveOrUpdateEquipment = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.equipEdit : Api.equipAdd, params }, { successMessageMode: 'none' });
export const deleteEquipment = (params) =>
  defHttp.delete({ url: Api.equipDelete, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
export const getEquipmentById = (params) => defHttp.get({ url: Api.equipById, params });
export const getEquipmentByCode = (params) => defHttp.get({ url: Api.equipByCode, params });

export const getCheckItemList = (params?) => defHttp.get({ url: Api.checkItemList, params });
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
/** 配电箱无 type，拉取全部检查项供巡检表单使用 */
export const getCheckItemsByType = async (_params?) => {
  const res = await getCheckItemList({ pageNo: 1, pageSize: 200 });
  return res?.records || res || [];
};
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
export const saveOrUpdateCheckItem = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.checkItemEdit : Api.checkItemAdd, params }, { successMessageMode: 'none' });
export const deleteCheckItem = (params) =>
  defHttp.delete({ url: Api.checkItemDelete, params }, { joinParamsToUrl: true, successMessageMode: 'none' });

export const getRecordList = (params) => defHttp.get({ url: Api.recordList, params });
export const submitInspection = (params) =>
  defHttp.post({ url: Api.recordSubmit, params }, { successMessageMode: 'none' });
export const getRecordDetail = (params) => defHttp.get({ url: Api.recordDetail, params });
export const deleteRecord = (params) =>
  defHttp.delete({ url: Api.recordDelete, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
export const getInspStats = (params?) => defHttp.get({ url: Api.recordStats, params });

export const getRepairList = (params) => defHttp.get({ url: Api.repairList, params });
export const updateRepairProgress = (params) =>
  defHttp.post({ url: Api.repairProgress, params }, { successMessageMode: 'none' });
export const deleteRepair = (params) =>
  defHttp.delete({ url: Api.repairDelete, params }, { joinParamsToUrl: true, successMessageMode: 'none' });

export function exportRecordXls(name = '配电箱巡检记录', params = {}) {
  const { handleExportXls } = useMethods();
  return handleExportXls(name, Api.recordExport, params);
}
export function exportRepairXls(name = '配电箱异常跟进', params = {}) {
  const { handleExportXls } = useMethods();
  return handleExportXls(name, Api.repairExport, params);
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立API-----------
