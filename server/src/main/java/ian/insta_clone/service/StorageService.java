package ian.insta_clone.service;

import ian.insta_clone.dto.response.PresignedUrlResponse;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Service
public class StorageService {

  private static final Map<String, String> CONTENT_TYPE_EXTENSIONS =
      Map.of(
          "image/jpeg", "jpg",
          "image/png", "png",
          "image/gif", "gif",
          "image/webp", "webp");

  private final S3Presigner presigner;
  private final String bucket;
  private final String publicUrl;
  private final int expirationSeconds;

  public StorageService(
      S3Presigner presigner,
      @Value("${r2.bucket}") String bucket,
      @Value("${r2.public-url}") String publicUrl,
      @Value("${r2.presigned-url-expiration}") int expirationSeconds) {
    this.presigner = presigner;
    this.bucket = bucket;
    this.publicUrl = publicUrl;
    this.expirationSeconds = expirationSeconds;
  }

  public PresignedUrlResponse generatePresignedUploadUrl(String contentType) {
    String extension = CONTENT_TYPE_EXTENSIONS.getOrDefault(contentType, "jpg");
    String key = "posts/" + UUID.randomUUID() + "." + extension;

    PutObjectRequest putRequest =
        PutObjectRequest.builder().bucket(bucket).key(key).contentType(contentType).build();

    PutObjectPresignRequest presignRequest =
        PutObjectPresignRequest.builder()
            .signatureDuration(Duration.ofSeconds(expirationSeconds))
            .putObjectRequest(putRequest)
            .build();

    String uploadUrl = presigner.presignPutObject(presignRequest).url().toString();

    return new PresignedUrlResponse(uploadUrl, key);
  }

  public String getPublicUrl(String key) {
    return publicUrl + "/" + key;
  }
}
