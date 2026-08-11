<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    title="扫码巡检"
    :width="520"
    okText="查询设备"
    destroyOnClose
    @ok="handleOk"
  >
    <div class="insp-modal-body">
      <div class="form-hint">
        支持输入设备编码，或粘贴 H5 扫码链接（自动解析编码）。查询后打开设备档案，可继续巡检或打印二维码。
      </div>
      <BasicForm @register="registerForm" @keypress.enter="handleOk" />
    </div>
  </BasicModal>
</template>

<script lang="ts" setup>
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { scanFormSchema } from '../insp.data';
  import { getEquipmentByCode } from '../insp.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();

  const [registerForm, { resetFields, validate }] = useForm({
    schemas: scanFormSchema,
    showActionButtonGroup: false,
    labelWidth: 96,
    compact: true,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async () => {
    await resetFields();
    setModalProps({ confirmLoading: false });
  });

  function parseCode(raw: string) {
    const text = raw.trim();
    try {
      if (/insp-h5\/equip/i.test(text) || /^https?:\/\//i.test(text)) {
        const u = new URL(text, window.location.origin);
        const fromQuery = u.searchParams.get('code');
        if (fromQuery) return fromQuery;
      }
    } catch (_e) {
      // keep text
    }
    return text;
  }

  async function handleOk() {
    try {
      const values = await validate();
      setModalProps({ confirmLoading: true });
      const code = parseCode(values.scanCode);
      const equip = await getEquipmentByCode({ equipCode: code });
      closeModal();
      emit('success', equip);
    } catch (e: any) {
      if (e?.errorFields) return;
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>

<style lang="less" scoped>
  @import './insp-modal.less';
</style>
