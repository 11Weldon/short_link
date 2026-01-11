package ru.nzhiltsov.shortener.util;

import org.apache.commons.validator.routines.UrlValidator;

public class UrlValidatorUtil {

    private static final UrlValidator VALIDATOR =
            new UrlValidator(new String[]{"http", "https"});

    public static boolean isValid(String url) {
        return VALIDATOR.isValid(url);
    }
}
