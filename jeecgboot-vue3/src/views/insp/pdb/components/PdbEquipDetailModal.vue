<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    title="配电箱档案"
    :width="860"
    :footer="null"
    destroyOnClose
  >
    <a-spin :spinning="loading">
      <template v-if="equip">
        <div class="dossier-hero">
          <div class="hero-main">
            <div class="hero-title">
              <span class="name">{{ equip.equipName }}</span>
              <a-tag :color="statusColor">{{ equip.status || '正常' }}</a-tag>
              <a-tag v-if="equip.pdbGrade" color="blue">{{ equip.pdbGrade }}级</a-tag>
            </div>
            <div class="hero-grid">
              <div class="cell"><label>设备编码</label><span>{{ equip.equipCode }}</span></div>
              <div class="cell"><label>场所类型</label><span>{{ equip.siteType || '-' }}</span></div>
              <div class="cell"><label>安装位置</label><span>{{ equip.location || '-' }}</span></div>
              <div class="cell"><label>责任人</label><span>{{ equip.responsible || '-' }}</span></div>
              <!-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检----------- -->
              <div class="cell"><label>维修联系人</label><span>{{ equip.repairContact || '-' }}</span></div>
              <!-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检----------- -->
              <div class="cell"><label>最近巡检</label><span>{{ equip.lastInspTime || '暂无' }}</span></div>
              <div class="cell"><label>下次巡检</label><span>{{ equip.nextInspDate || '-' }}</span></div>
            </div>
          </div>
          <div class="hero-actions">
            <a-button type="primary" @click="goInspect">
              <Icon icon="ant-design:scan-outlined" />
              开始巡检
            </a-button>
            <a-button @click="goQrcode">
              <Icon icon="ant-design:qrcode-outlined" />
              打印二维码
            </a-button>
          </div>
        </div>

        <div class="section">
          <div class="section-title">技术参数</div>
          <div class="param-grid">
            <div class="cell"><label>电压等级</label><span>{{ equip.voltageLevel || '-' }}</span></div>
            <div class="cell"><label>回路数</label><span>{{ equip.circuitCount ?? '-' }}</span></div>
            <div class="cell"><label>箱体型号</label><span>{{ equip.boxModel || '-' }}</span></div>
            <div class="cell"><label>防护等级</label><span>{{ equip.protectLevel || '-' }}</span></div>
            <div class="cell"><label>巡检周期</label><span>{{ cycleText }}</span></div>
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检----------- -->
            <div class="cell">
              <label>提前提醒</label>
              <span>{{ equip.remindDaysBefore != null ? equip.remindDaysBefore + '天' : '3天' }}</span>
            </div>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检----------- -->
            <div class="cell"><label>箱体级别</label><span>{{ equip.pdbGrade ? equip.pdbGrade + '级配电箱' : '-' }}</span></div>
          </div>
          <pre class="params" v-if="equip.paramsInfo">{{ equip.paramsInfo }}</pre>
        </div>

        <div class="section">
          <div class="section-title">现场照片 <em v-if="imageList.length">{{ imageList.length }}</em></div>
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
          <div class="empty-box" v-else>暂无照片</div>
        </div>

        <div class="section">
          <div class="section-title">制度 / 接线图 <em v-if="drawingList.length">{{ drawingList.length }}</em></div>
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
          <div class="empty-box" v-else>暂无制度文件/接线图</div>
        </div>

        <div class="section" v-if="equip.remark">
          <div class="section-title">备注</div>
          <div class="remark">{{ equip.remark }}</div>
        </div>
      </template>
    </a-spin>
  </BasicModal>
</template>
<script lang="ts" setup>
  import { ref, computed } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { Icon } from '/@/components/Icon';
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
  import { getEquipmentById } from '../pdb.api';
  import { getFileAccessHttpUrl } from '/@/utils/common/compUtils';

  const emit = defineEmits(['inspect', 'qrcode', 'register']);
  const loading = ref(false);
  const equip = ref<any>(null);

  const statusColor = computed(() => {
    if (equip.value?.status === '异常') return 'red';
    if (equip.value?.status === '停用') return 'default';
    return 'green';
  });

  const cycleText = computed(() => {
    const d = equip.value?.inspCycleDays;
    if (!d) return '-';
    if (d === 7) return '每周（7天）';
    if (d === 15) return '每半月（15天）';
    if (d === 30) return '每月（30天）';
    if (d === 90) return '每季（90天）';
    return `${d}天`;
  });

  const imageList = computed(() => splitUrls(equip.value?.images));
  const drawingList = computed(() =>
    splitUrls(equip.value?.drawings).map((url) => ({
      url,
      name: decodeURIComponent(url.split('/').pop() || url),
    }))
  );

  function splitUrls(val?: string) {
    if (!val) return [] as string[];
    return val
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .map((s) => getFileAccessHttpUrl(s));
  }

  const [registerModal, { closeModal }] = useModalInner(async (data) => {
    loading.value = true;
    try {
      if (data?.record?.id) {
        equip.value = (await getEquipmentById({ id: data.record.id })) || data.record;
      } else {
        equip.value = data?.record || null;
      }
    } finally {
      loading.value = false;
    }
  });

  function goInspect() {
    emit('inspect', equip.value);
    closeModal();
  }
  function goQrcode() {
    emit('qrcode', equip.value);
    closeModal();
  }
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
</script>
<style lang="less" scoped>
  .dossier-hero {
    display: flex;
    justify-content: space-between;
    gap: 16px;
    padding: 16px;
    border: 1px solid #ccfbf1;
    border-radius: 6px;
    background: linear-gradient(135deg, #f0fdfa, #eff6ff);
    margin-bottom: 14px;
  }
  .hero-title {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
    .name {
      font-size: 18px;
      font-weight: 600;
      color: #1f1f1f;
    }
  }
  .hero-grid,
  .param-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 10px 16px;
  }
  .cell {
    min-width: 0;
    label {
      display: block;
      font-size: 12px;
      color: #8c8c8c;
      margin-bottom: 2px;
    }
    span {
      display: block;
      color: #262626;
      font-size: 13px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
  .hero-actions {
    display: flex;
    flex-direction: column;
    gap: 8px;
    flex-shrink: 0;
  }
  .section {
    border: 1px solid #f0f0f0;
    border-radius: 6px;
    padding: 14px;
    margin-bottom: 12px;
    background: #fff;
  }
  .section-title {
    font-size: 14px;
    font-weight: 600;
    color: #262626;
    margin-bottom: 10px;
    em {
      font-style: normal;
      margin-left: 6px;
      color: #8c8c8c;
      font-weight: 400;
      font-size: 12px;
    }
  }
  .params,
  .remark {
    margin: 12px 0 0;
    white-space: pre-wrap;
    word-break: break-word;
    background: #fafafa;
    border-radius: 8px;
    padding: 12px;
    font-family: inherit;
    line-height: 1.7;
    color: #434343;
    font-size: 13px;
  }
  .empty-box {
    color: #bfbfbf;
    font-size: 13px;
    padding: 18px 0;
    text-align: center;
    background: #fafafa;
    border-radius: 8px;
  }
  .img-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    :deep(.img-item),
    :deep(.ant-image) {
      border-radius: 8px;
      overflow: hidden;
      border: 1px solid #f0f0f0;
    }
    :deep(.ant-image-img) {
      object-fit: cover;
    }
  }
  .file-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  .file-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 12px;
    border: 1px solid #f0f0f0;
    border-radius: 6px;
    color: var(--j-global-primary-color, #1890ff);
    background: #fafafa;
  }
</style>
