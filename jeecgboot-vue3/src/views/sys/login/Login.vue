<template>
  <div :class="prefixCls" class="login-page">
    <div class="login-page__locale">
      <AppLocalePicker class="locale-btn" :showText="false" v-if="!sessionTimeout && showLocale" />
      <AppDarkModeToggle v-if="!sessionTimeout" />
    </div>

    <div class="login-page__shell">
      <aside class="login-brand">
        <div class="login-brand__top">
          <div class="brand-mark" aria-hidden="true"></div>
          <div class="brand-text">
            <div class="brand-name">{{ title }}</div>
            <div class="brand-sub">ENTERPRISE MIDDLE PLATFORM</div>
          </div>
        </div>

        <div class="login-brand__hero">
          <h1>{{ t('sys.login.signInTitle') }}</h1>
          <p>{{ t('sys.login.signInDesc') }}</p>
          <ul class="brand-points">
            <li>统一身份与权限中心</li>
            <li>业务系统一站式入口</li>
            <li>数据协同与运营看板</li>
          </ul>
        </div>

        <div class="login-brand__foot">安全接入 · 可观测 · 可扩展</div>
      </aside>

      <main class="login-panel">
        <div :class="`${prefixCls}-form`" class="login-panel__card">
          <div class="login-panel__head">
            <div class="panel-kicker">账户登录</div>
            <div class="panel-desc">请使用企业账号进入运营中台</div>
          </div>
          <LoginForm />
          <ForgetPasswordForm />
          <RegisterForm />
          <MobileForm />
          <QrCodeForm />
        </div>
      </main>
    </div>

    <!-- update-begin---author:hejg ---date:2026-08-18 for：【登录页】PC/H5展示ICP备案----------- -->
    <footer class="login-icp">
      <a href="https://beian.miit.gov.cn/" target="_blank" rel="noopener noreferrer">苏ICP备2025192816号</a>
    </footer>
    <!-- update-end---author:hejg ---date:2026-08-18 for：【登录页】PC/H5展示ICP备案----------- -->
  </div>
</template>
<script lang="ts" setup>
  import { computed } from 'vue';
  import { AppLocalePicker, AppDarkModeToggle } from '/@/components/Application';
  import LoginForm from './LoginForm.vue';
  import ForgetPasswordForm from './ForgetPasswordForm.vue';
  import RegisterForm from './RegisterForm.vue';
  import MobileForm from './MobileForm.vue';
  import QrCodeForm from './QrCodeForm.vue';
  import { useGlobSetting } from '/@/hooks/setting';
  import { useI18n } from '/@/hooks/web/useI18n';
  import { useDesign } from '/@/hooks/web/useDesign';
  import { useLocaleStore } from '/@/store/modules/locale';
  import { useLoginState } from './useLogin';

  defineProps({
    sessionTimeout: {
      type: Boolean,
    },
  });

  const globSetting = useGlobSetting();
  const { prefixCls } = useDesign('login');
  const { t } = useI18n();
  const localeStore = useLocaleStore();
  const showLocale = localeStore.getShowPicker;
  const title = computed(() => globSetting?.title ?? '企业运营中台');
  const { handleBackLogin } = useLoginState();
  handleBackLogin();
</script>
<style lang="less">
  @prefix-cls: ~'@{namespace}-login';
  @countdown-prefix-cls: ~'@{namespace}-countdown-input';
  @brand-ink: #0b1f33;
  @brand-deep: #12324d;
  @brand-accent: #1f6f8b;
  @panel-bg: #f4f6f8;

  html[data-theme='dark'] {
    .@{prefix-cls} {
      .login-panel {
        background: #141a22;
      }
      .login-panel__card {
        background: #1b2330;
        border-color: #2a3444;
        box-shadow: none;
      }
      .panel-kicker,
      .panel-desc {
        color: rgba(255, 255, 255, 0.65);
      }
      .ant-input,
      .ant-input-password {
        background-color: #232a3b;
      }
      .ant-btn:not(.ant-btn-link):not(.ant-btn-primary) {
        border: 1px solid #4a5569;
      }
      .app-iconify {
        color: #fff;
      }
    }
  }

  .@{prefix-cls}.login-page {
    position: relative;
    min-height: 100%;
    overflow: hidden;
    background: @panel-bg;
  }

  //update-begin---author:hejg ---date:2026-08-18 for：【登录页】PC/H5展示ICP备案-----------
  .login-icp {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 10px;
    z-index: 20;
    text-align: center;
    padding: 0 16px;
    padding-bottom: env(safe-area-inset-bottom);

    a {
      font-size: 12px;
      line-height: 1.5;
      color: rgba(0, 0, 0, 0.45);
      text-decoration: none;

      &:hover {
        color: @brand-accent;
      }
    }
  }
  //update-end---author:hejg ---date:2026-08-18 for：【登录页】PC/H5展示ICP备案-----------

  .login-page__locale {
    position: absolute;
    top: 16px;
    right: 18px;
    z-index: 20;
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .login-page__shell {
    display: grid;
    grid-template-columns: minmax(420px, 1.05fr) minmax(480px, 1fr);
    min-height: 100vh;
    padding-bottom: 36px;
  }

  .login-brand {
    position: relative;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    padding: 40px 48px 36px;
    color: #fff;
    background:
      radial-gradient(ellipse 80% 60% at 10% 20%, rgba(31, 111, 139, 0.35), transparent 55%),
      radial-gradient(ellipse 70% 50% at 90% 80%, rgba(15, 70, 95, 0.4), transparent 50%),
      linear-gradient(160deg, @brand-ink 0%, @brand-deep 48%, #0e2a3d 100%);
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      inset: 0;
      background-image:
        linear-gradient(rgba(255, 255, 255, 0.04) 1px, transparent 1px),
        linear-gradient(90deg, rgba(255, 255, 255, 0.04) 1px, transparent 1px);
      background-size: 48px 48px;
      mask-image: linear-gradient(180deg, rgba(0, 0, 0, 0.7), transparent 85%);
      pointer-events: none;
    }

    &::after {
      content: '';
      position: absolute;
      width: 420px;
      height: 420px;
      right: -120px;
      bottom: -140px;
      border: 1px solid rgba(255, 255, 255, 0.08);
      border-radius: 50%;
      pointer-events: none;
    }
  }

  .login-brand__top,
  .login-brand__hero,
  .login-brand__foot {
    position: relative;
    z-index: 1;
  }

  .login-brand__top {
    display: flex;
    align-items: center;
    gap: 14px;
  }

  .brand-mark {
    width: 40px;
    height: 40px;
    border-radius: 10px;
    background:
      linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 255, 255, 0.7) 100%);
    position: relative;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.18);

    &::before {
      content: '';
      position: absolute;
      inset: 9px;
      border: 2px solid @brand-accent;
      border-radius: 4px;
      border-right-color: transparent;
      transform: rotate(45deg);
    }
  }

  .brand-name {
    font-size: 18px;
    font-weight: 650;
    letter-spacing: 0.02em;
    line-height: 1.2;
  }

  .brand-sub {
    margin-top: 4px;
    font-size: 11px;
    letter-spacing: 0.14em;
    color: rgba(255, 255, 255, 0.55);
  }

  .login-brand__hero {
    max-width: 520px;
    padding: 48px 0;

    h1 {
      margin: 0;
      font-size: 40px;
      font-weight: 650;
      line-height: 1.25;
      letter-spacing: 0.01em;
    }

    p {
      margin: 18px 0 0;
      font-size: 15px;
      line-height: 1.7;
      color: rgba(255, 255, 255, 0.72);
      max-width: 420px;
    }
  }

  .brand-points {
    margin: 36px 0 0;
    padding: 0;
    list-style: none;

    li {
      position: relative;
      padding: 10px 0 10px 22px;
      font-size: 14px;
      color: rgba(255, 255, 255, 0.82);
      border-bottom: 1px solid rgba(255, 255, 255, 0.08);

      &:last-child {
        border-bottom: none;
      }

      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        width: 8px;
        height: 8px;
        margin-top: -4px;
        border-radius: 50%;
        background: @brand-accent;
        box-shadow: 0 0 0 4px rgba(31, 111, 139, 0.25);
      }
    }
  }

  .login-brand__foot {
    font-size: 12px;
    letter-spacing: 0.08em;
    color: rgba(255, 255, 255, 0.45);
  }

  .login-panel {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 48px 32px;
    background: @panel-bg;
  }

  .login-panel__card {
    width: 100%;
    max-width: 420px;
    padding: 36px 36px 28px;
    background: #fff;
    border: 1px solid #e7ebf0;
    border-radius: 12px;
    box-shadow: 0 18px 48px rgba(11, 31, 51, 0.08);
  }

  .login-panel__head {
    margin-bottom: 8px;
  }

  .panel-kicker {
    font-size: 22px;
    font-weight: 650;
    color: rgba(0, 0, 0, 0.88);
    line-height: 1.3;
  }

  .panel-desc {
    margin-top: 6px;
    margin-bottom: 8px;
    font-size: 13px;
    color: rgba(0, 0, 0, 0.45);
  }

  .@{prefix-cls} {
    &-form {
      .ant-form {
        padding-top: 4px !important;
      }
    }

    &-sign-in-way {
      .anticon {
        font-size: 22px;
        color: #8c8c8c;
        cursor: pointer;

        &:hover {
          color: @brand-accent;
        }
      }
    }

    input:not([type='checkbox']) {
      min-width: 0;
      width: 100%;
    }

    .@{countdown-prefix-cls} input {
      min-width: unset;
    }

    .ant-divider-inner-text {
      font-size: 12px;
      color: @text-color-secondary;
    }

    .ant-btn-primary {
      background: @brand-deep;
      border-color: @brand-deep;
      height: 42px;
      font-weight: 500;

      &:hover,
      &:focus {
        background: @brand-accent !important;
        border-color: @brand-accent !important;
      }
    }
  }

  @media (max-width: @screen-xl) {
    .login-page__shell {
      grid-template-columns: 1fr;
    }

    .login-brand {
      min-height: auto;
      padding: 28px 24px 24px;

      &::after {
        display: none;
      }
    }

    .login-brand__hero {
      padding: 28px 0 12px;

      h1 {
        font-size: 28px;
      }

      p {
        margin-top: 12px;
      }
    }

    .brand-points {
      display: none;
    }

    .login-panel {
      padding: 24px 16px 40px;
      align-items: flex-start;
    }

    .login-panel__card {
      max-width: 440px;
      margin: 0 auto;
      padding: 28px 22px 22px;
    }
  }
</style>
