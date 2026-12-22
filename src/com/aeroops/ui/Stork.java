package com.aeroops.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** Resolution independent AeroOps mark, drawn with the Swing rendering pipeline. */
public final class Stork implements javax.swing.Icon {
    private final int size;
    public Stork(int size){this.size=size;}
    public int getIconWidth(){return size;}
    public int getIconHeight(){return size;}
    public BufferedImage image(){
        BufferedImage img=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=img.createGraphics();paintIcon(null,g,0,0);g.dispose();return img;
    }
    public void paintIcon(Component c,Graphics parent,int x,int y){
        Graphics2D g=(Graphics2D)parent.create();
        g.translate(x,y);g.scale(size/100.0,size/100.0);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        Color black=new Color(0x0C2949), beak=new Color(0xEC482A);
        g.setColor(new Color(0x73CEFA));g.fill(new Ellipse2D.Double(0,0,100,100));
        g.rotate(-.17,50,50);
        g.setColor(beak);g.setStroke(new BasicStroke(1.85f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.drawLine(31,59,7,63);g.drawLine(31,61,10,67);
        Path2D.Double p=new Path2D.Double();
        p.moveTo(47,52);p.curveTo(48,36,56,24,76,16);p.quadTo(62,32,57,53);p.closePath();
        g.setColor(black);g.fill(p);
        p.reset();p.moveTo(39,53);p.curveTo(27,43,25,27,17,17);
        p.quadTo(25,18,33,28);p.lineTo(27,14);p.quadTo(41,19,50,37);
        p.lineTo(56,50);p.closePath();g.fill(p);
        p.reset();p.moveTo(19,62);p.lineTo(34,52);p.quadTo(31,46,25,40);
        p.quadTo(35,42,39,45);p.quadTo(36,35,32,29);p.quadTo(42,35,46,41);
        p.lineTo(44,30);p.quadTo(53,35,58,51);p.quadTo(62,52,71,48);
        p.curveTo(76,40,86,44,86,50);p.lineTo(81,54);
        p.curveTo(72,53,61,58,52,62);p.quadTo(39,69,30,62);
        p.closePath();g.setColor(Color.WHITE);g.fill(p);
        g.setColor(beak);g.fillPolygon(new int[]{84,99,81},new int[]{48,52,53},3);
        g.setColor(black);g.fill(new Ellipse2D.Double(78,47,3.1,3.1));g.dispose();
    }
}
