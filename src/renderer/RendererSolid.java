package renderer;

import model.Part;
import model.Vertex;
import rasterize.LineRasterizer;
import rasterize.TriangleRasterizer;
import solid.Solid;
import transforms.Camera;
import transforms.Col;
import transforms.Mat4;
import transforms.Vec3D;
import view.Canvas;

public class RendererSolid {
    private final LineRasterizer lineRasterizer;
    private final TriangleRasterizer triangleRasterizer;

    Mat4 model;
    Camera camera;
    Mat4 projection;
    Canvas canvas;

    private Vec3D lightPosition;
    private Col lightColor = new Col(1.0, 1.0, 1.0);
    private Col ambientColor = new Col(0.2, 0.2, 0.2);
    private boolean lightEnabled = true;

    public RendererSolid(LineRasterizer lineRasterizer, TriangleRasterizer triangleRasterizer,Canvas canvas, Camera camera, Mat4 projection ) {
        this.lineRasterizer = lineRasterizer;
        this.triangleRasterizer = triangleRasterizer;
        this.camera = camera;
        this.projection = projection;
        this.canvas = canvas;
    }

    public void setLight(Vec3D position, Col color, Col ambient) {
        this.lightPosition = position;
        this.lightColor = color;
        this.ambientColor = ambient;
    }

    public void setLightEnabled(boolean enabled) {
        this.lightEnabled = enabled;
    }

    public void render(Solid solid) {
        model = solid.getModel();

        for (Part part : solid.getPartBuffer()){

            switch(part.getType()){
                case LINES -> {
                    int index = part.getStartIndex();
                    for (int i = 0 ; i < part.getCount(); i++) {
                        int indexA = solid.getIndexBuffer().get(index++);
                        int indexB = solid.getIndexBuffer().get(index++);

                        Vertex a = solid.getVertexBuffer().get(indexA);
                        Vertex b = solid.getVertexBuffer().get(indexB);

                        lineRenderer(a, b);
                    }
                }
                case TRIANGLES -> {
                    int index = part.getStartIndex();
                    for (int i = 0 ; i < part.getCount(); i++) {
                        int indexA = solid.getIndexBuffer().get(index++);
                        int indexB = solid.getIndexBuffer().get(index++);
                        int indexC = solid.getIndexBuffer().get(index++);

                        Vertex a = solid.getVertexBuffer().get(indexA);
                        Vertex b = solid.getVertexBuffer().get(indexB);
                        Vertex c = solid.getVertexBuffer().get(indexC);

                       triangleRenderer(a, b, c);
                    }
                }
            }
        }
    }


    public void setCamera(Camera camera) {
        this.camera = camera;
    }
    public void setProjection(Mat4 projection) {
        this.projection = projection;
    }

    //Transform MVP
    private Vertex transform(Vertex v) {
        v = v.transf(model);
        v = v.transf(camera.getViewMatrix());
        v = v.transfPosOnly(projection);

        return v;
    }

    private void lineRenderer(Vertex a, Vertex b){
        //transformace MVP
        a = transform(a);
        b = transform(b);

        // Ořezání podle z od max po min
        if (a.getZ() < b.getZ()) {
            Vertex aux = a;
            a = b;
            b = aux;
        }

        double zMin = 0.0;
        if (a.getZ() < zMin) return;

        if (b.getZ() < zMin) {
            double t = (zMin - a.getZ()) / (b.getZ() - a.getZ());
            b = a.mul(1 - t).add(b.mul(t));
        }

        //Dehomogenizace
        a = a.dehomog();
        b = b.dehomog();

        // transformace do okna
        a = a.transformToScreen(canvas.getWidth(), canvas.getHeight());
        b = b.transformToScreen(canvas.getWidth(), canvas.getHeight());

        //Rasterizace hrany (s Z-buffer testem)
        lineRasterizer.rasterize(
                (int)Math.round(a.getX()),
                (int)Math.round(a.getY()),
                a.getZ(),
                (int)Math.round(b.getX()),
                (int)Math.round(b.getY()),
                b.getZ(),
                a.getColor(),
                b.getColor()
        );
    }

    private Vertex computeLighting(Vertex v, Vertex worldV) {
        if (!lightEnabled || lightPosition == null) return v;
        
        Vec3D normal = worldV.getNormal().normalized().orElse(new Vec3D(0,0,1));
        Vec3D pos = worldV.getPosition().ignoreW();
        
        // Zajištění aby normála směřovala k pozorovateli. 
        // Pozor: camera.getPosition() u 3. osoby vrací střed, na který se kamera dívá! 
        // Skutečná pozice objektivu kamery je camera.getEye().
        Vec3D viewDir = camera.getEye().sub(pos).normalized().orElse(new Vec3D(0,0,1));
        if (normal.dot(viewDir) < 0) {
            normal = normal.opposite();
        }

        Vec3D lightDir = lightPosition.sub(pos).normalized().orElse(new Vec3D(1,1,1));
        
        double diff = Math.max(normal.dot(lightDir), 0.0);
        
        Col baseColor = v.getColor();
        Col ambient = baseColor.mul(ambientColor);
        Col diffuse = baseColor.mul(lightColor).mul(diff);
        
        return new Vertex(v.getPosition(), ambient.add(diffuse).saturate(), v.getNormal());
    }

    private void triangleRenderer(Vertex a, Vertex b, Vertex c){
        
        // Původní vrcholy pro uložení normál před projekcí
        // Transformace pouze modelem, abychom spočítali pozici ve světě (pro výpočet osvětlení)
        Vertex worldA = a.transf(model);
        Vertex worldB = b.transf(model);
        Vertex worldC = c.transf(model);

        // Výpočet osvětlení (změní pouze barvu)
        a = computeLighting(a, worldA);
        b = computeLighting(b, worldB);
        c = computeLighting(c, worldC);

        // Transformace MVP
        a = transform(a);
        b = transform(b);
        c = transform(c);

        // ořezání (Fast clip) - podle z
        // seřazení vrcholů podle z od max po min
        if (a.getZ() < b.getZ()) { Vertex aux = a; a = b; b = aux; }
        if (a.getZ() < c.getZ()) { Vertex aux = a; a = c; c = aux; }
        if (b.getZ() < c.getZ()) { Vertex aux = b; b = c; c = aux; }

        double zMin = 0.0;
        if (a.getZ() < zMin) {
            return;
        }

        if (b.getZ() < zMin) {
            // Pouze a je nad zMin -> vznikne 1 nový trojúhelník
            Vertex vAB = interpolateVertex(a, b, zMin);
            Vertex vAC = interpolateVertex(a, c, zMin);

            renderTriangle(a, vAB, vAC);
            return;
        }

        if (c.getZ() < zMin) {
            // a, b jsou nad zMin, c je pod -> vzniknou 2 nové trojúhelníky
            Vertex vBC = interpolateVertex(b, c, zMin);
            Vertex vAC = interpolateVertex(a, c, zMin);

            renderTriangle(a, b, vBC);
            renderTriangle(a, vBC, vAC);
            return;
        }

        renderTriangle(a, b, c);
    }
    
    private Vertex interpolateVertex(Vertex v1, Vertex v2, double zMin) {
        double t = (zMin - v1.getZ()) / (v2.getZ() - v1.getZ());
        return v1.mul(1 - t).add(v2.mul(t));
    }

    private void renderTriangle(Vertex a, Vertex b, Vertex c) {
        //Dehomogenizace
        a = a.dehomog();
        b = b.dehomog();
        c = c.dehomog();

        // transformace do okna
        a = a.transformToScreen(canvas.getWidth(), canvas.getHeight());
        b = b.transformToScreen(canvas.getWidth(), canvas.getHeight());
        c = c.transformToScreen(canvas.getWidth(), canvas.getHeight());

        //Rasterizace
        triangleRasterizer.rasterize(a, b, c);
    }
}