<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    title="设备详情"
    :width="860"
    :footer="null"
    :showOkBtn="false"
    :showCancelBtn="false"
    destroyOnClose
  >
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备详情弹窗----------- -->
    <a-spin :spinning="loading">
      <template v-if="equip">
        <div class="dossier-hero">
          <div class="hero-main">
            <div class="hero-title">
              <span class="name">{{ equip.equipName }}</span>
              <a-tag :color="statusColor">{{ equip.status || '正常' }}</a-tag>
            </div>
            <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】详情宣传闭环提示----------- -->
            <div class="hero-chain">出厂即管 · 扫码即服 · 档案 / 报修 / 服务 / 工单一条链</div>
            <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】详情宣传闭环提示----------- -->
            <div class="hero-grid">
              <div class="cell"><label>设备编码</label><span>{{ equip.equipCode }}</span></div>
              <div class="cell"><label>产品型号</label><span>{{ equip.typeName || '-' }}</span></div>
              <div class="cell"><label>所属客户</label><span>{{ equip.customerName || '-' }}</span></div>
              <div class="cell"><label>所属项目</label><span>{{ equip.projectName || '-' }}</span></div>
              <div class="cell"><label>出厂序列号</label><span>{{ equip.serialNo || '-' }}</span></div>
              <div class="cell"><label>规格型号</label><span>{{ equip.modelSpec || '-' }}</span></div>
              <div class="cell"><label>安装位置</label><span>{{ equip.location || '-' }}</span></div>
              <div class="cell"><label>厂内责任人</label><span>{{ equip.responsible || '-' }}</span></div>
              <div class="cell"><label>最近服务</label><span>{{ equip.lastServiceTime || '暂无' }}</span></div>
              <div class="cell"><label>客户可看图纸</label><span>{{ equip.customerCanViewDrawing === 1 ? '是' : '否' }}</span></div>
            </div>
          </div>
          <div class="hero-actions">
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备详情按钮权限----------- -->
            <a-button type="primary" v-auth="'asset:equipment:edit'" @click="goEdit">
              <Icon icon="ant-design:edit-outlined" />
              编辑
            </a-button>
            <a-button v-auth="'asset:equipment:qrcode'" @click="goQrcode">
              <Icon icon="ant-design:qrcode-outlined" />
              二维码
            </a-button>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备详情按钮权限----------- -->
          </div>
        </div>

        <div class="section">
          <div class="section-title">动态参数 <em v-if="paramRows.length">{{ paramRows.length }}</em></div>
          <div class="param-table" v-if="paramRows.length">
            <div class="param-row" v-for="row in paramRows" :key="row.code">
              <span class="k">{{ row.name }}</span>
              <span class="v">{{ row.value || '-' }}</span>
            </div>
          </div>
          <div class="empty-box" v-else-if="rawParamsText">{{ rawParamsText }}</div>
          <div class="empty-box" v-else>暂无参数信息</div>
        </div>

        <div class="section">
          <div class="section-title">设备图片 <em v-if="imageList.length">{{ imageList.length }}</em></div>
          <div class="img-list" v-if="imageList.length">
            <a-image-preview-group>
              <a-image
                v-for="(url, idx) in imageList"
                :key="idx"
                :src="url"
                :width="108"
                :height="108"
                class="img-item"
              />
            </a-image-preview-group>
          </div>
          <div class="empty-box" v-else>暂无图片</div>
        </div>

        <div class="section">
          <div class="section-title">图纸资料 <em v-if="drawingList.length">{{ drawingList.length }}</em></div>
          <div class="file-list" v-if="drawingList.length">
            <a
              v-for="(item, idx) in drawingList"
              :key="idx"
              class="file-item"
              :href="item.url"
              target="_blank"
              rel="noopener"
            >
              <Icon icon="ant-design:paper-clip-outlined" />
              <span>{{ item.name }}</span>
            </a>
          </div>
          <div class="empty-box" v-else>暂无图纸资料</div>
        </div>

        <div class="section" v-if="equip.remark">
          <div class="section-title">备注</div>
          <div class="remark">{{ equip.remark }}</div>
        </div>

        <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】PC设备详情看故障/服务记录----------- -->
        <div class="section">
          <div class="section-title">故障记录 <em v-if="faultList.length">{{ faultList.length }}</em></div>
          <div v-if="faultList.length" class="record-list">
            <a-collapse v-model:activeKey="faultActiveKeys" ghost>
              <a-collapse-panel v-for="r in faultList" :key="r.id">
                <template #header>
                  <div class="record-head">
                    <a-tag :color="faultStatusColor(r.status)" size="small">{{ r.status || '待处理' }}</a-tag>
                    <span class="record-title">{{ r.faultNo ? '#' + r.faultNo : r.faultType || '故障' }}</span>
                    <span class="record-meta">{{ r.reporter }} · {{ r.reportTime }}</span>
                  </div>
                </template>
                <div class="record-body">
                  <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】详情展示闭环字段----------- -->
                  <div class="kv"><label>工单号</label><span>{{ r.faultNo || '-' }}</span></div>
                  <div class="kv"><label>故障类型</label><span>{{ r.faultType || '-' }}</span></div>
                  <div class="kv"><label>问题描述</label><span>{{ r.description || '-' }}</span></div>
                  <div class="kv"><label>指派工程师</label><span>{{ r.assignee || '未派单' }}</span></div>
                  <div class="kv"><label>受理时间</label><span>{{ r.acceptTime || '-' }}</span></div>
                  <div class="kv"><label>处理人</label><span>{{ r.handler || '暂无' }}</span></div>
                  <div class="kv"><label>完成时间</label><span>{{ r.finishTime || '未完成' }}</span></div>
                  <div class="kv"><label>处理说明</label><span>{{ r.handleRemark || '暂无' }}</span></div>
                  <div class="kv" v-if="r.rating">
                    <label>客户评价</label>
                    <span>{{ '★'.repeat(r.rating) }} {{ r.ratingRemark || '' }}</span>
                  </div>
                  <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】详情展示闭环字段----------- -->
                  <div class="kv" v-if="photoUrls(r.photos).length">
                    <label>现场照片</label>
                    <div class="img-list sm">
                      <a-image-preview-group>
                        <a-image
                          v-for="(url, i) in photoUrls(r.photos)"
                          :key="'fp' + i"
                          :src="url"
                          :width="72"
                          :height="72"
                        />
                      </a-image-preview-group>
                    </div>
                  </div>
                  <div class="kv" v-if="photoUrls(r.handlePhotos).length">
                    <label>处理照片</label>
                    <div class="img-list sm">
                      <a-image-preview-group>
                        <a-image
                          v-for="(url, i) in photoUrls(r.handlePhotos)"
                          :key="'hp' + i"
                          :src="url"
                          :width="72"
                          :height="72"
                        />
                      </a-image-preview-group>
                    </div>
                  </div>
                  <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】PC故障处理按钮权限----------- -->
                  <div class="record-actions">
                    <a-button
                      v-if="r.status !== '已完成'"
                      v-auth="'asset:fault:handle'"
                      type="primary"
                      size="small"
                      @click.stop="goHandleFault(r)"
                    >
                      去处理
                    </a-button>
                    <a-button
                      v-else
                      v-auth="'asset:fault:handle'"
                      type="default"
                      size="small"
                      @click.stop="goHandleFault(r)"
                    >
                      重新激活
                    </a-button>
                  </div>
                  <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】PC故障处理按钮权限----------- -->
                </div>
              </a-collapse-panel>
            </a-collapse>
          </div>
          <div class="empty-box" v-else>暂无故障记录</div>
        </div>

        <div class="section">
          <div class="section-title">服务记录 <em v-if="serviceList.length">{{ serviceList.length }}</em></div>
          <div v-if="serviceList.length" class="record-list">
            <a-collapse v-model:activeKey="serviceActiveKeys" ghost>
              <a-collapse-panel v-for="r in serviceList" :key="r.id">
                <template #header>
                  <div class="record-head">
                    <a-tag :color="r.result === '正常' ? 'green' : 'red'" size="small">{{ r.result || '-' }}</a-tag>
                    <span class="record-title">{{ r.serviceType || '现场检查' }}</span>
                    <span class="record-meta">{{ r.engineer }} · {{ r.serviceTime }}</span>
                  </div>
                </template>
                <div class="record-body">
                  <div class="kv"><label>服务说明</label><span>{{ r.description || '-' }}</span></div>
                  <div class="kv" v-if="photoUrls(r.photos).length">
                    <label>现场照片</label>
                    <div class="img-list sm">
                      <a-image-preview-group>
                        <a-image
                          v-for="(url, i) in photoUrls(r.photos)"
                          :key="'sp' + i"
                          :src="url"
                          :width="72"
                          :height="72"
                        />
                      </a-image-preview-group>
                    </div>
                  </div>
                </div>
              </a-collapse-panel>
            </a-collapse>
          </div>
          <div class="empty-box" v-else>暂无服务记录</div>
        </div>
        <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】PC设备详情看故障/服务记录----------- -->
      </template>
    </a-spin>
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备详情弹窗----------- -->
    <FaultHandleModal @register="registerHandleModal" @success="onFaultHandled" />
  </BasicModal>
</template>

<script lang="ts" setup>
  import { computed, ref } from 'vue';
  import { BasicModal, useModal, useModalInner } from '/@/components/Modal';
  import { Icon } from '/@/components/Icon';
  import { getFileAccessHttpUrl } from '/@/utils/common/compUtils';
  import { getEquipmentById } from '../equipment.api';
  import { listFields } from '../../equipType/type.api';
  import { listFaultByEquip } from '../../fault/fault.api';
  import { listServiceByEquip } from '../../service/service.api';
  import FaultHandleModal from '../../fault/components/FaultHandleModal.vue';

  const emit = defineEmits(['edit', 'qrcode', 'register', 'success']);
  const loading = ref(false);
  const equip = ref<any>(null);
  const fieldDefs = ref<any[]>([]);
  const faultList = ref<any[]>([]);
  const serviceList = ref<any[]>([]);
  const faultActiveKeys = ref<string[]>([]);
  const serviceActiveKeys = ref<string[]>([]);
  const [registerHandleModal, { openModal: openHandleModal }] = useModal();

  const statusColor = computed(() => {
    if (equip.value?.status === '异常') return 'red';
    if (equip.value?.status === '停用') return 'default';
    return 'green';
  });

  const imageList = computed(() => splitUrls(equip.value?.images));
  const drawingList = computed(() =>
    splitUrls(equip.value?.drawings).map((url) => ({
      url,
      name: decodeURIComponent(url.split('/').pop() || url),
    }))
  );

  const paramsMap = computed(() => {
    try {
      return equip.value?.paramsJson ? JSON.parse(equip.value.paramsJson) : {};
    } catch {
      return {};
    }
  });

  const paramRows = computed(() => {
    const map = paramsMap.value || {};
    if (fieldDefs.value.length) {
      return fieldDefs.value.map((f) => ({
        code: f.fieldCode,
        name: f.fieldName || f.fieldCode,
        value: map[f.fieldCode],
      }));
    }
    return Object.keys(map).map((k) => ({ code: k, name: k, value: map[k] }));
  });

  const rawParamsText = computed(() => {
    if (paramRows.value.length) return '';
    return equip.value?.paramsJson || '';
  });

  function splitUrls(val?: string) {
    if (!val) return [] as string[];
    return val
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .map((s) => getFileAccessHttpUrl(s));
  }

  function photoUrls(val?: string) {
    return splitUrls(val);
  }

  function faultStatusColor(s?: string) {
    if (s === '已完成') return 'green';
    if (s === '处理中') return 'blue';
    if (s === '已受理') return 'cyan';
    return 'orange';
  }

  async function loadRecords(equipId?: string) {
    faultList.value = [];
    serviceList.value = [];
    faultActiveKeys.value = [];
    serviceActiveKeys.value = [];
    if (!equipId) return;
    try {
      const [faults, services] = await Promise.all([
        listFaultByEquip({ equipId }),
        listServiceByEquip({ equipId }),
      ]);
      faultList.value = Array.isArray(faults) ? faults : faults?.records || faults?.list || [];
      serviceList.value = Array.isArray(services) ? services : services?.records || services?.list || [];
    } catch {
      faultList.value = [];
      serviceList.value = [];
    }
  }

  const [registerModal, { closeModal }] = useModalInner(async (data) => {
    loading.value = true;
    equip.value = null;
    fieldDefs.value = [];
    try {
      const id = data?.record?.id;
      if (id) {
        const detail = await getEquipmentById({ id });
        equip.value = detail ? { ...data.record, ...detail } : data.record;
      } else {
        equip.value = data?.record || null;
      }
      if (equip.value?.typeId) {
        const fields = await listFields({ typeId: equip.value.typeId });
        fieldDefs.value = Array.isArray(fields) ? fields : fields?.records || fields?.list || [];
      }
      await loadRecords(equip.value?.id);
    } finally {
      loading.value = false;
    }
  });

  function goEdit() {
    const record = equip.value;
    closeModal();
    emit('edit', record);
  }

  function goQrcode() {
    emit('qrcode', equip.value);
  }

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】PC详情去处理故障-----------
  function goHandleFault(record) {
    openHandleModal(true, { record });
  }

  async function onFaultHandled() {
    await loadRecords(equip.value?.id);
    if (equip.value?.id) {
      const detail = await getEquipmentById({ id: equip.value.id });
      if (detail) equip.value = { ...equip.value, ...detail };
    }
    emit('success');
  }
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】PC详情去处理故障-----------
</script>

<style lang="less" scoped>
  .dossier-hero {
    display: flex;
    gap: 16px;
    padding: 16px;
    margin-bottom: 16px;
    border-radius: 8px;
    background: linear-gradient(135deg, #f0fdfa 0%, #f7fafc 100%);
    border: 1px solid #d1fae5;
  }
  .hero-main {
    flex: 1;
    min-width: 0;
  }
  .hero-title {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 8px;
    .name {
      font-size: 18px;
      font-weight: 600;
      color: rgba(0, 0, 0, 0.88);
    }
  }
  .hero-chain {
    margin-bottom: 12px;
    font-size: 12px;
    color: #0f766e;
  }
  .hero-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px 16px;
  }
  .cell {
    display: flex;
    gap: 8px;
    font-size: 13px;
    line-height: 1.5;
    label {
      color: rgba(0, 0, 0, 0.45);
      flex-shrink: 0;
      min-width: 72px;
    }
    span {
      color: rgba(0, 0, 0, 0.85);
      word-break: break-all;
    }
  }
  .hero-actions {
    display: flex;
    flex-direction: column;
    gap: 8px;
    flex-shrink: 0;
  }
  .section {
    margin-bottom: 16px;
  }
  .section-title {
    font-weight: 600;
    margin-bottom: 10px;
    color: rgba(0, 0, 0, 0.85);
    em {
      font-style: normal;
      margin-left: 6px;
      color: #1677ff;
      font-size: 12px;
    }
  }
  .param-table {
    border: 1px solid #f0f0f0;
    border-radius: 6px;
    overflow: hidden;
  }
  .param-row {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    padding: 10px 14px;
    border-bottom: 1px solid #f5f5f5;
    font-size: 13px;
    &:last-child {
      border-bottom: none;
    }
    .k {
      color: rgba(0, 0, 0, 0.45);
    }
    .v {
      color: rgba(0, 0, 0, 0.85);
      text-align: right;
    }
  }
  .img-list {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    &.sm {
      gap: 8px;
    }
  }
  .img-item {
    border-radius: 6px;
    overflow: hidden;
    object-fit: cover;
  }
  .file-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  .file-item {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 8px 12px;
    border-radius: 6px;
    background: #fafafa;
    border: 1px solid #f0f0f0;
    color: #1677ff;
  }
  .empty-box,
  .remark {
    padding: 12px;
    border-radius: 6px;
    background: #fafafa;
    color: rgba(0, 0, 0, 0.45);
    font-size: 13px;
    white-space: pre-wrap;
    line-height: 1.6;
  }
  .remark {
    color: rgba(0, 0, 0, 0.75);
  }
  .record-list {
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    overflow: hidden;
    :deep(.ant-collapse-header) {
      align-items: center !important;
      padding: 10px 14px !important;
    }
    :deep(.ant-collapse-content-box) {
      padding: 0 14px 12px !important;
    }
  }
  .record-head {
    display: flex;
    align-items: center;
    gap: 8px;
    min-width: 0;
    width: 100%;
    padding-right: 8px;
  }
  .record-title {
    font-weight: 500;
    color: rgba(0, 0, 0, 0.85);
  }
  .record-meta {
    margin-left: auto;
    color: rgba(0, 0, 0, 0.45);
    font-size: 12px;
    white-space: nowrap;
  }
  .record-body {
    .kv {
      display: flex;
      gap: 12px;
      padding: 8px 0;
      border-top: 1px solid #f5f5f5;
      font-size: 13px;
      label {
        width: 72px;
        flex-shrink: 0;
        color: rgba(0, 0, 0, 0.45);
      }
      span {
        color: rgba(0, 0, 0, 0.85);
        word-break: break-word;
        white-space: pre-wrap;
      }
    }
    .record-actions {
      padding-top: 12px;
      border-top: 1px solid #f5f5f5;
      margin-top: 4px;
    }
  }
</style>
