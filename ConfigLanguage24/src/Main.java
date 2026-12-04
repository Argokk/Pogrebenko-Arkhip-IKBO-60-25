import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

public class Main {
    private static final int SUCCESS = 0;
    private static final int INPUT_ERROR = 1;
    private static final int ARGUMENT_ERROR = 2;
    private static final int NO_ARGUMENTS = 0;
    private static final int SINGLE_ARGUMENT = 1;

    public static void main(String[] args) {
        int status = run(args);
        if (status != SUCCESS) {
            System.exit(status);
        }
    }

    private static int run(String[] args) {
        if (args.length == SINGLE_ARGUMENT && args[0].equals("--help")) {
            System.out.println("Использование: ./run.sh < input.cfg");
            return SUCCESS;
        }
        if (args.length != NO_ARGUMENTS) {
            System.err.println("Ожидается текст из stdin. Справка: ./run.sh --help");
            return ARGUMENT_ERROR;
        }

        try {
            var input = ByteBuffer.wrap(System.in.readAllBytes());
            String source = StandardCharsets.UTF_8.newDecoder().decode(input).toString();
            var document = ConfigConverter.convert(source);
            var xml = new ByteArrayOutputStream();
            XmlOutput.write(document, xml);
            System.out.write(xml.toByteArray());
            return SUCCESS;
        } catch (ConfigException | IOException | ParserConfigurationException | TransformerException error) {
            System.err.println("Ошибка. " + error.getMessage());
        } catch (StackOverflowError error) {
            System.err.println("Ошибка. Слишком большая глубина вложенности.");
        }
        return INPUT_ERROR;
    }
}
