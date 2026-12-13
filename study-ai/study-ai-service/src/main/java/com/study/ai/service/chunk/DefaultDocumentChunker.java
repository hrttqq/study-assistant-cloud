package com.study.ai.service.chunk;

import com.study.ai.service.config.AiProperties;
import com.study.ai.service.parser.DocumentSegment;
import com.study.ai.service.parser.ParsedDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * 默认文档分块器骨架，尚未实现文本切分逻辑。
 */
@Component
@RequiredArgsConstructor
public class DefaultDocumentChunker implements DocumentChunker {

    private final AiProperties properties;

    @Override
    public List<DocumentChunk> chunk(ParsedDocument document) {

        List<DocumentChunk> result = new ArrayList<>();

        if (document == null || document.getSegments() == null) {
            return result;
        }

        int maxSize = properties.getDocument().getChunkSize();

        int overlap = properties.getDocument().getChunkOverlap();

        if (maxSize <= 0
                || overlap < 0
                || overlap >= maxSize) {

            throw new IllegalArgumentException("文档分块参数配置不正确");
        }

        String fullText = document.getFullText();

        if (fullText == null || fullText.isBlank()) {
            return result;
        }

        int start = 0;
        int index = 0;

        while (start < fullText.length()) {

            int end = Math.min(start + maxSize, fullText.length());

            if (end < fullText.length()) {
                end = findBoundary(fullText, start, end);
            }

            if (end <= start) {
                end = Math.min(start + maxSize, fullText.length());
            }

            String content = fullText.substring(start, end);

            if (!content.isBlank()) {

                DocumentChunk chunk =
                        buildChunk(
                                document,
                                index++,
                                content,
                                start,
                                end
                        );

                result.add(chunk);
            }

            if (end >= fullText.length()) {
                break;
            }

            start = Math.max(start + 1, end - overlap);
        }

        return result;
    }

    private int findBoundary(String text, int start, int end) {

        // 至少保留70%的目标长度
        int minimum = start + (end - start) * 7 / 10;

        for (int i = end - 1; i >= minimum; i--) {

            char c = text.charAt(i);

            if (c == '\n' || c == '。' || c == '！' || c == '？' || c == '；' || c == ' ') {
                return i + 1;
            }
        }

        return end;
    }

    private DocumentChunk buildChunk(ParsedDocument document, int index, String content, int start, int end) {

        DocumentChunk chunk = new DocumentChunk();

        chunk.setChunkIndex(index);
        chunk.setContent(content);
        chunk.setStartOffset(start);
        chunk.setEndOffset(end);
        chunk.setCharacterCount(content.length());

        // 中文场景先使用字符数估算，
        // 接入模型后再按实际Tokenizer调整。
        chunk.setTokenEstimate(Math.max(1, content.length()));

        chunk.setContentHash(
                sha256(content));

        DocumentSegment first = null;
        DocumentSegment last = null;

        for (DocumentSegment segment : document.getSegments()) {

            if (segment.getStartOffset() == null || segment.getEndOffset() == null) {
                continue;
            }

            boolean intersects = segment.getEndOffset() > start && segment.getStartOffset() < end;

            if (!intersects) {
                continue;
            }

            if (first == null) {
                first = segment;
            }

            last = segment;

            if (segment.getSectionTitle() != null) {
                chunk.setSectionTitle(segment.getSectionTitle());

                chunk.setChapterPath(segment.getChapterPath());
            }
        }

        if (first != null) {
            chunk.setStartPage(first.getPageNumber());
        }

        if (last != null) {
            chunk.setEndPage(last.getPageNumber());
        }

        return chunk;
    }

    private String sha256(String content) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] bytes = digest.digest(content.getBytes(StandardCharsets.UTF_8));

            StringBuilder builder = new StringBuilder();

            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }

            return builder.toString();

        } catch (Exception e) {

            throw new IllegalStateException("计算文本SHA256失败", e);
        }
    }
}
