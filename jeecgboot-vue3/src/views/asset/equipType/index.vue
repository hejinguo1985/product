<template>
  <div class="asset-page">
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】产品型号----------- -->
    <div class="search-bar">
      <a-input v-model:value="query.typeName" placeholder="型号名称" allow-clear style="width: 180px" @pressEnter="reload" />
      <a-input v-model:value="query.typeCode" placeholder="型号编码" allow-clear style="width: 160px" @pressEnter="reload" />
      <a-button type="primary" @click="reload">查询</a-button>
      <a-button @click="resetQuery">重置</a-button>
    </div>
    <div class="toolbar">
      <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】型号按钮权限----------- -->
      <a-button type="primary" preIcon="ant-design:plus-outlined" v-auth="'asset:equipType:add'" @click="handleAdd">新增型号</a-button>
      <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】型号按钮权限----------- -->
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
        <template v-if="column.key === 'action'">
          <a-space>
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】型号按钮权限----------- -->
            <a v-auth="'asset:equipType:field'" @click="handleFields(record)">参数模板</a>
            <a v-auth="'asset:equipType:edit'" @click="handleEdit(record)">编辑</a>
            <a-popconfirm title="确认删除？" @confirm="() => onDelete(record)">
              <a v-auth="'asset:equipType:delete'" class="danger">删除</a>
            </a-popconfirm>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】型号按钮权限----------- -->
          </a-space>
        </template>
      </template>
    </a-table>

    <TypeFormModal @register="registerTypeModal" @success="reload" />
    <FieldManageModal @register="registerFieldModal" />
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】产品型号----------- -->
  </div>
</template>

<script lang="ts" setup>
  import { reactive, ref, onMounted } from 'vue';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { useModal } from '/@/components/Modal';
  import { listEquipType, deleteEquipType } from './type.api';
  import TypeFormModal from './components/TypeFormModal.vue';
  import FieldManageModal from './components/FieldManageModal.vue';

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】产品型号-----------
  const { createMessage } = useMessage();
  const columns = [
    { title: '型号编码', dataIndex: 'typeCode', key: 'typeCode', width: 140 },
    { title: '型号名称', dataIndex: 'typeName', key: 'typeName' },
    { title: '排序', dataIndex: 'sortNo', key: 'sortNo', width: 80 },
    { title: '备注', dataIndex: 'remark', key: 'remark', ellipsis: true },
    { title: '操作', key: 'action', width: 220 },
  ];

  const query = reactive({ typeName: '', typeCode: '' });
  const list = ref<any[]>([]);
  const loading = ref(false);
  const pageNo = ref(1);
  const pageSize = ref(10);
  const pagination = ref({ current: 1, pageSize: 10, total: 0, showSizeChanger: true });

  const [registerTypeModal, { openModal: openTypeModal }] = useModal();
  const [registerFieldModal, { openModal: openFieldModal }] = useModal();

  async function reload() {
    loading.value = true;
    try {
      const res = await listEquipType({
        pageNo: pageNo.value,
        pageSize: pageSize.value,
        typeName: query.typeName || undefined,
        typeCode: query.typeCode || undefined,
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
    query.typeName = '';
    query.typeCode = '';
    pageNo.value = 1;
    reload();
  }

  function onTableChange(pag) {
    pageNo.value = pag.current;
    pageSize.value = pag.pageSize;
    reload();
  }

  function handleAdd() {
    openTypeModal(true, { isUpdate: false });
  }

  function handleEdit(record) {
    openTypeModal(true, { isUpdate: true, record });
  }

  function handleFields(record) {
    openFieldModal(true, { record });
  }

  async function onDelete(record) {
    await deleteEquipType({ id: record.id });
    createMessage.success('已删除');
    reload();
  }

  onMounted(reload);
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】产品型号-----------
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
