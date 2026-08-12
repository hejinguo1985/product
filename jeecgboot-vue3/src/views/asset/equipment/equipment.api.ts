import { defHttp } from '/@/utils/http/axios';
import { useMethods } from '/@/hooks/system/useMethods';

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备台账API-----------
enum Api {
  list = '/asset/equipment/list',
  add = '/asset/equipment/add',
  edit = '/asset/equipment/edit',
  delete = '/asset/equipment/delete',
  deleteBatch = '/asset/equipment/deleteBatch',
  queryById = '/asset/equipment/queryById',
  exportXls = '/asset/equipment/exportXls',
  exportXlsTemplate = '/asset/equipment/exportXlsTemplate',
  importExcel = '/asset/equipment/importExcel',
}

export const listEquipment = (params) => defHttp.get({ url: Api.list, params });
export const getEquipmentById = (params) => defHttp.get({ url: Api.queryById, params });
export const saveOrUpdateEquipment = (params, isUpdate) =>
  defHttp.post({ url: isUpdate ? Api.edit : Api.add, params }, { successMessageMode: 'none' });
export const deleteEquipment = (params) =>
  defHttp.delete({ url: Api.delete, params }, { joinParamsToUrl: true, successMessageMode: 'none' });
export const deleteBatchEquipment = (params) =>
  defHttp.delete({ url: Api.deleteBatch, params }, { joinParamsToUrl: true, successMessageMode: 'none' });

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备导入导出-----------
export const getExportUrl = Api.exportXls;
export const getImportUrl = Api.importExcel;
export const getExportTemplateUrl = Api.exportXlsTemplate;

export function exportEquipmentXls(params?) {
  const { handleExportXls } = useMethods();
  return handleExportXls('一物一码设备台账', Api.exportXls, params);
}

export function exportEquipmentTemplate() {
  const { handleExportXls } = useMethods();
  return handleExportXls('一物一码设备导入模板', Api.exportXlsTemplate);
}

export function importEquipmentXls(data, success?) {
  const { handleImportXls } = useMethods();
  return handleImportXls(data, Api.importExcel, success);
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备导入导出-----------
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备台账API-----------
