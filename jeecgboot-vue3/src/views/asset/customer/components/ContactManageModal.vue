<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="modalTitle"
    :width="820"
    :footer="null"
    :showOkBtn="false"
    :showCancelBtn="false"
    destroyOnClose
  >
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】联系人管理弹窗对齐BasicModal----------- -->
    <div class="form-hint">管理该客户下的联系人，可绑定系统账号用于扫码故障申报。</div>
    <div class="panel-toolbar">
      <div class="panel-title">{{ customerName || '联系人' }}</div>
      <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】联系人按钮权限----------- -->
      <a-button type="primary" preIcon="ant-design:plus-outlined" v-auth="'asset:customer:contact'" @click="openContactEdit()">新增联系人</a-button>
      <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】联系人按钮权限----------- -->
    </div>
    <a-table
      row-key="id"
      size="middle"
      :columns="contactColumns"
      :data-source="contacts"
      :loading="loading"
      :pagination="false"
      :locale="{ emptyText: '暂无数据' }"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'isPrimary'">
          <a-tag v-if="record.isPrimary === 1" color="blue">主联系人</a-tag>
          <span v-else>-</span>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】联系人按钮权限----------- -->
            <a v-auth="'asset:customer:contact'" @click="openContactEdit(record)">编辑</a>
            <a-popconfirm title="确认删除？" @confirm="() => onDeleteContact(record)">
              <a v-auth="'asset:customer:contact'" class="danger">删除</a>
            </a-popconfirm>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】联系人按钮权限----------- -->
          </a-space>
        </template>
      </template>
    </a-table>
    <ContactFormModal @register="registerContactForm" @success="loadContacts" />
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】联系人管理弹窗对齐BasicModal----------- -->
  </BasicModal>
</template>

<script lang="ts" setup>
  import { computed, ref } from 'vue';
  import { BasicModal, useModal, useModalInner } from '/@/components/Modal';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { listContacts, deleteContact } from '../customer.api';
  import ContactFormModal from './ContactFormModal.vue';

  defineEmits(['register']);
  const { createMessage } = useMessage();
  const loading = ref(false);
  const contacts = ref<any[]>([]);
  const customerId = ref('');
  const customerName = ref('');
  const modalTitle = computed(() => (customerName.value ? `联系人 · ${customerName.value}` : '联系人管理'));

  const contactColumns = [
    { title: '姓名', dataIndex: 'contactName', key: 'contactName' },
    { title: '手机号', dataIndex: 'mobile', key: 'mobile', width: 130 },
    { title: '职务', dataIndex: 'title', key: 'title', width: 100 },
    { title: '绑定账号', dataIndex: 'username', key: 'username', width: 140 },
    { title: '主联系人', key: 'isPrimary', width: 100 },
    { title: '操作', key: 'action', width: 130 },
  ];

  const [registerContactForm, { openModal: openContactForm }] = useModal();
  const [registerModal] = useModalInner(async (data) => {
    customerId.value = data?.record?.id || '';
    customerName.value = data?.record?.customerName || '';
    await loadContacts();
  });

  async function loadContacts() {
    if (!customerId.value) return;
    loading.value = true;
    try {
      const res = await listContacts({ customerId: customerId.value });
      contacts.value = Array.isArray(res) ? res : res?.records || res?.list || [];
    } finally {
      loading.value = false;
    }
  }

  function openContactEdit(record?: any) {
    openContactForm(true, {
      isUpdate: !!record?.id,
      customerId: customerId.value,
      record,
    });
  }

  async function onDeleteContact(record) {
    await deleteContact({ id: record.id });
    createMessage.success('已删除');
    await loadContacts();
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
