package com.transaction.boot;

import com.transaction.boot.controller.CSVReadController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 0-2. 같은 CSV를 다시 올리면 저장되는 행이 0건인지 확인하는 통합 테스트.
 *
 * - 테스트 전용 계정(HYERINHONG_TEST)에서만 실행된다. (application-test.properties)
 * - 테스트 계정에는 docs/schema.sql 을 미리 한 번 실행해 테이블·시퀀스·트리거가 있어야 한다.
 * - 매 테스트 전에 4개 테이블을 비우고 시퀀스를 1부터 다시 만든다.
 *   → 판매 ID가 SALE-0001 부터 발급되어야 정산 CSV의 판매 ID와 맞기 때문.
 */
@SpringBootTest
@ActiveProfiles("test")
class ReuploadIntegrationTest {

    private static final String TEST_USER = "HYERINHONG_TEST";

    // test_file/ 의 CSV 기준 기대값 (데이터·시퀀스 초기화 후)
    private static final int SHOP_ACCEPTED = 270;
    private static final int SALES_ACCEPTED = 758;
    private static final int SETTLEMENT_ACCEPTED = 400;
    private static final int RECOVERY_ACCEPTED = 225;

    @Autowired
    private CSVReadController controller;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void resetTestSchema() {
        // 안전장치: 테스트 계정이 아니면 데이터를 지우기 전에 멈춘다.
        String currentUser = jdbcTemplate.queryForObject("SELECT USER FROM dual", String.class);
        assertEquals(TEST_USER, currentUser,
                "테스트 계정이 아닌 DB에 접속했습니다. application-test.properties 를 확인하세요.");

        // 참조하는 쪽부터 비우기 (0-5에서 FK를 추가해도 이 순서면 안전)
        for (String table : List.of("SETTLEMENTRECOVERY", "SETTLEMENT", "SALES", "SHOP")) {
            jdbcTemplate.execute("TRUNCATE TABLE " + table);
        }

        // 시퀀스는 롤백·TRUNCATE로 되돌아가지 않으므로 다시 만든다.
        for (String seq : List.of("SALES_SEQ", "SETTLEMENT_SEQ", "SETTLEMENT_RECOVERY_SEQ")) {
            jdbcTemplate.execute("DROP SEQUENCE " + seq);
            jdbcTemplate.execute("CREATE SEQUENCE " + seq + " START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE");
        }
    }

    @Test
    @DisplayName("같은 CSV 4종을 다시 올리면 저장 0건, DB 건수는 처음 업로드 결과 그대로")
    void reuploadSameFilesSavesNothing() throws Exception {
        // 1차 업로드: 기대값만큼 저장
        assertAcceptedCounts(SHOP_ACCEPTED, SALES_ACCEPTED, SETTLEMENT_ACCEPTED, RECOVERY_ACCEPTED);
        assertDbCounts();

        // 2차 업로드(같은 파일): 전부 반려, 새로 저장되는 행 없음
        assertAcceptedCounts(0, 0, 0, 0);
        assertDbCounts();
    }

    /** 사업장 → 판매 → 정산 → 추가 정산 순서로 업로드하고 통과 건수를 확인한다. */
    private void assertAcceptedCounts(int shop, int sales, int settlement, int recovery) throws Exception {
        Map<String, Object> shopResult = controller.uploadShopFile(csv("shop", "shops.csv"));
        assertEquals(shop, ((List<?>) shopResult.get("accepted")).size(), "사업장 통과 건수");

        Map<String, Object> salesResult = controller.uploadSaleFile(csv("sales", "sales.csv"));
        assertEquals(sales, salesResult.get("accepted-count"), "판매 통과 건수");

        Map<String, Object> settlementResult =
                controller.uploadSettlementFile(csv("settlement", "settlement_validation_sales_id.csv"));
        assertEquals(settlement, settlementResult.get("accepted-rows"), "정산 통과 건수");

        Map<String, Object> recoveryResult =
                controller.uploadSettlementRecoveryFile(csv("settlement-recovery", "settlement_recovery_validation.csv"));
        assertEquals(recovery, recoveryResult.get("accepted-rows"), "추가 정산 통과 건수");
    }

    /** 응답 숫자만이 아니라 DB에 실제로 저장된 행 수도 확인한다. */
    private void assertDbCounts() {
        assertEquals(SHOP_ACCEPTED, count("SHOP"), "SHOP 테이블 행 수");
        assertEquals(SALES_ACCEPTED, count("SALES"), "SALES 테이블 행 수");
        assertEquals(SETTLEMENT_ACCEPTED, count("SETTLEMENT"), "SETTLEMENT 테이블 행 수");
        assertEquals(RECOVERY_ACCEPTED, count("SETTLEMENTRECOVERY"), "SETTLEMENTRECOVERY 테이블 행 수");
    }

    private int count(String table) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    /** 저장소의 test_file/ 폴더에서 CSV를 읽는다. (gradle은 boot/ 에서, IntelliJ는 루트에서 실행될 수 있어 둘 다 확인) */
    private MockMultipartFile csv(String paramName, String fileName) throws Exception {
        for (Path dir : List.of(Path.of("../test_file"), Path.of("test_file"))) {
            Path file = dir.resolve(fileName);
            if (Files.exists(file)) {
                return new MockMultipartFile(paramName, fileName, "text/csv", Files.readAllBytes(file));
            }
        }
        throw new IllegalStateException("테스트 CSV를 찾을 수 없습니다: test_file/" + fileName);
    }
}
