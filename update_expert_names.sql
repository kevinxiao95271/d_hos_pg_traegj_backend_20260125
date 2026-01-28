-- 更新专家姓名为更真实的名字
-- 执行日期: 2026-01-27
-- 说明: 将测试数据中的"专家1"、"专家2"等改为真实姓名

USE d_hos_pinguan_traegj_20260125;

-- 更新专家姓名
UPDATE `sys_user` SET `name` = '李明' WHERE `phone` = '13900139001';  -- 原专家1
UPDATE `sys_user` SET `name` = '王芳' WHERE `phone` = '13900139002';  -- 原专家2
UPDATE `sys_user` SET `name` = '张伟' WHERE `phone` = '13900139003';  -- 原专家3
UPDATE `sys_user` SET `name` = '陈静' WHERE `phone` = '13900139004';  -- 原专家4
UPDATE `sys_user` SET `name` = '刘强' WHERE `phone` = '13900139005';  -- 原专家5

-- 验证更新结果
SELECT
    phone AS '手机号',
    name AS '姓名',
    title AS '职称',
    organization AS '单位',
    role AS '角色'
FROM sys_user
WHERE role = 'expert'
ORDER BY phone;

SELECT '✅ 专家姓名已更新为真实姓名' AS '结果';
