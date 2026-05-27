package com.btvn.ss11ex1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// Import câu lệnh khẳng định của AssertJ (Quan trọng: Phải là static import)
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Kiểm thử năng lực tính phí vận chuyển - ShippingFeeCalculator")
class ShippingFeeCalculatorTest {

    private ShippingFeeCalculator calculator;

    @BeforeEach
    void setUp() {
        // Khởi tạo đối tượng trước mỗi test case
        calculator = new ShippingFeeCalculator();
    }

    /**
     * Yêu cầu 1: Cân nặng nhỏ hơn hoặc bằng 1kg, khoảng cách nhỏ hơn 10km.
     * Logic:
     * - Cân nặng 0.8kg (<= 1kg) -> Phí cố định: 50.000 VND
     * - Khoảng cách 5km (< 10km) -> Không tính thêm phí: 0 VND
     * -> Tổng kỳ vọng: 50.000 VND
     */
    @Test
    @DisplayName("Thành công: Cân nặng <= 1kg và khoảng cách < 10km")
    void testWeightLessThan1KgAndDistanceLessThan10Km() {
        double actualFee = calculator.calculateFee(0.8, 5.0);
        assertThat(actualFee).isEqualTo(50000.0);
    }

    /**
     * Yêu cầu 2: Cân nặng lớn hơn 1kg (số nguyên), khoảng cách trong khoảng 10km đến dưới 50km.
     * Logic:
     * - Cân nặng 3kg -> 1kg đầu (50.000) + 2kg tiếp theo * 10.000 = 70.000 VND
     * - Khoảng cách 30km -> Thuộc khoảng [10, 50), tính phần vượt mốc 10km: (30 - 10) * 5.000 = 100.000 VND
     * -> Tổng kỳ vọng: 70.000 + 100.000 = 170.000 VND
     */
    @Test
    @DisplayName("Thành công: Cân nặng > 1kg (số nguyên) và khoảng cách từ 10km đến dưới 50km")
    void testWeightIntegerAndDistanceMiddleRange() {
        double actualFee = calculator.calculateFee(3.0, 30.0);
        assertThat(actualFee).isEqualTo(170000.0);
    }

    /**
     * Yêu cầu 3: Cân nặng là số lẻ, khoảng cách lớn hơn 50km.
     * Logic:
     * - Cân nặng 1.5kg -> Làm tròn lên thành 2kg -> 1kg đầu (50.000) + 1kg tiếp theo (10.000) = 60.000 VND
     * - Khoảng cách 60km -> Thuộc khoảng >= 50km, lũy tiến: (40km mốc trước * 5.000) + (60 - 50) * 4.000 = 240.000 VND
     * -> Tổng kỳ vọng: 60.000 + 240.000 = 300.000 VND
     */
    @Test
    @DisplayName("Thành công: Cân nặng số lẻ (làm tròn lên) và khoảng cách >= 50km")
    void testWeightDecimalAndDistanceFarRange() {
        double actualFee = calculator.calculateFee(1.5, 60.0);
        assertThat(actualFee).isEqualTo(300000.0);
    }

    /**
     * Yêu cầu 4: Khoảng cách đúng mốc biên 10km và đúng mốc biên 50km.
     * Sử dụng ParameterizedTest để gom nhóm các điểm biên cần kiểm tra dữ liệu.
     * * Case 1: 1kg biên và 10km biên
     * - Cân nặng 1kg -> 50.000 VND
     * - Khoảng cách 10km -> Vừa chạm mốc tính phí nhưng chưa vượt -> Phí khoảng cách = (10-10)*5000 = 0 VND
     * -> Tổng kỳ vọng: 50.000 VND
     * * Case 2: 1kg biên và 50km biên
     * - Cân nặng 1kg -> 50.000 VND
     * - Khoảng cách 50km -> Vừa chạm mốc lũy tiến 2 -> Phí khoảng cách = (40 * 5000) + (50-50)*4000 = 200.000 VND
     * -> Tổng kỳ vọng: 50.000 + 200.000 = 250.000 VND
     */
    @ParameterizedTest
    @CsvSource({
            "1.0, 10.0, 50000.0",
            "1.0, 50.0, 250000.0"
    })
    @DisplayName("Thành công: Kiểm thử chính xác tại các điểm biên 10km và 50km")
    void testDistanceAtBoundaries(double weight, double distance, double expectedFee) {
        double actualFee = calculator.calculateFee(weight, distance);
        assertThat(actualFee).isEqualTo(expectedFee);
    }

    /**
     * Yêu cầu 5: Kiểm tra trường hợp đầu vào không hợp lệ (Cân nặng hoặc khoảng cách <= 0)
     * Mong đợi: Hệ thống phải ném ra IllegalArgumentException kèm thông điệp cảnh báo.
     */
    @Test
    @DisplayName("Ngoại lệ: Đầu vào không hợp lệ (chứa giá trị <= 0) phải ném lỗi")
    void testInvalidInputThrowsException() {
        // Trường hợp 1: Cân nặng bị âm
        assertThatThrownBy(() -> calculator.calculateFee(-2.5, 15.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Weight and distance must be positive");

        // Trường hợp 2: Khoảng cách bằng 0
        assertThatThrownBy(() -> calculator.calculateFee(1.2, 0.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Weight and distance must be positive");

        // Trường hợp 3: Cả hai đều bằng 0 hoặc âm
        assertThatThrownBy(() -> calculator.calculateFee(0.0, -5.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Weight and distance must be positive");
    }
}