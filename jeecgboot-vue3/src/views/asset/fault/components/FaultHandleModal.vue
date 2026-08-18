<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    title="处理故障工单"
    :width="640"
    okText="保存"
    destroyOnClose
    @ok="handleSubmit"
  >
    <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】处理弹窗对齐宣传闭环----------- -->
    <div class="form-hint">
      一条链：待处理 → 已受理（派单）→ 处理中（服务）→ 已完成 → 客户评价（扫码 H5）
    </div>
    <a-form :label-col="{ span: 5 }" :wrapper-col="{ span: 17 }" class="asset-modal-form">
      <a-form-item label="设备">
        <span>{{ current?.equipName }}（{{ current?.equipCode }}）</span>
      </a-form-item>
      <a-form-item label="工单号">
        <span>{{ current?.faultNo || '-' }}</span>
      </a-form-item>
      <a-form-item label="故障类型">
        <span>{{ current?.faultType || '-' }}</span>
      </a-form-item>
      <a-form-item label="联系电话">
        <span>{{ current?.contactPhone || '-' }}</span>
      </a-form-item>
      <a-form-item label="期望时间">
        <span>{{ current?.expectTime || '-' }}</span>
      </a-form-item>
      <a-form-item label="问题描述">
        <div class="desc">{{ current?.description || '-' }}</div>
      </a-form-item>
      <a-form-item label="申报人">
        <span>{{ current?.reporter || '-' }} · {{ current?.reportTime || '' }}</span>
      </a-form-item>
      <a-form-item label="受理时间" v-if="current?.acceptTime">
        <span>{{ current.acceptTime }}</span>
      </a-form-item>
      <a-form-item label="处理状态" required>
        <a-select v-model:value="form.status" :options="statusOpts" style="width: 100%" />
      </a-form-item>
      <a-form-item label="指派工程师">
        <a-input v-model:value="form.assignee" placeholder="受理派单时填写工程师姓名" allow-clear />
      </a-form-item>
      <a-form-item label="处理说明">
        <a-textarea v-model:value="form.handleRemark" :rows="3" placeholder="填写处理过程与结果" />
      </a-form-item>
      <a-form-item label="处理照片">
        <JImageUpload v-model:value="form.handlePhotos" :fileMax="9" bizPath="asset/fault" />
      </a-form-item>
      <a-form-item label="客户评价" v-if="current?.rating">
        <div class="rate-row">
          <a-rate :value="current.rating" disabled />
          <span class="rate-remark">{{ current.ratingRemark || '' }}</span>
        </div>
      </a-form-item>
    </a-form>
    <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】处理弹窗对齐宣传闭环----------- -->
  </BasicModal>
</template>

<script lang="ts" setup>
  import { reactive, ref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { JImageUpload } from '/@/components/Form';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { useUserStore } from '/@/store/modules/user';
  import { handleFault } from '../fault.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const userStore = useUserStore();
  const current = ref<any>(null);
  const statusOpts = [
    { label: '待处理', value: '待处理' },
    { label: '已受理', value: '已受理' },
    { label: '处理中', value: '处理中' },
    { label: '已完成', value: '已完成' },
  ];
  const form = reactive({
    id: undefined as string | undefined,
    status: '处理中',
    handleRemark: '',
    handlePhotos: '',
    assignee: '',
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    current.value = data?.record || null;
    const st = data?.record?.status;
    Object.assign(form, {
      id: data?.record?.id,
      status: st === '已完成' ? '处理中' : st === '待处理' ? '已受理' : st || '已受理',
      handleRemark: data?.record?.handleRemark || '',
      handlePhotos: data?.record?.handlePhotos || '',
      assignee: data?.record?.assignee || '',
    });
    setModalProps({
      confirmLoading: false,
      title: st === '已完成' ? '重新激活故障工单' : st === '待处理' ? '受理派单' : '处理故障工单',
    });
  });

  async function handleSubmit() {
    if (!form.status) {
      createMessage.warning('请选择处理状态');
      return;
    }
    const user = userStore.getUserInfo;
    setModalProps({ confirmLoading: true });
    try {
      await handleFault({
        id: form.id,
        status: form.status,
        handleRemark: form.handleRemark,
        handlePhotos: form.handlePhotos,
        assignee: form.assignee,
        handler: user?.realname || user?.username,
      });
      createMessage.success('处理已保存');
      closeModal();
      emit('success');
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>

<style lang="less" scoped>
  @import '../../styles/asset-modal.less';

  .desc {
    white-space: pre-wrap;
    color: rgba(0, 0, 0, 0.85);
    line-height: 1.6;
  }
  .rate-row {
    display: flex;
    align-items: center;
    gap: 8px;
  }
  .rate-remark {
    color: rgba(0, 0, 0, 0.65);
  }
</style>
