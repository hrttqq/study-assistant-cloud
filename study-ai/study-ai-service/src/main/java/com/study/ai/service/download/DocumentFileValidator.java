package com.study.ai.service.download;

import com.study.ai.api.enums.DocumentTypeEnum;
import com.study.ai.service.worker.AiTaskExecutionException;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class DocumentFileValidator {

    public void validate(
            Path file,
            DocumentTypeEnum type) {

        try (InputStream input =
                     Files.newInputStream(file)) {

            byte[] header = input.readNBytes(8);

            if (type == DocumentTypeEnum.PDF) {

                if (header.length < 5
                        || header[0] != '%'
                        || header[1] != 'P'
                        || header[2] != 'D'
                        || header[3] != 'F'
                        || header[4] != '-') {

                    throw new AiTaskExecutionException(
                            "INVALID_PDF_FILE",
                            "文件内容与PDF格式不一致",
                            false);
                }

                return;
            }

            if (type == DocumentTypeEnum.DOCX) {

                // DOCX是ZIP容器
                if (header.length < 4
                        || header[0] != 'P'
                        || header[1] != 'K'
                        || header[2] != 3
                        || header[3] != 4) {

                    throw new AiTaskExecutionException(
                            "INVALID_DOCX_FILE",
                            "文件内容与DOCX格式不一致",
                            false);
                }
            }

        } catch (AiTaskExecutionException e) {

            throw e;

        } catch (Exception e) {

            throw new AiTaskExecutionException(
                    "FILE_VALIDATION_ERROR",
                    "文件格式校验失败",
                    false,
                    e);
        }
    }
}