package media.util;


import media.properties.S3Properties;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.AbortMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.CompleteMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.CompletedPart;
import software.amazon.awssdk.services.s3.model.CreateMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.ListMultipartUploadsRequest;
import software.amazon.awssdk.services.s3.model.ListPartsRequest;
import software.amazon.awssdk.services.s3.model.ListPartsResponse;
import software.amazon.awssdk.services.s3.model.MultipartUpload;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.NoSuchUploadException;
import software.amazon.awssdk.services.s3.model.Part;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.InputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class S3Util {

    private final S3Properties s3Properties;
    private final S3Client s3Client;

    public S3Util(S3Properties s3Properties) {
        this.s3Properties = s3Properties;
        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(s3Properties.getEndpoint()))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(
                        s3Properties.getAccessKeyId(), s3Properties.getAccessKeySecret())))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
    }

    /**
     * @param fileLength 流长度，S3 协议要求上传前必须已知大小
     * @return 文件访问地址
     */
    public String uploadFile(String objectName, InputStream inputStream, long fileLength, String fileType) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(objectName)
                .contentType(fileType)
                .build();
        try {
            s3Client.putObject(request, RequestBody.fromInputStream(inputStream, fileLength));
        } catch (SdkException e) {
            throw new IllegalStateException("minio文件上传失败: " + objectName, e);
        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(s3Properties.getEndpoint().replaceAll("/+$", ""))
                .append("/")
                .append(s3Properties.getBucketName())
                .append("/")
                .append(objectName);
        return stringBuilder.toString();
    }

    /**
     * 判断对象是否存在，只请求元数据，不下载文件内容。
     * 网络异常等情况直接抛出，避免误判为文件不存在而重复上传
     */
    public boolean fileExists(String objectName) {
        HeadObjectRequest request = HeadObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(objectName)
                .build();
        try {
            s3Client.headObject(request);
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                return false;
            }
            throw new IllegalStateException("minio文件状态检查失败: " + objectName, e);
        } catch (SdkException e) {
            throw new IllegalStateException("minio文件状态检查失败: " + objectName, e);
        }
    }

    /**
     * 获取对象流，调用方负责关闭
     */
    public ResponseInputStream<GetObjectResponse> getObject(String objectName) {
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(objectName)
                .build();
        try {
            return s3Client.getObject(request);
        } catch (SdkException e) {
            throw new IllegalStateException("S3 文件下载失败: " + objectName, e);
        }
    }

    /**
     * 获取对象大小，对象不存在时返回 -1
     */
    public long getObjectSize(String objectName) {
        HeadObjectRequest request = HeadObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(objectName)
                .build();
        try {
            return s3Client.headObject(request).contentLength();
        } catch (NoSuchKeyException e) {
            return -1;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                return -1;
            }
            throw new IllegalStateException("minio文件状态检查失败: " + objectName, e);
        } catch (SdkException e) {
            throw new IllegalStateException("minio文件状态检查失败: " + objectName, e);
        }
    }

    /**
     * 删除对象
     */
    public void deleteObject(String objectName) {
        DeleteObjectRequest request = DeleteObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(objectName)
                .build();
        try {
            s3Client.deleteObject(request);
        } catch (SdkException e) {
            throw new IllegalStateException("minio文件删除失败: " + objectName, e);
        }
    }

    /**
     * 查询该对象是否有正在进行中的分片上传，返回最近一次创建的 uploadId，没有则返回 null
     */
    public String findUploadId(String objectName) {
        ListMultipartUploadsRequest request = ListMultipartUploadsRequest.builder()
                .bucket(s3Properties.getBucketName())
                .prefix(objectName)
                .build();
        try {
            List<MultipartUpload> uploads = s3Client.listMultipartUploads(request).uploads();
            if (uploads == null) {
                return null;
            }
            return uploads.stream()
                    .filter(upload -> objectName.equals(upload.key()))
                    .max(Comparator.comparing(MultipartUpload::initiated))
                    .map(MultipartUpload::uploadId)
                    .orElse(null);
        } catch (SdkException e) {
            throw new IllegalStateException("查询进行中的分片上传失败: " + objectName, e);
        }
    }

    /**
     * 分片上传，返回本次上传的 uploadId
     */
    public String initMultipartUpload(String objectName, String contentType) {
        CreateMultipartUploadRequest request = CreateMultipartUploadRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(objectName)
                .contentType(contentType)
                .build();
        try {
            return s3Client.createMultipartUpload(request).uploadId();
        } catch (SdkException e) {
            throw new IllegalStateException("初始化分片上传失败: " + objectName, e);
        }
    }

    public List<Part> listParts(String objectName, String uploadId) {
        List<Part> parts = new ArrayList<>();
        Integer marker = null;
        while (true) {
            ListPartsRequest.Builder requestBuilder = ListPartsRequest.builder()
                    .bucket(s3Properties.getBucketName())
                    .key(objectName)
                    .uploadId(uploadId);
            if (marker != null) {
                requestBuilder.partNumberMarker(marker);
            }
            ListPartsResponse response;
            try {
                response = s3Client.listParts(requestBuilder.build());
            } catch (NoSuchUploadException e) {
                throw new IllegalStateException("分片上传任务不存在或已过期: " + uploadId, e);
            } catch (SdkException e) {
                throw new IllegalStateException("查询分片失败: " + objectName, e);
            }
            if (response.parts() != null) {
                parts.addAll(response.parts());
            }
            if (!Boolean.TRUE.equals(response.isTruncated())) {
                break;
            }
            marker = response.nextPartNumberMarker();
        }
        parts.sort(Comparator.comparingInt(Part::partNumber));
        return parts;
    }

    /**
     * 合并分片，MinIO 内部组装成最终对象
     */
    public void merageMultipartUpload(String objectName, String uploadId, List<Part> parts) {
        List<CompletedPart> completedParts = parts.stream()
                .sorted(Comparator.comparingInt(Part::partNumber))
                .map(part -> CompletedPart.builder()
                        .partNumber(part.partNumber())
                        .eTag(part.eTag())
                        .build())
                .toList();
        CompleteMultipartUploadRequest request = CompleteMultipartUploadRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(objectName)
                .uploadId(uploadId)
                .multipartUpload(builder -> builder.parts(completedParts))
                .build();
        try {
            s3Client.completeMultipartUpload(request);
        } catch (SdkException e) {
            throw new IllegalStateException("合并分片失败: " + objectName, e);
        }
    }

    /**
     * 取消分片上传并清理已上传的分片
     */
    public void abortMultipartUpload(String objectName, String uploadId) {
        AbortMultipartUploadRequest request = AbortMultipartUploadRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(objectName)
                .uploadId(uploadId)
                .build();
        try {
            s3Client.abortMultipartUpload(request);
        } catch (SdkException e) {
            throw new IllegalStateException("取消分片上传失败: " + objectName, e);
        }
    }
}
