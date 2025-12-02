package bouda.med.company.services.filemanagement;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.Deflater;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.Inflater;


import org.springframework.stereotype.Service;

import bouda.med.company.annotation.audit.AuditMethod;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for compressing and decompressing files for storage optimization.
 * Supports multiple compression algorithms: GZIP, DEFLATE, and BZIP2.
 */
@Service
@Slf4j
public class FileCompressionService {
    
    private static final int BUFFER_SIZE = 8192;
    private static final int COMPRESSION_LEVEL_BEST = Deflater.BEST_COMPRESSION;
    private static final int COMPRESSION_LEVEL_FAST = Deflater.BEST_SPEED;
    private static final int COMPRESSION_LEVEL_DEFAULT = Deflater.DEFAULT_COMPRESSION;
    
    /**
     * Compression algorithms supported by the service.
     */
    public enum CompressionAlgorithm {
        GZIP("GZIP", "gz"),
        DEFLATE("DEFLATE", "deflate"),
        NONE("NONE", "");
        
        private final String algorithmName;
        private final String fileExtension;
        
        CompressionAlgorithm(String algorithmName, String fileExtension) {
            this.algorithmName = algorithmName;
            this.fileExtension = fileExtension;
        }
        
        public String getAlgorithmName() {
            return algorithmName;
        }
        
        public String getFileExtension() {
            return fileExtension;
        }
    }
    
    /**
     * Compression levels for fine-tuning compression vs speed trade-off.
     */
    public enum CompressionLevel {
        FAST(COMPRESSION_LEVEL_FAST),
        DEFAULT(COMPRESSION_LEVEL_DEFAULT),
        BEST(COMPRESSION_LEVEL_BEST);
        
        private final int level;
        
        CompressionLevel(int level) {
            this.level = level;
        }
        
        public int getLevel() {
            return level;
        }
    }
    
    /**
     * Compresses content using the specified algorithm.
     * 
     * @param content The content to compress
     * @param algorithm The compression algorithm
     * @param level The compression level
     * @return CompressionResult containing compressed data and metadata
     */
    @AuditMethod(description = "Compress file content", includeParameters = false)
    public CompressionResult compressContent(byte[] content, CompressionAlgorithm algorithm, CompressionLevel level) {
        if (content == null || content.length == 0) {
            return CompressionResult.builder()
                    .success(false)
                    .errorMessage("Content cannot be null or empty")
                    .build();
        }
        
        if (algorithm == CompressionAlgorithm.NONE) {
            return CompressionResult.builder()
                    .compressedContent(content)
                    .algorithm(algorithm.getAlgorithmName())
                    .originalSize(content.length)
                    .compressedSize(content.length)
                    .compressionRatio(1.0)
                    .success(true)
                    .build();
        }
        
        try {
            byte[] compressedContent;
            
            switch (algorithm) {
                case GZIP:
                    compressedContent = compressWithGzip(content, level);
                    break;
                case DEFLATE:
                    compressedContent = compressWithDeflate(content, level);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported compression algorithm: " + algorithm);
            }
            
            double compressionRatio = (double) compressedContent.length / content.length;
            
            log.debug("Content compressed successfully. Original: {} bytes, Compressed: {} bytes, Ratio: {:.2f}%", 
                     content.length, compressedContent.length, compressionRatio * 100);
            
            return CompressionResult.builder()
                    .compressedContent(compressedContent)
                    .algorithm(algorithm.getAlgorithmName())
                    .originalSize(content.length)
                    .compressedSize(compressedContent.length)
                    .compressionRatio(compressionRatio)
                    .success(true)
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to compress content with algorithm: {}", algorithm, e);
            return CompressionResult.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }
    
    /**
     * Decompresses content using the specified algorithm.
     * 
     * @param compressedContent The compressed content
     * @param algorithm The compression algorithm used
     * @return DecompressionResult containing decompressed data
     */
    @AuditMethod(description = "Decompress file content", includeParameters = false)
    public DecompressionResult decompressContent(byte[] compressedContent, CompressionAlgorithm algorithm) {
        if (compressedContent == null || compressedContent.length == 0) {
            return DecompressionResult.builder()
                    .success(false)
                    .errorMessage("Compressed content cannot be null or empty")
                    .build();
        }
        
        if (algorithm == CompressionAlgorithm.NONE) {
            return DecompressionResult.builder()
                    .decompressedContent(compressedContent)
                    .success(true)
                    .build();
        }
        
        try {
            byte[] decompressedContent;
            
            switch (algorithm) {
                case GZIP:
                    decompressedContent = decompressWithGzip(compressedContent);
                    break;
                case DEFLATE:
                    decompressedContent = decompressWithDeflate(compressedContent);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported compression algorithm: " + algorithm);
            }
            
            log.debug("Content decompressed successfully. Compressed: {} bytes, Decompressed: {} bytes", 
                     compressedContent.length, decompressedContent.length);
            
            return DecompressionResult.builder()
                    .decompressedContent(decompressedContent)
                    .success(true)
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to decompress content with algorithm: {}", algorithm, e);
            return DecompressionResult.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }
    
    /**
     * Compresses content using GZIP algorithm.
     */
    private byte[] compressWithGzip(byte[] content, CompressionLevel level) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             GZIPOutputStream gzipOut = new GZIPOutputStream(baos) {{
                 def.setLevel(level.getLevel());
             }}) {
            
            gzipOut.write(content);
            gzipOut.finish();
            return baos.toByteArray();
        }
    }
    
    /**
     * Decompresses content using GZIP algorithm.
     */
    private byte[] decompressWithGzip(byte[] compressedContent) throws IOException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressedContent);
             GZIPInputStream gzipIn = new GZIPInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = gzipIn.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            return baos.toByteArray();
        }
    }
    
    /**
     * Compresses content using DEFLATE algorithm.
     */
    private byte[] compressWithDeflate(byte[] content, CompressionLevel level) throws IOException {
        Deflater deflater = new Deflater(level.getLevel());
        deflater.setInput(content);
        deflater.finish();
        
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[BUFFER_SIZE];
            while (!deflater.finished()) {
                int count = deflater.deflate(buffer);
                baos.write(buffer, 0, count);
            }
            deflater.end();
            return baos.toByteArray();
        }
    }
    
    /**
     * Decompresses content using DEFLATE algorithm.
     */
    private byte[] decompressWithDeflate(byte[] compressedContent) throws IOException {
        Inflater inflater = new Inflater();
        inflater.setInput(compressedContent);
        
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[BUFFER_SIZE];
            while (!inflater.finished()) {
                int count = inflater.inflate(buffer);
                baos.write(buffer, 0, count);
            }
            inflater.end();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IOException("Failed to decompress with DEFLATE", e);
        }
    }
    

    /**
     * Automatically selects the best compression algorithm for the given content.
     * 
     * @param content The content to analyze
     * @return The recommended compression algorithm
     */
    @AuditMethod(description = "Select optimal compression algorithm")
    public CompressionAlgorithm selectOptimalAlgorithm(byte[] content) {
        if (content == null || content.length == 0) {
            return CompressionAlgorithm.NONE;
        }
        
        // For small files, compression overhead might not be worth it
        if (content.length < 1024) {
            return CompressionAlgorithm.NONE;
        }
        
        // For text-like content, GZIP usually works well
        if (isTextLikeContent(content)) {
            return CompressionAlgorithm.GZIP;
        }
        
        // For binary content, try DEFLATE first as it's faster
        return CompressionAlgorithm.DEFLATE;
    }
    
    /**
     * Checks if content appears to be text-like (high compression potential).
     */
    private boolean isTextLikeContent(byte[] content) {
        int textChars = 0;
        int sampleSize = Math.min(content.length, 1000);
        
        for (int i = 0; i < sampleSize; i++) {
            byte b = content[i];
            if ((b >= 32 && b <= 126) || b == 9 || b == 10 || b == 13) {
                textChars++;
            }
        }
        
        return (double) textChars / sampleSize > 0.7;
    }
    
    /**
     * Validates that compressed content can be decompressed correctly.
     * 
     * @param originalContent The original content
     * @param compressedContent The compressed content
     * @param algorithm The algorithm used
     * @return true if validation passes
     */
    public boolean validateCompression(byte[] originalContent, byte[] compressedContent, CompressionAlgorithm algorithm) {
        try {
            DecompressionResult result = decompressContent(compressedContent, algorithm);
            if (!result.isSuccess()) {
                return false;
            }
            
            byte[] decompressed = result.getDecompressedContent();
            return java.util.Arrays.equals(originalContent, decompressed);
            
        } catch (Exception e) {
            log.warn("Compression validation failed", e);
            return false;
        }
    }
    
    /**
     * Result class for compression operations.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class CompressionResult {
        private byte[] compressedContent;
        private String algorithm;
        private int originalSize;
        private int compressedSize;
        private double compressionRatio;
        private boolean success;
        private String errorMessage;
    }
    
    /**
     * Result class for decompression operations.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class DecompressionResult {
        private byte[] decompressedContent;
        private boolean success;
        private String errorMessage;
    }
}