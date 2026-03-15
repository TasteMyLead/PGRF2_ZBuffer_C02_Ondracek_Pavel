package solid;

import transforms.Col;

public class Light extends Sphere {

    public Light(double x, double y, double z, double radius, Col color) {
        super(x, y, z, radius, 10, 10, color);
    }
}
