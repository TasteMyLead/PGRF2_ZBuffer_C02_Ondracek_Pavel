package rasterize;

import model.Vertex;
import raster.ZBuffer;
import transforms.Col;

public class TriangleRasterizer {

    private final ZBuffer img;
    private RenderMode renderMode = RenderMode.INTERPOLATED;
    private final LineRasterizer lineRasterizer;

    public enum RenderMode {
        WIREFRAME,
        SOLID_COLOR,
        INTERPOLATED
    }

    public TriangleRasterizer(ZBuffer img, LineRasterizer lineRasterizer) {
        this.img = img;
        this.lineRasterizer = lineRasterizer;
    }

    public void setRenderMode(RenderMode renderMode) {
        this.renderMode = renderMode;
    }

    public void rasterize(Vertex a, Vertex b, Vertex c) {

        //Vykreslení Wireframe
        if (renderMode == RenderMode.WIREFRAME) {
            rasterizeWireframe(a, b, c);
            return;
        }

        // 1. Sort vertices by y coordinate (a.y <= b.y <= c.y)
        if (a.getY() > b.getY()) { Vertex tmp = a; a = b; b = tmp; }
        if (a.getY() > c.getY()) { Vertex tmp = a; a = c; c = tmp; }
        if (b.getY() > c.getY()) { Vertex tmp = b; b = c; c = tmp; }

        int aY = (int) Math.round(a.getY());
        int bY = (int) Math.round(b.getY());
        int cY = (int) Math.round(c.getY());

        // 2. Horní část trojúhelníku
        for (int y = Math.max(0, aY); y <= Math.min(img.getHeight() - 1, bY); y++) {
            double tAB = (bY == aY) ? 0 : (double) (y - aY) / (bY - aY);
            Vertex vAB = a.mul(1 - tAB).add(b.mul(tAB));

            double tAC = (cY == aY) ? 0 : (double) (y - aY) / (cY - aY);
            Vertex vAC = a.mul(1 - tAC).add(c.mul(tAC));

            fillLine(y, vAB, vAC, a); // 'a' předáváme jako barvu pro SOLID_COLOR
        }

        // 3. Dolní část trojúhelníku
        for (int y = Math.max(0, bY); y <= Math.min(img.getHeight() - 1, cY); y++) {
            double tBC = (cY == bY) ? 0 : (double) (y - bY) / (cY - bY);
            Vertex vBC = b.mul(1 - tBC).add(c.mul(tBC));

            double tAC = (cY == aY) ? 0 : (double) (y - aY) / (cY - aY);
            Vertex vAC = a.mul(1 - tAC).add(c.mul(tAC));

            fillLine(y, vBC, vAC, a);
        }
    }

    private void fillLine(int y, Vertex v1, Vertex v2, Vertex solidColorVertex) {
        int x1 = (int) Math.round(v1.getX());
        int x2 = (int) Math.round(v2.getX());

        if (x1 > x2) {
            int tmpX = x1;
            x1 = x2;
            x2 = tmpX;

            Vertex tmpV = v1;
            v1 = v2;
            v2 = tmpV;
        }

        int startX = Math.max(0, x1);
        int endX = Math.min(img.getWidth() - 1, x2);

        for (int x = startX; x <= endX; x++) {
            double t = (x2 == x1) ? 0 : (double) (x - x1) / (x2 - x1);
            Vertex pixel = v1.mul(1 - t).add(v2.mul(t));
            
            Col outputColor = (renderMode == RenderMode.SOLID_COLOR) ? new Col(0x0000ff) : pixel.getColor();
            
            img.setPixelWithZTest(x, y, pixel.getZ(), outputColor);
        }
    }

    private void rasterizeWireframe(Vertex a, Vertex b, Vertex c){
        // Vykreslení obrysu trojúhelníku pomocí čar
        Col white = new Col(0xffffff);
        lineRasterizer.rasterize(
                (int) Math.round(a.getX()), (int) Math.round(a.getY()), a.getZ(),
                (int) Math.round(b.getX()), (int) Math.round(b.getY()), b.getZ(),
                white, white
        );
        lineRasterizer.rasterize(
                (int) Math.round(b.getX()), (int) Math.round(b.getY()), b.getZ(),
                (int) Math.round(c.getX()), (int) Math.round(c.getY()), c.getZ(),
                white, white
        );
        lineRasterizer.rasterize(
                (int) Math.round(c.getX()), (int) Math.round(c.getY()), c.getZ(),
                (int) Math.round(a.getX()), (int) Math.round(a.getY()), a.getZ(),
                white, white
        );

    }

}