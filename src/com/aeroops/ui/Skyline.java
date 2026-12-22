package com.aeroops.ui;
import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

final class Skyline {
    static void landscape(Graphics2D source,int w){
        Graphics2D g=(Graphics2D)source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.clipRect(0,0,w,283);
        g.setPaint(new GradientPaint(0,0,new Color(0x3388AC),0,227,new Color(0xFFD9AF)));g.fillRect(0,0,w,283);
        g.translate(w*.70,0);
        g.setColor(new Color(0xFFE7B6));g.fillOval(-54,44,110,110);
        Random r=new Random(14);
        for(int i=0;i<27;i++){
            int x=r.nextInt(1300)-700,y=15+r.nextInt(122);
            g.setColor(new Color(255,248,230,47));g.fillOval(x,y,40+r.nextInt(146),1+r.nextInt(4));
        }
        for(int k=0;k<3;k++){
            g.setColor(new Color(new int[]{0x87A5AE,0x537E94,0x255472}[k]));
            for(int x=-w;x<w;x+=6){
                int y=(int)(147+16*k+11*Math.sin(.015*x+3*k)+9*Math.sin(.037*x+k)-r.nextInt(13));
                g.fillRect(x,y,7,225-y);
            }
        }
        g.setColor(new Color(0x367A95));g.fillRect(-w,192,2*w,110);
        for(int i=0;i<330;i++){
            int x=r.nextInt(1400)-800;
            g.setColor(Math.abs(x)<65?new Color(255,225,175,120):new Color(240,255,255,53));
            g.fillRect(x,193+r.nextInt(55),5+r.nextInt(33),1);
        }
        g.setColor(new Color(0x123D5B));
        for(int x:new int[]{-271,-170,-155}){
            g.fillRect(x,108,5,81);g.fillPolygon(new int[]{x-1,x+2,x+6},new int[]{108,82,108},3);
            g.fillRect(x-2,121,9,3);g.fillRect(x-2,130,9,3);
        }
        g.fillOval(-253,124,70,74);g.fillRect(-264,156,94,35);
        for(int x=-264;x<-170;x+=30)g.fillOval(x,143,32,32);
        g.fillRect(-219,114,2,15);
        g.fillRect(12,155,770,5);
        for(int x:new int[]{76,335}){
            g.fillRect(x,62,7,131);g.fillRect(x+12,62,6,131);g.fillRect(x,65,18,5);
            for(int j=0;j<259;j++){
                int y=(int)(67+76*(1-Math.pow((j-129.5)/129.5,2)));
                g.fillRect(x+j+3,y,2,2);if(j%10==0)g.drawLine(x+j+3,y,x+j+3,155);
            }
        }
        g.drawLine(79,67,10,156);
        g.translate(-87,66);g.rotate(-.32);
        g.setColor(new Color(255,255,255,130));g.drawLine(-294,0,-40,0);
        g.setColor(Color.WHITE);
        g.fillPolygon(new int[]{-45,-31,1,-19,-9,21,42,54,55,49,21,-8,-18,1,-33,-44,-51,-45,-53},
          new int[]{-3,-6,-7,-30,-30,-7,-6,-3,0,4,6,30,30,6,6,9,9,2,-14},19);
        g.dispose();
        g=(Graphics2D)source.create();
        g.setPaint(new GradientPaint(0,0,new Color(0x062A4C),w*.70f,0,new Color(7,46,75,0)));g.fillRect(0,0,w,283);
        g.dispose();
    }
    static void draw(Graphics2D source,int w){
        landscape(source,w);
        Graphics2D g=(Graphics2D)source.create();
        int m=JourneyPanel.margin(w)+4;g.setColor(Color.WHITE);g.setFont(JourneyPanel.face(w<1250?37:44,true));
        g.drawString("Nereye uçmak istersin?",m,109);
        g.setFont(JourneyPanel.face(18,false));g.drawString("Uçuşları karşılaştır, koltuğunu seç ve biletini al.",m,152);g.dispose();
    }
}
