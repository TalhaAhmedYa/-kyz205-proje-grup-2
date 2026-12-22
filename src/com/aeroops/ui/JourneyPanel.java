package com.aeroops.ui;

import com.aeroops.model.*;
import com.aeroops.service.AirportService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

class JourneyPanel extends JPanel {
    static final Color ink=new Color(15,39,73), ocean=new Color(0,97,145), coral=new Color(215,57,39);
    static final Locale tr=Locale.forLanguageTag("tr-TR");
    final AirportService service;
    final Consumer<String> buy;
    final JPanel results=new JPanel();
    final JLabel title=label("Uçuşlar",23,true,ink);
    final JComboBox<String> from=new JComboBox<>(),to=new JComboBox<>(),date=new JComboBox<>(),air=new JComboBox<>();
    final JComboBox<String> order=new JComboBox<>(new String[]{"Kalkış zamanı","En düşük fiyat"});
    final JButton search=action("Uçuş ara   →",this::render,coral);
    final List<JComboBox<String>> filters=List.of(from,to,date,air);
    final JPanel page=new JPanel(new BorderLayout());
    final JScrollPane scroll=Theme.createDarkScrollPane(page);
    static Font face(int size,boolean bold){return new Font("Segoe UI",bold?Font.BOLD:Font.PLAIN,size);}
    static JLabel label(String v,int n,boolean b,Color c){JLabel l=new JLabel(v);l.setFont(face(n,b));l.setForeground(c);return l;}
    static JButton action(String text,Runnable r,Color bg){
        JButton b=new JButton(text){
            protected void paintComponent(Graphics graphics){
                Graphics2D g=(Graphics2D)graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(bg!=null||getModel().isRollover()||hasFocus()){
                    Color base=bg==null?Theme.BG_CARD:bg;
                    g.setColor(getModel().isPressed()?base.darker():getModel().isRollover()&&bg!=null?base.darker():base);
                    g.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                }
                g.dispose();super.paintComponent(graphics);
            }
        };
        b.setBorder(new EmptyBorder(8,15,8,15));b.setOpaque(false);b.setContentAreaFilled(false);
        b.setFont(face(15,true));b.setForeground(bg==null||bg==Theme.BG_CARD?ink:Color.WHITE);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.addActionListener(e->r.run());return b;
    }
    JourneyPanel(AirportService service,Consumer<String> buy){
        super(new BorderLayout());this.service=service;this.buy=buy;
        page.setBackground(Theme.BG_DARK);scroll.getVerticalScrollBar().setUnitIncrement(35);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll);
        JPanel hero=new JPanel(new BorderLayout()){
            protected void paintComponent(Graphics g){super.paintComponent(g);Skyline.draw((Graphics2D)g,getWidth());}
        };
        hero.setBackground(Theme.BG_DARK);hero.setPreferredSize(new Dimension(100,348));
        hero.setBorder(new EmptyBorder(0,0,8,0));
        JPanel form=new Rounded();form.setLayout(new GridBagLayout());form.setBorder(new EmptyBorder(22,24,22,24));
        GridBagConstraints gc=new GridBagConstraints();gc.gridy=0;gc.fill=GridBagConstraints.BOTH;gc.insets=new Insets(0,5,0,5);
        String[] names={"Nereden","Nereye","Gidiş tarihi","Havayolu"};
        for(int i=0;i<4;i++){
            JComboBox<String> cb=filters.get(i);style(cb);
            JPanel field=new JPanel(new BorderLayout());field.setOpaque(false);
            field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE),new EmptyBorder(7,13,6,9)));
            field.add(label(names[i],13,false,Theme.TEXT_MUTED),BorderLayout.NORTH);
            field.add(cb);field.setPreferredSize(new Dimension(150,66));field.setMinimumSize(new Dimension(132,66));
            gc.weightx=i<2?1.5:1;form.add(field,gc);
        }
        gc.weightx=0;search.setPreferredSize(new Dimension(157,66));search.setFont(face(17,true));form.add(search,gc);
        JPanel wrap=new JPanel(new BorderLayout());wrap.setOpaque(false);wrap.add(form);
        hero.add(wrap,BorderLayout.SOUTH);page.add(hero,BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,14));body.setOpaque(false);
        JPanel tools=new JPanel();tools.setLayout(new BoxLayout(tools,BoxLayout.X_AXIS));tools.setOpaque(false);
        tools.add(title);
        tools.add(Box.createHorizontalStrut(24));
        tools.add(action("Ankara Esenboğa → Belgrad",()->{
            Flight demo=service.getFlight("AO205");
            filters.forEach(b->b.setSelectedIndex(0));
            from.setSelectedItem(demo.getOrigin());
            to.setSelectedItem(demo.getDestination());
            render();
        },Theme.BG_CARD));
        tools.add(Box.createHorizontalGlue());
        tools.add(action("Filtreleri temizle",()->{filters.forEach(b->b.setSelectedIndex(0));render();},null));
        tools.add(Box.createHorizontalStrut(20));style(order);order.setPreferredSize(new Dimension(184,38));order.setMaximumSize(new Dimension(184,38));order.setBackground(Theme.BG_DARK);
        order.setMinimumSize(new Dimension(184,38));order.addActionListener(e->render());tools.add(order);
        results.setOpaque(false);results.setLayout(new BoxLayout(results,BoxLayout.Y_AXIS));
        body.add(tools,BorderLayout.NORTH);body.add(results);page.add(body);
        page.addComponentListener(new java.awt.event.ComponentAdapter(){
            public void componentResized(java.awt.event.ComponentEvent e){
                int m=margin(page.getWidth());wrap.setBorder(new EmptyBorder(0,m,0,m));body.setBorder(new EmptyBorder(15,m,28,m));
            }
        });
        wrap.setBorder(new EmptyBorder(0,52,0,52));body.setBorder(new EmptyBorder(15,52,28,52));
        refresh();
    }
    static int margin(int w){return Math.max(w/20,(w-1320)/2);}
    static void style(JComboBox<String> c){
        c.setFont(face(15,true));c.setBackground(Color.WHITE);c.setForeground(ink);
        c.setUI(new BasicComboBoxUI(){
            public void paintCurrentValueBackground(Graphics g,Rectangle bounds,boolean focus){}
            protected JButton createArrowButton(){JButton b=new JButton("▾");b.setFont(new Font("Dialog",0,15));b.setContentAreaFilled(false);b.setBorder(null);b.setForeground(ocean);return b;}
        });c.setBorder(null);c.setMaximumRowCount(12);
        c.setRenderer(new DefaultListCellRenderer(){
            public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                super.getListCellRendererComponent(list,value,index,selected,focus);
                String s=String.valueOf(value);if(c.getName()!=null&&c.getName().equals("date"))s=pretty(s);
                if(s.equals("ESB - Ankara"))s="ESB - Ankara Esenboğa"; if(s.equals("BEG - Belgrad"))s="BEG - Belgrad, Sırbistan";setText(s.replace(" - ","  ·  "));setBorder(index<0?null:new EmptyBorder(7,9,7,9));
                setForeground(ink);setBackground(selected?Theme.BG_CARD:c.getBackground());return this;
            }
        });
    }
    static String pretty(String date){
        try{return LocalDate.parse(date).format(DateTimeFormatter.ofPattern("d MMM yyyy",tr));}catch(Exception e){return date;}
    }
    static boolean available(Flight f){return switch(f.getStatus()){case CANCELLED,DEPARTED,GATE_CLOSED->false;default->true;};}
    void refresh(){
        date.setName("date");String[] any={"Tüm kalkışlar","Tüm varışlar","Tüm tarihler","Tüm havayolları"};
        for(int i=0;i<4;i++){
            int n=i;var cb=filters.get(i);Object old=cb.getSelectedItem();cb.removeAllItems();cb.addItem(any[i]);
            service.getAllFlights().stream().filter(JourneyPanel::available).map(f->fields(f)[n]).distinct().sorted().forEach(cb::addItem);
            if(old!=null)cb.setSelectedItem(old);
        }render();
    }
    String[] fields(Flight f){return new String[]{f.getOrigin(),f.getDestination(),f.getDepartureDate(),f.getAirline()};}
    void render(){
        results.removeAll();List<Flight> flights=new ArrayList<>();
        outer: for(Flight f:service.getAllFlights()){
            if(!available(f))continue;
            for(int i=0;i<4;i++)if(filters.get(i).getSelectedIndex()>0&&!fields(f)[i].equals(filters.get(i).getSelectedItem()))continue outer;
            flights.add(f);
        }
        flights.sort(order.getSelectedIndex()==1?Comparator.comparingDouble(Flight::getCurrentDynamicBasePrice):Comparator.comparing(Flight::getDepartureDate).thenComparing(Flight::getEstimatedTime));
        title.setText("Uçuşlar  ("+flights.size()+")");
        if(flights.isEmpty())results.add(label("Bu seçimle eşleşen sefer yok. Filtreleri temizleyerek diğer uçuşlara bakabilirsin.",16,false,ink));
        for(Flight f:flights){results.add(row(f));results.add(Box.createVerticalStrut(10));}
        results.revalidate();results.repaint();
    }
    JPanel row(Flight f){
        JPanel p=new Rounded();p.setLayout(new BoxLayout(p,BoxLayout.X_AXIS));p.setBorder(new EmptyBorder(12,23,12,23));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,92));p.setPreferredSize(new Dimension(920,92));
        if ("AeroOps".equalsIgnoreCase(f.getAirline())) {
            p.add(new JLabel(new Stork(38)));
            p.add(Box.createHorizontalStrut(10));
            p.add(pair(f.getAirline(),f.getFlightNumber(),117,16));
        } else p.add(pair(f.getAirline(),f.getFlightNumber(),165,16));p.add(Box.createHorizontalGlue());
        p.add(pair(f.getEstimatedTime(),pretty(f.getDepartureDate()),122,23));p.add(Box.createHorizontalGlue());
        p.add(place(f.getOrigin()));JPanel route=new JPanel(){
            protected void paintComponent(Graphics g){
                Graphics2D q=(Graphics2D)g.create();q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int y=getHeight()/2,x=(getWidth()-14)/2;
                q.setColor(Theme.BORDER_SUBTLE);q.drawLine(0,y,x-16,y);q.drawLine(x+16,y,2*x,y);
                q.setColor(ocean);q.translate(x,y);
                q.fillPolygon(new int[]{-12,-8,-1,-6,-3,5,12,14,12,5,-3,-6,-1,-8,-12,-10},new int[]{-6,-2,-2,-11,-11,-2,-2,0,2,2,11,11,2,2,6,0},16);
                q.dispose();
            }
        };route.setOpaque(false);route.setPreferredSize(new Dimension(110,36));route.setMaximumSize(new Dimension(110,36));p.add(route);p.add(place(f.getDestination()));
        p.add(Box.createHorizontalGlue());p.add(pair(String.format(tr,"%,.0f TL",f.getCurrentDynamicBasePrice()),"Taban fiyat",125,21));
        JButton pick=action("Seç   →",()->buy.accept(f.getFlightNumber()),ocean);
        pick.setMaximumSize(new Dimension(102,44));p.add(pick);return p;
    }
    JPanel place(String s){String[] a=s.split(" - ",2);return pair(a[0],a.length>1?a[1]:"",119,21);}
    JPanel pair(String top,String bottom,int width,int size){
        JPanel p=new JPanel(new GridLayout(2,1));p.setOpaque(false);p.setMaximumSize(new Dimension(width,56));
        p.setPreferredSize(new Dimension(width,56));JLabel a=label(top,size,true,ink),b=label(bottom,13,false,Theme.TEXT_MUTED);
        a.setToolTipText(top);b.setToolTipText(bottom);p.add(a);p.add(b);return p;
    }
    static class Rounded extends JPanel{
        Rounded(){setOpaque(false);}
        protected void paintComponent(Graphics g){
            Graphics2D q=(Graphics2D)g.create();q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            q.setColor(new Color(13,41,77,14));q.fillRoundRect(0,3,getWidth(),getHeight()-3,24,24);
            q.setColor(Color.WHITE);q.fillRoundRect(0,0,getWidth(),getHeight()-3,24,24);q.dispose();
        }
    }
}
