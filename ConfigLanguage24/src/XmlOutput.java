import java.io.OutputStream;
import java.math.BigInteger;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

final class XmlOutput {
    private XmlOutput() {
    }

    static Document newDocument() throws ParserConfigurationException {
        return DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder().newDocument();
    }

    static void appendValue(Element parent, Object value) {
        Document document = parent.getOwnerDocument();
        if (value instanceof List<?> values) {
            Element array = document.createElement("array");
            parent.appendChild(array);
            for (Object item : values) {
                appendValue(array, item);
            }
        } else {
            String tag = value instanceof BigInteger ? "number" : "string";
            Element element = document.createElement(tag);
            element.setTextContent(value.toString());
            parent.appendChild(element);
        }
    }

    static void write(Document document, OutputStream output) throws TransformerException {
        var transformer = TransformerFactory.newDefaultInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        transformer.transform(new DOMSource(document), new StreamResult(output));
    }
}
