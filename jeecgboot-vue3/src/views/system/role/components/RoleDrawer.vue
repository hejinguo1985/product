<template>
  <!-- update-begin---author:hejg ---date:2026-08-12 for：【数据权限】角色抽屉样式----------- -->
  <BasicDrawer
    v-bind="$attrs"
    @register="registerDrawer"
    :title="getTitle"
    width="520px"
    @ok="handleSubmit"
    destroyOnClose
    class="role-drawer"
  >
    <BasicForm @register="registerForm" class="role-drawer-form" />
  </BasicDrawer>
  <!-- update-end---author:hejg ---date:2026-08-12 for：【数据权限】角色抽屉样式----------- -->
</template>
<script lang="ts" setup>
  import { ref, computed, unref, useAttrs } from 'vue';
  import { BasicForm, useForm } from '/@/components/Form';
  import { BasicDrawer, useDrawerInner } from '/@/components/Drawer';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { formSchema } from '../role.data';
  import { saveOrUpdateRole, queryRoleDepart } from '../role.api';
  // 声明Emits
  const emit = defineEmits(['success', 'register']);
  const attrs = useAttrs();
  const isUpdate = ref(true);
  // 自定义部门是否已成功加载；失败时禁止带着空 departIds 保存，避免误清空
  const departLoaded = ref(true);
  const { createMessage } = useMessage();
  const [registerForm, { setProps, resetFields, setFieldsValue, validate }] = useForm({
    labelWidth: 96,
    schemas: formSchema,
    showActionButtonGroup: false,
    baseColProps: { span: 24 },
  });
  const [registerDrawer, { setDrawerProps, closeDrawer }] = useDrawerInner(async (data) => {
    resetFields();
    isUpdate.value = !!data?.isUpdate;
    departLoaded.value = true;
    setDrawerProps({ confirmLoading: false });
    if (unref(isUpdate)) {
      //update-begin---author:hejg ---date:2026-08-12 for：【数据权限】编辑回显自定义部门-----------
      let departIds = '';
      try {
        const ids = await queryRoleDepart({ roleId: data.record.id });
        if (Array.isArray(ids)) {
          departIds = ids.join(',');
        } else if (typeof ids === 'string') {
          departIds = ids;
        }
        departLoaded.value = true;
      } catch (e) {
        departLoaded.value = false;
        createMessage.warning('自定义权限部门加载失败，保存前请刷新后重试');
      }
      setFieldsValue({
        ...data.record,
        dataScope: data.record.dataScope || '1',
        departIds,
      });
      //update-end---author:hejg ---date:2026-08-12 for：【数据权限】编辑回显自定义部门-----------
    } else {
      setFieldsValue({ dataScope: '1' });
    }
    //禁用表单
    setProps({ disabled: !attrs.showFooter });
  });
  /**
   * 标题
   */
  const getTitle = computed(() => (!unref(isUpdate) ? '新增角色' : '编辑角色'));
  /**
   * 提交
   */
  async function handleSubmit() {
    try {
      const values = await validate();
      // 自定义数据权限且部门未加载成功：禁止提交，避免后端清空 sys_role_depart
      if (values.dataScope === '2' && !unref(departLoaded)) {
        createMessage.error('自定义权限部门未加载成功，请关闭后重新打开再保存');
        return;
      }
      // 部门未成功加载时不传 departIds，后端跳过关系表更新
      if (!unref(departLoaded)) {
        delete values.departIds;
      } else if (values.dataScope !== '2') {
        // 非自定义范围：显式传空串，清理历史自定义部门
        values.departIds = '';
      }
      setDrawerProps({ confirmLoading: true });
      //提交表单
      await saveOrUpdateRole(values, isUpdate.value);
      closeDrawer();
      emit('success');
    } finally {
      setDrawerProps({ confirmLoading: false });
    }
  }
</script>
<style lang="less" scoped>
  //update-begin---author:hejg ---date:2026-08-12 for：【数据权限】角色表单排版-----------
  .role-drawer-form {
    :deep(.ant-form-item) {
      margin-bottom: 18px;
    }

    :deep(.ant-form-item-extra) {
      margin-top: 4px;
      font-size: 12px;
      line-height: 1.4;
      color: rgba(0, 0, 0, 0.45);
    }

    :deep(.ant-select),
    :deep(.ant-input),
    :deep(.ant-input-textarea) {
      width: 100%;
    }
  }
  //update-end---author:hejg ---date:2026-08-12 for：【数据权限】角色表单排版-----------
</style>
