package com.ecobank.integration.fwa.cv.interoperability.payee.utilities;

import java.util.Random;

public class Utilities {

    /**
     * Generate 8 digits Request Id or billRefNo
     */
    public static String genRefNumber() {
        Random random = new Random();
        return String.valueOf(random.nextInt(99999999) + 1);
    }
}
