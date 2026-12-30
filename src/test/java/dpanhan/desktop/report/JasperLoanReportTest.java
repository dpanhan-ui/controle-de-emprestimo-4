package dpanhan.desktop.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

class JasperLoanReportTest {
    @Test
    void explicitPdfExportKeepsLongReportsPagedAndLegible() throws Exception {
        List<LoanReportRow> loans = new ArrayList<>();
        for (int index = 1; index <= 45; index++) {
            loans.add(new LoanReportRow(
                    index,
                    "Aparelho de teste",
                    "TESTE-" + index,
                    "Endereço sintético " + index,
                    "Cidade de teste",
                    "RG sintético",
                    "Telefone sintético",
                    "Responsável sintético",
                    "Telefone responsável",
                    LocalDate.of(2024, 1, 1).plusDays(index)));
        }

        JasperLoanReport report = new JasperLoanReport();
        var oneLoan = report.createPrint(
                List.of(new LoanReportRow(
                        1,
                        "Aparelho de teste",
                        "TESTE-ÚNICO",
                        "Endereço sintético",
                        "Cidade de teste",
                        "RG sintético",
                        "Telefone sintético",
                        "Responsável sintético",
                        "Telefone sintético",
                        LocalDate.of(2024, 1, 1))),
                "");
        assertEquals(1, oneLoan.getPages().size(), "a short list should stay on one page");

        var print = report.createPrint(loans, "Cidade de teste, 30 de dezembro de 2026");
        Path destination = Path.of("build", "reports", "synthetic-loans.pdf");
        Files.deleteIfExists(destination);

        assertTrue(print.getPages().size() > 1, "long lists should continue onto additional pages");
        assertTrue(Files.notExists(destination), "preview generation must not save a PDF automatically");

        report.saveAsPdf(print, destination);

        byte[] pdfBytes = Files.readAllBytes(destination);
        try (var pdf = Loader.loadPDF(pdfBytes)) {
            String text = new PDFTextStripper().getText(pdf);
            assertTrue(pdf.getNumberOfPages() > 1);
            assertTrue(text.contains("Cidade de teste, 30 de dezembro de 2026"));
            assertTrue(text.contains("TESTE-45"));
            assertTrue(text.contains("CONTROLE DE EMPRÉSTIMOS"));
            long repeatedHeaders = Pattern.compile("CONTROLE DE EMPRÉSTIMOS").matcher(text).results().count();
            assertTrue(repeatedHeaders >= pdf.getNumberOfPages());
            boolean containsInstitutionalImage = false;
            for (var page : pdf.getPages()) {
                boolean pageHasInstitutionalImage = false;
                for (COSName name : page.getResources().getXObjectNames()) {
                    if (page.getResources().getXObject(name) instanceof PDImageXObject) {
                        containsInstitutionalImage = true;
                        pageHasInstitutionalImage = true;
                    }
                }
                assertTrue(pageHasInstitutionalImage, "the logo should repeat on every report page");
            }
            assertTrue(containsInstitutionalImage, "the exported report should include the embedded logo asset");
        }
    }
}
