package com.study.ai.service.download;

import com.study.ai.service.config.AiProperties;
import com.study.ai.service.worker.AiTaskExecutionException;
import com.study.file.api.vo.StudyFileDownloadVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DocumentDownloadService {

    private final AiProperties properties;

    public Path download(
            StudyFileDownloadVO downloadVO,
            String extension) {

        if (downloadVO == null
                || downloadVO.getDownloadUrl() == null) {

            throw new AiTaskExecutionException(
                    "FILE_DOWNLOAD_URL_EMPTY",
                    "文件下载地址为空",
                    false);
        }

        HttpURLConnection connection = null;

        Path target = null;

        try {

            URI uri = URI.create(
                    downloadVO.getDownloadUrl());

            validateUri(uri);

            connection = (HttpURLConnection)
                    uri.toURL().openConnection();

            connection.setRequestMethod("GET");

            connection.setConnectTimeout(10000);
            connection.setReadTimeout(60000);

            connection.setInstanceFollowRedirects(false);

            connection.setRequestProperty(
                    "Accept",
                    "application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document");

            int status = connection.getResponseCode();

            if (status != 200) {

                boolean retryable =
                        status == 408
                                || status == 429
                                || status >= 500;

                throw new AiTaskExecutionException(
                        "FILE_DOWNLOAD_HTTP_" + status,
                        "文件下载失败，HTTP状态：" + status,
                        retryable);
            }

            long contentLength =
                    connection.getContentLengthLong();

            long maxSize = properties
                    .getDocument()
                    .getMaxFileSize();

            if (contentLength > maxSize) {

                throw new AiTaskExecutionException(
                        "FILE_TOO_LARGE",
                        "文件超过最大允许大小",
                        false);
            }

            Path directory = Path.of(
                    properties.getDocument().getTempDir());

            Files.createDirectories(directory);

            target = Files.createTempFile(
                    directory,
                    "study-ai-",
                    "." + extension.toLowerCase(Locale.ROOT));

            long total = 0;

            try (InputStream input =
                         connection.getInputStream();
                 OutputStream output =
                         Files.newOutputStream(target)) {

                byte[] buffer = new byte[8192];

                int length;

                while ((length = input.read(buffer)) != -1) {

                    total += length;

                    if (total > maxSize) {

                        throw new AiTaskExecutionException(
                                "FILE_TOO_LARGE",
                                "下载文件超过最大允许大小",
                                false);
                    }

                    output.write(buffer, 0, length);
                }
            }

            if (total == 0) {

                throw new AiTaskExecutionException(
                        "FILE_EMPTY",
                        "下载文件为空",
                        false);
            }

            return target;

        } catch (AiTaskExecutionException e) {

            deleteQuietly(target);

            throw e;

        } catch (Exception e) {

            deleteQuietly(target);

            throw new AiTaskExecutionException(
                    "FILE_DOWNLOAD_ERROR",
                    "文件下载过程中发生异常",
                    true,
                    e);

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void validateUri(URI uri) {

        String scheme = uri.getScheme();

        if (!"https".equalsIgnoreCase(scheme)
                && !"http".equalsIgnoreCase(scheme)) {

            throw new AiTaskExecutionException(
                    "INVALID_DOWNLOAD_SCHEME",
                    "不支持的下载协议",
                    false);
        }

        if (uri.getUserInfo() != null
                || uri.getHost() == null) {

            throw new AiTaskExecutionException(
                    "INVALID_DOWNLOAD_URL",
                    "文件下载地址不合法",
                    false);
        }

        String host = uri.getHost().toLowerCase(Locale.ROOT);

        boolean allowed = properties.getDocument()
                .getAllowedDownloadHosts()
                .stream()
                .map(value -> value.toLowerCase(Locale.ROOT))
                .anyMatch(host::equals);

        if (!allowed) {

            throw new AiTaskExecutionException(
                    "DOWNLOAD_HOST_NOT_ALLOWED",
                    "文件下载域名不在允许列表中",
                    false);
        }
    }

    private void deleteQuietly(Path path) {

        if (path == null) {
            return;
        }

        try {
            Files.deleteIfExists(path);
        } catch (Exception ignored) {
        }
    }
}