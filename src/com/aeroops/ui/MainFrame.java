package com.aeroops.ui;

import com.aeroops.service.AirportService;
import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;

public class MainFrame extends JFrame {
    private final AirportService service = new AirportService();
    private final CardLayout layout = new CardLayout();
    private final JPanel pages = new JPanel(layout);
    private final LinkedHashMap<String,JButton> nav = new LinkedHashMap<>();
    private final CheckInPanel tickets = new CheckInPanel(service,this::refresh,false);
    private final GateBoardingPanel gate = new GateBoardingPanel(service,this::refresh);
    private final AdminOccPanel admin = new AdminOccPanel(service,this::refresh);
    private final BookingPanel sale = new BookingPanel(service,t -> {
        refresh(); tickets.registerOwnedTicket(t); open("tickets");
    });
    private final FidsPanel board = new FidsPanel(service,this::buy);
    final JourneyPanel home = new JourneyPanel(service,this::buy);

    public MainFrame(){
        super("AeroOps   /   Uçuş ve bilet işlemleri");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120,675));
        Rectangle r=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1460,r.width),Math.min(930,r.height));
        setLocationRelativeTo(null);
        JPanel header=new JPanel();
        header.setBackground(Color.WHITE);
        header.setLayout(new BoxLayout(header,BoxLayout.X_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(0,30,0,30));
        JButton logo=JourneyPanel.action("AeroOps",()->open("home"),null);
        logo.setFont(JourneyPanel.face(26,true));
        logo.setIcon(new Stork(54)); setIconImage(new Stork(256).image());
        logo.setIconTextGap(11);
        header.add(logo);header.add(Box.createHorizontalGlue());
        tab(header,"home","Uçak bileti");
        tab(header,"sale","Rezervasyon");
        tab(header,"tickets","Biletlerim ve check-in");
        tab(header,"board","Uçuş durumu");
        header.add(Box.createHorizontalGlue());
        JButton staff=JourneyPanel.action("Personel  ▼",()->{},Theme.BG_CARD);
        JPopupMenu menu=new JPopupMenu();
        for(String key:new String[]{"gate","admin"}){
            JMenuItem item=new JMenuItem(key.equals("gate")?"Kapı kontrolü":"Operasyon merkezi");
            item.addActionListener(e->{
                if(key.equals("gate")){
                    JPasswordField input=new JPasswordField(18); AeroUI.input(input);
                    if(JOptionPane.showConfirmDialog(this,input,"Personel parolası",JOptionPane.OK_CANCEL_OPTION)!=0)return;
                    if(!service.verifyAdminPassword(new String(input.getPassword()))){
                        JOptionPane.showMessageDialog(this,"Parola hatalı.");return;
                    }
                    gate.refreshFlights();
                }
                open(key);
            });
            item.setBackground(Color.WHITE);item.setForeground(AeroUI.INK);item.setFont(JourneyPanel.face(15,true));item.setBorder(BorderFactory.createEmptyBorder(12,20,12,20));menu.add(item);
        }
        staff.setFont(new Font("Dialog",Font.BOLD,13));staff.addActionListener(e->menu.show(staff,0,staff.getHeight()));
        staff.setMaximumSize(new Dimension(124,39));header.add(staff);
        header.setPreferredSize(new Dimension(1080,72));add(header,BorderLayout.NORTH);
        pages.add(home,"home");pages.add(AeroUI.page(sale,"Rezervasyon","Tarifeni seç, yolcu bilgilerini gir ve koltuğunu ayır."),"sale");pages.add(AeroUI.page(tickets,"Biletlerim ve check-in","Biletini bul, seyahat bilgilerini güncelle ve biniş kartını al."),"tickets");
        pages.add(AeroUI.page(board,"Uçuş durumu","Kalkış saatlerini, kapı bilgilerini ve gecikmeleri takip et."),"board");pages.add(AeroUI.page(gate,"Kapı kontrolü","Seferi seç ve yolcunun rezervasyon kodunu doğrula."),"gate");pages.add(AeroUI.page(admin,"Operasyon merkezi","Sefer planlama, yolcu işlemleri ve finansal raporlar"),"admin");
        add(pages);open("home");
    }
    private void tab(JPanel bar,String k,String label){
        JButton b=JourneyPanel.action(label,()->open(k),null);
        b.setMaximumSize(new Dimension(b.getPreferredSize().width+32,72));
        nav.put(k,b);bar.add(b);bar.add(Box.createHorizontalStrut(28));
    }
    void open(String k){
        if(k.equals("home"))home.refresh();
        nav.forEach((id,b)->{
            boolean active=id.equals(k);
            b.setForeground(active?Theme.ACCENT_BLUE:Theme.TEXT_LIGHT);
            b.setBorder(BorderFactory.createMatteBorder(3,0,3,0,Color.WHITE));
            if(active)b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(3,0,0,0),BorderFactory.createMatteBorder(0,0,3,0,Theme.ACCENT_BLUE)));
        });
        layout.show(pages,k);
    }
    private void buy(String no){sale.startFlight(no);open("sale");}
    private void refresh(){
        board.refreshData();sale.refreshFlights();tickets.refreshOwnPnrList();
        gate.refreshFlights();admin.refreshAllAdminViews();home.refresh();
    }
}
