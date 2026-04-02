
-- 1. 상세 권한 테이블
CREATE TABLE web_iap.authority (
                                   id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                   name VARCHAR(50) NOT NULL UNIQUE COMMENT '권한명 (예: BOARD_READ, USER_DELETE)',
                                   description VARCHAR(255) COMMENT '권한에 대한 설명',
                                   created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                                   updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='상세 권한';

-- 2. 역할 테이블
CREATE TABLE web_iap.role (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              name VARCHAR(50) NOT NULL UNIQUE COMMENT '역할명 (예: ROLE_ADMIN, ROLE_USER)',
                              description VARCHAR(255) COMMENT '역할 설명',
                              parent_id BIGINT COMMENT '상위 역할 ID',
                              created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                              updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
                              INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='사용자 역할(묶음)';

-- 3. 계정 테이블
CREATE TABLE web_iap.member (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                login_id VARCHAR(50) NOT NULL UNIQUE COMMENT '로그인 아이디',
                                password VARCHAR(255) NOT NULL COMMENT 'BCrypt 암호화된 비밀번호',
                                status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '계정 상태 (ACTIVE, LOCKED, DELETED)',
                                failed_login_attempts INT NOT NULL DEFAULT 0 COMMENT '로그인 연속 실패 횟수',
                                last_login_at DATETIME(6) COMMENT '마지막 로그인 일시',
                                created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                                updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='회원 계정';

-- 4. 역할 ↔ 상세 권한 매핑 테이블
CREATE TABLE web_iap.role_authority (
                                        role_id BIGINT NOT NULL,
                                        authority_id BIGINT NOT NULL,
                                        PRIMARY KEY (role_id, authority_id),
                                        INDEX idx_authority_id (authority_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='역할별 권한 매핑';

-- 5. 계정 ↔ 역할 매핑 테이블
CREATE TABLE web_iap.member_role (
                                     member_id BIGINT NOT NULL,
                                     role_id BIGINT NOT NULL,
                                     PRIMARY KEY (member_id, role_id),
                                     INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='회원별 역할 매핑';