package com.contact.common;

import java.util.regex.Pattern;

/**
 * 统一输入校验工具，与测试用例等价类及边界值规范保持一致。
 */
public final class Validators {
    private static final Pattern USERNAME_RE = Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    private static final Pattern PHONE_RE = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern EMAIL_RE = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validators() {
    }

    public static void checkUsername(String username) {
        if (username == null || !USERNAME_RE.matcher(username).matches()) {
            throw new BizException("用户名需为 3~20 位字母、数字或下划线");
        }
    }

    public static void checkPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 20) {
            throw new BizException("密码长度需为 8~20 位");
        }
    }

    public static void checkPhone(String phone, boolean required) {
        if (phone == null || phone.isEmpty()) {
            if (required) {
                throw new BizException("手机号不能为空");
            }
            return;
        }
        if (!PHONE_RE.matcher(phone).matches()) {
            throw new BizException("手机号格式不正确（需为 11 位有效手机号）");
        }
    }

    public static void checkEmail(String email) {
        if (email == null || email.isEmpty()) {
            return;
        }
        if (email.length() > 100 || !EMAIL_RE.matcher(email).matches()) {
            throw new BizException("邮箱格式不正确");
        }
    }

    public static void checkLength(String value, String label, int maxLen) {
        if (value != null && value.length() > maxLen) {
            throw new BizException(label + "长度不能超过 " + maxLen + " 个字符");
        }
    }
}
