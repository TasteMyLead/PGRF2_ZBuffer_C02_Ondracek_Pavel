package rasterize;

import raster.RasterBufferedImage;
import raster.ZBuffer;
import transforms.Col;
import transforms.Point3D;

import java.awt.*;

public class LineRasterizerDDA extends LineRasterizer{



    public LineRasterizerDDA(RasterBufferedImage raster) {
        super(raster);
    }
    
    public LineRasterizerDDA(ZBuffer zBuffer) {
        super(zBuffer);
    }
    
    public LineRasterizerDDA(RasterBufferedImage raster, Col color) {
        super(raster);
        this.color = color;
    }


    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {

        int x;
        float k, q, y;

        if (x1 > x2){
            int tmp  = x1;
            x1 = x2;
            x2 = tmp;
        }

        k = (y2 - y1) / (float) (x2 - x1);
        x = x1;
        y = y1;

        if (raster != null) {
            do {
                raster.setValue(x,(int)y,color);
                x = x+1; y = y+k;
            } while (x < x2);
        }
    }
    
    @Override
    public void rasterize(int x1, int y1, double z1, int x2, int y2, double z2, Col color1, Col color2) {
        if (zBuffer == null) return;
        
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        
        float maxD = Math.max(dx, dy);
        if (maxD == 0) {
            zBuffer.setPixelWithZTest(x1, y1, z1, color1);
            return;
        }
        
        float stepX = (x2 - x1) / maxD;
        float stepY = (y2 - y1) / maxD;
        
        float currentX = x1;
        float currentY = y1;
        
        for (int i = 0; i <= maxD; i++) {
            double t = i / (double) maxD;
            double z = z1 * (1 - t) + z2 * t;
            Col c = color1.mul(1 - t).add(color2.mul(t));
            
            zBuffer.setPixelWithZTest(Math.round(currentX), Math.round(currentY), z, c);
            
            currentX += stepX;
            currentY += stepY;
        }
    }


}