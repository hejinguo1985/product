<template>
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="isUpdate ? '编辑设备' : '新增设备'"
    :width="820"
    :okText="isUpdate ? '保存' : '保存并生码'"
    destroyOnClose
    @ok="handleSubmit"
  >
    <!-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备编辑弹窗----------- -->
    <div class="form-hint">选择产品型号后填写动态参数，上传图片与图纸，便于扫码查看出厂档案。</div>
    <a-form :label-col="{ span: 5 }" :wrapper-col="{ span: 18 }">
      <a-divider orientation="left">基础信息</a-divider>
      <a-form-item label="设备名称" required>
        <a-input v-model:value="form.equipName" placeholder="出厂设备名称" />
      </a-form-item>
      <a-form-item label="设备编码">
        <a-input v-model:value="form.equipCode" placeholder="留空则自动生成" :disabled="isUpdate" />
      </a-form-item>
      <a-row :gutter="12">
        <a-col :span="12">
          <a-form-item label="产品型号" required :label-col="{ span: 10 }" :wrapper-col="{ span: 14 }">
            <a-select
              v-model:value="form.typeId"
              placeholder="请选择型号"
              show-search
              option-filter-prop="label"
              :options="typeOptions"
              style="width: 100%"
              @change="onTypeChange"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="状态" :label-col="{ span: 8 }" :wrapper-col="{ span: 16 }">
            <a-select v-model:value="form.status" :options="statusOpts" style="width: 100%" />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row :gutter="12">
        <a-col :span="12">
          <a-form-item label="所属客户" :label-col="{ span: 10 }" :wrapper-col="{ span: 14 }">
            <a-select
              v-model:value="form.customerId"
              placeholder="选择客户"
              allow-clear
              show-search
              option-filter-prop="label"
              :options="customerOptions"
              style="width: 100%"
              @change="onCustomerChange"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="所属项目" :label-col="{ span: 8 }" :wrapper-col="{ span: 16 }">
            <a-select
              v-model:value="form.projectId"
              placeholder="选择项目"
              allow-clear
              show-search
              option-filter-prop="label"
              :options="projectOptions"
              style="width: 100%"
              @change="onProjectChange"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row :gutter="12">
        <a-col :span="12">
          <a-form-item label="出厂序列号" :label-col="{ span: 10 }" :wrapper-col="{ span: 14 }">
            <a-input v-model:value="form.serialNo" />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="规格型号" :label-col="{ span: 8 }" :wrapper-col="{ span: 16 }">
            <a-input v-model:value="form.modelSpec" />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row :gutter="12">
        <a-col :span="12">
          <a-form-item label="安装位置" :label-col="{ span: 10 }" :wrapper-col="{ span: 14 }">
            <a-input v-model:value="form.location" />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="厂内责任人" :label-col="{ span: 8 }" :wrapper-col="{ span: 16 }">
            <a-input v-model:value="form.responsible" />
          </a-form-item>
        </a-col>
      </a-row>
      <a-form-item label="客户可看图纸">
        <a-switch v-model:checked="form.customerCanViewDrawing" :checked-value="1" :un-checked-value="0" />
      </a-form-item>

      <a-divider orientation="left" v-if="paramFields.length">动态参数</a-divider>
      <template v-for="f in paramFields" :key="f.id || f.fieldCode">
        <a-form-item :label="f.fieldName" :required="f.required === 1">
          <a-select
            v-if="f.fieldType === 'select'"
            v-model:value="paramsMap[f.fieldCode]"
            :options="parseOptions(f.options)"
            allow-clear
            style="width: 100%"
          />
          <a-input-number
            v-else-if="f.fieldType === 'number'"
            v-model:value="paramsMap[f.fieldCode]"
            style="width: 100%"
          />
          <a-date-picker
            v-else-if="f.fieldType === 'date'"
            v-model:value="paramsMap[f.fieldCode]"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
          <a-textarea v-else-if="f.fieldType === 'textarea'" v-model:value="paramsMap[f.fieldCode]" :rows="2" />
          <a-input v-else v-model:value="paramsMap[f.fieldCode]" />
        </a-form-item>
      </template>

      <a-divider orientation="left">图片与图纸</a-divider>
      <a-form-item label="设备图片">
        <JImageUpload v-model:value="form.images" :fileMax="20" bizPath="asset/equip" />
      </a-form-item>
      <a-form-item label="图纸资料">
        <JUpload v-model:value="form.drawings" :maxCount="20" multiple download mover bizPath="asset/equip" text="上传图纸" />
      </a-form-item>
      <a-form-item label="备注">
        <a-textarea v-model:value="form.remark" :rows="2" />
      </a-form-item>
    </a-form>
    <!-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备编辑弹窗----------- -->
  </BasicModal>
</template>

<script lang="ts" setup>
  import { ref, reactive, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { JImageUpload } from '/@/components/Form';
  import JUpload from '/@/components/Form/src/jeecg/components/JUpload/JUpload.vue';
  import { saveOrUpdateEquipment, getEquipmentById } from '../equipment.api';
  import { listEquipType, listFields } from '../../equipType/type.api';
  import { listCustomer } from '../../customer/customer.api';
  import { listProject } from '../../project/project.api';

  //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备编辑弹窗-----------
  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const isUpdate = ref(false);
  const statusOpts = [
    { label: '正常', value: '正常' },
    { label: '异常', value: '异常' },
    { label: '停用', value: '停用' },
  ];

  const typeOptions = ref<{ label: string; value: string; typeName?: string }[]>([]);
  const customerOptions = ref<{ label: string; value: string }[]>([]);
  const projectOptions = ref<{ label: string; value: string; customerId?: string }[]>([]);
  const allProjects = ref<any[]>([]);
  const paramFields = ref<any[]>([]);
  const paramsMap = reactive<Record<string, any>>({});

  const form = reactive<any>({
    id: undefined,
    equipName: '',
    equipCode: '',
    typeId: undefined,
    typeName: '',
    customerId: undefined,
    customerName: '',
    projectId: undefined,
    projectName: '',
    serialNo: '',
    modelSpec: '',
    location: '',
    responsible: '',
    status: '正常',
    paramsJson: '',
    images: '',
    drawings: '',
    customerCanViewDrawing: 0,
    remark: '',
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    resetForm();
    setModalProps({ confirmLoading: false });
    isUpdate.value = !!data?.isUpdate;
    await Promise.all([loadTypes(), loadCustomers(), loadProjects()]);
    if (unref(isUpdate) && data?.record?.id) {
      const record = await getEquipmentById({ id: data.record.id });
      Object.assign(form, {
        ...record,
        customerCanViewDrawing: record?.customerCanViewDrawing ?? 0,
      });
      filterProjects(form.customerId);
      if (form.typeId) {
        await loadParamFields(form.typeId);
        fillParams(form.paramsJson);
      }
    }
  });

  function resetForm() {
    Object.assign(form, {
      id: undefined,
      equipName: '',
      equipCode: '',
      typeId: undefined,
      typeName: '',
      customerId: undefined,
      customerName: '',
      projectId: undefined,
      projectName: '',
      serialNo: '',
      modelSpec: '',
      location: '',
      responsible: '',
      status: '正常',
      paramsJson: '',
      images: '',
      drawings: '',
      customerCanViewDrawing: 0,
      remark: '',
    });
    paramFields.value = [];
    Object.keys(paramsMap).forEach((k) => delete paramsMap[k]);
  }

  async function loadTypes() {
    const res = await listEquipType({ pageNo: 1, pageSize: 500 });
    const rows = res?.records || res?.list || [];
    typeOptions.value = rows.map((t) => ({ label: t.typeName, value: t.id, typeName: t.typeName }));
  }

  async function loadCustomers() {
    const res = await listCustomer({ pageNo: 1, pageSize: 500, status: '启用' });
    const rows = res?.records || res?.list || [];
    customerOptions.value = rows.map((c) => ({ label: c.customerName, value: c.id }));
  }

  async function loadProjects() {
    const res = await listProject({ pageNo: 1, pageSize: 500 });
    allProjects.value = res?.records || res?.list || [];
    filterProjects(form.customerId);
  }

  function filterProjects(customerId?: string) {
    const rows = customerId
      ? allProjects.value.filter((p) => p.customerId === customerId)
      : allProjects.value;
    projectOptions.value = rows.map((p) => ({
      label: p.projectName,
      value: p.id,
      customerId: p.customerId,
    }));
  }

  async function loadParamFields(typeId: string) {
    const res = await listFields({ typeId });
    paramFields.value = Array.isArray(res) ? res : res?.records || res?.list || [];
    Object.keys(paramsMap).forEach((k) => delete paramsMap[k]);
    paramFields.value.forEach((f) => {
      paramsMap[f.fieldCode] = undefined;
    });
  }

  function fillParams(paramsJson?: string) {
    let obj: Recordable = {};
    try {
      obj = paramsJson ? JSON.parse(paramsJson) : {};
    } catch {
      obj = {};
    }
    paramFields.value.forEach((f) => {
      paramsMap[f.fieldCode] = obj[f.fieldCode] ?? undefined;
    });
  }

  function parseOptions(opt?: string) {
    return (opt || '')
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .map((s) => ({ label: s, value: s }));
  }

  async function onTypeChange(val: string, opt: any) {
    form.typeName = opt?.typeName || opt?.label || '';
    if (val) await loadParamFields(val);
    else {
      paramFields.value = [];
      Object.keys(paramsMap).forEach((k) => delete paramsMap[k]);
    }
  }

  function onCustomerChange(val: string, opt: any) {
    form.customerName = opt?.label || '';
    form.projectId = undefined;
    form.projectName = '';
    filterProjects(val);
  }

  function onProjectChange(_val: string, opt: any) {
    form.projectName = opt?.label || '';
  }

  async function handleSubmit() {
    if (!form.equipName?.trim()) {
      createMessage.warning('请填写设备名称');
      return;
    }
    if (!form.typeId) {
      createMessage.warning('请选择产品型号');
      return;
    }
    for (const f of paramFields.value) {
      if (f.required === 1 && (paramsMap[f.fieldCode] === undefined || paramsMap[f.fieldCode] === null || paramsMap[f.fieldCode] === '')) {
        createMessage.warning(`请填写：${f.fieldName}`);
        return;
      }
    }
    setModalProps({ confirmLoading: true });
    try {
      const paramsJson = JSON.stringify({ ...paramsMap });
      const payload = { ...form, paramsJson };
      const res = await saveOrUpdateEquipment(payload, unref(isUpdate));
      createMessage.success(unref(isUpdate) ? '保存成功' : '设备已创建');
      closeModal();
      emit('success', { isUpdate: unref(isUpdate), record: unref(isUpdate) ? payload : res || payload });
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
  //update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备编辑弹窗-----------
</script>

<style lang="less" scoped>
  .form-hint {
    margin-bottom: 12px;
    padding: 10px 12px;
    border-radius: 6px;
    background: #f7f8fa;
    border: 1px solid #eef0f3;
    color: rgba(0, 0, 0, 0.65);
    font-size: 13px;
  }
</style>
