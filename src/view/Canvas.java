package view;

import raster.RasterBufferedImage;

import javax.swing.*;
import java.awt.*;

public class Canvas extends JPanel {

    private final RasterBufferedImage raster;

    public Canvas(int width, int height) {
        setPreferredSize(new Dimension(width, height));

        raster = new RasterBufferedImage(width, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(raster.getImage(), 0, 0, null);
    }

    public RasterBufferedImage getRaster() {
        return raster;
    }
}
