<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="getTitle"
    @ok="handleSubmit"
    :width="860"
    :okText="isUpdate ? '保存' : '保存并生码'"
    destroyOnClose
  >
    <div class="pdb-form-wrap">
      <div class="form-hint">
        一箱一码：完善配电箱档案后生成二维码标签贴于箱体，巡检人员扫码按项检查；异常自动进入维修跟进。
      </div>
      <BasicForm @register="registerForm" />
    </div>
  </BasicModal>
</template>
<script lang="ts" setup>
  import { ref, computed, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { pdbEquipFormSchema } from '../pdb.data';
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
  import { saveOrUpdateEquipment, getEquipmentById } from '../pdb.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const isUpdate = ref(false);

  const [registerForm, { resetFields, setFieldsValue, validate }] = useForm({
    schemas: pdbEquipFormSchema,
    showActionButtonGroup: false,
    labelWidth: 100,
    compact: true,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    await resetFields();
    setModalProps({ confirmLoading: false });
    isUpdate.value = !!data?.isUpdate;
    if (unref(isUpdate)) {
      const record = await getEquipmentById({ id: data.record.id });
      await setFieldsValue({ ...record });
    } else {
      await setFieldsValue({
        status: '正常',
        inspCycleDays: 30,
        siteType: '建筑工地',
      });
    }
  });

  const getTitle = computed(() => (!unref(isUpdate) ? '新增配电箱' : '编辑配电箱'));

  async function handleSubmit() {
    try {
      const values = await validate();
      setModalProps({ confirmLoading: true });
      const res = await saveOrUpdateEquipment(values, unref(isUpdate));
      createMessage.success(unref(isUpdate) ? '保存成功' : '配电箱已建档');
      closeModal();
      const record = unref(isUpdate) ? { ...values } : res || values;
      emit('success', { isUpdate: unref(isUpdate), record });
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
</script>
<style lang="less" scoped>
  .pdb-form-wrap {
    padding: 4px 4px 0;
  }
  .form-hint {
    margin-bottom: 14px;
    padding: 10px 12px;
    border-radius: 6px;
    background: #f0fdfa;
    border: 1px solid #ccfbf1;
    color: rgba(15, 118, 110, 0.9);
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
