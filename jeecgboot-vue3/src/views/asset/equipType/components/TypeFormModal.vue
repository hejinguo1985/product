<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="isUpdate ? '编辑型号' : '新增型号'"
    :width="560"
    okText="保存"
    destroyOnClose
    @ok="handleSubmit"
  >
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】型号表单弹窗对齐BasicModal----------- -->
    <div class="form-hint">产品型号用于设备建档时的参数模板绑定，保存后可在「参数模板」中配置扫码展示字段。</div>
    <a-form :label-col="{ span: 5 }" :wrapper-col="{ span: 17 }" class="asset-modal-form">
      <a-form-item label="型号名称" required>
        <a-input v-model:value="form.typeName" placeholder="请输入型号名称" allow-clear />
      </a-form-item>
      <a-form-item label="型号编码">
        <a-input v-model:value="form.typeCode" placeholder="可选，留空自动生成" allow-clear />
      </a-form-item>
      <a-form-item label="排序">
        <a-input-number v-model:value="form.sortNo" :min="0" style="width: 100%" />
      </a-form-item>
      <a-form-item label="备注">
        <a-textarea v-model:value="form.remark" :rows="2" placeholder="选填" />
      </a-form-item>
    </a-form>
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】型号表单弹窗对齐BasicModal----------- -->
  </BasicModal>
</template>

<script lang="ts" setup>
  import { reactive, ref, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { saveOrUpdateEquipType } from '../type.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const isUpdate = ref(false);
  const form = reactive<any>({
    id: undefined,
    typeName: '',
    typeCode: '',
    sortNo: 0,
    remark: '',
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    isUpdate.value = !!data?.isUpdate;
    Object.assign(form, {
      id: data?.record?.id,
      typeName: data?.record?.typeName || '',
      typeCode: data?.record?.typeCode || '',
      sortNo: data?.record?.sortNo ?? 0,
      remark: data?.record?.remark || '',
    });
    setModalProps({ confirmLoading: false });
  });

  async function handleSubmit() {
    if (!form.typeName?.trim()) {
      createMessage.warning('请填写型号名称');
      return;
    }
    setModalProps({ confirmLoading: true });
    try {
      await saveOrUpdateEquipType({ ...form }, unref(isUpdate));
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
