<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="formTitle"
    :width="560"
    :okText="isEdit ? '保存修改' : '保存类型'"
    destroyOnClose
    @ok="handleSubmit"
  >
    <div class="insp-modal-body">
      <div class="form-hint">设备类型用于分类台账，并绑定检查项配置。保存后可在下方列表继续编辑或删除。</div>
      <BasicForm @register="registerForm" />

      <div class="section-card type-panel" v-if="types.length">
        <div class="section-title">已有类型 <em>{{ types.length }}</em></div>
        <div class="type-rows">
          <div v-for="t in types" :key="t.id" class="type-row" :class="{ active: editingId === t.id }">
            <div class="type-info">
              <span class="name">{{ t.typeName }}</span>
              <span class="meta">排序 {{ t.sortNo ?? 0 }}</span>
            </div>
            <a-space :size="12">
              <a class="act" @click="fillForm(t)">编辑</a>
              <a-popconfirm title="确认删除该类型？" @confirm="() => handleDelete(t)">
                <a class="act danger">删除</a>
              </a-popconfirm>
            </a-space>
          </div>
        </div>
      </div>
    </div>
  </BasicModal>
</template>

<script lang="ts" setup>
  import { computed, ref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { equipTypeFormSchema } from '../insp.data';
  import { getEquipTypeAll, saveOrUpdateEquipType, deleteEquipType } from '../insp.api';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const types = ref<any[]>([]);
  const editingId = ref<string>();

  const isEdit = computed(() => !!editingId.value);
  const formTitle = computed(() => (isEdit.value ? '编辑设备类型' : '管理设备类型'));

  const [registerForm, { resetFields, setFieldsValue, validate }] = useForm({
    schemas: equipTypeFormSchema,
    showActionButtonGroup: false,
    labelWidth: 96,
    compact: true,
  });

  const [registerModal, { setModalProps }] = useModalInner(async (data) => {
    await reloadTypes();
    await resetFields();
    editingId.value = undefined;
    if (data?.record) {
      await fillForm(data.record);
    } else {
      await setFieldsValue({ sortNo: 1, remark: '' });
    }
    setModalProps({ confirmLoading: false });
  });

  async function fillForm(t: any) {
    editingId.value = t.id;
    await setFieldsValue({
      id: t.id,
      typeName: t.typeName,
      sortNo: t.sortNo ?? 1,
      remark: t.remark || '',
    });
  }

  async function reloadTypes() {
    types.value = (await getEquipTypeAll()) || [];
  }

  async function handleSubmit() {
    try {
      const values = await validate();
      setModalProps({ confirmLoading: true });
      await saveOrUpdateEquipType({ ...values }, !!values.id);
      createMessage.success('保存成功');
      editingId.value = undefined;
      await resetFields();
      await setFieldsValue({ sortNo: 1, remark: '' });
      await reloadTypes();
      emit('success');
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }

  async function handleDelete(t: any) {
    await deleteEquipType({ id: t.id });
    createMessage.success('删除成功');
    if (editingId.value === t.id) {
      editingId.value = undefined;
      await resetFields();
      await setFieldsValue({ sortNo: 1, remark: '' });
    }
    await reloadTypes();
    emit('success');
  }
</script>

<style lang="less" scoped>
  @import './insp-modal.less';

  .type-panel {
    margin-top: 4px;
  }

  .type-rows {
    border: 1px solid #f0f0f0;
    border-radius: 6px;
    overflow: hidden;
  }

  .type-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 12px;
    border-bottom: 1px solid #f0f0f0;
    background: #fff;
    transition: background 0.15s;

    &:last-child {
      border-bottom: none;
    }

    &:hover,
    &.active {
      background: #fafafa;
    }

    &.active .name {
      color: var(--j-global-primary-color, #1890ff);
      font-weight: 600;
    }
  }

  .type-info {
    display: flex;
    flex-direction: column;
    gap: 2px;
    min-width: 0;
  }

  .name {
    font-size: 13px;
    color: rgba(0, 0, 0, 0.88);
  }

  .meta {
    font-size: 12px;
    color: rgba(0, 0, 0, 0.45);
  }

  .act {
    font-size: 13px;
    color: var(--j-global-primary-color, #1890ff);

    &.danger {
      color: #ff4d4f;
    }
  }
</style>
