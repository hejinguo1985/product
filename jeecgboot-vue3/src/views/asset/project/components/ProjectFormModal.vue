<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="isUpdate ? '编辑项目' : '新增项目'"
    :width="560"
    okText="保存"
    destroyOnClose
    @ok="handleSubmit"
  >
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】项目表单弹窗对齐BasicModal----------- -->
    <div class="form-hint">项目挂在客户下，用于归类出厂设备的安装工地/项目现场。</div>
    <a-form :label-col="{ span: 5 }" :wrapper-col="{ span: 17 }" class="asset-modal-form">
      <a-form-item label="项目名称" required>
        <a-input v-model:value="form.projectName" allow-clear />
      </a-form-item>
      <a-form-item label="项目编码">
        <a-input v-model:value="form.projectCode" allow-clear />
      </a-form-item>
      <a-form-item label="所属客户" required>
        <a-select
          v-model:value="form.customerId"
          placeholder="请选择客户"
          show-search
          option-filter-prop="label"
          style="width: 100%"
          :options="customerOptions"
        />
      </a-form-item>
      <a-form-item label="项目地址">
        <a-input v-model:value="form.siteAddress" allow-clear />
      </a-form-item>
      <a-form-item label="状态">
        <a-select v-model:value="form.status" :options="statusOpts" style="width: 100%" />
      </a-form-item>
      <a-form-item label="备注">
        <a-textarea v-model:value="form.remark" :rows="2" />
      </a-form-item>
    </a-form>
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】项目表单弹窗对齐BasicModal----------- -->
  </BasicModal>
</template>

<script lang="ts" setup>
  import { reactive, ref, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { saveOrUpdateProject } from '../project.api';
  import { listCustomer } from '../../customer/customer.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const isUpdate = ref(false);
  const customerOptions = ref<{ label: string; value: string }[]>([]);
  const statusOpts = [
    { label: '进行中', value: '进行中' },
    { label: '已完工', value: '已完工' },
    { label: '暂停', value: '暂停' },
  ];
  const form = reactive<any>({
    id: undefined,
    projectName: '',
    projectCode: '',
    customerId: undefined,
    siteAddress: '',
    status: '进行中',
    remark: '',
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    isUpdate.value = !!data?.isUpdate;
    await loadCustomers();
    Object.assign(form, {
      id: data?.record?.id,
      projectName: data?.record?.projectName || '',
      projectCode: data?.record?.projectCode || '',
      customerId: data?.record?.customerId,
      siteAddress: data?.record?.siteAddress || '',
      status: data?.record?.status || '进行中',
      remark: data?.record?.remark || '',
    });
    setModalProps({ confirmLoading: false });
  });

  async function loadCustomers() {
    const res = await listCustomer({ pageNo: 1, pageSize: 500 });
    customerOptions.value = (res?.records || res?.list || []).map((c) => ({
      label: c.customerName,
      value: c.id,
    }));
  }

  async function handleSubmit() {
    if (!form.projectName?.trim()) {
      createMessage.warning('请填写项目名称');
      return;
    }
    if (!form.customerId) {
      createMessage.warning('请选择所属客户');
      return;
    }
    const customerName = customerOptions.value.find((c) => c.value === form.customerId)?.label;
    setModalProps({ confirmLoading: true });
    try {
      await saveOrUpdateProject({ ...form, customerName }, unref(isUpdate));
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
