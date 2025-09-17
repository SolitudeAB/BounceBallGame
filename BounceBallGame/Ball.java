import java.awt.*;

public class Ball {
    private double x, y;
    private int radius;
    private  Color color;
    private double vx, vy;

    public Ball(double x, double y, int radius, Color color, double vx, double vy){
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.color = color;
        this.vx = vx;
        this.vy = vy;
    }

    public void move(){
        x += vx;
        y += vy;
    }

    public void reverseX(){ vx = -vx; }
    public void reverseY(){ vy = -vy; }

    public double getX() {return x;}
    public double getY() {return y;}
    public int getRadius() {return radius;}

    public void draw(Graphics g){
        g.setColor(color);
        g.fillOval((int)(x - radius), (int)(y - radius), 2* radius, 2* radius);
    }

}
