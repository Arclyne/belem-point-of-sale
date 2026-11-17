package mx.uv.fei.belempointofsale.presentation.control;

import java.util.List;
import java.util.function.Consumer;

import javafx.scene.Node;
import javafx.scene.control.TextInputControl;


public final class FieldFocus {

    private final List<Node> fields;
    private Node lastFocusedField;
    private Consumer<Node> focusListener = this::remember;

    public FieldFocus(List<? extends Node> fields) {
        this.fields = List.copyOf(fields);
        this.lastFocusedField = this.fields.getFirst();
        for (Node field : this.fields) {
            field.focusedProperty().addListener((_, _, isFocused) -> noteFocusChange(field, isFocused));
        }
    }

    public void setOnFocus(Consumer<Node> focusListener) {
        this.focusListener = focusListener;
    }

    public void remember(Node field) {
        lastFocusedField = field;
    }

    public void restore() {
        boolean isAnyFieldFocused = fields.stream().anyMatch(Node::isFocused);
        if (!isAnyFieldFocused) {
            focus(lastFocusedField);
        }
    }

    public void focus(Node field) {
        lastFocusedField = field;
        field.requestFocus();
        if (field instanceof TextInputControl textInput) {
            textInput.end();
        }
    }

    public Node current() {
        return fields.stream().filter(Node::isFocused).findFirst().orElse(lastFocusedField);
    }

    public void move(int step) {
        int targetIndex = fields.indexOf(current()) + step;
        if (targetIndex >= 0 && targetIndex < fields.size()) {
            focus(fields.get(targetIndex));
        }
    }

    public boolean isOnLast() {
        return current() == fields.getLast();
    }

    private void noteFocusChange(Node field, boolean isFocused) {
        if (isFocused) {
            lastFocusedField = field;
            focusListener.accept(field);
        }
    }
}
