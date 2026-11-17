package mx.uv.fei.belempointofsale.presentation.control;


public record RowState(int index, boolean isSelected) {

    public int number() {
        return index + 1;
    }
}
