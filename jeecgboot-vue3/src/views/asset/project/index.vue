<template>
  <div class="asset-page">
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】项目管理----------- -->
    <div class="search-bar">
      <a-input v-model:value="query.projectName" placeholder="项目名称" allow-clear style="width: 180px" @pressEnter="reload" />
      <a-select
        v-model:value="query.customerId"
        placeholder="所属客户"
        allow-clear
        show-search
        option-filter-prop="label"
        style="width: 200px"
        :options="customerOptions"
      />
      <a-select v-model:value="query.status" placeholder="状态" allow-clear style="width: 120px" :options="statusOpts" />
      <a-button type="primary" @click="reload">查询</a-button>
      <a-button @click="resetQuery">重置</a-button>
    </div>
    <div class="toolbar">
      <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】项目按钮权限----------- -->
      <a-button type="primary" preIcon="ant-design:plus-outlined" v-auth="'asset:project:add'" @click="handleAdd">新增项目</a-button>
      <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】项目按钮权限----------- -->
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
          <a-tag>{{ record.status || '进行中' }}</a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】项目按钮权限----------- -->
            <a v-auth="'asset:project:edit'" @click="handleEdit(record)">编辑</a>
            <a-popconfirm title="确认删除？" @confirm="() => onDelete(record)">
              <a v-auth="'asset:project:delete'" class="danger">删除</a>
            </a-popconfirm>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】项目按钮权限----------- -->
          </a-space>
        </template>
      </template>
    </a-table>

    <ProjectFormModal @register="registerProjectModal" @success="reload" />
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】项目管理----------- -->
  </div>
</template>

<script lang="ts" setup>
  import { reactive, ref, onMounted } from 'vue';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { useModal } from '/@/components/Modal';
  import { listProject, deleteProject } from './project.api';
  import { listCustomer } from '../customer/customer.api';
  import ProjectFormModal from './components/ProjectFormModal.vue';

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】项目管理-----------
  const { createMessage } = useMessage();
  const statusOpts = [
    { label: '进行中', value: '进行中' },
    { label: '已完工', value: '已完工' },
    { label: '暂停', value: '暂停' },
  ];
  const columns = [
    { title: '项目编码', dataIndex: 'projectCode', key: 'projectCode', width: 140 },
    { title: '项目名称', dataIndex: 'projectName', key: 'projectName' },
    { title: '所属客户', dataIndex: 'customerName', key: 'customerName', width: 160 },
    { title: '项目地址', dataIndex: 'siteAddress', key: 'siteAddress', ellipsis: true },
    { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
    { title: '操作', key: 'action', width: 140 },
  ];

  const query = reactive({
    projectName: '',
    customerId: undefined as string | undefined,
    status: undefined as string | undefined,
  });
  const list = ref<any[]>([]);
  const loading = ref(false);
  const pageNo = ref(1);
  const pageSize = ref(10);
  const pagination = ref({ current: 1, pageSize: 10, total: 0, showSizeChanger: true });
  const customerOptions = ref<{ label: string; value: string }[]>([]);

  const [registerProjectModal, { openModal: openProjectModal }] = useModal();

  async function loadCustomers() {
    const res = await listCustomer({ pageNo: 1, pageSize: 500 });
    customerOptions.value = (res?.records || res?.list || []).map((c) => ({ label: c.customerName, value: c.id }));
  }

  async function reload() {
    loading.value = true;
    try {
      const res = await listProject({
        pageNo: pageNo.value,
        pageSize: pageSize.value,
        projectName: query.projectName || undefined,
        customerId: query.customerId,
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
    query.projectName = '';
    query.customerId = undefined;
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
    openProjectModal(true, { isUpdate: false });
  }

  function handleEdit(record) {
    openProjectModal(true, { isUpdate: true, record });
  }

  async function onDelete(record) {
    await deleteProject({ id: record.id });
    createMessage.success('已删除');
    reload();
  }

  onMounted(async () => {
    await loadCustomers();
    await reload();
  });
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】项目管理-----------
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
