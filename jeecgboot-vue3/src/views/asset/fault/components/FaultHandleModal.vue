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
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】故障处理弹窗对齐BasicModal----------- -->
    <div class="form-hint">更新工单状态后将通知申报人；全部工单完成后设备状态可自动恢复正常。</div>
    <a-form :label-col="{ span: 5 }" :wrapper-col="{ span: 17 }" class="asset-modal-form">
      <a-form-item label="设备">
        <span>{{ current?.equipName }}（{{ current?.equipCode }}）</span>
      </a-form-item>
      <a-form-item label="故障类型">
        <span>{{ current?.faultType || '-' }}</span>
      </a-form-item>
      <a-form-item label="问题描述">
        <div class="desc">{{ current?.description || '-' }}</div>
      </a-form-item>
      <a-form-item label="申报人">
        <span>{{ current?.reporter || '-' }} · {{ current?.reportTime || '' }}</span>
      </a-form-item>
      <a-form-item label="处理状态" required>
        <a-select v-model:value="form.status" :options="statusOpts" style="width: 100%" />
      </a-form-item>
      <a-form-item label="处理说明">
        <a-textarea v-model:value="form.handleRemark" :rows="3" placeholder="填写处理过程与结果" />
      </a-form-item>
      <a-form-item label="处理照片">
        <JImageUpload v-model:value="form.handlePhotos" :fileMax="9" bizPath="asset/fault" />
      </a-form-item>
    </a-form>
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】故障处理弹窗对齐BasicModal----------- -->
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
    { label: '处理中', value: '处理中' },
    { label: '已完成', value: '已完成' },
  ];
  const form = reactive({
    id: undefined as string | undefined,
    status: '处理中',
    handleRemark: '',
    handlePhotos: '',
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    current.value = data?.record || null;
    const st = data?.record?.status;
    Object.assign(form, {
      id: data?.record?.id,
      // 已完成重新激活时默认改为「处理中」
      status: st === '已完成' ? '处理中' : st === '待处理' ? '处理中' : st || '处理中',
      handleRemark: data?.record?.handleRemark || '',
      handlePhotos: data?.record?.handlePhotos || '',
    });
    setModalProps({
      confirmLoading: false,
      title: st === '已完成' ? '重新激活故障工单' : '处理故障工单',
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
</style>
