-- =========================================================
-- CSV 정산 데이터 검증 플랫폼 - Oracle 11g 스키마
-- SQL Developer에서 "스크립트 실행(F5)"으로 실행하세요.
-- 기존 객체가 있으면 지우고 다시 만듭니다. (데이터도 모두 삭제됨)
-- =========================================================

-- 1. 기존 객체 삭제 (없으면 오류를 무시)
BEGIN
  FOR o IN (
    SELECT 'DROP TRIGGER '  || object_name AS stmt FROM user_objects WHERE object_type = 'TRIGGER'  AND object_name IN ('TRG_SALES_ID')
    UNION ALL
    SELECT 'DROP TABLE '    || object_name || ' CASCADE CONSTRAINTS' FROM user_objects WHERE object_type = 'TABLE' AND object_name IN ('SETTLEMENTRECOVERY','SETTLEMENT','SALES','SHOP','APP_USER')
    UNION ALL
    SELECT 'DROP SEQUENCE ' || object_name FROM user_objects WHERE object_type = 'SEQUENCE' AND object_name IN ('SALES_SEQ','SETTLEMENT_SEQ','SETTLEMENT_RECOVERY_SEQ')
  ) LOOP
    EXECUTE IMMEDIATE o.stmt;
  END LOOP;
END;
/

-- 2. 시퀀스
CREATE SEQUENCE sales_seq               START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE settlement_seq          START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE settlement_recovery_seq START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- 3. 테이블
-- 사업장: CSV의 shop_id(SHOP-0001)를 기본키로 사용
CREATE TABLE shop (
  shopid    VARCHAR2(9)   NOT NULL,
  shopname  VARCHAR2(100) NOT NULL,
  regdate   DATE          NOT NULL,
  CONSTRAINT shop_pk PRIMARY KEY (shopid)
);

-- 판매: salesid(SALE-0001)는 트리거가 발급, source_txid는 CSV 원본 거래 ID(TX-0001)
CREATE TABLE sales (
  salesid      VARCHAR2(22) NOT NULL,
  solddate     DATE         NOT NULL,
  shopid       VARCHAR2(9)  NOT NULL,
  amount       NUMBER(*,0)  NOT NULL,
  source_txid  VARCHAR2(20)
);

-- 재업로드 중복 방지: 원본 거래 ID 유니크
CREATE UNIQUE INDEX sales_source_txid_uk ON sales (source_txid);

-- 정산: settleid는 settlement_seq로 발급
CREATE TABLE settlement (
  settleid    NUMBER      NOT NULL,
  shopid      VARCHAR2(9)  NOT NULL,
  salesid     VARCHAR2(22) NOT NULL,
  settledate  DATE        NOT NULL,
  amount      NUMBER      NOT NULL
);

-- 추가 정산: adjid는 settlement_recovery_seq로 발급
CREATE TABLE settlementrecovery (
  adjid       NUMBER       NOT NULL,
  shopid      VARCHAR2(10) NOT NULL,
  salesid     VARCHAR2(22) NOT NULL,
  adjamount   NUMBER       NOT NULL,
  settledate  DATE
);

-- 로그인 사용자: 비밀번호는 BCrypt 해시만 저장, 역할은 UPLOADER / APPROVER / ADMIN
-- ※ 관리자 계정 INSERT 는 이 파일에 넣지 않음 (해시가 공개 저장소에 올라가지 않도록 별도로 1회 실행)
CREATE TABLE app_user (
  user_id        VARCHAR2(30)  CONSTRAINT app_user_pk PRIMARY KEY,
  password_hash  VARCHAR2(100) NOT NULL,
  user_name      VARCHAR2(50)  NOT NULL,
  role           VARCHAR2(20)  NOT NULL
                 CONSTRAINT app_user_role_ck CHECK (role IN ('UPLOADER', 'APPROVER', 'ADMIN')),
  enabled        CHAR(1)       DEFAULT 'Y' NOT NULL
                 CONSTRAINT app_user_enabled_ck CHECK (enabled IN ('Y', 'N')),
  created_at     DATE          DEFAULT SYSDATE NOT NULL
);

-- 4. 판매 ID 발급 트리거 (SALE-0001 형식, sales_seq 사용)
CREATE OR REPLACE TRIGGER trg_sales_id
BEFORE INSERT ON sales FOR EACH ROW
WHEN (NEW.salesid IS NULL)
DECLARE
  n NUMBER := sales_seq.NEXTVAL;
BEGIN
  :NEW.salesid := 'SALE-' || LPAD(n, GREATEST(4, LENGTH(n)), '0');
END;
/
