package mx.uv.fei.belempointofsale.dataaccess.schema;

import java.util.List;


public record SchemaMigration(int version, List<String> statements) {

    public SchemaMigration {
        statements = List.copyOf(statements);
    }
}
