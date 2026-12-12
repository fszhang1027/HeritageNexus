-- MySQL 8，基于原始 heritage_nexus.sql 的一次性升级。已有库不要重新导入原始建表脚本。
-- 升级前停写并备份。禁止忽略错误继续执行，DDL 逐表提交。
-- 唯一索引只约束收藏。已存在的多条评价全部保留，由服务层在活动锁内限制新增。
SET @hn_previous_mode = @@SESSION.sql_mode;
SET SESSION sql_mode = 'STRICT_ALL_TABLES,NO_ZERO_DATE,NO_ZERO_IN_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

ALTER TABLE `collect`
    MODIFY COLUMN `time` DATETIME NULL DEFAULT NULL COMMENT '时间',
    ADD UNIQUE INDEX uq_collect_user_activity (`user_id`, `activity_id`);

ALTER TABLE `evaluate`
    MODIFY COLUMN `time` DATETIME NULL DEFAULT NULL COMMENT '时间',
    ADD INDEX ix_evaluate_activity_id (`activity_id`, `id`),
    ADD INDEX ix_evaluate_user_activity (`user_id`, `activity_id`);

ALTER TABLE `enroll`
    MODIFY COLUMN `time` DATETIME NULL DEFAULT NULL COMMENT '报名时间',
    ADD INDEX ix_enroll_activity_status (`activity_id`, `status`),
    ADD INDEX ix_enroll_user_activity_status (`user_id`, `activity_id`, `status`),
    ADD INDEX ix_enroll_status_time (`status`, `time`);

ALTER TABLE `activity`
    MODIFY COLUMN `start_time` DATETIME NULL DEFAULT NULL COMMENT '开始时间',
    MODIFY COLUMN `end_time` DATETIME NULL DEFAULT NULL COMMENT '结束时间',
    ADD INDEX ix_activity_popular (`num`, `id`),
    ADD INDEX ix_activity_status_start (`status`, `start_time`),
    ADD INDEX ix_activity_status_end (`status`, `end_time`);

ALTER TABLE `heritage`
    MODIFY COLUMN `time` DATETIME NULL DEFAULT NULL COMMENT '录入时间',
    ADD INDEX ix_heritage_classify_id (`classify_id`, `id`),
    ADD INDEX ix_heritage_popular (`views`, `id`);

ALTER TABLE `feedback`
    MODIFY COLUMN `time` DATETIME NULL DEFAULT NULL COMMENT '时间',
    ADD INDEX ix_feedback_user_id (`user_id`, `id`);

ALTER TABLE `promote`
    MODIFY COLUMN `time` DATETIME NULL DEFAULT NULL COMMENT '时间',
    ADD INDEX ix_promote_popular (`views`, `id`);

ALTER TABLE `news`
    MODIFY COLUMN `time` DATETIME NULL DEFAULT NULL COMMENT '发布时间';

ALTER TABLE `notice`
    MODIFY COLUMN `time` DATETIME NULL DEFAULT NULL COMMENT '发布时间';

SET SESSION sql_mode = @hn_previous_mode;
