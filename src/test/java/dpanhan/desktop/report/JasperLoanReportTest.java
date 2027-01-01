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
    void longLoanDetailsExpandTheirBlockWithoutHidingTheNextLoan() throws Exception {
        String longAddress = "Rua sintética ".repeat(60) + "FINAL-DO-ENDERECO";
        JasperLoanReport report = new JasperLoanReport();
        var print = report.createPrint(
                List.of(
                        new LoanReportRow(
                                1,
                                "Aparelho sintético",
                                "BENEFICIARIO-LONGO",
                                longAddress,
                                "Cidade de teste",
                                "RG de teste",
                                "Telefone de teste",
                                "Responsável de teste",
                                "Telefone responsável",
                                LocalDate.of(2026, 1, 1)),
                        new LoanReportRow(
                                2,
                                "Aparelho sintético",
                                "BENEFICIARIO-DEPOIS",
                                "Endereço de teste",
                                "Cidade de teste",
                                "RG de teste",
                                "Telefone de teste",
                                "Responsável de teste",
                                "Telefone responsável",
                                LocalDate.of(2026, 1, 2))),
                "");
        Path destination = Path.of("build", "reports", "synthetic-long-loan-report.pdf");
        Files.deleteIfExists(destination);
        report.saveAsPdf(print, destination);

        try (var pdf = Loader.loadPDF(Files.readAllBytes(destination))) {
            String text = new PDFTextStripper().getText(pdf);
            assertTrue(text.contains("FINAL-DO-ENDERECO"));
            assertTrue(text.contains("BENEFICIARIO-DEPOIS"));
        }
    }

    @Test
    void portraitReportPaginatesDenseLoanBlocksWithoutDroppingContent() throws Exception {
        List<LoanReportRow> loans = new ArrayList<>();
        for (int index = 1; index <= 60; index++) {
            String suffix = "%02d".formatted(index);
            loans.add(new LoanReportRow(
                    index,
                    "Cadeira de rodas",
                    "BENEFICIARIO-" + suffix,
                    "Rua de teste, " + index,
                    "Amparo-SP",
                    "RG-TESTE-" + suffix,
                    "Telefone beneficiário",
                    "Responsável sintético",
                    "Telefone responsável",
                    LocalDate.of(2026, 1, 1).plusDays(index)));
        }

        JasperLoanReport report = new JasperLoanReport();
        var print = report.createPrint(loans, "Amparo-SP, 30 de dezembro de 2026");
        Path destination = Path.of("build", "reports", "synthetic-portrait-report.pdf");
        Files.deleteIfExists(destination);

        assertTrue(print.getPageHeight() > print.getPageWidth(), "the preview should use portrait pages");
        report.saveAsPdf(print, destination);

        try (var pdf = Loader.loadPDF(Files.readAllBytes(destination))) {
            assertTrue(pdf.getNumberOfPages() >= 5 && pdf.getNumberOfPages() <= 6,
                    "sixty typical loans should fit about 10–14 blocks per A4 page");
            for (var page : pdf.getPages()) {
                var mediaBox = page.getMediaBox();
                assertTrue(mediaBox.getHeight() > mediaBox.getWidth(), "exported pages should be portrait");
                assertTrue(Math.abs(mediaBox.getWidth() - 595) < 2, "exported pages should use A4 width");
            }

            String text = new PDFTextStripper().getText(pdf);
            assertTrue(text.contains("CONTROLE DE EMPRÉSTIMOS"));
            assertTrue(text.contains("Amparo-SP, 30 de dezembro de 2026"));
            assertTrue(text.contains("Cadeira de rodas"));
            assertTrue(text.contains("RG-TESTE-01"));
            assertTrue(text.contains("Telefone responsável"));
            for (int index = 1; index <= 60; index++) {
                assertTrue(text.contains("BENEFICIARIO-%02d".formatted(index)),
                        "every selected loan should appear in the report");
            }
            for (int pageNumber = 1; pageNumber <= pdf.getNumberOfPages(); pageNumber++) {
                PDFTextStripper pageStripper = new PDFTextStripper();
                pageStripper.setStartPage(pageNumber);
                pageStripper.setEndPage(pageNumber);
                String pageText = pageStripper.getText(pdf);
                long loanBlocks = Pattern.compile("Beneficiário: BENEFICIARIO-")
                        .matcher(pageText)
                        .results()
                        .count();
                assertTrue(loanBlocks <= 14, "a page should not exceed the target block density");
                if (pageNumber < pdf.getNumberOfPages()) {
                    assertTrue(loanBlocks >= 10, "full pages should contain about 10–14 typical loans");
                }
            }
        }
    }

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
