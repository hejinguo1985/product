<template>
  <div class="insp-h5" v-if="!loading">
    <template v-if="equip">
      <div class="hero">
        <div class="hero-badge">配电箱巡检 · 一箱一码</div>
        <div class="hero-name">{{ equip.equipName }}</div>
        <div class="hero-tags">
          <a-tag :color="statusColor">{{ equip.status || '正常' }}</a-tag>
          <a-tag v-if="overdue" color="error">已超期</a-tag>
          <a-tag v-else-if="dueSoon" color="warning">即将超期</a-tag>
        </div>
      </div>

      <div class="tab-bar">
        <div
          v-for="t in tabs"
          :key="t.key"
          class="tab"
          :class="{ active: activeTab === t.key }"
          @click="activeTab = t.key"
        >
          {{ t.label }}
        </div>
      </div>

      <!-- 档案 -->
      <div v-show="activeTab === 'archive'" class="pane">
        <div class="card">
          <div class="card-title">基础信息</div>
          <div class="row"><span>编码</span><b>{{ equip.equipCode }}</b></div>
          <div class="row"><span>级别</span><b>{{ equip.pdbGrade ? equip.pdbGrade + '级配电箱' : '-' }}</b></div>
          <div class="row"><span>场所</span><b>{{ equip.siteType || '-' }}</b></div>
          <div class="row"><span>位置</span><b>{{ equip.location || '-' }}</b></div>
          <div class="row"><span>责任人</span><b>{{ equip.responsible || '-' }}</b></div>
          <div class="row"><span>维修联系人</span><b>{{ equip.repairContact || '-' }}</b></div>
          <div class="row"><span>运行状态</span><b>{{ equip.status || '正常' }}</b></div>
        </div>

        <div class="card">
          <div class="card-title">技术参数</div>
          <div class="row"><span>电压等级</span><b>{{ equip.voltageLevel || '-' }}</b></div>
          <div class="row"><span>回路数</span><b>{{ equip.circuitCount ?? '-' }}</b></div>
          <div class="row"><span>箱体型号</span><b>{{ equip.boxModel || '-' }}</b></div>
          <div class="row"><span>防护等级</span><b>{{ equip.protectLevel || '-' }}</b></div>
        </div>

        <div class="card">
          <div class="card-title">巡检计划</div>
          <div class="row"><span>巡检周期</span><b>{{ cycleText }}</b></div>
          <div class="row"><span>提前提醒</span><b>{{ equip.remindDaysBefore != null ? equip.remindDaysBefore + '天' : '3天' }}</b></div>
          <div class="row">
            <span>下次巡检</span>
            <b :class="{ danger: overdue, warn: dueSoon && !overdue }">{{ equip.nextInspDate || '-' }}</b>
          </div>
          <div class="row"><span>最近巡检</span><b>{{ equip.lastInspTime || '暂无' }}</b></div>
          <div class="row" v-if="equip.lastInspResult"><span>最近结果</span><b>{{ equip.lastInspResult }}</b></div>
        </div>

        <div class="card" v-if="equip.paramsInfo">
          <div class="card-title">其他说明</div>
          <pre>{{ equip.paramsInfo }}</pre>
        </div>

        <div class="card" v-if="equip.remark">
          <div class="card-title">备注</div>
          <pre>{{ equip.remark }}</pre>
        </div>

        <div class="card" v-if="images.length">
          <div class="card-title">现场照片</div>
          <div class="imgs">
            <a-image-preview-group>
              <a-image v-for="(url, i) in images" :key="i" :src="url" :width="96" :height="96" />
            </a-image-preview-group>
          </div>
        </div>

        <div class="card" v-if="drawings.length">
          <div class="card-title">制度 / 接线图</div>
          <a v-for="(f, i) in drawings" :key="i" class="file" :href="f.url" target="_blank">{{ f.name }}</a>
        </div>

        <div class="card" v-if="recentRecords.length">
          <div class="card-title">巡检历史</div>
          <div v-for="r in recentRecords" :key="r.id" class="record">
            <div class="r-top">
              <a-tag :color="r.result === '正常' ? 'green' : 'red'" size="small">{{ r.result }}</a-tag>
              <span>{{ r.inspType || '日常巡检' }}</span>
            </div>
            <div class="r-meta">{{ r.inspector }} · {{ r.inspTime }}</div>
            <div class="r-meta" v-if="r.exceptionType">异常：{{ r.exceptionType }}</div>
          </div>
        </div>
      </div>

      <!-- 开始巡检 -->
      <div v-show="activeTab === 'inspect'" class="pane pane-form">
        <div class="card">
          <div class="card-title">作业信息</div>
          <div class="field">
            <label>巡检类型 <em>*</em></label>
            <a-radio-group v-model:value="inspForm.inspType" button-style="solid">
              <a-radio-button value="日常巡检">日常巡检</a-radio-button>
              <a-radio-button value="定期保养">定期保养</a-radio-button>
            </a-radio-group>
          </div>
          <div class="field">
            <label>巡检人 <em>*</em></label>
            <a-input v-model:value="inspForm.inspector" placeholder="请输入姓名" allow-clear />
          </div>
          <div class="field" v-if="inspNeedException">
            <label>异常类型 <em>*</em></label>
            <a-select
              v-model:value="inspForm.exceptionType"
              allow-clear
              :options="exceptionOptions"
              placeholder="请选择异常类型"
              style="width: 100%"
            />
          </div>
        </div>

        <div class="card">
          <div class="card-title">检查项 <span class="muted">{{ checkItems.length }}</span></div>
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
                v-model:value="inspAnswers[item.id]"
                option-type="button"
                button-style="solid"
                :options="radioOpts(item)"
              />
              <a-textarea v-else v-model:value="inspAnswers[item.id]" :rows="2" placeholder="请填写说明" allow-clear />
            </div>
          </div>
          <div class="empty-tip" v-else>暂未配置检查项</div>
        </div>

        <div class="card">
          <div class="field">
            <label>
              现场照片
              <em v-if="inspNeedException">*</em>
              <span class="hint">{{ inspNeedException ? '（异常必填）' : '（可选）' }}</span>
            </label>
            <div class="photo-picker">
              <div class="photo-list">
                <div v-for="(src, i) in inspPhotoList" :key="'i' + i" class="photo-item">
                  <img :src="src" alt="photo" />
                  <span class="rm" @click="removePhoto('insp', i)">×</span>
                </div>
                <label v-if="inspPhotoList.length < 2" class="photo-add">
                  <input type="file" accept="image/*" capture="environment" @change="(e) => onPickPhoto(e, 'insp')" />
                  <span>+</span>
                </label>
              </div>
            </div>
          </div>
          <div class="field">
            <label>备注</label>
            <a-textarea v-model:value="inspForm.remark" :rows="2" placeholder="其他说明" allow-clear />
          </div>
          <div class="field">
            <label>定位</label>
            <div class="gps-row">
              <span class="gps-text">{{ gpsText }}</span>
              <a-button size="small" @click="locateGps">重新定位</a-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 故障报修 -->
      <div v-show="activeTab === 'repair'" class="pane pane-form">
        <div class="card">
          <div class="card-title">故障报修</div>
          <div class="field">
            <label>报修人 <em>*</em></label>
            <a-input v-model:value="repairForm.inspector" placeholder="请输入姓名" allow-clear />
          </div>
          <div class="field">
            <label>异常类型 <em>*</em></label>
            <a-select
              v-model:value="repairForm.exceptionType"
              allow-clear
              :options="exceptionOptions"
              placeholder="请选择异常类型"
              style="width: 100%"
            />
          </div>
          <div class="field">
            <label>问题描述</label>
            <a-textarea v-model:value="repairForm.remark" :rows="3" placeholder="请描述故障现象" allow-clear />
          </div>
          <div class="field">
            <label>现场照片 <em>*</em><span class="hint">（异常必填）</span></label>
            <div class="photo-picker">
              <div class="photo-list">
                <div v-for="(src, i) in repairPhotoList" :key="'r' + i" class="photo-item">
                  <img :src="src" alt="photo" />
                  <span class="rm" @click="removePhoto('repair', i)">×</span>
                </div>
                <label v-if="repairPhotoList.length < 2" class="photo-add">
                  <input type="file" accept="image/*" capture="environment" @change="(e) => onPickPhoto(e, 'repair')" />
                  <span>+</span>
                </label>
              </div>
            </div>
          </div>
          <div class="field">
            <label>定位</label>
            <div class="gps-row">
              <span class="gps-text">{{ gpsText }}</span>
              <a-button size="small" @click="locateGps">重新定位</a-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 变更状态 -->
      <div v-show="activeTab === 'status'" class="pane pane-form">
        <div class="card">
          <div class="card-title">变更运行状态</div>
          <div class="field">
            <label>当前状态</label>
            <b>{{ equip.status || '正常' }}</b>
          </div>
          <div class="field">
            <label>变更为 <em>*</em></label>
            <a-radio-group v-model:value="statusForm.status" button-style="solid">
              <a-radio-button value="正常">正常</a-radio-button>
              <a-radio-button value="异常">异常</a-radio-button>
              <a-radio-button value="停用">停用</a-radio-button>
            </a-radio-group>
          </div>
        </div>
      </div>

      <div class="bottom-spacer" />
      <div class="sticky-cta" v-if="activeTab !== 'archive'">
        <a-button
          type="primary"
          block
          size="large"
          :loading="submitting"
          class="cta-btn"
          @click="handlePrimaryAction"
        >
          {{ ctaText }}
        </a-button>
      </div>
      <div class="sticky-cta dual" v-else>
        <a-button block size="large" @click="activeTab = 'repair'">故障报修</a-button>
        <a-button type="primary" block size="large" class="cta-btn" @click="activeTab = 'inspect'">开始巡检</a-button>
      </div>
    </template>
    <div class="empty" v-else>
      <a-empty :description="errorMsg || '配电箱不存在'" />
    </div>
  </div>
  <div class="insp-h5 loading" v-else>
    <a-spin tip="加载中..." />
  </div>
</template>

<script lang="ts" setup>
  import { ref, reactive, computed, onMounted } from 'vue';
  import { useRoute } from 'vue-router';
  import { message } from 'ant-design-vue';
  import { defHttp } from '/@/utils/http/axios';
  import { getFileAccessHttpUrl } from '/@/utils/common/compUtils';
  import { ConfigEnum } from '/@/enums/httpEnum';
  import { useUserStore } from '/@/store/modules/user';

  //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
  const route = useRoute();
  const userStore = useUserStore();
  const loading = ref(true);
  const submitting = ref(false);
  const equip = ref<any>(null);
  const recentRecords = ref<any[]>([]);
  const checkItems = ref<any[]>([]);
  const overdue = ref(false);
  const errorMsg = ref('');
  const activeTab = ref('archive');
  const tenantId = ref('');
  const equipCode = ref('');

  const defaultInspector = () => userStore.getUserInfo?.realname || userStore.getUserInfo?.username || '';

  const gps = reactive({ lat: '', lng: '', address: '' });
  const inspAnswers = reactive<Record<string, string>>({});
  const inspForm = reactive({
    inspType: '日常巡检',
    inspector: defaultInspector(),
    exceptionType: undefined as string | undefined,
    remark: '',
    photos: '',
  });
  const repairForm = reactive({
    inspector: defaultInspector(),
    exceptionType: undefined as string | undefined,
    remark: '',
    photos: '',
  });
  const statusForm = reactive({ status: '正常' });
  const inspPhotoList = ref<string[]>([]);
  const repairPhotoList = ref<string[]>([]);

  const tabs = [
    { key: 'archive', label: '档案' },
    { key: 'inspect', label: '开始巡检' },
    { key: 'repair', label: '故障报修' },
    { key: 'status', label: '变更状态' },
  ];

  const exceptionOptions = [
    { label: '外观破损', value: '外观破损' },
    { label: '运行异常', value: '运行异常' },
    { label: '渗漏/异响', value: '渗漏/异响' },
    { label: '电气故障', value: '电气故障' },
    { label: '其他', value: '其他' },
  ];

  const statusColor = computed(() => {
    if (equip.value?.status === '异常') return 'red';
    if (equip.value?.status === '停用') return 'default';
    return 'green';
  });

  const images = computed(() => splitFiles(equip.value?.images));
  const drawings = computed(() =>
    splitFiles(equip.value?.drawings).map((url) => ({
      url,
      name: decodeURIComponent(url.split('/').pop() || url),
    }))
  );

  const cycleText = computed(() => {
    const d = equip.value?.inspCycleDays;
    if (!d) return '-';
    if (d === 7) return '每周（7天）';
    if (d === 15) return '每半月（15天）';
    if (d === 30) return '每月（30天）';
    if (d === 90) return '每季（90天）';
    return `${d}天`;
  });

  const dueSoon = computed(() => {
    if (overdue.value || !equip.value?.nextInspDate) return false;
    const next = new Date(equip.value.nextInspDate);
    next.setHours(0, 0, 0, 0);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const remind = equip.value.remindDaysBefore ?? 3;
    const diff = Math.round((next.getTime() - today.getTime()) / 86400000);
    return diff >= 0 && diff <= remind;
  });

  const inspNeedException = computed(() => Object.values(inspAnswers).some((v) => v === '异常'));

  const gpsText = computed(() => {
    if (gps.address) return gps.address;
    if (gps.lat && gps.lng) return `定位成功 ${gps.lat},${gps.lng}`;
    return '未定位';
  });

  const ctaText = computed(() => {
    if (activeTab.value === 'inspect') return '提交巡检';
    if (activeTab.value === 'repair') return '提交报修';
    if (activeTab.value === 'status') return '确认变更状态';
    return '';
  });

  function radioOpts(item: any) {
    return (item.options || '正常,异常')
      .split(',')
      .map((t: string) => t.trim())
      .filter(Boolean)
      .map((t: string) => ({ label: t, value: t }));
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

  function locateGps() {
    if (!navigator.geolocation) {
      message.warning('当前环境不支持定位');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        gps.lat = String(pos.coords.latitude);
        gps.lng = String(pos.coords.longitude);
        gps.address = `定位成功 ${gps.lat},${gps.lng}`;
      },
      () => {
        message.warning('定位失败，可继续提交');
      },
      { enableHighAccuracy: true, timeout: 10000 }
    );
  }

  function syncPhotos(kind: 'insp' | 'repair', list: string[]) {
    if (kind === 'insp') {
      inspPhotoList.value = list;
      inspForm.photos = list.join(',');
    } else {
      repairPhotoList.value = list;
      repairForm.photos = list.join(',');
    }
  }

  function removePhoto(kind: 'insp' | 'repair', index: number) {
    const list = [...(kind === 'insp' ? inspPhotoList.value : repairPhotoList.value)];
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

  async function tryUploadNoAuth(file: File): Promise<string | null> {
    try {
      const res: any = await defHttp.uploadFile(
        { url: '/sys/common/upload' },
        { file, data: { biz: 'insp/pdb/h5' } },
        // @ts-ignore public H5 may have no token
        { isReturnResponse: true }
      );
      const data = res?.data || res;
      const url = data?.message || data?.result || data?.url;
      return url ? getFileAccessHttpUrl(String(url)) : null;
    } catch {
      return null;
    }
  }

  async function onPickPhoto(e: Event, kind: 'insp' | 'repair') {
    const input = e.target as HTMLInputElement;
    const files = Array.from(input.files || []);
    input.value = '';
    if (!files.length) return;
    const current = kind === 'insp' ? inspPhotoList.value : repairPhotoList.value;
    const remain = 2 - current.length;
    if (remain <= 0) {
      message.warning('最多上传 2 张');
      return;
    }
    const next = [...current];
    for (const file of files.slice(0, remain)) {
      let url = await tryUploadNoAuth(file);
      if (!url) {
        url = await fileToBase64(file);
        if (url.length > 800_000) {
          message.warning('照片较大，已转为本地数据提交（演示）');
        }
      }
      next.push(url);
    }
    syncPhotos(kind, next);
  }

  async function loadCheckItems(fromDetail?: any[]) {
    if (fromDetail?.length) {
      checkItems.value = fromDetail;
    } else {
      try {
        const list = await defHttp.get(
          {
            url: '/insp/pdb/public/checkItems',
            params: { tenantId: tenantId.value },
            headers: tenantHeaders(),
          },
          { errorMessageMode: 'none' }
        );
        checkItems.value = list || [];
      } catch {
        checkItems.value = [];
      }
    }
    Object.keys(inspAnswers).forEach((k) => delete inspAnswers[k]);
    checkItems.value.forEach((it) => {
      inspAnswers[it.id] = it.itemType === 'radio' ? '正常' : '';
    });
  }

  async function submitPublic(payload: Recordable) {
    return defHttp.post(
      {
        url: '/insp/pdb/public/submit',
        params: payload,
        headers: tenantHeaders(),
      },
      //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】关闭接口自动成功提示，避免与页面二次提示-----------
      { successMessageMode: 'none' }
      //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】关闭接口自动成功提示，避免与页面二次提示-----------
    );
  }

  async function handleInspectSubmit() {
    if (!inspForm.inspector?.trim()) {
      message.warning('请填写巡检人');
      return;
    }
    if (!checkItems.value.length) {
      message.warning('暂未配置检查项');
      return;
    }
    for (const item of checkItems.value) {
      if (item.required === 1 && !inspAnswers[item.id]) {
        message.warning(`请填写：${item.itemName}`);
        return;
      }
    }
    if (inspNeedException.value && !inspForm.exceptionType) {
      message.warning('请选择异常类型');
      return;
    }
    if (inspNeedException.value && !inspForm.photos) {
      message.warning('异常时请拍摄现场照片');
      return;
    }
    submitting.value = true;
    try {
      await submitPublic({
        equipId: equip.value.id,
        equipCode: equip.value.equipCode,
        tenantId: tenantId.value,
        inspType: inspForm.inspType,
        exceptionType: inspNeedException.value ? inspForm.exceptionType : undefined,
        inspector: inspForm.inspector.trim(),
        remark: inspForm.remark,
        photos: inspForm.photos,
        location: equip.value.location,
        gpsLat: gps.lat,
        gpsLng: gps.lng,
        gpsAddress: gps.address,
        clientInfo: navigator.userAgent?.slice(0, 200),
        items: checkItems.value.map((it) => ({
          itemId: it.id,
          itemName: it.itemName,
          itemValue: inspAnswers[it.id] || '',
        })),
      });
      message.success(inspNeedException.value ? '巡检已提交，异常已进入维修跟进' : '巡检提交成功');
      activeTab.value = 'archive';
      await reloadDetail();
    } finally {
      submitting.value = false;
    }
  }

  async function handleRepairSubmit() {
    if (!repairForm.inspector?.trim()) {
      message.warning('请填写报修人');
      return;
    }
    if (!repairForm.exceptionType) {
      message.warning('请选择异常类型');
      return;
    }
    if (!repairForm.photos) {
      message.warning('请拍摄现场照片');
      return;
    }
    submitting.value = true;
    try {
      await submitPublic({
        equipId: equip.value.id,
        equipCode: equip.value.equipCode,
        tenantId: tenantId.value,
        inspType: '故障报修',
        exceptionType: repairForm.exceptionType,
        inspector: repairForm.inspector.trim(),
        remark: repairForm.remark,
        photos: repairForm.photos,
        location: equip.value.location,
        gpsLat: gps.lat,
        gpsLng: gps.lng,
        gpsAddress: gps.address,
        clientInfo: navigator.userAgent?.slice(0, 200),
        items: [],
      });
      message.success('报修已提交');
      activeTab.value = 'archive';
      await reloadDetail();
    } finally {
      submitting.value = false;
    }
  }

  async function handleStatusSubmit() {
    if (!statusForm.status) {
      message.warning('请选择状态');
      return;
    }
    submitting.value = true;
    try {
      await defHttp.post(
        {
          url: '/insp/pdb/public/updateStatus',
          params: {
            equipCode: equipCode.value,
            status: statusForm.status,
            tenantId: tenantId.value,
          },
          headers: tenantHeaders(),
        },
        { successMessageMode: 'none', joinParamsToUrl: true }
      );
      message.success('状态已更新');
      await reloadDetail();
      activeTab.value = 'archive';
    } finally {
      submitting.value = false;
    }
  }

  function handlePrimaryAction() {
    if (activeTab.value === 'inspect') return handleInspectSubmit();
    if (activeTab.value === 'repair') return handleRepairSubmit();
    if (activeTab.value === 'status') return handleStatusSubmit();
  }

  async function reloadDetail() {
    const res = await defHttp.get(
      {
        url: '/insp/pdb/public/equipDetail',
        params: { equipCode: equipCode.value, tenantId: tenantId.value },
        headers: tenantHeaders(),
      },
      { errorMessageMode: 'none' }
    );
    equip.value = res?.equipment || null;
    recentRecords.value = res?.recentRecords || [];
    overdue.value = !!res?.overdue;
    if (equip.value) statusForm.status = equip.value.status || '正常';
    if (res?.checkItems?.length) await loadCheckItems(res.checkItems);
  }

  onMounted(async () => {
    equipCode.value = String(route.query.code || '');
    tenantId.value = String(route.query.tenantId || '');
    if (!equipCode.value) {
      errorMsg.value = '缺少设备编码';
      loading.value = false;
      return;
    }
    try {
      const res = await defHttp.get(
        {
          url: '/insp/pdb/public/equipDetail',
          params: { equipCode: equipCode.value, tenantId: tenantId.value },
          headers: tenantHeaders(),
        },
        { errorMessageMode: 'none' }
      );
      equip.value = res?.equipment || null;
      recentRecords.value = res?.recentRecords || [];
      overdue.value = !!res?.overdue;
      if (!equip.value) {
        errorMsg.value = '未找到配电箱';
      } else {
        statusForm.status = equip.value.status || '正常';
        await loadCheckItems(res?.checkItems);
        locateGps();
      }
    } catch (e: any) {
      errorMsg.value = e?.message || '加载失败';
    } finally {
      loading.value = false;
    }
  });
  //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
</script>

<style lang="less" scoped>
  .insp-h5 {
    min-height: 100vh;
    background: #f0fdfa;
    padding: 12px 12px 0;
    box-sizing: border-box;
    &.loading {
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
  .hero {
    background: linear-gradient(135deg, #0f766e 0%, #0d9488 100%);
    border-radius: 10px;
    padding: 18px 16px;
    color: #fff;
    margin-bottom: 10px;
    .hero-badge {
      font-size: 12px;
      opacity: 0.85;
    }
    .hero-name {
      font-size: 20px;
      font-weight: 600;
      margin: 8px 0;
    }
    .hero-tags {
      display: flex;
      flex-wrap: wrap;
      gap: 6px;
    }
  }
  .tab-bar {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 4px;
    background: #fff;
    border-radius: 10px;
    padding: 4px;
    margin-bottom: 10px;
    border: 1px solid #ccfbf1;
    position: sticky;
    top: 0;
    z-index: 20;
  }
  .tab {
    text-align: center;
    padding: 10px 4px;
    font-size: 13px;
    color: #64748b;
    border-radius: 8px;
    cursor: pointer;
    &.active {
      background: #0f766e;
      color: #fff;
      font-weight: 600;
    }
  }
  .pane {
    padding-bottom: 12px;
  }
  .pane-form {
    padding-bottom: 4px;
  }
  .card {
    background: #fff;
    border-radius: 10px;
    padding: 14px 16px;
    margin-bottom: 10px;
    border: 1px solid #e2e8f0;
  }
  .card-title {
    font-weight: 600;
    margin-bottom: 10px;
    color: rgba(0, 0, 0, 0.88);
    font-size: 14px;
    .muted {
      color: #94a3b8;
      font-weight: 400;
      margin-left: 6px;
      font-size: 12px;
    }
  }
  .row {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    padding: 10px 0;
    border-bottom: 1px solid #f1f5f9;
    span {
      color: rgba(0, 0, 0, 0.45);
      flex-shrink: 0;
    }
    b {
      font-weight: 500;
      color: rgba(0, 0, 0, 0.88);
      text-align: right;
      word-break: break-all;
      &.danger {
        color: #ef4444;
      }
      &.warn {
        color: #d97706;
      }
    }
    &:last-child {
      border-bottom: none;
    }
  }
  pre {
    margin: 0;
    white-space: pre-wrap;
    word-break: break-word;
    font-family: inherit;
    color: rgba(0, 0, 0, 0.65);
    line-height: 1.6;
    font-size: 13px;
  }
  .imgs {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    :deep(.ant-image) {
      border-radius: 6px;
      overflow: hidden;
      border: 1px solid #f0f0f0;
    }
    :deep(.ant-image-img) {
      object-fit: cover;
    }
  }
  .file {
    display: block;
    padding: 10px 0;
    color: #0f766e;
    border-bottom: 1px solid #f0f0f0;
    &:last-child {
      border-bottom: none;
    }
  }
  .record {
    padding: 10px 0;
    border-bottom: 1px solid #f0f0f0;
    &:last-child {
      border-bottom: none;
    }
    .r-top {
      display: flex;
      align-items: center;
      gap: 8px;
    }
    .r-meta {
      margin-top: 4px;
      color: rgba(0, 0, 0, 0.45);
      font-size: 12px;
    }
  }
  .field {
    margin-bottom: 14px;
    &:last-child {
      margin-bottom: 0;
    }
    label {
      display: block;
      margin-bottom: 8px;
      color: #334155;
      font-size: 13px;
      em {
        color: #ef4444;
        font-style: normal;
      }
      .hint {
        color: #94a3b8;
        font-size: 12px;
        margin-left: 4px;
      }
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
    background: #f8fafc;
    border: 1px solid #f1f5f9;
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
      background: #0f766e;
      color: #fff;
      font-size: 12px;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
    }
    .label {
      font-weight: 500;
    }
    .req {
      color: #ef4444;
      margin-right: 2px;
      font-style: normal;
    }
  }
  .empty-tip {
    text-align: center;
    color: #94a3b8;
    padding: 16px 0;
  }
  .gps-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    .gps-text {
      flex: 1;
      font-size: 13px;
      color: #64748b;
      word-break: break-all;
    }
  }
  .bottom-spacer {
    height: 76px;
  }
  .sticky-cta {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    padding: 10px 12px calc(10px + env(safe-area-inset-bottom));
    background: rgba(255, 255, 255, 0.96);
    border-top: 1px solid #e2e8f0;
    z-index: 30;
    &.dual {
      display: grid;
      grid-template-columns: 1fr 1.2fr;
      gap: 8px;
    }
    .cta-btn {
      background: #0f766e;
      border-color: #0f766e;
      &:hover,
      &:focus {
        background: #0d9488 !important;
        border-color: #0d9488 !important;
      }
    }
  }
  .empty {
    padding-top: 20vh;
  }
  .photo-picker {
    .photo-list {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }
    .photo-item,
    .photo-add {
      width: 84px;
      height: 84px;
      border-radius: 8px;
      border: 1px dashed #99f6e4;
      overflow: hidden;
      position: relative;
      background: #f0fdfa;
    }
    .photo-item img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    .photo-item .rm {
      position: absolute;
      top: 2px;
      right: 4px;
      color: #fff;
      background: rgba(0, 0, 0, 0.45);
      width: 20px;
      height: 20px;
      border-radius: 50%;
      text-align: center;
      line-height: 18px;
      cursor: pointer;
    }
    .photo-add {
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      color: #0f766e;
      cursor: pointer;
      input {
        display: none;
      }
    }
  }
</style>
