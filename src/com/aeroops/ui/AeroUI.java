package com.aeroops.ui;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import com.aeroops.model.*;

final class AeroUI {
    static final Color RED = new Color(0xD73927);
    static final Color INK = new Color(0x102D50);
    static JLabel heading(String s){return JourneyPanel.label(s,19,true,INK);}
    static JPanel page(JPanel body,String name,String hint){
        JPanel p=new JPanel(new BorderLayout());
        p.setBackground(Theme.BG_DARK);
        p.add(banner(name,hint),BorderLayout.NORTH);
        p.add(body);
        return p;
    }
    static JComponent banner(String name,String hint){
        return new JComponent(){
            public Dimension getPreferredSize(){return new Dimension(120,96);}
            protected void paintComponent(Graphics graphics){
                Graphics2D g=(Graphics2D)graphics.create();
                int w=getWidth(),h=getHeight();
                g.setColor(new Color(0x062A4C));g.fillRect(0,0,w,h);
                double scale=h/210.0;
                int span=(int)(w/scale);
                Graphics2D a=(Graphics2D)g.create();a.scale(scale,scale);
                Skyline.landscape(a,span);a.dispose();
                g.setPaint(new GradientPaint(w*.27f,0,new Color(0x062A4C),w*.67f,0,new Color(6,42,76,0)));
                g.fillRect(0,0,w,h);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int x=Math.max(36,w/25);
                g.setColor(Color.WHITE);g.setFont(JourneyPanel.face(27,true));g.drawString(name,x,41);
                g.setColor(new Color(0xDAEDFA));g.setFont(JourneyPanel.face(15,false));g.drawString(hint,x,69);
                g.dispose();
            }
        };
    }
    static Border rim(boolean focus,int inset){
        return new EmptyBorder(inset,10,inset,10){
            public void paintBorder(Component c,Graphics graphics,int x,int y,int w,int h){
                Graphics2D g=(Graphics2D)graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(focus?Theme.ACCENT_BLUE:Theme.BORDER_SUBTLE);
                g.setStroke(new BasicStroke(focus?1.7f:1f));g.drawRoundRect(x+1,y+1,w-3,h-3,12,12);g.dispose();
            }
        };
    }
    static void input(JTextField field){
        field.setFont(JourneyPanel.face(14,false));field.setBackground(Color.WHITE);field.setForeground(INK);
        field.setCaretColor(Theme.ACCENT_BLUE);field.setBorder(rim(false,8));
        field.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){field.setBorder(rim(true,8));}
            public void focusLost(FocusEvent e){field.setBorder(rim(false,8));}
        });
    }
    static void combo(JComboBox<?> b){
        b.setFont(JourneyPanel.face(14,false));b.setBackground(Color.WHITE);b.setForeground(INK);
        b.setUI(new BasicComboBoxUI(){
            protected JButton createArrowButton(){
                JButton a=new JButton("▾");a.setFont(new Font("Dialog",0,15));a.setBorder(null);a.setContentAreaFilled(false);
                a.setForeground(Theme.ACCENT_BLUE);return a;
            }
            public void paintCurrentValueBackground(Graphics g,Rectangle r,boolean focus){}
        });
        b.setBorder(rim(false,2));b.setMaximumRowCount(10);
        b.setRenderer(new DefaultListCellRenderer(){
            public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                super.getListCellRendererComponent(list,value,index,selected,focus);
                if(value instanceof FlightStatus s)setText(s.getLabel());
                if(value instanceof AircraftType a)setText(a.getModelName());
                if(value instanceof Flight f)setText(f.getFlightNumber()+"     "+f.getOrigin().split(" ")[0]+" → "+f.getDestination().split(" ")[0]+"     "+f.getEstimatedTime()+"     "+JourneyPanel.pretty(f.getDepartureDate())+(index>=0?"     "+f.getAirline():""));
                setBorder(index<0?new EmptyBorder(4,0,4,0):new EmptyBorder(8,10,8,10));
                setFont(b.getFont());setForeground(INK);setBackground(selected?Theme.BG_CARD:Color.WHITE);
                return this;
            }
        });
    }
    static JScrollPane scroll(Component c){
        JScrollPane sc=Theme.createDarkScrollPane(c);
        sc.getViewport().setBackground(Color.WHITE);
        sc.getVerticalScrollBar().setUnitIncrement(25);
        return sc;
    }
    static JPanel form(){
        JPanel p=new JPanel(new GridLayout(0,2,16,10));p.setOpaque(false);return p;
    }
    static void field(JPanel p,String name,Component input){
        JPanel x=new JPanel(new BorderLayout(0,5));x.setOpaque(false);
        JLabel l=JourneyPanel.label(name,13,true,Theme.TEXT_SECONDARY);l.setLabelFor(input);
        x.add(l,BorderLayout.NORTH);x.add(input);x.setPreferredSize(new Dimension(155,58));p.add(x);
    }
    static void columns(JTable table,int... widths){
        table.putClientProperty("aero.min",java.util.Arrays.stream(widths).sum()); table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for(int i=0;i<widths.length;i++){
            var col=table.getColumnModel().getColumn(i);col.setPreferredWidth(widths[i]);
        }
        table.addComponentListener(new ComponentAdapter(){
            public void componentResized(ComponentEvent e){
                if(table.getParent() instanceof JViewport v){
                    int total=java.util.Arrays.stream(widths).sum();
                    table.setAutoResizeMode(v.getWidth()>=total?JTable.AUTO_RESIZE_ALL_COLUMNS:JTable.AUTO_RESIZE_OFF);
                }
            }
        });
        table.getTableHeader().setReorderingAllowed(false);
    }
}
