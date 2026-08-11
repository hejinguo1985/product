<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    title="开始巡检"
    @ok="handleSubmit"
    :width="760"
    okText="提交巡检"
    destroyOnClose
  >
    <a-spin :spinning="loading">
      <div v-if="equip" class="insp-wrap">
        <div class="equip-card">
          <div class="equip-top">
            <div>
              <div class="equip-name">{{ equip.equipName }}</div>
              <div class="equip-meta">
                <span>{{ equip.equipCode }}</span>
                <a-divider type="vertical" />
                <span>{{ equip.pdbGrade ? equip.pdbGrade + '级' : '-' }}</span>
                <a-divider type="vertical" />
                <span>{{ equip.location || '-' }}</span>
              </div>
            </div>
            <a-tag color="processing">巡检中</a-tag>
          </div>
          <div class="equip-extra">
            <div class="params">
              <div class="sub-title">配电箱参数</div>
              <div class="pdb-mini">
                <span v-if="equip.pdbGrade">{{ equip.pdbGrade }}级</span>
                <span v-if="equip.siteType">{{ equip.siteType }}</span>
                <span v-if="equip.voltageLevel">{{ equip.voltageLevel }}</span>
                <span v-if="equip.circuitCount != null">回路 {{ equip.circuitCount }}</span>
                <span v-if="equip.boxModel">{{ equip.boxModel }}</span>
                <span v-if="equip.protectLevel">{{ equip.protectLevel }}</span>
                <!-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检----------- -->
                <span v-if="equip.nextInspDate">下次 {{ equip.nextInspDate }}</span>
                <!-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检----------- -->
              </div>
            </div>
            <div class="params" v-if="equip.paramsInfo">
              <div class="sub-title">其他说明</div>
              <pre>{{ equip.paramsInfo }}</pre>
            </div>
            <div class="imgs" v-if="coverImages.length">
              <a-image-preview-group>
                <a-image
                  v-for="(url, idx) in coverImages"
                  :key="idx"
                  :src="url"
                  :width="64"
                  :height="64"
                  class="cover"
                />
              </a-image-preview-group>
            </div>
          </div>
        </div>

        <div class="check-panel">
          <div class="panel-title">作业信息</div>
          <a-form layout="vertical" class="job-form">
            <a-row :gutter="12">
              <a-col :span="12">
                <a-form-item label="巡检类型" required>
                  <a-select v-model:value="inspType" :options="inspTypeOptions" />
                </a-form-item>
              </a-col>
              <a-col :span="12" v-if="needException">
                <a-form-item label="异常类型" required>
                  <a-select
                    v-model:value="exceptionType"
                    allow-clear
                    :options="exceptionOptions"
                    placeholder="请选择异常类型"
                  />
                </a-form-item>
              </a-col>
            </a-row>
          </a-form>
        </div>

        <div class="check-panel">
          <div class="panel-title">检查项 <em>{{ checkItems.length }}</em></div>
          <div v-if="checkItems.length" class="check-list">
            <div v-for="(item, index) in checkItems" :key="item.id" class="check-item">
              <div class="item-head">
                <span class="idx">{{ index + 1 }}</span>
                <span class="label">
                  <i v-if="item.required === 1" class="req">*</i>
                  {{ item.itemName }}
                </span>
              </div>
              <a-radio-group
                v-if="item.itemType === 'radio'"
                v-model:value="answers[item.id]"
                option-type="button"
                button-style="solid"
                :options="(item.options || '正常,异常').split(',').map((t) => ({ label: t, value: t }))"
              />
              <a-textarea
                v-else
                v-model:value="answers[item.id]"
                :rows="2"
                placeholder="请填写说明"
                allow-clear
              />
            </div>
          </div>
          <div class="empty-box" v-else>暂未配置检查项</div>
        </div>

        <div class="extra-panel">
          <div class="field">
            <!-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检----------- -->
            <div class="field-label">
              现场照片（异常必填）
              <em v-if="needPhotos" class="req">*</em>
            </div>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检----------- -->
            <JImageUpload v-model:value="photos" :fileMax="3" bizPath="insp/pdb/record" />
          </div>
          <div class="field">
            <div class="field-label">备注</div>
            <a-textarea v-model:value="remark" :rows="2" placeholder="其他说明" allow-clear />
          </div>
        </div>
      </div>
    </a-spin>
  </BasicModal>
</template>
<script lang="ts" setup>
  import { ref, reactive, computed } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { useMessage } from '/@/hooks/web/useMessage';
  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
  import { getCheckItemsByType, submitInspection } from '../pdb.api';
  import JImageUpload from '/@/components/Form/src/jeecg/components/JImageUpload.vue';
  import { getFileAccessHttpUrl } from '/@/utils/common/compUtils';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const loading = ref(false);
  const equip = ref<any>(null);
  const checkItems = ref<any[]>([]);
  const answers = reactive<Record<string, string>>({});
  const photos = ref('');
  const remark = ref('');
  const inspType = ref('日常巡检');
  const exceptionType = ref<string>();

  const inspTypeOptions = [
    { label: '日常巡检', value: '日常巡检' },
    { label: '定期保养', value: '定期保养' },
    { label: '故障报修', value: '故障报修' },
  ];
  const exceptionOptions = [
    { label: '外观破损', value: '外观破损' },
    { label: '运行异常', value: '运行异常' },
    { label: '渗漏/异响', value: '渗漏/异响' },
    { label: '电气故障', value: '电气故障' },
    { label: '其他', value: '其他' },
  ];

  const coverImages = computed(() => {
    if (!equip.value?.images) return [];
    return equip.value.images
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .slice(0, 4)
      .map((s) => getFileAccessHttpUrl(s));
  });

  const needException = computed(() => {
    if (inspType.value === '故障报修') return true;
    return Object.values(answers).some((v) => v === '异常');
  });

  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  const needPhotos = computed(() => {
    if (inspType.value === '故障报修') return true;
    if (Object.values(answers).some((v) => v === '异常')) return true;
    return checkItems.value.some((it) => it.requirePhoto === 1 && answers[it.id] === '异常');
  });
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    equip.value = data?.record || null;
    checkItems.value = [];
    Object.keys(answers).forEach((k) => delete answers[k]);
    photos.value = '';
    remark.value = '';
    inspType.value = '日常巡检';
    exceptionType.value = undefined;
    if (!equip.value?.id) return;
    loading.value = true;
    try {
      const list = (await getCheckItemsByType()) || [];
      checkItems.value = list;
      list.forEach((it) => {
        answers[it.id] = it.itemType === 'radio' ? '正常' : '';
      });
    } finally {
      loading.value = false;
    }
  });

  async function handleSubmit() {
    if (!checkItems.value.length && inspType.value !== '故障报修') {
      createMessage.warning('暂未配置检查项，请先在「检查项配置」中添加');
      return;
    }
    for (const item of checkItems.value) {
      if (item.required === 1 && !answers[item.id]) {
        createMessage.warning(`请填写：${item.itemName}`);
        return;
      }
    }
    if (needException.value && !exceptionType.value) {
      createMessage.warning('请选择异常类型');
      return;
    }
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    if (needPhotos.value && !photos.value) {
      createMessage.warning('异常或故障报修时请上传现场照片');
      return;
    }
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    try {
      setModalProps({ confirmLoading: true });
      await submitInspection({
        equipId: equip.value.id,
        equipCode: equip.value.equipCode,
        inspType: inspType.value,
        exceptionType: needException.value ? exceptionType.value : undefined,
        remark: remark.value,
        photos: photos.value,
        location: equip.value.location,
        items: checkItems.value.map((it) => ({
          itemId: it.id,
          itemName: it.itemName,
          itemValue: answers[it.id] || '',
        })),
      });
      const tip = needException.value ? '巡检已提交，异常已进入维修跟进' : '巡检提交成功';
      createMessage.success(tip);
      closeModal();
      emit('success');
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
</script>
<style lang="less" scoped>
  .insp-wrap {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  .equip-card,
  .check-panel,
  .extra-panel {
    border: 1px solid #f0f0f0;
    border-radius: 6px;
    padding: 14px;
    background: #fff;
  }
  .equip-card {
    background: #f7f8fa;
    border-color: #eef0f3;
  }
  .equip-top {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 12px;
  }
  .equip-name {
    font-size: 16px;
    font-weight: 600;
    color: #1f1f1f;
  }
  .equip-meta {
    margin-top: 6px;
    color: #8c8c8c;
    font-size: 12px;
  }
  .equip-extra {
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px dashed #e6edf5;
  }
  .sub-title {
    font-size: 12px;
    color: #8c8c8c;
    margin-bottom: 6px;
  }
  .params pre {
    margin: 0;
    white-space: pre-wrap;
    word-break: break-word;
    background: rgba(255, 255, 255, 0.8);
    border-radius: 8px;
    padding: 10px 12px;
    font-family: inherit;
    font-size: 13px;
    max-height: 88px;
    overflow: auto;
    color: #434343;
  }
  .pdb-mini {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    span {
      padding: 2px 8px;
      border-radius: 4px;
      background: #f0fdfa;
      border: 1px solid #ccfbf1;
      color: #0f766e;
      font-size: 12px;
    }
  }
  .imgs {
    margin-top: 10px;
    display: flex;
    gap: 8px;
    :deep(.cover),
    :deep(.ant-image) {
      border-radius: 6px;
      overflow: hidden;
      border: 1px solid #f0f0f0;
    }
    :deep(.ant-image-img) {
      object-fit: cover;
    }
  }
  .panel-title {
    font-size: 14px;
    font-weight: 600;
    margin-bottom: 12px;
    em {
      font-style: normal;
      margin-left: 6px;
      color: #8c8c8c;
      font-size: 12px;
      font-weight: 400;
    }
  }
  .check-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
  .check-item {
    padding: 12px;
    border-radius: 8px;
    background: #fafafa;
    border: 1px solid #f5f5f5;
  }
  .item-head {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 10px;
    .idx {
      width: 20px;
      height: 20px;
      border-radius: 50%;
      background: var(--j-global-primary-color, #1890ff);
      color: #fff;
      font-size: 12px;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
    }
    .label {
      font-weight: 500;
      color: #262626;
    }
    .req {
      color: #ff4d4f;
      margin-right: 2px;
      font-style: normal;
    }
  }
  .empty-box {
    text-align: center;
    color: #bfbfbf;
    padding: 20px 0;
  }
  .field + .field {
    margin-top: 14px;
  }
  .field-label {
    font-size: 13px;
    color: #595959;
    margin-bottom: 8px;
    .req {
      color: #ff4d4f;
      margin-left: 2px;
      font-style: normal;
    }
  }
</style>
