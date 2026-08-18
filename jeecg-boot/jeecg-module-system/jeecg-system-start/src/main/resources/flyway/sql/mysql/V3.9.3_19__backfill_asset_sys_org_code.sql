-- author:hejg date:2026-08-12 回填资产/巡检表历史数据的部门编码，避免部门数据范围查不到旧数据

UPDATE `asset_equip_type` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `asset_fault` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `asset_equipment` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `asset_customer` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `asset_project` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `insp_equip_type` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `insp_equipment` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `insp_record` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `insp_repair` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `insp_pdb_equip` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `insp_pdb_record` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';

UPDATE `insp_pdb_repair` t
INNER JOIN `sys_user` u ON u.username = t.create_by
SET t.sys_org_code = u.org_code
WHERE (t.sys_org_code IS NULL OR t.sys_org_code = '')
  AND u.org_code IS NOT NULL
  AND u.org_code <> '';
