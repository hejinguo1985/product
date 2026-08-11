<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    title="更新维修进度"
    :width="560"
    okText="保存进度"
    destroyOnClose
    @ok="handleSubmit"
  >
    <div class="insp-modal-body">
      <div class="form-hint" v-if="equipName">
        设备：{{ equipName }}
        <template v-if="exceptionType"> · 异常：{{ exceptionType }}</template>
      </div>
      <BasicForm @register="registerForm" />
    </div>
  </BasicModal>
</template>

<script lang="ts" setup>
  import { ref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { repairProgressFormSchema } from '../insp.data';
  import { updateRepairProgress } from '../insp.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const equipName = ref('');
  const exceptionType = ref('');
  const repairId = ref('');

  const [registerForm, { resetFields, setFieldsValue, validate }] = useForm({
    schemas: repairProgressFormSchema,
    showActionButtonGroup: false,
    labelWidth: 96,
    compact: true,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    const record = data?.record || {};
    equipName.value = record.equipName || '';
    exceptionType.value = record.exceptionType || '';
    repairId.value = record.id || '';
    await resetFields();
    await setFieldsValue({
      status: record.status || '待处理',
      handler: record.handler || '',
      handleRemark: record.handleRemark || '',
    });
    setModalProps({ confirmLoading: false });
  });

  async function handleSubmit() {
    if (!repairId.value) {
      createMessage.warning('工单无效');
      return;
    }
    try {
      const values = await validate();
      setModalProps({ confirmLoading: true });
      await updateRepairProgress({ id: repairId.value, ...values });
      createMessage.success('进度已更新');
      closeModal();
      emit('success');
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>

<style lang="less" scoped>
  @import './insp-modal.less';
</style>
