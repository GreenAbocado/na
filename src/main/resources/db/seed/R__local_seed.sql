-- 로컬 시드 데이터 삽입 (내용 변경 시 자동으로 재실행)

-- INSERT IGNORE 사용!
-- 새 데이터 추가에 따른 변경에서 건너뜀
-- 기존 데이터 변경 시 초기화 필요 (/scripts/reset-db.sh)

-- 관리자 역할별 3명. 3명 전부 비밀번호 : password1@
INSERT IGNORE INTO admins (id, name, phone_number, email, password, role,
                           status, version, created_at, updated_at)
VALUES (1, 'super', '010-0000-0000', 'super@test.com',
        '$2a$10$NCTTuMGI2lCT.Phd.Mt6A.DNcNCeedpVOSoJFynts6fh.kjN04.XS',
        'SUPER', 'ACTIVE', 0, NOW(), NOW()),
       (2, 'operator', '010-1111-1111', 'operator@test.com',
        '$2a$10$NCTTuMGI2lCT.Phd.Mt6A.DNcNCeedpVOSoJFynts6fh.kjN04.XS',
        'OPERATOR', 'ACTIVE', 0, NOW(), NOW()),
       (3, 'cs', '010-2222-2222', 'cs@test.com',
        '$2a$10$NCTTuMGI2lCT.Phd.Mt6A.DNcNCeedpVOSoJFynts6fh.kjN04.XS',
        'CS', 'ACTIVE', 0, NOW(), NOW())