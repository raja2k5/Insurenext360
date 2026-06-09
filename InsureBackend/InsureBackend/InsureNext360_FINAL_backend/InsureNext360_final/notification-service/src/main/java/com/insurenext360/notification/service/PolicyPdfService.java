package com.insurenext360.notification.service;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
@Service
public class PolicyPdfService {
    public byte[] generatePolicyPdf(Map<String, Object> policyData) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, baos);
            document.open();
            BaseColor primaryBlue   = new BaseColor(26,  86,  219);
            BaseColor lightBlue     = new BaseColor(232, 240, 254);
            BaseColor darkText      = new BaseColor(15,  23,  42);
            BaseColor grayText      = new BaseColor(100, 116, 139);
            BaseColor successGreen  = new BaseColor(13,  148, 136);
            BaseColor successLight  = new BaseColor(204, 251, 241);
            BaseColor borderColor   = new BaseColor(226, 232, 240);
            BaseColor softGray      = new BaseColor(241, 245, 249);
            Font fTitle      = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD,  BaseColor.WHITE);
            Font fSubTitle   = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, new BaseColor(147, 197, 253));
            Font fSection    = new Font(Font.FontFamily.HELVETICA, 13, Font.BOLD,   darkText);
            Font fLabel      = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD,   grayText);
            Font fValue      = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, darkText);
            Font fBoldValue  = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD,   darkText);
            Font fSmall      = new Font(Font.FontFamily.HELVETICA,  9, Font.NORMAL, grayText);
            Font fSmallItal  = new Font(Font.FontFamily.HELVETICA,  8, Font.ITALIC, grayText);
            Font fPolicyNum  = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD,   primaryBlue);
            Font fStatus     = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD,   successGreen);
            Font fAmount     = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD,   successGreen);
            Font fPremium    = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD,   primaryBlue);
            Font fSign       = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD,   primaryBlue);
            PdfPTable headerTable = new PdfPTable(1);
            headerTable.setWidthPercentage(100);
            PdfPCell headerCell = new PdfPCell();
            headerCell.setBackgroundColor(primaryBlue);
            headerCell.setPadding(22);
            headerCell.setBorder(Rectangle.NO_BORDER);
            Paragraph headerPara = new Paragraph();
            headerPara.add(new Chunk("INSURENEXT360\n", fTitle));
            headerPara.add(new Chunk("INSURANCE POLICY CERTIFICATE", fSubTitle));
            headerCell.addElement(headerPara);
            headerTable.addCell(headerCell);
            document.add(headerTable);
            addSpace(document);
            PdfPTable topRow = new PdfPTable(2);
            topRow.setWidthPercentage(100);
            topRow.setWidths(new float[]{1f, 1f});
            topRow.setSpacingAfter(12);
            PdfPCell polNumCell = new PdfPCell();
            polNumCell.setBorder(Rectangle.BOX);
            polNumCell.setBorderColor(borderColor);
            polNumCell.setPadding(12);
            polNumCell.setBackgroundColor(lightBlue);
            Paragraph polNumPara = new Paragraph();
            polNumPara.add(new Chunk("POLICY NUMBER\n", fLabel));
            polNumPara.add(new Chunk(
                    str(policyData, "policyNumber"), fPolicyNum));
            polNumCell.addElement(polNumPara);
            topRow.addCell(polNumCell);
            PdfPCell statusCell = new PdfPCell();
            statusCell.setBorder(Rectangle.BOX);
            statusCell.setBorderColor(borderColor);
            statusCell.setPadding(12);
            statusCell.setBackgroundColor(successLight);
            Paragraph statusPara = new Paragraph();
            statusPara.add(new Chunk("STATUS\n", fLabel));
            statusPara.add(new Chunk("ACTIVE", fStatus));
            statusCell.addElement(statusPara);
            topRow.addCell(statusCell);
            document.add(topRow);
            Paragraph detailsTitle = new Paragraph("Policy Details", fSection);
            detailsTitle.setSpacingBefore(6);
            detailsTitle.setSpacingAfter(6);
            document.add(detailsTitle);
            LineSeparator blueLine = new LineSeparator();
            blueLine.setLineColor(primaryBlue);
            blueLine.setLineWidth(2);
            document.add(new Chunk(blueLine));
            addSpace(document);
            PdfPTable detailsTable = new PdfPTable(4);
            detailsTable.setWidthPercentage(100);
            detailsTable.setWidths(new float[]{1.3f, 1.7f, 1.3f, 1.7f});
            detailsTable.setSpacingAfter(14);
            addRow4(detailsTable,
                    "Policy Type",   str(policyData, "policyType"),
                    "Customer ID",   str(policyData, "customerId"),
                    fLabel, fBoldValue, fLabel, fValue,
                    lightBlue, BaseColor.WHITE, lightBlue, BaseColor.WHITE,
                    borderColor);
            addRow4(detailsTable,
                    "Start Date",    str(policyData, "startDate"),
                    "End Date",      str(policyData, "endDate"),
                    fLabel, fValue, fLabel, fValue,
                    lightBlue, BaseColor.WHITE, lightBlue, BaseColor.WHITE,
                    borderColor);
            addRow4(detailsTable,
                    "Premium Frequency", str(policyData, "premiumFrequency"),
                    "Policy Status",     "ACTIVE",
                    fLabel, fValue, fLabel, fBoldValue,
                    lightBlue, BaseColor.WHITE, lightBlue, successLight,
                    borderColor);
            PdfPCell descLabel = makeCell("Description", fLabel, lightBlue, borderColor);
            detailsTable.addCell(descLabel);
            PdfPCell descValue = new PdfPCell(
                    new Phrase(str(policyData, "description"), fValue));
            descValue.setPadding(10);
            descValue.setColspan(3);
            descValue.setBackgroundColor(BaseColor.WHITE);
            descValue.setBorderColor(borderColor);
            detailsTable.addCell(descValue);
            document.add(detailsTable);
            PdfPTable amountTable = new PdfPTable(2);
            amountTable.setWidthPercentage(100);
            amountTable.setWidths(new float[]{1f, 1f});
            amountTable.setSpacingAfter(14);
            PdfPCell coverageCell = new PdfPCell();
            coverageCell.setBackgroundColor(successLight);
            coverageCell.setPadding(16);
            coverageCell.setBorder(Rectangle.BOX);
            coverageCell.setBorderColor(borderColor);
            Paragraph covPara = new Paragraph();
            covPara.add(new Chunk("SUM ASSURED / COVERAGE\n", fLabel));
            covPara.add(new Chunk(
                    "Rs. " + fmt(policyData.getOrDefault("coverageAmount", "0")),
                    fAmount));
            coverageCell.addElement(covPara);
            amountTable.addCell(coverageCell);
            PdfPCell premiumCell = new PdfPCell();
            premiumCell.setBackgroundColor(lightBlue);
            premiumCell.setPadding(16);
            premiumCell.setBorder(Rectangle.BOX);
            premiumCell.setBorderColor(borderColor);
            Paragraph premPara = new Paragraph();
            premPara.add(new Chunk("ANNUAL PREMIUM AMOUNT\n", fLabel));
            premPara.add(new Chunk(
                    "Rs. " + fmt(policyData.getOrDefault("premiumAmount", "0")),
                    fPremium));
            premiumCell.addElement(premPara);
            amountTable.addCell(premiumCell);
            document.add(amountTable);
            Paragraph termsTitle = new Paragraph("Terms and Conditions", fSection);
            termsTitle.setSpacingBefore(8);
            termsTitle.setSpacingAfter(6);
            document.add(termsTitle);
            LineSeparator grayLine = new LineSeparator();
            grayLine.setLineColor(borderColor);
            grayLine.setLineWidth(1);
            document.add(new Chunk(grayLine));
            addSpace(document);
            String[] terms = {
                "This policy is valid from the start date to the end date mentioned above.",
                "The policy holder must pay the premium on time to maintain active coverage.",
                "Claims must be submitted within 30 days of the incident with supporting documents.",
                "This policy is governed by the rules and regulations of InsureNext360.",
                "Any misrepresentation of facts may lead to cancellation of this policy.",
                "For support contact: insurenext360@gmail.com"
            };
            for (String term : terms) {
                Paragraph t = new Paragraph("   " + term, fSmall);
                t.setSpacingAfter(4);
                document.add(t);
            }
            addSpace(document);
            LineSeparator footerSep = new LineSeparator();
            footerSep.setLineColor(borderColor);
            document.add(new Chunk(footerSep));
            addSpace(document);
            PdfPTable footerTable = new PdfPTable(2);
            footerTable.setWidthPercentage(100);
            footerTable.setWidths(new float[]{1f, 1f});
            PdfPCell leftFoot = new PdfPCell();
            leftFoot.setBorder(Rectangle.NO_BORDER);
            leftFoot.setPadding(4);
            Paragraph leftPara = new Paragraph();
            leftPara.add(new Chunk(
                    "InsureNext360 — Enterprise Insurance Platform\n", fSmall));
            leftPara.add(new Chunk("Generated: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")), fSmall));
            leftFoot.addElement(leftPara);
            footerTable.addCell(leftFoot);
            PdfPCell rightFoot = new PdfPCell();
            rightFoot.setBorder(Rectangle.NO_BORDER);
            rightFoot.setPadding(4);
            rightFoot.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph rightPara = new Paragraph();
            rightPara.setAlignment(Element.ALIGN_RIGHT);
            rightPara.add(new Chunk("Authorized Signatory\n", fSign));
            rightPara.add(new Chunk("InsureNext360 Insurance Co.", fSmall));
            rightFoot.addElement(rightPara);
            footerTable.addCell(rightFoot);
            document.add(footerTable);
            PdfPTable disclaimerTable = new PdfPTable(1);
            disclaimerTable.setWidthPercentage(100);
            disclaimerTable.setSpacingBefore(8);
            PdfPCell disCell = new PdfPCell();
            disCell.setBackgroundColor(softGray);
            disCell.setPadding(10);
            disCell.setBorder(Rectangle.NO_BORDER);
            disCell.addElement(new Paragraph(
                    "This is a computer generated document and does not require a physical "
                    + "signature. This policy certificate is valid subject to realization "
                    + "of premium and acceptance of proposal by InsureNext360.",
                    fSmallItal));
            disclaimerTable.addCell(disCell);
            document.add(disclaimerTable);
            document.close();
        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed: " + e.getMessage());
        }
        return baos.toByteArray();
    }
    private void addSpace(Document doc) throws Exception {
        doc.add(new Paragraph(" "));
    }
    private String str(Map<String, Object> data, String key) {
        Object val = data.get(key);
        return val != null ? String.valueOf(val) : "N/A";
    }
    private String fmt(Object amount) {
        try {
            double v = Double.parseDouble(String.valueOf(amount));
            return String.format("%,.0f", v);
        } catch (Exception e) {
            return String.valueOf(amount);
        }
    }
    private PdfPCell makeCell(String text, Font font,
            BaseColor bg, BaseColor border) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(10);
        cell.setBackgroundColor(bg);
        cell.setBorderColor(border);
        return cell;
    }
    private void addRow4(PdfPTable table,
            String l1, String v1,
            String l2, String v2,
            Font fl1, Font fv1,
            Font fl2, Font fv2,
            BaseColor bl1, BaseColor bv1,
            BaseColor bl2, BaseColor bv2,
            BaseColor border) {
        table.addCell(makeCell(l1, fl1, bl1, border));
        table.addCell(makeCell(v1, fv1, bv1, border));
        table.addCell(makeCell(l2, fl2, bl2, border));
        table.addCell(makeCell(v2, fv2, bv2, border));
    }
}
