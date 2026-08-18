<template>
  <div class="asset-h5" v-if="!loading">
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】H5扫码页----------- -->
    <template v-if="equip">
      <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】H5简洁科技风布局----------- -->
      <!-- update-begin---author:hejg ---date:2026-08-19 for：【一物一码】取消轮播上方顶栏与消息入口----------- -->
      <!-- update-end---author:hejg ---date:2026-08-19 for：【一物一码】取消轮播上方顶栏与消息入口----------- -->

      <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】列表页顶栏对齐工单示意图----------- -->
      <header class="list-nav" v-show="isListPage">
        <button type="button" class="list-back" aria-label="返回" @click="backFromListPage">‹</button>
        <div class="list-title">{{ listPageTitle }}</div>
        <button type="button" class="list-more" aria-label="更多">···</button>
      </header>
      <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】列表页顶栏对齐工单示意图----------- -->

      <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】H5顶部轮播----------- -->
      <div class="banner-wrap" v-show="!isMineArea && !isMsgArea">
        <a-carousel autoplay :autoplay-speed="4200" dots-class="banner-dots">
          <div v-for="b in banners" :key="b.key">
            <div class="banner-slide" :class="'tone-' + b.tone">
              <div class="banner-copy">
                <div class="banner-kicker">{{ b.kicker }}</div>
                <div class="banner-title">{{ b.title }}</div>
                <div class="banner-desc">{{ b.desc }}</div>
              </div>
              <div class="banner-art" aria-hidden="true" v-html="b.art" />
            </div>
          </div>
        </a-carousel>
      </div>
      <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】H5顶部轮播----------- -->

      <nav class="seg-tabs" role="tablist" v-show="!isMineArea && !isMsgArea">
        <button
          v-for="t in visibleTabs"
          :key="t.key"
          type="button"
          class="seg-item"
          role="tab"
          :class="{ on: activeTab === t.key, locked: t.locked }"
          :aria-selected="activeTab === t.key"
          @click="onTabClick(t)"
        >
          <span class="seg-ico" v-html="t.icon" />
          <span>{{ t.label }}</span>
        </button>
      </nav>
      <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】H5简洁科技风布局----------- -->

      <main class="content poster" :class="{ 'is-list': isListPage }">
        <!-- 档案 -->
        <section v-show="activeTab === 'archive'" class="pane">
          <div class="equip-brief card hero-card">
            <div class="eb-thumb" v-if="images[0]"><img :src="images[0]" alt="" /></div>
            <div class="eb-thumb ph" v-else>
              <span class="ph-ico">◇</span>
            </div>
            <div class="eb-info">
              <div class="eb-name">{{ equip.equipName }}</div>
              <div class="eb-meta">{{ equip.location || '未填位置' }}</div>
              <div class="eb-code">{{ equip.equipCode }}</div>
              <span class="status-tag" :class="statusPillClass">{{ equip.status || '正常' }}</span>
            </div>
          </div>
          <div class="card">
            <div class="card-title">基础信息</div>
            <div class="kv">
              <div class="row"><span>型号</span><b>{{ equip.typeName || '-' }}</b></div>
              <div class="row"><span>序列号</span><b>{{ equip.serialNo || '-' }}</b></div>
              <div class="row"><span>规格</span><b>{{ equip.modelSpec || '-' }}</b></div>
              <div class="row"><span>客户</span><b>{{ equip.customerName || '-' }}</b></div>
              <div class="row"><span>项目</span><b>{{ equip.projectName || '-' }}</b></div>
              <div class="row"><span>位置</span><b>{{ equip.location || '-' }}</b></div>
              <div class="row"><span>最近服务</span><b>{{ equip.lastServiceTime || '暂无' }}</b></div>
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
          <div class="card" v-if="equip.remark">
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
          <div class="card" v-if="canViewDrawing && drawings.length">
            <div class="card-title">图纸资料</div>
            <a v-for="(f, i) in drawings" :key="i" class="file" :href="f.url" target="_blank" rel="noopener">
              <i class="dot" />
              <span>{{ f.name }}</span>
            </a>
          </div>
        </section>

        <!-- 故障申报：有记录先看进度，可再次申报 -->
        <section v-show="activeTab === 'fault'" class="pane pane-form">
          <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】报修有记录看进度+再次申报----------- -->
          <div class="form-page-title row-title">
            <span>{{ showFaultForm ? '故障申报' : '报修进度' }}</span>
            <button
              v-if="isLoggedIn && equipFaultList.length && !showFaultForm"
              type="button"
              class="more-link"
              @click="openNewFaultForm"
            >
              再次申报 >
            </button>
            <button
              v-else-if="isLoggedIn && showFaultForm && equipFaultList.length"
              type="button"
              class="more-link"
              @click="showFaultForm = false"
            >
              查看进度 >
            </button>
          </div>

          <div class="card my-report flat" v-if="isLoggedIn && !showFaultForm && equipFaultList.length">
            <div class="open-tip" v-if="equipOpenFaults.length">
              本设备有 {{ equipOpenFaults.length }} 条未完成工单，可查看进度或再次申报新故障
            </div>
            <article v-for="r in equipFaultList" :key="'ef' + r.id" class="wo-card">
              <div class="wo-main">
                <div class="wo-thumb" v-if="faultThumb(r)"><img :src="faultThumb(r)" alt="" /></div>
                <div class="wo-thumb ph" v-else>图</div>
                <div class="wo-body">
                  <div class="wo-top">
                    <span class="badge" :class="badgeClass(r.status)">{{ displayFaultStatus(r.status) }}</span>
                    <span class="wo-no">#{{ r.faultNo || shortId(r.id) }}</span>
                  </div>
                  <div class="wo-place">{{ r.faultType || '故障申报' }}</div>
                  <div class="wo-desc">{{ r.description || '-' }}</div>
                  <div class="wo-time">申报时间: {{ formatTime(r.reportTime) }}</div>
                  <div class="fault-steps">
                    <span
                      v-for="(s, i) in faultProgressSteps"
                      :key="s"
                      class="fs-item"
                      :class="{ on: faultStepIndex(r) >= i, cur: faultStepIndex(r) === i }"
                    >
                      {{ s }}
                    </span>
                  </div>
                </div>
              </div>
              <div class="wo-act">
                <button type="button" class="btn outline" @click="openRecordDetail('fault', r)">查看进度</button>
              </div>
            </article>
            <button type="button" class="btn primary block submit-main" @click="openNewFaultForm">再次提交故障</button>
          </div>

          <div class="card form-card" ref="faultFormCardRef" v-else-if="isLoggedIn && showFaultForm">
            <div class="field-tip soft" v-if="equipOpenFaults.length">当前仍有未完成工单，再次提交将新建一条故障申报</div>
            <div class="field">
              <label>联系电话</label>
              <a-input v-model:value="faultForm.contactPhone" placeholder="选填，便于联系" allow-clear />
            </div>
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
              <div class="field-tip" v-if="!faultTypeOptions.length">暂无类型，请在后台「系统管理 → 数据字典」维护编码 asset_fault_type</div>
            </div>
            <div class="field">
              <label>故障地点</label>
              <div class="readonly-row">{{ equip.location || equip.equipName || '-' }}</div>
            </div>
            <div class="field">
              <label>故障描述 <em>*</em></label>
              <a-textarea
                v-model:value="faultForm.description"
                :rows="3"
                :maxlength="200"
                show-count
                placeholder="请详细描述故障现象"
                allow-clear
              />
            </div>
            <div class="field">
              <label>现场照片/视频 <em>*</em></label>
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
            <div class="field">
              <label>期望处理时间</label>
              <div class="chip-group">
                <button
                  v-for="opt in expectTimeOptions"
                  :key="opt.value"
                  type="button"
                  class="chip"
                  :class="{ active: faultForm.expectTime === opt.value }"
                  @click="faultForm.expectTime = opt.value"
                >
                  {{ opt.label }}
                </button>
              </div>
            </div>
            <button type="button" class="btn primary block submit-main" :disabled="submitting" @click="handleFaultSubmit">
              {{ submitting ? '提交中...' : equipFaultList.length ? '再次提交申报' : '提交申报' }}
            </button>
          </div>
          <div class="card" v-else-if="!isLoggedIn">
            <div class="login-box">
              <p>登录后提交本设备报修</p>
              <button type="button" class="btn primary block" @click="goLogin">去登录</button>
            </div>
          </div>
          <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】报修有记录看进度+再次申报----------- -->
        </section>

        <!-- 现场服务（对齐宣传图） -->
        <section v-show="activeTab === 'service'" class="pane pane-form">
          <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】现场服务对齐宣传图----------- -->
          <div class="form-page-title">现场服务</div>
          <template v-if="isLoggedIn && showServiceTab">
            <div class="svc-summary" v-if="serviceTargetFault">
              <div class="svc-row"><span>工单号</span><b>#{{ serviceTargetFault.faultNo || shortId(serviceTargetFault.id) }}</b></div>
              <div class="svc-row"><span>地点</span><b>{{ placeLine(serviceTargetFault) }}</b></div>
              <div class="svc-row"><span>故障类型</span><b>{{ serviceTargetFault.faultType || '-' }}</b></div>
              <div class="svc-row"><span>申报时间</span><b>{{ formatTime(serviceTargetFault.reportTime) }}</b></div>
            </div>
            <div class="card form-card">
              <div class="field">
                <label>服务结果 <em>*</em></label>
                <div class="result-cards">
                  <button
                    type="button"
                    class="result-card ok"
                    :class="{ active: serviceForm.result === '正常' }"
                    @click="serviceForm.result = '正常'"
                  >
                    <span class="rc-icon">✓</span>
                    <span class="rc-title">正常</span>
                    <span class="rc-sub">无需进一步处理</span>
                  </button>
                  <button
                    type="button"
                    class="result-card bad"
                    :class="{ active: serviceForm.result === '异常' }"
                    @click="serviceForm.result = '异常'"
                  >
                    <span class="rc-icon">!</span>
                    <span class="rc-title">异常</span>
                    <span class="rc-sub">需进一步处理</span>
                  </button>
                </div>
              </div>
              <div class="field">
                <label>服务类型</label>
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
                <label>处理描述</label>
                <a-textarea
                  v-model:value="serviceForm.description"
                  :rows="3"
                  placeholder="请填写现场处理说明"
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
              <div class="svc-meta">
                <span>服务人员：{{ defaultName() || '-' }}</span>
              </div>
              <button type="button" class="btn primary block submit-main" :disabled="submitting" @click="handleServiceSubmit">
                {{ submitting ? '提交中...' : '提交结果' }}
              </button>
            </div>
          </template>
          <div class="card" v-else>
            <div class="login-box">
              <p>登录工程师账号后可提交现场服务</p>
              <button type="button" class="btn primary block" @click="goLogin">去登录</button>
            </div>
          </div>
          <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】现场服务对齐宣传图----------- -->
        </section>

        <!-- 我的：入口 + 工单/评价/设备 -->
        <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】工单评价设备收入我的----------- -->
        <section v-show="activeTab === 'mine'" class="pane">
          <div class="card mine-user">
            <div class="mu-name">{{ defaultName() || '未登录' }}</div>
            <div class="mu-sub">{{ isStaff ? '工程师' : isCustomer ? '客户' : isLoggedIn ? '已登录' : '访客' }}</div>
          </div>
          <div class="card mine-menu" v-if="isLoggedIn">
            <button type="button" class="mine-item" @click="openMinePage('reports')">
              <span class="mi-ico">📋</span>
              <span class="mi-txt">
                <b>我的故障</b>
                <em>本账号提交的报修记录</em>
              </span>
              <em v-if="myOpenFaultCount" class="mi-badge">{{ myOpenFaultCount > 99 ? '99+' : myOpenFaultCount }}</em>
              <span class="mi-arrow">›</span>
            </button>
            <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】我的服务入口----------- -->
            <button type="button" class="mine-item" @click="openMinePage('services')">
              <span class="mi-ico">🛠</span>
              <span class="mi-txt">
                <b>我的服务</b>
                <em>权限内设备服务，当前设备优先</em>
              </span>
              <em v-if="myServices.length" class="mi-badge">{{ myServices.length > 99 ? '99+' : myServices.length }}</em>
              <span class="mi-arrow">›</span>
            </button>
            <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】我的服务入口----------- -->
            <button type="button" class="mine-item" @click="openMinePage('equip')">
              <span class="mi-ico">▣</span>
              <span class="mi-txt">
                <b>我的设备</b>
                <em>当前账号可见的设备列表</em>
              </span>
              <em v-if="myAbnormalEquipCount" class="mi-badge">{{ myAbnormalEquipCount > 99 ? '99+' : myAbnormalEquipCount }}</em>
              <span class="mi-arrow">›</span>
            </button>
            <button type="button" class="mine-item" @click="openMinePage('orders')">
              <span class="mi-ico">☰</span>
              <span class="mi-txt">
                <b>{{ isStaff ? '工单处理' : '我的工单' }}</b>
                <em>查看进度与处理动态</em>
              </span>
              <em v-if="openFaultCount" class="mi-badge">{{ openFaultCount }}</em>
              <span class="mi-arrow">›</span>
            </button>
            <button type="button" class="mine-item" @click="openMinePage('rate')">
              <span class="mi-ico">★</span>
              <span class="mi-txt">
                <b>我的评价</b>
                <em>待评价与已完成评价</em>
              </span>
              <em v-if="pendingRateList.length" class="mi-badge">{{ pendingRateList.length }}</em>
              <span class="mi-arrow">›</span>
            </button>
            <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】我的-退出登录----------- -->
            <button type="button" class="mine-item mine-logout" @click="confirmLogout">
              <span class="mi-ico">⎋</span>
              <span class="mi-txt">
                <b>退出登录</b>
                <em>安全退出当前账号</em>
              </span>
              <span class="mi-arrow">›</span>
            </button>
            <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】我的-退出登录----------- -->
          </div>
          <div class="card" v-else>
            <div class="login-box">
              <p>登录后查看工单、评价与我的设备</p>
              <button type="button" class="btn primary block" @click="goLogin">去登录</button>
            </div>
          </div>
        </section>

        <section v-show="activeTab === 'reports'" class="pane pane-list">
          <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】列表页对齐工单示意图----------- -->
          <div class="list-toolbar">
            <div class="list-search">
              <span class="ls-ico" aria-hidden="true">⌕</span>
              <input v-model="reportKeyword" type="search" placeholder="搜索工单编号 / 地点 / 描述" />
            </div>
            <button type="button" class="list-filter" aria-label="筛选">▽</button>
          </div>
          <div class="list-tabs">
            <button
              v-for="t in reportTabs"
              :key="t.key"
              type="button"
              class="list-tab"
              :class="{ on: reportFilter === t.key }"
              @click="reportFilter = t.key"
            >
              {{ t.label }}<template v-if="t.count != null">({{ t.count }})</template>
            </button>
          </div>
          <div class="list-body">
            <div v-if="!filteredMyReports.length" class="empty-tip">暂无申报记录</div>
            <article
              v-for="r in filteredMyReports"
              :key="'mr' + r.id"
              class="list-card"
              @click="openRecordDetail('fault', r)"
            >
              <div class="lc-head">
                <span class="lc-no"><em>工单编号</em><b>{{ r.faultNo || shortId(r.id) }}</b></span>
                <span class="lc-badge" :class="badgeClass(r.status)">{{ listFaultStatus(r.status) }}</span>
              </div>
              <div class="lc-title">{{ placeOnly(r) }}</div>
              <div class="lc-sub">{{ r.description || r.faultType || '故障申报' }}</div>
              <div class="lc-foot">
                <template v-if="r.status === '已完成'">
                  <span><em>完成时间</em><b>{{ formatShortTime(r.finishTime || r.handleTime) }}</b></span>
                  <span class="lc-rate" v-if="r.rating">
                    <em>评价</em>
                    <i v-for="n in 5" :key="n" :class="{ on: Number(r.rating) >= n }">★</i>
                  </span>
                </template>
                <template v-else-if="r.status === '处理中'">
                  <span><em>服务人员</em><b>{{ r.handler || r.assignee || '-' }}</b></span>
                  <span><em>预计完成</em><b>{{ r.expectTime || formatShortTime(r.acceptTime) }}</b></span>
                </template>
                <template v-else>
                  <span><em>申报人</em><b>{{ r.reporter || '-' }}</b></span>
                  <span><em>申报时间</em><b>{{ formatShortTime(r.reportTime) }}</b></span>
                </template>
              </div>
            </article>
          </div>
          <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】列表页对齐工单示意图----------- -->
        </section>

        <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】我的服务列表----------- -->
        <section v-show="activeTab === 'services'" class="pane pane-list">
          <div class="list-toolbar">
            <div class="list-search">
              <span class="ls-ico" aria-hidden="true">⌕</span>
              <input v-model="serviceKeyword" type="search" placeholder="搜索设备 / 类型 / 说明" />
            </div>
            <button type="button" class="list-filter" aria-label="筛选">▽</button>
          </div>
          <div class="list-tabs">
            <button
              v-for="t in serviceTabs"
              :key="t.key"
              type="button"
              class="list-tab"
              :class="{ on: serviceFilter === t.key }"
              @click="serviceFilter = t.key"
            >
              {{ t.label }}<template v-if="t.count != null">({{ t.count }})</template>
            </button>
          </div>
          <div class="list-body">
            <div v-if="myServiceLoading" class="empty-tip">加载中...</div>
            <div v-else-if="!filteredMyServices.length" class="empty-tip">暂无现场服务记录</div>
            <article
              v-for="s in filteredMyServices"
              :key="'ms' + s.id"
              class="list-card"
              :class="{ 'is-current': s.equipId && s.equipId === equip?.id }"
              @click="openRecordDetail('service', s)"
            >
              <div class="lc-head">
                <span class="lc-no"><em>服务编号</em><b>{{ shortId(s.id) }}</b></span>
                <span class="lc-badge" :class="s.result === '异常' ? 'wait' : 'ok'">{{ s.result || '正常' }}</span>
              </div>
              <div class="lc-title">
                {{ s.equipName || s.equipCode || '未命名设备' }}
                <em v-if="s.equipId && s.equipId === equip?.id" class="cur-tag">当前</em>
              </div>
              <div class="lc-sub">{{ s.description || s.serviceType || '现场服务' }}</div>
              <div class="lc-foot">
                <span><em>服务类型</em><b>{{ s.serviceType || '-' }}</b></span>
                <span><em>服务时间</em><b>{{ formatShortTime(s.serviceTime) }}</b></span>
              </div>
            </article>
          </div>
        </section>
        <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】我的服务列表----------- -->

        <section v-show="activeTab === 'progress'" class="pane pane-list">
          <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】工单列表对齐示意图----------- -->
          <div class="list-toolbar">
            <div class="list-search">
              <span class="ls-ico" aria-hidden="true">⌕</span>
              <input v-model="progressKeyword" type="search" placeholder="搜索工单编号 / 申报人 / 地点" />
            </div>
            <button type="button" class="list-filter" aria-label="筛选">▽</button>
          </div>
          <div class="list-tabs">
            <button
              v-for="t in progressTabs"
              :key="t.key"
              type="button"
              class="list-tab"
              :class="{ on: progressFilter === t.key }"
              @click="progressFilter = t.key"
            >
              {{ t.label }}<template v-if="t.count != null">({{ t.count }})</template>
            </button>
          </div>
          <div class="list-body">
            <div v-if="!filteredFaultList.length" class="empty-tip">暂无故障工单</div>
            <article
              v-for="r in filteredFaultList"
              :key="'p' + r.id"
              class="list-card"
              @click="openRecordDetail('fault', r)"
            >
              <div class="lc-head">
                <span class="lc-no"><em>工单编号</em><b>{{ r.faultNo || shortId(r.id) }}</b></span>
                <span class="lc-badge" :class="badgeClass(r.status)">{{ listFaultStatus(r.status) }}</span>
              </div>
              <div class="lc-title">{{ placeOnly(r) }}</div>
              <div class="lc-sub">{{ r.description || r.faultType || '故障申报' }}</div>
              <div class="lc-foot">
                <template v-if="r.status === '已完成'">
                  <span><em>完成时间</em><b>{{ formatShortTime(r.finishTime || r.handleTime) }}</b></span>
                  <span class="lc-rate" v-if="r.rating">
                    <em>评价</em>
                    <i v-for="n in 5" :key="n" :class="{ on: Number(r.rating) >= n }">★</i>
                  </span>
                </template>
                <template v-else-if="r.status === '处理中'">
                  <span><em>服务人员</em><b>{{ r.handler || r.assignee || '-' }}</b></span>
                  <span><em>预计完成</em><b>{{ r.expectTime || formatShortTime(r.acceptTime) }}</b></span>
                </template>
                <template v-else>
                  <span><em>申报人</em><b>{{ r.reporter || '-' }}</b></span>
                  <span><em>申报时间</em><b>{{ formatShortTime(r.reportTime) }}</b></span>
                </template>
              </div>
            </article>
          </div>
          <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】工单列表对齐示意图----------- -->
        </section>

        <section v-show="activeTab === 'rate'" class="pane pane-list">
          <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】评价列表对齐示意图----------- -->
          <div class="list-toolbar">
            <div class="list-search">
              <span class="ls-ico" aria-hidden="true">⌕</span>
              <input v-model="rateKeyword" type="search" placeholder="搜索工单编号 / 地点 / 描述" />
            </div>
            <button type="button" class="list-filter" aria-label="筛选">▽</button>
          </div>
          <div class="list-tabs">
            <button
              v-for="t in rateTabs"
              :key="t.key"
              type="button"
              class="list-tab"
              :class="{ on: rateFilter === t.key }"
              @click="rateFilter = t.key"
            >
              {{ t.label }}<template v-if="t.count != null">({{ t.count }})</template>
            </button>
          </div>
          <div class="list-body">
            <div v-if="!filteredRateList.length" class="empty-tip">暂无评价记录</div>
            <article
              v-for="r in filteredRateList"
              :key="'rt' + r.id"
              class="list-card"
              @click="canRate(r) ? openRate(r) : openRecordDetail('fault', r)"
            >
              <div class="lc-head">
                <span class="lc-no"><em>工单编号</em><b>{{ r.faultNo || shortId(r.id) }}</b></span>
              </div>
              <div class="lc-title">{{ placeOnly(r) }}</div>
              <div class="lc-sub">{{ r.description || r.faultType || '故障申报' }}</div>
              <div class="lc-foot">
                <span><em>完成时间</em><b>{{ formatShortTime(r.finishTime || r.handleTime) }}</b></span>
                <span class="lc-rate" v-if="r.rating">
                  <em>评价</em>
                  <i v-for="n in 5" :key="n" :class="{ on: Number(r.rating) >= n }">★</i>
                </span>
                <button v-else-if="canRate(r)" type="button" class="lc-link" @click.stop="openRate(r)">评价</button>
              </div>
            </article>
          </div>
          <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】评价列表对齐示意图----------- -->
        </section>

        <section v-show="activeTab === 'myEquip'" class="pane pane-list">
          <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】设备列表对齐示意图----------- -->
          <div class="list-toolbar">
            <div class="list-search">
              <span class="ls-ico" aria-hidden="true">⌕</span>
              <input v-model="myEquipKeyword" type="search" placeholder="搜索设备名称 / 编码 / 地点" />
            </div>
            <button type="button" class="list-filter" aria-label="筛选">▽</button>
          </div>
          <div class="list-tabs">
            <button
              v-for="t in equipTabs"
              :key="t.key"
              type="button"
              class="list-tab"
              :class="{ on: equipFilter === t.key }"
              @click="equipFilter = t.key"
            >
              {{ t.label }}<template v-if="t.count != null">({{ t.count }})</template>
            </button>
          </div>
          <div class="list-body">
            <div v-if="myEquipLoading" class="empty-tip">加载中...</div>
            <div v-else-if="!filteredMyEquips.length" class="empty-tip">
              {{ myEquips.length ? '无匹配设备' : '当前账号暂无可见设备' }}
            </div>
            <article
              v-for="e in filteredMyEquips"
              :key="e.id"
              class="list-card"
              @click="goMyEquip(e)"
            >
              <div class="lc-head">
                <span class="lc-no"><em>设备编号</em><b>{{ e.equipCode || shortId(e.id) }}</b></span>
                <span class="lc-badge" :class="equipBadgeClass(e.status)">{{ e.status || '正常' }}</span>
              </div>
              <div class="lc-title">{{ e.location || '未填位置' }}</div>
              <div class="lc-sub">{{ e.equipName || '未命名设备' }}</div>
              <div class="lc-foot">
                <span><em>型号</em><b>{{ e.typeName || e.modelSpec || '-' }}</b></span>
                <span><em>客户</em><b>{{ e.customerName || '-' }}</b></span>
              </div>
            </article>
          </div>
          <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】设备列表对齐示意图----------- -->
        </section>
        <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】工单评价设备收入我的----------- -->

      </main>

      <nav class="bottom-nav">
        <!-- update-begin---author:hejg ---date:2026-08-19 for：【一物一码】底栏取消消息入口----------- -->
        <button type="button" :class="{ on: activeTab === 'archive' }" @click="onBottomNav('equip')">
          <span class="bn-ico">▣</span><span>设备</span>
        </button>
        <button type="button" :class="{ on: isMineArea }" @click="onBottomNav('mine')">
          <span class="bn-ico">☺</span><span>我的</span>
          <em v-if="isLoggedIn && pendingRateList.length">
            {{ pendingRateList.length > 9 ? '9+' : pendingRateList.length }}
          </em>
        </button>
        <!-- update-end---author:hejg ---date:2026-08-19 for：【一物一码】底栏取消消息入口----------- -->
      </nav>
      <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】扫码页视觉对齐海报----------- -->

      <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】退出登录手机底部确认----------- -->
      <div class="detail-mask" v-if="logoutVisible" @click="logoutVisible = false" />
      <div class="logout-sheet" :class="{ show: logoutVisible }" v-if="logoutVisible">
        <div class="sheet-handle" />
        <div class="logout-title">退出登录</div>
        <p class="logout-desc">确定退出当前账号吗？退出后仍可查看设备档案，报修等功能需重新登录。</p>
        <button type="button" class="btn danger block" :disabled="logoutBusy" @click="doLogout">
          {{ logoutBusy ? '退出中...' : '退出登录' }}
        </button>
        <button type="button" class="btn ghost block" :disabled="logoutBusy" @click="logoutVisible = false">取消</button>
      </div>
      <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】退出登录手机底部确认----------- -->

      <!-- 评价抽屉 -->
      <div class="detail-mask" v-if="rateVisible" @click="rateVisible = false" />
      <div class="detail-sheet" :class="{ show: rateVisible }" v-if="rateVisible && rateTarget">
        <div class="sheet-handle" />
        <div class="sheet-head">
          <div class="sheet-title">完成评价</div>
          <button type="button" class="sheet-close" @click="rateVisible = false">×</button>
        </div>
        <div class="sheet-body">
          <div class="stars">
            <button
              v-for="n in 5"
              :key="n"
              type="button"
              class="star"
              :class="{ on: rateForm.rating >= n }"
              @click="rateForm.rating = n"
            >
              ★
            </button>
          </div>
          <a-textarea v-model:value="rateForm.remark" :rows="3" placeholder="服务是否满意？欢迎留言" allow-clear />
          <button type="button" class="btn primary block" :disabled="ratingBusy" @click="submitRate">
            {{ ratingBusy ? '提交中...' : '提交评价' }}
          </button>
        </div>
      </div>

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
                    ? '服务处理中，请更新说明，完成后改为「已完成」'
                    : detailRecord.status === '已受理'
                      ? '已受理派单，请向下滑动在「处理操作」中继续服务'
                      : '工单待受理，请向下滑动完成受理派单'
                }}
              </template>
              <template v-else>
                工单{{ displayFaultStatus(detailRecord.status) }}，档案报修服务工单闭环跟踪中
              </template>
            </div>
            <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】无处理内容不展示处理信息----------- -->

            <!-- update-begin---author:hejg ---date:2026-08-17 for：【一物一码】详情内评价入口----------- -->
            <div class="section-block" v-if="detailRecord.status === '已完成'">
              <div class="section-head">
                <span class="section-tag handle">评价</span>
                <span class="section-name">服务评价</span>
              </div>
              <div class="d-row" v-if="detailRecord.rating">
                <span>星级</span>
                <b class="lc-rate detail-stars">
                  <i v-for="n in 5" :key="n" :class="{ on: Number(detailRecord.rating) >= n }">★</i>
                </b>
              </div>
              <div class="d-block" v-if="detailRecord.ratingRemark">
                <label>评价内容</label>
                <p>{{ detailRecord.ratingRemark }}</p>
              </div>
              <button
                v-if="canRate(detailRecord)"
                type="button"
                class="btn primary block"
                @click="openRate(detailRecord)"
              >
                评价
              </button>
            </div>
            <!-- update-end---author:hejg ---date:2026-08-17 for：【一物一码】详情内评价入口----------- -->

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
            <button type="button" class="btn primary" @click="goLogin">
              {{ activeTab === 'fault' ? '登录后申报' : '登录后操作' }}
            </button>
          </template>
          <template v-else-if="activeTab === 'fault' || activeTab === 'service'">
            <button type="button" class="btn primary" :disabled="submitting" @click="handlePrimaryAction">
              {{ submitting ? '提交中...' : activeTab === 'fault' ? '提交报修' : '提交服务记录' }}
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
  import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue';
  import { useRoute, useRouter } from 'vue-router';
  import { message } from 'ant-design-vue';
  import { defHttp } from '/@/utils/http/axios';
  import { getFileAccessHttpUrl } from '/@/utils/common/compUtils';
  import { ConfigEnum } from '/@/enums/httpEnum';
  import { useUserStore } from '/@/store/modules/user';
  import { getToken } from '/@/utils/auth';
  import { PageEnum } from '/@/enums/pageEnum';
  import { handleFault, rateFault } from '/@/views/asset/fault/fault.api';
  import { initDictOptions } from '/@/utils/dict';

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
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】报修有记录看进度+再次申报-----------
  const showFaultForm = ref(true);
  const faultProgressSteps = ['申报', '受理', '处理', '完成'];
  const equipFaultList = computed(() => faultList.value || []);
  const equipOpenFaults = computed(() =>
    equipFaultList.value.filter((r) => r.status === '待处理' || r.status === '已受理' || r.status === '处理中')
  );
  function faultStepIndex(r: any) {
    const st = r?.status;
    if (st === '已完成') return 3;
    if (st === '处理中') return 2;
    if (st === '已受理') return 1;
    return 0;
  }
  function syncFaultViewMode() {
    // 本设备已有申报：默认看进度；无记录：直接表单
    showFaultForm.value = !equipFaultList.value.length;
  }
  function openNewFaultForm() {
    showFaultForm.value = true;
    fillReporterDefaults();
    nextTick(() => {
      faultFormCardRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    });
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】报修有记录看进度+再次申报-----------
  const myEquips = ref<any[]>([]);
  const myReports = ref<any[]>([]);
  const myServices = ref<any[]>([]);
  const myEquipLoading = ref(false);
  const myServiceLoading = ref(false);
  const myEquipKeyword = ref('');
  const equipFilter = ref<'all' | 'ok' | 'bad' | 'off'>('all');
  const serviceFilter = ref<'all' | 'current' | 'ok' | 'bad'>('all');
  const serviceKeyword = ref('');
  const filteredMyEquips = computed(() => {
    const kw = myEquipKeyword.value.trim().toLowerCase();
    return myEquips.value.filter((e) => {
      const st = e.status || '正常';
      if (equipFilter.value === 'ok' && st !== '正常') return false;
      if (equipFilter.value === 'bad' && st !== '异常') return false;
      if (equipFilter.value === 'off' && st !== '停用') return false;
      if (!kw) return true;
      const hay = `${e.equipName || ''} ${e.equipCode || ''} ${e.location || ''} ${e.customerName || ''}`.toLowerCase();
      return hay.includes(kw);
    });
  });
  const errorMsg = ref('');
  // 未登录默认档案；登录后按角色放开菜单
  const activeTab = ref('archive');
  const tenantId = ref('');
  const equipCode = ref('');
  const isCustomer = ref(false);
  const isEngineer = ref(false);
  const canViewDrawing = ref(false);
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】工单筛选-----------
  const progressFilter = ref<'all' | 'pending' | 'doing' | 'done'>('all');
  const progressKeyword = ref('');
  const reportFilter = ref<'all' | 'pending' | 'doing' | 'done'>('all');
  const reportKeyword = ref('');
  const rateFilter = ref<'all' | 'pending' | 'done'>('all');
  const rateKeyword = ref('');
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】工单筛选-----------
  const isMsgArea = computed(() => activeTab.value === 'progress');
  const isMineArea = computed(
    () =>
      activeTab.value === 'mine' ||
      activeTab.value === 'rate' ||
      activeTab.value === 'myEquip' ||
      activeTab.value === 'reports' ||
      activeTab.value === 'services'
  );
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】列表页顶栏对齐工单示意图-----------
  const isListPage = computed(
    () =>
      activeTab.value === 'progress' ||
      activeTab.value === 'rate' ||
      activeTab.value === 'myEquip' ||
      activeTab.value === 'reports' ||
      activeTab.value === 'services'
  );
  const listPageTitle = computed(() => {
    if (activeTab.value === 'progress') return isStaff.value ? '工单处理' : '我的工单';
    if (activeTab.value === 'rate') return '我的评价';
    if (activeTab.value === 'myEquip') return '设备管理';
    if (activeTab.value === 'reports') return '我的故障';
    if (activeTab.value === 'services') return '我的服务';
    return '';
  });
  function backFromListPage() {
    openMinePage('hub');
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】列表页顶栏对齐工单示意图-----------
  const rateVisible = ref(false);
  const rateTarget = ref<any>(null);
  const ratingBusy = ref(false);
  const rateForm = reactive({ rating: 5, remark: '' });

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】未登录仅看档案-----------
  const isLoggedIn = computed(() => !!getToken());
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】未登录仅看档案-----------

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】H5记录详情-----------
  const detailVisible = ref(false);
  const detailKind = ref<'fault' | 'service'>('service');
  const detailRecord = ref<any>(null);
  const handleSubmitting = ref(false);
  const handleStatusOpts = ['待处理', '已受理', '处理中', '已完成'];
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
    () =>
      faultList.value.filter(
        (r) => r.status === '待处理' || r.status === '已受理' || r.status === '处理中'
      ).length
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
      //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】默认推进到下一状态-----------
      handleForm.status =
        record?.status === '待处理'
          ? '已受理'
          : record?.status === '已受理'
            ? '处理中'
            : record?.status || '处理中';
      //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】默认推进到下一状态-----------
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

  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】报修字段+字典类型-----------
  const faultForm = reactive({
    contactPhone: '',
    faultType: undefined as string | undefined,
    description: '',
    photos: '',
    expectTime: undefined as string | undefined,
  });
  const serviceForm = reactive({
    serviceType: '现场检查',
    result: '正常',
    description: '',
    photos: '',
  });
  const faultPhotos = ref<string[]>([]);
  const servicePhotos = ref<string[]>([]);
  const faultTypeOptions = ref<{ label: string; value: string }[]>([]);
  const expectTimeOptions = ref<{ label: string; value: string }[]>([]);

  function mapDictOptions(list: any[]): { label: string; value: string }[] {
    return (list || [])
      .map((it) => ({
        label: String(it.text ?? it.label ?? it.itemText ?? ''),
        value: String(it.value ?? it.itemValue ?? ''),
      }))
      .filter((it) => it.value);
  }

  async function loadFaultDicts() {
    try {
      const [types, expects] = await Promise.all([
        initDictOptions('asset_fault_type'),
        initDictOptions('asset_fault_expect'),
      ]);
      faultTypeOptions.value = mapDictOptions(Array.isArray(types) ? types : types?.result || []);
      expectTimeOptions.value = mapDictOptions(Array.isArray(expects) ? expects : expects?.result || []);
      if (!faultForm.expectTime && expectTimeOptions.value.length) {
        faultForm.expectTime = expectTimeOptions.value[0].value;
      }
    } catch {
      faultTypeOptions.value = [];
      expectTimeOptions.value = [];
    }
  }

  function fillReporterDefaults() {
    // 报修人不再展示，仅预填联系电话
    if (!faultForm.contactPhone) {
      faultForm.contactPhone = String(
        (userStore.getUserInfo as any)?.phone || (userStore.getUserInfo as any)?.telephone || ''
      );
    }
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】报修字段+字典类型-----------

  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】按登录权限放开菜单-----------
  const showServiceTab = computed(
    () => isLoggedIn.value && (isEngineer.value || (!isCustomer.value && !isEngineer.value))
  );
  const serviceTargetFault = computed(
    () =>
      faultList.value.find((r) => r.status === '已受理' || r.status === '处理中' || r.status === '待处理') ||
      faultList.value[0] ||
      null
  );
  const progressTabs = computed(() => {
    const pending = faultList.value.filter((r) => r.status === '待处理' || r.status === '已受理').length;
    const doing = faultList.value.filter((r) => r.status === '处理中').length;
    const done = faultList.value.filter((r) => r.status === '已完成').length;
    return [
      { key: 'all' as const, label: '全部', count: null as number | null },
      { key: 'pending' as const, label: '待处理', count: pending },
      { key: 'doing' as const, label: '处理中', count: doing },
      { key: 'done' as const, label: '已完成', count: done },
    ];
  });
  const filteredFaultList = computed(() => {
    const kw = progressKeyword.value.trim().toLowerCase();
    return faultList.value.filter((r) => {
      if (progressFilter.value === 'pending' && !(r.status === '待处理' || r.status === '已受理')) return false;
      if (progressFilter.value === 'doing' && r.status !== '处理中') return false;
      if (progressFilter.value === 'done' && r.status !== '已完成') return false;
      if (!kw) return true;
      const hay = `${r.faultNo || ''} ${r.reporter || ''} ${r.equipLocation || ''} ${r.description || ''} ${
        r.faultType || ''
      }`.toLowerCase();
      return hay.includes(kw);
    });
  });
  const pendingRateList = computed(() => faultList.value.filter((r) => canRate(r)));
  const ratedList = computed(
    () =>
      faultList.value.filter(
        (r) =>
          r?.status === '已完成' &&
          r?.rating &&
          r?.reporterUsername &&
          r.reporterUsername === userStore.getUserInfo?.username
      )
  );
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】列表筛选对齐示意图-----------
  const reportTabs = computed(() => {
    const list = myReports.value || [];
    const pending = list.filter((r) => r.status === '待处理' || r.status === '已受理').length;
    const doing = list.filter((r) => r.status === '处理中').length;
    const done = list.filter((r) => r.status === '已完成').length;
    return [
      { key: 'all' as const, label: '全部', count: null as number | null },
      { key: 'pending' as const, label: '待处理', count: pending },
      { key: 'doing' as const, label: '处理中', count: doing },
      { key: 'done' as const, label: '已完成', count: done },
    ];
  });
  const filteredMyReports = computed(() => {
    const kw = reportKeyword.value.trim().toLowerCase();
    return (myReports.value || []).filter((r) => {
      if (reportFilter.value === 'pending' && !(r.status === '待处理' || r.status === '已受理')) return false;
      if (reportFilter.value === 'doing' && r.status !== '处理中') return false;
      if (reportFilter.value === 'done' && r.status !== '已完成') return false;
      if (!kw) return true;
      const hay = `${r.faultNo || ''} ${r.equipLocation || ''} ${r.description || ''} ${r.faultType || ''}`.toLowerCase();
      return hay.includes(kw);
    });
  });
  const rateTabs = computed(() => {
    const pending = pendingRateList.value.length;
    const done = ratedList.value.length;
    return [
      { key: 'all' as const, label: '全部', count: null as number | null },
      { key: 'pending' as const, label: '待评价', count: pending },
      { key: 'done' as const, label: '已评价', count: done },
    ];
  });
  const filteredRateList = computed(() => {
    const base =
      rateFilter.value === 'pending'
        ? pendingRateList.value
        : rateFilter.value === 'done'
          ? ratedList.value
          : [...pendingRateList.value, ...ratedList.value];
    const kw = rateKeyword.value.trim().toLowerCase();
    if (!kw) return base;
    return base.filter((r) => {
      const hay = `${r.faultNo || ''} ${r.equipLocation || ''} ${r.description || ''} ${r.faultType || ''}`.toLowerCase();
      return hay.includes(kw);
    });
  });
  const equipTabs = computed(() => {
    const ok = myEquips.value.filter((e) => (e.status || '正常') === '正常').length;
    const bad = myEquips.value.filter((e) => e.status === '异常').length;
    const off = myEquips.value.filter((e) => e.status === '停用').length;
    return [
      { key: 'all' as const, label: '全部', count: null as number | null },
      { key: 'ok' as const, label: '正常', count: ok },
      { key: 'bad' as const, label: '异常', count: bad },
      { key: 'off' as const, label: '停用', count: off },
    ];
  });
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】我的服务筛选-----------
  const serviceTabs = computed(() => {
    const curId = equip.value?.id;
    const current = curId ? myServices.value.filter((s) => s.equipId === curId).length : 0;
    const ok = myServices.value.filter((s) => (s.result || '正常') === '正常').length;
    const bad = myServices.value.filter((s) => s.result === '异常').length;
    return [
      { key: 'all' as const, label: '全部', count: null as number | null },
      { key: 'current' as const, label: '当前设备', count: current },
      { key: 'ok' as const, label: '正常', count: ok },
      { key: 'bad' as const, label: '异常', count: bad },
    ];
  });
  const filteredMyServices = computed(() => {
    const kw = serviceKeyword.value.trim().toLowerCase();
    const curId = equip.value?.id;
    return myServices.value.filter((s) => {
      const st = s.result || '正常';
      if (serviceFilter.value === 'current' && (!curId || s.equipId !== curId)) return false;
      if (serviceFilter.value === 'ok' && st !== '正常') return false;
      if (serviceFilter.value === 'bad' && st !== '异常') return false;
      if (!kw) return true;
      const hay = `${s.equipName || ''} ${s.equipCode || ''} ${s.serviceType || ''} ${s.description || ''} ${s.engineer || ''}`.toLowerCase();
      return hay.includes(kw);
    });
  });
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】我的服务筛选-----------
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】列表筛选对齐示意图-----------
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】我的申报=本人提交-----------
  const myReportList = computed(() => myReports.value);
  // 角标：仅未完成故障；设备仅异常
  const myOpenFaultCount = computed(
    () =>
      myReports.value.filter((r) => r.status === '待处理' || r.status === '已受理' || r.status === '处理中').length
  );
  const myAbnormalEquipCount = computed(() => myEquips.value.filter((e) => e.status === '异常').length);
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】我的申报=本人提交-----------
  const faultFormCardRef = ref<HTMLElement | null>(null);
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】H5顶部轮播-----------
  const banners = [
    {
      key: 'archive',
      tone: 'a',
      kicker: 'DEVICE ARCHIVE',
      title: '出厂建档 · 扫码即达',
      desc: '设备身份、参数与资料一屏掌握',
      art: '<svg viewBox="0 0 120 90" width="108" height="80"><defs><linearGradient id="g1" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#fff" stop-opacity=".95"/><stop offset="100%" stop-color="#bfdbfe" stop-opacity=".55"/></linearGradient></defs><rect x="28" y="18" width="64" height="52" rx="10" fill="url(#g1)"/><path d="M40 34h40M40 44h28M40 54h34" stroke="#1e3a8a" stroke-width="3" stroke-linecap="round" opacity=".55"/><circle cx="86" cy="24" r="10" fill="#93c5fd" opacity=".9"/></svg>',
    },
    {
      key: 'fault',
      tone: 'b',
      kicker: 'FAST REPAIR',
      title: '故障申报 · 快速响应',
      desc: '拍照描述一键提交，进度全程可追',
      art: '<svg viewBox="0 0 120 90" width="108" height="80"><circle cx="62" cy="44" r="28" fill="rgba(255,255,255,.22)"/><path d="M48 46l10 10 20-24" fill="none" stroke="#fff" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/><rect x="78" y="18" width="22" height="16" rx="4" fill="#fff" opacity=".85"/></svg>',
    },
    {
      key: 'service',
      tone: 'c',
      kicker: 'ON-SITE SERVICE',
      title: '现场服务 · 工单闭环',
      desc: '服务结果回传，评价一次完成',
      art: '<svg viewBox="0 0 120 90" width="108" height="80"><path d="M34 58c8-22 44-22 52 0" fill="none" stroke="#fff" stroke-width="4" stroke-linecap="round" opacity=".7"/><circle cx="46" cy="38" r="10" fill="#fff" opacity=".9"/><circle cx="74" cy="38" r="10" fill="#c7d2fe" opacity=".95"/><rect x="30" y="58" width="60" height="12" rx="6" fill="rgba(255,255,255,.28)"/></svg>',
    },
  ];
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】H5顶部轮播-----------
  const tabIcons = {
    archive:
      '<svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 7h16v12H4z"/><path d="M8 7V5h8v2"/></svg>',
    fault:
      '<svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="3"/><path d="M5 20c1.5-3.5 4-5 7-5s5.5 1.5 7 5"/></svg>',
    progress:
      '<svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"><path d="M8 6h12M8 12h12M8 18h12"/><path d="M4 6h.01M4 12h.01M4 18h.01"/></svg>',
    service:
      '<svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 7l3 3-8 8H6v-3l8-8z"/></svg>',
  };

  function onQuickReport() {
    if (!isLoggedIn.value) {
      message.info('请先登录后再申报');
      goLogin();
      return;
    }
    activeTab.value = 'fault';
    fillReporterDefaults();
    nextTick(() => {
      faultFormCardRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    });
  }

  function displayFaultStatus(st?: string) {
    if (st === '待处理') return '待受理';
    return st || '待受理';
  }

  function listFaultStatus(st?: string) {
    if (st === '已受理') return '待处理';
    return st || '待处理';
  }

  function shortId(id?: string) {
    return (id || '').slice(-8).toUpperCase() || '--------';
  }

  function formatTime(t?: string) {
    if (!t) return '-';
    return String(t).replace('T', ' ').slice(0, 16);
  }

  function formatShortTime(t?: string) {
    if (!t) return '-';
    const s = String(t).replace('T', ' ');
    // MM-DD HH:mm
    if (s.length >= 16) return s.slice(5, 16);
    return s.slice(0, 16);
  }

  function placeLine(r: any) {
    const loc = r.equipLocation || equip.value?.location || '';
    const name = r.equipName || equip.value?.equipName || '设备';
    return loc ? `${loc} · ${name}` : name;
  }

  function placeOnly(r: any) {
    return r.equipLocation || equip.value?.location || r.equipName || equip.value?.equipName || '未填地点';
  }

  function faultThumb(r: any) {
    const raw = r.photos ? String(r.photos).split(',')[0] : images.value[0] || '';
    return raw ? (raw.startsWith('http') || raw.startsWith('data:') ? raw : getFileAccessHttpUrl(raw)) : '';
  }

  function badgeClass(st?: string) {
    if (st === '已完成') return 'ok';
    if (st === '处理中') return 'ing';
    if (st === '已受理') return 'ing';
    return 'wait';
  }

  function equipBadgeClass(st?: string) {
    if (st === '异常') return 'wait';
    if (st === '停用') return 'mute';
    return 'ok';
  }

  function canRate(r: any) {
    return (
      isLoggedIn.value &&
      r?.status === '已完成' &&
      !r?.rating &&
      r?.reporterUsername &&
      r.reporterUsername === userStore.getUserInfo?.username
    );
  }

  function openRate(r: any) {
    if (!isLoggedIn.value) {
      goLogin();
      return;
    }
    rateTarget.value = r;
    rateForm.rating = 5;
    rateForm.remark = '';
    rateVisible.value = true;
  }

  async function submitRate() {
    if (!rateTarget.value?.id) return;
    if (!rateForm.rating || rateForm.rating < 1) {
      message.warning('请选择星级');
      return;
    }
    ratingBusy.value = true;
    try {
      //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】评价走H5 public接口-----------
      await rateFault({
        id: rateTarget.value.id,
        rating: rateForm.rating,
        ratingRemark: rateForm.remark,
      });
      //update-end---author:hejg ---date:2026-08-17 for：【一物一码】评价走H5 public接口-----------
      message.success('感谢您的评价');
      rateVisible.value = false;
      // 同步详情里的评价展示
      if (detailRecord.value?.id === rateTarget.value.id) {
        detailRecord.value = {
          ...detailRecord.value,
          rating: rateForm.rating,
          ratingRemark: rateForm.remark,
        };
      }
      await loadProgress();
      await loadMyReports();
    } finally {
      ratingBusy.value = false;
    }
  }

  /**
   * 顶部菜单：档案 / 报修 / 服务；工单·评价·设备在「我的」
   */
  const visibleTabs = computed(() => {
    const locked = !isLoggedIn.value;
    const tabs: { key: string; label: string; icon: string; locked?: boolean }[] = [
      { key: 'archive', label: '档案', icon: tabIcons.archive, locked: false },
      { key: 'fault', label: '报修', icon: tabIcons.fault, locked },
    ];
    if (showServiceTab.value) {
      tabs.push({ key: 'service', label: '服务', icon: tabIcons.service, locked: false });
    }
    return tabs;
  });

  // 退出登录后强制回档案；登录后仍默认停留档案
  watch(isLoggedIn, (ok) => {
    if (!ok) {
      activeTab.value = 'archive';
      myEquips.value = [];
      myReports.value = [];
      myServices.value = [];
    } else {
      //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】登录后默认档案Tab-----------
      fillReporterDefaults();
      loadFaultDicts();
      loadProgress();
      //update-end---author:hejg ---date:2026-08-17 for：【一物一码】登录后默认档案Tab-----------
    }
  });
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】按登录权限放开菜单-----------

  // 表单内已有提交按钮，不再使用底部 sticky CTA
  const showCta = computed(() => false);

  function goLogin() {
    const redirect = encodeURIComponent(route.fullPath);
    router.push(`${PageEnum.BASE_LOGIN}?redirect=${redirect}`);
  }

  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】我的-退出登录-----------
  const logoutVisible = ref(false);
  const logoutBusy = ref(false);
  function confirmLogout() {
    logoutVisible.value = true;
  }
  async function doLogout() {
    if (logoutBusy.value) return;
    logoutBusy.value = true;
    try {
      await userStore.logout(false);
      logoutVisible.value = false;
      message.success('已退出登录');
    } finally {
      logoutBusy.value = false;
    }
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】我的-退出登录-----------

  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】我的菜单入口-----------
  async function loadMyReports() {
    if (!isLoggedIn.value) {
      myReports.value = [];
      return;
    }
    try {
      const res = await defHttp.get(
        { url: '/asset/public/fault/myList', headers: tenantHeaders() },
        { errorMessageMode: 'none' }
      );
      myReports.value = Array.isArray(res) ? res : res?.records || res?.list || [];
    } catch {
      myReports.value = [];
    }
  }

  async function loadMyEquips() {
    if (!isLoggedIn.value) {
      myEquips.value = [];
      return;
    }
    myEquipLoading.value = true;
    try {
      const res = await defHttp.get(
        {
          url: '/asset/public/equip/myList',
          headers: tenantHeaders(),
        },
        { errorMessageMode: 'none' }
      );
      myEquips.value = Array.isArray(res) ? res : res?.records || res?.list || [];
    } catch {
      myEquips.value = [];
    } finally {
      myEquipLoading.value = false;
    }
  }

  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】加载我的服务-----------
  async function loadMyServices() {
    if (!isLoggedIn.value) {
      myServices.value = [];
      return;
    }
    myServiceLoading.value = true;
    try {
      const curId = equip.value?.id;
      const [res, curServices] = await Promise.all([
        defHttp.get(
          {
            url: '/asset/public/service/myList',
            params: { equipId: curId || undefined },
            headers: tenantHeaders(),
          },
          { errorMessageMode: 'none' }
        ),
        curId
          ? defHttp.get(
              {
                url: '/asset/public/service/list',
                params: { equipId: curId, tenantId: tenantId.value || equip.value?.tenantId },
                headers: tenantHeaders(),
              },
              { errorMessageMode: 'none', withToken: true }
            )
          : Promise.resolve([]),
      ]);
      const fromMine = Array.isArray(res) ? res : res?.records || res?.list || [];
      const fromCur = Array.isArray(curServices) ? curServices : curServices?.records || curServices?.list || [];
      // 当前设备服务优先合并，避免权限接口漏数据
      const map = new Map<string, any>();
      for (const s of fromCur) {
        if (s?.id) map.set(s.id, s);
      }
      for (const s of fromMine) {
        if (s?.id && !map.has(s.id)) map.set(s.id, s);
      }
      myServices.value = Array.from(map.values());
      if (curId) {
        serviceList.value = fromCur;
      }
    } catch {
      myServices.value = [];
    } finally {
      myServiceLoading.value = false;
    }
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】加载我的服务-----------

  async function openMinePage(page: 'hub' | 'orders' | 'rate' | 'equip' | 'reports' | 'services') {
    if (!isLoggedIn.value && page !== 'hub') {
      message.info('请先登录');
      goLogin();
      return;
    }
    if (page === 'hub') {
      activeTab.value = 'mine';
      loadMyEquips();
      loadMyReports();
      loadMyServices();
      loadProgress();
      return;
    }
    if (page === 'orders') {
      activeTab.value = 'progress';
      await loadProgress();
      return;
    }
    if (page === 'rate') {
      activeTab.value = 'rate';
      await loadProgress();
      await loadMyReports();
      return;
    }
    if (page === 'reports') {
      activeTab.value = 'reports';
      await loadMyReports();
      return;
    }
    if (page === 'services') {
      activeTab.value = 'services';
      serviceFilter.value = equip.value?.id ? 'current' : 'all';
      await loadMyServices();
      return;
    }
    myEquipKeyword.value = '';
    activeTab.value = 'myEquip';
    await loadMyEquips();
  }

  function goMyEquip(e: any) {
    const code = e?.equipCode;
    if (!code) return;
    if (code === equip.value?.equipCode) {
      activeTab.value = 'archive';
      return;
    }
    router.push({
      path: '/asset-h5/equip',
      query: {
        code,
        tenantId: tenantId.value || e.tenantId || undefined,
        tab: 'archive',
      },
    });
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】我的菜单入口-----------

  function onTabClick(t: { key: string; locked?: boolean }) {
    if (t.locked) {
      message.info('请先登录后使用该功能');
      goLogin();
      return;
    }
    activeTab.value = t.key;
    if (t.key === 'fault') {
      loadProgress().then(() => syncFaultViewMode());
      fillReporterDefaults();
      loadFaultDicts();
    }
  }

  function onBottomNav(key: 'equip' | 'msg' | 'mine') {
    if (key === 'equip') {
      activeTab.value = 'archive';
      return;
    }
    if (!isLoggedIn.value) {
      message.info('请先登录');
      goLogin();
      return;
    }
    if (key === 'msg') {
      // 消息：工单动态 / 工单处理
      openMinePage('orders');
      return;
    }
    openMinePage('hub');
    loadProgress();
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
    // 访客/客户：只展示允许客户可见的参数
    const asCustomer = !isLoggedIn.value || (isCustomer.value && !isEngineer.value);
    return list.filter((f) => {
      if (f.scanShow === 0) return false;
      if (asCustomer && f.customerShow === 0) return false;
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
    if (s === '处理中' || s === '已受理') return 'doing';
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
    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】报修提交对齐宣传图字段-----------
    const reporter = defaultName();
    if (!reporter) {
      message.warning('未获取到登录用户，请重新登录');
      return;
    }
    if (!faultForm.faultType) {
      message.warning('请选择故障类型');
      return;
    }
    if (!faultForm.description?.trim()) {
      message.warning('请填写故障描述');
      return;
    }
    if (!faultForm.photos) {
      message.warning('请拍摄现场照片');
      return;
    }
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
            contactPhone: faultForm.contactPhone?.trim() || undefined,
            expectTime: faultForm.expectTime,
            reporterUsername: userStore.getUserInfo?.username,
            faultType: faultForm.faultType,
            description: faultForm.description,
            photos: faultForm.photos,
          },
          headers: tenantHeaders(),
        },
        { successMessageMode: 'none' }
      );
      message.success('报修已提交');
      faultForm.description = '';
      faultForm.faultType = undefined;
      syncPhotos('fault', []);
      showFaultForm.value = false;
      activeTab.value = 'fault';
      await loadProgress();
      await loadMyReports();
    } finally {
      submitting.value = false;
    }
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码】报修提交对齐宣传图字段-----------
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
            faultId: serviceTargetFault.value?.id,
          },
          headers: tenantHeaders(),
        },
        { successMessageMode: 'none' }
      );
      message.success('服务记录已提交');
      serviceForm.description = '';
      syncPhotos('service', []);
      await loadProgress();
      await loadMyServices();
      await openMinePage('services');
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
      // 访客档案与登录客户一致：保留后端下发的 canViewDrawing
      return;
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】未登录不赋工程师/客户角色-----------
    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】按后端角色赋值，登录兜底工作人员-----------
    isCustomer.value = !!(res?.isCustomerContact ?? res?.isCustomer ?? res?.customer);
    isEngineer.value = !!(res?.isEngineer ?? res?.engineer);
    // 后端未识别登录（IgnoreAuth 两端均为 false）时：已登录且本地有用户信息才兜底为工作人员
    const localName = String(userStore.getUserInfo?.username || '').trim();
    if (isLoggedIn.value && localName && !isEngineer.value && !isCustomer.value) {
      isEngineer.value = true;
      isCustomer.value = false;
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】按后端角色赋值，登录兜底工作人员-----------
    if (isCustomer.value && !isEngineer.value) {
      canViewDrawing.value = !!(equip.value?.customerCanViewDrawing === 1 || canViewDrawing.value);
    } else if (isEngineer.value) {
      canViewDrawing.value = true;
    }
  }

  onMounted(async () => {
    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】兼容equipCode与tab入参-----------
    equipCode.value = String(route.query.code || route.query.equipCode || '');
    tenantId.value = String(route.query.tenantId || '');
    const tabQ = String(route.query.tab || '');
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】兼容equipCode与tab入参-----------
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
      } else {
        if (!tenantId.value && equip.value.tenantId != null && equip.value.tenantId !== '') {
          tenantId.value = String(equip.value.tenantId);
        }
        //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】按登录放开菜单-----------
        //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】扫码进入默认档案Tab-----------
        if (isLoggedIn.value) {
          fillReporterDefaults();
          await loadFaultDicts();
          await loadProgress();
        }
        if (tabQ === 'fault' || tabQ === 'service' || tabQ === 'archive' || tabQ === 'mine') {
          activeTab.value = tabQ;
          if (tabQ === 'fault') syncFaultViewMode();
        } else if (tabQ === 'progress' || tabQ === 'order' || tabQ === 'orders') {
          await openMinePage('orders');
        } else if (tabQ === 'rate') {
          await openMinePage('rate');
        } else if (tabQ === 'reports' || tabQ === 'report' || tabQ === 'faults') {
          await openMinePage('reports');
        } else if (tabQ === 'services' || tabQ === 'serviceList') {
          await openMinePage('services');
        } else if (tabQ === 'myEquip' || tabQ === 'equip') {
          await openMinePage('equip');
        } else {
          activeTab.value = 'archive';
        }
        //update-end---author:hejg ---date:2026-08-17 for：【一物一码】扫码进入默认档案Tab-----------
        //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】按登录放开菜单-----------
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
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】H5简洁科技风布局-----------
  .asset-h5 {
    /* 固定浅色，不跟随系统深色模式 */
    color-scheme: light only;
    forced-color-adjust: none;
    -webkit-text-size-adjust: 100%;
    text-size-adjust: 100%;
    /* 手机字号基准：小屏略收，常规 16px，大屏不放大过多 */
    --fs: clamp(15px, 4vw, 16px);
    --fs-sm: clamp(12px, 3.2vw, 13px);
    --fs-md: clamp(14px, 3.6vw, 15px);
    --fs-lg: clamp(17px, 4.6vw, 20px);
    --fs-xl: clamp(18px, 5vw, 22px);
    --p: #2f6bff;
    --p-dark: #1d4ed8;
    --p-light: #60a5fa;
    --p-soft: rgba(47, 107, 255, 0.12);
    --p-glow: rgba(47, 107, 255, 0.22);
    --bg: #eef3fb;
    --card: #ffffff;
    /* 字色层级：避免纯黑突兀，与浅蓝背景协调 */
    --text: #3f4b5f;
    --text-strong: #334155;
    --text-mid: #526277;
    --sub: #7b8798;
    --muted: #94a3b8;
    --line: #e2e8f0;
    --radius: 16px;
    --pad: clamp(12px, 3.2vw, 18px);
    --tap: 44px;
    min-height: 100vh;
    min-height: 100dvh;
    background:
      radial-gradient(1200px 420px at 10% -10%, rgba(96, 165, 250, 0.28), transparent 55%),
      radial-gradient(900px 380px at 100% 0%, rgba(47, 107, 255, 0.16), transparent 50%),
      linear-gradient(180deg, #f7f9ff 0%, #eef3fb 42%, #e8eef8 100%);
    color: var(--text);
    font-size: var(--fs);
    line-height: 1.45;
    box-sizing: border-box;
    -webkit-tap-highlight-color: transparent;
    font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Hiragino Sans GB', 'Segoe UI', 'Microsoft YaHei',
      sans-serif;
    padding-bottom: calc(64px + env(safe-area-inset-bottom));

    /* 控件也强制浅色，避免 iOS/Android 深色模式改色 */
    :deep(input),
    :deep(textarea),
    :deep(select),
    :deep(.ant-input),
    :deep(.ant-input-affix-wrapper),
    :deep(.ant-select-selector) {
      color-scheme: light;
      background-color: #fff !important;
      color: var(--text) !important;
    }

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

    // 输入框 16px，避免 iOS 自动放大；颜色固定浅色
    :deep(.ant-input),
    :deep(.ant-input-affix-wrapper),
    :deep(textarea.ant-input) {
      font-size: 16px !important;
      border-radius: 12px;
      background-color: #fff !important;
      color: var(--text) !important;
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
      box-shadow: 0 0 0 2px var(--p-soft) !important;
    }
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】H5简洁科技风布局-----------

  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】海报级视觉-----------
  .app-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: calc(12px + env(safe-area-inset-top)) 16px 12px;
    background: rgba(255, 255, 255, 0.72);
    backdrop-filter: blur(16px);
    -webkit-backdrop-filter: blur(16px);
    border-bottom: 1px solid rgba(255, 255, 255, 0.55);
  }
  .brand {
    display: flex;
    align-items: center;
    gap: 10px;
  }
  .brand-mark {
    width: 10px;
    height: 10px;
    border-radius: 3px;
    background: linear-gradient(135deg, #60a5fa, #2563eb);
    box-shadow: 0 0 0 4px rgba(47, 107, 255, 0.15), 0 0 18px rgba(47, 107, 255, 0.45);
  }
  .app-title {
    font-size: var(--fs-xl);
    font-weight: 600;
    letter-spacing: 0.04em;
    color: var(--text-strong);
  }
  .slogan {
    display: none;
  }
  .app-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }
  .ico-btn {
    position: relative;
    width: 40px;
    height: 40px;
    border: 1px solid rgba(148, 163, 184, 0.25);
    border-radius: 12px;
    background: rgba(255, 255, 255, 0.85);
    color: var(--text-strong);
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }
  .ico-btn em {
    position: absolute;
    top: 2px;
    right: 2px;
    min-width: 16px;
    height: 16px;
    padding: 0 4px;
    border-radius: 8px;
    background: #ff4d4f;
    color: #fff;
    font-size: 10px;
    line-height: 16px;
    font-style: normal;
  }
  .login-chip {
    height: 32px;
    padding: 0 14px;
    border-radius: 999px;
    border: 0;
    background: linear-gradient(135deg, #60a5fa, #2f6bff);
    color: #fff;
    font-size: 13px;
    font-weight: 600;
    box-shadow: 0 8px 18px rgba(47, 107, 255, 0.28);
  }
  .seg-tabs {
    display: flex;
    gap: 4px;
    margin: 10px var(--pad) 4px;
    padding: 5px;
    background: rgba(255, 255, 255, 0.7);
    border: 1px solid rgba(255, 255, 255, 0.8);
    border-radius: 14px;
    box-shadow: 0 8px 24px rgba(15, 23, 42, 0.04);
    backdrop-filter: blur(10px);
  }
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】H5顶部轮播样式-----------
  .banner-wrap {
    margin: calc(10px + env(safe-area-inset-top)) var(--pad) 0;
    border-radius: 16px;
    overflow: hidden;
    box-shadow: 0 12px 28px rgba(37, 99, 235, 0.12);
  }
  .banner-wrap :deep(.slick-slide) {
    pointer-events: auto;
  }
  .banner-wrap :deep(.slick-dots) {
    bottom: 8px;
    margin: 0;
  }
  .banner-wrap :deep(.slick-dots li button) {
    width: 6px;
    height: 6px;
    border-radius: 999px;
    background: rgba(255, 255, 255, 0.55);
    opacity: 1;
  }
  .banner-wrap :deep(.slick-dots li.slick-active button) {
    width: 16px;
    background: #fff;
  }
  .banner-slide {
    position: relative;
    display: flex !important;
    align-items: center;
    justify-content: space-between;
    min-height: 115px;
    padding: 16px 16px 25px;
    color: #fff;
    overflow: hidden;
  }
  .banner-slide.tone-a {
    background: linear-gradient(125deg, #3b82f6 0%, #2563eb 48%, #1d4ed8 100%);
  }
  .banner-slide.tone-b {
    background: linear-gradient(125deg, #0ea5e9 0%, #2563eb 55%, #1e40af 100%);
  }
  .banner-slide.tone-c {
    background: linear-gradient(125deg, #6366f1 0%, #3b82f6 50%, #2563eb 100%);
  }
  .banner-copy {
    position: relative;
    z-index: 1;
    max-width: 68%;
  }
  .banner-kicker {
    font-size: var(--fs-sm);
    opacity: 0.86;
    letter-spacing: 0.08em;
  }
  .banner-title {
    margin-top: 6px;
    font-size: var(--fs-lg);
    font-weight: 760;
    line-height: 1.25;
    letter-spacing: 0.02em;
  }
  .banner-desc {
    margin-top: 6px;
    font-size: var(--fs-sm);
    opacity: 0.9;
    line-height: 1.4;
  }
  .banner-art {
    position: absolute;
    right: 8px;
    bottom: 6px;
    opacity: 0.95;
    pointer-events: none;
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】H5顶部轮播样式-----------
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】我的菜单样式-----------
  .mine-user {
    .mu-name {
      font-size: 18px;
      font-weight: 600;
      color: var(--text-strong);
    }
    .mu-sub {
      margin-top: 4px;
      font-size: 13px;
      color: var(--sub);
    }
  }
  .mine-menu {
    padding: 4px 8px;
  }
  .mine-item {
    width: 100%;
    display: flex;
    align-items: center;
    gap: 12px;
    min-height: 64px;
    padding: 10px 8px;
    border: none;
    border-bottom: 1px solid var(--line);
    background: transparent;
    text-align: left;
    cursor: pointer;
    &:last-child {
      border-bottom: none;
    }
    .mi-ico {
      width: 36px;
      height: 36px;
      border-radius: 10px;
      background: var(--p-soft);
      color: var(--p-dark);
      display: inline-flex;
      align-items: center;
      justify-content: center;
      font-size: 16px;
      flex-shrink: 0;
    }
    .mi-txt {
      flex: 1;
      min-width: 0;
      b {
        display: block;
        font-size: 15px;
        font-weight: 600;
        color: var(--text-strong);
      }
      em {
        display: block;
        margin-top: 2px;
        font-style: normal;
        font-size: 12px;
        color: var(--muted);
      }
    }
    .mi-badge {
      min-width: 20px;
      height: 20px;
      padding: 0 6px;
      border-radius: 999px;
      background: #ef4444;
      color: #fff;
      font-size: 11px;
      font-style: normal;
      line-height: 20px;
      text-align: center;
    }
    .mi-arrow {
      color: var(--muted);
      font-size: 20px;
    }
    &.mine-logout {
      .mi-ico {
        background: #fee2e2;
        color: #dc2626;
      }
      .mi-txt b {
        color: #dc2626;
      }
    }
  }
  .mine-sub-head {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
    .head-more {
      margin-left: auto;
    }
  }
  .back-link {
    border: none;
    background: transparent;
    color: var(--p);
    font-size: 14px;
    padding: 0;
    cursor: pointer;
  }
  .mine-sub-title {
    font-size: 16px;
    font-weight: 700;
  }
  .equip-row {
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    min-height: 56px;
    padding: 10px 0;
    border: none;
    border-bottom: 1px solid var(--line);
    background: transparent;
    text-align: left;
    cursor: pointer;
    &:last-child {
      border-bottom: none;
    }
    .er-name {
      font-size: 15px;
      font-weight: 600;
    }
    .er-meta {
      margin-top: 2px;
      font-size: 12px;
      color: var(--sub);
    }
    .er-arrow {
      color: var(--muted);
      font-size: 20px;
    }
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】我的菜单样式-----------
  .seg-item {
    flex: 1;
    height: 40px;
    border: 0;
    border-radius: 11px;
    background: transparent;
    color: var(--sub);
    font-size: var(--fs-sm);
    font-weight: 600;
    letter-spacing: 0.02em;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 5px;
    transition: all 0.2s ease;
  }
  .seg-item.on {
    background: linear-gradient(180deg, #ffffff, #f3f7ff);
    color: var(--p-dark);
    box-shadow: 0 4px 14px rgba(47, 107, 255, 0.16);
  }
  .seg-item.locked {
    opacity: 0.5;
    color: var(--muted);
  }
  .seg-item .lock {
    display: none;
  }
  .perm-tip {
    display: none;
  }
  .seg-ico {
    display: inline-flex;
  }
  .content.poster {
    max-width: 560px;
    margin: 0 auto;
    padding: 14px 14px 28px;
    &.is-list {
      padding: 0 0 28px;
      background: #f3f4f6;
    }
  }
  .pane-list {
    gap: 0 !important;
  }
  .promo-banner {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 18px 16px;
    margin-bottom: 12px;
    border-radius: 16px;
    background: linear-gradient(135deg, #60a5fa 0%, #3b82f6 55%, #2563eb 100%);
    color: #fff;
    box-shadow: 0 12px 28px var(--p-glow);
  }
  .promo-title {
    font-size: 20px;
    font-weight: 800;
    line-height: 1.25;
  }
  .promo-sub {
    margin-top: 8px;
    font-size: 12px;
    opacity: 0.92;
  }
  .promo-cta {
    display: inline-block;
    margin-top: 14px;
    padding: 7px 14px;
    border-radius: 16px;
    background: #fff;
    color: var(--p-dark);
    font-size: 13px;
    font-weight: 700;
  }
  .flow-card .card-title {
    margin-bottom: 14px;
  }
  .flow4 {
    display: flex;
  }
  .f4-item {
    position: relative;
    flex: 1;
    text-align: center;
    padding: 0 2px;
  }
  .f4-no {
    width: 28px;
    height: 28px;
    margin: 0 auto 6px;
    border-radius: 50%;
    background: var(--p-soft);
    color: var(--p);
    line-height: 28px;
    font-size: 13px;
    font-weight: 700;
  }
  .f4-title {
    font-size: 12px;
    font-weight: 700;
    color: var(--text-strong);
  }
  .f4-sub {
    margin-top: 2px;
    font-size: 10px;
    color: var(--muted);
  }
  .f4-line {
    position: absolute;
    top: 14px;
    left: calc(50% + 18px);
    width: calc(100% - 36px);
    border-top: 2px dotted #d9dee8;
  }
  .card-h-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
  }
  .card-title.no-mb {
    margin-bottom: 0;
  }
  .more-link {
    border: 0;
    background: transparent;
    color: var(--p);
    font-size: 13px;
  }
  .todo {
    color: #cf1322;
    font-size: 12px;
    font-style: normal;
  }
  .wo-card {
    border: 1px solid #eef0f4;
    border-radius: 12px;
    padding: 12px;
    margin-bottom: 10px;
    background: #fff;
    box-shadow: 0 2px 8px rgba(15, 23, 42, 0.04);
  }
  .wo-main {
    display: flex;
    gap: 10px;
  }
  .wo-thumb {
    width: 64px;
    height: 64px;
    border-radius: 8px;
    overflow: hidden;
    background: #f0f2f5;
    flex-shrink: 0;
  }
  .wo-thumb img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .wo-thumb.ph,
  .eb-thumb.ph {
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(145deg, #dbeafe, #eff6ff);
    color: var(--p);
    font-size: 12px;
  }
  .ph-ico {
    font-size: 22px;
    opacity: 0.85;
  }
  .wo-top {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 4px;
  }
  .badge {
    font-size: 11px;
    padding: 1px 6px;
    border-radius: 4px;
    font-weight: 600;
  }
  .badge.wait {
    background: #fff7e6;
    color: #d48806;
  }
  .badge.ing {
    background: #e6f4ff;
    color: #1677ff;
  }
  .badge.ok {
    background: #f6ffed;
    color: #389e0d;
  }
  .badge.mute {
    background: #f5f5f5;
    color: var(--muted);
  }
  .wo-no {
    font-weight: 700;
    font-size: 13px;
    color: var(--text-strong);
  }
  .wo-place {
    font-size: 13px;
    font-weight: 600;
    color: var(--text-strong);
  }
  .wo-desc {
    margin-top: 4px;
    font-size: 12px;
    color: var(--sub);
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  .wo-time {
    margin-top: 6px;
    font-size: 11px;
    color: var(--muted);
  }
  .wo-act {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 10px;
  }
  .btn.outline {
    height: 30px;
    padding: 0 12px;
    border-radius: 8px;
    border: 1px solid #d0d5dd;
    background: #fff;
    color: var(--text-strong);
    font-size: 12px;
    font-weight: 600;
  }
  .btn.solid {
    height: 30px;
    padding: 0 12px;
    border-radius: 8px;
    border: 0;
    background: var(--p);
    color: #fff;
    font-size: 12px;
    font-weight: 600;
  }
  .equip-brief {
    display: flex;
    gap: 14px;
    align-items: center;
  }
  .hero-card {
    position: relative;
    overflow: hidden;
    background:
      linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(239, 246, 255, 0.9)),
      linear-gradient(120deg, rgba(96, 165, 250, 0.18), transparent 40%);
    border: 1px solid rgba(191, 219, 254, 0.7);
    box-shadow: 0 12px 32px rgba(37, 99, 235, 0.08);
  }
  .hero-card::after {
    content: '';
    position: absolute;
    right: -40px;
    top: -40px;
    width: 140px;
    height: 140px;
    border-radius: 50%;
    background: radial-gradient(circle, rgba(96, 165, 250, 0.25), transparent 70%);
    pointer-events: none;
  }
  .eb-thumb {
    width: 76px;
    height: 76px;
    border-radius: 16px;
    overflow: hidden;
    background: #e2e8f0;
    flex-shrink: 0;
    border: 1px solid rgba(148, 163, 184, 0.25);
  }
  .eb-thumb img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .eb-name {
    font-size: var(--fs-lg);
    font-weight: 600;
    letter-spacing: 0.01em;
    line-height: 1.3;
    color: var(--text-strong);
  }
  .eb-meta {
    margin: 4px 0 0;
    font-size: var(--fs-sm);
    color: var(--sub);
  }
  .eb-code {
    margin-top: 2px;
    font-size: 11px;
    color: var(--muted);
    font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
    letter-spacing: 0.02em;
  }
  .status-tag {
    display: inline-flex;
    margin-top: 8px;
    font-size: 11px;
    font-weight: 650;
    padding: 2px 10px;
    border-radius: 999px;
    background: rgba(16, 185, 129, 0.12);
    color: #059669;
  }
  .status-tag.bad {
    background: rgba(239, 68, 68, 0.12);
    color: #dc2626;
  }
  .status-tag.mute {
    background: #f1f5f9;
    color: var(--sub);
  }
  .login-box {
    text-align: center;
    color: var(--muted);
    padding: 8px 0;
  }
  .bottom-nav {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    height: calc(58px + env(safe-area-inset-bottom));
    padding-bottom: env(safe-area-inset-bottom);
    display: flex;
    background: rgba(255, 255, 255, 0.88);
    backdrop-filter: blur(16px);
    -webkit-backdrop-filter: blur(16px);
    border-top: 1px solid rgba(226, 232, 240, 0.9);
    z-index: 25;
  }
  .bottom-nav button {
    position: relative;
    flex: 1;
    border: 0;
    background: transparent;
    color: var(--muted);
    font-size: var(--fs-sm);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 2px;
  }
  .bottom-nav button.on {
    color: var(--p-dark);
    font-weight: 600;
  }
  .bn-ico {
    font-size: 16px;
  }
  .bottom-nav em {
    position: absolute;
    top: 4px;
    right: calc(50% - 22px);
    min-width: 14px;
    height: 14px;
    padding: 0 3px;
    border-radius: 7px;
    background: #ff4d4f;
    color: #fff;
    font-size: 10px;
    line-height: 14px;
    font-style: normal;
  }
  .stars {
    display: flex;
    justify-content: center;
    gap: 8px;
    margin: 8px 0 16px;
  }
  .star {
    border: 0;
    background: transparent;
    font-size: 28px;
    color: #d9d9d9;
  }
  .star.on {
    color: #faad14;
  }
  .btn.primary.block {
    width: 100%;
    height: 42px;
    margin-top: 8px;
    border: 0;
    border-radius: 10px;
    background: var(--p);
    color: #fff;
    font-weight: 600;
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】海报级视觉-----------

  .hero {
    display: none;
  }

  .tab-bar {
    display: none;
  }
  .guest-tip {
    display: none;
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
    padding: 16px 16px 14px;
    border: 1px solid rgba(255, 255, 255, 0.85);
    box-shadow: 0 10px 28px rgba(15, 23, 42, 0.04);
    backdrop-filter: blur(8px);
  }
  .card-title {
    font-size: var(--fs-sm);
    font-weight: 600;
    letter-spacing: 0.06em;
    color: var(--text-strong);
    margin-bottom: 10px;
    em {
      font-style: normal;
      margin-left: 8px;
      font-size: var(--fs-sm);
      font-weight: 500;
      color: var(--p);
    }
  }
  .staff-tip {
    margin: 0 0 10px;
    padding: 10px 12px;
    border-radius: 10px;
    background: #e6f4ff;
    color: var(--text-mid);
    font-size: 12px;
    line-height: 1.5;
  }
  .kv .row {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    padding: 12px 0;
    border-bottom: 1px solid var(--line);
    font-size: var(--fs-md);
    span {
      color: var(--muted);
      flex-shrink: 0;
      max-width: 42%;
    }
    b {
      font-weight: 500;
      text-align: right;
      word-break: break-word;
      color: var(--text);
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
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】宣传图表单样式-----------
  .form-page-title {
    font-size: var(--fs-lg);
    font-weight: 600;
    margin: 2px 0 12px;
    color: var(--text-strong);
  }
  .form-page-title.row-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
  }
  .open-tip {
    margin-bottom: 10px;
    padding: 10px 12px;
    border-radius: 10px;
    background: #eff6ff;
    color: #1d4ed8;
    font-size: var(--fs-sm);
    line-height: 1.45;
  }
  .field-tip.soft {
    color: var(--sub);
    margin-bottom: 10px;
  }
  .fault-steps {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    margin-top: 8px;
  }
  .fs-item {
    font-size: 11px;
    padding: 2px 8px;
    border-radius: 999px;
    background: #f1f5f9;
    color: var(--muted);
  }
  .fs-item.on {
    background: rgba(47, 107, 255, 0.12);
    color: #2563eb;
  }
  .fs-item.cur {
    background: #2f6bff;
    color: #fff;
    font-weight: 650;
  }
  .form-card .field:last-of-type {
    margin-bottom: 12px;
  }
  .field-tip {
    margin-top: 6px;
    font-size: 12px;
    color: #fa8c16;
  }
  .readonly-row {
    min-height: 44px;
    display: flex;
    align-items: center;
    padding: 0 12px;
    border-radius: 10px;
    background: #f5f8ff;
    border: 1px solid var(--line);
    color: rgba(0, 0, 0, 0.75);
    font-size: 14px;
  }
  .submit-main {
    margin-top: 4px;
    min-height: 48px;
    border-radius: 12px;
    font-size: 16px;
    font-weight: 600;
  }
  .svc-summary {
    margin-bottom: 12px;
    padding: 12px 14px;
    border-radius: 12px;
    background: linear-gradient(180deg, #eff6ff 0%, #f8fbff 100%);
    border: 1px solid #bfdbfe;
  }
  .svc-row {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    padding: 4px 0;
    font-size: 13px;
    span {
      color: var(--sub);
      flex-shrink: 0;
    }
    b {
      font-weight: 500;
      text-align: right;
      word-break: break-word;
    }
  }
  .result-cards {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 10px;
  }
  .result-card {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
    min-height: 92px;
    padding: 12px;
    border-radius: 12px;
    border: 1.5px solid #e5e7eb;
    background: #fff;
    text-align: left;
    cursor: pointer;
    .rc-icon {
      width: 28px;
      height: 28px;
      border-radius: 50%;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      font-weight: 700;
      font-size: 14px;
      background: #f3f4f6;
      color: var(--sub);
    }
    .rc-title {
      font-size: 15px;
      font-weight: 700;
    }
    .rc-sub {
      font-size: 12px;
      color: var(--sub);
    }
    &.ok.active {
      border-color: var(--p);
      background: #eff6ff;
      .rc-icon {
        background: var(--p);
        color: #fff;
      }
      .rc-title {
        color: var(--p-dark);
      }
    }
    &.bad.active {
      border-color: #fb923c;
      background: #fff7ed;
      .rc-icon {
        background: #fb923c;
        color: #fff;
      }
      .rc-title {
        color: #c2410c;
      }
    }
  }
  .svc-meta {
    margin: 4px 0 12px;
    font-size: 12px;
    color: var(--sub);
  }
  .wo-toolbar {
    margin-bottom: 10px;
  }
  .wo-search {
    width: 100%;
  }
  .wo-tabs {
    display: flex;
    gap: 6px;
    margin-bottom: 12px;
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }
  .wo-tab {
    flex: 0 0 auto;
    min-height: 34px;
    padding: 0 12px;
    border-radius: 999px;
    border: none;
    background: #e8eef8;
    color: rgba(0, 0, 0, 0.65);
    font-size: 13px;
    em {
      font-style: normal;
      margin-left: 4px;
      color: var(--p);
      font-weight: 600;
    }
    &.on {
      background: var(--p);
      color: #fff;
      em {
        color: #fff;
      }
    }
  }
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】列表页对齐工单示意图-----------
  .list-nav {
    position: sticky;
    top: 0;
    z-index: 20;
    display: grid;
    grid-template-columns: 44px 1fr 44px;
    align-items: center;
    height: 48px;
    padding: 0 4px;
    background: #fff;
    border-bottom: 1px solid #f0f0f0;
  }
  .list-back,
  .list-more {
    height: 44px;
    border: none;
    background: transparent;
    color: var(--text-strong);
    font-size: 28px;
    line-height: 1;
    cursor: pointer;
  }
  .list-more {
    font-size: 20px;
    letter-spacing: 1px;
  }
  .list-title {
    text-align: center;
    font-size: 17px;
    font-weight: 600;
    color: var(--text-strong);
  }
  .pane-list {
    margin: 0 -4px;
    padding-bottom: 8px;
  }
  .list-toolbar {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 12px 6px;
    background: #fff;
  }
  .list-search {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 6px;
    min-height: 36px;
    padding: 0 12px;
    border-radius: 999px;
    background: #f3f4f6;
    .ls-ico {
      color: var(--muted);
      font-size: 14px;
    }
    input {
      flex: 1;
      min-width: 0;
      border: none;
      outline: none;
      background: transparent;
      font-size: 13px;
      color: var(--text-strong);
      &::placeholder {
        color: var(--muted);
      }
    }
  }
  .list-filter {
    width: 36px;
    height: 36px;
    border: none;
    border-radius: 10px;
    background: transparent;
    color: var(--sub);
    font-size: 16px;
    cursor: pointer;
  }
  .list-tabs {
    display: flex;
    gap: 0;
    padding: 0 8px;
    background: #fff;
    border-bottom: 1px solid #f0f0f0;
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }
  .list-tab {
    flex: 1;
    min-width: 72px;
    height: 42px;
    border: none;
    border-bottom: 2px solid transparent;
    background: transparent;
    color: var(--sub);
    font-size: 14px;
    white-space: nowrap;
    cursor: pointer;
    &.on {
      color: #16a34a;
      font-weight: 600;
      border-bottom-color: #16a34a;
    }
  }
  .list-body {
    padding: 12px;
    background: #f3f4f6;
    min-height: 40vh;
  }
  .list-card {
    margin-bottom: 10px;
    padding: 14px 14px 12px;
    border-radius: 12px;
    background: #fff;
    box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
    cursor: pointer;
    &.is-current {
      box-shadow: 0 0 0 1px rgba(47, 107, 255, 0.28), 0 1px 2px rgba(15, 23, 42, 0.04);
    }
  }
  .lc-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    margin-bottom: 8px;
  }
  .lc-no {
    display: inline-flex;
    align-items: baseline;
    gap: 6px;
    font-size: 12px;
    em {
      font-style: normal;
      color: var(--muted);
      font-weight: 400;
    }
    b {
      font-weight: 500;
      color: var(--sub);
    }
  }
  .lc-badge {
    flex-shrink: 0;
    font-size: 12px;
    padding: 2px 8px;
    border-radius: 4px;
    font-weight: 600;
    &.wait {
      background: #fff7e6;
      color: #d48806;
    }
    &.ing {
      background: #e6f4ff;
      color: #1677ff;
    }
    &.ok {
      background: #f6ffed;
      color: #389e0d;
    }
    &.mute {
      background: #f5f5f5;
      color: var(--muted);
    }
  }
  .lc-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--text-strong);
    line-height: 1.35;
    .cur-tag {
      display: inline-block;
      margin-left: 6px;
      padding: 0 6px;
      border-radius: 4px;
      background: var(--p-soft);
      color: var(--p-dark);
      font-size: 11px;
      font-style: normal;
      font-weight: 600;
      vertical-align: middle;
    }
  }
  .lc-sub {
    margin-top: 4px;
    font-size: 14px;
    font-weight: 500;
    color: var(--sub);
    line-height: 1.4;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  .lc-foot {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 8px 14px;
    margin-top: 10px;
    font-size: 12px;
    > span {
      display: inline-flex;
      align-items: baseline;
      gap: 4px;
    }
    em {
      font-style: normal;
      color: var(--muted);
      font-weight: 400;
      &::after {
        content: '：';
      }
    }
    b {
      font-weight: 500;
      color: var(--text-mid);
    }
  }
  .lc-rate {
    display: inline-flex;
    align-items: center;
    gap: 2px;
    i {
      font-style: normal;
      color: #d1d5db;
      font-size: 13px;
      &.on {
        color: #f59e0b;
      }
    }
  }
  .lc-link {
    margin-left: auto;
    border: none;
    background: transparent;
    color: #16a34a;
    font-size: 12px;
    font-weight: 600;
    cursor: pointer;
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】列表页对齐工单示意图-----------
  .my-report.flat {
    background: transparent;
    box-shadow: none;
    padding: 0;
  }
  .wo-rate {
    margin-top: 4px;
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】宣传图表单样式-----------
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
  //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】退出登录手机底部确认-----------
  .logout-sheet {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 42;
    background: #fff;
    border-radius: 16px 16px 0 0;
    padding: 8px 16px calc(12px + env(safe-area-inset-bottom));
    box-shadow: 0 -8px 24px rgba(0, 0, 0, 0.12);
    transform: translateY(100%);
    transition: transform 0.22s ease;
    &.show {
      transform: translateY(0);
    }
    .logout-title {
      text-align: center;
      font-size: 16px;
      font-weight: 600;
      color: var(--text-strong);
      margin: 4px 0 8px;
    }
    .logout-desc {
      margin: 0 0 16px;
      text-align: center;
      font-size: 13px;
      line-height: 1.55;
      color: var(--sub);
    }
    .btn.danger {
      width: 100%;
      height: 44px;
      border: none;
      border-radius: 12px;
      background: #ef4444;
      color: #fff;
      font-size: 15px;
      font-weight: 600;
      margin-bottom: 8px;
      &:disabled {
        opacity: 0.6;
      }
    }
    .btn.ghost {
      width: 100%;
      height: 44px;
      border: none;
      border-radius: 12px;
      background: #f3f4f6;
      color: var(--text-mid);
      font-size: 15px;
      font-weight: 500;
    }
  }
  //update-end---author:hejg ---date:2026-08-17 for：【一物一码】退出登录手机底部确认-----------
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
    color: var(--text-strong);
  }
  .sheet-close {
    width: 32px;
    height: 32px;
    border: 0;
    border-radius: 50%;
    background: #f3f4f6;
    color: var(--sub);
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
      color: var(--muted);
      flex-shrink: 0;
    }
    b {
      font-weight: 500;
      text-align: right;
      word-break: break-word;
      color: var(--text);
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
    .detail-stars {
      i {
        font-style: normal;
        color: #d1d5db;
        &.on {
          color: #f59e0b;
        }
      }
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
      height: calc(128px + env(safe-area-inset-bottom));
    }
  }
  .sticky-cta {
    position: fixed;
    left: 0;
    right: 0;
    bottom: calc(56px + env(safe-area-inset-bottom));
    z-index: 30;
    padding: 10px var(--pad);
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
    .asset-h5 {
      --fs: 16px;
      --fs-sm: 13px;
      --fs-md: 15px;
      --fs-lg: 20px;
      --fs-xl: 22px;
    }
    .hero {
      border-radius: 0 0 16px 16px;
    }
    .card {
      padding: 16px 18px;
    }
  }

  @media (max-width: 360px) {
    .asset-h5 {
      --fs: 15px;
      --fs-sm: 12px;
      --fs-md: 14px;
      --fs-lg: 16px;
      --fs-xl: 18px;
    }
    .tab {
      min-width: 64px;
      font-size: var(--fs-sm);
      padding: 0 8px;
    }
    .chip {
      font-size: var(--fs-sm);
      padding: 0 10px;
    }
  }
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】H5多机型简洁样式-----------
</style>
