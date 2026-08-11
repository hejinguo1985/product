<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    title="设备档案"
    :width="820"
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
            </div>
            <div class="hero-grid">
              <div class="cell"><label>设备编码</label><span>{{ equip.equipCode }}</span></div>
              <div class="cell"><label>设备类型</label><span>{{ equip.typeName || '-' }}</span></div>
              <div class="cell"><label>安装位置</label><span>{{ equip.location || '-' }}</span></div>
              <div class="cell"><label>责任人</label><span>{{ equip.responsible || '-' }}</span></div>
              <div class="cell"><label>最近巡检</label><span>{{ equip.lastInspTime || '暂无' }}</span></div>
              <div class="cell"><label>巡检结果</label><span>{{ equip.lastInspResult || '-' }}</span></div>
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
          <div class="section-title">参数信息</div>
          <pre class="params" v-if="equip.paramsInfo">{{ equip.paramsInfo }}</pre>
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
          <div class="section-title">制度文件 / 图纸 <em v-if="drawingList.length">{{ drawingList.length }}</em></div>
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
          <div class="empty-box" v-else>暂无制度文件/图纸（可在编辑设备时上传巡检标准、保养规程等）</div>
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
  import { getEquipmentById } from '../insp.api';
  import { getFileAccessHttpUrl } from '/@/utils/common/compUtils';

  const emit = defineEmits(['inspect', 'qrcode', 'register']);
  const loading = ref(false);
  const equip = ref<any>(null);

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
</script>
<style lang="less" scoped>
  .dossier-hero {
    display: flex;
    justify-content: space-between;
    gap: 16px;
    padding: 16px;
    border: 1px solid #eef0f3;
    border-radius: 6px;
    background: #f7f8fa;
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
  .hero-grid {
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
    margin: 0;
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
    transition: all 0.15s;
    &:hover {
      background: #f7f8fa;
      border-color: #d9d9d9;
    }
  }
</style>
