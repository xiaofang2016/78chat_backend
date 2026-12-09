package com.bx.implatform.util;

import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;

@Slf4j
public final class ImageUtil {

    //以下是常量,按照阿里代码开发规范,不允许代码中出现魔法值
    private static final Integer ZERO = 0;
    private static final Integer ONE_ZERO_TWO_FOUR = 1024;
    private static final Integer NINE_ZERO_ZERO = 900;
    private static final Integer THREE_TWO_SEVEN_FIVE = 3275;
    private static final Integer TWO_ZERO_FOUR_SEVEN = 2047;
    private static final Double ZERO_EIGHT_FIVE = 0.85;
    private static final Double ZERO_SIX = 0.6;
    private static final Double ZERO_FOUR_FOUR = 0.44;
    private static final Double ZERO_FOUR = 0.4;

    /**
     * 认图片类型。文件名没有后缀时看文件头和 Content-Type，粘贴的 PNG 也能过。
     *
     * @return png、jpg、gif、webp、bmp，认不出时返回 null
     */
    public static String imageExtension(String fileName, String contentType, byte[] data) {
        String sniffed = sniffExtension(data);
        if (sniffed != null) {
            return sniffed;
        }
        String named = namedExtension(fileName);
        if (named != null) {
            return named;
        }
        return contentTypeExtension(contentType);
    }

    public static String contentTypeFor(String extension, String provided) {
        if (provided != null) {
            String lower = provided.toLowerCase(Locale.ROOT);
            int semi = lower.indexOf(';');
            if (semi >= 0) {
                lower = lower.substring(0, semi).trim();
            }
            if (lower.startsWith("image/") && !"image/octet-stream".equals(lower)) {
                return lower;
            }
        }
        if (extension == null) {
            return "application/octet-stream";
        }
        return switch (extension) {
            case "jpg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "webp" -> "image/webp";
            case "bmp" -> "image/bmp";
            default -> "application/octet-stream";
        };
    }

    private static String sniffExtension(byte[] data) {
        if (data == null || data.length < 12) {
            return null;
        }
        if ((data[0] & 0xff) == 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G') {
            return "png";
        }
        if ((data[0] & 0xff) == 0xff && (data[1] & 0xff) == 0xd8 && (data[2] & 0xff) == 0xff) {
            return "jpg";
        }
        if (data[0] == 'G' && data[1] == 'I' && data[2] == 'F') {
            return "gif";
        }
        if (data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
            && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P') {
            return "webp";
        }
        if (data[0] == 'B' && data[1] == 'M') {
            return "bmp";
        }
        return null;
    }

    private static String namedExtension(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        int slash = Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\'));
        String base = slash >= 0 ? fileName.substring(slash + 1) : fileName;
        int dot = base.lastIndexOf('.');
        if (dot < 0 || dot == base.length() - 1) {
            return null;
        }
        String ext = base.substring(dot + 1).trim().toLowerCase(Locale.ROOT);
        if ("jpeg".equals(ext)) {
            return "jpg";
        }
        if ("png".equals(ext) || "jpg".equals(ext) || "gif".equals(ext) || "webp".equals(ext) || "bmp".equals(ext)) {
            return ext;
        }
        return null;
    }

    private static String contentTypeExtension(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return null;
        }
        String lower = contentType.toLowerCase(Locale.ROOT);
        int semi = lower.indexOf(';');
        if (semi >= 0) {
            lower = lower.substring(0, semi).trim();
        }
        return switch (lower) {
            case "image/png", "image/x-png", "image/apng" -> "png";
            case "image/jpeg", "image/jpg", "image/pjpeg" -> "jpg";
            case "image/gif" -> "gif";
            case "image/webp" -> "webp";
            case "image/bmp", "image/x-ms-bmp" -> "bmp";
            default -> null;
        };
    }

    /**
     * 宽高。整图解码失败时改读文件头，带色彩描述的 PNG 仍能上传。
     *
     * @return [width, height]，认不出时返回 null
     */
    public static int[] readSize(byte[] data) {
        int[] decoded = decodeSize(data);
        if (decoded != null) {
            return decoded;
        }
        return headerSize(data);
    }

    private static int[] decodeSize(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(data));
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) {
                return null;
            }
            return new int[] {image.getWidth(), image.getHeight()};
        } catch (IOException ex) {
            log.warn("图片像素解码失败，改读文件头: {}", ex.getMessage());
            return null;
        }
    }

    private static int[] headerSize(byte[] data) {
        if (data == null || data.length < 10) {
            return null;
        }
        int[] png = pngSize(data);
        if (png != null) {
            return png;
        }
        int[] jpeg = jpegSize(data);
        if (jpeg != null) {
            return jpeg;
        }
        int[] gif = gifSize(data);
        if (gif != null) {
            return gif;
        }
        return webpSize(data);
    }

    private static int[] pngSize(byte[] data) {
        if (data.length < 24 || (data[0] & 0xff) != 0x89 || data[1] != 'P' || data[2] != 'N' || data[3] != 'G') {
            return null;
        }
        if (data[12] != 'I' || data[13] != 'H' || data[14] != 'D' || data[15] != 'R') {
            return null;
        }
        return positive(int32(data, 16), int32(data, 20));
    }

    private static int[] jpegSize(byte[] data) {
        if ((data[0] & 0xff) != 0xff || (data[1] & 0xff) != 0xd8) {
            return null;
        }
        int i = 2;
        while (i + 8 < data.length) {
            if ((data[i] & 0xff) != 0xff) {
                return null;
            }
            int marker = data[i + 1] & 0xff;
            if (marker == 0xd8 || marker == 0x01) {
                i += 2;
                continue;
            }
            if (marker == 0xd9) {
                return null;
            }
            int length = ((data[i + 2] & 0xff) << 8) | (data[i + 3] & 0xff);
            if (length < 2 || i + 2 + length > data.length) {
                return null;
            }
            boolean frame = (marker >= 0xc0 && marker <= 0xc3)
                || (marker >= 0xc5 && marker <= 0xc7)
                || (marker >= 0xc9 && marker <= 0xcb)
                || (marker >= 0xcd && marker <= 0xcf);
            if (frame) {
                int height = ((data[i + 5] & 0xff) << 8) | (data[i + 6] & 0xff);
                int width = ((data[i + 7] & 0xff) << 8) | (data[i + 8] & 0xff);
                return positive(width, height);
            }
            i += 2 + length;
        }
        return null;
    }

    private static int[] gifSize(byte[] data) {
        if (data.length < 10 || data[0] != 'G' || data[1] != 'I' || data[2] != 'F') {
            return null;
        }
        int width = (data[6] & 0xff) | ((data[7] & 0xff) << 8);
        int height = (data[8] & 0xff) | ((data[9] & 0xff) << 8);
        return positive(width, height);
    }

    private static int[] webpSize(byte[] data) {
        if (data.length < 30 || data[0] != 'R' || data[1] != 'I' || data[2] != 'F' || data[3] != 'F'
            || data[8] != 'W' || data[9] != 'E' || data[10] != 'B' || data[11] != 'P') {
            return null;
        }
        if (data[12] == 'V' && data[13] == 'P' && data[14] == '8' && data[15] == 'X') {
            int width = 1 + (data[24] & 0xff) + ((data[25] & 0xff) << 8) + ((data[26] & 0xff) << 16);
            int height = 1 + (data[27] & 0xff) + ((data[28] & 0xff) << 8) + ((data[29] & 0xff) << 16);
            return positive(width, height);
        }
        if (data[12] == 'V' && data[13] == 'P' && data[14] == '8' && data[15] == ' ' && data.length >= 30) {
            if ((data[23] & 0xff) != 0x9d || (data[24] & 0xff) != 0x01 || (data[25] & 0xff) != 0x2a) {
                return null;
            }
            int width = ((data[26] & 0xff) | ((data[27] & 0xff) << 8)) & 0x3fff;
            int height = ((data[28] & 0xff) | ((data[29] & 0xff) << 8)) & 0x3fff;
            return positive(width, height);
        }
        if (data[12] == 'V' && data[13] == 'P' && data[14] == '8' && data[15] == 'L' && data.length >= 25
            && (data[20] & 0xff) == 0x2f) {
            int bits = (data[21] & 0xff) | ((data[22] & 0xff) << 8) | ((data[23] & 0xff) << 16) | ((data[24] & 0xff) << 24);
            int width = (bits & 0x3fff) + 1;
            int height = ((bits >> 14) & 0x3fff) + 1;
            return positive(width, height);
        }
        return null;
    }

    private static int int32(byte[] data, int offset) {
        return ((data[offset] & 0xff) << 24)
            | ((data[offset + 1] & 0xff) << 16)
            | ((data[offset + 2] & 0xff) << 8)
            | (data[offset + 3] & 0xff);
    }

    private static int[] positive(int width, int height) {
        if (width <= 0 || height <= 0) {
            return null;
        }
        return new int[] {width, height};
    }

    /**
     * 根据指定大小压缩图片
     *
     * @param imageBytes  源图片字节数组
     * @param desFileSize 指定图片大小，单位kb
     * @return 压缩质量后的图片字节数组
     */
    public static byte[] compressForScale(byte[] imageBytes, long desFileSize) {
        if (imageBytes == null || imageBytes.length <= ZERO || imageBytes.length < desFileSize * ONE_ZERO_TWO_FOUR) {
            return imageBytes;
        }
        long srcSize = imageBytes.length;
        double accuracy = getAccuracy(srcSize / ONE_ZERO_TWO_FOUR);
        try {
            while (imageBytes.length > desFileSize * ONE_ZERO_TWO_FOUR) {
                ByteArrayInputStream inputStream = new ByteArrayInputStream(imageBytes);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream(imageBytes.length);
                Thumbnails.of(inputStream)
                        .scale(accuracy)
                        .outputQuality(accuracy)
                        .toOutputStream(outputStream);
                imageBytes = outputStream.toByteArray();
            }
            log.info("图片原大小={}kb | 压缩后大小={}kb",
                    srcSize / ONE_ZERO_TWO_FOUR, imageBytes.length / ONE_ZERO_TWO_FOUR);
        } catch (Exception e) {
            log.error("【图片压缩】msg=图片压缩失败!", e);
        }
        return imageBytes;
    }


    /**
     * 自动调节精度(经验数值)
     *
     * @param size 源图片大小
     * @return 图片压缩质量比
     */
    private static double getAccuracy(long size) {
        double accuracy;
        if (size < NINE_ZERO_ZERO) {
            accuracy = ZERO_EIGHT_FIVE;
        } else if (size < TWO_ZERO_FOUR_SEVEN) {
            accuracy = ZERO_SIX;
        } else if (size < THREE_TWO_SEVEN_FIVE) {
            accuracy = ZERO_FOUR_FOUR;
        } else {
            accuracy = ZERO_FOUR;
        }
        return accuracy;
    }

}



