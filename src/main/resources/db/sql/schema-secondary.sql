
CREATE TABLE admin_audit_log (
                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 actor_id VARCHAR(50) NOT NULL COMMENT '행위자 ID (Member.login_id 의 논리적 복사본)',
                                 action_type VARCHAR(50) NOT NULL COMMENT '행위 종류 (예: LOGIN, DATA_EXPORT)',
                                 target_resource VARCHAR(100) COMMENT '접근/수정 대상 자원',
                                 ip_address VARCHAR(45) COMMENT '접근 IP 주소',
                                 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                                 INDEX idx_actor_id (actor_id),
                                 INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='관리자 시스템 행위 감사 로그';