package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;


record XlsxRelationship(String id, String type, String partName) {

    boolean isOfType(String typeName) {
        return type.endsWith(typeName);
    }
}
