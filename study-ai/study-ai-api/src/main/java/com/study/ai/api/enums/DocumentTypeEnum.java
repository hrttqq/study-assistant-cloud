package com.study.ai.api.enums;

import java.util.Locale;

public enum DocumentTypeEnum {

    PDF,

    DOCX;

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
