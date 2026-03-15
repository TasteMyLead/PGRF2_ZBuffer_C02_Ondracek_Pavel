package solid;

import model.Part;
import model.TopologyType;
import model.Vertex;
import transforms.Col;

public class Arrow extends Solid{
    public Arrow() {
        vertexBuffer.add(new Vertex(200,300, 0.5));
        vertexBuffer.add(new Vertex(400,300, 0.5));
        vertexBuffer.add(new Vertex(400,330, 0.5, new Col(0x00ff00)));
        vertexBuffer.add(new Vertex(430,300, 0.5, new Col(0x0000ff)));
        vertexBuffer.add(new Vertex(400,270, 0.5, new Col(0xff0000)));

        addIndices(0,1);
        addIndices(4,3,2);

        partBuffer.add(new Part(TopologyType.LINES, 0 , 1));
        partBuffer.add(new Part(TopologyType.TRIANGLES, 2, 1));
    }
}

