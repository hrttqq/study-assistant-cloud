CREATE TABLE `ai_task`
(
    `id`                BIGINT       NOT NULL COMMENT '任务ID',
    `study_user_id`     VARCHAR(32)  NOT NULL COMMENT '用户ID',
    `user_exam_id`      BIGINT       NOT NULL COMMENT '用户考试项目ID',
    `file_id`           BIGINT                DEFAULT NULL COMMENT '文件ID',

    `task_type`         VARCHAR(32)  NOT NULL COMMENT '任务类型',
    `task_name`         VARCHAR(128) NOT NULL COMMENT '任务名称',

    `status`            VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/RUNNING/SUCCESS/FAILED/CANCELLED',

    `current_stage`     VARCHAR(32)           DEFAULT NULL COMMENT '当前执行阶段',
    `progress`          INT          NOT NULL DEFAULT 0 COMMENT '任务进度0-100',

    `priority`          INT          NOT NULL DEFAULT 0 COMMENT '任务优先级',

    `request_params`    JSON                  DEFAULT NULL COMMENT '任务请求参数快照',
    `result_data`       JSON                  DEFAULT NULL COMMENT '任务结果摘要',

    `idempotency_key`   VARCHAR(128) NOT NULL COMMENT '任务幂等键',

    `retry_count`       INT          NOT NULL DEFAULT 0 COMMENT '已重试次数',
    `max_retries`       INT          NOT NULL DEFAULT 3 COMMENT '最大重试次数',
    `next_retry_time`   DATETIME              DEFAULT NULL COMMENT '下次重试时间',

    `worker_id`         VARCHAR(128)          DEFAULT NULL COMMENT '执行节点标识',
    `execution_version` BIGINT       NOT NULL DEFAULT 0 COMMENT '任务执行版本',
    `heartbeat_time`    DATETIME              DEFAULT NULL COMMENT '任务心跳时间',

    `error_code`        VARCHAR(64)           DEFAULT NULL COMMENT '错误编码',
    `error_message`     VARCHAR(1000)         DEFAULT NULL COMMENT '错误描述',

    `started_at`        DATETIME              DEFAULT NULL COMMENT '开始时间',
    `finished_at`       DATETIME              DEFAULT NULL COMMENT '结束时间',

    `deleted`           TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),

    UNIQUE KEY `uk_user_idempotency`
        (`study_user_id`, `idempotency_key`),

    KEY                 `idx_user_exam` (`study_user_id`, `user_exam_id`, `deleted`),

    KEY                 `idx_task_schedule` (`status`, `deleted`, `next_retry_time`, `priority`, `create_time`),

    KEY                 `idx_task_heartbeat` (`status`, `heartbeat_time`)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='AI异步任务表';


CREATE TABLE `ai_document`
(
    `id`               BIGINT       NOT NULL COMMENT '文档ID',
    `study_user_id`    VARCHAR(32)  NOT NULL COMMENT '用户ID',
    `user_exam_id`     BIGINT       NOT NULL COMMENT '用户考试项目ID',
    `file_id`          BIGINT       NOT NULL COMMENT '文件ID',

    `document_name`    VARCHAR(255) NOT NULL COMMENT '文档名称',
    `document_type`    VARCHAR(32)  NOT NULL COMMENT 'PDF/DOCX',
    `document_version` INT          NOT NULL DEFAULT 1 COMMENT '文档版本',

    `file_hash`        CHAR(64)              DEFAULT NULL COMMENT '文件SHA256',

    `parser_type`      VARCHAR(32)           DEFAULT NULL COMMENT '解析器类型',
    `parser_version`   VARCHAR(32)           DEFAULT NULL COMMENT '解析器版本',

    `page_count`       INT                   DEFAULT NULL COMMENT '页数',
    `character_count`  INT          NOT NULL DEFAULT 0 COMMENT '字符数量',
    `chunk_count`      INT          NOT NULL DEFAULT 0 COMMENT '分块数量',

    `content_text`     LONGTEXT COMMENT '文档完整正文',
    `summary`          TEXT COMMENT '文档摘要',

    `parse_status`     VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PARSING/SUCCESS/FAILED',

    `analysis_status`  VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/RUNNING/SUCCESS/FAILED',

    `is_latest`        TINYINT      NOT NULL DEFAULT 1 COMMENT '是否最新版本',

    `error_message`    VARCHAR(1000)         DEFAULT NULL COMMENT '失败原因',
    `parsed_at`        DATETIME              DEFAULT NULL COMMENT '解析完成时间',

    `deleted`          TINYINT      NOT NULL DEFAULT 0,
    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),

    UNIQUE KEY `uk_document_version`
        (`study_user_id`, `user_exam_id`, `file_id`, `document_version`),

    KEY                `idx_exam_document` (`study_user_id`, `user_exam_id`, `is_latest`, `deleted`),

    KEY                `idx_document_file` (`file_id`),

    KEY                `idx_document_hash` (`study_user_id`, `file_hash`)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='AI文档解析记录';


CREATE TABLE `ai_document_chunk`
(
    `id`              BIGINT      NOT NULL COMMENT '分块ID',
    `document_id`     BIGINT      NOT NULL COMMENT '文档ID',

    `chunk_index`     INT         NOT NULL COMMENT '分块顺序',
    `section_title`   VARCHAR(255)         DEFAULT NULL COMMENT '章节标题',
    `chapter_path`    VARCHAR(1000)        DEFAULT NULL COMMENT '章节路径',

    `content`         MEDIUMTEXT  NOT NULL COMMENT '分块内容',
    `content_hash`    CHAR(64)    NOT NULL COMMENT '分块SHA256',

    `start_page`      INT                  DEFAULT NULL COMMENT '起始页码',
    `end_page`        INT                  DEFAULT NULL COMMENT '结束页码',

    `start_offset`    INT                  DEFAULT NULL COMMENT '正文起始偏移量',
    `end_offset`      INT                  DEFAULT NULL COMMENT '正文结束偏移量',

    `character_count` INT         NOT NULL DEFAULT 0 COMMENT '字符数量',
    `token_estimate`  INT         NOT NULL DEFAULT 0 COMMENT '预估Token数量',

    `analysis_status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/RUNNING/SUCCESS/FAILED',

    `deleted`         TINYINT     NOT NULL DEFAULT 0,
    `create_time`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),

    UNIQUE KEY `uk_document_chunk`
        (`document_id`, `chunk_index`),

    KEY               `idx_chunk_status` (`document_id`, `analysis_status`, `deleted`)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='AI文档文本分块';

CREATE TABLE `ai_knowledge_point`
(
    `id`                BIGINT       NOT NULL COMMENT '知识点ID',
    `study_user_id`     VARCHAR(32)  NOT NULL COMMENT '用户ID',
    `user_exam_id`      BIGINT       NOT NULL COMMENT '用户考试项目ID',

    `parent_id`         BIGINT                DEFAULT NULL COMMENT '父级知识点ID',

    `title`             VARCHAR(255) NOT NULL COMMENT '知识点标题',
    `content`           TEXT         NOT NULL COMMENT '知识点解释',
    `summary`           TEXT COMMENT '知识点摘要',
    `chapter_path`      VARCHAR(1000)         DEFAULT NULL COMMENT '章节路径',

    `knowledge_type`    VARCHAR(32)           DEFAULT NULL COMMENT '知识点类型',
    `knowledge_hash`    CHAR(64)     NOT NULL COMMENT '知识点标准化摘要',

    `importance`        TINYINT               DEFAULT NULL COMMENT '重要程度1-5',
    `difficulty`        TINYINT               DEFAULT NULL COMMENT '难度1-5',
    `estimated_minutes` INT                   DEFAULT NULL COMMENT '建议学习分钟数',

    `keywords`          JSON                  DEFAULT NULL COMMENT '关键词',
    `tags`              JSON                  DEFAULT NULL COMMENT '标签',

    `model_code`        VARCHAR(128)          DEFAULT NULL COMMENT '生成模型',
    `prompt_version`    VARCHAR(32)           DEFAULT NULL COMMENT '提示词版本',

    `status`            VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/INACTIVE/PENDING_REVIEW',

    `sort_order`        INT          NOT NULL DEFAULT 0 COMMENT '排序',

    `deleted`           TINYINT      NOT NULL DEFAULT 0,
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),

    UNIQUE KEY `uk_exam_knowledge`
        (`study_user_id`, `user_exam_id`, `knowledge_hash`),

    KEY                 `idx_exam_knowledge` (`study_user_id`, `user_exam_id`, `status`, `deleted`),

    KEY                 `idx_parent_knowledge` (`parent_id`)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='AI考试知识点';


CREATE TABLE `ai_knowledge_source`
(
    `id`                 BIGINT   NOT NULL COMMENT '来源ID',
    `knowledge_point_id` BIGINT   NOT NULL COMMENT '知识点ID',
    `document_id`        BIGINT   NOT NULL COMMENT '文档ID',
    `chunk_id`           BIGINT   NOT NULL COMMENT '分块ID',

    `source_excerpt`     TEXT COMMENT '原文摘录',
    `start_page`         INT               DEFAULT NULL COMMENT '起始页码',
    `end_page`           INT               DEFAULT NULL COMMENT '结束页码',

    `deleted`            TINYINT  NOT NULL DEFAULT 0,
    `create_time`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),

    UNIQUE KEY `uk_knowledge_chunk`
        (`knowledge_point_id`, `chunk_id`),

    KEY                  `idx_source_document` (`document_id`, `deleted`),

    KEY                  `idx_source_chunk` (`chunk_id`, `deleted`)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='AI知识点资料来源';

CREATE TABLE `ai_plan_draft`
(
    `id`                BIGINT       NOT NULL COMMENT '草稿ID',
    `task_id`           BIGINT       NOT NULL COMMENT '生成任务ID',

    `study_user_id`     VARCHAR(32)  NOT NULL COMMENT '用户ID',
    `user_exam_id`      BIGINT       NOT NULL COMMENT '用户考试项目ID',

    `draft_name`        VARCHAR(255) NOT NULL COMMENT '计划名称',

    `input_snapshot`    JSON         NOT NULL COMMENT '生成输入快照',
    `draft_content`     JSON         NOT NULL COMMENT '学习计划内容',

    `start_date`        DATE         NOT NULL COMMENT '计划开始日期',
    `end_date`          DATE         NOT NULL COMMENT '计划结束日期',
    `daily_minutes`     INT          NOT NULL COMMENT '每日学习分钟数',

    `total_days`        INT          NOT NULL DEFAULT 0 COMMENT '计划天数',
    `total_minutes`     INT          NOT NULL DEFAULT 0 COMMENT '总学习时长',

    `model_code`        VARCHAR(128)          DEFAULT NULL COMMENT '生成模型',
    `prompt_version`    VARCHAR(32)           DEFAULT NULL COMMENT '提示词版本',
    `schema_version`    VARCHAR(32)  NOT NULL DEFAULT '1.0' COMMENT '草稿JSON结构版本',

    `status`            VARCHAR(20)  NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/CONFIRMING/CONFIRMED/EXPIRED',

    `confirmed_plan_id` BIGINT                DEFAULT NULL COMMENT '正式学习计划ID',
    `confirmed_at`      DATETIME              DEFAULT NULL COMMENT '确认时间',

    `deleted`           TINYINT      NOT NULL DEFAULT 0,
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),

    UNIQUE KEY `uk_draft_task`
        (`task_id`),

    KEY                 `idx_user_exam_draft` (`study_user_id`, `user_exam_id`, `status`, `deleted`)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='AI学习计划草稿';


CREATE TABLE `ai_model_call_log`
(
    `id`                  BIGINT NOT NULL COMMENT '调用记录ID',
    `task_id`             BIGINT NOT NULL COMMENT '任务ID',
    `study_user_id`       VARCHAR(32) NOT NULL COMMENT '用户ID',
    `user_exam_id`        BIGINT NOT NULL COMMENT '考试项目ID',

    `request_id`          VARCHAR(128) NOT NULL COMMENT '本地请求ID',
    `provider_request_id` VARCHAR(128) DEFAULT NULL COMMENT '供应商请求ID',

    `provider_code`       VARCHAR(64) NOT NULL COMMENT '模型供应商',
    `model_code`          VARCHAR(128) NOT NULL COMMENT '模型名称',
    `call_type`           VARCHAR(32) NOT NULL COMMENT '调用类型',
    `prompt_version`      VARCHAR(32) DEFAULT NULL COMMENT '提示词版本',

    `input_tokens`        BIGINT DEFAULT NULL,
    `output_tokens`       BIGINT DEFAULT NULL,
    `total_tokens`        BIGINT DEFAULT NULL,

    `estimated_cost`      DECIMAL(18,8) DEFAULT NULL,
    `currency`            VARCHAR(8) DEFAULT NULL,
    `duration_ms`         BIGINT DEFAULT NULL,

    `status`              VARCHAR(20) NOT NULL,
    `error_code`          VARCHAR(64) DEFAULT NULL,
    `error_message`       VARCHAR(1000) DEFAULT NULL,

    `create_time`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),

    UNIQUE KEY `uk_model_request` (`request_id`),

    KEY `idx_task_call` (`task_id`),

    KEY `idx_user_call_time`
        (`study_user_id`, `create_time`),

    KEY `idx_model_call_time`
        (`provider_code`, `model_code`, `create_time`)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='AI模型调用日志';