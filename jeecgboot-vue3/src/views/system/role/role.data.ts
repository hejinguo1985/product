import { FormSchema } from '/@/components/Table';
import { isRoleExist } from './role.api';
export const columns = [
  {
    title: '角色名称',
    dataIndex: 'roleName',
    width: 100,
  },
  {
    title: '角色编码',
    dataIndex: 'roleCode',
    width: 100,
  },
  //update-begin---author:hejg ---date:2026-08-12 for：【数据权限】列表展示数据范围-----------
  {
    title: '数据范围',
    dataIndex: 'dataScope',
    width: 140,
    customRender: ({ text }) => {
      const map = {
        '1': '全部数据',
        '2': '自定义数据',
        '3': '本部门数据',
        '4': '本部门及以下',
        '5': '仅本人数据',
      };
      return map[text] || '全部数据';
    },
  },
  //update-end---author:hejg ---date:2026-08-12 for：【数据权限】列表展示数据范围-----------
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 100,
  },
];
/**
 * 角色用户Columns
 */
export const userColumns = [
  {
    title: '用户账号',
    dataIndex: 'username',
  },
  {
    title: '用户姓名',
    dataIndex: 'realname',
  },
  {
    title: '状态',
    dataIndex: 'status_dictText',
    width: 80,
  },
];
export const searchFormSchema: FormSchema[] = [
  {
    field: 'roleName',
    label: '角色名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'roleCode',
    label: '角色编码',
    component: 'Input',
    colProps: { span: 6 },
  },
];
/**
 * 角色用户搜索form
 */
export const searchUserFormSchema: FormSchema[] = [
  {
    field: 'username',
    label: '用户账号',
    component: 'JInput',
    colProps: { span: 8 },
    labelWidth: 74,
  },
  {
    field: 'realname',
    label: '用户名称',
    component: 'JInput',
    colProps: { span: 8 },
    labelWidth: 74,
  },
];

export const formSchema: FormSchema[] = [
  {
    field: 'id',
    label: '',
    component: 'Input',
    show: false,
  },
  {
    field: 'roleName',
    label: '角色名称',
    required: true,
    component: 'Input',
  },
  {
    field: 'roleCode',
    label: '角色编码',
    required: true,
    component: 'Input',
    dynamicDisabled: ({ values }) => {
      return !!values.id;
    },
    dynamicRules: ({ values, model }) => {
      console.log('values:', values);
      return [
        {
          required: true,
          validator: (_, value) => {
            if (!value) {
              return Promise.reject('请输入角色编码');
            }
            if (values) {
              return new Promise((resolve, reject) => {
                isRoleExist({ id: model.id, roleCode: value })
                  .then((res) => {
                    res.success ? resolve() : reject(res.message || '校验失败');
                  })
                  .catch((err) => {
                    reject(err.message || '验证失败');
                  });
              });
            }
            return Promise.resolve();
          },
        },
      ];
    },
  },
  {
    label: '备注',
    field: 'description',
    component: 'InputTextArea',
  },
  //update-begin---author:hejg ---date:2026-08-12 for：【数据权限】角色数据范围配置-----------
  {
    label: '数据范围',
    field: 'dataScope',
    component: 'Select',
    defaultValue: '1',
    itemProps: { extra: '按角色统一控制列表数据可见范围' },
    componentProps: {
      placeholder: '请选择数据范围',
      options: [
        { label: '全部数据权限', value: '1' },
        { label: '自定义数据权限', value: '2' },
        { label: '本部门数据权限', value: '3' },
        { label: '本部门及以下数据权限', value: '4' },
        { label: '仅本人数据权限', value: '5' },
      ],
      getPopupContainer: () => document.body,
    },
  },
  {
    label: '权限部门',
    field: 'departIds',
    component: 'JSelectDept',
    itemProps: { extra: '所选部门及其下级数据可见' },
    componentProps: {
      checkStrictly: true,
      multiple: true,
      placeholder: '请选择部门',
      showButton: true,
    },
    ifShow: ({ values }) => values.dataScope === '2',
    dynamicRules: ({ values }) => {
      return values.dataScope === '2'
        ? [{ required: true, message: '请选择自定义数据权限部门' }]
        : [];
    },
  },
  //update-end---author:hejg ---date:2026-08-12 for：【数据权限】角色数据范围配置-----------
];

export const formDescSchema = [
  {
    field: 'roleName',
    label: '角色名称',
  },
  {
    field: 'roleCode',
    label: '角色编码',
  },
  {
    label: '备注',
    field: 'description',
  },
];

export const roleIndexFormSchema: FormSchema[] = [
  {
    field: 'id',
    label: '',
    component: 'Input',
    show: false,
  },
  {
    label: '角色编码',
    field: 'roleCode',
    component: 'Input',
    dynamicDisabled: true,
  },
  {
    label: '首页路由',
    field: 'url',
    component: 'Input',
    required: true,
    helpMessage: '首页路由的访问地址',
  },
  {
    label: '组件地址',
    field: 'component',
    component: 'Input',
    helpMessage: '首页路由的组件地址',
    componentProps: {
      placeholder: '请输入前端组件',
    },
    required: true,
  },
  {
    field: 'route',
    label: '是否路由菜单',
    helpMessage: '非路由菜单设置成首页，需开启',
    component: 'Switch',
    defaultValue: true
  },
  {
    label: '优先级',
    field: 'priority',
    component: 'InputNumber',
  },
  {
    label: '是否开启',
    field: 'status',
    component: 'JSwitch',
    componentProps: {
      options: ['1', '0'],
    },
  },
];
