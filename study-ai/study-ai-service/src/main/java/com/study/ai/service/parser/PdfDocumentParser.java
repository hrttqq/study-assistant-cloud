package com.study.ai.service.parser;

import com.study.ai.api.enums.DocumentTypeEnum;
import com.study.ai.service.config.AiProperties;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * PDF 文档解析器骨架，尚未实现正文提取。
 */
@Component
@RequiredArgsConstructor
public class PdfDocumentParser implements DocumentParser {
    private static final String PARSER_VERSION = "3.0.3";

    private final AiProperties properties;

    @Override
    public DocumentTypeEnum supportType() {
        return DocumentTypeEnum.PDF;
    }

    @Override
    public ParsedDocument parse(Path filePath)
            throws Exception {

        if (!Files.isRegularFile(filePath)) {
            throw new IOException("PDF文件不存在");
        }

        try (PDDocument document = Loader.loadPDF(filePath.toFile())) {

            int pageCount = document.getNumberOfPages();

            if (pageCount <= 0) {
                throw new IOException("PDF没有有效页面");
            }

            if (pageCount > properties.getDocument().getMaxPages()) {

                throw new IOException("PDF页数超过限制，最大支持：" + properties.getDocument().getMaxPages());
            }

            PDFTextStripper stripper = new PDFTextStripper();

            ParsedDocument result = new ParsedDocument();

            result.setDocumentType("PDF");
            result.setParserType("PDFBOX");
            result.setParserVersion(PARSER_VERSION);
            result.setPageCount(pageCount);

            StringBuilder fullText = new StringBuilder();

            for (int page = 1; page <= pageCount; page++) {

                stripper.setStartPage(page);
                stripper.setEndPage(page);

                String pageText = stripper.getText(document);

                if (pageText == null || pageText.isBlank()) {
                    continue;
                }

                pageText = normalizeText(pageText);

                int startOffset = fullText.length();

                fullText.append(pageText).append("\n");

                int endOffset = fullText.length();

                DocumentSegment segment = new DocumentSegment();

                segment.setPageNumber(page);
                segment.setContent(pageText);
                segment.setStartOffset(startOffset);
                segment.setEndOffset(endOffset);

                result.getSegments().add(segment);
            }

            String content = fullText.toString();

            if (content.isBlank()) {

                throw new IOException("PDF未提取到有效文本，可能是扫描图片PDF，" + "当前版本暂不支持OCR");
            }

            result.setFullText(content);
            result.setCharacterCount(content.length());

            return result;
        }
    }

    private String normalizeText(String text) {

        return text.replace("\u0000", "")
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .strip();
    }
}
