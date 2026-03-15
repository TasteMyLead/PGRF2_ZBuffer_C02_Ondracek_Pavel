package solid;

import model.Part;
import model.Vertex;
import transforms.Mat4;
import transforms.Mat4Identity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class Solid {
    protected final List<Vertex> vertexBuffer = new ArrayList<>();
    protected final List<Integer> indexBuffer = new ArrayList<>();
    protected final List<Part> partBuffer = new ArrayList<>();

    public List <Vertex> getVertexBuffer() {
        return vertexBuffer;
    }
    public List<Integer> getIndexBuffer() {
        return indexBuffer;
    }
    public List<Part> getPartBuffer() {
        return partBuffer;
    }

    protected Mat4 model = new Mat4Identity();

    public Mat4 getModel() {
        return model;
    }

    public void setModel(Mat4 model) {
        this.model = model;
    }


    public void addIndices(Integer... indices) {
        indexBuffer.addAll(Arrays.asList(indices));
    }

}
