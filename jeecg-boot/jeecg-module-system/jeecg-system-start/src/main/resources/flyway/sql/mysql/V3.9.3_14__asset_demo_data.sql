-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】初始化样例数据(租户1000)-----------
SET NAMES utf8mb4;

-- 客户
INSERT INTO `asset_customer`
(`id`,`customer_code`,`customer_name`,`contact_phone`,`address`,`remark`,`status`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010001','C-HZ-001','杭州智造装备有限公司','0571-88880001','浙江省杭州市余杭区文一西路999号','重点客户','启用','admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_customer` WHERE `id`='2200000000000010001');

INSERT INTO `asset_customer`
(`id`,`customer_code`,`customer_name`,`contact_phone`,`address`,`remark`,`status`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010002','C-NB-002','宁波港务机电工程公司','0574-66660002','浙江省宁波市北仑区港城大道88号','港口项目客户','启用','admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_customer` WHERE `id`='2200000000000010002');

INSERT INTO `asset_customer`
(`id`,`customer_code`,`customer_name`,`contact_phone`,`address`,`remark`,`status`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010003','C-SH-003','上海临港智能制造中心','021-55550003','上海市浦东新区临港大道168号','示范产线','启用','admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_customer` WHERE `id`='2200000000000010003');

-- 联系人
INSERT INTO `asset_customer_contact`
(`id`,`customer_id`,`contact_name`,`mobile`,`title`,`username`,`is_primary`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010101','2200000000000010001','王工','13800001111','设备主管',NULL,1,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_customer_contact` WHERE `id`='2200000000000010101');

INSERT INTO `asset_customer_contact`
(`id`,`customer_id`,`contact_name`,`mobile`,`title`,`username`,`is_primary`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010102','2200000000000010001','李娜','13900002222','采购专员',NULL,0,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_customer_contact` WHERE `id`='2200000000000010102');

INSERT INTO `asset_customer_contact`
(`id`,`customer_id`,`contact_name`,`mobile`,`title`,`username`,`is_primary`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010103','2200000000000010002','陈明','13700003333','现场负责人',NULL,1,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_customer_contact` WHERE `id`='2200000000000010103');

INSERT INTO `asset_customer_contact`
(`id`,`customer_id`,`contact_name`,`mobile`,`title`,`username`,`is_primary`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010104','2200000000000010003','赵敏','13600004444','运维工程师',NULL,1,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_customer_contact` WHERE `id`='2200000000000010104');

-- 项目
INSERT INTO `asset_project`
(`id`,`customer_id`,`project_code`,`project_name`,`site_address`,`remark`,`status`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010201','2200000000000010001','P-HZ-A1','余杭一号产线技改','杭州市余杭区文一西路999号A车间','一期电机更换','进行中','admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_project` WHERE `id`='2200000000000010201');

INSERT INTO `asset_project`
(`id`,`customer_id`,`project_code`,`project_name`,`site_address`,`remark`,`status`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010202','2200000000000010002','P-NB-B2','北仑港区输送线','宁波市北仑区港城大道88号2号泊位','输送电机供货','进行中','admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_project` WHERE `id`='2200000000000010202');

INSERT INTO `asset_project`
(`id`,`customer_id`,`project_code`,`project_name`,`site_address`,`remark`,`status`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010203','2200000000000010003','P-SH-C3','临港示范智能产线','上海市浦东新区临港大道168号3号楼','示范线配套','进行中','admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_project` WHERE `id`='2200000000000010203');

-- 产品型号
INSERT INTO `asset_equip_type`
(`id`,`type_code`,`type_name`,`remark`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010301','MOTOR-Y2','三相异步电机Y2','通用出厂电机型号',1,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_type` WHERE `id`='2200000000000010301');

INSERT INTO `asset_equip_type`
(`id`,`type_code`,`type_name`,`remark`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010302','PUMP-ISG','管道离心泵ISG','供水循环泵',2,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_type` WHERE `id`='2200000000000010302');

INSERT INTO `asset_equip_type`
(`id`,`type_code`,`type_name`,`remark`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010303','FAN-4-72','离心通风机4-72','车间通风',3,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_type` WHERE `id`='2200000000000010303');

-- 型号参数字段：电机
INSERT INTO `asset_equip_field`
(`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010401','2200000000000010301','rated_power','额定功率(kW)','text',1,1,1,1,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000010401');
INSERT INTO `asset_equip_field`
(`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010402','2200000000000010301','rated_voltage','额定电压(V)','text',1,1,1,2,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000010402');
INSERT INTO `asset_equip_field`
(`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010403','2200000000000010301','rated_speed','额定转速(r/min)','text',0,1,1,3,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000010403');
INSERT INTO `asset_equip_field`
(`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010404','2200000000000010301','manufacture_date','出厂日期','date',0,1,1,4,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000010404');

-- 型号参数字段：水泵
INSERT INTO `asset_equip_field`
(`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010411','2200000000000010302','flow_rate','流量(m3/h)','text',1,1,1,1,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000010411');
INSERT INTO `asset_equip_field`
(`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010412','2200000000000010302','head','扬程(m)','text',1,1,1,2,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000010412');
INSERT INTO `asset_equip_field`
(`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010413','2200000000000010302','power','配套功率(kW)','text',0,1,1,3,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000010413');

-- 型号参数字段：风机
INSERT INTO `asset_equip_field`
(`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010421','2200000000000010303','air_volume','风量(m3/h)','text',1,1,1,1,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000010421');
INSERT INTO `asset_equip_field`
(`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010422','2200000000000010303','total_pressure','全压(Pa)','text',1,1,1,2,'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000010422');

-- 设备台账
INSERT INTO `asset_equipment`
(`id`,`equip_code`,`equip_name`,`type_id`,`type_name`,`customer_id`,`customer_name`,`project_id`,`project_name`,
 `serial_no`,`model_spec`,`location`,`responsible`,`status`,`params_json`,`customer_can_view_drawing`,`remark`,
 `create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010501','AS-20260812-0001','一号产线主驱电机',
 '2200000000000010301','三相异步电机Y2',
 '2200000000000010001','杭州智造装备有限公司',
 '2200000000000010201','余杭一号产线技改',
 'SN-M-20260801-001','Y2-160M-4','A车间生产线1#工位','张工','正常',
 '{"rated_power":"15","rated_voltage":"380","rated_speed":"1460","manufacture_date":"2026-08-01"}',
 0,'样例设备-可扫码',
 'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equipment` WHERE `id`='2200000000000010501');

INSERT INTO `asset_equipment`
(`id`,`equip_code`,`equip_name`,`type_id`,`type_name`,`customer_id`,`customer_name`,`project_id`,`project_name`,
 `serial_no`,`model_spec`,`location`,`responsible`,`status`,`params_json`,`customer_can_view_drawing`,`remark`,
 `create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010502','AS-20260812-0002','冷却循环水泵',
 '2200000000000010302','管道离心泵ISG',
 '2200000000000010001','杭州智造装备有限公司',
 '2200000000000010201','余杭一号产线技改',
 'SN-P-20260802-002','ISG50-160','A车间冷却水站','张工','正常',
 '{"flow_rate":"25","head":"32","power":"5.5"}',
 0,'样例水泵',
 'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equipment` WHERE `id`='2200000000000010502');

INSERT INTO `asset_equipment`
(`id`,`equip_code`,`equip_name`,`type_id`,`type_name`,`customer_id`,`customer_name`,`project_id`,`project_name`,
 `serial_no`,`model_spec`,`location`,`responsible`,`status`,`params_json`,`customer_can_view_drawing`,`remark`,
 `create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010503','AS-20260812-0003','港区输送线电机',
 '2200000000000010301','三相异步电机Y2',
 '2200000000000010002','宁波港务机电工程公司',
 '2200000000000010202','北仑港区输送线',
 'SN-M-20260803-003','Y2-180L-4','2号泊位输送段','李工','正常',
 '{"rated_power":"22","rated_voltage":"380","rated_speed":"1470","manufacture_date":"2026-08-03"}',
 1,'客户可看图纸示例',
 'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equipment` WHERE `id`='2200000000000010503');

INSERT INTO `asset_equipment`
(`id`,`equip_code`,`equip_name`,`type_id`,`type_name`,`customer_id`,`customer_name`,`project_id`,`project_name`,
 `serial_no`,`model_spec`,`location`,`responsible`,`status`,`params_json`,`customer_can_view_drawing`,`remark`,
 `create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000010504','AS-20260812-0004','临港产线排风机',
 '2200000000000010303','离心通风机4-72',
 '2200000000000010003','上海临港智能制造中心',
 '2200000000000010203','临港示范智能产线',
 'SN-F-20260805-004','4-72No.8C','3号楼屋顶风机房','王工','正常',
 '{"air_volume":"18000","total_pressure":"1200"}',
 0,'样例风机',
 'admin',NOW(),0,1000
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equipment` WHERE `id`='2200000000000010504');

-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】初始化样例数据(租户1000)-----------
