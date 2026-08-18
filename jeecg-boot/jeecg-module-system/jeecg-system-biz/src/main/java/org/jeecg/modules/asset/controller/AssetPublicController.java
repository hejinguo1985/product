package org.jeecg.modules.asset.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.config.TenantContext;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.TokenUtils;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.modules.asset.entity.AssetCustomerContact;
import org.jeecg.modules.asset.entity.AssetEquipField;
import org.jeecg.modules.asset.entity.AssetEquipment;
import org.jeecg.modules.asset.entity.AssetFault;
import org.jeecg.modules.asset.entity.AssetServiceRecord;
import org.jeecg.modules.asset.mapper.AssetEquipmentMapper;
import org.jeecg.modules.asset.notify.AssetNotifyService;
import org.jeecg.modules.asset.service.IAssetCustomerContactService;
import org.jeecg.modules.asset.service.IAssetEquipFieldService;
import org.jeecg.modules.asset.service.IAssetEquipmentService;
import org.jeecg.modules.asset.service.IAssetFaultService;
import org.jeecg.modules.asset.service.IAssetServiceRecordService;
import org.jeecg.modules.asset.vo.AssetFaultCardVO;
import org.jeecg.modules.asset.vo.AssetScanVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 一物一码-H5接口：扫码档案可匿名；申报/服务需登录
 */
@Slf4j
@Tag(name = "一物一码-H5接口")
@RestController
@RequestMapping("/asset/public")
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】H5扫码与申报服务接口-----------
public class AssetPublicController {

    @Autowired
    private IAssetEquipmentService equipmentService;
    @Autowired
    private IAssetEquipFieldService equipFieldService;
    @Autowired
    private IAssetCustomerContactService contactService;
    @Autowired
    private IAssetFaultService faultService;
    @Autowired
    private IAssetServiceRecordService serviceRecordService;
    @Autowired
    private AssetNotifyService notifyService;

    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】扫码档案允许未登录查看-----------
    @IgnoreAuth
    @Operation(summary = "H5扫码-设备档案与字段(可匿名)")
    @GetMapping("/scan")
    public Result<AssetScanVO> scan(@RequestParam(name = "equipCode") String equipCode,
                                    @RequestParam(name = "tenantId", required = false) String tenantId) {
        String oldTenant = TenantContext.getTenant();
        try {
            AssetEquipment equipment = null;
            if (StringUtils.isNotBlank(tenantId)) {
                TenantContext.setTenant(tenantId);
                equipment = equipmentService.getByEquipCode(equipCode);
            }
            // 未带租户 / 当前租户未命中：跨租户按编码查（一物一码全局唯一码场景）
            if (equipment == null) {
                equipment = equipmentService.getByEquipCodeIgnoreTenant(equipCode);
            }
            if (equipment == null) {
                return Result.error("未找到设备：" + equipCode);
            }
            // 后续字段/图纸查询切到设备所属租户
            if (equipment.getTenantId() != null) {
                TenantContext.setTenant(String.valueOf(equipment.getTenantId()));
            }

            //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】IgnoreAuth下从Token识别登录用户-----------
            // @IgnoreAuth 时 Shiro 往往不注入 Subject，需从 X-Access-Token 解析用户名
            String username = null;
            try {
                Object principal = SecurityUtils.getSubject().getPrincipal();
                if (principal instanceof LoginUser) {
                    username = ((LoginUser) principal).getUsername();
                }
            } catch (Exception ignore) {
                // 未注入主体
            }
            if (StringUtils.isBlank(username)) {
                try {
                    String token = TokenUtils.getTokenByRequest();
                    if (StringUtils.isNotBlank(token)) {
                        username = JwtUtil.getUsername(token);
                    }
                } catch (Exception ignore) {
                    // token 无效按未登录
                }
            }
            //update-end---author:hejg ---date:2026-08-12 for：【一物一码】IgnoreAuth下从Token识别登录用户-----------
            //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】工作人员判定说明-----------
            // 客户：登录账号已绑定「客户联系人」
            // 工作人员：已登录，且不是客户联系人（系统账号如 admin/工程师）
            boolean isCustomerContact = StringUtils.isNotBlank(username) && contactService.existsByUsername(username);
            boolean isEngineer = StringUtils.isNotBlank(username) && !isCustomerContact;
            // admin 即使误绑联系人，仍按工作人员
            if (StringUtils.isNotBlank(username) && "admin".equalsIgnoreCase(username)) {
                isEngineer = true;
                isCustomerContact = false;
            }
            //update-end---author:hejg ---date:2026-08-12 for：【一物一码】工作人员判定说明-----------

            List<AssetEquipField> fields = equipFieldService.listByTypeId(equipment.getTypeId());
            fields = fields.stream()
                    .filter(f -> f.getScanShow() == null || f.getScanShow() == 1)
                    .collect(Collectors.toList());
            // 未登录 / 客户：仅展示允许客户看的参数；工作人员看全部扫码字段
            if (!isEngineer) {
                fields = fields.stream()
                        .filter(f -> f.getCustomerShow() == null || f.getCustomerShow() == 1)
                        .collect(Collectors.toList());
            }

            // 图纸：工作人员可见；访客/客户按设备「客户可看图纸」开关（档案内容与登录客户一致）
            boolean canViewDrawing = isEngineer
                    || (equipment.getCustomerCanViewDrawing() != null && equipment.getCustomerCanViewDrawing() == 1);
            if (!canViewDrawing) {
                equipment.setDrawings(null);
            }

            AssetScanVO vo = new AssetScanVO();
            vo.setEquipment(equipment);
            vo.setFields(fields);
            vo.setIsEngineer(isEngineer);
            vo.setIsCustomerContact(isCustomerContact);
            vo.setCanViewDrawing(canViewDrawing);
            return Result.OK(vo);
        } finally {
            if (StringUtils.isNotBlank(oldTenant)) {
                TenantContext.setTenant(oldTenant);
            } else {
                TenantContext.clear();
            }
        }
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】扫码档案允许未登录查看-----------

    @Operation(summary = "H5-客户故障申报")
    @PostMapping("/fault/submit")
    public Result<AssetFault> submitFault(@RequestBody AssetFault fault) {
        if (StringUtils.isBlank(fault.getEquipId()) && StringUtils.isBlank(fault.getEquipCode())) {
            return Result.error("设备不能为空");
        }
        AssetEquipment equipment = null;
        if (StringUtils.isNotBlank(fault.getEquipId())) {
            equipment = equipmentService.getById(fault.getEquipId());
        } else {
            equipment = equipmentService.getByEquipCode(fault.getEquipCode());
        }
        if (equipment == null) {
            return Result.error("设备不存在");
        }

        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        fault.setEquipId(equipment.getId());
        fault.setEquipCode(equipment.getEquipCode());
        fault.setEquipName(equipment.getEquipName());
        if (StringUtils.isBlank(fault.getCustomerId())) {
            fault.setCustomerId(equipment.getCustomerId());
        }
        fault.setStatus("待处理");
        fault.setReportTime(new Date());
        //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】生成工单号与位置快照-----------
        if (StringUtils.isBlank(fault.getFaultNo())) {
            fault.setFaultNo(faultService.nextFaultNo());
        }
        if (StringUtils.isBlank(fault.getEquipLocation())) {
            fault.setEquipLocation(equipment.getLocation());
        }
        //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】生成工单号与位置快照-----------
        if (user != null) {
            if (StringUtils.isBlank(fault.getReporter())) {
                fault.setReporter(user.getRealname());
            }
            fault.setReporterUsername(user.getUsername());
        }
        faultService.save(fault);

        notifyService.notifyFaultReport(
                fault.getEquipName(),
                fault.getEquipCode(),
                fault.getFaultType(),
                fault.getReporter(),
                fault.getDescription(),
                equipment.getResponsible(),
                "admin"
        );
        if (!"停用".equals(equipment.getStatus())) {
            equipment.setStatus("异常");
            equipmentService.updateById(equipment);
        }
        return Result.OK("申报成功！", fault);
    }

    @Operation(summary = "H5-工程师现场服务提交")
    @PostMapping("/service/submit")
    public Result<AssetServiceRecord> submitService(@RequestBody AssetServiceRecord record) {
        if (StringUtils.isBlank(record.getEquipId()) && StringUtils.isBlank(record.getEquipCode())) {
            return Result.error("设备不能为空");
        }
        AssetEquipment equipment = null;
        if (StringUtils.isNotBlank(record.getEquipId())) {
            equipment = equipmentService.getById(record.getEquipId());
        } else {
            equipment = equipmentService.getByEquipCode(record.getEquipCode());
        }
        if (equipment == null) {
            return Result.error("设备不存在");
        }

        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        record.setEquipId(equipment.getId());
        record.setEquipCode(equipment.getEquipCode());
        record.setEquipName(equipment.getEquipName());
        if (StringUtils.isBlank(record.getServiceType())) {
            record.setServiceType("现场检查");
        }
        if (StringUtils.isBlank(record.getResult())) {
            record.setResult("正常");
        }
        if (record.getServiceTime() == null) {
            record.setServiceTime(new Date());
        }
        if (user != null) {
            if (StringUtils.isBlank(record.getEngineer())) {
                record.setEngineer(user.getRealname());
            }
            record.setEngineerUsername(user.getUsername());
        }
        serviceRecordService.save(record);

        equipment.setLastServiceTime(record.getServiceTime());
        if ("异常".equals(record.getResult()) && !"停用".equals(equipment.getStatus())) {
            equipment.setStatus("异常");
        } else if ("正常".equals(record.getResult()) && !"停用".equals(equipment.getStatus())) {
            equipment.setStatus("正常");
        }
        equipmentService.updateById(equipment);
        return Result.OK("提交成功！", record);
    }

    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】工单列表可匿名只读-----------
    @IgnoreAuth
    @Operation(summary = "H5-故障列表(可匿名只读)")
    @GetMapping("/fault/list")
    public Result<List<AssetFault>> faultList(@RequestParam(name = "equipId") String equipId,
                                              @RequestParam(name = "tenantId", required = false) String tenantId) {
        String oldTenant = TenantContext.getTenant();
        try {
            bindTenantForEquip(equipId, tenantId);
            return Result.OK(faultService.listByEquipId(equipId));
        } finally {
            if (StringUtils.isNotBlank(oldTenant)) {
                TenantContext.setTenant(oldTenant);
            } else {
                TenantContext.clear();
            }
        }
    }

    @IgnoreAuth
    @Operation(summary = "H5-服务记录列表(可匿名只读)")
    @GetMapping("/service/list")
    public Result<List<AssetServiceRecord>> serviceList(@RequestParam(name = "equipId") String equipId,
                                                        @RequestParam(name = "tenantId", required = false) String tenantId) {
        String oldTenant = TenantContext.getTenant();
        try {
            bindTenantForEquip(equipId, tenantId);
            return Result.OK(serviceRecordService.listByEquipId(equipId));
        } finally {
            if (StringUtils.isNotBlank(oldTenant)) {
                TenantContext.setTenant(oldTenant);
            } else {
                TenantContext.clear();
            }
        }
    }

    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】我的申报/评价/我的设备-----------
    @Operation(summary = "H5-我的故障申报列表")
    @GetMapping("/fault/myList")
    public Result<List<AssetFaultCardVO>> myFaultList() {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user == null || StringUtils.isBlank(user.getUsername())) {
            return Result.error("请先登录");
        }
        List<AssetFault> list = faultService.listByReporterUsername(user.getUsername());
        List<String> equipIds = list.stream().map(AssetFault::getEquipId).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, AssetEquipment> equipMap = equipIds.isEmpty()
                ? Map.of()
                : equipmentService.listByIds(equipIds).stream().collect(Collectors.toMap(AssetEquipment::getId, e -> e, (a, b) -> a));
        List<AssetFaultCardVO> cards = new ArrayList<>();
        for (AssetFault f : list) {
            AssetFaultCardVO vo = new AssetFaultCardVO();
            BeanUtils.copyProperties(f, vo);
            AssetEquipment eq = equipMap.get(f.getEquipId());
            if (eq != null) {
                if (StringUtils.isBlank(vo.getEquipLocation())) {
                    vo.setEquipLocation(eq.getLocation());
                }
                vo.setEquipImage(firstImage(eq.getImages()));
            }
            cards.add(vo);
        }
        return Result.OK(cards);
    }

    @Operation(summary = "H5-故障工单评价(申报人)")
    @PostMapping("/fault/rate")
    public Result<String> rateFault(@RequestBody AssetFault body) {
        if (StringUtils.isBlank(body.getId())) {
            return Result.error("工单ID不能为空");
        }
        if (body.getRating() == null || body.getRating() < 1 || body.getRating() > 5) {
            return Result.error("请选择1-5星评价");
        }
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user == null) {
            return Result.error("请先登录");
        }
        AssetFault db = faultService.getById(body.getId());
        if (db == null) {
            return Result.error("工单不存在");
        }
        if (!"已完成".equals(db.getStatus())) {
            return Result.error("仅已完成工单可评价");
        }
        if (StringUtils.isBlank(db.getReporterUsername()) || !db.getReporterUsername().equals(user.getUsername())) {
            return Result.error("仅申报人可评价");
        }
        if (db.getRating() != null) {
            return Result.error("该工单已评价");
        }
        db.setRating(body.getRating());
        db.setRatingRemark(body.getRatingRemark());
        db.setRatingTime(new Date());
        faultService.updateById(db);
        return Result.OK("评价成功");
    }

    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】H5我的服务=权限内设备+当前设备-----------
    @Operation(summary = "H5-权限内现场服务记录(含当前设备)")
    @PermissionData(pageComponent = "asset/equipment/index")
    @GetMapping("/service/myList")
    public Result<List<AssetServiceRecord>> myServiceList(@RequestParam(name = "equipId", required = false) String equipId,
                                                          HttpServletRequest req) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user == null || StringUtils.isBlank(user.getUsername())) {
            return Result.error("请先登录");
        }
        // 勿把 equipId 传给设备 QueryGenerator，避免干扰权限查询
        List<String> visibleEquipIds = new ArrayList<>(resolveVisibleEquipIds(user, req));
        boolean canSeeCurrent = false;
        if (StringUtils.isNotBlank(equipId)) {
            AssetEquipment curEquip = equipmentService.getById(equipId);
            // H5 扫码页：已登录且设备存在即可看「当前设备」服务（与公开 service/list 一致）
            // 其它设备仍严格走账户数据权限
            canSeeCurrent = curEquip != null;
            if (canSeeCurrent && !visibleEquipIds.contains(equipId)) {
                visibleEquipIds.add(equipId);
            }
        }
        if (visibleEquipIds.isEmpty()) {
            return Result.OK(List.of());
        }
        List<AssetServiceRecord> list = serviceRecordService.listByEquipIds(visibleEquipIds);
        if (canSeeCurrent) {
            List<AssetServiceRecord> currentOnly = serviceRecordService.listByEquipId(equipId);
            Map<String, AssetServiceRecord> map = new java.util.LinkedHashMap<>();
            for (AssetServiceRecord s : currentOnly) {
                map.put(s.getId(), s);
            }
            for (AssetServiceRecord s : list) {
                map.putIfAbsent(s.getId(), s);
            }
            return Result.OK(new ArrayList<>(map.values()));
        }
        return Result.OK(list);
    }

    /**
     * 与「我的设备」同一套可见设备范围（请求参数需已去掉 equipId）
     */
    private List<String> resolveVisibleEquipIds(LoginUser user, HttpServletRequest req) {
        if (!"admin".equalsIgnoreCase(user.getUsername()) && contactService.existsByUsername(user.getUsername())) {
            AssetCustomerContact contact = contactService.getByUsername(user.getUsername());
            if (contact == null || StringUtils.isBlank(contact.getCustomerId())) {
                return new ArrayList<>();
            }
            return equipmentService.lambdaQuery()
                    .eq(AssetEquipment::getCustomerId, contact.getCustomerId())
                    .ne(AssetEquipment::getStatus, "停用")
                    .list()
                    .stream()
                    .map(AssetEquipment::getId)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toCollection(ArrayList::new));
        }
        AssetEquipment query = new AssetEquipment();
        // 复制参数并移除 equipId，避免被当成设备查询条件
        Map<String, String[]> paramMap = new java.util.HashMap<>(req.getParameterMap());
        paramMap.remove("equipId");
        QueryWrapper<AssetEquipment> qw = QueryGenerator.initQueryWrapper(query, paramMap);
        qw.ne("status", "停用");
        qw.select("id");
        qw.last("LIMIT 500");
        return equipmentService.list(qw).stream()
                .map(AssetEquipment::getId)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toCollection(ArrayList::new));
    }
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码】H5我的服务=权限内设备+当前设备-----------

    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】我的设备=当前账号可见设备-----------
    @Operation(summary = "H5-当前账号可见设备列表")
    @PermissionData(pageComponent = "asset/equipment/index")
    @GetMapping("/equip/myList")
    public Result<List<AssetEquipment>> myEquipList(HttpServletRequest req) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user == null || StringUtils.isBlank(user.getUsername())) {
            return Result.error("请先登录");
        }
        // 客户联系人：仅看所属客户下设备
        if (!"admin".equalsIgnoreCase(user.getUsername()) && contactService.existsByUsername(user.getUsername())) {
            AssetCustomerContact contact = contactService.getByUsername(user.getUsername());
            if (contact == null || StringUtils.isBlank(contact.getCustomerId())) {
                return Result.OK(List.of());
            }
            return Result.OK(equipmentService.lambdaQuery()
                    .eq(AssetEquipment::getCustomerId, contact.getCustomerId())
                    .ne(AssetEquipment::getStatus, "停用")
                    .orderByDesc(AssetEquipment::getUpdateTime)
                    .list());
        }
        // 工作人员：按角色数据权限（与 PC 设备台账同一套规则）返回可见设备
        AssetEquipment query = new AssetEquipment();
        QueryWrapper<AssetEquipment> qw = QueryGenerator.initQueryWrapper(query, req.getParameterMap());
        qw.ne("status", "停用");
        qw.orderByDesc("update_time");
        qw.last("LIMIT 200");
        return Result.OK(equipmentService.list(qw));
    }
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码】我的设备=当前账号可见设备-----------

    private String firstImage(String images) {
        if (StringUtils.isBlank(images)) {
            return null;
        }
        String[] parts = images.split(",");
        for (String p : parts) {
            if (StringUtils.isNotBlank(p)) {
                return p.trim();
            }
        }
        return null;
    }
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】我的申报/评价/我的设备-----------

    private void bindTenantForEquip(String equipId, String tenantId) {
        if (StringUtils.isNotBlank(tenantId)) {
            TenantContext.setTenant(tenantId);
            return;
        }
        AssetEquipment equipment = ((AssetEquipmentMapper) equipmentService.getBaseMapper()).getByIdIgnoreTenant(equipId);
        if (equipment != null && equipment.getTenantId() != null) {
            TenantContext.setTenant(String.valueOf(equipment.getTenantId()));
        }
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】工单列表可匿名只读-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】H5扫码与申报服务接口-----------
