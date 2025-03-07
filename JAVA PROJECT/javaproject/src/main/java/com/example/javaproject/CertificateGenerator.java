package com.example.javaproject;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import javax.imageio.ImageIO;
import java.awt.Desktop;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CertificateGenerator {

    public static File generateCertificate(String studentName, String grade, String subjectsInfo, String comments, Image studentImage, Image signatureImage) {
        File generatedFile = null;
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            PDRectangle mediaBox = page.getMediaBox();
            float pageWidth = mediaBox.getWidth();
            float pageHeight = mediaBox.getHeight();

            PDPageContentStream contentStream = new PDPageContentStream(document, page);

            // --- 1. Draw background template using UIHelper ---
            Background bg = UIHelper.getBackground("bg11.jpg");
            if (bg != null && !bg.getImages().isEmpty()) {
                BackgroundImage bgImageObj = bg.getImages().get(0);
                Image bgImage = bgImageObj.getImage();
                if (bgImage != null) {
                    BufferedImage bufferedBg = SwingFXUtils.fromFXImage(bgImage, null);
                    ByteArrayOutputStream baosBg = new ByteArrayOutputStream();
                    ImageIO.write(bufferedBg, "png", baosBg);
                    byte[] bgImageBytes = baosBg.toByteArray();
                    PDImageXObject pdBgImage = PDImageXObject.createFromByteArray(document, bgImageBytes, "bgImage");
                    // Draw the background image to fill the entire page.
                    contentStream.drawImage(pdBgImage, 0, 0, pageWidth, pageHeight);
                }
            }

            // --- 2. Use a built-in font ---
            PDType1Font font = PDType1Font.TIMES_ITALIC;

            // --- 3. Draw Certificate Title and Student Info ---
            contentStream.beginText();
            contentStream.setFont(font, 24);
            contentStream.newLineAtOffset(150, 700);
            contentStream.showText("Certificate of Completion");
            contentStream.endText();

            contentStream.beginText();
            contentStream.setFont(font, 18);
            contentStream.newLineAtOffset(100, 650);
            contentStream.showText("This is to certify that");
            contentStream.endText();

            contentStream.beginText();
            contentStream.setFont(font, 22);
            contentStream.newLineAtOffset(100, 620);
            contentStream.showText(studentName);
            contentStream.endText();

            contentStream.beginText();
            contentStream.setFont(font, 18);
            contentStream.newLineAtOffset(100, 590);
            contentStream.showText("has successfully completed Grade " + grade);
            contentStream.endText();

            // --- 4. Draw Subjects & Grades Table ---
            // Print header above the table
            contentStream.beginText();
            contentStream.setFont(font, 16);
            contentStream.newLineAtOffset(100, 560);
            contentStream.showText("Subjects and Grades:");
            contentStream.endText();

            // Parse the subjectsInfo string into rows (expecting tab-separated columns)
            String[] subjectLines = subjectsInfo.split("\n");
            List<String[]> tableRows = new ArrayList<>();
            for (String line : subjectLines) {
                // Skip any separator lines (e.g. lines of dashes)
                if (line.trim().matches("[-]+")) {
                    continue;
                }
                String[] cells = line.split("\t");
                tableRows.add(cells);
            }

            // Define table parameters
            float tableX = 100;
            float tableY = 540; // starting Y position for the table
            float rowHeight = 20;
            float col1Width = 200;
            float col2Width = 100;
            float col3Width = 100;
            float tableWidth = col1Width + col2Width + col3Width;

            // Draw the cell texts
            for (int i = 0; i < tableRows.size(); i++) {
                float currentY = tableY - i * rowHeight;
                String[] cells = tableRows.get(i);
                float cellX = tableX;
                // Adjust text Y position (a bit above the bottom of the cell)
                float textY = currentY - rowHeight + 5;

                // First cell: Subject
                contentStream.beginText();
                contentStream.setFont(font, 14);
                contentStream.newLineAtOffset(cellX + 2, textY);
                contentStream.showText(cells.length > 0 ? cells[0] : "");
                contentStream.endText();

                // Second cell: Score
                cellX += col1Width;
                contentStream.beginText();
                contentStream.setFont(font, 14);
                contentStream.newLineAtOffset(cellX + 2, textY);
                contentStream.showText(cells.length > 1 ? cells[1] : "");
                contentStream.endText();

                // Third cell: Grade
                cellX += col2Width;
                contentStream.beginText();
                contentStream.setFont(font, 14);
                contentStream.newLineAtOffset(cellX + 2, textY);
                contentStream.showText(cells.length > 2 ? cells[2] : "");
                contentStream.endText();
            }

            // Draw table borders (horizontal and vertical lines)
            contentStream.setStrokingColor(0, 0, 0); // black
            // Horizontal lines
            for (int i = 0; i <= tableRows.size(); i++) {
                float y = tableY - i * rowHeight;
                contentStream.moveTo(tableX, y);
                contentStream.lineTo(tableX + tableWidth, y);
            }
            // Vertical lines
            contentStream.moveTo(tableX, tableY);
            contentStream.lineTo(tableX, tableY - tableRows.size() * rowHeight);
            contentStream.moveTo(tableX + col1Width, tableY);
            contentStream.lineTo(tableX + col1Width, tableY - tableRows.size() * rowHeight);
            contentStream.moveTo(tableX + col1Width + col2Width, tableY);
            contentStream.lineTo(tableX + col1Width + col2Width, tableY - tableRows.size() * rowHeight);
            contentStream.moveTo(tableX + tableWidth, tableY);
            contentStream.lineTo(tableX + tableWidth, tableY - tableRows.size() * rowHeight);
            contentStream.stroke();

            // --- 5. Draw Comments Section ---
            float commentsY = tableY - tableRows.size() * rowHeight - 40;
            contentStream.beginText();
            contentStream.setFont(font, 16);
            contentStream.newLineAtOffset(100, commentsY);
            contentStream.showText("Comments and Recommendations:");
            contentStream.endText();

            String[] commentLines = comments.split("\n");
            float commentStartY = commentsY - 20;
            for (String line : commentLines) {
                contentStream.beginText();
                contentStream.setFont(font, 14);
                contentStream.newLineAtOffset(100, commentStartY);
                contentStream.showText(line);
                contentStream.endText();
                commentStartY -= 20;
            }

            // --- 6. Add Student Image (if available) ---
            if (studentImage != null) {
                BufferedImage bufferedStudentImage = SwingFXUtils.fromFXImage(studentImage, null);
                ByteArrayOutputStream baosStudent = new ByteArrayOutputStream();
                ImageIO.write(bufferedStudentImage, "png", baosStudent);
                byte[] studentImageBytes = baosStudent.toByteArray();
                PDImageXObject pdStudentImage = PDImageXObject.createFromByteArray(document, studentImageBytes, "studentImage");
                // Draw the student image at the top-right corner
                contentStream.drawImage(pdStudentImage, 400, 600, 100, 100);
            }

            // --- 7. Add Teacher's Signature and Label ---
            if (signatureImage != null) {
                BufferedImage bufferedSignatureImage = SwingFXUtils.fromFXImage(signatureImage, null);
                ByteArrayOutputStream baosSignature = new ByteArrayOutputStream();
                ImageIO.write(bufferedSignatureImage, "png", baosSignature);
                byte[] signatureImageBytes = baosSignature.toByteArray();
                PDImageXObject pdSignatureImage = PDImageXObject.createFromByteArray(document, signatureImageBytes, "signatureImage");
                // Draw the teacher's signature at the bottom-left corner
                contentStream.drawImage(pdSignatureImage, 100, 100, 150, 50);
                // Add label beneath the signature
                contentStream.beginText();
                contentStream.setFont(font, 12);
                contentStream.newLineAtOffset(100, 90);
                contentStream.showText("Signature of the Teacher");
                contentStream.endText();
            }

            contentStream.close();

            // --- 8. Save and open the PDF ---
            String filePath = "Certificate_" + studentName.replace(" ", "_") + ".pdf";
            document.save(filePath);
            generatedFile = new File(filePath);

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(generatedFile);
            }
            System.out.println("Certificate generated successfully: " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return generatedFile;
    }
}
