package org.imt.locationautoapi.adapter.in.rest.mapper;

import java.util.Locale;

public final class RegistrationNumberFormat {

    private RegistrationNumberFormat() {
    }

    public static String normalize(String registrationNumber) {
        return registrationNumber.trim().toUpperCase(Locale.ROOT);
    }
}
