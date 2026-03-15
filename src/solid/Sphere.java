package solid;

import model.Part;
import model.TopologyType;
import model.Vertex;
import transforms.Col;
import transforms.Vec3D;

public class Sphere extends Solid {

    public Sphere(double x, double y, double z, double radius, int stacks, int slices) {
        generate(x, y, z, radius, stacks, slices, null);
    }

    public Sphere(double x, double y, double z, double radius, int stacks, int slices, Col color) {
        generate(x, y, z, radius, stacks, slices, color);
    }

    private void generate(double x, double y, double z, double radius, int stacks, int slices, Col defaultColor) {
        // Vrcholy
        for (int i = 0; i <= stacks; i++) {
            double v = (double) i / stacks; // 0 až 1
            double theta = v * Math.PI;     // 0 až PI (od pólu k pólu)

            for (int j = 0; j <= slices; j++) {
                double u = (double) j / slices; // 0 až 1
                double phi = u * 2 * Math.PI;   // 0 až 2PI (kolem rovníku)
                
                double nx = Math.sin(theta) * Math.cos(phi);
                double ny = Math.sin(theta) * Math.sin(phi);
                double nz = Math.cos(theta);

                double vx = x + radius * nx;
                double vy = y + radius * ny;
                double vz = z + radius * nz;

                // Pokud není definována barva, uděláme pestrobarevnou (podle pozice u, v)
                Col color = (defaultColor != null) ? defaultColor : new Col(u, v, 1 - u);
                
                // Přidání vrcholu se správnou normálou
                Vertex vertex = new Vertex(vx, vy, vz, color);
                vertex.setNormal(new Vec3D(nx, ny, nz));
                vertexBuffer.add(vertex);
            }
        }

        // Indexy pro trojúhelníky
        for (int i = 0; i < stacks; i++) {
            for (int j = 0; j < slices; j++) {
                int p1 = i * (slices + 1) + j;
                int p2 = p1 + (slices + 1);

                // První trojúhelník čtverce
                addIndices(p1, p2, p1 + 1);
                // Druhý trojúhelník čtverce
                addIndices(p1 + 1, p2, p2 + 1);
            }
        }

        partBuffer.add(new Part(TopologyType.TRIANGLES, 0, stacks * slices * 2));
    }
}
