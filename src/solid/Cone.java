package solid;

import model.Part;
import model.TopologyType;
import model.Vertex;
import transforms.Col;

public class Cone extends Solid {

    public Cone(double x, double y, double z, double radius, double height, int slices) {
        generate(x, y, z, radius, height, slices, null);
    }

    public Cone(double x, double y, double z, double radius, double height, int slices, Col color) {
        generate(x, y, z, radius, height, slices, color);
    }

    private void generate(double x, double y, double z, double radius, double height, int slices, Col defaultColor) {
        // Vrchol kužele (špička)
        Col tipColor = (defaultColor != null) ? defaultColor : new Col(1.0, 1.0, 1.0);
        vertexBuffer.add(new Vertex(x, y, z + height, tipColor)); // Index 0

        // Střed podstavy
        Col centerColor = (defaultColor != null) ? defaultColor : new Col(0.5, 0.5, 0.5);
        vertexBuffer.add(new Vertex(x, y, z, centerColor)); // Index 1

        // Vrcholy po obvodu podstavy
        for (int i = 0; i < slices; i++) {
            double angle = (double) i / slices * 2 * Math.PI;
            double vx = x + radius * Math.cos(angle);
            double vy = y + radius * Math.sin(angle);
            
            Col color = (defaultColor != null) ? defaultColor : new Col((Math.cos(angle) + 1)/2, (Math.sin(angle) + 1)/2, 0.5);
            vertexBuffer.add(new Vertex(vx, vy, z, color));
        }

        // Tvorba trojúhelníků
        int indexCount = 0;
        for (int i = 0; i < slices; i++) {
            int current = 2 + i; // Indexy po obvodu začínají od 2
            int next = 2 + (i + 1) % slices; // Následující vrchol (poslední se spojí s prvním)

            // Plášť (špička, aktuální, další)
            addIndices(0, current, next);
            indexCount += 3;

            // Podstava (střed, další, aktuální - opačné pořadí kvůli správné orientaci)
            addIndices(1, next, current);
            indexCount += 3;
        }

        partBuffer.add(new Part(TopologyType.TRIANGLES, 0, indexCount / 3));
    }
}