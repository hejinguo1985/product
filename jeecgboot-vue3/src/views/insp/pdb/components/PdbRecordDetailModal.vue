<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    title="巡检详情"
    :width="720"
    :footer="null"
    destroyOnClose
  >
    <a-spin :spinning="loading">
      <div v-if="detail" class="insp-modal-body">
        <div class="section-card hero">
          <div class="hero-title">
            <span>{{ detail.record?.equipName }}</span>
            <a-tag :color="detail.record?.result === '正常' ? 'green' : 'red'">
              {{ detail.record?.result || '-' }}
            </a-tag>
          </div>
          <a-descriptions :column="2" size="small" class="desc">
            <a-descriptions-item label="设备编码">{{ detail.record?.equipCode }}</a-descriptions-item>
            <a-descriptions-item label="巡检类型">{{ detail.record?.inspType || '日常巡检' }}</a-descriptions-item>
            <a-descriptions-item label="异常类型">{{ detail.record?.exceptionType || '-' }}</a-descriptions-item>
            <a-descriptions-item label="巡检人">{{ detail.record?.inspector || '-' }}</a-descriptions-item>
            <a-descriptions-item label="巡检时间" :span="2">{{ detail.record?.inspTime || '-' }}</a-descriptions-item>
            <a-descriptions-item label="备注" :span="2">{{ detail.record?.remark || '-' }}</a-descriptions-item>
          </a-descriptions>
        </div>

        <div class="section-card" v-if="photos.length">
          <div class="section-title">现场照片 <em>{{ photos.length }}</em></div>
          <div class="detail-photos">
            <a-image-preview-group>
              <a-image v-for="(url, i) in photos" :key="i" :src="url" :width="88" :height="88" />
            </a-image-preview-group>
          </div>
        </div>

        <div class="section-card">
          <div class="section-title">检查项 <em>{{ (detail.items || []).length }}</em></div>
          <a-list size="small" :data-source="detail.items || []" bordered v-if="(detail.items || []).length">
            <template #renderItem="{ item }">
              <a-list-item>
                <div class="check-row">
                  <span>{{ item.itemName }}</span>
                  <a-tag :color="item.itemValue === '异常' ? 'red' : 'green'">{{ item.itemValue || '-' }}</a-tag>
                </div>
              </a-list-item>
            </template>
          </a-list>
          <div class="empty-tip" v-else>无检查项明细</div>
        </div>
      </div>
    </a-spin>
  </BasicModal>
</template>

<script lang="ts" setup>
  import { ref, computed } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
  import { getRecordDetail } from '../pdb.api';
  import { getFileAccessHttpUrl } from '/@/utils/common/compUtils';

  const loading = ref(false);
  const detail = ref<any>(null);

  const photos = computed(() => {
    const raw = detail.value?.record?.photos;
    if (!raw) return [] as string[];
    return String(raw)
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .map((s) => getFileAccessHttpUrl(s));
  });

  const [registerModal] = useModalInner(async (data) => {
    detail.value = null;
    if (!data?.id) return;
    loading.value = true;
    try {
      detail.value = await getRecordDetail({ id: data.id });
    } finally {
      loading.value = false;
    }
  });
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
</script>

<style lang="less" scoped>
  @import './insp-modal.less';

  .hero {
    background: #fafafa;
  }
  .hero-title {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
    font-size: 16px;
    font-weight: 600;
    color: rgba(0, 0, 0, 0.88);
  }
  .desc {
    :deep(.ant-descriptions-item-label) {
      color: rgba(0, 0, 0, 0.45);
    }
  }
  .empty-tip {
    text-align: center;
    color: rgba(0, 0, 0, 0.25);
    padding: 16px 0;
  }
</style>
