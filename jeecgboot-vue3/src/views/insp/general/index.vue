<template>
  <div class="insp-general">
    <div class="stats-board">
      <div class="stat-card">
        <div class="num">{{ stats.equipTotal || 0 }}</div>
        <div class="txt">设备总数</div>
      </div>
      <div class="stat-card ok">
        <div class="num">{{ stats.equipNormal || 0 }}</div>
        <div class="txt">正常设备</div>
      </div>
      <div class="stat-card bad">
        <div class="num">{{ stats.equipAbnormal || 0 }}</div>
        <div class="txt">异常设备</div>
      </div>
      <div class="stat-card">
        <div class="num">{{ stats.recordTotal || 0 }}</div>
        <div class="txt">巡检记录</div>
      </div>
      <div class="stat-card bad">
        <div class="num">{{ stats.recordAbnormal || 0 }}</div>
        <div class="txt">异常记录</div>
      </div>
      <div class="stat-card warn">
        <div class="num">{{ stats.repairPending || 0 }}</div>
        <div class="txt">待处理</div>
      </div>
      <div class="stat-card doing">
        <div class="num">{{ stats.repairDoing || 0 }}</div>
        <div class="txt">维修中</div>
      </div>
      <div class="stat-card done">
        <div class="num">{{ stats.repairDone || 0 }}</div>
        <div class="txt">已完成</div>
      </div>
    </div>

    <a-tabs v-model:activeKey="activeTab" @change="onTabChange">
      <a-tab-pane key="equip" tab="设备台账">
        <div class="search-bar">
          <div class="search-row">
            <div class="search-item">
              <span class="label">设备名称</span>
              <a-input v-model:value="searchForm.equipName" placeholder="请输入设备名称" allow-clear style="width: 160px" @pressEnter="handleSearch" />
            </div>
            <div class="search-item">
              <span class="label">设备编码</span>
              <a-input v-model:value="searchForm.equipCode" placeholder="请输入设备编码" allow-clear style="width: 160px" @pressEnter="handleSearch" />
            </div>
            <div class="search-item">
              <span class="label">设备类型</span>
              <a-select
                v-model:value="searchForm.typeId"
                placeholder="全部类型"
                allow-clear
                style="width: 140px"
                :options="typeOptions"
              />
            </div>
            <div class="search-item">
              <span class="label">状态</span>
              <a-select
                v-model:value="searchForm.status"
                placeholder="全部状态"
                allow-clear
                style="width: 120px"
                :options="statusOptions"
              />
            </div>
            <div class="search-item actions">
              <a-button type="primary" preIcon="ant-design:search-outlined" @click="handleSearch">查询</a-button>
              <a-button style="margin-left: 8px" preIcon="ant-design:reload-outlined" @click="handleReset">重置</a-button>
            </div>
          </div>
        </div>

        <div class="toolbar">
          <div class="left type-chips">
            <a-checkable-tag :checked="!searchForm.typeId" @change="() => selectType(undefined)">全部</a-checkable-tag>
            <a-checkable-tag
              v-for="t in types"
              :key="t.id"
              :checked="searchForm.typeId === t.id"
              @change="() => selectType(t.id)"
            >
              {{ t.typeName }}
            </a-checkable-tag>
          </div>
          <div class="right">
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】通用巡检按钮权限----------- -->
            <a-button type="primary" preIcon="ant-design:plus-outlined" v-auth="'insp:general:add'" @click="handleAdd">新增设备</a-button>
            <a-button preIcon="ant-design:scan-outlined" v-auth="'insp:general:inspect'" @click="openScan" style="margin-left: 8px">扫码巡检</a-button>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】通用巡检按钮权限----------- -->
          </div>
        </div>

        <a-spin :spinning="loading">
          <a-row :gutter="[16, 16]" v-if="equipList.length">
            <a-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in equipList" :key="item.id">
              <div class="equip-card" :class="'status-' + item.status">
                <div class="card-top">
                  <div class="name" :title="item.equipName">{{ item.equipName }}</div>
                  <a-tag :color="statusColor(item.status)">{{ item.status || '正常' }}</a-tag>
                </div>
                <div class="card-body">
                  <div class="line"><span>编码</span>{{ item.equipCode }}</div>
                  <div class="line"><span>类型</span>{{ item.typeName || '-' }}</div>
                  <div class="line"><span>位置</span>{{ item.location || '-' }}</div>
                  <div class="line"><span>责任人</span>{{ item.responsible || '-' }}</div>
                  <div class="line"><span>最近巡检</span>{{ item.lastInspTime || '暂无' }}</div>
                </div>
                <div class="card-actions">
                  <!-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】通用巡检按钮权限----------- -->
                  <a-button type="link" size="small" @click="handleDetail(item)">档案</a-button>
                  <a-divider type="vertical" />
                  <a-button type="link" size="small" v-auth="'insp:general:inspect'" @click="handleInspect(item)">开始巡检</a-button>
                  <a-divider type="vertical" />
                  <a-button type="link" size="small" v-auth="'insp:general:qrcode'" @click="handleQrcode(item)">二维码</a-button>
                  <a-divider type="vertical" />
                  <a-button type="link" size="small" v-auth="'insp:general:edit'" @click="handleEdit(item)">编辑</a-button>
                  <a-divider type="vertical" />
                  <a-button type="link" size="small" danger v-auth="'insp:general:delete'" @click="handleDelete(item)">删除</a-button>
                  <!-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】通用巡检按钮权限----------- -->
                </div>
              </div>
            </a-col>
          </a-row>
          <a-empty v-else description="暂无设备，点击「新增设备」开始建档生码" />
        </a-spin>

        <div class="pager" v-if="total > 0">
          <a-pagination
            v-model:current="pageNo"
            v-model:pageSize="pageSize"
            :total="total"
            show-size-changer
            :page-size-options="['12', '24', '48']"
            @change="loadEquipments"
          />
        </div>
      </a-tab-pane>

      <a-tab-pane key="record" tab="巡检记录">
        <BasicTable @register="registerTable">
          <template #tableTitle>
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】通用巡检按钮权限----------- -->
            <a-button type="primary" preIcon="ant-design:export-outlined" v-auth="'insp:general:record:exportXls'" @click="() => exportRecordXls()">导出</a-button>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】通用巡检按钮权限----------- -->
          </template>
          <template #bodyCell="{ column, record }">
            <template v-if="column.dataIndex === 'result'">
              <a-tag :color="record.result === '正常' ? 'green' : 'red'">{{ record.result }}</a-tag>
            </template>
          </template>
          <template #action="{ record }">
            <TableAction
              :actions="[
                { label: '详情', onClick: handleRecordDetail.bind(null, record) },
                {
                  label: '删除',
                  color: 'error',
                  auth: 'insp:general:record:delete',
                  popConfirm: { title: '确认删除？', confirm: handleRecordDelete.bind(null, record) },
                },
              ]"
            />
          </template>
        </BasicTable>
      </a-tab-pane>

      <a-tab-pane key="repair" tab="异常跟进">
        <BasicTable @register="registerRepairTable">
          <template #tableTitle>
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】通用巡检按钮权限----------- -->
            <a-button type="primary" preIcon="ant-design:export-outlined" v-auth="'insp:general:repair:exportXls'" @click="() => exportRepairXls()">导出</a-button>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】通用巡检按钮权限----------- -->
          </template>
          <template #bodyCell="{ column, record }">
            <template v-if="column.dataIndex === 'status'">
              <a-tag :color="repairStatusColor(record.status)">{{ record.status }}</a-tag>
            </template>
          </template>
          <template #action="{ record }">
            <TableAction
              :actions="[
                { label: '更新进度', auth: 'insp:general:repair:edit', onClick: openRepairProgress.bind(null, record) },
                {
                  label: '删除',
                  color: 'error',
                  auth: 'insp:general:repair:delete',
                  popConfirm: { title: '确认删除？', confirm: handleRepairDelete.bind(null, record) },
                },
              ]"
            />
          </template>
        </BasicTable>
      </a-tab-pane>

      <a-tab-pane key="checkItem" tab="检查项配置">
        <div class="search-bar">
          <div class="search-row">
            <div class="search-item">
              <span class="label">设备类型</span>
              <a-select
                v-model:value="checkTypeId"
                placeholder="请选择设备类型"
                style="width: 200px"
                :options="typeOptions"
                @change="reloadCheckItems"
              />
            </div>
            <div class="search-item actions">
              <!-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】通用巡检按钮权限----------- -->
              <a-button v-auth="'insp:general:checkItem'" @click="() => openTypeModal(true)">管理类型</a-button>
              <a-button type="primary" style="margin-left: 8px" v-auth="'insp:general:checkItem'" :disabled="!checkTypeId" @click="handleAddCheckItem">
                新增检查项
              </a-button>
              <!-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】通用巡检按钮权限----------- -->
            </div>
          </div>
        </div>
        <BasicTable @register="registerCheckTable">
          <template #bodyCell="{ column, record }">
            <template v-if="column.dataIndex === 'required'">
              {{ record.required === 1 ? '是' : '否' }}
            </template>
            <template v-else-if="column.dataIndex === 'itemType'">
              {{ record.itemType === 'radio' ? '正常/异常' : '文本说明' }}
            </template>
          </template>
          <template #action="{ record }">
            <TableAction
              :actions="[
                { label: '编辑', auth: 'insp:general:checkItem', onClick: handleEditCheckItem.bind(null, record) },
                {
                  label: '删除',
                  color: 'error',
                  auth: 'insp:general:checkItem',
                  popConfirm: { title: '确认删除？', confirm: handleDeleteCheckItem.bind(null, record) },
                },
              ]"
            />
          </template>
        </BasicTable>
      </a-tab-pane>
    </a-tabs>

    <EquipModal @register="registerEquipModal" @success="onEquipSaved" />
    <QrcodeModal @register="registerQrModal" />
    <InspectModal @register="registerInspModal" @success="onInspectSuccess" />
    <EquipDetailModal
      @register="registerDetailModal"
      @inspect="handleInspect"
      @qrcode="handleQrcode"
    />
    <ScanModal @register="registerScanModal" @success="onScanSuccess" />
    <RecordDetailModal @register="registerRecordDetailModal" />
    <TypeManageModal @register="registerTypeModal" @success="onTypeChanged" />
    <RepairProgressModal @register="registerRepairModal" @success="onRepairSuccess" />
    <CheckItemModal @register="registerCheckItemModal" @success="reloadCheckItems" />
  </div>
</template>

<script lang="ts" name="insp-general" setup>
  import { ref, reactive, onMounted } from 'vue';
  import { Modal } from 'ant-design-vue';
  import { BasicTable, TableAction } from '/@/components/Table';
  import { useModal } from '/@/components/Modal';
  import { useListPage } from '/@/hooks/system/useListPage';
  import { useMessage } from '/@/hooks/web/useMessage';
  import {
    getEquipTypeAll,
    getEquipmentList,
    deleteEquipment,
    getRecordList,
    deleteRecord,
    getInspStats,
    exportRecordXls,
    getRepairList,
    deleteRepair,
    exportRepairXls,
    getCheckItemList,
    deleteCheckItem,
  } from './insp.api';
  import { recordColumns, recordSearchSchema, repairColumns, repairSearchSchema, checkItemColumns } from './insp.data';
  import EquipModal from './components/EquipModal.vue';
  import QrcodeModal from './components/QrcodeModal.vue';
  import InspectModal from './components/InspectModal.vue';
  import EquipDetailModal from './components/EquipDetailModal.vue';
  import ScanModal from './components/ScanModal.vue';
  import RecordDetailModal from './components/RecordDetailModal.vue';
  import TypeManageModal from './components/TypeManageModal.vue';
  import RepairProgressModal from './components/RepairProgressModal.vue';
  import CheckItemModal from './components/CheckItemModal.vue';

  const { createMessage } = useMessage();
  const activeTab = ref('equip');
  const loading = ref(false);
  const equipList = ref<any[]>([]);
  const pageNo = ref(1);
  const pageSize = ref(12);
  const total = ref(0);
  const stats = reactive<Record<string, number>>({});
  const types = ref<any[]>([]);
  const typeOptions = ref<{ label: string; value: string }[]>([]);
  const checkTypeId = ref<string>();

  const searchForm = reactive({
    equipName: '',
    equipCode: '',
    typeId: undefined as string | undefined,
    status: undefined as string | undefined,
  });

  const statusOptions = [
    { label: '正常', value: '正常' },
    { label: '异常', value: '异常' },
    { label: '停用', value: '停用' },
  ];

  const [registerEquipModal, { openModal: openEquipModal }] = useModal();
  const [registerQrModal, { openModal: openQrModal }] = useModal();
  const [registerInspModal, { openModal: openInspModal }] = useModal();
  const [registerDetailModal, { openModal: openDetailModal }] = useModal();
  const [registerScanModal, { openModal: openScanModal }] = useModal();
  const [registerRecordDetailModal, { openModal: openRecordDetailModal }] = useModal();
  const [registerTypeModal, { openModal: openTypeModal }] = useModal();
  const [registerRepairModal, { openModal: openRepairModal }] = useModal();
  const [registerCheckItemModal, { openModal: openCheckItemModal }] = useModal();

  const { tableContext } = useListPage({
    tableProps: {
      title: '巡检记录',
      api: getRecordList,
      columns: recordColumns,
      formConfig: { schemas: recordSearchSchema },
      actionColumn: { width: 140 },
      showIndexColumn: true,
    },
  });
  const [registerTable, { reload: reloadRecord }] = tableContext;

  const { tableContext: repairTableContext } = useListPage({
    tableProps: {
      title: '异常跟进',
      api: getRepairList,
      columns: repairColumns,
      formConfig: { schemas: repairSearchSchema },
      actionColumn: { width: 160 },
      showIndexColumn: true,
    },
  });
  const [registerRepairTable, { reload: reloadRepair }] = repairTableContext;

  const { tableContext: checkTableContext } = useListPage({
    tableProps: {
      title: '检查项配置',
      api: getCheckItemList,
      columns: checkItemColumns,
      useSearchForm: false,
      immediate: false,
      beforeFetch: (params) => {
        params.typeId = checkTypeId.value;
        return params;
      },
      actionColumn: { width: 140 },
      showIndexColumn: true,
    },
  });
  const [registerCheckTable, { reload: reloadCheckItems }] = checkTableContext;

  function statusColor(status?: string) {
    if (status === '异常') return 'red';
    if (status === '停用') return 'default';
    return 'green';
  }
  function repairStatusColor(status?: string) {
    if (status === '已完成') return 'green';
    if (status === '维修中') return 'processing';
    return 'orange';
  }

  async function loadStats() {
    const res = (await getInspStats()) || {};
    Object.keys(stats).forEach((k) => delete stats[k]);
    Object.keys(res).forEach((k) => (stats[k] = res[k]));
  }

  async function loadTypes() {
    const list = (await getEquipTypeAll()) || [];
    types.value = list;
    typeOptions.value = list.map((t) => ({ label: t.typeName, value: t.id }));
    if (!checkTypeId.value && list.length) {
      checkTypeId.value = list[0].id;
    }
  }

  async function loadEquipments() {
    loading.value = true;
    try {
      const params: any = {
        pageNo: pageNo.value,
        pageSize: pageSize.value,
      };
      if (searchForm.typeId) params.typeId = searchForm.typeId;
      if (searchForm.status) params.status = searchForm.status;
      if (searchForm.equipName) params.equipName = `*${searchForm.equipName}*`;
      if (searchForm.equipCode) params.equipCode = `*${searchForm.equipCode}*`;
      const res = await getEquipmentList(params);
      equipList.value = res?.records || [];
      total.value = res?.total || 0;
    } finally {
      loading.value = false;
    }
  }

  function handleSearch() {
    pageNo.value = 1;
    loadEquipments();
  }

  function handleReset() {
    searchForm.equipName = '';
    searchForm.equipCode = '';
    searchForm.status = undefined;
    searchForm.typeId = undefined;
    pageNo.value = 1;
    loadEquipments();
  }

  function selectType(id?: string) {
    searchForm.typeId = id;
    pageNo.value = 1;
    loadEquipments();
  }

  function handleAdd() {
    openEquipModal(true, { isUpdate: false });
  }
  function handleEdit(record) {
    openEquipModal(true, { isUpdate: true, record });
  }
  function handleQrcode(record) {
    openQrModal(true, { record });
  }
  function handleDetail(record) {
    openDetailModal(true, { record });
  }
  function handleInspect(record) {
    openInspModal(true, { record });
  }
  async function handleDelete(record) {
    Modal.confirm({
      title: '确认删除设备？',
      content: `将删除「${record.equipName}」（${record.equipCode}），删除后不可恢复。`,
      okText: '删除',
      okType: 'danger',
      cancelText: '取消',
      centered: true,
      async onOk() {
        await deleteEquipment({ id: record.id });
        createMessage.success('删除成功');
        loadEquipments();
        loadStats();
      },
    });
  }

  function openScan() {
    openScanModal(true);
  }
  function onScanSuccess(equip) {
    openDetailModal(true, { record: equip });
  }

  function onEquipSaved(payload?: { isUpdate?: boolean; record?: any }) {
    loadEquipments();
    loadStats();
    loadTypes();
    if (payload && !payload.isUpdate && payload.record) {
      openQrModal(true, { record: payload.record });
    }
  }

  function onInspectSuccess() {
    loadEquipments();
    loadStats();
    if (activeTab.value === 'record') reloadRecord();
    if (activeTab.value === 'repair') reloadRepair();
  }

  function onTabChange(key) {
    if (key === 'record') reloadRecord();
    else if (key === 'repair') reloadRepair();
    else if (key === 'checkItem') reloadCheckItems();
    else {
      loadEquipments();
      loadStats();
    }
  }

  function handleRecordDetail(record) {
    openRecordDetailModal(true, { id: record.id });
  }

  async function handleRecordDelete(record) {
    await deleteRecord({ id: record.id });
    createMessage.success('删除成功');
    reloadRecord();
    loadStats();
  }

  function openRepairProgress(record) {
    openRepairModal(true, { record });
  }

  function onRepairSuccess() {
    reloadRepair();
    loadStats();
    loadEquipments();
  }

  async function handleRepairDelete(record) {
    await deleteRepair({ id: record.id });
    createMessage.success('删除成功');
    reloadRepair();
    loadStats();
  }

  function onTypeChanged() {
    loadTypes();
    loadEquipments();
  }

  function handleAddCheckItem() {
    if (!checkTypeId.value) {
      createMessage.warning('请先选择设备类型');
      return;
    }
    openCheckItemModal(true, { isUpdate: false, typeId: checkTypeId.value });
  }

  function handleEditCheckItem(record) {
    openCheckItemModal(true, { isUpdate: true, record });
  }

  async function handleDeleteCheckItem(record) {
    await deleteCheckItem({ id: record.id });
    createMessage.success('删除成功');
    reloadCheckItems();
  }

  onMounted(async () => {
    await loadTypes();
    await Promise.all([loadEquipments(), loadStats()]);
  });
</script>

<style lang="less" scoped>
  .insp-general {
    padding: 12px;
    background: @component-background;
    min-height: 100%;
  }
  .stats-board {
    display: grid;
    grid-template-columns: repeat(8, minmax(0, 1fr));
    gap: 12px;
    margin-bottom: 12px;
  }
  .stat-card {
    border: 1px solid @border-color-split;
    border-radius: 6px;
    padding: 14px 16px;
    background: @component-background;
    position: relative;
    overflow: hidden;
    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 0;
      bottom: 0;
      width: 3px;
      background: @border-color-base;
    }
    .num {
      font-size: 22px;
      font-weight: 600;
      color: rgba(0, 0, 0, 0.88);
      line-height: 1.2;
      font-variant-numeric: tabular-nums;
    }
    .txt {
      margin-top: 6px;
      color: rgba(0, 0, 0, 0.45);
      font-size: 13px;
    }
    &.ok::before {
      background: #52c41a;
    }
    &.ok .num {
      color: #52c41a;
    }
    &.bad::before {
      background: #ff4d4f;
    }
    &.bad .num {
      color: #ff4d4f;
    }
    &.warn::before {
      background: #faad14;
    }
    &.warn .num {
      color: #faad14;
    }
    &.doing::before {
      background: var(--j-global-primary-color, #1890ff);
    }
    &.doing .num {
      color: var(--j-global-primary-color, #1890ff);
    }
    &.done::before {
      background: #52c41a;
    }
    &.done .num {
      color: #52c41a;
    }
  }
  @media (max-width: 1400px) {
    .stats-board {
      grid-template-columns: repeat(4, minmax(0, 1fr));
    }
  }
  @media (max-width: 900px) {
    .stats-board {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }
  .search-bar {
    margin-bottom: 12px;
    padding: 12px 16px;
    background: @component-background;
    border: 1px solid @border-color-split;
    border-radius: 6px;
  }
  .search-row {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 12px 16px;
  }
  .search-item {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    .label {
      flex-shrink: 0;
      color: rgba(0, 0, 0, 0.88);
      font-size: 14px;
      white-space: nowrap;
      &::after {
        content: ':';
        margin: 0 0 0 2px;
      }
    }
    &.actions {
      margin-left: 4px;
    }
  }
  .toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px;
    margin-bottom: 12px;
  }
  .type-chips {
    :deep(.ant-tag-checkable) {
      border-radius: 4px;
      padding-inline: 10px;
      line-height: 24px;
      border: 1px solid transparent;
      &.ant-tag-checkable-checked {
        background: var(--j-global-primary-color, #1890ff);
      }
    }
  }
  .equip-card {
    border: 1px solid @border-color-split;
    border-radius: 6px;
    background: @component-background;
    overflow: hidden;
    transition: box-shadow 0.2s, border-color 0.2s;
    height: 100%;
    display: flex;
    flex-direction: column;
    &:hover {
      border-color: var(--j-global-primary-color, #1890ff);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    }
    &.status-异常 {
      border-color: #ffccc7;
      .card-top {
        background: #fff2f0;
      }
    }
    &.status-正常 {
      .card-top {
        border-bottom: 1px solid @border-color-split;
      }
    }
  }
  .card-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 14px;
    background: #fafafa;
    .name {
      font-weight: 600;
      font-size: 15px;
      color: rgba(0, 0, 0, 0.88);
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      max-width: 70%;
    }
  }
  .card-body {
    padding: 10px 14px 8px;
    flex: 1;
    .line {
      display: flex;
      gap: 8px;
      font-size: 13px;
      color: rgba(0, 0, 0, 0.88);
      line-height: 1.9;
      span {
        color: rgba(0, 0, 0, 0.45);
        width: 64px;
        flex-shrink: 0;
      }
    }
  }
  .card-actions {
    border-top: 1px solid @border-color-split;
    padding: 4px 8px;
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    background: #fafafa;
    :deep(.ant-btn-link) {
      padding: 0 4px;
      height: 28px;
    }
    :deep(.ant-divider-vertical) {
      margin: 0 2px;
      border-inline-color: @border-color-split;
    }
  }
  .pager {
    margin-top: 16px;
    text-align: right;
  }
</style>
