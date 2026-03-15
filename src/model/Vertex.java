package model;

import transforms.*;

public class Vertex implements Vectorizable<Vertex> {
    private Point3D position;
    private Col color;
    private Vec3D normal;

    public Vertex(Point3D position) {
        this.position = position;
        this.color = new Col(0xffffff);
        this.normal = new Vec3D(0, 0, 1);
    }

    public Vertex(Point3D position, Col color) {
        this.position = position;
        this.color = color;
        this.normal = new Vec3D(0, 0, 1);
    }

    public Vertex(double x, double y, double z) {
        this.position = new Point3D(x, y, z);
        this.color = new Col(0xffffff);
        this.normal = new Vec3D(0, 0, 1);
    }

    public Vertex(double x, double y, double z, Col color) {
        this.position = new Point3D(x, y, z);
        this.color = color;
        this.normal = new Vec3D(0, 0, 1);
    }

    public Vertex(Point3D position, Col color, Vec3D normal) {
        this.position = position;
        this.color = color;
        this.normal = normal;
    }

    //model a view
    public Vertex transf(Mat4 m) {
        Point3D newPos = position.mul(m);

        // Transformace normály (v podstatě jen rotace, takže ignorujeme translaci, pro přesnost by se použila inverzní transponovaná)
        Mat3 mat3 = new Mat3(m);
        Mat3 normalMat = mat3.inverse().orElse(new Mat3()).transpose();
        Vec3D newNormal = normal.mul(normalMat).normalized().orElse(new Vec3D(0, 0, 1));

        return new Vertex(
                newPos,
                color,
                newNormal
        );
    }

    //Projection
    //Because transf would destroy Normal
    public Vertex transfPosOnly(Mat4 m){
        return new Vertex(
                position.mul(m),
                color,
                normal
        );
    }

    public Vertex dehomog() {
        double w = position.getW();
        //if (w == 0.0) return null;

        double invW = 1.0 / w;

        return new Vertex(
                position.mul(invW),
                color,
                normal
        );
    }

    public Vertex withPosition(Vec3D position){
        return new Vertex(new Point3D(position), color, normal);
    }

    public Vertex transformToScreen(int width, int height){
        double x = (getX() + 1) * 0.5 * width;
        double y = (1 - (getY() + 1) * 0.5) * height;
        return withPosition(new Vec3D(x, y, getZ()));
    }

    public double getX() {
        return position.getX();
    }
    public double getY() {
        return position.getY();
    }
    public double getZ() {
        return position.getZ();
    }


    public Point3D getPosition() {
        return position;
    }
    public Col getColor() {
        return color;
    }
    public Vec3D getNormal() {
        return normal;
    }
    public void setNormal(Vec3D normal) {
        this.normal = normal;
    }


    @Override
    public Vertex add(Vertex v) {
        return new Vertex(
            this.position.add(v.getPosition()), 
            color.add(v.getColor()),
            this.normal.add(v.getNormal())
        );
    }

    @Override
    public Vertex mul(double d) {
        return new Vertex(
            this.position.mul(d), 
            this.color.mul(d),
            this.normal.mul(d)
        );
    }
}
