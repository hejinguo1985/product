import { BasicColumn, FormSchema } from '/@/components/Table';

export const equipFormSchema: FormSchema[] = [
  { field: 'id', label: '主键', component: 'Input', show: false },
  {
    field: 'divider-basic',
    component: 'Divider',
    label: '基础信息',
    colProps: { span: 24 },
  },
  {
    field: 'equipName',
    label: '设备名称',
    component: 'Input',
    required: true,
    colProps: { span: 12 },
    componentProps: { placeholder: '如：一号楼灭火器A01' },
  },
  {
    field: 'equipCode',
    label: '设备编码',
    component: 'Input',
    colProps: { span: 12 },
    componentProps: { placeholder: '留空则自动生成，用于二维码' },
  },
  {
    field: 'typeId',
    label: '设备类型',
    component: 'Select',
    required: true,
    slot: 'typeId',
    colProps: { span: 12 },
  },
  {
    field: 'location',
    label: '安装位置',
    component: 'Input',
    required: true,
    colProps: { span: 12 },
    componentProps: { placeholder: '如：一号楼1F大厅东侧' },
  },
  {
    field: 'responsible',
    label: '责任人',
    component: 'Input',
    colProps: { span: 12 },
  },
  {
    field: 'status',
    label: '设备状态',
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
    field: 'divider-media',
    component: 'Divider',
    label: '图片与制度文件',
    colProps: { span: 24 },
  },
  {
    field: 'images',
    label: '设备图片',
    component: 'JImageUpload',
    helpMessage: '支持上传多张图片',
    componentProps: {
      fileMax: 20,
      multiple: true,
      listType: 'picture-card',
      text: '上传图片',
      bizPath: 'insp/equip',
    },
    colProps: { span: 24 },
  },
  {
    field: 'drawings',
    label: '制度/图纸',
    component: 'JUpload',
    helpMessage: '巡检标准、保养规程、操作说明、图纸等，扫码可查看',
    componentProps: {
      text: '上传制度文件/图纸',
      maxCount: 20,
      multiple: true,
      download: true,
      mover: true,
      bizPath: 'insp/equip',
    },
    colProps: { span: 24 },
  },
  {
    field: 'divider-params',
    component: 'Divider',
    label: '参数与备注',
    colProps: { span: 24 },
  },
  {
    field: 'paramsInfo',
    label: '参数信息',
    component: 'InputTextArea',
    componentProps: {
      rows: 4,
      placeholder: '型号、功率、电压、厂家、维保要点等，扫码后维修人员可见',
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
  { title: '设备名称', dataIndex: 'equipName', width: 180 },
  { title: '设备类型', dataIndex: 'typeName', width: 110 },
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
    label: '设备名称',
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
  { title: '设备名称', dataIndex: 'equipName', width: 160 },
  { title: '异常类型', dataIndex: 'exceptionType', width: 110 },
  { title: '问题简述', dataIndex: 'title', width: 180 },
  { title: '进度', dataIndex: 'status', width: 90 },
  { title: '上报人', dataIndex: 'reporter', width: 90 },
  { title: '处理人', dataIndex: 'handler', width: 90 },
  { title: '上报时间', dataIndex: 'reportTime', width: 170 },
  { title: '完成时间', dataIndex: 'finishTime', width: 170 },
];

export const repairSearchSchema: FormSchema[] = [
  {
    field: 'equipName',
    label: '设备名称',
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
  { title: '排序', dataIndex: 'sortNo', width: 80 },
];

export const checkItemFormSchema: FormSchema[] = [
  { field: 'id', label: 'id', component: 'Input', show: false },
  { field: 'typeId', label: '类型', component: 'Input', show: false },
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
  {
    field: 'sortNo',
    label: '排序',
    component: 'InputNumber',
    defaultValue: 1,
  },
];

export const equipTypeFormSchema: FormSchema[] = [
  { field: 'id', label: 'id', component: 'Input', show: false },
  {
    field: 'typeName',
    label: '类型名称',
    component: 'Input',
    required: true,
    componentProps: { placeholder: '如：消防设施' },
  },
  {
    field: 'sortNo',
    label: '排序',
    component: 'InputNumber',
    defaultValue: 1,
    componentProps: { min: 0, style: { width: '100%' } },
  },
  {
    field: 'remark',
    label: '备注',
    component: 'InputTextArea',
    componentProps: { rows: 2, placeholder: '可选备注说明' },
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
];

export const scanFormSchema: FormSchema[] = [
  {
    field: 'scanCode',
    label: '设备编码',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '如 EQ-FIRE-001，或粘贴 H5 链接',
      allowClear: true,
    },
  },
];
