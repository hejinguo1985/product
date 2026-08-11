<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="isUpdate ? '编辑检查项' : '新增检查项'"
    :width="560"
    okText="保存"
    destroyOnClose
    @ok="handleSubmit"
  >
    <div class="insp-modal-body">
      <div class="form-hint">检查项绑定到设备类型，巡检时按此清单逐项填写。单选类建议使用「正常,异常」。</div>
      <BasicForm @register="registerForm" />
    </div>
  </BasicModal>
</template>

<script lang="ts" setup>
  import { ref, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { checkItemFormSchema } from '../insp.data';
  import { saveOrUpdateCheckItem } from '../insp.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const isUpdate = ref(false);

  const [registerForm, { resetFields, setFieldsValue, validate }] = useForm({
    schemas: checkItemFormSchema,
    showActionButtonGroup: false,
    labelWidth: 96,
    compact: true,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    await resetFields();
    isUpdate.value = !!data?.isUpdate;
    setModalProps({ confirmLoading: false });
    if (unref(isUpdate) && data?.record) {
      await setFieldsValue({ ...data.record });
    } else {
      await setFieldsValue({
        typeId: data?.typeId,
        itemType: 'radio',
        options: '正常,异常',
        required: 1,
        sortNo: 1,
      });
    }
  });

  async function handleSubmit() {
    try {
      const values = await validate();
      if (values.itemType === 'radio' && !values.options) {
        createMessage.warning('请填写选项，如：正常,异常');
        return;
      }
      setModalProps({ confirmLoading: true });
      await saveOrUpdateCheckItem(values, unref(isUpdate));
      createMessage.success('保存成功');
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
