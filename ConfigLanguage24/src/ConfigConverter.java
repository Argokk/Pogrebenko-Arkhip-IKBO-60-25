import javax.xml.parsers.ParserConfigurationException;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

final class ConfigConverter {
    private ConfigConverter() {
    }

    static Document convert(String source) throws ParserConfigurationException {
        SyntaxErrors errors = new SyntaxErrors();
        var lexer = new ConfigLanguageLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        lexer.addErrorListener(errors);

        var parser = new ConfigLanguageParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(errors);

        var input = parser.document();
        Document document = XmlOutput.newDocument();
        Element root = document.createElement("config");
        document.appendChild(root);

        var evaluator = new Evaluator();
        for (var statement : input.statement()) {
            var declaration = statement.declaration();
            if (declaration == null) {
                XmlOutput.appendValue(root, evaluator.visit(statement.value()));
            } else {
                appendDeclaration(root, evaluator, declaration);
            }
        }
        return document;
    }

    private static void appendDeclaration(Element root, Evaluator evaluator,
                                          ConfigLanguageParser.DeclarationContext declaration) {
        Object value = evaluator.visit(declaration);
        Element element = root.getOwnerDocument().createElement("constant");
        element.setAttribute("name", declaration.name().getText());
        root.appendChild(element);
        XmlOutput.appendValue(element, value);
    }

    private static final class SyntaxErrors extends BaseErrorListener {
        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object symbol, int line, int column,
                                String message, RecognitionException error) {
            String detail = message;
            if (symbol instanceof Token token && token.getType() == Token.EOF) {
                detail = "Неожиданный конец ввода.";
            }
            String position = ConfigException.location(line, column);
            throw new ConfigException("Синтаксическая ошибка, " + position + ". " + detail);
        }
    }
}
