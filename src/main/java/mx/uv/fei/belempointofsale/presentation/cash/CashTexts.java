package mx.uv.fei.belempointofsale.presentation.cash;

import mx.uv.fei.belempointofsale.presentation.format.Formats;


public final class CashTexts {

    private static final String EXACT = "Cuadra exacto";
    private static final String SURPLUS = "Sobran %s";
    private static final String SHORTAGE = "Faltan %s";

    private CashTexts() {
    }

    public static String difference(long differenceCents) {
        String text = EXACT;
        if (differenceCents > 0) {
            text = String.format(SURPLUS, Formats.money(differenceCents));
        } else if (differenceCents < 0) {
            text = String.format(SHORTAGE, Formats.money(-differenceCents));
        }
        return text;
    }
}
