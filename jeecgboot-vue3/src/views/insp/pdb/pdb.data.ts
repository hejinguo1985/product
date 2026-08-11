import { BasicColumn, FormSchema } from '/@/components/Table';

/**
 * 配电箱巡检专属档案表单（对照草料一箱一码场景）
 * https://cli.im/template/detail/2684358
 */
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
export const pdbEquipFormSchema: FormSchema[] = [
  { field: 'id', label: '主键', component: 'Input', show: false },
  {
    field: 'divider-basic',
    component: 'Divider',
    label: '基础信息',
    colProps: { span: 24 },
  },
  {
    field: 'equipName',
    label: '配电箱名称',
    component: 'Input',
    required: true,
    colProps: { span: 12 },
    componentProps: { placeholder: '如：一级配电箱PDB-A01' },
  },
  {
    field: 'equipCode',
    label: '设备编码',
    component: 'Input',
    colProps: { span: 12 },
    componentProps: { placeholder: '留空则自动生成，用于二维码标签' },
  },
  {
    field: 'pdbGrade',
    label: '箱体级别',
    component: 'Select',
    required: true,
    colProps: { span: 12 },
    componentProps: {
      options: [
        { label: '一级配电箱', value: '一级' },
        { label: '二级配电箱', value: '二级' },
        { label: '三级配电箱', value: '三级' },
      ],
    },
  },
  {
    field: 'siteType',
    label: '场所类型',
    component: 'Select',
    required: true,
    colProps: { span: 12 },
    componentProps: {
      options: [
        { label: '建筑工地', value: '建筑工地' },
        { label: '车间工厂', value: '车间工厂' },
        { label: '住宅小区', value: '住宅小区' },
      ],
    },
  },
  {
    field: 'location',
    label: '安装位置',
    component: 'Input',
    required: true,
    colProps: { span: 12 },
    componentProps: { placeholder: '如：一号楼配电间A区 / 施工临电B区' },
  },
  {
    field: 'responsible',
    label: '责任人',
    component: 'Input',
    colProps: { span: 12 },
    componentProps: { placeholder: '现场电工 / 维修负责人' },
  },
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  {
    field: 'repairContact',
    label: '维修联系人',
    component: 'Input',
    colProps: { span: 12 },
    componentProps: { placeholder: '故障报修对接人 / 电话' },
  },
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  {
    field: 'status',
    label: '运行状态',
    component: 'Select',
    defaultValue: '正常',
    colProps: { span: 12 },
    componentProps: {
      options: [
        { label: '正常', value: '正常' },
        { label: '异常', value: '异常' },
        { label: '停用', value: '停用' },
      ],
    },
  },
  {
    field: 'divider-tech',
    component: 'Divider',
    label: '技术参数',
    colProps: { span: 24 },
  },
  {
    field: 'voltageLevel',
    label: '电压等级',
    component: 'Select',
    required: true,
    colProps: { span: 12 },
    componentProps: {
      options: [
        { label: '220V', value: '220V' },
        { label: '380V', value: '380V' },
        { label: '220/380V', value: '220/380V' },
      ],
    },
  },
  {
    field: 'circuitCount',
    label: '回路数',
    component: 'InputNumber',
    required: true,
    colProps: { span: 12 },
    componentProps: { min: 1, max: 128, placeholder: '如：12', style: { width: '100%' } },
  },
  {
    field: 'boxModel',
    label: '箱体型号',
    component: 'Input',
    colProps: { span: 12 },
    componentProps: { placeholder: '如：XL-21 / JXF / PZ30' },
  },
  {
    field: 'protectLevel',
    label: '防护等级',
    component: 'Select',
    colProps: { span: 12 },
    componentProps: {
      options: [
        { label: 'IP30', value: 'IP30' },
        { label: 'IP44', value: 'IP44' },
        { label: 'IP54', value: 'IP54' },
        { label: 'IP65', value: 'IP65' },
      ],
    },
  },
  {
    field: 'divider-plan',
    component: 'Divider',
    label: '巡检计划',
    colProps: { span: 24 },
  },
  {
    field: 'inspCycleDays',
    label: '巡检周期',
    component: 'Select',
    defaultValue: 30,
    colProps: { span: 12 },
    componentProps: {
      options: [
        { label: '每周（7天）', value: 7 },
        { label: '每半月（15天）', value: 15 },
        { label: '每月（30天）', value: 30 },
        { label: '每季（90天）', value: 90 },
      ],
    },
    helpMessage: '用于超期前提醒与计划安排',
  },
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  {
    field: 'remindDaysBefore',
    label: '提前提醒',
    component: 'InputNumber',
    defaultValue: 3,
    colProps: { span: 12 },
    componentProps: { min: 0, max: 30, addonAfter: '天', style: { width: '100%' } },
    helpMessage: '距下次巡检 N 天内显示「即将超期」',
  },
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  {
    field: 'nextInspDate',
    label: '下次巡检',
    component: 'DatePicker',
    colProps: { span: 12 },
    componentProps: { valueFormat: 'YYYY-MM-DD', style: { width: '100%' } },
  },
  {
    field: 'divider-media',
    component: 'Divider',
    label: '图片与资料',
    colProps: { span: 24 },
  },
  {
    field: 'images',
    label: '现场照片',
    component: 'JImageUpload',
    helpMessage: '箱体外观、铭牌等，扫码可查看',
    componentProps: {
      fileMax: 20,
      multiple: true,
      listType: 'picture-card',
      text: '上传照片',
      bizPath: 'insp/pdb',
    },
    colProps: { span: 24 },
  },
  {
    field: 'drawings',
    label: '制度/接线图',
    component: 'JUpload',
    helpMessage: '巡检标准、电气接线图、操作规程等',
    componentProps: {
      text: '上传文件',
      maxCount: 20,
      multiple: true,
      download: true,
      mover: true,
      bizPath: 'insp/pdb',
    },
    colProps: { span: 24 },
  },
  {
    field: 'paramsInfo',
    label: '其他说明',
    component: 'InputTextArea',
    componentProps: {
      rows: 3,
      placeholder: '额外技术说明、注意事项等（可选）',
    },
    colProps: { span: 24 },
  },
  {
    field: 'remark',
    label: '备注',
    component: 'InputTextArea',
    componentProps: { rows: 2 },
    colProps: { span: 24 },
  },
];

export const recordColumns: BasicColumn[] = [
  { title: '设备编码', dataIndex: 'equipCode', width: 140 },
  { title: '配电箱名称', dataIndex: 'equipName', width: 180 },
  { title: '巡检类型', dataIndex: 'inspType', width: 100 },
  { title: '巡检结果', dataIndex: 'result', width: 90 },
  { title: '异常类型', dataIndex: 'exceptionType', width: 110 },
  { title: '巡检人', dataIndex: 'inspector', width: 100 },
  { title: '巡检时间', dataIndex: 'inspTime', width: 170 },
  { title: '位置', dataIndex: 'location', width: 160 },
  { title: '备注', dataIndex: 'remark' },
];

export const recordSearchSchema: FormSchema[] = [
  {
    field: 'equipName',
    label: '配电箱名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'inspType',
    label: '巡检类型',
    component: 'Select',
    colProps: { span: 6 },
    componentProps: {
      options: [
        { label: '日常巡检', value: '日常巡检' },
        { label: '定期保养', value: '定期保养' },
        { label: '故障报修', value: '故障报修' },
      ],
    },
  },
  {
    field: 'result',
    label: '巡检结果',
    component: 'Select',
    colProps: { span: 6 },
    componentProps: {
      options: [
        { label: '正常', value: '正常' },
        { label: '异常', value: '异常' },
      ],
    },
  },
  {
    field: 'inspector',
    label: '巡检人',
    component: 'Input',
    colProps: { span: 6 },
  },
];

export const repairColumns: BasicColumn[] = [
  { title: '设备编码', dataIndex: 'equipCode', width: 130 },
  { title: '配电箱名称', dataIndex: 'equipName', width: 160 },
  { title: '异常类型', dataIndex: 'exceptionType', width: 110 },
  { title: '问题简述', dataIndex: 'title', width: 180 },
  { title: '进度', dataIndex: 'status', width: 90 },
  { title: '上报人', dataIndex: 'reporter', width: 90 },
  { title: '处理人', dataIndex: 'handler', width: 90 },
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  { title: '验收人', dataIndex: 'acceptor', width: 90 },
  { title: '验收结果', dataIndex: 'acceptResult', width: 90 },
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  { title: '上报时间', dataIndex: 'reportTime', width: 170 },
  { title: '完成时间', dataIndex: 'finishTime', width: 170 },
];

export const repairSearchSchema: FormSchema[] = [
  {
    field: 'equipName',
    label: '配电箱名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'status',
    label: '进度',
    component: 'Select',
    colProps: { span: 6 },
    componentProps: {
      options: [
        { label: '待处理', value: '待处理' },
        { label: '维修中', value: '维修中' },
        //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        { label: '待验收', value: '待验收' },
        //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        { label: '已完成', value: '已完成' },
      ],
    },
  },
  {
    field: 'exceptionType',
    label: '异常类型',
    component: 'Input',
    colProps: { span: 6 },
  },
];

export const checkItemColumns: BasicColumn[] = [
  { title: '检查项', dataIndex: 'itemName', width: 220 },
  { title: '控件类型', dataIndex: 'itemType', width: 100 },
  { title: '选项', dataIndex: 'options', width: 160 },
  { title: '必填', dataIndex: 'required', width: 80 },
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  { title: '异常必拍', dataIndex: 'requirePhoto', width: 90 },
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  { title: '排序', dataIndex: 'sortNo', width: 80 },
];

export const checkItemFormSchema: FormSchema[] = [
  { field: 'id', label: 'id', component: 'Input', show: false },
  {
    field: 'itemName',
    label: '检查项名称',
    component: 'Input',
    required: true,
  },
  {
    field: 'itemType',
    label: '控件类型',
    component: 'Select',
    required: true,
    defaultValue: 'radio',
    componentProps: {
      options: [
        { label: '正常/异常', value: 'radio' },
        { label: '文本说明', value: 'text' },
      ],
    },
  },
  {
    field: 'options',
    label: '选项',
    component: 'Input',
    defaultValue: '正常,异常',
    componentProps: { placeholder: '逗号分隔，如：正常,异常' },
    ifShow: ({ values }) => values.itemType === 'radio',
  },
  {
    field: 'required',
    label: '是否必填',
    component: 'Select',
    defaultValue: 1,
    componentProps: {
      options: [
        { label: '是', value: 1 },
        { label: '否', value: 0 },
      ],
    },
  },
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  {
    field: 'requirePhoto',
    label: '异常必拍',
    component: 'Switch',
    defaultValue: 0,
    componentProps: { checkedValue: 1, unCheckedValue: 0 },
    helpMessage: '该项判定为异常时，提交须上传现场照片',
  },
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  {
    field: 'sortNo',
    label: '排序',
    component: 'InputNumber',
    defaultValue: 1,
  },
];

export const repairProgressFormSchema: FormSchema[] = [
  {
    field: 'status',
    label: '进度',
    component: 'Select',
    required: true,
    componentProps: {
      options: [
        { label: '待处理', value: '待处理' },
        { label: '维修中', value: '维修中' },
        //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        { label: '待验收', value: '待验收' },
        //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        { label: '已完成', value: '已完成' },
      ],
    },
  },
  {
    field: 'handler',
    label: '处理人',
    component: 'Input',
    componentProps: { placeholder: '请输入处理人' },
  },
  {
    field: 'handleRemark',
    label: '处理说明',
    component: 'InputTextArea',
    componentProps: { rows: 3, placeholder: '处理过程与结果' },
  },
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  {
    field: 'acceptor',
    label: '验收人',
    component: 'Input',
    componentProps: { placeholder: '请输入验收人' },
    ifShow: ({ values }) => values.status === '待验收' || values.status === '已完成',
  },
  {
    field: 'acceptResult',
    label: '验收结果',
    component: 'Select',
    componentProps: {
      options: [
        { label: '通过', value: '通过' },
        { label: '驳回', value: '驳回' },
      ],
    },
    ifShow: ({ values }) => values.status === '待验收' || values.status === '已完成',
  },
  {
    field: 'acceptRemark',
    label: '验收说明',
    component: 'InputTextArea',
    componentProps: { rows: 2, placeholder: '验收意见' },
    ifShow: ({ values }) => values.status === '待验收' || values.status === '已完成',
  },
  {
    field: 'acceptPhotos',
    label: '验收照片',
    component: 'JImageUpload',
    componentProps: {
      fileMax: 3,
      listType: 'picture-card',
      text: '上传',
      bizPath: 'insp/pdb/repair',
    },
    ifShow: ({ values }) => values.status === '待验收' || values.status === '已完成',
  },
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
];

export const scanFormSchema: FormSchema[] = [
  {
    field: 'scanCode',
    label: '设备编码',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '如 PDB-A01，或粘贴 H5 链接',
      allowClear: true,
    },
  },
];
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
