package ru.netology.graphics.image;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.IOException;
import java.net.URL;

public class ImageConverter implements TextGraphicsConverter {
    private double maxRatio;
    private int maxWidth;
    private int maxHeight;
    private TextColorSchema schema = new DefaultColorSchema();

    @Override
    public String convert(String url) throws IOException, BadImageSizeException {
        BufferedImage image = ImageIO.read(new URL(url));

        int width = image.getWidth();
        int height = image.getHeight();

        double ratio = (double) width / (double) height;
        if (ratio > maxRatio && maxRatio > 0) {
            throw new BadImageSizeException(ratio, maxRatio);
        }
        if (maxWidth > 0 && width > maxWidth) {
            double scale = maxWidth / (double) width;
            width = maxWidth;
            width = (int) (width * scale);
        }
        if (maxHeight > 0 && height > maxHeight) {
            double scale = maxHeight / (double) height;
            height = maxHeight;
            height = (int) (height * scale);
        }
        Image scaledImage = image.getScaledInstance(width, height, BufferedImage.SCALE_SMOOTH);
        BufferedImage bwImage = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g2d = bwImage.createGraphics();
        g2d.drawImage(scaledImage, 0, 0, width, height, null);
        WritableRaster raster = bwImage.getRaster();
        StringBuilder builder = new StringBuilder();
        int[]  pixels = new int[3];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int color = raster.getPixel(x,y,pixels)[0];
                char c = schema.convert(color);
                builder.append(c).append(c);
            }
            builder.append("\n");
        }
        return builder.toString();
    }

    @Override
    public void setMaxWidth(int width) {
        this.maxWidth = width;
    }

    @Override
    public void setMaxHeight(int height) {
        this.maxHeight = height;
    }

    @Override
    public void setMaxRatio(double maxRatio) {
        this.maxRatio = maxRatio;
    }

    @Override
    public void setTextColorSchema(TextColorSchema schema) {
        this.schema = schema;
    }
}
