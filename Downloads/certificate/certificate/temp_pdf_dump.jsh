import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import java.nio.file.Files;
import java.nio.file.Paths;
byte[] bytes = Files.readAllBytes(Paths.get("C:\\Users\\khushi kumari\\OneDrive\\Desktop\\ResultVIKASH5SEM.pdf"));
try (PDDocument document = Loader.loadPDF(bytes)) {
    PDFTextStripper stripper = new PDFTextStripper();
    System.out.println(stripper.getText(document));
}
