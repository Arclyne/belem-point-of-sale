package mx.uv.fei.belempointofsale.presentation;

import mx.uv.fei.belempointofsale.logic.setting.ColorTheme;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySize;


public interface Appearance {

    DisplaySize displaySize();

    ColorTheme colorTheme();

    void applyDisplaySize(DisplaySize displaySize);

    void applyColorTheme(ColorTheme colorTheme);
}
