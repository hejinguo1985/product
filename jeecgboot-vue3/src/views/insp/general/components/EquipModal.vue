<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="getTitle"
    @ok="handleSubmit"
    :width="800"
    :okText="isUpdate ? '保存' : '保存并生码'"
    destroyOnClose
  >
    <div class="equip-form-wrap">
      <div class="form-hint">填写基础信息后可上传图片、图纸与参数，便于维修人员扫码查看。</div>
      <BasicForm @register="registerForm">
        <template #typeId="{ model, field }">
          <a-select
            v-model:value="model[field]"
            placeholder="请选择设备类型"
            :options="typeOptions"
            allow-clear
            style="width: 100%"
            @change="(v, opt) => onTypeChange(model, v, opt)"
          />
        </template>
      </BasicForm>
    </div>
  </BasicModal>
</template>
<script lang="ts" setup>
  import { ref, computed, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { equipFormSchema } from '../insp.data';
  import { saveOrUpdateEquipment, getEquipmentById, getEquipTypeAll } from '../insp.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const isUpdate = ref(false);
  const typeOptions = ref<{ label: string; value: string; typeName?: string }[]>([]);

  const [registerForm, { resetFields, setFieldsValue, validate }] = useForm({
    schemas: equipFormSchema,
    showActionButtonGroup: false,
    labelWidth: 96,
    compact: true,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    await resetFields();
    setModalProps({ confirmLoading: false });
    isUpdate.value = !!data?.isUpdate;
    const types = (await getEquipTypeAll()) || [];
    typeOptions.value = types.map((t) => ({ label: t.typeName, value: t.id, typeName: t.typeName }));
    if (unref(isUpdate)) {
      const record = await getEquipmentById({ id: data.record.id });
      await setFieldsValue({ ...record });
    } else {
      await setFieldsValue({ status: '正常' });
    }
  });

  const getTitle = computed(() => (!unref(isUpdate) ? '新增设备' : '编辑设备'));

  function onTypeChange(model, _v, opt) {
    model.typeName = opt?.typeName || opt?.label || '';
  }

  async function handleSubmit() {
    try {
      const values = await validate();
      setModalProps({ confirmLoading: true });
      const res = await saveOrUpdateEquipment(values, unref(isUpdate));
      createMessage.success(unref(isUpdate) ? '保存成功' : '设备已创建');
      closeModal();
      const record = unref(isUpdate) ? { ...values } : res || values;
      emit('success', { isUpdate: unref(isUpdate), record });
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>
<style lang="less" scoped>
  .equip-form-wrap {
    padding: 4px 4px 0;
  }
  .form-hint {
    margin-bottom: 14px;
    padding: 10px 12px;
    border-radius: 6px;
    background: #f7f8fa;
    border: 1px solid #eef0f3;
    color: rgba(0, 0, 0, 0.65);
    font-size: 13px;
    line-height: 1.6;
  }
  :deep(.ant-form-item) {
    margin-bottom: 16px;
  }
  :deep(.ant-divider-horizontal) {
    margin: 8px 0 16px;
  }
</style>
