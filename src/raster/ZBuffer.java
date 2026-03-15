package raster;

import transforms.Col;

import java.util.Optional;

public class ZBuffer {

    private final Raster<Col> imageBuffer;
    private final Raster<Double> depthBuffer;

    public ZBuffer(Raster<Col> imageBuffer) {
        this.imageBuffer = imageBuffer;
        this.depthBuffer = new DepthBuffer(imageBuffer.getWidth(), imageBuffer.getHeight());
    }

    public void setPixelWithZTest(int x, int y, double z, Col color) {
        if (z < 0) return;
        Optional<Double> currentDepth = depthBuffer.getValue(x, y);
        if (currentDepth.isEmpty()) return;

        if (z < currentDepth.get()) {
            depthBuffer.setValue(x, y, z);
            imageBuffer.setValue(x, y, color);
        }
    }
    
    public void clear() {
        imageBuffer.clear();
        depthBuffer.clear();
    }

    public int getWidth(){
        return depthBuffer.getWidth();
    }
    public int getHeight(){
        return depthBuffer.getHeight();
    }
}
