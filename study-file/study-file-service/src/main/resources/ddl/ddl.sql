CREATE TABLE `study_file`
(
    `id`               BIGINT       NOT NULL COMMENT '文件ID，雪花ID',
    `study_user_id`    VARCHAR(32)  NOT NULL COMMENT '所属用户ID',

    `original_name`    VARCHAR(255) NOT NULL COMMENT '原始文件名称',
    `file_key`         VARCHAR(512) NOT NULL COMMENT '七牛云对象Key',
    `bucket_name`      VARCHAR(128) NOT NULL COMMENT '存储空间名称',

    `storage_provider` VARCHAR(32)  NOT NULL DEFAULT 'QINIU_KODO' COMMENT '存储提供商',

    `extension`        VARCHAR(32)           DEFAULT NULL COMMENT '文件扩展名',
    `content_type`     VARCHAR(128)          DEFAULT NULL COMMENT '文件MIME类型',
    `file_size`        BIGINT       NOT NULL COMMENT '文件大小，字节',
    `sha256`           CHAR(64)              DEFAULT NULL COMMENT '文件SHA256',

    `status`           TINYINT      NOT NULL DEFAULT 1 COMMENT '1正常 2处理中 3失败',

    `deleted`          TINYINT      NOT NULL DEFAULT 0 COMMENT '0正常 1删除',

    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),

    UNIQUE KEY `uk_file_key`
        (`storage_provider`, `bucket_name`, `file_key`),

    KEY                `idx_file_user` (`study_user_id`, `status`, `deleted`)

) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci
COMMENT='用户文件信息';


CREATE TABLE `study_file_relation`
(
    `id`            BIGINT      NOT NULL COMMENT '关联ID',
    `file_id`       BIGINT      NOT NULL COMMENT '文件ID',
    `study_user_id` VARCHAR(32) NOT NULL COMMENT '用户ID',

    `business_type` VARCHAR(32) NOT NULL COMMENT '业务类型 USER_EXAM等',

    `business_id`   BIGINT      NOT NULL COMMENT '业务ID',

    `deleted`       TINYINT     NOT NULL DEFAULT 0 COMMENT '0正常 1删除',

    `create_time`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),

    KEY             `idx_file_business` (`file_id`, `business_type`, `business_id`),

    KEY             `idx_business_user` (`study_user_id`, `business_type`, `business_id`, `deleted`)

) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci
COMMENT='文件业务关联';