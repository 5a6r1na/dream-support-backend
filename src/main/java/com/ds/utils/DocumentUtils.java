package com.ds.utils;

import org.apache.poi.xwpf.usermodel.XWPFDocument;  // For .docx files (OOXML)
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;


import com.ds.dao.entity.CaseEntity;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DocumentUtils {

    /**
     * [METHOD]: loadTemplate() load a template (.docx) from the filesystem
     * and return as an XWPFDocument object.
     * */
    public static XWPFDocument loadTemplate(String baseTemplatePath) throws IOException {
        // [STEP]: Create File object with the path to the template file, with .docx extension.
        File templateFile = new File(baseTemplatePath + ".docx");

        // [CASE]: If the file does NOT exist, throw error message.
        if (!templateFile.exists()) {
            throw new IOException("Template file not found.");
        }

        // [STEP]: Open template file as a FileInputStream and pass to the XWPFDocument constructor.
        try (FileInputStream fis = new FileInputStream(templateFile)) {
            return new XWPFDocument(fis);
        } catch (IOException e) {
            throw new IOException("Error when loading template.", e);
        }
    }


    /**
     * [METHOD]: saveTemplate() save the modified application (XWPFDocument) to designated output path.
     * */
    public static void saveTemplate(XWPFDocument document, String outputPath) throws IOException {
        // [STEP]: Writes the XWPFDocument content to the file output stream
        try (FileOutputStream fos = new FileOutputStream(outputPath)) {
            // [STEP]: Writes the XWPFDocument content to the file output stream
            document.write(fos);
        } catch (IOException e) {
            throw new IOException("Error saving modified application.", e);
        }
    }


    /**
     * [METHOD]: updateTemplate() maps the case profile fields to the template placeholders,
     * and returns the updated application form.
     * */
    public static XWPFDocument updateTemplate(XWPFDocument document, CaseEntity caseEntity) {
        // [STEP]: Keep the original template in case of error.
        XWPFDocument originalTemplate = document;

        try{
            // [STEP]: Calls HELPER method to Convert CaseEntity fields to placeholder map
            Map<String, String> placeholders = mapCaseEntityToPlaceholders(caseEntity);

            // [STEP]: Calls HELPER method to Replace placeholders in paragraphs with corresponding case profile data
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                replacePlaceholdersInParagraph(paragraph, placeholders);
            }

            // [STEP]: Calls HELPER method to Replace placeholders in table cells with corresponding case profile data
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph paragraph : cell.getParagraphs()) {
                            replacePlaceholdersInParagraph(paragraph, placeholders);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error updating template: " + e.getMessage());
            // [STEP]: Return the original template with unmodified placeholders
            return originalTemplate;
        }
        // [STEP]: Return the filled application
        return document;
    }


    /**
     * [HELPER]: mapCaseEntityToPlaceholders() creates the CaseEntity and Placeholders pair map.
     * */
    private static Map<String, String> mapCaseEntityToPlaceholders(CaseEntity caseEntity) {
        // [STEP]: Initialize an empty map to store the placeholders and their corresponding values
        Map<String, String> placeholders = new HashMap<>();

        // [STEP]: Retrieve all declared fields of the CaseEntity class
        Field[] fields = caseEntity.getClass().getDeclaredFields();

        // [STEP]: Loop through each field in the CaseEntity class
        for (Field field : fields) {
            try {
                // [STEP]: Make the field accessible even if it's private or protected
                field.setAccessible(true);

                // [STEP]: Get field name and
                String fieldName = field.getName();
                // [STEP]: Get value from caseEntity instance
                Object fieldValue = field.get(caseEntity);

                // [STEP]: Create a placeholder for the field in the format {{fieldName}}
                String placeholder = "{{" + fieldName + "}}";

                // [CASE]: If the field value is NOT null, map placeholder to the field value
                // [CASE]: If the value is null, use an empty string
                placeholders.put(placeholder, fieldValue != null ? fieldValue.toString() : "");

            } catch (IllegalAccessException e) {
                // [ERROR]: When field is NOT accessible.
                e.printStackTrace();
            }
        }

        // [DEBUG]: Print debug info
//        System.out.println("Mapped placeholders: " + placeholders);

        // [STEP]: Return the map of placeholder and corresponding values
        return placeholders;
    }


    /**
     * [HELPER]: replacePlaceholdersInParagraph() replaces placeholders with new values.
     * */
    private static void replacePlaceholdersInParagraph(XWPFParagraph paragraph, Map<String, String> placeholders) {
        try {
            // [STEP]: Retrieve the list of text chunks within the paragraph
            List<XWPFRun> runs = paragraph.getRuns();

            // [CASE]: Check if the paragraph contains any runs (segment of text)
            if (runs != null && !runs.isEmpty()) {
                // [STEP]: Build the full text from all the runs in the paragraph
                StringBuilder fullText = new StringBuilder();
                for (XWPFRun run : runs) {
                    // [CASE]: If the run is NOT null, append each run's text to the full text
                    // [CASE]: If the run is null, append an empty string ""
                    fullText.append(run.getText(0) != null ? run.getText(0) : "");
                }

                // [STEP]: Convert the full text into a string for replacement operation
                String text = fullText.toString();

                // [STEP]: Loop through all the placeholders and replace them with the corresponding values
                for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                    String placeholder = entry.getKey();
                    String replacement = entry.getValue();
                    text = text.replace(placeholder, replacement);
                }

                // [STEP]: Clear text segment in all runs
                for (XWPFRun run : runs) {
                    run.setText("", 0);
                }

                // [STEP]; Set the updated full text back into the first run
                runs.get(0).setText(text);
            }
        } catch (Exception e) {
            System.err.println("Error replacing placeholders in paragraph: " + e.getMessage());
        }
    }







    // Method to map CaseEntity fields to placeholder format
//    private static Map<String, String> mapCaseEntityToPlaceholders(CaseEntity caseEntity) {
//        Map<String, String> placeholders = new HashMap<>();
//        placeholders.put("{{fullName}}", caseEntity.getFullName());
//
//
//        // Print debug info
//        System.out.println("Mapped placeholders: " + placeholders);
//
//        return placeholders;
//    }
}
