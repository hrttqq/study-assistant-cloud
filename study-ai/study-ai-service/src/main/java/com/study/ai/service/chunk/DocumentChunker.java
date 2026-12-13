package com.study.ai.service.chunk;

import com.study.ai.service.parser.ParsedDocument;

import java.util.List;

/**
 * 文档分块接口骨架，后续用于定义正文切分契约。
 */
public interface DocumentChunker {

    List<DocumentChunk> chunk(ParsedDocument document);

}
