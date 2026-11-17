package mx.uv.fei.belempointofsale.logic.barcode;


final class GtinCheckDigit {

    private static final int RADIX = 10;
    private static final int HEAVY_WEIGHT = 3;
    private static final int LIGHT_WEIGHT = 1;
    private static final int WEIGHT_CYCLE = 2;
    private static final int MINIMUM_LENGTH = 2;

    private GtinCheckDigit() {
    }

    static boolean isValid(String digitsWithCheckDigit) {
        boolean isValid = false;
        if (digitsWithCheckDigit.length() >= MINIMUM_LENGTH) {
            int lastIndex = digitsWithCheckDigit.length() - 1;
            String payload = digitsWithCheckDigit.substring(0, lastIndex);
            int declaredCheckDigit = Character.digit(digitsWithCheckDigit.charAt(lastIndex), RADIX);
            isValid = calculate(payload) == declaredCheckDigit;
        }
        return isValid;
    }

    static int calculate(String payload) {
        int weightedSum = 0;
        for (int distanceFromRight = 0; distanceFromRight < payload.length(); distanceFromRight++) {
            char digitCharacter = payload.charAt(payload.length() - 1 - distanceFromRight);
            int weight = distanceFromRight % WEIGHT_CYCLE == 0 ? HEAVY_WEIGHT : LIGHT_WEIGHT;
            weightedSum += Character.digit(digitCharacter, RADIX) * weight;
        }
        return (RADIX - weightedSum % RADIX) % RADIX;
    }
}
