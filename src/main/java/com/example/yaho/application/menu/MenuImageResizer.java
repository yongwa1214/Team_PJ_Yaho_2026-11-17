package com.example.yaho.application.menu;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;

// 저장된 메뉴 이미지가 크면 비율을 유지한 채 긴 변을 SIZE로 줄여 덮어쓴다. 자르거나 확대하지 않는다.
// jpg, png만 처리하고 실패하면 원본을 그대로 둔다.
@Slf4j
@Component
public class MenuImageResizer {

    private static final int SIZE = 1200;

    public void resize(Path path) {
        String name = path.getFileName().toString().toLowerCase();
        boolean png = name.endsWith(".png");
        if (!png && !name.endsWith(".jpg") && !name.endsWith(".jpeg")) {
            return;
        }
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        try {
            BufferedImage resized = readResized(path, png);
            if (resized == null) {
                return;
            }
            if (ImageIO.write(resized, png ? "png" : "jpg", temp.toFile())) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException e) {
            log.warn("이미지 크기 변환에 실패해 원본을 유지합니다: {}", path, e);
        } finally {
            temp.toFile().delete();
        }
    }

    // 줄일 필요가 없거나 읽을 수 없으면 null
    private BufferedImage readResized(Path path, boolean png) throws IOException {
        try (ImageInputStream input = ImageIO.createImageInputStream(path.toFile())) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                return null;
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (Math.max(width, height) <= SIZE) {
                    return null;
                }
                // 다시 저장하면 EXIF가 사라지므로 회전 정보를 먼저 읽는다.
                int orientation = "JPEG".equalsIgnoreCase(reader.getFormatName())
                        ? readOrientation(reader) : 1;
                // 아주 큰 사진은 건너뛰며 읽어 메모리 사용을 줄인다.
                ImageReadParam param = reader.getDefaultReadParam();
                int step = Math.max(1, Math.max(width, height) / (SIZE * 2));
                param.setSourceSubsampling(step, step, 0, 0);
                BufferedImage source = reader.read(0, param);
                return draw(source, orientation, png);
            } finally {
                reader.dispose();
            }
        }
    }

    private BufferedImage draw(BufferedImage source, int orientation, boolean png) {
        double scale = Math.min(1, (double) SIZE / Math.max(source.getWidth(), source.getHeight()));
        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
        boolean sideways = orientation == 6 || orientation == 8;
        BufferedImage target = new BufferedImage(sideways ? height : width, sideways ? width : height,
                png ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);

        AffineTransform transform = new AffineTransform();
        switch (orientation) {
            case 3 -> {
                transform.translate(width, height);
                transform.rotate(Math.PI);
            }
            case 6 -> {
                transform.translate(height, 0);
                transform.rotate(Math.PI / 2);
            }
            case 8 -> {
                transform.translate(0, width);
                transform.rotate(-Math.PI / 2);
            }
            default -> {
            }
        }
        Graphics2D graphics = target.createGraphics();
        graphics.setTransform(transform);
        graphics.drawImage(source.getScaledInstance(width, height, Image.SCALE_SMOOTH), 0, 0, null);
        graphics.dispose();
        return target;
    }

    // JPEG의 APP1(EXIF) 영역에서 회전값(태그 0x0112)을 찾는다. 없으면 1(회전 없음)
    private int readOrientation(ImageReader reader) throws IOException {
        Node tree = reader.getImageMetadata(0).getAsTree("javax_imageio_jpeg_image_1.0");
        NodeList markers = ((Element) tree).getElementsByTagName("unknown");
        for (int i = 0; i < markers.getLength(); i++) {
            IIOMetadataNode marker =
                    (IIOMetadataNode) markers.item(i);
            if (!"225".equals(marker.getAttribute("MarkerTag"))
                    || !(marker.getUserObject() instanceof byte[] data) || data.length < 14
                    || data[0] != 'E' || data[1] != 'x' || data[2] != 'i' || data[3] != 'f') {
                continue;
            }
            ByteBuffer tiff = ByteBuffer.wrap(data, 6, data.length - 6).slice();
            tiff.order(tiff.get(0) == 'I' ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
            int directory = tiff.getInt(4);
            int count = tiff.getShort(directory) & 0xFFFF;
            for (int entry = 0; entry < count; entry++) {
                int offset = directory + 2 + entry * 12;
                if ((tiff.getShort(offset) & 0xFFFF) == 0x0112) {
                    return tiff.getShort(offset + 8);
                }
            }
        }
        return 1;
    }
}
