package com.contact.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 输入校验单元测试：覆盖等价类与边界值（对应课程 PPT 第 32 页测试规范）。
 */
class ValidatorsTest {

    @Test
    void testPasswordBoundaryValues() {
        // 有效等价类与边界值：8, 9, 19, 20 位
        assertDoesNotThrow(() -> Validators.checkPassword("12345678"));
        assertDoesNotThrow(() -> Validators.checkPassword("123456789"));
        assertDoesNotThrow(() -> Validators.checkPassword("1234567890123456789"));
        assertDoesNotThrow(() -> Validators.checkPassword("12345678901234567890"));

        // 无效等价类与次边界值：null、空、7 位、21 位
        assertThrows(BizException.class, () -> Validators.checkPassword(null));
        assertThrows(BizException.class, () -> Validators.checkPassword(""));
        assertThrows(BizException.class, () -> Validators.checkPassword("1234567"));
        assertThrows(BizException.class, () -> Validators.checkPassword("123456789012345678901"));
    }

    @Test
    void testUsernameRules() {
        assertDoesNotThrow(() -> Validators.checkUsername("abc"));
        assertDoesNotThrow(() -> Validators.checkUsername("user_01_test_1234567"));
        assertThrows(BizException.class, () -> Validators.checkUsername("ab"));
        assertThrows(BizException.class, () -> Validators.checkUsername("aaaaaaaaaaaaaaaaaaaaa"));
        assertThrows(BizException.class, () -> Validators.checkUsername("user-name"));
    }

    @Test
    void testPhoneAndEmailRules() {
        assertDoesNotThrow(() -> Validators.checkPhone("13800138000", true));
        assertDoesNotThrow(() -> Validators.checkPhone("", false));
        assertThrows(BizException.class, () -> Validators.checkPhone("", true));
        assertThrows(BizException.class, () -> Validators.checkPhone("12345678901", true));
        assertThrows(BizException.class, () -> Validators.checkPhone("1380013800", true));

        assertDoesNotThrow(() -> Validators.checkEmail("test@example.com"));
        assertDoesNotThrow(() -> Validators.checkEmail(""));
        assertThrows(BizException.class, () -> Validators.checkEmail("bad-email"));
    }
}
