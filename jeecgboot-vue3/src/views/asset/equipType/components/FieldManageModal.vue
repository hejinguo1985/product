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
    <!-- update-begin---author:hejg ---date:2026-08-13 for：【一物一码】参数模板型号名称展示强化----------- -->
    <div class="panel-toolbar">
      <div class="type-meta">
        <span class="type-meta__label">当前型号</span>
        <div class="type-meta__main">
          <span class="type-meta__name">{{ typeName || '未命名型号' }}</span>
          <span v-if="typeCode" class="type-meta__code">{{ typeCode }}</span>
        </div>
      </div>
      <a-button type="primary" preIcon="ant-design:plus-outlined" v-auth="'asset:equipType:field'" @click="openFieldEdit()">新增字段</a-button>
    </div>
    <!-- update-end---author:hejg ---date:2026-08-13 for：【一物一码】参数模板型号名称展示强化----------- -->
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
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】参数模板按钮权限----------- -->
            <a v-auth="'asset:equipType:field'" @click="openFieldEdit(record)">编辑</a>
            <a-popconfirm title="确认删除该字段？" @confirm="() => onDeleteField(record)">
              <a v-auth="'asset:equipType:field'" class="danger">删除</a>
            </a-popconfirm>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】参数模板按钮权限----------- -->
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
  const typeCode = ref('');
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
    typeCode.value = data?.record?.typeCode || '';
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
    gap: 16px;
    margin-bottom: 14px;
    padding: 12px 14px;
    border-radius: 8px;
    background: linear-gradient(90deg, rgba(22, 119, 255, 0.06) 0%, rgba(22, 119, 255, 0.02) 100%);
    border: 1px solid rgba(22, 119, 255, 0.12);
  }

  .type-meta {
    min-width: 0;
    flex: 1;
  }

  .type-meta__label {
    display: block;
    margin-bottom: 4px;
    font-size: 12px;
    line-height: 1.2;
    color: rgba(0, 0, 0, 0.45);
  }

  .type-meta__main {
    display: flex;
    align-items: baseline;
    flex-wrap: wrap;
    gap: 8px 12px;
  }

  .type-meta__name {
    font-size: 18px;
    font-weight: 650;
    line-height: 1.3;
    color: rgba(0, 0, 0, 0.88);
    word-break: break-all;
  }

  .type-meta__code {
    display: inline-flex;
    align-items: center;
    padding: 1px 8px;
    border-radius: 4px;
    font-size: 12px;
    line-height: 20px;
    font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
    color: #1677ff;
    background: rgba(22, 119, 255, 0.08);
    border: 1px solid rgba(22, 119, 255, 0.16);
  }

  .danger {
    color: #ff4d4f;
  }
</style>
