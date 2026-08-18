package org.jeecg.common.aspect.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
  *  数据权限注解
 * @Author taoyan
 * @Date 2019年4月11日
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE,ElementType.METHOD})
@Documented
public @interface PermissionData {
	/**
	 * 暂时没用
	 * @return
	 */
	String value() default "";
	
	
	/**
	 * 配置菜单的组件路径,用于数据权限
	 */
	String pageComponent() default "";

	//update-begin---author:hejg ---date:2026-08-12 for：【数据权限】适配不同表的部门/用户字段-----------
	/**
	 * 部门编码字段（库字段名）。空字符串表示本接口不做部门范围过滤。
	 * 业务表默认 sys_org_code；用户表为 org_code。
	 */
	String deptColumn() default "sys_org_code";

	/**
	 * 本人数据字段（库字段名），仅本人数据权限时使用
	 */
	String userColumn() default "create_by";
	//update-end---author:hejg ---date:2026-08-12 for：【数据权限】适配不同表的部门/用户字段-----------
}