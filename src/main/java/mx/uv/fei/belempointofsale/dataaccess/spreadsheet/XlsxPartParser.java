package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.util.zip.ZipException;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;


@FunctionalInterface
interface XlsxPartParser<T> {

    T parse(XMLStreamReader reader) throws XMLStreamException, ZipException;
}
