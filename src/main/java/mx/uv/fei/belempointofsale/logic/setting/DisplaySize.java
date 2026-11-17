package mx.uv.fei.belempointofsale.logic.setting;


public enum DisplaySize {
    NORMAL(1.0),
    LARGE(1.25),
    EXTRA_LARGE(1.5);

    private final double scale;

    DisplaySize(double scale) {
        this.scale = scale;
    }

    public double scale() {
        return scale;
    }
}
