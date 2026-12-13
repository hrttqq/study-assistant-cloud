package com.study.ai.service.parser;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 文档解析结果对象骨架，正文、页码等结果字段待补充。
 */
@Data
public class ParsedDocument {
    /**
     * 文档类型
     */
    private String documentType;

    /**
     * 解析器类型
     */
    private String parserType;

    /**
     * 解析器版本
     */
    private String parserVersion;

    /**
     * 文档页数
     */
    private Integer pageCount;

    /**
     * 总字符数
     */
    private Integer characterCount;

    /**
     * 完整正文
     */
    private String fullText;

    /**
     * 文档段落
     */
    private List<DocumentSegment> segments = new ArrayList<>();
}
