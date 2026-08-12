<template>
  <div class="asset-page">
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】故障工单----------- -->
    <div class="search-bar">
      <a-input v-model:value="query.equipName" placeholder="设备名称" allow-clear style="width: 160px" @pressEnter="reload" />
      <a-input v-model:value="query.equipCode" placeholder="设备编码" allow-clear style="width: 160px" @pressEnter="reload" />
      <a-select v-model:value="query.status" placeholder="状态" allow-clear style="width: 120px" :options="statusOpts" />
      <a-button type="primary" @click="reload">查询</a-button>
      <a-button @click="resetQuery">重置</a-button>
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
          <a-tag :color="statusColor(record.status)">{{ record.status || '待处理' }}</a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】PC可重新激活已完成故障----------- -->
            <a @click="handleProcess(record)">{{ record.status === '已完成' ? '重新激活' : '处理' }}</a>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】PC可重新激活已完成故障----------- -->
            <a-popconfirm title="确认删除？" @confirm="() => onDelete(record)">
              <a class="danger">删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <FaultHandleModal @register="registerHandleModal" @success="reload" />
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】故障工单----------- -->
  </div>
</template>

<script lang="ts" setup>
  import { reactive, ref, onMounted } from 'vue';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { useModal } from '/@/components/Modal';
  import { listFault, deleteFault } from './fault.api';
  import FaultHandleModal from './components/FaultHandleModal.vue';

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】故障工单-----------
  const { createMessage } = useMessage();
  const statusOpts = [
    { label: '待处理', value: '待处理' },
    { label: '处理中', value: '处理中' },
    { label: '已完成', value: '已完成' },
  ];
  const columns = [
    { title: '设备编码', dataIndex: 'equipCode', key: 'equipCode', width: 140 },
    { title: '设备名称', dataIndex: 'equipName', key: 'equipName', width: 160 },
    { title: '故障类型', dataIndex: 'faultType', key: 'faultType', width: 120 },
    { title: '问题描述', dataIndex: 'description', key: 'description', ellipsis: true },
    { title: '申报人', dataIndex: 'reporter', key: 'reporter', width: 100 },
    { title: '申报时间', dataIndex: 'reportTime', key: 'reportTime', width: 170 },
    { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
    { title: '操作', key: 'action', width: 140 },
  ];

  const query = reactive({
    equipName: '',
    equipCode: '',
    status: undefined as string | undefined,
  });
  const list = ref<any[]>([]);
  const loading = ref(false);
  const pageNo = ref(1);
  const pageSize = ref(10);
  const pagination = ref({ current: 1, pageSize: 10, total: 0, showSizeChanger: true });

  const [registerHandleModal, { openModal: openHandleModal }] = useModal();

  function statusColor(s?: string) {
    if (s === '已完成') return 'green';
    if (s === '处理中') return 'blue';
    return 'orange';
  }

  async function reload() {
    loading.value = true;
    try {
      const res = await listFault({
        pageNo: pageNo.value,
        pageSize: pageSize.value,
        equipName: query.equipName || undefined,
        equipCode: query.equipCode || undefined,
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
    query.equipName = '';
    query.equipCode = '';
    query.status = undefined;
    pageNo.value = 1;
    reload();
  }

  function onTableChange(pag) {
    pageNo.value = pag.current;
    pageSize.value = pag.pageSize;
    reload();
  }

  function handleProcess(record) {
    openHandleModal(true, { record });
  }

  async function onDelete(record) {
    await deleteFault({ id: record.id });
    createMessage.success('已删除');
    reload();
  }

  onMounted(reload);
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】故障工单-----------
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
  .danger {
    color: #ff4d4f;
  }
</style>
