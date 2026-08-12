<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="modalTitle"
    :width="920"
    :footer="null"
    :showOkBtn="false"
    :showCancelBtn="false"
    destroyOnClose
  >
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】参数模板弹窗对齐BasicModal----------- -->
    <div class="form-hint">为当前型号配置动态参数字段；设备建档与扫码 H5 将按此模板展示。</div>
    <div class="panel-toolbar">
      <div class="panel-title">{{ typeName || '参数模板' }}</div>
      <a-button type="primary" preIcon="ant-design:plus-outlined" @click="openFieldEdit()">新增字段</a-button>
    </div>
    <a-table
      row-key="id"
      size="middle"
      :columns="fieldColumns"
      :data-source="fields"
      :loading="loading"
      :pagination="false"
      :locale="{ emptyText: '暂无数据' }"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'required'">
          <a-tag :color="record.required === 1 ? 'red' : 'default'">{{ record.required === 1 ? '是' : '否' }}</a-tag>
        </template>
        <template v-else-if="column.key === 'scanShow'">
          <a-tag :color="record.scanShow === 1 ? 'blue' : 'default'">{{ record.scanShow === 1 ? '是' : '否' }}</a-tag>
        </template>
        <template v-else-if="column.key === 'customerShow'">
          <a-tag :color="record.customerShow === 1 ? 'green' : 'default'">{{ record.customerShow === 1 ? '是' : '否' }}</a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a @click="openFieldEdit(record)">编辑</a>
            <a-popconfirm title="确认删除该字段？" @confirm="() => onDeleteField(record)">
              <a class="danger">删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
    <FieldFormModal @register="registerFieldForm" @success="loadFields" />
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】参数模板弹窗对齐BasicModal----------- -->
  </BasicModal>
</template>

<script lang="ts" setup>
  import { computed, ref } from 'vue';
  import { BasicModal, useModal, useModalInner } from '/@/components/Modal';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { listFields, deleteField } from '../type.api';
  import FieldFormModal from './FieldFormModal.vue';

  defineEmits(['register']);
  const { createMessage } = useMessage();
  const loading = ref(false);
  const fields = ref<any[]>([]);
  const typeId = ref('');
  const typeName = ref('');
  const modalTitle = computed(() => (typeName.value ? `参数模板 · ${typeName.value}` : '参数模板'));

  const fieldColumns = [
    { title: '编码', dataIndex: 'fieldCode', key: 'fieldCode', width: 130 },
    { title: '名称', dataIndex: 'fieldName', key: 'fieldName', width: 140 },
    { title: '类型', dataIndex: 'fieldType', key: 'fieldType', width: 90 },
    { title: '必填', key: 'required', width: 80 },
    { title: '扫码展示', key: 'scanShow', width: 90 },
    { title: '客户可见', key: 'customerShow', width: 90 },
    { title: '排序', dataIndex: 'sortNo', key: 'sortNo', width: 70 },
    { title: '操作', key: 'action', width: 130 },
  ];

  const [registerFieldForm, { openModal: openFieldForm }] = useModal();
  const [registerModal] = useModalInner(async (data) => {
    typeId.value = data?.record?.id || '';
    typeName.value = data?.record?.typeName || '';
    await loadFields();
  });

  async function loadFields() {
    if (!typeId.value) return;
    loading.value = true;
    try {
      const res = await listFields({ typeId: typeId.value });
      fields.value = Array.isArray(res) ? res : res?.records || res?.list || [];
    } finally {
      loading.value = false;
    }
  }

  function openFieldEdit(record?: any) {
    openFieldForm(true, {
      isUpdate: !!record?.id,
      typeId: typeId.value,
      record,
    });
  }

  async function onDeleteField(record) {
    await deleteField({ id: record.id });
    createMessage.success('已删除');
    await loadFields();
  }
</script>

<style lang="less" scoped>
  @import '../../styles/asset-modal.less';

  .panel-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
  }
  .panel-title {
    font-weight: 600;
    color: rgba(0, 0, 0, 0.85);
  }
  .danger {
    color: #ff4d4f;
  }
</style>
