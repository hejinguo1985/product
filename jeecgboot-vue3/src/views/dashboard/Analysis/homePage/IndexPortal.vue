<template>
  <div class="portal-home">
    <section class="hero">
      <div class="hero-copy">
        <div class="chip">INTELLIGENT OPERATIONS</div>
        <h1>{{ greeting }}，{{ displayName }}</h1>
        <p>欢迎进入 {{ appTitle }}。在这里统一调度业务、数据与权限，实时掌握运营脉搏。</p>
        <div class="hero-actions">
          <a-button type="primary" class="cta" @click="go('/insp/general')">通用设备巡检</a-button>
          <a-button class="ghost" @click="go('/insp/pdb')">配电箱巡检</a-button>
        </div>
      </div>
      <div class="hero-panel">
        <div class="metric" v-for="m in heroMetrics" :key="m.label">
          <div class="metric-val">{{ m.value }}</div>
          <div class="metric-label">{{ m.label }}</div>
        </div>
      </div>
    </section>

    <section class="block">
      <div class="block-head">
        <h2>快捷入口</h2>
        <span>常用能力一键直达</span>
      </div>
      <div class="entry-grid">
        <div v-for="item in entries" :key="item.path" class="entry-card" @click="go(item.path)">
          <div class="entry-icon" :style="{ background: item.tone }">
            <Icon :icon="item.icon" :size="22" />
          </div>
          <div class="entry-body">
            <div class="entry-title">{{ item.title }}</div>
            <div class="entry-desc">{{ item.desc }}</div>
          </div>
          <Icon icon="ant-design:arrow-right-outlined" class="entry-arrow" />
        </div>
      </div>
    </section>

    <section class="split">
      <div class="block grow">
        <div class="block-head">
          <h2>平台能力</h2>
          <span>面向高科技企业的数字底座</span>
        </div>
        <div class="cap-grid">
          <div v-for="c in capabilities" :key="c.title" class="cap-item">
            <div class="cap-title">{{ c.title }}</div>
            <div class="cap-desc">{{ c.desc }}</div>
          </div>
        </div>
      </div>
      <div class="block side">
        <div class="block-head">
          <h2>访问态势</h2>
          <span>今日概览</span>
        </div>
        <div class="stat-list">
          <div class="stat-row">
            <span>今日 IP</span>
            <b>{{ loginfo.todayIp || '-' }}</b>
          </div>
          <div class="stat-row">
            <span>今日访问</span>
            <b>{{ loginfo.todayVisitCount || '-' }}</b>
          </div>
          <div class="stat-row">
            <span>累计访问</span>
            <b>{{ loginfo.totalVisitCount || '-' }}</b>
          </div>
        </div>
        <div class="side-tip">数据来自系统访问日志，可用于运营与安全观察。</div>
      </div>
    </section>
  </div>
</template>

<script lang="ts" setup>
  import { computed, onMounted, reactive, ref } from 'vue';
  import { useRouter } from 'vue-router';
  import { Icon } from '/@/components/Icon';
  import { useUserStore } from '/@/store/modules/user';
  import { useGlobSetting } from '/@/hooks/setting';
  import { getLoginfo } from '../api';

  const router = useRouter();
  const userStore = useUserStore();
  const { title } = useGlobSetting();
  const appTitle = computed(() => title || '企业运营中台');
  const displayName = computed(() => userStore.getUserInfo?.realname || userStore.getUserInfo?.username || '同学');
  const greeting = computed(() => {
    const h = new Date().getHours();
    if (h < 12) return '上午好';
    if (h < 18) return '下午好';
    return '晚上好';
  });

  const loginfo = reactive<Record<string, string>>({
    todayIp: '-',
    todayVisitCount: '-',
    totalVisitCount: '-',
  });

  const heroMetrics = ref([
    { label: '业务连通', value: '24/7' },
    { label: '权限管控', value: 'RBAC' },
    { label: '数据可信', value: 'Audit' },
  ]);

  const entries = [
    {
      title: '通用设备巡检',
      desc: '多类型台账、扫码巡检、异常闭环',
      path: '/insp/general',
      icon: 'ant-design:radar-chart-outlined',
      tone: 'linear-gradient(135deg,#0d9488,#0284c7)',
    },
    {
      title: '配电箱巡检',
      desc: '一箱一码，工地/车间/小区配电箱专属',
      path: '/insp/pdb',
      icon: 'ant-design:thunderbolt-outlined',
      tone: 'linear-gradient(135deg,#f59e0b,#ea580c)',
    },
    {
      title: '用户权限',
      desc: '组织、角色与账号一体化治理',
      path: '/system/user',
      icon: 'ant-design:team-outlined',
      tone: 'linear-gradient(135deg,#38bdf8,#6366f1)',
    },
    {
      title: '菜单配置',
      desc: '灵活编排门户导航与能力入口',
      path: '/system/menu',
      icon: 'ant-design:appstore-outlined',
      tone: 'linear-gradient(135deg,#22d3ee,#2dd4bf)',
    },
  ];

  const capabilities = [
    { title: '零信任接入', desc: '统一身份认证与细粒度授权，保障访问边界清晰可控。' },
    { title: '业务中枢', desc: '多系统能力汇聚，形成一站式运营作业台。' },
    { title: '实时洞察', desc: '关键指标与访问态势可视化，支撑快速决策。' },
    { title: '可扩展架构', desc: '模块化扩展业务场景，支撑持续数字化演进。' },
  ];

  function go(path: string) {
    router.push(path);
  }

  onMounted(async () => {
    try {
      const res = await getLoginfo(null);
      if (res?.success && res.result) {
        Object.keys(res.result).forEach((k) => {
          loginfo[k] = String(res.result[k]);
        });
      }
    } catch (_e) {
      // ignore
    }
  });
</script>

<style lang="less" scoped>
  .portal-home {
    padding: 16px;
    min-height: calc(100vh - 120px);
    background:
      radial-gradient(ellipse 60% 40% at 10% 0%, rgba(45, 212, 191, 0.05), transparent 55%),
      radial-gradient(ellipse 50% 35% at 90% 10%, rgba(14, 165, 233, 0.04), transparent 50%),
      #f8fafc;
  }

  .hero {
    display: grid;
    grid-template-columns: 1.4fr 0.8fr;
    gap: 16px;
    padding: 28px;
    border-radius: 16px;
    color: #0f172a;
    background:
      radial-gradient(ellipse 50% 70% at 85% 20%, rgba(20, 184, 166, 0.08), transparent 55%),
      linear-gradient(135deg, #f8fcff 0%, #f5fbf9 55%, #ffffff 100%);
    border: 1px solid #e8eef5;
    overflow: hidden;
    position: relative;

    &::after {
      content: '';
      position: absolute;
      inset: 0;
      background-image:
        linear-gradient(rgba(13, 148, 136, 0.05) 1px, transparent 1px),
        linear-gradient(90deg, rgba(13, 148, 136, 0.05) 1px, transparent 1px);
      background-size: 40px 40px;
      opacity: 0.5;
      pointer-events: none;
    }
  }

  .hero-copy,
  .hero-panel {
    position: relative;
    z-index: 1;
  }

  .chip {
    display: inline-flex;
    padding: 4px 10px;
    border-radius: 999px;
    border: 1px solid rgba(13, 148, 136, 0.28);
    background: rgba(13, 148, 136, 0.08);
    color: #0f766e;
    font-size: 11px;
    letter-spacing: 0.12em;
  }

  .hero h1 {
    margin: 14px 0 0;
    font-size: 30px;
    font-weight: 650;
  }

  .hero p {
    margin: 12px 0 0;
    max-width: 560px;
    color: rgba(51, 65, 85, 0.88);
    line-height: 1.7;
  }

  .hero-actions {
    margin-top: 20px;
    display: flex;
    gap: 10px;
  }

  .cta {
    height: 40px;
    padding: 0 18px;
    border: none;
    background: linear-gradient(135deg, #0d9488, #0284c7) !important;
    box-shadow: 0 10px 24px rgba(13, 148, 136, 0.22);
  }

  .ghost {
    height: 40px;
    color: #0f766e !important;
    border-color: rgba(13, 148, 136, 0.35) !important;
    background: rgba(255, 255, 255, 0.7) !important;
  }

  .hero-panel {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
    align-content: center;
  }

  .metric {
    padding: 16px 12px;
    border-radius: 12px;
    background: rgba(255, 255, 255, 0.75);
    border: 1px solid rgba(148, 163, 184, 0.22);
    text-align: center;
  }

  .metric-val {
    font-size: 22px;
    font-weight: 700;
    color: #0f766e;
  }

  .metric-label {
    margin-top: 6px;
    font-size: 12px;
    color: rgba(100, 116, 139, 0.95);
  }

  .block {
    margin-top: 16px;
    padding: 18px;
    border-radius: 14px;
    background: #fff;
    border: 1px solid #e8edf3;
    box-shadow: 0 8px 24px rgba(15, 23, 42, 0.04);
  }

  .block-head {
    display: flex;
    align-items: baseline;
    gap: 10px;
    margin-bottom: 14px;

    h2 {
      margin: 0;
      font-size: 16px;
      font-weight: 650;
      color: rgba(15, 23, 42, 0.92);
    }

    span {
      font-size: 12px;
      color: rgba(100, 116, 139, 0.9);
    }
  }

  .entry-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 12px;
  }

  .entry-card {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 14px;
    border-radius: 12px;
    border: 1px solid #eef2f7;
    background: #f8fafc;
    cursor: pointer;
    transition: all 0.2s;

    &:hover {
      border-color: rgba(20, 184, 166, 0.45);
      background: #fff;
      box-shadow: 0 10px 24px rgba(15, 23, 42, 0.06);
      transform: translateY(-2px);
    }
  }

  .entry-icon {
    width: 42px;
    height: 42px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    flex-shrink: 0;
  }

  .entry-title {
    font-weight: 600;
    color: rgba(15, 23, 42, 0.92);
  }

  .entry-desc {
    margin-top: 2px;
    font-size: 12px;
    color: rgba(100, 116, 139, 0.95);
  }

  .entry-arrow {
    margin-left: auto;
    color: #94a3b8;
  }

  .split {
    display: grid;
    grid-template-columns: 1.5fr 0.8fr;
    gap: 16px;
  }

  .grow {
    margin-top: 16px;
  }

  .side {
    margin-top: 16px;
  }

  .cap-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }

  .cap-item {
    padding: 14px;
    border-radius: 12px;
    background: linear-gradient(180deg, #f8fafc, #fff);
    border: 1px solid #eef2f7;
  }

  .cap-title {
    font-weight: 600;
    color: #0f172a;
  }

  .cap-desc {
    margin-top: 6px;
    font-size: 13px;
    line-height: 1.6;
    color: #64748b;
  }

  .stat-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .stat-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 14px;
    border-radius: 10px;
    background: #f8fafc;
    border: 1px solid #eef2f7;

    span {
      color: #64748b;
    }

    b {
      font-size: 18px;
      color: #0f172a;
      font-variant-numeric: tabular-nums;
    }
  }

  .side-tip {
    margin-top: 12px;
    font-size: 12px;
    color: #94a3b8;
    line-height: 1.6;
  }

  @media (max-width: 1100px) {
    .hero,
    .split,
    .entry-grid,
    .hero-panel,
    .cap-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
