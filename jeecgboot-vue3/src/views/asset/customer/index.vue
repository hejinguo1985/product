<template>
  <div class="asset-page">
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户管理----------- -->
    <div class="search-bar">
      <a-input v-model:value="query.customerName" placeholder="客户名称" allow-clear style="width: 180px" @pressEnter="reload" />
      <a-input v-model:value="query.customerCode" placeholder="客户编码" allow-clear style="width: 160px" @pressEnter="reload" />
      <a-select v-model:value="query.status" placeholder="状态" allow-clear style="width: 120px" :options="statusOpts" />
      <a-button type="primary" @click="reload">查询</a-button>
      <a-button @click="resetQuery">重置</a-button>
    </div>
    <div class="toolbar">
      <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户按钮权限----------- -->
      <a-button type="primary" preIcon="ant-design:plus-outlined" v-auth="'asset:customer:add'" @click="handleAdd">新增客户</a-button>
      <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户按钮权限----------- -->
    </div>
    <a-table
      row-key="id"
      :columns="columns"
      :data-source="list"
      :loading="loading"
      :pagination="pagination"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'status'">
          <a-tag :color="record.status === '启用' ? 'green' : 'default'">{{ record.status || '启用' }}</a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户按钮权限----------- -->
            <a v-auth="'asset:customer:contact'" @click="handleContacts(record)">联系人</a>
            <a v-auth="'asset:customer:edit'" @click="handleEdit(record)">编辑</a>
            <a-popconfirm title="确认删除？" @confirm="() => onDelete(record)">
              <a v-auth="'asset:customer:delete'" class="danger">删除</a>
            </a-popconfirm>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户按钮权限----------- -->
          </a-space>
        </template>
      </template>
    </a-table>

    <CustomerFormModal @register="registerCustomerModal" @success="reload" />
    <ContactManageModal @register="registerContactModal" />
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户管理----------- -->
  </div>
</template>

<script lang="ts" setup>
  import { reactive, ref, onMounted } from 'vue';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { useModal } from '/@/components/Modal';
  import { listCustomer, deleteCustomer } from './customer.api';
  import CustomerFormModal from './components/CustomerFormModal.vue';
  import ContactManageModal from './components/ContactManageModal.vue';

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户管理-----------
  const { createMessage } = useMessage();
  const statusOpts = [
    { label: '启用', value: '启用' },
    { label: '停用', value: '停用' },
  ];
  const columns = [
    { title: '客户编码', dataIndex: 'customerCode', key: 'customerCode', width: 140 },
    { title: '客户名称', dataIndex: 'customerName', key: 'customerName' },
    { title: '主联系电话', dataIndex: 'contactPhone', key: 'contactPhone', width: 140 },
    { title: '地址', dataIndex: 'address', key: 'address', ellipsis: true },
    { title: '状态', dataIndex: 'status', key: 'status', width: 90 },
    { title: '操作', key: 'action', width: 200 },
  ];

  const query = reactive({ customerName: '', customerCode: '', status: undefined as string | undefined });
  const list = ref<any[]>([]);
  const loading = ref(false);
  const pageNo = ref(1);
  const pageSize = ref(10);
  const pagination = ref({ current: 1, pageSize: 10, total: 0, showSizeChanger: true });

  const [registerCustomerModal, { openModal: openCustomerModal }] = useModal();
  const [registerContactModal, { openModal: openContactModal }] = useModal();

  async function reload() {
    loading.value = true;
    try {
      const res = await listCustomer({
        pageNo: pageNo.value,
        pageSize: pageSize.value,
        customerName: query.customerName || undefined,
        customerCode: query.customerCode || undefined,
        status: query.status,
      });
      list.value = res?.records || res?.list || [];
      pagination.value = {
        ...pagination.value,
        current: pageNo.value,
        pageSize: pageSize.value,
        total: res?.total || 0,
      };
    } finally {
      loading.value = false;
    }
  }

  function resetQuery() {
    query.customerName = '';
    query.customerCode = '';
    query.status = undefined;
    pageNo.value = 1;
    reload();
  }

  function onTableChange(pag) {
    pageNo.value = pag.current;
    pageSize.value = pag.pageSize;
    reload();
  }

  function handleAdd() {
    openCustomerModal(true, { isUpdate: false });
  }

  function handleEdit(record) {
    openCustomerModal(true, { isUpdate: true, record });
  }

  function handleContacts(record) {
    openContactModal(true, { record });
  }

  async function onDelete(record) {
    await deleteCustomer({ id: record.id });
    createMessage.success('已删除');
    reload();
  }

  onMounted(reload);
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户管理-----------
</script>

<style lang="less" scoped>
  .asset-page {
    padding: 12px 16px;
    background: #fff;
    min-height: 100%;
  }
  .search-bar {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 12px;
  }
  .toolbar {
    margin-bottom: 12px;
  }
  .danger {
    color: #ff4d4f;
  }
</style>
