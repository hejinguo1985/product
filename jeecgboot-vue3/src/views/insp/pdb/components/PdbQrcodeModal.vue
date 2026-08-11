<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    title="打印配电箱二维码"
    :width="880"
    :minHeight="560"
    destroyOnClose
  >
    <template #footer>
      <a-space>
        <a-button @click="closeModal">取消</a-button>
        <a-button type="primary" @click="handlePrint">
          <Icon icon="ant-design:printer-outlined" />
          打印标签
        </a-button>
      </a-space>
    </template>

    <div v-if="equip" class="qr-layout">
      <div class="qr-side">
        <div class="equip-brief">
          <div class="brief-name">{{ equip.equipName }}</div>
          <div class="brief-meta">
            <span>{{ equip.equipCode }}</span>
            <a-divider type="vertical" />
            <span>{{ gradeSiteText }}</span>
            <a-divider type="vertical" v-if="equip.location" />
            <span v-if="equip.location">{{ equip.location }}</span>
          </div>
        </div>

        <div class="block">
          <div class="block-title">码内容</div>
          <a-radio-group v-model:value="contentType" button-style="solid" class="content-type">
            <a-radio-button value="h5">H5链接（微信扫码查看）</a-radio-button>
            <a-radio-button value="code">设备编码（系统内扫码）</a-radio-button>
          </a-radio-group>
          <div class="content-tip" v-if="contentType === 'h5'">
            <div>微信扫码打开手机页；未登录会先登录，登录后自动回到本页继续巡检。</div>
            <div class="link-row">
              <span class="link" :title="qrValue">{{ qrValue }}</span>
              <a-button type="link" size="small" @click="copyLink">复制链接</a-button>
            </div>
            <div class="warn-note">手机需能访问该地址；本机 localhost 请改为局域网 IP 或已部署域名后再扫码。</div>
          </div>
          <div class="content-tip" v-else>二维码内容为设备编码，在系统「扫码巡检」中识别。</div>
        </div>

        <div class="block">
          <div class="block-title">标签样式</div>
          <div class="tpl-grid">
            <div
              v-for="tpl in templates"
              :key="tpl.key"
              class="tpl-item"
              :class="{ active: templateKey === tpl.key }"
              @click="templateKey = tpl.key"
            >
              <div class="tpl-thumb" :class="'thumb-' + tpl.key">
                <i class="t-bar" v-if="tpl.hasBar"></i>
                <i class="t-qr"></i>
                <i class="t-line"></i>
                <i class="t-line short"></i>
              </div>
              <div class="tpl-name">{{ tpl.name }}</div>
            </div>
          </div>
        </div>

        <div class="block">
          <div class="block-title">尺寸与颜色</div>
          <div class="field-row">
            <div class="field">
              <label>规格</label>
              <a-select
                v-model:value="presetKey"
                :options="presetOptions"
                style="width: 100%"
                @change="onPresetChange"
              />
            </div>
          </div>
          <div class="field-row two">
            <div class="field">
              <label>宽 (mm)</label>
              <a-input-number v-model:value="labelW" :min="20" :max="200" style="width: 100%" />
            </div>
            <div class="field">
              <label>高 (mm)</label>
              <a-input-number v-model:value="labelH" :min="20" :max="200" style="width: 100%" />
            </div>
          </div>
          <div class="field-row" v-if="showColorPicker">
            <div class="field color-field">
              <label>主题色</label>
              <div class="color-wrap">
                <input v-model="themeColor" type="color" />
                <span>{{ themeColor }}</span>
              </div>
            </div>
          </div>
          <div class="tip">打印内容即为右侧预览标签；建议选择对应标签纸尺寸。</div>
        </div>
      </div>

      <div class="qr-preview">
        <div class="preview-head">
          <span>预览</span>
          <span class="size-tag">{{ labelW }} × {{ labelH }} mm</span>
        </div>
        <div class="preview-stage">
          <div
            id="insp-pdb-qr-print-area"
            class="label-card"
            :class="'style-' + templateKey"
            :style="labelStyle"
            :key="contentType + '-' + templateKey + '-' + qrValue"
          >
            <template v-if="templateKey === 'simple'">
              <div class="label-name" :style="{ fontSize: nameFontSize }">{{ equip.equipName }}</div>
              <QrCode :value="qrValue" :width="qrPx" />
              <div class="label-code" :style="{ fontSize: codeFontSize }">{{ equip.equipCode }}</div>
              <div class="label-loc" :style="{ fontSize: metaFontSize }" v-if="showMeta">{{ equip.location || '' }}</div>
            </template>

            <template v-else-if="templateKey === 'split'">
              <div class="split-left">
                <div class="label-name" :style="{ fontSize: nameFontSize }">{{ equip.equipName }}</div>
                <div class="kv" :style="{ fontSize: metaFontSize }"><em>编码</em>{{ equip.equipCode }}</div>
                <div class="kv" :style="{ fontSize: metaFontSize }"><em>级别</em>{{ equip.pdbGrade ? equip.pdbGrade + '级' : '-' }}</div>
                <div class="kv" :style="{ fontSize: metaFontSize }"><em>场所</em>{{ equip.siteType || '-' }}</div>
                <div class="kv" :style="{ fontSize: metaFontSize }" v-if="showMeta"><em>位置</em>{{ equip.location || '-' }}</div>
              </div>
              <div class="split-right">
                <QrCode :value="qrValue" :width="qrPxSplit" />
              </div>
            </template>

            <template v-else-if="templateKey === 'badge'">
              <div class="badge-header" :style="{ background: themeColor }">配电箱铭牌</div>
              <div class="badge-body">
                <div class="badge-info">
                  <div class="label-name" :style="{ fontSize: nameFontSize }">{{ equip.equipName }}</div>
                  <div class="kv" :style="{ fontSize: metaFontSize }"><em>编码</em>{{ equip.equipCode }}</div>
                  <div class="kv" :style="{ fontSize: metaFontSize }"><em>级别</em>{{ equip.pdbGrade ? equip.pdbGrade + '级' : '-' }}</div>
                  <div class="kv" :style="{ fontSize: metaFontSize }"><em>场所</em>{{ equip.siteType || '-' }}</div>
                  <div class="kv" :style="{ fontSize: metaFontSize }" v-if="showMeta"><em>位置</em>{{ equip.location || '-' }}</div>
                  <div class="kv" :style="{ fontSize: metaFontSize }" v-if="equip.responsible"><em>责任人</em>{{ equip.responsible }}</div>
                </div>
                <div class="badge-qr">
                  <QrCode :value="qrValue" :width="qrPxSplit" />
                </div>
              </div>
            </template>

            <template v-else-if="templateKey === 'warn'">
              <div class="warn-header" :style="{ background: themeColor }">配电箱巡检码</div>
              <div class="warn-body">
                <QrCode :value="qrValue" :width="qrPx" />
                <div class="warn-text">
                  <div class="label-name" :style="{ fontSize: nameFontSize }">{{ equip.equipName }}</div>
                  <div class="label-code" :style="{ fontSize: codeFontSize }">{{ equip.equipCode }}</div>
                  <div class="label-loc" :style="{ fontSize: metaFontSize }" v-if="showMeta">{{ equip.location || '' }}</div>
                  <div class="scan-tip" :style="{ fontSize: metaFontSize }">扫码查看档案 / 开始巡检</div>
                </div>
              </div>
            </template>

            <template v-else-if="templateKey === 'card'">
              <div class="card-inner" :style="{ borderColor: themeColor }">
                <div class="card-tag" :style="{ background: themeColor }">{{ equip.pdbGrade ? equip.pdbGrade + '级' : '配电箱' }}</div>
                <QrCode :value="qrValue" :width="qrPx" />
                <div class="label-name" :style="{ fontSize: nameFontSize }">{{ equip.equipName }}</div>
                <div class="label-code" :style="{ fontSize: codeFontSize }">{{ equip.equipCode }}</div>
                <div class="label-loc" :style="{ fontSize: metaFontSize }" v-if="showMeta">{{ equip.location || '' }}</div>
              </div>
            </template>

            <template v-else>
              <div class="label-qr"><QrCode :value="qrValue" :width="qrPxLarge" /></div>
              <div class="label-code" :style="{ fontSize: codeFontSize }">{{ equip.equipCode }}</div>
            </template>
          </div>
        </div>
      </div>
    </div>
  </BasicModal>
</template>

<script lang="ts" setup>
  import { ref, computed } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { Icon } from '/@/components/Icon';
  import { QrCode } from '/@/components/Qrcode/index';
  import { printLabelArea } from '/@/views/insp/utils/printLabel';
  import { useUserStore } from '/@/store/modules/user';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { copyTextToClipboard } from '/@/hooks/web/useCopyToClipboard';

  const MM2PX = 3.78;
  const userStore = useUserStore();
  const { createMessage } = useMessage();

  const templates = [
    { key: 'simple', name: '简约竖版', hasBar: false },
    { key: 'split', name: '左右分栏', hasBar: false },
    { key: 'badge', name: '设备铭牌', hasBar: true },
    { key: 'warn', name: '巡检标牌', hasBar: true },
    { key: 'card', name: '圆角卡片', hasBar: false },
    { key: 'plain', name: '纯码简洁', hasBar: false },
  ];

  const presets = [
    { key: '40x30', label: '40×30mm 小标签', w: 40, h: 30 },
    { key: '50x30', label: '50×30mm', w: 50, h: 30 },
    { key: '50x50', label: '50×50mm 方形', w: 50, h: 50 },
    { key: '60x40', label: '60×40mm 常用', w: 60, h: 40 },
    { key: '70x50', label: '70×50mm', w: 70, h: 50 },
    { key: '80x60', label: '80×60mm 大标签', w: 80, h: 60 },
    { key: '100x70', label: '100×70mm 铭牌', w: 100, h: 70 },
    { key: 'custom', label: '自定义尺寸', w: 70, h: 50 },
  ];

  const equip = ref<any>(null);
  const contentType = ref<'h5' | 'code'>('h5');
  const templateKey = ref('badge');
  const presetKey = ref('70x50');
  const labelW = ref(70);
  const labelH = ref(50);
  const themeColor = ref('#1890ff');
  const presetOptions = presets.map((p) => ({ label: p.label, value: p.key }));

  const showColorPicker = computed(() => ['badge', 'warn', 'card'].includes(templateKey.value));

  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
  const gradeSiteText = computed(() => {
    const parts: string[] = [];
    if (equip.value?.pdbGrade) parts.push(equip.value.pdbGrade + '级');
    if (equip.value?.siteType) parts.push(equip.value.siteType);
    return parts.join(' · ') || '配电箱';
  });

  const qrValue = computed(() => {
    const code = equip.value?.equipCode;
    if (!code) return '';
    if (contentType.value === 'code') return code;
    const tenantId = userStore.getTenant ?? '';
    const publicPath = String(import.meta.env.VITE_PUBLIC_PATH || '/').replace(/\/$/, '');
    const base = `${window.location.origin}${publicPath}`;
    const qs = new URLSearchParams({ code: String(code) });
    if (tenantId !== '' && tenantId !== null && tenantId !== undefined) {
      qs.set('tenantId', String(tenantId));
    }
    return `${base}/insp-h5/pdb?${qs.toString()}`;
  });
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------

  const [registerModal, { closeModal }] = useModalInner(async (data) => {
    equip.value = data?.record || null;
    contentType.value = 'h5';
    templateKey.value = 'badge';
    presetKey.value = '70x50';
    labelW.value = 70;
    labelH.value = 50;
    const cssPrimary =
      getComputedStyle(document.documentElement).getPropertyValue('--j-global-primary-color').trim() || '#1890ff';
    themeColor.value = cssPrimary;
  });

  function onPresetChange(key: string) {
    const p = presets.find((i) => i.key === key);
    if (p && key !== 'custom') {
      labelW.value = p.w;
      labelH.value = p.h;
    }
  }

  function copyLink() {
    if (!qrValue.value) return;
    const ok = copyTextToClipboard(qrValue.value);
    if (ok) createMessage.success('链接已复制');
    else createMessage.error('复制失败');
  }

  const labelStyle = computed(() => ({
    width: `${labelW.value * MM2PX}px`,
    height: `${labelH.value * MM2PX}px`,
  }));

  const qrPx = computed(() => {
    const minSide = Math.min(labelW.value, labelH.value);
    return Math.max(56, Math.floor(minSide * MM2PX * 0.48));
  });
  const qrPxSplit = computed(() => Math.max(52, Math.floor(labelH.value * MM2PX * 0.58)));
  const qrPxLarge = computed(() => {
    const minSide = Math.min(labelW.value, labelH.value);
    return Math.max(70, Math.floor(minSide * MM2PX * 0.68));
  });

  const showMeta = computed(() => labelH.value >= 36);
  const nameFontSize = computed(() => (labelW.value >= 70 ? '14px' : labelW.value >= 50 ? '12px' : '11px'));
  const codeFontSize = computed(() => (labelW.value >= 60 ? '11px' : '10px'));
  const metaFontSize = computed(() => (labelW.value >= 70 ? '11px' : '10px'));

  function handlePrint() {
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】打印仅输出预览铭牌-----------
    printLabelArea('insp-pdb-qr-print-area');
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】打印仅输出预览铭牌-----------
  }
</script>

<style lang="less" scoped>
  .qr-layout {
    display: grid;
    grid-template-columns: 340px 1fr;
    gap: 16px;
    min-height: 480px;
  }

  .qr-side {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .equip-brief {
    padding: 12px 14px;
    background: #f7f8fa;
    border: 1px solid #eef0f3;
    border-radius: 6px;
    .brief-name {
      font-size: 15px;
      font-weight: 600;
      color: #1f1f1f;
      line-height: 1.4;
    }
    .brief-meta {
      margin-top: 6px;
      color: #8c8c8c;
      font-size: 12px;
      display: flex;
      align-items: center;
      flex-wrap: wrap;
      gap: 2px;
    }
  }

  .block {
    padding: 12px;
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    background: #fff;
  }
  .block-title {
    font-size: 13px;
    font-weight: 600;
    color: rgba(0, 0, 0, 0.88);
    margin-bottom: 10px;
  }

  .content-type {
    width: 100%;
    display: flex;
    :deep(.ant-radio-button-wrapper) {
      flex: 1;
      text-align: center;
      font-size: 12px;
      padding-inline: 4px;
    }
  }
  .content-tip {
    margin-top: 10px;
    padding: 8px 10px;
    background: #fafafa;
    border-radius: 6px;
    border: 1px solid #f0f0f0;
    color: rgba(0, 0, 0, 0.45);
    font-size: 12px;
    line-height: 1.6;
  }
  .link-row {
    display: flex;
    align-items: flex-start;
    gap: 4px;
    margin-top: 4px;
  }
  .link {
    flex: 1;
    color: var(--j-global-primary-color, #1890ff);
    word-break: break-all;
    font-size: 11px;
    line-height: 1.5;
  }
  .warn-note {
    margin-top: 6px;
    color: #d48806;
    font-size: 11px;
  }

  .tpl-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
  }
  .tpl-item {
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    padding: 8px 6px;
    text-align: center;
    cursor: pointer;
    transition: border-color 0.15s, box-shadow 0.15s;
    background: #fafafa;
    &:hover {
      border-color: var(--j-global-primary-color, #1890ff);
      background: #fff;
    }
    &.active {
      border-color: var(--j-global-primary-color, #1890ff);
      background: #fff;
      box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.12);
      .tpl-name {
        color: var(--j-global-primary-color, #1890ff);
        font-weight: 600;
      }
    }
  }
  .tpl-thumb {
    height: 42px;
    border-radius: 4px;
    background: #fff;
    border: 1px solid #eee;
    position: relative;
    overflow: hidden;
    margin-bottom: 6px;
    i {
      display: block;
      position: absolute;
    }
    .t-qr {
      width: 14px;
      height: 14px;
      background: #262626;
      left: 50%;
      top: 44%;
      transform: translate(-50%, -50%);
    }
    .t-line {
      left: 18%;
      right: 18%;
      height: 2px;
      background: #d9d9d9;
      bottom: 8px;
      &.short {
        bottom: 4px;
        left: 28%;
        right: 28%;
      }
    }
    &.thumb-split {
      .t-qr {
        left: 74%;
        top: 50%;
      }
      .t-line {
        left: 8%;
        right: 42%;
        bottom: 22px;
      }
      .t-line.short {
        bottom: 14px;
        left: 8%;
        right: 48%;
      }
    }
    &.thumb-badge,
    &.thumb-warn {
      .t-bar {
        top: 0;
        left: 0;
        right: 0;
        height: 8px;
        background: var(--j-global-primary-color, #1890ff);
      }
      .t-qr {
        left: 74%;
        top: 58%;
      }
      .t-line {
        left: 8%;
        right: 42%;
        bottom: 14px;
      }
      .t-line.short {
        bottom: 8px;
        left: 8%;
        right: 48%;
      }
    }
    &.thumb-card {
      border-radius: 8px;
      .t-qr {
        top: 40%;
      }
    }
    &.thumb-plain {
      .t-line {
        display: none;
      }
      .t-line.short {
        display: block;
        bottom: 5px;
      }
      .t-qr {
        width: 20px;
        height: 20px;
        top: 44%;
      }
    }
  }
  .tpl-name {
    font-size: 12px;
    color: #595959;
    line-height: 1.2;
  }

  .field-row {
    margin-bottom: 10px;
    &.two {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 10px;
    }
  }
  .field {
    label {
      display: block;
      font-size: 12px;
      color: #8c8c8c;
      margin-bottom: 4px;
    }
  }
  .color-wrap {
    display: flex;
    align-items: center;
    gap: 10px;
    height: 32px;
    padding: 0 10px;
    border: 1px solid #d9d9d9;
    border-radius: 6px;
    background: #fff;
    input {
      width: 22px;
      height: 22px;
      padding: 0;
      border: none;
      background: transparent;
      cursor: pointer;
    }
    span {
      font-size: 12px;
      color: #595959;
      text-transform: uppercase;
    }
  }
  .tip {
    font-size: 12px;
    color: #bfbfbf;
    line-height: 1.5;
  }

  .qr-preview {
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    background: #fff;
    display: flex;
    flex-direction: column;
    min-height: 100%;
    overflow: hidden;
  }
  .preview-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 14px;
    border-bottom: 1px solid #f0f0f0;
    font-size: 13px;
    font-weight: 600;
    color: #262626;
    .size-tag {
      font-weight: 400;
      color: #8c8c8c;
      font-size: 12px;
      background: #f5f5f5;
      padding: 2px 8px;
      border-radius: 10px;
    }
  }
  .preview-stage {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 24px;
    background:
      linear-gradient(45deg, #f3f3f3 25%, transparent 25%) 0 0 / 16px 16px,
      linear-gradient(-45deg, #f3f3f3 25%, transparent 25%) 0 8px / 16px 16px,
      linear-gradient(45deg, transparent 75%, #f3f3f3 75%) 0 8px / 16px 16px,
      linear-gradient(-45deg, transparent 75%, #f3f3f3 75%) 8px 0 / 16px 16px;
    background-color: #fafafa;
  }

  .label-card {
    background: #fff;
    border: 1px solid #e5e5e5;
    box-sizing: border-box;
    padding: 8px;
    overflow: hidden;
    color: #1f1f1f;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  }
  .label-name {
    font-weight: 700;
    line-height: 1.25;
    max-width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  .label-qr {
    margin: 4px 0;
    display: flex;
    justify-content: center;
  }
  .label-code,
  .label-loc {
    line-height: 1.25;
    color: #434343;
    max-width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  .kv {
    line-height: 1.4;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    em {
      font-style: normal;
      color: #8c8c8c;
      margin-right: 6px;
    }
  }

  .style-simple {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;
  }
  .style-split {
    display: flex;
    align-items: center;
    gap: 8px;
    .split-left {
      flex: 1;
      min-width: 0;
      text-align: left;
    }
    .split-right {
      flex-shrink: 0;
    }
  }
  .style-badge {
    padding: 0;
    display: flex;
    flex-direction: column;
    .badge-header {
      color: #fff;
      text-align: center;
      font-weight: 700;
      font-size: 12px;
      padding: 5px 0;
      letter-spacing: 2px;
    }
    .badge-body {
      flex: 1;
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 8px;
    }
    .badge-info {
      flex: 1;
      min-width: 0;
      text-align: left;
    }
    .badge-qr {
      flex-shrink: 0;
    }
  }
  .style-warn {
    padding: 0;
    display: flex;
    flex-direction: column;
    .warn-header {
      color: #fff;
      text-align: center;
      font-weight: 700;
      font-size: 12px;
      padding: 5px 0;
    }
    .warn-body {
      flex: 1;
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 8px;
    }
    .warn-text {
      flex: 1;
      min-width: 0;
      text-align: left;
    }
    .scan-tip {
      margin-top: 4px;
      color: #8c8c8c;
    }
  }
  .style-card {
    padding: 4px;
    .card-inner {
      height: 100%;
      border: 2px solid var(--j-global-primary-color, #1890ff);
      border-radius: 10px;
      box-sizing: border-box;
      padding: 8px 6px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      text-align: center;
      position: relative;
    }
    .card-tag {
      position: absolute;
      top: 0;
      right: 0;
      color: #fff;
      font-size: 10px;
      padding: 1px 8px;
      border-radius: 0 8px 0 8px;
      max-width: 50%;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
  .style-plain {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;
  }
</style>

<style lang="less">
  @media print {
    /* update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】打印去掉浏览器页眉页脚边距----------- */
    @page {
      margin: 0;
    }
    /* update-end---author:hejg ---date:2026-08-12 for：【设备巡检】打印去掉浏览器页眉页脚边距----------- */
    body * {
      visibility: hidden !important;
    }
    #insp-pdb-qr-print-area,
    #insp-pdb-qr-print-area * {
      visibility: visible !important;
    }
    #insp-pdb-qr-print-area {
      position: absolute;
      left: 0;
      top: 0;
      border: none !important;
      margin: 0 !important;
      box-shadow: none !important;
    }
  }
</style>
