package solid;

import model.Part;
import model.TopologyType;
import model.Vertex;
import transforms.Col;

public class Cube extends Solid {


    public Cube(double x, double y, double z, double size){
        double s = size / 2;

        vertexBuffer.add(new Vertex(x-s,y-s,z-s,new Col(0xff0000)));
        vertexBuffer.add(new Vertex(x+s,y-s,z-s,new Col(0x00ff00)));
        vertexBuffer.add(new Vertex(x+s,y+s,z-s,new Col(0x0000ff)));
        vertexBuffer.add(new Vertex(x-s,y+s,z-s,new Col(0xffff00)));

        vertexBuffer.add(new Vertex(x-s,y-s,z+s,new Col(0xff00ff)));
        vertexBuffer.add(new Vertex(x+s,y-s,z+s,new Col(0x00ffff)));
        vertexBuffer.add(new Vertex(x+s,y+s,z+s,new Col(0xffffff)));
        vertexBuffer.add(new Vertex(x-s,y+s,z+s,new Col(0x888888)));

        addIndices(
                0,1,2, 0,2,3,
                4,5,6, 4,6,7,
                0,1,5, 0,5,4,
                2,3,7, 2,7,6,
                1,2,6, 1,6,5,
                0,3,7, 0,7,4
        );

        partBuffer.add(new Part(TopologyType.TRIANGLES,0,12));


    }

    public Cube(double x, double y, double z, double size, Col color){
        double s = size / 2;

        vertexBuffer.add(new Vertex(x-s,y-s,z-s,color));
        vertexBuffer.add(new Vertex(x+s,y-s,z-s,color));
        vertexBuffer.add(new Vertex(x+s,y+s,z-s,color));
        vertexBuffer.add(new Vertex(x-s,y+s,z-s,color));

        vertexBuffer.add(new Vertex(x-s,y-s,z+s,color));
        vertexBuffer.add(new Vertex(x+s,y-s,z+s,color));
        vertexBuffer.add(new Vertex(x+s,y+s,z+s,color));
        vertexBuffer.add(new Vertex(x-s,y+s,z+s,color));

        addIndices(
                0,1,2, 0,2,3,
                4,5,6, 4,6,7,
                0,1,5, 0,5,4,
                2,3,7, 2,7,6,
                1,2,6, 1,6,5,
                0,3,7, 0,7,4
        );

        partBuffer.add(new Part(TopologyType.TRIANGLES,0,12));
    }
}
