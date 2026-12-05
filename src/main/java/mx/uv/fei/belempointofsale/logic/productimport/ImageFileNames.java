package mx.uv.fei.belempointofsale.logic.productimport;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import mx.uv.fei.belempointofsale.logic.text.SearchText;


final class ImageFileNames {

    private static final Pattern FOLDERS = Pattern.compile("^.*[/\\\\]");
    private static final Pattern EXTENSION = Pattern.compile("(?<=.)\\.[^.]*$");
    private static final String NOTHING = "";

    private final Map<String, Path> filesByName = new HashMap<>();
    private final Map<String, Path> filesByNameWithoutExtension = new HashMap<>();

    ImageFileNames(List<Path> files) {
        for (Path file : files) {
            String name = SearchText.fold(file.getFileName().toString());
            filesByName.putIfAbsent(name, file);
            filesByNameWithoutExtension.putIfAbsent(EXTENSION.matcher(name).replaceAll(NOTHING), file);
        }
    }

    Optional<Path> find(String imageName) {
        String name = SearchText.fold(FOLDERS.matcher(imageName).replaceAll(NOTHING));
        return Optional.ofNullable(filesByName.get(name))
                .or(() -> Optional.ofNullable(filesByNameWithoutExtension.get(name)));
    }
}
