import java.nio.file.*;
import javax.xml.transform.*;
import javax.xml.transform.stream.*;
import javax.xml.XMLConstants;
public class Preview {
    public static void main(String[] args) throws Exception {
        Path out = Path.of(".");
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
        try (DirectoryStream<Path> files = Files.newDirectoryStream(Path.of("."), "*.xml")) {
            for (Path xml : files) {
                String base = xml.getFileName().toString().replaceFirst("[.]xml$", "");
                Transformer t = factory.newTransformer(new StreamSource(Path.of(base+".xslt").toFile()));
                t.setParameter("ext", ".html");
                Path result = out.resolve(base+".html");
                t.transform(new StreamSource(xml.toFile()), new StreamResult(result.toFile()));
                System.out.println(result);
            }
        }
    }
}
