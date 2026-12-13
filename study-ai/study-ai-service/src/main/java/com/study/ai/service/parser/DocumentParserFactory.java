package com.study.ai.service.parser;

import com.study.ai.api.enums.DocumentTypeEnum;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class DocumentParserFactory {

    private final Map<DocumentTypeEnum, DocumentParser> parserMap = new EnumMap<>(DocumentTypeEnum.class);

    public DocumentParserFactory(List<DocumentParser> parsers) {

        for (DocumentParser parser : parsers) {

            DocumentTypeEnum type = parser.supportType();

            if (parserMap.putIfAbsent(type, parser) != null) {
                throw new IllegalStateException("重复注册文档解析器：" + type);
            }
        }
    }

    public DocumentParser getParser(DocumentTypeEnum type) {

        DocumentParser parser = parserMap.get(type);

        if (parser == null) {
            throw new IllegalArgumentException("不支持的文档类型：" + type);
        }

        return parser;
    }
}