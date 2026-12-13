package com.study.ai.service.parser;

import lombok.Data;

/**
 *
 */
@Data
public class DocumentSegment {

    /**
     * 页码，DOCX无法可靠确定时为null
     */
    private Integer pageNumber;

    /**
     * 章节标题
     */
    private String sectionTitle;

    /**
     * 章节路径
     */
    private String chapterPath;

    /**
     * 段落正文
     */
    private String content;

    /**
     * 在完整正文中的起始偏移量
     */
    private Integer startOffset;

    /**
     * 在完整正文中的结束偏移量
     */
    private Integer endOffset;
}