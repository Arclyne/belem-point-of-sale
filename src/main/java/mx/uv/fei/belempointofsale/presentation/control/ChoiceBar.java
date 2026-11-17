package mx.uv.fei.belempointofsale.presentation.control;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import javafx.css.PseudoClass;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;


public final class ChoiceBar extends HBox {

    private static final PseudoClass SELECTED_PSEUDO_CLASS = PseudoClass.getPseudoClass("selected");
    private static final String STYLE_CLASS = "choice-bar";
    private static final String CHOICE_STYLE_CLASS = "choice";
    private static final String CONTENT_STYLE_CLASS = "choice-content";
    private static final String TITLE_STYLE_CLASS = "choice-title";
    private static final String COUNT_STYLE_CLASS = "choice-count";
    private static final String KEYCAP_STYLE_CLASS = "keycap";
    private static final String NO_TEXT = "";

    private final List<Button> choiceButtons = new ArrayList<>();
    private final List<Label> countLabels = new ArrayList<>();
    private final List<Label> shortcutLabels = new ArrayList<>();
    private IntConsumer choiceListener = this::select;
    private int selectedIndex;

    public ChoiceBar() {
        getStyleClass().add(STYLE_CLASS);
    }

    public void setOptions(List<String> titles) {
        choiceButtons.clear();
        countLabels.clear();
        shortcutLabels.clear();
        for (int index = 0; index < titles.size(); index++) {
            choiceButtons.add(createChoiceButton(titles.get(index), index));
        }
        getChildren().setAll(choiceButtons);
        select(selectedIndex);
    }

    public void setCounts(List<Integer> counts) {
        for (int index = 0; index < counts.size(); index++) {
            countLabels.get(index).setText(String.valueOf(counts.get(index)));
            Nodes.setShown(countLabels.get(index), true);
        }
    }

    public void setShortcuts(List<String> shortcuts) {
        for (int index = 0; index < shortcuts.size(); index++) {
            shortcutLabels.get(index).setText(shortcuts.get(index));
            Nodes.setShown(shortcutLabels.get(index), true);
        }
    }

    public void setOnChoice(IntConsumer choiceListener) {
        this.choiceListener = choiceListener;
    }

    public int selectedIndex() {
        return selectedIndex;
    }

    public void select(int index) {
        selectedIndex = index;
        for (int buttonIndex = 0; buttonIndex < choiceButtons.size(); buttonIndex++) {
            boolean isSelected = buttonIndex == index;
            choiceButtons.get(buttonIndex).pseudoClassStateChanged(SELECTED_PSEUDO_CLASS, isSelected);
        }
    }

    public void choose(int index) {
        if (index >= 0 && index < choiceButtons.size()) {
            select(index);
            choiceListener.accept(index);
        }
    }

    public void chooseNext(int step) {
        int choiceCount = choiceButtons.size();
        choose(((selectedIndex + step) % choiceCount + choiceCount) % choiceCount);
    }

    private Button createChoiceButton(String title, int index) {
        Label shortcutLabel = Nodes.label(NO_TEXT, KEYCAP_STYLE_CLASS);
        Label countLabel = Nodes.label(NO_TEXT, COUNT_STYLE_CLASS);
        Nodes.setShown(shortcutLabel, false);
        Nodes.setShown(countLabel, false);
        shortcutLabels.add(shortcutLabel);
        countLabels.add(countLabel);
        Button choiceButton = new Button();
        choiceButton.setGraphic(Nodes.row(
                CONTENT_STYLE_CLASS, shortcutLabel, Nodes.label(title, TITLE_STYLE_CLASS), countLabel));
        choiceButton.setAccessibleText(title);
        choiceButton.getStyleClass().setAll(CHOICE_STYLE_CLASS);
        choiceButton.setOnAction(_ -> choose(index));
        return choiceButton;
    }
}
