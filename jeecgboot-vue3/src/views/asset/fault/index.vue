<template>
  <div class="asset-page">
    <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】故障工单对齐宣传闭环----------- -->
    <div class="page-hint">档案 · 报修 · 服务 · 工单一条链：待处理 → 已受理（派单）→ 处理中 → 已完成 → 客户评价</div>
    <div class="search-bar">
      <a-input v-model:value="query.faultNo" placeholder="工单号" allow-clear style="width: 140px" @pressEnter="reload" />
      <a-input v-model:value="query.equipName" placeholder="设备名称" allow-clear style="width: 160px" @pressEnter="reload" />
      <a-input v-model:value="query.equipCode" placeholder="设备编码" allow-clear style="width: 160px" @pressEnter="reload" />
      <a-select
        v-model:value="query.faultType"
        placeholder="故障类型"
        allow-clear
        style="width: 140px"
        :options="faultTypeOpts"
      />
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
        <template v-else-if="column.key === 'rating'">
          <a-rate v-if="record.rating" :value="record.rating" disabled allow-half style="font-size: 14px" />
          <span v-else class="muted">未评价</span>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a v-auth="'asset:fault:handle'" @click="handleProcess(record)">
              {{ actionLabel(record.status) }}
            </a>
            <a-popconfirm title="确认删除？" @confirm="() => onDelete(record)">
              <a v-auth="'asset:fault:delete'" class="danger">删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <FaultHandleModal @register="registerHandleModal" @success="reload" />
    <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】故障工单对齐宣传闭环----------- -->
  </div>
</template>

<script lang="ts" setup>
  import { reactive, ref, onMounted } from 'vue';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { useModal } from '/@/components/Modal';
  import { initDictOptions } from '/@/utils/dict';
  import { listFault, deleteFault } from './fault.api';
  import FaultHandleModal from './components/FaultHandleModal.vue';

  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】故障工单对齐宣传闭环-----------
  const { createMessage } = useMessage();
  const statusOpts = [
    { label: '待处理', value: '待处理' },
    { label: '已受理', value: '已受理' },
    { label: '处理中', value: '处理中' },
    { label: '已完成', value: '已完成' },
  ];
  const faultTypeOpts = ref<{ label: string; value: string }[]>([]);
  const columns = [
    { title: '工单号', dataIndex: 'faultNo', key: 'faultNo', width: 140 },
    { title: '设备编码', dataIndex: 'equipCode', key: 'equipCode', width: 130 },
    { title: '设备名称', dataIndex: 'equipName', key: 'equipName', width: 140 },
    { title: '故障类型', dataIndex: 'faultType', key: 'faultType', width: 100 },
    { title: '问题描述', dataIndex: 'description', key: 'description', ellipsis: true },
    { title: '申报人', dataIndex: 'reporter', key: 'reporter', width: 90 },
    { title: '联系电话', dataIndex: 'contactPhone', key: 'contactPhone', width: 120 },
    { title: '期望时间', dataIndex: 'expectTime', key: 'expectTime', width: 100 },
    { title: '指派', dataIndex: 'assignee', key: 'assignee', width: 90 },
    { title: '受理时间', dataIndex: 'acceptTime', key: 'acceptTime', width: 160 },
    { title: '申报时间', dataIndex: 'reportTime', key: 'reportTime', width: 160 },
    { title: '状态', dataIndex: 'status', key: 'status', width: 90 },
    { title: '评价', dataIndex: 'rating', key: 'rating', width: 130 },
    { title: '操作', key: 'action', width: 140, fixed: 'right' },
  ];

  const query = reactive({
    faultNo: '',
    equipName: '',
    equipCode: '',
    faultType: undefined as string | undefined,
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
    if (s === '已受理') return 'cyan';
    return 'orange';
  }

  function actionLabel(s?: string) {
    if (s === '已完成') return '重新激活';
    if (s === '待处理') return '受理派单';
    if (s === '已受理') return '去服务';
    return '处理';
  }

  async function reload() {
    loading.value = true;
    try {
      const res = await listFault({
        pageNo: pageNo.value,
        pageSize: pageSize.value,
        faultNo: query.faultNo || undefined,
        equipName: query.equipName || undefined,
        equipCode: query.equipCode || undefined,
        faultType: query.faultType,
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
    query.faultNo = '';
    query.equipName = '';
    query.equipCode = '';
    query.faultType = undefined;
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

  async function loadFaultTypeDict() {
    try {
      const types = await initDictOptions('asset_fault_type');
      const list = Array.isArray(types) ? types : (types as any)?.result || [];
      faultTypeOpts.value = list
        .map((it: any) => ({
          label: String(it.text ?? it.label ?? ''),
          value: String(it.value ?? ''),
        }))
        .filter((it) => it.value);
    } catch {
      faultTypeOpts.value = [];
    }
  }

  onMounted(async () => {
    await loadFaultTypeDict();
    reload();
  });
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】故障工单对齐宣传闭环-----------
</script>

<style lang="less" scoped>
  .asset-page {
    padding: 12px 16px;
    background: #fff;
    min-height: 100%;
  }
  .page-hint {
    margin-bottom: 10px;
    padding: 8px 12px;
    border-radius: 6px;
    background: #f0fdfa;
    color: #0f766e;
    font-size: 13px;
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
  .muted {
    color: rgba(0, 0, 0, 0.35);
  }
</style>
