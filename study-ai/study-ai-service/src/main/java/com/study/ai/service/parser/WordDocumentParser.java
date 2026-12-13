package com.study.ai.service.parser;

import com.study.ai.api.enums.DocumentTypeEnum;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
@RequiredArgsConstructor
public class WordDocumentParser implements DocumentParser {

    private static final String PARSER_VERSION = "5.3.0";

    @Override
    public DocumentTypeEnum supportType() {
        return DocumentTypeEnum.DOCX;
    }

    @Override
    public ParsedDocument parse(Path filePath)
            throws Exception {

        if (!Files.isRegularFile(filePath)) {
            throw new IllegalArgumentException(
                    "DOCX文件不存在");
        }

        ParsedDocument result =
                new ParsedDocument();

        result.setDocumentType("DOCX");
        result.setParserType("APACHE_POI");
        result.setParserVersion(PARSER_VERSION);

        StringBuilder fullText =
                new StringBuilder();

        String currentSection = null;

        try (InputStream inputStream =
                     Files.newInputStream(filePath);
             XWPFDocument document =
                     new XWPFDocument(inputStream)) {

            for (IBodyElement element :
                    document.getBodyElements()) {

                if (element instanceof XWPFParagraph paragraph) {

                    String text = paragraph.getText();

                    if (text == null || text.isBlank()) {
                        continue;
                    }

                    text = normalizeText(text);

                    String style = paragraph.getStyle();

                    if (style != null
                            && style.toLowerCase()
                            .startsWith("heading")) {

                        currentSection = text;
                    }

                    appendSegment(
                            result,
                            fullText,
                            text,
                            currentSection);
                }

                if (element instanceof XWPFTable table) {

                    for (XWPFTableRow row :
                            table.getRows()) {

                        StringBuilder rowText =
                                new StringBuilder();

                        for (XWPFTableCell cell :
                                row.getTableCells()) {

                            if (!rowText.isEmpty()) {
                                rowText.append(" | ");
                            }

                            rowText.append(cell.getText());
                        }

                        if (!rowText.isEmpty()) {

                            appendSegment(
                                    result,
                                    fullText,
                                    rowText.toString(),
                                    currentSection);
                        }
                    }
                }
            }
        }

        if (fullText.isEmpty()) {

            throw new IllegalArgumentException(
                    "DOCX文件未提取到有效文本");
        }

        result.setFullText(fullText.toString());
        result.setCharacterCount(fullText.length());

        // DOCX没有可靠的固定页码信息
        result.setPageCount(null);

        return result;
    }

    private void appendSegment(
            ParsedDocument result,
            StringBuilder fullText,
            String content,
            String sectionTitle) {

        int startOffset = fullText.length();

        fullText.append(content).append("\n");

        int endOffset = fullText.length();

        DocumentSegment segment =
                new DocumentSegment();

        segment.setContent(content);
        segment.setSectionTitle(sectionTitle);
        segment.setChapterPath(sectionTitle);
        segment.setStartOffset(startOffset);
        segment.setEndOffset(endOffset);

        result.getSegments().add(segment);
    }

    private String normalizeText(String text) {

        return text
                .replace("\u0000", "")
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .strip();
    }
}