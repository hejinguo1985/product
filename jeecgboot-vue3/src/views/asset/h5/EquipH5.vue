<template>
  <div class="asset-h5" v-if="!loading">
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】H5扫码页----------- -->
    <template v-if="equip">
      <header class="hero">
        <div class="hero-inner">
          <div class="hero-badge">一物一码 · 出厂设备</div>
          <h1 class="hero-name">{{ equip.equipName }}</h1>
          <div class="hero-meta">
            <span class="pill" :class="statusPillClass">{{ equip.status || '正常' }}</span>
            <span class="pill ghost" v-if="equip.typeName">{{ equip.typeName }}</span>
          </div>
          <div class="hero-code">{{ equip.equipCode }}</div>
        </div>
      </header>

      <nav class="tab-bar" role="tablist" v-if="visibleTabs.length > 1">
        <div class="tab-track">
          <button
            v-for="t in visibleTabs"
            :key="t.key"
            type="button"
            class="tab"
            role="tab"
            :class="{ active: activeTab === t.key, locked: t.needLogin && !isLoggedIn }"
            :aria-selected="activeTab === t.key"
            @click="onTabClick(t)"
          >
            {{ t.label }}
          </button>
        </div>
      </nav>
      <div class="guest-tip" v-if="!isLoggedIn">当前为访客模式，仅可查看设备基础信息；登录后可申报、服务与处理工单</div>

      <main class="content">
        <!-- 档案 -->
        <section v-show="activeTab === 'archive'" class="pane">
          <div class="card">
            <div class="card-title">基础信息</div>
            <div class="kv">
              <div class="row"><span>型号</span><b>{{ equip.typeName || '-' }}</b></div>
              <div class="row"><span>序列号</span><b>{{ equip.serialNo || '-' }}</b></div>
              <div class="row"><span>规格</span><b>{{ equip.modelSpec || '-' }}</b></div>
              <div class="row" v-if="isLoggedIn"><span>客户</span><b>{{ equip.customerName || '-' }}</b></div>
              <div class="row" v-if="isLoggedIn"><span>项目</span><b>{{ equip.projectName || '-' }}</b></div>
              <div class="row"><span>位置</span><b>{{ equip.location || '-' }}</b></div>
              <div class="row" v-if="isLoggedIn"><span>最近服务</span><b>{{ equip.lastServiceTime || '暂无' }}</b></div>
            </div>
          </div>

          <div class="card" v-if="displayParams.length">
            <div class="card-title">技术参数</div>
            <div class="kv">
              <div class="row" v-for="p in displayParams" :key="p.fieldCode">
                <span>{{ p.fieldName }}</span>
                <b>{{ p.value ?? '-' }}</b>
              </div>
            </div>
          </div>

          <div class="card" v-if="isLoggedIn && equip.remark">
            <div class="card-title">备注</div>
            <p class="text-block">{{ equip.remark }}</p>
          </div>

          <div class="card" v-if="images.length">
            <div class="card-title">设备图片</div>
            <div class="imgs">
              <a-image-preview-group>
                <a-image v-for="(url, i) in images" :key="i" :src="url" :width="imgSize" :height="imgSize" />
              </a-image-preview-group>
            </div>
          </div>

          <div class="card" v-if="isLoggedIn && canViewDrawing && drawings.length">
            <div class="card-title">图纸资料</div>
            <a v-for="(f, i) in drawings" :key="i" class="file" :href="f.url" target="_blank" rel="noopener">
              <i class="dot" />
              <span>{{ f.name }}</span>
            </a>
          </div>
        </section>

        <!-- 故障申报 -->
        <section v-show="activeTab === 'fault'" class="pane pane-form">
          <div class="card">
            <div class="card-title">故障申报</div>
            <div class="field">
              <label>故障类型 <em>*</em></label>
              <div class="chip-group">
                <button
                  v-for="opt in faultTypeOptions"
                  :key="opt.value"
                  type="button"
                  class="chip"
                  :class="{ active: faultForm.faultType === opt.value }"
                  @click="faultForm.faultType = opt.value"
                >
                  {{ opt.label }}
                </button>
              </div>
            </div>
            <div class="field">
              <label>问题描述 <em>*</em></label>
              <a-textarea
                v-model:value="faultForm.description"
                :rows="3"
                placeholder="请描述故障现象"
                allow-clear
              />
            </div>
            <div class="field">
              <label>现场照片 <em>*</em></label>
              <div class="photo-picker">
                <div class="photo-list">
                  <div v-for="(src, i) in faultPhotos" :key="'f' + i" class="photo-item">
                    <img :src="src" alt="photo" />
                    <button type="button" class="rm" aria-label="删除" @click="removePhoto('fault', i)">×</button>
                  </div>
                  <label v-if="faultPhotos.length < 4" class="photo-add">
                    <input type="file" accept="image/*" capture="environment" @change="(e) => onPickPhoto(e, 'fault')" />
                    <span class="plus">+</span>
                    <span class="tip">拍照</span>
                  </label>
                </div>
              </div>
            </div>
          </div>
        </section>

        <!-- 现场服务 -->
        <section v-show="activeTab === 'service'" class="pane pane-form">
          <div class="card">
            <div class="card-title">现场服务记录</div>
            <div class="field">
              <label>服务类型 <em>*</em></label>
              <div class="chip-group dual">
                <button
                  type="button"
                  class="chip"
                  :class="{ active: serviceForm.serviceType === '现场检查' }"
                  @click="serviceForm.serviceType = '现场检查'"
                >
                  现场检查
                </button>
                <button
                  type="button"
                  class="chip"
                  :class="{ active: serviceForm.serviceType === '维修保养' }"
                  @click="serviceForm.serviceType = '维修保养'"
                >
                  维修保养
                </button>
              </div>
            </div>
            <div class="field">
              <label>结果 <em>*</em></label>
              <div class="chip-group dual">
                <button
                  type="button"
                  class="chip"
                  :class="{ active: serviceForm.result === '正常', ok: serviceForm.result === '正常' }"
                  @click="serviceForm.result = '正常'"
                >
                  正常
                </button>
                <button
                  type="button"
                  class="chip"
                  :class="{ active: serviceForm.result === '异常', bad: serviceForm.result === '异常' }"
                  @click="serviceForm.result = '异常'"
                >
                  异常
                </button>
              </div>
            </div>
            <div class="field">
              <label>服务说明</label>
              <a-textarea
                v-model:value="serviceForm.description"
                :rows="3"
                placeholder="检查/保养内容"
                allow-clear
              />
            </div>
            <div class="field">
              <label>现场照片</label>
              <div class="photo-picker">
                <div class="photo-list">
                  <div v-for="(src, i) in servicePhotos" :key="'s' + i" class="photo-item">
                    <img :src="src" alt="photo" />
                    <button type="button" class="rm" aria-label="删除" @click="removePhoto('service', i)">×</button>
                  </div>
                  <label v-if="servicePhotos.length < 4" class="photo-add">
                    <input
                      type="file"
                      accept="image/*"
                      capture="environment"
                      @change="(e) => onPickPhoto(e, 'service')"
                    />
                    <span class="plus">+</span>
                    <span class="tip">拍照</span>
                  </label>
                </div>
              </div>
            </div>
          </div>
        </section>

        <!-- 工单进度 -->
        <section v-show="activeTab === 'progress'" class="pane">
          <div class="staff-tip" v-if="isStaff">
            点击下方故障工单进入详情，可在「处理」区域更新状态、填写说明并保存。
          </div>
          <div class="card">
            <div class="card-title">
              故障工单
              <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】未完成角标勿写待处理----------- -->
              <em v-if="isStaff && openFaultCount">待办 {{ openFaultCount }}</em>
              <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】未完成角标勿写待处理----------- -->
            </div>
            <div v-if="faultList.length" class="timeline">
              <div
                v-for="r in faultList"
                :key="r.id"
                class="record clickable"
                @click="openRecordDetail('fault', r)"
              >
                <div class="r-top">
                  <span class="status-dot" :class="faultStatusClass(r.status)" />
                  <span class="r-title">{{ r.faultType || '故障' }}</span>
                  <span class="r-status">{{ r.status }}</span>
                  <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】按状态区分操作文案----------- -->
                  <span class="r-action" v-if="isStaff && r.status === '待处理'">去处理</span>
                  <span class="r-action" v-else-if="isStaff && r.status === '处理中'">继续处理</span>
                  <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】按状态区分操作文案----------- -->
                  <span class="r-arrow">›</span>
                </div>
                <div class="r-meta">{{ r.reporter }} · {{ r.reportTime }}</div>
                <div class="r-desc clamp" v-if="r.description">{{ r.description }}</div>
              </div>
            </div>
            <div class="empty-tip" v-else>暂无故障工单</div>
          </div>
          <div class="card">
            <div class="card-title">服务记录</div>
            <div v-if="serviceList.length" class="timeline">
              <div
                v-for="r in serviceList"
                :key="r.id"
                class="record clickable"
                @click="openRecordDetail('service', r)"
              >
                <div class="r-top">
                  <span class="status-dot" :class="r.result === '正常' ? 'ok' : 'bad'" />
                  <span class="r-title">{{ r.serviceType || '现场检查' }}</span>
                  <span class="r-status">{{ r.result }}</span>
                  <span class="r-arrow">›</span>
                </div>
                <div class="r-meta">{{ r.engineer }} · {{ r.serviceTime }}</div>
                <div class="r-desc clamp" v-if="r.description">{{ r.description }}</div>
              </div>
            </div>
            <div class="empty-tip" v-else>暂无服务记录</div>
          </div>
        </section>
      </main>

      <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】H5记录详情----------- -->
      <div class="detail-mask" v-if="detailVisible" @click="closeRecordDetail" />
      <div class="detail-sheet" :class="{ show: detailVisible }" v-if="detailRecord">
        <div class="sheet-handle" />
        <div class="sheet-head">
          <div class="sheet-title">{{ detailKind === 'fault' ? '故障工单详情' : '服务记录详情' }}</div>
          <button type="button" class="sheet-close" aria-label="关闭" @click="closeRecordDetail">×</button>
        </div>
        <div class="sheet-body">
          <template v-if="detailKind === 'fault'">
            <!-- 故障信息 -->
            <div class="section-block">
              <div class="section-head">
                <span class="section-tag fault">故障</span>
                <span class="section-name">故障信息</span>
              </div>
              <div class="d-row">
                <span>当前状态</span>
                <b>{{ detailRecord.status || '-' }}</b>
              </div>
              <div class="d-row">
                <span>故障类型</span>
                <b>{{ detailRecord.faultType || '-' }}</b>
              </div>
              <div class="d-row">
                <span>申报人</span>
                <b>{{ detailRecord.reporter || '-' }}</b>
              </div>
              <div class="d-row">
                <span>申报时间</span>
                <b>{{ detailRecord.reportTime || '-' }}</b>
              </div>
              <div class="d-block">
                <label>问题描述</label>
                <p>{{ detailRecord.description || '无' }}</p>
              </div>
              <div class="d-block" v-if="detailPhotos.length">
                <label>现场照片</label>
                <div class="imgs">
                  <a-image-preview-group>
                    <a-image
                      v-for="(url, i) in detailPhotos"
                      :key="'dp' + i"
                      :src="url"
                      :width="84"
                      :height="84"
                    />
                  </a-image-preview-group>
                </div>
              </div>
            </div>

            <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】无处理内容不展示处理信息----------- -->
            <div class="section-block" v-if="hasHandleInfo">
              <div class="section-head">
                <span class="section-tag handle">处理</span>
                <span class="section-name">处理信息</span>
              </div>
              <div class="d-row">
                <span>处理状态</span>
                <b>{{ detailRecord.status || '待处理' }}</b>
              </div>
              <div class="d-row">
                <span>处理人</span>
                <b>{{ detailRecord.handler || '暂无' }}</b>
              </div>
              <div class="d-row">
                <span>完成时间</span>
                <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】完成时间文案按状态----------- -->
                <b>{{
                  detailRecord.finishTime ||
                  (detailRecord.status === '已完成' ? '-' : detailRecord.status === '处理中' ? '处理中' : '-')
                }}</b>
                <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】完成时间文案按状态----------- -->
              </div>
              <div class="d-block">
                <label>处理说明</label>
                <p>{{ detailRecord.handleRemark || '暂无处理说明' }}</p>
              </div>
              <div class="d-block" v-if="detailHandlePhotos.length">
                <label>处理照片</label>
                <div class="imgs">
                  <a-image-preview-group>
                    <a-image
                      v-for="(url, i) in detailHandlePhotos"
                      :key="'hp' + i"
                      :src="url"
                      :width="84"
                      :height="84"
                    />
                  </a-image-preview-group>
                </div>
              </div>
              <div class="d-block" v-else>
                <label>处理照片</label>
                <p class="muted">未上传</p>
              </div>
            </div>
            <div
              class="pending-tip"
              v-if="detailRecord.status !== '已完成'"
              :class="{ staff: isStaff }"
            >
              <template v-if="isStaff">
                {{
                  detailRecord.status === '处理中'
                    ? '工单处理中，请在下方「处理操作」更新说明，完成后改为「已完成」'
                    : '工单待处理，请向下滑动，在「处理操作」中填写并保存'
                }}
              </template>
              <template v-else> 工单{{ detailRecord.status || '待处理' }}，等待工作人员处理 </template>
            </div>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】无处理内容不展示处理信息----------- -->

            <!-- 工作人员：处理操作 -->
            <div class="section-block" v-if="canHandleFault">
              <div class="section-head">
                <span class="section-tag handle">操作</span>
                <span class="section-name">处理操作</span>
              </div>
              <div class="handle-box plain" @click.stop>
                <div class="field">
                  <label>处理状态 <em>*</em></label>
                  <div class="chip-group">
                    <button
                      v-for="s in handleStatusOpts"
                      :key="s"
                      type="button"
                      class="chip"
                      :class="{ active: handleForm.status === s }"
                      @click="handleForm.status = s"
                    >
                      {{ s }}
                    </button>
                  </div>
                </div>
                <div class="field">
                  <label>处理说明</label>
                  <a-textarea
                    v-model:value="handleForm.handleRemark"
                    :rows="3"
                    placeholder="填写处理过程与结果"
                    allow-clear
                  />
                </div>
                <div class="field">
                  <label>处理照片</label>
                  <div class="photo-picker">
                    <div class="photo-list">
                      <div v-for="(src, i) in handlePhotos" :key="'h' + i" class="photo-item">
                        <img :src="src" alt="photo" />
                        <button type="button" class="rm" aria-label="删除" @click="removePhoto('handle', i)">
                          ×
                        </button>
                      </div>
                      <label v-if="handlePhotos.length < 4" class="photo-add">
                        <input
                          type="file"
                          accept="image/*"
                          capture="environment"
                          @change="(e) => onPickPhoto(e, 'handle')"
                        />
                        <span class="plus">+</span>
                        <span class="tip">拍照</span>
                      </label>
                    </div>
                  </div>
                </div>
                <button
                  type="button"
                  class="btn primary"
                  :disabled="handleSubmitting"
                  @click="submitFaultHandle"
                >
                  {{ handleSubmitting ? '保存中...' : '保存处理结果' }}
                </button>
              </div>
            </div>
          </template>
          <template v-else>
            <div class="d-row">
              <span>结果</span>
              <b :class="detailRecord.result === '异常' ? 'bad-text' : 'ok-text'">{{ detailRecord.result || '-' }}</b>
            </div>
            <div class="d-row">
              <span>服务类型</span>
              <b>{{ detailRecord.serviceType || '-' }}</b>
            </div>
            <div class="d-row">
              <span>工程师</span>
              <b>{{ detailRecord.engineer || '-' }}</b>
            </div>
            <div class="d-row">
              <span>服务时间</span>
              <b>{{ detailRecord.serviceTime || '-' }}</b>
            </div>
            <div class="d-block">
              <label>服务说明</label>
              <p>{{ detailRecord.description || '无' }}</p>
            </div>
            <div class="d-block" v-if="detailPhotos.length">
              <label>现场照片</label>
              <div class="imgs">
                <a-image-preview-group>
                  <a-image
                    v-for="(url, i) in detailPhotos"
                    :key="'sp' + i"
                    :src="url"
                    :width="84"
                    :height="84"
                  />
                </a-image-preview-group>
              </div>
            </div>
            <div class="d-block" v-else>
              <label>现场照片</label>
              <p class="muted">未上传</p>
            </div>
          </template>
        </div>
      </div>
      <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】H5记录详情----------- -->

      <div class="bottom-spacer" :class="{ show: showCta }" />
      <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】档案页取消底部快捷按钮----------- -->
      <footer class="sticky-cta" v-if="showCta">
        <div class="cta-inner">
          <template v-if="!isLoggedIn">
            <button type="button" class="btn primary" @click="goLogin">登录后操作</button>
          </template>
          <template v-else-if="activeTab === 'fault' || activeTab === 'service'">
            <button type="button" class="btn primary" :disabled="submitting" @click="handlePrimaryAction">
              {{ submitting ? '提交中...' : activeTab === 'fault' ? '提交故障申报' : '提交服务记录' }}
            </button>
          </template>
        </div>
      </footer>
      <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】档案页取消底部快捷按钮----------- -->
    </template>
    <div class="empty" v-else>
      <a-empty :description="errorMsg || '设备不存在'" />
    </div>
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】H5扫码页----------- -->
  </div>
  <div class="asset-h5 loading" v-else>
    <a-spin tip="加载中..." />
  </div>
</template>

<script lang="ts" setup>
  import { ref, reactive, computed, onMounted } from 'vue';
  import { useRoute, useRouter } from 'vue-router';
  import { message } from 'ant-design-vue';
  import { defHttp } from '/@/utils/http/axios';
  import { getFileAccessHttpUrl } from '/@/utils/common/compUtils';
  import { ConfigEnum } from '/@/enums/httpEnum';
  import { useUserStore } from '/@/store/modules/user';
  import { getToken } from '/@/utils/auth';
  import { PageEnum } from '/@/enums/pageEnum';
  import { handleFault } from '/@/views/asset/fault/fault.api';

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】H5扫码页-----------
  const route = useRoute();
  const router = useRouter();
  const userStore = useUserStore();
  const loading = ref(true);
  const submitting = ref(false);
  const equip = ref<any>(null);
  const fields = ref<any[]>([]);
  const faultList = ref<any[]>([]);
  const serviceList = ref<any[]>([]);
  const errorMsg = ref('');
  const activeTab = ref('archive');
  const tenantId = ref('');
  const equipCode = ref('');
  const isCustomer = ref(false);
  const isEngineer = ref(false);
  const canViewDrawing = ref(false);

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】未登录仅看档案-----------
  const isLoggedIn = computed(() => !!getToken());
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】未登录仅看档案-----------

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】H5记录详情-----------
  const detailVisible = ref(false);
  const detailKind = ref<'fault' | 'service'>('service');
  const detailRecord = ref<any>(null);
  const handleSubmitting = ref(false);
  const handleStatusOpts = ['待处理', '处理中', '已完成'];
  const handleForm = reactive({
    status: '处理中',
    handleRemark: '',
    handlePhotos: '',
  });
  const handlePhotos = ref<string[]>([]);

  const detailPhotos = computed(() => splitFiles(detailRecord.value?.photos));
  const detailHandlePhotos = computed(() => splitFiles(detailRecord.value?.handlePhotos));
  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】工作人员H5处理故障-----------
  const isStaff = computed(() => isLoggedIn.value && isEngineer.value);
  // H5 已完成不可再操作；需改状态请在 PC 端重新激活
  const canHandleFault = computed(
    () =>
      isStaff.value &&
      detailKind.value === 'fault' &&
      detailRecord.value?.status &&
      detailRecord.value.status !== '已完成'
  );
  const openFaultCount = computed(
    () => faultList.value.filter((r) => r.status === '待处理' || r.status === '处理中').length
  );
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】工作人员H5处理故障-----------
  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】无处理内容不展示处理信息-----------
  const hasHandleInfo = computed(() => {
    const r = detailRecord.value;
    if (!r || detailKind.value !== 'fault') return false;
    return !!(
      r.handler ||
      r.handleRemark ||
      detailHandlePhotos.value.length ||
      r.finishTime ||
      (r.status && r.status !== '待处理')
    );
  });
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】无处理内容不展示处理信息-----------

  function openRecordDetail(kind: 'fault' | 'service', record: any) {
    detailKind.value = kind;
    detailRecord.value = record;
    detailVisible.value = true;
    if (kind === 'fault' && isEngineer.value) {
      handleForm.status = record?.status === '待处理' ? '处理中' : record?.status || '处理中';
      handleForm.handleRemark = record?.handleRemark || '';
      const photos = splitFiles(record?.handlePhotos);
      handlePhotos.value = photos;
      handleForm.handlePhotos = (record?.handlePhotos || '').toString();
    }
  }

  function closeRecordDetail() {
    detailVisible.value = false;
    detailRecord.value = null;
  }

  async function submitFaultHandle() {
    if (!detailRecord.value?.id) return;
    if (!handleForm.status) {
      message.warning('请选择处理状态');
      return;
    }
    handleSubmitting.value = true;
    try {
      const payload = {
        id: detailRecord.value.id,
        status: handleForm.status,
        handleRemark: handleForm.handleRemark,
        handlePhotos: handleForm.handlePhotos,
        handler: userStore.getUserInfo?.realname || userStore.getUserInfo?.username,
      };
      await handleFault(payload);
      message.success('处理已保存');
      //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】处理后立即回写列表状态-----------
      const idx = faultList.value.findIndex((r) => r.id === payload.id);
      if (idx >= 0) {
        faultList.value[idx] = {
          ...faultList.value[idx],
          status: payload.status,
          handleRemark: payload.handleRemark,
          handlePhotos: payload.handlePhotos,
          handler: payload.handler || faultList.value[idx].handler,
          finishTime:
            payload.status === '已完成'
              ? faultList.value[idx].finishTime || new Date().toISOString().slice(0, 19).replace('T', ' ')
              : null,
        };
      }
      //update-end---author:hejg ---date:2026-08-12 for：【一物一码】处理后立即回写列表状态-----------
      closeRecordDetail();
      await loadProgress();
    } finally {
      handleSubmitting.value = false;
    }
  }
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】H5记录详情-----------

  const defaultName = () => userStore.getUserInfo?.realname || userStore.getUserInfo?.username || '';

  const faultForm = reactive({
    faultType: undefined as string | undefined,
    description: '',
    photos: '',
  });
  const serviceForm = reactive({
    serviceType: '现场检查',
    result: '正常',
    description: '',
    photos: '',
  });
  const faultPhotos = ref<string[]>([]);
  const servicePhotos = ref<string[]>([]);

  const faultTypeOptions = [
    { label: '无法启动', value: '无法启动' },
    { label: '运行异响', value: '运行异响' },
    { label: '过热/冒烟', value: '过热/冒烟' },
    { label: '性能下降', value: '性能下降' },
    { label: '外观破损', value: '外观破损' },
    { label: '其他', value: '其他' },
  ];

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】登录用户均可故障申报-----------
  const showFaultTab = computed(() => isLoggedIn.value);
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】登录用户均可故障申报-----------
  const showServiceTab = computed(
    () => isLoggedIn.value && (isEngineer.value || (!isCustomer.value && !isEngineer.value))
  );

  const visibleTabs = computed(() => {
    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】未登录仅看基础信息-----------
    if (!isLoggedIn.value) {
      return [{ key: 'archive', label: '档案', needLogin: false }];
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】未登录仅看基础信息-----------
    const tabs: { key: string; label: string; needLogin?: boolean }[] = [{ key: 'archive', label: '档案' }];
    if (showFaultTab.value) tabs.push({ key: 'fault', label: '故障申报' });
    if (showServiceTab.value) tabs.push({ key: 'service', label: '现场服务' });
    tabs.push({ key: 'progress', label: isEngineer.value ? '工单处理' : '工单进度' });
    return tabs;
  });

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】档案页取消底部快捷按钮-----------
  const showCta = computed(() => {
    if (!isLoggedIn.value) return true;
    return activeTab.value === 'fault' || activeTab.value === 'service';
  });
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】档案页取消底部快捷按钮-----------

  function goLogin() {
    const redirect = encodeURIComponent(route.fullPath);
    router.push(`${PageEnum.BASE_LOGIN}?redirect=${redirect}`);
  }

  function onTabClick(t: { key: string; needLogin?: boolean }) {
    if (t.needLogin && !isLoggedIn.value) {
      message.info('请先登录后再操作');
      goLogin();
      return;
    }
    activeTab.value = t.key;
  }

  const statusPillClass = computed(() => {
    if (equip.value?.status === '异常') return 'bad';
    if (equip.value?.status === '停用') return 'mute';
    return 'ok';
  });

  const imgSize = computed(() => {
    if (typeof window === 'undefined') return 88;
    const w = window.innerWidth;
    if (w < 360) return 72;
    if (w > 480) return 96;
    return 84;
  });

  const displayParams = computed(() => {
    const list = fields.value.length ? fields.value : parseParamsFromJson(equip.value?.paramsJson);
    return list.filter((f) => {
      if (f.scanShow === 0) return false;
      if (isCustomer.value && f.customerShow === 0) return false;
      return true;
    });
  });

  const images = computed(() => splitFiles(equip.value?.images));
  const drawings = computed(() =>
    splitFiles(equip.value?.drawings).map((url) => ({
      url,
      name: decodeURIComponent(url.split('/').pop() || url),
    }))
  );

  function faultStatusClass(s?: string) {
    if (s === '已完成') return 'ok';
    if (s === '处理中') return 'doing';
    return 'warn';
  }

  function parseParamsFromJson(paramsJson?: string) {
    try {
      const obj = paramsJson ? JSON.parse(paramsJson) : {};
      return Object.keys(obj).map((k) => ({
        fieldCode: k,
        fieldName: k,
        value: obj[k],
        scanShow: 1,
        customerShow: 1,
      }));
    } catch {
      return [];
    }
  }

  function splitFiles(val?: string) {
    if (!val) return [] as string[];
    return val
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .map((s) => getFileAccessHttpUrl(s));
  }

  function tenantHeaders() {
    const headers: Recordable = {};
    if (tenantId.value) headers[ConfigEnum.TENANT_ID] = tenantId.value;
    return headers;
  }

  function syncPhotos(kind: 'fault' | 'service' | 'handle', list: string[]) {
    if (kind === 'fault') {
      faultPhotos.value = list;
      faultForm.photos = list.join(',');
    } else if (kind === 'service') {
      servicePhotos.value = list;
      serviceForm.photos = list.join(',');
    } else {
      handlePhotos.value = list;
      handleForm.handlePhotos = list.join(',');
    }
  }

  function removePhoto(kind: 'fault' | 'service' | 'handle', index: number) {
    const list = [
      ...(kind === 'fault' ? faultPhotos.value : kind === 'service' ? servicePhotos.value : handlePhotos.value),
    ];
    list.splice(index, 1);
    syncPhotos(kind, list);
  }

  function fileToBase64(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(String(reader.result || ''));
      reader.onerror = reject;
      reader.readAsDataURL(file);
    });
  }

  async function tryUpload(file: File): Promise<string | null> {
    try {
      const res: any = await defHttp.uploadFile(
        { url: '/sys/common/upload' },
        { file, data: { biz: 'asset/h5' } },
        // @ts-ignore
        { isReturnResponse: true }
      );
      const data = res?.data || res;
      const url = data?.message || data?.result || data?.url;
      return url ? getFileAccessHttpUrl(String(url)) : null;
    } catch {
      return null;
    }
  }

  async function onPickPhoto(e: Event, kind: 'fault' | 'service' | 'handle') {
    const input = e.target as HTMLInputElement;
    const files = Array.from(input.files || []);
    input.value = '';
    if (!files.length) return;
    const current =
      kind === 'fault' ? faultPhotos.value : kind === 'service' ? servicePhotos.value : handlePhotos.value;
    const remain = 4 - current.length;
    if (remain <= 0) {
      message.warning('最多上传 4 张');
      return;
    }
    const next = [...current];
    for (const file of files.slice(0, remain)) {
      let url = await tryUpload(file);
      if (!url) url = await fileToBase64(file);
      next.push(url);
    }
    syncPhotos(kind, next);
  }

  async function loadProgress() {
    if (!equip.value?.id) return;
    const tid = tenantId.value || equip.value?.tenantId || undefined;
    try {
      const [faults, services] = await Promise.all([
        defHttp.get(
          {
            url: '/asset/public/fault/list',
            params: { equipId: equip.value.id, tenantId: tid },
            headers: tenantHeaders(),
          },
          { errorMessageMode: 'none', withToken: isLoggedIn.value }
        ),
        defHttp.get(
          {
            url: '/asset/public/service/list',
            params: { equipId: equip.value.id, tenantId: tid },
            headers: tenantHeaders(),
          },
          { errorMessageMode: 'none', withToken: isLoggedIn.value }
        ),
      ]);
      faultList.value = Array.isArray(faults) ? faults : faults?.records || faults?.list || [];
      serviceList.value = Array.isArray(services) ? services : services?.records || services?.list || [];
    } catch {
      faultList.value = [];
      serviceList.value = [];
    }
  }

  async function handleFaultSubmit() {
    if (!faultForm.faultType) {
      message.warning('请选择故障类型');
      return;
    }
    if (!faultForm.description?.trim()) {
      message.warning('请填写问题描述');
      return;
    }
    if (!faultForm.photos) {
      message.warning('请拍摄现场照片');
      return;
    }
    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】申报人取当前登录用户-----------
    const reporter = defaultName();
    if (!reporter) {
      message.warning('未获取到登录用户信息，请重新登录');
      return;
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】申报人取当前登录用户-----------
    submitting.value = true;
    try {
      await defHttp.post(
        {
          url: '/asset/public/fault/submit',
          params: {
            equipId: equip.value.id,
            equipCode: equip.value.equipCode,
            equipName: equip.value.equipName,
            customerId: equip.value.customerId,
            tenantId: tenantId.value,
            reporter,
            reporterUsername: userStore.getUserInfo?.username,
            faultType: faultForm.faultType,
            description: faultForm.description,
            photos: faultForm.photos,
          },
          headers: tenantHeaders(),
        },
        { successMessageMode: 'none' }
      );
      message.success('故障申报已提交');
      faultForm.description = '';
      faultForm.faultType = undefined;
      syncPhotos('fault', []);
      activeTab.value = 'progress';
      await loadProgress();
    } finally {
      submitting.value = false;
    }
  }

  async function handleServiceSubmit() {
    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】服务工程师取当前登录用户-----------
    const engineer = defaultName();
    if (!engineer) {
      message.warning('未获取到登录用户信息，请重新登录');
      return;
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】服务工程师取当前登录用户-----------
    submitting.value = true;
    try {
      await defHttp.post(
        {
          url: '/asset/public/service/submit',
          params: {
            equipId: equip.value.id,
            equipCode: equip.value.equipCode,
            equipName: equip.value.equipName,
            tenantId: tenantId.value,
            engineer,
            engineerUsername: userStore.getUserInfo?.username,
            serviceType: serviceForm.serviceType,
            result: serviceForm.result,
            description: serviceForm.description,
            photos: serviceForm.photos,
          },
          headers: tenantHeaders(),
        },
        { successMessageMode: 'none' }
      );
      message.success('服务记录已提交');
      serviceForm.description = '';
      syncPhotos('service', []);
      activeTab.value = 'progress';
      await loadProgress();
    } finally {
      submitting.value = false;
    }
  }

  function handlePrimaryAction() {
    if (activeTab.value === 'fault') return handleFaultSubmit();
    if (activeTab.value === 'service') return handleServiceSubmit();
  }

  function applyScanResult(res: any) {
    equip.value = res?.equipment || res?.equip || res || null;
    fields.value = res?.fields || res?.fieldList || [];
    if (fields.value.length && equip.value?.paramsJson) {
      let obj: Recordable = {};
      try {
        obj = JSON.parse(equip.value.paramsJson);
      } catch {
        obj = {};
      }
      fields.value = fields.value.map((f) => ({ ...f, value: f.value ?? obj[f.fieldCode] }));
    }
    canViewDrawing.value = !!(
      res?.canViewDrawing ??
      res?.customerCanViewDrawing ??
      equip.value?.customerCanViewDrawing
    );
    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】未登录不赋工程师/客户角色-----------
    if (!isLoggedIn.value) {
      isCustomer.value = false;
      isEngineer.value = false;
      canViewDrawing.value = false;
      return;
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】未登录不赋工程师/客户角色-----------
    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】按后端角色赋值，登录兜底工作人员-----------
    isCustomer.value = !!(res?.isCustomerContact ?? res?.isCustomer ?? res?.customer);
    isEngineer.value = !!(res?.isEngineer ?? res?.engineer);
    // 后端未识别登录（IgnoreAuth 两端均为 false）时：已登录按工作人员
    if (isLoggedIn.value && !isEngineer.value && !isCustomer.value) {
      const uname = String(userStore.getUserInfo?.username || '').toLowerCase();
      isEngineer.value = true;
      isCustomer.value = false;
      if (uname === 'admin') {
        isEngineer.value = true;
      }
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】按后端角色赋值，登录兜底工作人员-----------
    if (isCustomer.value && !isEngineer.value) {
      canViewDrawing.value = !!(equip.value?.customerCanViewDrawing === 1 || canViewDrawing.value);
    } else if (isEngineer.value) {
      canViewDrawing.value = true;
    }
  }

  onMounted(async () => {
    equipCode.value = String(route.query.code || '');
    tenantId.value = String(route.query.tenantId || '');
    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】扫码带租户ID时同步到会话-----------
    if (tenantId.value !== '' && isLoggedIn.value) {
      try {
        userStore.setTenant(tenantId.value as any);
      } catch {
        /* ignore */
      }
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】扫码带租户ID时同步到会话-----------
    if (!equipCode.value) {
      errorMsg.value = '缺少设备编码';
      loading.value = false;
      return;
    }
    try {
      const res = await defHttp.get(
        {
          url: '/asset/public/scan',
          params: { equipCode: equipCode.value, tenantId: tenantId.value || undefined },
          headers: tenantHeaders(),
        },
        { errorMessageMode: 'none', withToken: isLoggedIn.value }
      );
      applyScanResult(res);
      if (!equip.value) {
        errorMsg.value = '未找到设备';
      } else if (isLoggedIn.value) {
        if (!tenantId.value && equip.value.tenantId != null && equip.value.tenantId !== '') {
          tenantId.value = String(equip.value.tenantId);
        }
        await loadProgress();
      }
    } catch (e: any) {
      errorMsg.value = e?.message || '加载失败';
    } finally {
      loading.value = false;
    }
  });
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】H5扫码页-----------
</script>

<style lang="less" scoped>
  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】H5多机型简洁样式-----------
  .asset-h5 {
    --p: var(--j-global-primary-color, #1890ff);
    --bg: #f5f7fa;
    --card: #ffffff;
    --text: rgba(0, 0, 0, 0.88);
    --sub: rgba(0, 0, 0, 0.45);
    --line: #eef1f5;
    --radius: 12px;
    --pad: clamp(12px, 3.2vw, 18px);
    --tap: 44px;
    min-height: 100vh;
    min-height: 100dvh;
    background: var(--bg);
    color: var(--text);
    box-sizing: border-box;
    -webkit-tap-highlight-color: transparent;
    font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Helvetica Neue', 'Microsoft YaHei', sans-serif;
    padding-bottom: env(safe-area-inset-bottom);

    *,
    *::before,
    *::after {
      box-sizing: border-box;
    }

    &.loading {
      display: flex;
      align-items: center;
      justify-content: center;
    }

    // 输入框 16px，避免 iOS 自动放大
    :deep(.ant-input),
    :deep(.ant-input-affix-wrapper),
    :deep(textarea.ant-input) {
      font-size: 16px !important;
      border-radius: 10px;
    }
    :deep(.ant-input-affix-wrapper),
    :deep(.ant-input:not(textarea)) {
      min-height: var(--tap);
    }
    :deep(.ant-input:focus),
    :deep(.ant-input-focused),
    :deep(.ant-input-affix-wrapper-focused),
    :deep(textarea.ant-input:focus) {
      border-color: var(--p) !important;
      box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.15) !important;
    }
  }

  .hero {
    background: linear-gradient(145deg, var(--p) 0%, #69c0ff 100%);
    color: #fff;
    padding: calc(14px + env(safe-area-inset-top)) var(--pad) 20px;
  }
  .hero-inner {
    max-width: 560px;
    margin: 0 auto;
  }
  .hero-badge {
    font-size: 12px;
    opacity: 0.85;
    letter-spacing: 0.02em;
  }
  .hero-name {
    margin: 8px 0 10px;
    font-size: clamp(18px, 5.2vw, 22px);
    font-weight: 650;
    line-height: 1.35;
    word-break: break-word;
  }
  .hero-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
  .pill {
    display: inline-flex;
    align-items: center;
    height: 24px;
    padding: 0 10px;
    border-radius: 999px;
    font-size: 12px;
    background: rgba(255, 255, 255, 0.22);
    &.ok {
      background: rgba(82, 196, 26, 0.95);
    }
    &.bad {
      background: rgba(255, 77, 79, 0.95);
    }
    &.mute {
      background: rgba(0, 0, 0, 0.25);
    }
    &.ghost {
      background: rgba(255, 255, 255, 0.18);
      border: 1px solid rgba(255, 255, 255, 0.35);
    }
  }
  .hero-code {
    margin-top: 12px;
    font-size: 12px;
    opacity: 0.8;
    letter-spacing: 0.04em;
  }

  .tab-bar {
    position: sticky;
    top: 0;
    z-index: 20;
    background: rgba(245, 247, 250, 0.92);
    backdrop-filter: blur(8px);
    -webkit-backdrop-filter: blur(8px);
    padding: 8px var(--pad) 0;
  }
  .tab-track {
    max-width: 560px;
    margin: 0 auto;
    display: flex;
    gap: 4px;
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
    scrollbar-width: none;
    background: #fff;
    border-radius: 12px;
    padding: 4px;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
    &::-webkit-scrollbar {
      display: none;
    }
  }
  .tab {
    flex: 1 0 auto;
    min-width: 72px;
    min-height: 40px;
    border: 0;
    background: transparent;
    border-radius: 9px;
    color: var(--sub);
    font-size: 13px;
    padding: 0 12px;
    white-space: nowrap;
    cursor: pointer;
    &.active {
      background: var(--p);
      color: #fff;
      font-weight: 600;
    }
    &.locked {
      opacity: 0.55;
    }
  }
  .guest-tip {
    max-width: 560px;
    margin: 8px auto 0;
    padding: 0 var(--pad);
    font-size: 12px;
    color: var(--sub);
    text-align: center;
  }

  .content {
    max-width: 560px;
    margin: 0 auto;
    padding: 10px var(--pad) 0;
  }
  .pane {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
  .card {
    background: var(--card);
    border-radius: var(--radius);
    padding: 14px 14px 12px;
    box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
  }
  .card-title {
    font-size: 14px;
    font-weight: 600;
    margin-bottom: 8px;
    em {
      font-style: normal;
      margin-left: 8px;
      font-size: 12px;
      font-weight: 500;
      color: var(--p);
    }
  }
  .staff-tip {
    margin: 0 0 10px;
    padding: 10px 12px;
    border-radius: 10px;
    background: #e6f4ff;
    color: rgba(0, 0, 0, 0.65);
    font-size: 12px;
    line-height: 1.5;
  }
  .kv .row {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    padding: 11px 0;
    border-bottom: 1px solid var(--line);
    font-size: 14px;
    span {
      color: var(--sub);
      flex-shrink: 0;
      max-width: 42%;
    }
    b {
      font-weight: 500;
      text-align: right;
      word-break: break-word;
    }
    &:last-child {
      border-bottom: none;
      padding-bottom: 2px;
    }
  }
  .text-block {
    margin: 0;
    font-size: 14px;
    line-height: 1.6;
    color: rgba(0, 0, 0, 0.65);
    white-space: pre-wrap;
    word-break: break-word;
  }
  .imgs {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    :deep(.ant-image) {
      border-radius: 8px;
      overflow: hidden;
      border: 1px solid var(--line);
    }
    :deep(.ant-image-img) {
      object-fit: cover;
    }
  }
  .file {
    display: flex;
    align-items: center;
    gap: 8px;
    min-height: 44px;
    padding: 8px 0;
    color: var(--p);
    text-decoration: none;
    border-bottom: 1px solid var(--line);
    font-size: 14px;
    word-break: break-all;
    .dot {
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background: var(--p);
      flex-shrink: 0;
    }
    &:last-child {
      border-bottom: none;
    }
  }

  .field {
    margin-bottom: 16px;
    &:last-child {
      margin-bottom: 2px;
    }
    label {
      display: block;
      margin-bottom: 8px;
      font-size: 13px;
      color: rgba(0, 0, 0, 0.65);
      em {
        color: #ff4d4f;
        font-style: normal;
      }
    }
  }

  .chip-group {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    &.dual {
      display: grid;
      grid-template-columns: 1fr 1fr;
    }
  }
  .chip {
    min-height: 40px;
    padding: 0 14px;
    border-radius: 10px;
    border: 1px solid #e5e7eb;
    background: #fff;
    color: rgba(0, 0, 0, 0.75);
    font-size: 14px;
    cursor: pointer;
    &.active {
      color: #fff;
      background: var(--p);
      border-color: var(--p);
    }
    &.active.ok {
      background: #52c41a;
      border-color: #52c41a;
    }
    &.active.bad {
      background: #ff4d4f;
      border-color: #ff4d4f;
    }
  }

  .timeline .record {
    padding: 12px 0;
    border-bottom: 1px solid var(--line);
    &:last-child {
      border-bottom: none;
      padding-bottom: 2px;
    }
    &.clickable {
      cursor: pointer;
      margin: 0 -6px;
      padding: 12px 6px;
      border-radius: 8px;
      &:active {
        background: #f5f7fa;
      }
    }
  }
  .r-top {
    display: flex;
    align-items: center;
    gap: 8px;
  }
  .status-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #faad14;
    flex-shrink: 0;
    &.ok {
      background: #52c41a;
    }
    &.bad {
      background: #ff4d4f;
    }
    &.doing {
      background: var(--p);
    }
    &.warn {
      background: #faad14;
    }
  }
  .r-title {
    flex: 1;
    font-size: 14px;
    font-weight: 500;
    min-width: 0;
  }
  .r-status {
    font-size: 12px;
    color: var(--sub);
  }
  .r-action {
    font-size: 12px;
    color: #fff;
    background: var(--p);
    border-radius: 999px;
    padding: 2px 8px;
    line-height: 18px;
  }
  .r-arrow {
    color: #c0c4cc;
    font-size: 18px;
    line-height: 1;
    margin-left: 2px;
  }
  .r-meta,
  .r-desc {
    margin-top: 4px;
    font-size: 12px;
    color: var(--sub);
    line-height: 1.5;
    word-break: break-word;
  }
  .r-desc.clamp {
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  .r-desc.muted {
    color: rgba(0, 0, 0, 0.35);
  }
  .empty-tip {
    text-align: center;
    color: rgba(0, 0, 0, 0.35);
    padding: 20px 0 8px;
    font-size: 13px;
  }

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】H5记录详情弹层-----------
  .detail-mask {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.45);
    z-index: 40;
  }
  .detail-sheet {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 41;
    max-height: min(78vh, 640px);
    background: #fff;
    border-radius: 16px 16px 0 0;
    padding: 8px 16px calc(16px + env(safe-area-inset-bottom));
    display: flex;
    flex-direction: column;
    box-shadow: 0 -8px 24px rgba(0, 0, 0, 0.12);
  }
  .sheet-handle {
    width: 36px;
    height: 4px;
    border-radius: 999px;
    background: #e5e7eb;
    margin: 4px auto 10px;
  }
  .sheet-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 8px;
  }
  .sheet-title {
    font-size: 16px;
    font-weight: 600;
  }
  .sheet-close {
    width: 32px;
    height: 32px;
    border: 0;
    border-radius: 50%;
    background: #f3f4f6;
    color: rgba(0, 0, 0, 0.65);
    font-size: 20px;
    line-height: 28px;
    cursor: pointer;
  }
  .sheet-body {
    overflow-y: auto;
    -webkit-overflow-scrolling: touch;
    padding-bottom: 8px;
  }
  .d-row {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    padding: 12px 0;
    border-bottom: 1px solid var(--line);
    font-size: 14px;
    span {
      color: var(--sub);
      flex-shrink: 0;
    }
    b {
      font-weight: 500;
      text-align: right;
      word-break: break-word;
    }
    .ok-text {
      color: #52c41a;
    }
    .bad-text {
      color: #ff4d4f;
    }
  }
  .d-block {
    padding: 12px 0;
    border-bottom: 1px solid var(--line);
    label {
      display: block;
      font-size: 13px;
      color: var(--sub);
      margin-bottom: 8px;
    }
    p {
      margin: 0;
      font-size: 14px;
      line-height: 1.6;
      word-break: break-word;
      white-space: pre-wrap;
    }
    .muted {
      color: rgba(0, 0, 0, 0.35);
    }
    &:last-child {
      border-bottom: none;
    }
  }
  .handle-box {
    margin-top: 4px;
    padding: 12px;
    border-radius: 12px;
    background: #f5f7fa;
    border: 1px solid var(--line);
    &.plain {
      background: transparent;
      border: 0;
      padding: 0;
    }
    .handle-title {
      font-size: 14px;
      font-weight: 600;
      margin-bottom: 12px;
    }
    .field:last-of-type {
      margin-bottom: 14px;
    }
    .btn {
      margin-top: 4px;
    }
  }
  .section-block {
    margin-bottom: 14px;
    padding-bottom: 8px;
    border-bottom: 1px dashed var(--line);
    &:last-child {
      border-bottom: none;
      margin-bottom: 0;
    }
  }
  .section-head {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
  }
  .section-tag {
    display: inline-flex;
    align-items: center;
    height: 22px;
    padding: 0 8px;
    border-radius: 6px;
    font-size: 12px;
    color: #fff;
    &.fault {
      background: #fa8c16;
    }
    &.handle {
      background: var(--p);
    }
  }
  .section-name {
    font-size: 14px;
    font-weight: 600;
  }
  .pending-tip {
    margin-top: 10px;
    padding: 10px 12px;
    border-radius: 8px;
    background: #fff7e6;
    color: #ad6800;
    font-size: 12px;
    line-height: 1.5;
  }
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】H5记录详情弹层-----------

  .photo-list {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
  }
  .photo-item,
  .photo-add {
    width: clamp(72px, 22vw, 92px);
    height: clamp(72px, 22vw, 92px);
    border-radius: 10px;
    position: relative;
    overflow: hidden;
  }
  .photo-item {
    background: #f3f4f6;
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      display: block;
    }
    .rm {
      position: absolute;
      top: 4px;
      right: 4px;
      width: 22px;
      height: 22px;
      border: 0;
      border-radius: 50%;
      background: rgba(0, 0, 0, 0.5);
      color: #fff;
      font-size: 16px;
      line-height: 20px;
      padding: 0;
      cursor: pointer;
    }
  }
  .photo-add {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 2px;
    border: 1px dashed #91caff;
    background: #e6f4ff;
    color: var(--p);
    cursor: pointer;
    input {
      display: none;
    }
    .plus {
      font-size: 26px;
      line-height: 1;
    }
    .tip {
      font-size: 11px;
    }
  }

  .bottom-spacer {
    height: 0;
    &.show {
      height: calc(72px + env(safe-area-inset-bottom));
    }
  }
  .sticky-cta {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 30;
    padding: 10px var(--pad) calc(10px + env(safe-area-inset-bottom));
    background: rgba(255, 255, 255, 0.96);
    border-top: 1px solid var(--line);
    backdrop-filter: blur(8px);
    -webkit-backdrop-filter: blur(8px);
  }
  .cta-inner {
    max-width: 560px;
    margin: 0 auto;
    &.dual {
      display: grid;
      grid-template-columns: 1fr 1.15fr;
      gap: 10px;
    }
    &.triple {
      grid-template-columns: 1fr 1fr 1fr;
      gap: 8px;
      .btn {
        font-size: 14px;
        padding: 0 6px;
      }
    }
  }
  .btn {
    width: 100%;
    min-height: 46px;
    border-radius: 12px;
    border: 1px solid transparent;
    font-size: 16px;
    font-weight: 600;
    cursor: pointer;
    &:disabled {
      opacity: 0.65;
      cursor: not-allowed;
    }
    &.primary {
      background: var(--p);
      color: #fff;
    }
    &.ghost {
      background: #fff;
      color: rgba(0, 0, 0, 0.75);
      border-color: #d9d9d9;
    }
  }

  .empty {
    padding-top: 22vh;
  }

  @media (min-width: 768px) {
    .hero {
      border-radius: 0 0 16px 16px;
    }
    .card {
      padding: 16px 18px;
    }
  }

  @media (max-width: 360px) {
    .tab {
      min-width: 64px;
      font-size: 12px;
      padding: 0 8px;
    }
    .chip {
      font-size: 13px;
      padding: 0 10px;
    }
  }
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】H5多机型简洁样式-----------
</style>
