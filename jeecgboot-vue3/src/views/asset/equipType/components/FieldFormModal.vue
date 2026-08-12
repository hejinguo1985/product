<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="isUpdate ? '编辑字段' : '新增字段'"
    :width="560"
    okText="保存"
    destroyOnClose
    @ok="handleSubmit"
  >
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】参数字段弹窗对齐BasicModal----------- -->
    <div class="form-hint">字段编码保存后不可修改；「扫码展示 / 客户可见」控制 H5 档案显示范围。</div>
    <a-form :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }" class="asset-modal-form">
      <a-form-item label="字段编码" required>
        <a-input v-model:value="form.fieldCode" placeholder="如 rated_power" :disabled="isUpdate" allow-clear />
      </a-form-item>
      <a-form-item label="字段名称" required>
        <a-input v-model:value="form.fieldName" placeholder="请输入名称" allow-clear />
      </a-form-item>
      <a-form-item label="字段类型">
        <a-select v-model:value="form.fieldType" :options="fieldTypeOpts" style="width: 100%" />
      </a-form-item>
      <a-form-item v-if="form.fieldType === 'select'" label="选项">
        <a-input v-model:value="form.options" placeholder="逗号分隔，如 A,B,C" allow-clear />
      </a-form-item>
      <a-form-item label="必填">
        <a-switch v-model:checked="form.required" :checked-value="1" :un-checked-value="0" />
      </a-form-item>
      <a-form-item label="扫码展示">
        <a-switch v-model:checked="form.scanShow" :checked-value="1" :un-checked-value="0" />
      </a-form-item>
      <a-form-item label="客户可见">
        <a-switch v-model:checked="form.customerShow" :checked-value="1" :un-checked-value="0" />
      </a-form-item>
      <a-form-item label="排序">
        <a-input-number v-model:value="form.sortNo" :min="0" style="width: 100%" />
      </a-form-item>
    </a-form>
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】参数字段弹窗对齐BasicModal----------- -->
  </BasicModal>
</template>

<script lang="ts" setup>
  import { reactive, ref, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { saveOrUpdateField } from '../type.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const isUpdate = ref(false);
  const fieldTypeOpts = [
    { label: '文本', value: 'text' },
    { label: '数字', value: 'number' },
    { label: '日期', value: 'date' },
    { label: '下拉', value: 'select' },
    { label: '多行文本', value: 'textarea' },
  ];
  const form = reactive<any>({
    id: undefined,
    typeId: '',
    fieldCode: '',
    fieldName: '',
    fieldType: 'text',
    options: '',
    required: 0,
    scanShow: 1,
    customerShow: 1,
    sortNo: 0,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    isUpdate.value = !!data?.isUpdate;
    Object.assign(form, {
      id: data?.record?.id,
      typeId: data?.typeId || data?.record?.typeId || '',
      fieldCode: data?.record?.fieldCode || '',
      fieldName: data?.record?.fieldName || '',
      fieldType: data?.record?.fieldType || 'text',
      options: data?.record?.options || '',
      required: data?.record?.required ?? 0,
      scanShow: data?.record?.scanShow ?? 1,
      customerShow: data?.record?.customerShow ?? 1,
      sortNo: data?.record?.sortNo ?? 0,
    });
    setModalProps({ confirmLoading: false });
  });

  async function handleSubmit() {
    if (!form.fieldCode?.trim() || !form.fieldName?.trim()) {
      createMessage.warning('请填写字段编码与名称');
      return;
    }
    setModalProps({ confirmLoading: true });
    try {
      await saveOrUpdateField({ ...form }, unref(isUpdate));
      createMessage.success('保存成功');
      closeModal();
      emit('success');
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>

<style lang="less" scoped>
  @import '../../styles/asset-modal.less';
</style>
