<!--
 * @Description: app logo
-->
<template>
  <div class="anticon" :class="getAppLogoClass" @click="goHome">
    <img v-if="brandLogoUrl && !logoLoadError" :src="brandLogoUrl" class="brand-logo" alt="logo" @error="onLogoError" />
    <span v-else class="brand-mark" aria-hidden="true"></span>
    <div class="ml-2 truncate md:opacity-100" :class="getTitleClass" v-show="showTitle">
      {{ brandTitle }}
    </div>
  </div>
</template>
<script lang="ts" setup>
  import { computed, ref, unref, watch } from 'vue';
  import { useGo } from '/@/hooks/web/usePage';
  import { useMenuSetting } from '/@/hooks/setting/useMenuSetting';
  import { useDesign } from '/@/hooks/web/useDesign';
  import { PageEnum } from '/@/enums/pageEnum';
  import { useUserStore } from '/@/store/modules/user';
  import { useTenantBrand } from '/@/hooks/web/useTenantBrand';

  const props = defineProps({
    theme: { type: String, validator: (v: string) => ['light', 'dark'].includes(v) },
    showTitle: { type: Boolean, default: true },
    alwaysShowTitle: { type: Boolean },
  });

  const { prefixCls } = useDesign('app-logo');
  const { getCollapsedShowTitle } = useMenuSetting();
  const userStore = useUserStore();
  const { brandTitle, brandLogoUrl } = useTenantBrand();
  const logoLoadError = ref(false);

  watch(brandLogoUrl, () => {
    logoLoadError.value = false;
  });

  function onLogoError() {
    logoLoadError.value = true;
  }

  const go = useGo();

  const getAppLogoClass = computed(() => [prefixCls, props.theme, { 'collapsed-show-title': unref(getCollapsedShowTitle) }]);

  const getTitleClass = computed(() => [
    `${prefixCls}__title`,
    {
      'xs:opacity-0': !props.alwaysShowTitle,
    },
  ]);

  function goHome() {
    go(userStore.getUserInfo.homePath || PageEnum.BASE_HOME);
  }
</script>
<style lang="less" scoped>
  @prefix-cls: ~'@{namespace}-app-logo';

  .@{prefix-cls} {
    display: flex;
    align-items: center;
    padding-left: 7px;
    cursor: pointer;
    transition: all 0.2s ease;
    &.jeecg-layout-mix-sider-logo,
    &.jeecg-layout-menu-logo {
      background: @sider-logo-bg-color;
    }

    &.collapsed-show-title {
      padding-left: 20px;
    }

    &.light &__title {
      color: @primary-color;
    }

    &.dark &__title {
      color: @white;
    }

    &__title {
      font-size: 16px;
      font-weight: 600;
      transition: all 0.5s;
      line-height: normal;
      max-width: 160px;
    }

    .brand-logo {
      width: 28px;
      height: 28px;
      flex-shrink: 0;
      border-radius: 8px;
      object-fit: contain;
      background: #fff;
    }

    .brand-mark {
      width: 28px;
      height: 28px;
      flex-shrink: 0;
      border-radius: 8px;
      background: linear-gradient(135deg, #14b8a6 0%, #0ea5e9 100%);
      position: relative;
      box-shadow: 0 0 12px rgba(45, 212, 191, 0.35);

      &::before {
        content: '';
        position: absolute;
        inset: 7px;
        border: 2px solid rgba(255, 255, 255, 0.92);
        border-radius: 2px;
        border-right-color: transparent;
        transform: rotate(45deg);
      }
    }
  }
</style>
