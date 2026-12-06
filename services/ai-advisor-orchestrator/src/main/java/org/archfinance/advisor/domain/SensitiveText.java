package org.archfinance.advisor.domain;

import java.util.regex.Pattern;

public final class SensitiveText {
    private static final Pattern CPF = Pattern.compile("(?<!\\d)\\d{3}\\s*\\.?\\s*\\d{3}\\s*\\.?\\s*\\d{3}\\s*-?\\s*\\d{2}(?!\\d)");
    private static final Pattern EMAIL = Pattern.compile("(?i)[\\w.+-]+@[\\w.-]+\\.[a-z]{2,}");
    private static final Pattern PHONE = Pattern.compile("(?<!\\d)(?:\\+55\\s*)?\\(?\\d{2}\\)?[ .-]*\\d{4,5}[ .-]*\\d{4}(?!\\d)");

    private SensitiveText() {}

    public static String mask(String text) {
        String cpfMasked = CPF.matcher(text).replaceAll("[CPF_MASCARADO]");
        String emailMasked = EMAIL.matcher(cpfMasked).replaceAll("[EMAIL_MASCARADO]");
        return PHONE.matcher(emailMasked).replaceAll("[TELEFONE_MASCARADO]");
    }
}
