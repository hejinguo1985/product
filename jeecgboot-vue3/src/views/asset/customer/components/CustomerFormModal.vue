<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="isUpdate ? '编辑客户' : '新增客户'"
    :width="560"
    okText="保存"
    destroyOnClose
    @ok="handleSubmit"
  >
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户表单弹窗对齐BasicModal----------- -->
    <div class="form-hint">维护出厂设备所属客户；联系人可在客户列表中单独管理，并绑定系统登录账号。</div>
    <a-form :label-col="{ span: 5 }" :wrapper-col="{ span: 17 }" class="asset-modal-form">
      <a-form-item label="客户名称" required>
        <a-input v-model:value="form.customerName" placeholder="请输入客户名称" allow-clear />
      </a-form-item>
      <a-form-item label="客户编码">
        <a-input v-model:value="form.customerCode" placeholder="不填自动生成，如 C20260813001" allow-clear />
      </a-form-item>
      <a-form-item label="主联系电话">
        <a-input v-model:value="form.contactPhone" allow-clear />
      </a-form-item>
      <a-form-item label="地址">
        <a-input v-model:value="form.address" allow-clear />
      </a-form-item>
      <a-form-item label="状态">
        <a-select v-model:value="form.status" :options="statusOpts" style="width: 100%" />
      </a-form-item>
      <a-form-item label="备注">
        <a-textarea v-model:value="form.remark" :rows="2" />
      </a-form-item>
    </a-form>
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户表单弹窗对齐BasicModal----------- -->
  </BasicModal>
</template>

<script lang="ts" setup>
  import { reactive, ref, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { saveOrUpdateCustomer } from '../customer.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const isUpdate = ref(false);
  const statusOpts = [
    { label: '启用', value: '启用' },
    { label: '停用', value: '停用' },
  ];
  const form = reactive<any>({
    id: undefined,
    customerName: '',
    customerCode: '',
    contactPhone: '',
    address: '',
    status: '启用',
    remark: '',
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    isUpdate.value = !!data?.isUpdate;
    Object.assign(form, {
      id: data?.record?.id,
      customerName: data?.record?.customerName || '',
      customerCode: data?.record?.customerCode || '',
      contactPhone: data?.record?.contactPhone || '',
      address: data?.record?.address || '',
      status: data?.record?.status || '启用',
      remark: data?.record?.remark || '',
    });
    setModalProps({ confirmLoading: false });
  });

  async function handleSubmit() {
    if (!form.customerName?.trim()) {
      createMessage.warning('请填写客户名称');
      return;
    }
    setModalProps({ confirmLoading: true });
    try {
      await saveOrUpdateCustomer({ ...form }, unref(isUpdate));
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
