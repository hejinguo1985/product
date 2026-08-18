<template>
  <div :class="prefixCls" class="mid-login">
    <div class="mid-login__tools">
      <AppLocalePicker class="locale-btn" :showText="false" v-if="showLocale" />
      <AppDarkModeToggle />
    </div>

    <div class="mid-login__shell">
      <aside class="mid-brand">
        <div class="orbit orbit-a" aria-hidden="true"></div>
        <div class="orbit orbit-b" aria-hidden="true"></div>
        <div class="mid-brand__top">
          <div class="brand-mark" aria-hidden="true"></div>
          <div>
            <div class="brand-name">{{ appTitle }}</div>
            <div class="brand-sub">INTELLIGENT OPERATIONS PLATFORM</div>
          </div>
        </div>
        <div class="mid-brand__hero">
          <div class="hero-chip">SECURE · REALTIME · SCALABLE</div>
          <h1>{{ t('sys.login.signInTitle') }}</h1>
          <p>{{ t('sys.login.signInDesc') }}</p>
          <ul class="brand-points">
            <li>零信任身份与权限中枢</li>
            <li>业务系统一站式智能入口</li>
            <li>实时数据洞察与运营闭环</li>
          </ul>
        </div>
        <div class="mid-brand__foot">
          <span>99.9% SLA</span>
          <span class="dot"></span>
          <span>端到端加密</span>
          <span class="dot"></span>
          <span>全链路可观测</span>
        </div>
      </aside>

      <main class="mid-panel">
        <div v-show="type === 'login'" class="mid-card">
          <div class="mid-card__head">
            <div class="panel-kicker">安全登录</div>
            <div class="panel-desc">使用企业账号进入智能运营中枢</div>
          </div>

          <div class="mid-tabs">
            <button
              type="button"
              class="mid-tab"
              :class="{ active: activeIndex === 'accountLogin' }"
              @click="loginClick('accountLogin')"
            >
              {{ t('sys.login.signInFormTitle') }}
            </button>
            <button
              type="button"
              class="mid-tab"
              :class="{ active: activeIndex === 'phoneLogin' }"
              @click="loginClick('phoneLogin')"
            >
              {{ t('sys.login.mobileSignInFormTitle') }}
            </button>
          </div>

          <div class="mid-form-body">
            <a-form ref="loginRef" :model="formData" v-if="activeIndex === 'accountLogin'" @keyup.enter="loginHandleClick">
              <div class="field">
                <a-input size="large" class="fix-auto-fill" :placeholder="t('sys.login.userName')" v-model:value="formData.username" />
              </div>
              <div class="field">
                <a-input-password size="large" class="fix-auto-fill" :placeholder="t('sys.login.password')" v-model:value="formData.password" />
              </div>
              <div class="field captcha-row">
                <a-input size="large" class="fix-auto-fill" :placeholder="t('sys.login.inputCode')" v-model:value="formData.inputCode" />
                <div class="captcha-box" @click="handleChangeCheckCode">
                  <img v-if="randCodeData.requestCodeSuccess" :src="randCodeData.randCodeImage" alt="captcha" />
                  <img v-else :src="codeImg" alt="captcha" />
                </div>
              </div>
              <div class="field" v-if="showDepart">
                <a-select
                  allow-clear
                  size="large"
                  style="width: 100%"
                  v-model:value="formData.loginOrgCode"
                  :placeholder="t('sys.login.loginOrgCode')"
                >
                  <template v-for="depart in departList" :key="depart.orgCode">
                    <a-select-option :value="depart.orgCode">{{ getShortDeptName(depart.label) }}</a-select-option>
                  </template>
                </a-select>
              </div>
              <div class="field-row">
                <a-checkbox v-model:checked="rememberMe">{{ t('sys.login.rememberMe') }}</a-checkbox>
                <a class="link" @click="forgetHandelClick">{{ t('sys.login.forgetPassword') }}</a>
              </div>
            </a-form>

            <a-form v-else ref="phoneFormRef" :model="phoneFormData" @keyup.enter="loginHandleClick">
              <div class="field">
                <a-input size="large" class="fix-auto-fill" :placeholder="t('sys.login.mobile')" v-model:value="phoneFormData.mobile" />
              </div>
              <div class="field captcha-row">
                <a-input size="large" class="fix-auto-fill" :maxlength="6" :placeholder="t('sys.login.smsCode')" v-model:value="phoneFormData.smscode" />
                <a-button v-if="showInterval" class="sms-btn" @click="getLoginCode">{{ t('component.countdown.normalText') }}</a-button>
                <a-button v-else class="sms-btn" disabled>{{ t('component.countdown.sendText', [unref(timeRuning)]) }}</a-button>
              </div>
              <div class="field" v-if="showDepart">
                <a-select
                  allow-clear
                  size="large"
                  style="width: 100%"
                  v-model:value="phoneFormData.loginOrgCode"
                  :placeholder="t('sys.login.loginOrgCode')"
                >
                  <template v-for="depart in departList" :key="depart.orgCode">
                    <a-select-option :value="depart.orgCode">{{ getShortDeptName(depart.label) }}</a-select-option>
                  </template>
                </a-select>
              </div>
            </a-form>
          </div>

          <a-button :loading="loginLoading" class="login-btn" type="primary" block size="large" @click="loginHandleClick">
            {{ t('sys.login.loginButton') }}
          </a-button>
          <!--update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】H5登录页暂时隐藏二维码登录与注册-----------
          <div class="sub-actions">
            <a-button block @click="codeHandleClick">{{ t('sys.login.qrSignInFormTitle') }}</a-button>
            <a-button block @click="registerHandleClick">{{ t('sys.login.registerButton') }}</a-button>
          </div>
          update-end---author:hejg ---date:2026-08-12 for：【设备巡检】H5登录页暂时隐藏二维码登录与注册------------->

          <!--update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】H5登录页隐藏三方登录-----------
          <div class="other-title">{{ t('sys.login.otherSignIn') }}</div>
          <div class="other-ways" :class="`${prefixCls}-sign-in-way`">
            <a title="github" @click="onThirdLogin('github')"><GithubFilled /></a>
            <a title="企业微信" @click="onThirdLogin('wechat_enterprise')"><icon-font class="item-icon" type="icon-qiyeweixin3" /></a>
            <a title="钉钉" @click="onThirdLogin('dingtalk')"><DingtalkCircleFilled /></a>
            <a title="微信" @click="onThirdLogin('wechat_open')"><WechatFilled /></a>
          </div>
          update-end---author:hejg ---date:2026-08-12 for：【设备巡检】H5登录页隐藏三方登录------------->
        </div>

        <div v-if="forgotLoaded" v-show="type === 'forgot'" class="mid-card mid-card--sub">
          <MiniForgotpad ref="forgotRef" @go-back="goBack" @success="handleSuccess" />
        </div>
        <div v-if="registerLoaded" v-show="type === 'register'" class="mid-card mid-card--sub">
          <MiniRegister ref="registerRef" @go-back="goBack" @success="handleSuccess" />
        </div>
        <div v-if="codeLoginLoaded" v-show="type === 'codeLogin'" class="mid-card mid-card--sub">
          <MiniCodelogin ref="codeRef" @go-back="goBack" @success="handleSuccess" />
        </div>
      </main>
    </div>

    <!-- update-begin---author:hejg ---date:2026-08-18 for：【登录页】PC/H5展示ICP备案----------- -->
    <footer class="login-icp">
      <a href="https://beian.miit.gov.cn/" target="_blank" rel="noopener noreferrer">苏ICP备2025192816号</a>
    </footer>
    <!-- update-end---author:hejg ---date:2026-08-18 for：【登录页】PC/H5展示ICP备案----------- -->

    <ThirdModal ref="thirdModalRef"></ThirdModal>
    <CaptchaModal @register="captchaRegisterModal" @ok="getLoginCode" />
  </div>
</template>
<script lang="ts" setup name="login-mini">
  import { getCaptcha, getCodeInfo } from '/@/api/sys/user';
  import { computed, defineAsyncComponent, onMounted, reactive, ref, toRaw, unref, watch } from 'vue';
  import codeImg from '/@/assets/images/checkcode.png';
  import { useUserStore } from '/@/store/modules/user';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { useI18n } from '/@/hooks/web/useI18n';
  import { SmsEnum } from '/@/views/sys/login/useLogin';
  import ThirdModal from '/@/views/sys/login/ThirdModal.vue';
  const MiniForgotpad = defineAsyncComponent(() => import('./MiniForgotpad.vue'));
  const MiniRegister = defineAsyncComponent(() => import('./MiniRegister.vue'));
  const MiniCodelogin = defineAsyncComponent(() => import('./MiniCodelogin.vue'));
  import { AppLocalePicker, AppDarkModeToggle } from '/@/components/Application';
  import { useLocaleStore } from '/@/store/modules/locale';
  import { createLocalStorage } from '/@/utils/cache';
  import { useDesign } from '/@/hooks/web/useDesign';
  import { GithubFilled, WechatFilled, DingtalkCircleFilled } from '@ant-design/icons-vue';
  import '/@/utils/iconfont2';
  import CaptchaModal from '@/components/jeecg/captcha/CaptchaModal.vue';
  import { useModal } from '@/components/Modal';
  import { ExceptionEnum } from '@/enums/exceptionEnum';
  import { encryptAESCBC } from '/@/utils/cipher';
  import { defHttp } from '@/utils/http/axios';
  import { IconFont } from '/@/utils/iconfont2';
  import { useGlobSetting } from '/@/hooks/setting';

  const { prefixCls } = useDesign('mini-login');
  const { notification, createMessage } = useMessage();
  const userStore = useUserStore();
  const { t } = useI18n();
  const $ls = createLocalStorage();
  const localeStore = useLocaleStore();
  const showLocale = localeStore.getShowPicker;
  const globSetting = useGlobSetting();
  const appTitle = computed(() => globSetting?.title || '企业运营中台');
  const randCodeData = reactive<any>({
    randCodeImage: '',
    requestCodeSuccess: false,
    checkKey: null,
  });
  const rememberMe = ref<boolean>(false);
  const REMEMBER_USERNAME_KEY = 'LOGIN_REMEMBER_USERNAME';
  const activeIndex = ref<string>('accountLogin');
  const type = ref<string>('login');
  const formData = reactive<any>({
    inputCode: '',
    username: 'admin',
    password: '123456',
    loginOrgCode: '',
  });
  const phoneFormData = reactive<any>({
    mobile: '',
    smscode: '',
    loginOrgCode: '',
  });
  const loginRef = ref();
  const thirdModalRef = ref();
  const codeRef = ref();
  const showInterval = ref<boolean>(true);
  const timeRuning = ref<number>(60);
  const timer = ref<any>(null);
  const forgotRef = ref();
  const registerRef = ref();
  const loginLoading = ref<boolean>(false);
  const forgotLoaded = ref<boolean>(false);
  const registerLoaded = ref<boolean>(false);
  const codeLoginLoaded = ref<boolean>(false);
  const [captchaRegisterModal, { openModal: openCaptchaModal }] = useModal();
  defineProps({
    sessionTimeout: {
      type: Boolean,
    },
  });

  const departList = ref([]);
  const showDepart = computed(() => {
    return departList.value.length > 1;
  });
  const getShortDeptName = computed(() => {
    return (deptName) => {
      if (!deptName) return '';
      if (deptName.length > 18) {
        return '...' + deptName.substring(deptName.length - 18, deptName.length);
      }
      return deptName;
    };
  });

  watch(
    () => [formData.inputCode, phoneFormData.smscode],
    () => {
      if (
        (formData.inputCode && formData.inputCode.length == 4) ||
        (phoneFormData.smscode && phoneFormData.smscode.length == 6)
      ) {
        checkAccount();
      }
    }
  );

  watch(
    () => [formData.username, phoneFormData.mobile, activeIndex.value],
    () => {
      formData.loginOrgCode = null;
      phoneFormData.loginOrgCode = null;
      departList.value = [];
      if (
        (formData.inputCode && formData.inputCode.length == 4) ||
        (phoneFormData.smscode && phoneFormData.smscode.length == 6)
      ) {
        checkAccount();
      }
    }
  );

  let deptTimer;
  function checkAccount() {
    deptTimer && clearTimeout(deptTimer);
    deptTimer = setTimeout(async () => {
      let loginType = activeIndex.value === 'accountLogin' ? 'account' : 'phone';
      const isValidAccount = loginType === 'account' && formData.username && formData.password;
      const isValidPhone = loginType == 'phone' && phoneFormData.mobile && phoneFormData.smscode;
      let finalFormData = loginType == 'phone' ? { ...phoneFormData } : { ...formData };
      if (!isValidAccount && !isValidPhone) {
        return;
      }
      if (departList.value && departList.value.length == 0) {
        let params = { ...finalFormData, loginType: activeIndex.value === 'accountLogin' ? 'account' : 'phone' };
        if (loginType == 'account') {
          params['password'] = encryptAESCBC(formData.password);
          params['checkKey'] = randCodeData.checkKey;
        }
        const res = await defHttp.post(
          {
            url: '/sys/loginGetUserDeparts',
            params: { ...params },
          },
          { isTransformResponse: false }
        );
        if (res.success && res.result) {
          let { departs, currentOrgCode } = res.result;
          if (departs && departs.length > 0) {
            const hasCurrentDepart = departs.some((item) => item.orgCode == currentOrgCode);
            formData.loginOrgCode = hasCurrentDepart ? currentOrgCode : null;
            phoneFormData.loginOrgCode = hasCurrentDepart ? currentOrgCode : null;
            departList.value = departs.map((item) => {
              return {
                label: item.departName,
                value: item.orgCode,
                orgCode: item.orgCode,
                departName: item.departName,
              };
            });
          }
        }
      }
    }, 500);
  }

  function handleChangeCheckCode() {
    formData.inputCode = '';
    randCodeData.checkKey = new Date().getTime() + Math.random().toString(36).slice(-4);
    getCodeInfo(randCodeData.checkKey).then((res) => {
      randCodeData.randCodeImage = res;
      randCodeData.requestCodeSuccess = true;
    });
  }

  function loginClick(type) {
    activeIndex.value = type;
  }

  async function loginHandleClick() {
    if (unref(activeIndex) === 'accountLogin') {
      accountLogin();
    } else {
      phoneLogin();
    }
  }

  async function accountLogin() {
    if (!formData.username) {
      createMessage.warn(t('sys.login.accountPlaceholder'));
      return;
    }
    if (!formData.password) {
      createMessage.warn(t('sys.login.passwordPlaceholder'));
      return;
    }
    try {
      loginLoading.value = true;
      const encryptedPassword = encryptAESCBC(formData.password);
      const { userInfo } = await userStore.login(
        toRaw({
          password: encryptedPassword,
          username: formData.username,
          loginOrgCode: formData.loginOrgCode,
          captcha: formData.inputCode,
          checkKey: randCodeData.checkKey,
          mode: 'none',
        })
      );
      if (userInfo) {
        notification.success({
          message: t('sys.login.loginSuccessTitle'),
          description: `${t('sys.login.loginSuccessDesc')}: ${userInfo.realname}`,
          duration: 3,
        });
        if (rememberMe.value && formData.username) {
          $ls.set(REMEMBER_USERNAME_KEY, formData.username);
        } else {
          $ls.remove(REMEMBER_USERNAME_KEY);
        }
      }
    } catch (error) {
      notification.error({
        message: t('sys.api.errorTip'),
        description: error.message || t('sys.login.networkExceptionMsg'),
        duration: 3,
      });
      handleChangeCheckCode();
    } finally {
      loginLoading.value = false;
    }
  }

  async function phoneLogin() {
    if (!phoneFormData.mobile) {
      createMessage.warn(t('sys.login.mobilePlaceholder'));
      return;
    }
    if (!phoneFormData.smscode) {
      createMessage.warn(t('sys.login.smsPlaceholder'));
      return;
    }
    try {
      loginLoading.value = true;
      const { userInfo }: any = await userStore.phoneLogin({
        mobile: phoneFormData.mobile,
        captcha: phoneFormData.smscode,
        loginOrgCode: phoneFormData.loginOrgCode,
        mode: 'none',
      });
      if (userInfo) {
        notification.success({
          message: t('sys.login.loginSuccessTitle'),
          description: `${t('sys.login.loginSuccessDesc')}: ${userInfo.realname}`,
          duration: 3,
        });
      }
    } catch (error) {
      notification.error({
        message: t('sys.api.errorTip'),
        description: error.message || t('sys.login.networkExceptionMsg'),
        duration: 3,
      });
    } finally {
      loginLoading.value = false;
    }
  }

  async function getLoginCode() {
    if (!phoneFormData.mobile) {
      createMessage.warn(t('sys.login.mobilePlaceholder'));
      return;
    }
    const result = await getCaptcha({ mobile: phoneFormData.mobile, smsmode: SmsEnum.LOGIN }).catch((res) => {
      if (res.code === ExceptionEnum.PHONE_SMS_FAIL_CODE) {
        openCaptchaModal(true, {});
      }
    });
    if (result) {
      const TIME_COUNT = 60;
      if (!unref(timer)) {
        timeRuning.value = TIME_COUNT;
        showInterval.value = false;
        timer.value = setInterval(() => {
          if (unref(timeRuning) > 0 && unref(timeRuning) <= TIME_COUNT) {
            timeRuning.value = timeRuning.value - 1;
          } else {
            showInterval.value = true;
            clearInterval(unref(timer));
            timer.value = null;
          }
        }, 1000);
      }
    }
  }

  function onThirdLogin(type) {
    thirdModalRef.value.onThirdLogin(type);
  }

  function forgetHandelClick() {
    forgotLoaded.value = true;
    type.value = 'forgot';
    setTimeout(() => {
      forgotRef.value?.initForm();
    }, 300);
  }

  function goBack() {
    activeIndex.value = 'accountLogin';
    type.value = 'login';
  }

  function handleSuccess(value) {
    Object.assign(formData, value);
    Object.assign(phoneFormData, { mobile: '', smscode: '' });
    type.value = 'login';
    activeIndex.value = 'accountLogin';
    handleChangeCheckCode();
  }

  function registerHandleClick() {
    registerLoaded.value = true;
    type.value = 'register';
    setTimeout(() => {
      registerRef.value?.initForm();
    }, 300);
  }

  function codeHandleClick() {
    codeLoginLoaded.value = true;
    type.value = 'codeLogin';
    setTimeout(() => {
      codeRef.value?.initFrom();
    }, 300);
  }

  onMounted(() => {
    handleChangeCheckCode();
    const saved = $ls.get(REMEMBER_USERNAME_KEY);
    if (saved) {
      formData.username = saved;
      rememberMe.value = true;
    }
  });
</script>

<style lang="less" scoped>
  @accent: #0f766e;
  @ink: #f8fafc;
  @panel: #ffffff;

  .mid-login {
    min-height: 100vh;
    background: @ink;
    position: relative;
    overflow: hidden;
  }

  .mid-login__tools {
    position: absolute;
    top: 16px;
    right: 18px;
    z-index: 20;
    display: flex;
    align-items: center;
    gap: 8px;
    :deep(.jeecg-dark-switch),
    :deep(.anticon) {
      color: rgba(15, 23, 42, 0.55);
    }
  }

  .mid-login__shell {
    display: grid;
    grid-template-columns: minmax(440px, 1.15fr) minmax(460px, 0.95fr);
    min-height: 100vh;
    padding-bottom: 36px;
  }

  .mid-brand {
    position: relative;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    padding: 44px 52px 40px;
    color: #0f172a;
    background:
      radial-gradient(ellipse 70% 55% at 12% 12%, rgba(20, 184, 166, 0.1), transparent 55%),
      radial-gradient(ellipse 55% 45% at 88% 78%, rgba(56, 189, 248, 0.08), transparent 50%),
      linear-gradient(165deg, #f8fcff 0%, #f5fbf9 50%, #ffffff 100%);
    overflow: hidden;
    border-right: 1px solid #e8eef5;

    &::before {
      content: '';
      position: absolute;
      inset: 0;
      background-image:
        linear-gradient(rgba(15, 118, 110, 0.035) 1px, transparent 1px),
        linear-gradient(90deg, rgba(15, 118, 110, 0.035) 1px, transparent 1px);
      background-size: 56px 56px;
      mask-image: radial-gradient(ellipse 80% 70% at 40% 30%, #000 10%, transparent 75%);
      pointer-events: none;
    }
  }

  .orbit {
    position: absolute;
    border: 1px solid rgba(13, 148, 136, 0.2);
    border-radius: 50%;
    pointer-events: none;
  }
  .orbit-a {
    width: 480px;
    height: 480px;
    right: -160px;
    bottom: -120px;
    animation: spinSlow 40s linear infinite;
    box-shadow: inset 0 0 60px rgba(13, 148, 136, 0.05);
  }
  .orbit-b {
    width: 280px;
    height: 280px;
    right: -40px;
    bottom: 40px;
    border-color: rgba(14, 165, 233, 0.22);
    animation: spinSlow 28s linear infinite reverse;
  }

  .mid-brand__top,
  .mid-brand__hero,
  .mid-brand__foot {
    position: relative;
    z-index: 1;
  }

  .mid-brand__top {
    display: flex;
    align-items: center;
    gap: 14px;
  }

  .brand-mark {
    width: 42px;
    height: 42px;
    border-radius: 12px;
    background: linear-gradient(135deg, rgba(13, 148, 136, 0.95), rgba(14, 165, 233, 0.85));
    position: relative;
    box-shadow: 0 8px 20px rgba(13, 148, 136, 0.25);

    &::before {
      content: '';
      position: absolute;
      inset: 10px;
      border: 2px solid rgba(255, 255, 255, 0.9);
      border-radius: 4px;
      border-right-color: transparent;
      transform: rotate(45deg);
    }
  }

  .brand-name {
    font-size: 18px;
    font-weight: 650;
    letter-spacing: 0.02em;
  }

  .brand-sub {
    margin-top: 4px;
    font-size: 11px;
    letter-spacing: 0.16em;
    color: rgba(13, 148, 136, 0.85);
  }

  .mid-brand__hero {
    max-width: 540px;
    padding: 56px 0;

    h1 {
      margin: 14px 0 0;
      font-size: 42px;
      font-weight: 650;
      line-height: 1.2;
      letter-spacing: 0.01em;
      color: #0f172a;
    }

    p {
      margin: 18px 0 0;
      font-size: 15px;
      line-height: 1.75;
      color: rgba(51, 65, 85, 0.88);
      max-width: 440px;
    }
  }

  .hero-chip {
    display: inline-flex;
    padding: 4px 10px;
    border-radius: 999px;
    border: 1px solid rgba(13, 148, 136, 0.28);
    background: rgba(13, 148, 136, 0.08);
    color: @accent;
    font-size: 11px;
    letter-spacing: 0.12em;
  }

  .brand-points {
    margin: 36px 0 0;
    padding: 0;
    list-style: none;

    li {
      position: relative;
      padding: 12px 0 12px 24px;
      font-size: 14px;
      color: rgba(30, 41, 59, 0.9);
      border-bottom: 1px solid rgba(148, 163, 184, 0.22);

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
        background: @accent;
        box-shadow: 0 0 0 4px rgba(13, 148, 136, 0.14);
      }
    }
  }

  .mid-brand__foot {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 12px;
    letter-spacing: 0.06em;
    color: rgba(100, 116, 139, 0.9);

    .dot {
      width: 3px;
      height: 3px;
      border-radius: 50%;
      background: @accent;
      opacity: 0.7;
    }
  }

  .mid-panel {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 48px 32px;
    background: #f8fafc;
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
      color: rgba(15, 23, 42, 0.45);
      text-decoration: none;

      &:hover {
        color: @accent;
      }
    }
  }
  //update-end---author:hejg ---date:2026-08-18 for：【登录页】PC/H5展示ICP备案-----------

  .mid-card {
    width: 100%;
    max-width: 420px;
    padding: 36px 36px 28px;
    background: #fff;
    border: 1px solid #e8eef5;
    border-radius: 16px;
    box-shadow: 0 12px 36px rgba(15, 23, 42, 0.06);

    &--sub {
      max-width: 460px;
      :deep(.aui-content),
      :deep(.aui-container),
      :deep(.aui-form) {
        min-height: auto;
      }
      :deep(.aui-formBox),
      :deep(.aui-formWell),
      :deep(.aui-input-line),
      :deep(.aui-account) {
        color: #0f172a;
      }
    }
  }

  .panel-kicker {
    font-size: 22px;
    font-weight: 650;
    color: #0f172a;
  }

  .panel-desc {
    margin-top: 6px;
    margin-bottom: 18px;
    font-size: 13px;
    color: rgba(100, 116, 139, 0.95);
  }

  .mid-tabs {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
    margin-bottom: 18px;
    padding: 4px;
    background: #f1f5f9;
    border-radius: 10px;
    border: 1px solid rgba(148, 163, 184, 0.18);
  }

  .mid-tab {
    height: 36px;
    border: none;
    background: transparent;
    border-radius: 8px;
    color: rgba(100, 116, 139, 0.95);
    cursor: pointer;
    font-size: 14px;

    &.active {
      background: #fff;
      color: @accent;
      font-weight: 600;
      box-shadow: 0 1px 4px rgba(15, 23, 42, 0.08);
    }
  }

  .field {
    margin-bottom: 14px;
    :deep(.ant-input),
    :deep(.ant-input-affix-wrapper),
    :deep(.ant-select-selector) {
      background: #fff !important;
      border-color: rgba(148, 163, 184, 0.35) !important;
      color: #0f172a !important;
      border-radius: 8px !important;
    }
    :deep(.ant-input::placeholder) {
      color: rgba(148, 163, 184, 0.85);
    }
  }

  .captcha-row {
    display: grid;
    grid-template-columns: 1fr 118px;
    gap: 10px;
    align-items: center;
  }

  .captcha-box {
    height: 40px;
    border: 1px solid rgba(148, 163, 184, 0.35);
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    background: #fff;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .sms-btn {
    height: 40px;
  }

  .field-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    :deep(.ant-checkbox + span) {
      color: rgba(51, 65, 85, 0.9);
    }
  }

  .link {
    color: @accent;
    font-size: 13px;
  }

  .login-btn {
    margin-top: 8px;
    height: 44px;
    font-weight: 600;
    background: linear-gradient(135deg, #0d9488, #0284c7) !important;
    border: none !important;
    box-shadow: 0 10px 24px rgba(13, 148, 136, 0.22);

    &:hover {
      filter: brightness(1.04);
    }
  }

  .sub-actions {
    display: grid;
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】H5登录页暂时隐藏注册-----------
    grid-template-columns: 1fr;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】H5登录页暂时隐藏注册-----------
    gap: 10px;
    margin-top: 12px;

    :deep(.ant-btn) {
      background: #fff;
      border-color: rgba(148, 163, 184, 0.4);
      color: rgba(51, 65, 85, 0.9);

      &:hover {
        border-color: @accent;
        color: @accent;
      }
    }
  }

  .other-title {
    margin: 20px 0 12px;
    text-align: center;
    font-size: 12px;
    color: rgba(100, 116, 139, 0.9);
    position: relative;

    &::before,
    &::after {
      content: '';
      position: absolute;
      top: 50%;
      width: 28%;
      height: 1px;
      background: rgba(148, 163, 184, 0.28);
    }

    &::before {
      left: 0;
    }

    &::after {
      right: 0;
    }
  }

  .other-ways {
    display: flex;
    justify-content: center;
    gap: 22px;

    a {
      color: rgba(100, 116, 139, 0.85);
      font-size: 22px;

      &:hover {
        color: @accent;
      }
    }
  }

  @keyframes spinSlow {
    to {
      transform: rotate(360deg);
    }
  }
  @keyframes gridPulse {
    0%,
    100% {
      opacity: 0.45;
    }
    50% {
      opacity: 0.85;
    }
  }

  @media (max-width: 1100px) {
    .mid-login__shell {
      grid-template-columns: 1fr;
    }

    .mid-brand {
      padding: 28px 24px 20px;
    }

    .mid-brand__hero {
      padding: 24px 0 8px;

      h1 {
        font-size: 28px;
      }
    }

    .brand-points,
    .orbit {
      display: none;
    }

    .mid-panel {
      padding: 20px 16px 40px;
      align-items: flex-start;
    }

    .mid-card {
      margin: 0 auto;
      padding: 28px 22px 22px;
    }
  }
</style>

<style lang="less">
  @prefix-cls: ~'@{namespace}-mini-login';

  html[data-theme='dark'] {
    .@{prefix-cls} {
      background: #f8fafc !important;
    }
  }
</style>
