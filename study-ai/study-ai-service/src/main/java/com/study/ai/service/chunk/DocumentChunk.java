package com.study.ai.service.chunk;

import lombok.Data;

@Data
public class DocumentChunk {

    private Integer chunkIndex;

    private String sectionTitle;

    private String chapterPath;

    private String content;

    private String contentHash;

    private Integer startPage;

    private Integer endPage;

    private Integer startOffset;

    private Integer endOffset;

    private Integer characterCount;

    private Integer tokenEstimate;
}