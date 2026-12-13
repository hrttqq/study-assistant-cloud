package com.study.ai.api.enums;

import java.util.Locale;

/**
 * 支持的文档格式，目前包括 PDF 和 DOCX。
 */
public enum DocumentTypeEnum {

    /**
     * PDF 文档。
     */
    PDF,

    /**
     * Word DOCX 文档，不包含旧版 DOC 格式。
     */
    DOCX;

    /**
     * 根据文件扩展名识别文档格式，支持可选前导点且不区分大小写。
     *
     * @param extension 文件扩展名，例如 pdf、.PDF 或 docx
     * @return 对应的文档格式
     * @throws IllegalArgumentException 扩展名为空或不是 PDF、DOCX
     */
    public static DocumentTypeEnum fromExtension(
            String extension) {

        if (extension == null || extension.isBlank()) {
            throw new IllegalArgumentException(
                    "文件扩展名不能为空");
        }

        String value = extension
                .replaceFirst("^\\.", "")
                .toUpperCase(Locale.ROOT);

        return switch (value) {
            case "PDF" -> PDF;
            case "DOCX" -> DOCX;
            default -> throw new IllegalArgumentException(
                    "暂不支持的文件类型：" + extension);
        };
    }
}
