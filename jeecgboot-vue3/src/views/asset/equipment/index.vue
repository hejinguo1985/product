<template>
  <div class="asset-page">
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备台账----------- -->
    <div class="search-bar">
      <a-input v-model:value="query.equipName" placeholder="设备名称" allow-clear style="width: 160px" @pressEnter="reload" />
      <a-input v-model:value="query.equipCode" placeholder="设备编码" allow-clear style="width: 160px" @pressEnter="reload" />
      <a-select
        v-model:value="query.typeId"
        placeholder="产品型号"
        allow-clear
        style="width: 160px"
        :options="typeOptions"
      />
      <a-select
        v-model:value="query.customerId"
        placeholder="客户"
        allow-clear
        show-search
        option-filter-prop="label"
        style="width: 160px"
        :options="customerOptions"
      />
      <a-select v-model:value="query.status" placeholder="状态" allow-clear style="width: 110px" :options="statusOpts" />
      <a-button type="primary" @click="reload">查询</a-button>
      <a-button @click="resetQuery">重置</a-button>
    </div>
    <div class="toolbar">
      <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备按钮权限----------- -->
      <a-button type="primary" v-auth="'asset:equipment:add'" @click="handleAdd">新增设备</a-button>
      <a-button style="margin-left: 8px" v-auth="'asset:equipment:exportXls'" @click="handleExport">导出</a-button>
      <a-button style="margin-left: 8px" v-auth="'asset:equipment:exportTemplate'" @click="handleExportTemplate">下载模板</a-button>
      <a-upload
        v-auth="'asset:equipment:importExcel'"
        name="file"
        :showUploadList="false"
        :customRequest="onImport"
        style="margin-left: 8px; display: inline-block"
      >
        <a-button type="primary" ghost>导入</a-button>
      </a-upload>
      <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备按钮权限----------- -->
    </div>

    <a-spin :spinning="loading">
      <a-row :gutter="[16, 16]" v-if="list.length">
        <a-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in list" :key="item.id">
          <div class="equip-card">
            <div class="card-top">
              <div class="name link" :title="item.equipName" @click="handleDetail(item)">{{ item.equipName }}</div>
              <a-tag :color="statusColor(item.status)">{{ item.status || '正常' }}</a-tag>
            </div>
            <div class="card-body" @click="handleDetail(item)">
              <div class="line"><span>编码</span>{{ item.equipCode }}</div>
              <div class="line"><span>型号</span>{{ item.typeName || '-' }}</div>
              <div class="line"><span>客户</span>{{ item.customerName || '-' }}</div>
              <div class="line"><span>项目</span>{{ item.projectName || '-' }}</div>
              <div class="line"><span>序列号</span>{{ item.serialNo || '-' }}</div>
            </div>
            <div class="card-actions">
              <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备按钮权限----------- -->
              <a-button type="link" size="small" @click="handleDetail(item)">详情</a-button>
              <a-divider type="vertical" />
              <a-button type="link" size="small" v-auth="'asset:equipment:qrcode'" @click="handleQrcode(item)">二维码</a-button>
              <a-divider type="vertical" />
              <a-button type="link" size="small" v-auth="'asset:equipment:edit'" @click="handleEdit(item)">编辑</a-button>
              <a-divider type="vertical" />
              <a-button type="link" size="small" danger v-auth="'asset:equipment:delete'" @click="handleDelete(item)">删除</a-button>
              <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备按钮权限----------- -->
            </div>
          </div>
        </a-col>
      </a-row>
      <a-empty v-else description="暂无设备，点击「新增设备」建档生码" />
    </a-spin>

    <div class="pager" v-if="total > 0">
      <a-pagination
        v-model:current="pageNo"
        v-model:pageSize="pageSize"
        :total="total"
        show-size-changer
        :page-size-options="['12', '24', '48']"
        @change="reload"
      />
    </div>

    <EquipModal @register="registerEquipModal" @success="onEquipSuccess" />
    <EquipDetailModal @register="registerDetailModal" @edit="handleEdit" @qrcode="handleQrcode" @success="reload" />
    <QrcodeModal @register="registerQrModal" />
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备台账----------- -->
  </div>
</template>

<script lang="ts" setup>
  import { reactive, ref, onMounted } from 'vue';
  import { Modal, message } from 'ant-design-vue';
  import { useModal } from '/@/components/Modal';
  import EquipModal from './components/EquipModal.vue';
  import EquipDetailModal from './components/EquipDetailModal.vue';
  import QrcodeModal from './components/QrcodeModal.vue';
  import {
    listEquipment,
    deleteEquipment,
    exportEquipmentXls,
    exportEquipmentTemplate,
    importEquipmentXls,
  } from './equipment.api';
  import { listEquipType } from '../equipType/type.api';
  import { listCustomer } from '../customer/customer.api';

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备台账-----------
  const statusOpts = [
    { label: '正常', value: '正常' },
    { label: '异常', value: '异常' },
    { label: '停用', value: '停用' },
  ];

  const query = reactive({
    equipName: '',
    equipCode: '',
    typeId: undefined as string | undefined,
    customerId: undefined as string | undefined,
    status: undefined as string | undefined,
  });
  const list = ref<any[]>([]);
  const loading = ref(false);
  const pageNo = ref(1);
  const pageSize = ref(12);
  const total = ref(0);
  const typeOptions = ref<{ label: string; value: string }[]>([]);
  const customerOptions = ref<{ label: string; value: string }[]>([]);

  const [registerEquipModal, { openModal: openEquipModal }] = useModal();
  const [registerDetailModal, { openModal: openDetailModal }] = useModal();
  const [registerQrModal, { openModal: openQrModal }] = useModal();

  function statusColor(s?: string) {
    if (s === '异常') return 'red';
    if (s === '停用') return 'default';
    return 'green';
  }

  async function loadOptions() {
    const [types, customers] = await Promise.all([
      listEquipType({ pageNo: 1, pageSize: 500 }),
      listCustomer({ pageNo: 1, pageSize: 500 }),
    ]);
    typeOptions.value = (types?.records || types?.list || []).map((t) => ({ label: t.typeName, value: t.id }));
    customerOptions.value = (customers?.records || customers?.list || []).map((c) => ({
      label: c.customerName,
      value: c.id,
    }));
  }

  async function reload() {
    loading.value = true;
    try {
      const res = await listEquipment({
        pageNo: pageNo.value,
        pageSize: pageSize.value,
        equipName: query.equipName || undefined,
        equipCode: query.equipCode || undefined,
        typeId: query.typeId,
        customerId: query.customerId,
        status: query.status,
      });
      list.value = res?.records || res?.list || [];
      total.value = res?.total || 0;
    } finally {
      loading.value = false;
    }
  }

  function resetQuery() {
    query.equipName = '';
    query.equipCode = '';
    query.typeId = undefined;
    query.customerId = undefined;
    query.status = undefined;
    pageNo.value = 1;
    reload();
  }

  function handleAdd() {
    openEquipModal(true, { isUpdate: false });
  }

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备导入导出-----------
  function buildExportParams() {
    return {
      equipName: query.equipName || undefined,
      equipCode: query.equipCode || undefined,
      typeId: query.typeId,
      customerId: query.customerId,
      status: query.status,
    };
  }

  function handleExport() {
    exportEquipmentXls(buildExportParams());
  }

  function handleExportTemplate() {
    exportEquipmentTemplate();
  }

  function onImport(data) {
    importEquipmentXls(data, () => reload());
  }
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备导入导出-----------

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备详情查看-----------
  function handleDetail(record) {
    openDetailModal(true, { record });
  }
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备详情查看-----------

  function handleEdit(record) {
    openEquipModal(true, { isUpdate: true, record });
  }

  function handleQrcode(record) {
    openQrModal(true, { record });
  }

  function handleDelete(record) {
    Modal.confirm({
      title: '确认删除该设备？',
      onOk: async () => {
        await deleteEquipment({ id: record.id });
        message.success('已删除');
        reload();
      },
    });
  }

  function onEquipSuccess({ isUpdate, record }) {
    reload();
    if (!isUpdate && record) {
      openQrModal(true, { record });
    }
  }

  onMounted(async () => {
    await loadOptions();
    await reload();
  });
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备台账-----------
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
  .equip-card {
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    background: #fff;
    overflow: hidden;
    transition: box-shadow 0.2s;
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    }
  }
  .card-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 8px;
    padding: 12px 14px 8px;
    .name {
      font-weight: 600;
      font-size: 15px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      &.link {
        cursor: pointer;
        &:hover {
          color: #1677ff;
        }
      }
    }
  }
  .card-body {
    padding: 0 14px 10px;
    cursor: pointer;
    .line {
      display: flex;
      justify-content: space-between;
      gap: 8px;
      padding: 4px 0;
      font-size: 13px;
      color: rgba(0, 0, 0, 0.85);
      span {
        color: rgba(0, 0, 0, 0.45);
        flex-shrink: 0;
      }
    }
  }
  .card-actions {
    border-top: 1px solid #f5f5f5;
    padding: 4px 8px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .pager {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
</style>
