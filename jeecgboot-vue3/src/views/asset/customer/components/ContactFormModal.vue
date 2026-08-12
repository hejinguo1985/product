<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="isUpdate ? '编辑联系人' : '新增联系人'"
    :width="560"
    okText="保存"
    destroyOnClose
    @ok="handleSubmit"
  >
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】联系人弹窗对齐BasicModal----------- -->
    <div class="form-hint">绑定系统账号后，该联系人扫码登录可按客户角色申报故障。</div>
    <a-form :label-col="{ span: 5 }" :wrapper-col="{ span: 17 }" class="asset-modal-form">
      <a-form-item label="姓名" required>
        <a-input v-model:value="form.contactName" allow-clear />
      </a-form-item>
      <a-form-item label="手机号">
        <a-input v-model:value="form.mobile" allow-clear />
      </a-form-item>
      <a-form-item label="职务">
        <a-input v-model:value="form.title" allow-clear />
      </a-form-item>
      <a-form-item label="绑定账号">
        <a-input v-model:value="form.username" placeholder="系统登录账号 username" allow-clear />
      </a-form-item>
      <a-form-item label="主联系人">
        <a-switch v-model:checked="form.isPrimary" :checked-value="1" :un-checked-value="0" />
      </a-form-item>
    </a-form>
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】联系人弹窗对齐BasicModal----------- -->
  </BasicModal>
</template>

<script lang="ts" setup>
  import { reactive, ref, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { saveOrUpdateContact } from '../customer.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const isUpdate = ref(false);
  const form = reactive<any>({
    id: undefined,
    customerId: '',
    contactName: '',
    mobile: '',
    title: '',
    username: '',
    isPrimary: 0,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    isUpdate.value = !!data?.isUpdate;
    Object.assign(form, {
      id: data?.record?.id,
      customerId: data?.customerId || data?.record?.customerId || '',
      contactName: data?.record?.contactName || '',
      mobile: data?.record?.mobile || '',
      title: data?.record?.title || '',
      username: data?.record?.username || '',
      isPrimary: data?.record?.isPrimary ?? 0,
    });
    setModalProps({ confirmLoading: false });
  });

  async function handleSubmit() {
    if (!form.contactName?.trim()) {
      createMessage.warning('请填写联系人姓名');
      return;
    }
    setModalProps({ confirmLoading: true });
    try {
      await saveOrUpdateContact({ ...form }, unref(isUpdate));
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
