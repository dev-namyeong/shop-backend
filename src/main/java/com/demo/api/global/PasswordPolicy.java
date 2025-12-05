package com.demo.api.global;

import java.util.regex.Pattern;

public class PasswordPolicy {

    // 최소 8자, 대문자·소문자·숫자·특수문자 포함
    private static final Pattern POLICY =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");

    public static void validate(String password) {
        if (password == null || !POLICY.matcher(password).matches()) {
            throw new IllegalArgumentException("비밀번호는 8자 이상, 대문자/소문자/숫자/특수문자를 모두 포함해야 합니다.");
        }
    }
}
