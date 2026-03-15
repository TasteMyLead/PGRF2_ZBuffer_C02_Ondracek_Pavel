package solid;

import model.Part;
import model.TopologyType;
import model.Vertex;
import transforms.Col;

public class Pyramid extends Solid {

    public Pyramid(double x, double y, double z, double size) {
        double s = size / 2;

        // Podstava
        vertexBuffer.add(new Vertex(x - s, y - s, z - s, new Col(0xff0000))); // 0
        vertexBuffer.add(new Vertex(x + s, y - s, z - s, new Col(0x00ff00))); // 1
        vertexBuffer.add(new Vertex(x + s, y + s, z - s, new Col(0x0000ff))); // 2
        vertexBuffer.add(new Vertex(x - s, y + s, z - s, new Col(0xffff00))); // 3

        // Špička
        vertexBuffer.add(new Vertex(x, y, z + s, new Col(0xffffff))); // 4

        addIndices(
                // Podstava (2 trojúhelníky)
                0, 2, 1, 0, 3, 2,
                // Boky (4 trojúhelníky)
                0, 1, 4,
                1, 2, 4,
                2, 3, 4,
                3, 0, 4
        );

        partBuffer.add(new Part(TopologyType.TRIANGLES, 0, 6)); // Celkem 6 trojúhelníků
    }

    public Pyramid(double x, double y, double z, double size, Col color) {
        double s = size / 2;

        // Podstava
        vertexBuffer.add(new Vertex(x - s, y - s, z - s, color)); // 0
        vertexBuffer.add(new Vertex(x + s, y - s, z - s, color)); // 1
        vertexBuffer.add(new Vertex(x + s, y + s, z - s, color)); // 2
        vertexBuffer.add(new Vertex(x - s, y + s, z - s, color)); // 3

        // Špička
        vertexBuffer.add(new Vertex(x, y, z + s, color)); // 4

        addIndices(
                // Podstava (2 trojúhelníky)
                0, 2, 1, 0, 3, 2,
                // Boky (4 trojúhelníky)
                0, 1, 4,
                1, 2, 4,
                2, 3, 4,
                3, 0, 4
        );

        partBuffer.add(new Part(TopologyType.TRIANGLES, 0, 6)); // Celkem 6 trojúhelníků
    }
}
