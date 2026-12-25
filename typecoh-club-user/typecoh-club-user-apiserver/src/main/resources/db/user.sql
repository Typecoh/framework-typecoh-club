-- 用户表（MySQL 8.0）：13 个固定审计字段 + 业务字段
CREATE TABLE IF NOT EXISTS club_user
(
    id                     bigint       NOT NULL COMMENT '主键ID',
    create_user_no         varchar(64)  NULL COMMENT '创建人账号',
    create_user_nickname   varchar(64)  NULL COMMENT '创建人昵称',
    create_employee_number varchar(64)  NULL COMMENT '创建人工号',
    create_employee_name   varchar(64)  NULL COMMENT '创建人姓名',
    create_time            datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    modify_user_no         varchar(64)  NULL COMMENT '修改人账号',
    modify_user_nickname   varchar(64)  NULL COMMENT '修改人昵称',
    modify_employee_number varchar(64)  NULL COMMENT '修改人工号',
    modify_employee_name   varchar(64)  NULL COMMENT '修改人姓名',
    modify_time            datetime     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    `version`              bigint       NOT NULL DEFAULT 1 COMMENT '版本号，乐观锁',
    deleted                tinyint(1)   NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    user_no                varchar(64)  NOT NULL COMMENT '用户编号',
    phone                  varchar(32)  NOT NULL COMMENT '手机号',
    email                  varchar(128) NULL COMMENT '邮箱',
    password               varchar(128) NULL COMMENT '密码',
    nickname               varchar(64)  NULL COMMENT '昵称',
    avatar_fid             varchar(512) NULL COMMENT '头像文件ID',
    bio                    varchar(512) NULL COMMENT '简介',
    status                 tinyint      NOT NULL DEFAULT 1 COMMENT '状态: 1-正常 2-退出 3-注销',
    last_login_time        datetime     NULL COMMENT '上次登录时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_club_user_user_no (user_no),
    UNIQUE KEY uk_club_user_phone (phone)
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';
