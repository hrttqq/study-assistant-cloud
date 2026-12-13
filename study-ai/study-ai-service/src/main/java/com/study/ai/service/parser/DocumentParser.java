package com.study.ai.service.parser;

import com.study.ai.api.enums.DocumentTypeEnum;
import java.nio.file.Path;

/**
 * 文档解析接口骨架，后续用于定义文档正文提取契约。
 */
public interface DocumentParser {
    /**
     * 支持的文档类型
     */
    DocumentTypeEnum supportType();

    /**
     * 解析文档
     */
    ParsedDocument parse(Path filePath) throws Exception;
}
