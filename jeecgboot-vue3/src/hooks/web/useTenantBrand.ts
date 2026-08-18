import { computed, onMounted, ref, watch } from 'vue';
import { useGlobSetting } from '/@/hooks/setting';
import { useUserStore } from '/@/store/modules/user';
import { getFileAccessHttpUrl } from '/@/utils/common/compUtils';
import { getUserTenants } from '/@/views/system/tenant/tenant.api';

let tenantBrandLoaded = false;
let tenantBrandLoading: Promise<void> | null = null;

function resetTenantBrandCache() {
  tenantBrandLoaded = false;
  tenantBrandLoading = null;
}

/**
 * 当前登录租户品牌（名称 / Logo），无租户时回退到全局标题
 */
export function useTenantBrand() {
  const userStore = useUserStore();
  const { title: globTitle } = useGlobSetting();
  const brandTick = ref(0);

  const currentTenant = computed(() => {
    // 依赖 brandTick，便于异步补全 tenantList 后刷新视图
    brandTick.value;
    const tenantId = userStore.getTenant;
    if (tenantId === undefined || tenantId === null || tenantId === '') {
      return null;
    }
    const list = (userStore.getLoginInfo?.tenantList || []) as Array<{ id?: string | number; name?: string; companyLogo?: string }>;
    return list.find((item) => String(item.id) === String(tenantId)) || null;
  });

  const brandTitle = computed(() => currentTenant.value?.name || globTitle);

  const brandLogoUrl = computed(() => {
    const logo = currentTenant.value?.companyLogo;
    return logo ? getFileAccessHttpUrl(logo) : '';
  });

  async function ensureTenantBrand() {
    const tenantId = userStore.getTenant;
    if (tenantId === undefined || tenantId === null || tenantId === '') {
      return;
    }
    const list = (userStore.getLoginInfo?.tenantList || []) as Array<Record<string, any>>;
    // 登录结果已带 companyLogo 字段时无需再请求
    if (list.some((item) => Object.prototype.hasOwnProperty.call(item, 'companyLogo'))) {
      tenantBrandLoaded = true;
      brandTick.value++;
      return;
    }
    if (tenantBrandLoaded) {
      return;
    }
    if (tenantBrandLoading) {
      await tenantBrandLoading;
      brandTick.value++;
      return;
    }
    tenantBrandLoading = (async () => {
      try {
        const result = await getUserTenants({}, { errorMessageMode: 'none' });
        const tenantList = result?.list || [];
        if (tenantList.length > 0) {
          userStore.setLoginInfo({ ...userStore.getLoginInfo, tenantList } as any);
        }
      } catch (_e) {
        // 忽略品牌加载失败，回退全局标题
      } finally {
        tenantBrandLoaded = true;
        tenantBrandLoading = null;
        brandTick.value++;
      }
    })();
    await tenantBrandLoading;
  }

  onMounted(() => {
    ensureTenantBrand();
  });

  watch(
    () => userStore.getToken,
    (token) => {
      if (!token) {
        resetTenantBrandCache();
        brandTick.value++;
      }
    }
  );

  watch(
    () => userStore.getTenant,
    () => {
      brandTick.value++;
    }
  );

  return {
    currentTenant,
    brandTitle,
    brandLogoUrl,
    ensureTenantBrand,
  };
}
