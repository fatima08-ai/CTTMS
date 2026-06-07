import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.Timer; 
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.text.*;

public class CyberDashboardViewer {

    static final Color BG_DEEP      = new Color(8, 10, 16);
    static final Color BG_PANEL     = new Color(14, 18, 28);
    static final Color BG_CARD      = new Color(20, 26, 40);
    static final Color BG_HEADER    = new Color(12, 16, 26);
    static final Color BG_INPUT     = new Color(10, 14, 22);
    static final Color NEON_GREEN   = new Color(0, 255, 128);
    static final Color NEON_BLUE    = new Color(0, 180, 255);
    static final Color NEON_CYAN    = new Color(0, 230, 210);
    static final Color NEON_PURPLE  = new Color(180, 100, 255);
    static final Color ALERT_RED    = new Color(255, 55, 85);
    static final Color ALERT_ORANGE = new Color(255, 140, 0);
    static final Color WARN_YELLOW  = new Color(255, 210, 0);
    static final Color MUTED_GRAY   = new Color(70, 88, 112);
    static final Color TEXT_PRIMARY = new Color(210, 225, 245);
    static final Color TEXT_DIM     = new Color(110, 130, 158);
    static final Color TEXT_BRIGHT  = new Color(240, 248, 255);

    static final Font FONT_MONO_LG = new Font("Monospaced", Font.BOLD, 13);
    static final Font FONT_MONO_MD = new Font("Monospaced", Font.PLAIN, 12);
    static final Font FONT_MONO_SM = new Font("Monospaced", Font.PLAIN, 11);
    static final Font FONT_MONO_XS = new Font("Monospaced", Font.PLAIN, 10);
    static final Font FONT_LABEL   = new Font("SansSerif", Font.BOLD, 12);
    static final Font FONT_SMALL   = new Font("SansSerif", Font.PLAIN, 11);

    private JFrame mainFrame;
    private JPanel cardContainer;
    private CardLayout cardLayout;
    private LoginPanel loginPanel;
    private DashboardPanel dashboardPanel;
    private BackendEngine.SystemBootstrap backend;
    private BackendEngine.User currentUser;

    public CyberDashboardViewer(BackendEngine.SystemBootstrap backend) { this.backend = backend; }

    public void launch() {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) {}
            setupFrame();
        });
    }

    private void setupFrame() {
        mainFrame = new JFrame("CTTMS — Cybersecurity Training & Threat Monitoring System  v" + BackendEngine.VERSION);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setMinimumSize(new Dimension(1366, 768));
        mainFrame.setPreferredSize(new Dimension(1600, 950));
        cardLayout = new CardLayout();
        cardContainer = new JPanel(cardLayout);
        cardContainer.setBackground(BG_DEEP);
        loginPanel     = new LoginPanel(this);
        dashboardPanel = new DashboardPanel(this);
        cardContainer.add(loginPanel,     "LOGIN");
        cardContainer.add(dashboardPanel, "DASHBOARD");
        mainFrame.setContentPane(cardContainer);
        mainFrame.pack();
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
        cardLayout.show(cardContainer, "LOGIN");
    }

    void onLoginSuccess(BackendEngine.User user) {
        this.currentUser = user;
        dashboardPanel.initForUser(user);
        cardLayout.show(cardContainer, "DASHBOARD");
    }

    void onLogout() {
        backend.getAuthManager().endSession();
        currentUser = null;
        loginPanel.reset();
        cardLayout.show(cardContainer, "LOGIN");
    }

    BackendEngine.SystemBootstrap getBackend() { return backend; }
    BackendEngine.User getCurrentUser()        { return currentUser; }
    JFrame getMainFrame()                      { return mainFrame; }

    static JPanel card(String title, Color accent) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_CARD);
        p.setBorder(new CompoundBorder(new GlowBorder(accent, 1), new EmptyBorder(10, 12, 10, 12)));
        if (title != null && !title.isEmpty()) {
            JLabel lbl = new JLabel("▸  " + title);
            lbl.setFont(FONT_LABEL); lbl.setForeground(accent); lbl.setBorder(new EmptyBorder(0, 0, 7, 0));
            p.add(lbl, BorderLayout.NORTH);
        }
        return p;
    }

    static JButton cyberBtn(String text, Color fg, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getModel().isPressed() ? bg.darker().darker() : getModel().isRollover() ? bg.brighter() : bg;
                g2.setColor(fill); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.setColor(fg); g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        b.setFont(FONT_LABEL); b.setForeground(fg); b.setBackground(bg);
        b.setBorderPainted(false); b.setFocusPainted(false); b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(160, 34));
        return b;
    }

    static JTextField styledField(Color accent) {
        JTextField f = new JTextField();
        f.setBackground(BG_INPUT); f.setForeground(NEON_GREEN); f.setCaretColor(NEON_GREEN);
        f.setFont(FONT_MONO_MD); f.setOpaque(true);
        f.setBorder(new CompoundBorder(new GlowBorder(accent, 1), new EmptyBorder(7, 10, 7, 10)));
        return f;
    }

    static JPasswordField styledPass(Color accent) {
        JPasswordField f = new JPasswordField();
        f.setBackground(BG_INPUT); f.setForeground(NEON_GREEN); f.setCaretColor(NEON_GREEN);
        f.setFont(FONT_MONO_MD); f.setOpaque(true);
        f.setBorder(new CompoundBorder(new GlowBorder(accent, 1), new EmptyBorder(7, 10, 7, 10)));
        return f;
    }

    static void styleScrollBar(JScrollPane scroll, Color accent) {
        scroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() { thumbColor = accent; trackColor = BG_CARD; }
            @Override protected JButton createDecreaseButton(int o) { JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
            @Override protected JButton createIncreaseButton(int o) { JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
        });
    }

    static class GlowBorder extends AbstractBorder {
        private final Color c; private final int t;
        GlowBorder(Color c, int t) { this.c = c; this.t = t; }
        @Override public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 55));
            g2.setStroke(new BasicStroke(t+2)); g2.drawRoundRect(x+1, y+1, w-3, h-3, 4, 4);
            g2.setColor(c); g2.setStroke(new BasicStroke(t)); g2.drawRoundRect(x, y, w-1, h-1, 4, 4);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(t+3, t+3, t+3, t+3); }
    }

    static class MatrixRain {
        private final char[][] grid; private final float[] speeds, offsets; private final Color[] cols;
        private static final int C=110,R=60,CW=13,CH=15;
        private static final char[] CS="01アイウエオカキクケコABCDEFGHIJKLMNOPQRSTUVWXYZ#$%&".toCharArray();
        private final Random rnd=new Random(); private final Timer timer; private final JComponent owner;
        MatrixRain(JComponent owner) {
            this.owner=owner; grid=new char[C][R]; speeds=new float[C]; offsets=new float[C]; cols=new Color[C];
            for(int c=0;c<C;c++){speeds[c]=0.25f+rnd.nextFloat()*0.65f;offsets[c]=rnd.nextFloat()*R;
                cols[c]=rnd.nextBoolean()?NEON_GREEN:NEON_BLUE;for(int r=0;r<R;r++)grid[c][r]=CS[rnd.nextInt(CS.length)];}
            timer=new Timer(55,e->{tick();owner.repaint();}); timer.start();
        }
        private void tick(){for(int c=0;c<C;c++){offsets[c]+=speeds[c];if(offsets[c]>R)offsets[c]=-rnd.nextInt(R/2);
            if(rnd.nextInt(7)==0)grid[c][rnd.nextInt(R)]=CS[rnd.nextInt(CS.length)];}}
        void paint(Graphics g,int w,int h){
            Graphics2D g2=(Graphics2D)g.create(); g2.setFont(new Font("Monospaced",Font.PLAIN,11));
            for(int c=0;c<C&&c*CW<w;c++){int head=(int)offsets[c];for(int r=0;r<R&&r*CH<h;r++){
                float dist=Math.abs(r-head);if(dist>22)continue;float alpha=Math.max(0,1f-dist/22f);
                Color base=cols[c];Color col=r==head?new Color(200,255,220,(int)(alpha*255))
                    :new Color(base.getRed(),base.getGreen(),base.getBlue(),(int)(alpha*160));
                g2.setColor(col);g2.drawString(String.valueOf(grid[c][r]),c*CW,r*CH+CH);}} g2.dispose();}
        void stop(){timer.stop();}
    }

    static class TerminalPane extends JTextPane {
        TerminalPane() {
            setBackground(new Color(6,9,15)); setForeground(NEON_GREEN); setFont(FONT_MONO_MD);
            setEditable(false); setOpaque(true); setBorder(new EmptyBorder(8,10,8,10)); setCaretColor(NEON_GREEN);
        }
        void appendLine(String text, Color color) {
            SwingUtilities.invokeLater(()->{
                StyledDocument doc=getStyledDocument(); Style s=addStyle("s"+System.nanoTime(),null);
                StyleConstants.setForeground(s,color); StyleConstants.setFontFamily(s,"Monospaced"); StyleConstants.setFontSize(s,12);
                try{doc.insertString(doc.getLength(),text+"\n",s);setCaretPosition(doc.getLength());}catch(Exception ignored){}
            });
        }
        void clear(){SwingUtilities.invokeLater(()->setText(""));}
    }

    static class StatCard extends JPanel {
        private final JLabel valLbl;
        StatCard(String title,String val,Color accent){
            setBackground(BG_CARD); setBorder(new CompoundBorder(new GlowBorder(accent,1),new EmptyBorder(10,14,10,14)));
            setLayout(new BorderLayout(2,2));
            JLabel t=new JLabel(title);t.setFont(FONT_MONO_XS);t.setForeground(TEXT_DIM);
            valLbl=new JLabel(val);valLbl.setFont(new Font("Monospaced",Font.BOLD,24));valLbl.setForeground(accent);
            add(t,BorderLayout.NORTH);add(valLbl,BorderLayout.CENTER);
        }
        void set(String v){SwingUtilities.invokeLater(()->valLbl.setText(v));}
    }

    static class PulsingDot extends JPanel {
        private float alpha=1f;private boolean growing=false;private final Color color;
        PulsingDot(Color color){this.color=color;setOpaque(false);setPreferredSize(new Dimension(10,10));
            new Timer(55,e->{alpha+=growing?0.07f:-0.07f;if(alpha>=1f){alpha=1f;growing=false;}
                if(alpha<=0.15f){alpha=0.15f;growing=true;}repaint();}).start();}
        @Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(color.getRed(),color.getGreen(),color.getBlue(),(int)(alpha*255)));
            g2.fillOval(0,1,9,9);g2.dispose();}
    }

    // ═══════════════════════════════════════════════════════════
    // ATTACK ANIMATION PANEL
    // ═══════════════════════════════════════════════════════════
    static class AttackAnimPanel extends JPanel {
        private Timer animTimer;
        private float progress=0f,shield=1f,mitmAttackerX=0f,interceptAlpha=0f,emailProgress=0f;
        private boolean breached=false,active=false,done=false,mitmPositioned=false,emailClicked=false;
        private int tick=0,bfAttempt=0,sqlTokenIdx=0;
        private BackendEngine.AttackType currentType;
        private Runnable onComplete;
        private final Random rnd=new Random();
        private final List<float[]> particles=new ArrayList<>();
        private final List<float[]> ddosNodes=new ArrayList<>();
        private final List<String> sqlTokens=new ArrayList<>();
        private int[] encryptedFiles;
        private static final int FILE_COUNT=16;

        AttackAnimPanel(){setBackground(BG_DEEP);setMinimumSize(new Dimension(400,200));}

        void start(BackendEngine.AttackType type,boolean breach,Runnable cb){
            this.currentType=type;this.breached=breach;this.onComplete=cb;
            progress=0f;shield=1f;active=true;done=false;tick=0;
            mitmPositioned=false;mitmAttackerX=0f;interceptAlpha=0f;
            emailProgress=0f;emailClicked=false;bfAttempt=0;sqlTokenIdx=0;
            particles.clear();ddosNodes.clear();sqlTokens.clear();
            encryptedFiles=new int[FILE_COUNT];
            if(type==BackendEngine.AttackType.DDOS)
                for(int i=0;i<18;i++)ddosNodes.add(new float[]{rnd.nextFloat()*0.22f,0.08f+rnd.nextFloat()*0.84f,rnd.nextFloat(),1.5f+rnd.nextFloat()*2.5f});
            if(type==BackendEngine.AttackType.SQL_INJECTION)
                sqlTokens.addAll(Arrays.asList("'","OR","'1'","=","'1","UNION","SELECT","*","FROM","users","--"));
            for(int i=0;i<30;i++)particles.add(new float[]{rnd.nextFloat(),rnd.nextFloat()*1.6f-0.3f,2f+rnd.nextFloat()*3f,rnd.nextFloat()});
            if(animTimer!=null)animTimer.stop();
            animTimer=new Timer(40,e->{tickAnim();repaint();});animTimer.start();
        }

        private void tickAnim(){
            tick++;progress=Math.min(1f,progress+0.012f);
            if(tick>25)shield=Math.max(breached?0.04f:0.32f,shield-0.018f);
            if(currentType==BackendEngine.AttackType.BRUTE_FORCE&&tick%12==0)bfAttempt++;
            if(currentType==BackendEngine.AttackType.MITM){
                if(!mitmPositioned)mitmAttackerX=Math.min(0.5f,mitmAttackerX+0.015f);
                if(mitmAttackerX>=0.48f){mitmPositioned=true;interceptAlpha=Math.min(1f,interceptAlpha+0.04f);}
            }
            if(currentType==BackendEngine.AttackType.PHISHING){
                emailProgress=Math.min(1f,emailProgress+0.015f);
                if(emailProgress>0.6f&&!emailClicked&&breached)emailClicked=true;
            }
            if(currentType==BackendEngine.AttackType.RANSOMWARE&&tick%6==0){
                int idx=rnd.nextInt(FILE_COUNT);
                encryptedFiles[idx]=(!breached&&tick>50)?2:1;
            }
            if(currentType==BackendEngine.AttackType.SQL_INJECTION&&tick%15==0&&sqlTokenIdx<sqlTokens.size())sqlTokenIdx++;
            if(tick>120&&!done){done=true;active=false;animTimer.stop();if(onComplete!=null)SwingUtilities.invokeLater(onComplete);}
        }

        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            g2.setColor(BG_DEEP);g2.fillRect(0,0,w,h);
            if(currentType==null){g2.dispose();return;}
            switch(currentType){
                case DDOS:          drawDDoS(g2,w,h);        break;
                case MITM:          drawMITM(g2,w,h);        break;
                case SQL_INJECTION: drawSQLi(g2,w,h);        break;
                case RANSOMWARE:    drawRansomware(g2,w,h);  break;
                case PHISHING:      drawPhishing(g2,w,h);    break;
                case BRUTE_FORCE:   drawBruteForce(g2,w,h); break;
            }
            drawStatusBar(g2,w,h);
            g2.dispose();
        }

        private void drawDDoS(Graphics2D g2,int w,int h){
            int tX=(int)(w*0.78f),tY=h/2,tR=36;
            for(float[] n:ddosNodes){
                int nx=(int)(w*0.05f+w*0.14f*n[0]),ny=(int)(h*n[1]);
                g2.setColor(new Color(255,60,60,160));g2.fillOval(nx-7,ny-7,14,14);
                g2.setColor(ALERT_RED);g2.setStroke(new BasicStroke(1f));g2.drawOval(nx-7,ny-7,14,14);
                float pt=(progress+n[2])%1.0f;
                if(pt<0.92f){
                    float px=nx+(tX-nx)*pt,py=ny+(tY-ny)*pt;
                    float a=pt<0.1f?pt*10f:pt>0.82f?(1f-pt)*5.5f:1f;
                    g2.setColor(new Color(255,90,60,(int)(a*220)));
                    int ps=(int)n[3];g2.fillOval((int)px-ps/2,(int)py-ps/2,ps,ps);
                }
            }
            g2.setColor(new Color(255,60,60,25));g2.setStroke(new BasicStroke(0.5f));
            for(int i=0;i<ddosNodes.size()-1;i++){
                float[] a=ddosNodes.get(i),b=ddosNodes.get((i+1)%ddosNodes.size());
                g2.drawLine((int)(w*0.05f+w*0.14f*a[0]),(int)(h*a[1]),(int)(w*0.05f+w*0.14f*b[0]),(int)(h*b[1]));
            }
            nodeLabel(g2,(int)(w*0.10f),h/2,"BOTNET","18 NODES",ALERT_RED);
            shieldNode(g2,tX,tY,tR,shield,"TARGET","SERVER");
            healthBar(g2,tX-50,tY+tR+14,100,9,shield);
        }

        private void drawMITM(Graphics2D g2,int w,int h){
            int cX=(int)(w*0.12f),cY=h/2,sX=(int)(w*0.88f),sY=h/2;
            int aX=(int)(mitmAttackerX*w+w*0.22f),aY=h/2-64;
            g2.setColor(new Color(80,80,80,50));g2.setStroke(new BasicStroke(1f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND,0,new float[]{6,6},0));
            g2.drawLine(cX,cY,sX,sY);
            simpleNode(g2,cX,cY,26,NEON_CYAN,"CLIENT","");
            shieldNode(g2,sX,sY,28,shield,"SERVER","");
            healthBar(g2,sX-45,sY+42,90,8,shield);
            if(mitmAttackerX>0.01f){
                Color aColor=mitmPositioned?ALERT_RED:ALERT_ORANGE;
                simpleNode(g2,aX,aY,26,aColor,"ATTACKER","");
                if(mitmPositioned){
                    g2.setColor(new Color(255,55,85,(int)(interceptAlpha*170)));g2.setStroke(new BasicStroke(2f));
                    g2.drawLine(cX,cY,aX,aY);g2.drawLine(aX,aY,sX,sY);
                    g2.setFont(FONT_MONO_XS);g2.setColor(new Color(255,55,85,(int)(interceptAlpha*210)));
                    g2.drawString("◀ ARP POISONED ▶",aX-46,aY-16);
                    float pt=(progress*1.4f)%1.0f;
                    if(pt<0.5f){float t2=pt/0.5f;float px=cX+(aX-cX)*t2,py=cY+(aY-cY)*t2;
                        g2.setColor(new Color(255,210,0,200));g2.fillOval((int)px-5,(int)py-5,10,10);}
                    else{float t2=(pt-0.5f)/0.5f;float px=aX+(sX-aX)*t2,py=aY+(sY-aY)*t2;
                        g2.setColor(new Color(255,140,0,200));g2.fillOval((int)px-5,(int)py-5,10,10);}
                    if(interceptAlpha>0.65f){g2.setFont(FONT_MONO_XS);g2.setColor(new Color(255,210,0,(int)(interceptAlpha*190)));
                        g2.drawString("DECRYPTING STREAM...",aX-52,aY+44);}
                    if(interceptAlpha>0.85f&&breached){g2.setFont(FONT_MONO_XS);g2.setColor(ALERT_RED);
                        g2.drawString("SESSION TOKEN CLONED",aX-54,aY+57);}
                }else{
                    g2.setColor(ALERT_ORANGE);g2.setStroke(new BasicStroke(1.5f));
                    g2.drawLine(cX+28,cY-8,aX,aY+28);
                    g2.setFont(FONT_MONO_XS);g2.setColor(ALERT_ORANGE);g2.drawString("MOVING IN...",cX+35,cY-18);
                }
            }
        }

        private void drawSQLi(Graphics2D g2,int w,int h){
            int aX=(int)(w*0.10f),aY=h/2,appX=(int)(w*0.47f),appY=h/2,dX=(int)(w*0.80f),dY=h/2;
            simpleNode(g2,aX,aY,24,ALERT_RED,"ATTACKER","");
            simpleNode(g2,appX,appY,24,WARN_YELLOW,"WEB APP","");
            shieldNode(g2,dX,dY,30,shield,"DATABASE","");
            healthBar(g2,dX-46,dY+44,92,8,shield);
            g2.setColor(new Color(200,200,80,60));g2.setStroke(new BasicStroke(1f));
            g2.drawLine(aX+26,aY,appX-26,appY);g2.drawLine(appX+26,appY,dX-32,dY);
            float pt1=(progress*1.3f)%1.0f;
            float px1=aX+(appX-aX)*Math.min(pt1*2,1f),py1=aY+(float)Math.sin(pt1*Math.PI)*(-22f);
            g2.setColor(new Color(255,210,0,190));g2.fillRect((int)px1-4,(int)py1-4,8,8);
            g2.setFont(FONT_MONO_XS);
            for(int i=0;i<Math.min(sqlTokenIdx,sqlTokens.size());i++){
                float t=(float)i/sqlTokens.size();
                float pxT=appX+(dX-appX)*Math.min((progress-t*0.3f)*2.2f,1f);
                float pyT=appY-28+i*12f;
                if(pxT>appX+10){g2.setColor(new Color(255,210,0,175));g2.drawString(sqlTokens.get(i),(int)pxT,(int)pyT);}
            }
        }

        private void drawRansomware(Graphics2D g2,int w,int h){
            int cols=8,rows=2,cellW=38,cellH=42;
            int startX=w/2-(cols*cellW)/2,startY=h/2-rows*cellH/2-8;
            for(int r=0;r<rows;r++){for(int c=0;c<cols;c++){
                int idx=r*cols+c,fx=startX+c*cellW+3,fy=startY+r*cellH+3,fw=cellW-6,fh=cellH-7;
                Color fc=idx<FILE_COUNT&&encryptedFiles[idx]==1?new Color(255,55,85,200)
                    :idx<FILE_COUNT&&encryptedFiles[idx]==2?new Color(0,255,128,170):new Color(38,52,78);
                g2.setColor(fc);g2.fillRoundRect(fx,fy,fw,fh,4,4);
                g2.setColor(new Color(255,255,255,25));g2.setStroke(new BasicStroke(1f));g2.drawRoundRect(fx,fy,fw,fh,4,4);
                if(idx<FILE_COUNT&&encryptedFiles[idx]==1){g2.setFont(new Font("Dialog",Font.PLAIN,11));
                    g2.setColor(Color.WHITE);g2.drawString("X",fx+fw/2-3,fy+fh/2+4);}
            }}
            long enc=0;for(int f:encryptedFiles)if(f==1)enc++;
            float pct=(float)enc/FILE_COUNT;
            g2.setColor(new Color(28,36,52));g2.fillRoundRect(startX,startY+rows*cellH+10,cols*cellW,10,4,4);
            g2.setColor(ALERT_RED);g2.fillRoundRect(startX,startY+rows*cellH+10,(int)(cols*cellW*pct),10,4,4);
            g2.setFont(FONT_MONO_XS);g2.setColor(ALERT_ORANGE);
            g2.drawString(String.format("AES-256 ENCRYPTING: %.0f%%  (%d / %d files)",pct*100,enc,FILE_COUNT),startX,startY+rows*cellH+34);
            if(breached&&progress>0.84f){g2.setFont(new Font("Monospaced",Font.BOLD,13));g2.setColor(ALERT_RED);
                g2.drawString("README_LOCKED.txt — DEMAND: 4.2 BTC",startX,startY-14);}
            if(!breached&&progress>0.84f){g2.setFont(new Font("Monospaced",Font.BOLD,12));g2.setColor(NEON_GREEN);
                g2.drawString("EDR BLOCKED — PROCESS KILLED — ROLLBACK INITIATED",startX-10,startY-14);}
        }

        private void drawPhishing(Graphics2D g2,int w,int h){
            int vX=(int)(w*0.75f),vY=h/2,aX=(int)(w*0.14f),aY=h/2;
            simpleNode(g2,aX,aY,26,ALERT_RED,"ATTACKER","");
            shieldNode(g2,vX,vY,30,shield,"VICTIM","");
            healthBar(g2,vX-46,vY+44,92,8,shield);
            float ep=emailProgress;
            if(ep<1f){
                float ex=aX+(vX-aX)*ep,ey=aY+(float)(Math.sin(ep*Math.PI)*(-52f));
                g2.setColor(new Color(255,210,0,210));
                int[] xs={(int)ex-13,(int)ex+13,(int)ex+13,(int)ex-13};
                int[] ys={(int)ey-8,(int)ey-8,(int)ey+8,(int)ey+8};
                g2.fillPolygon(xs,ys,4);
                g2.setColor(new Color(255,140,0,200));
                g2.drawLine((int)ex-13,(int)ey-8,(int)ex,(int)ey+2);g2.drawLine((int)ex+13,(int)ey-8,(int)ex,(int)ey+2);
                g2.setFont(FONT_MONO_XS);g2.setColor(WARN_YELLOW);g2.drawString("PHISH EMAIL",(int)ex-28,(int)ey-16);
            }
            if(emailClicked){g2.setFont(new Font("Monospaced",Font.BOLD,12));g2.setColor(ALERT_RED);
                g2.drawString("LINK CLICKED — CREDENTIALS SUBMITTED",vX-175,vY-54);}
            g2.setFont(FONT_MONO_XS);g2.setColor(new Color(180,60,255,170));
            g2.drawString("FROM: cfo@corp-internal-verify.net",aX-28,aY+46);
        }

        private void drawBruteForce(Graphics2D g2,int w,int h){
            int lX=(int)(w*0.72f),lY=h/2,aX=(int)(w*0.16f),aY=h/2;
            simpleNode(g2,aX,aY,26,ALERT_RED,"ATTACKER","");
            shieldNode(g2,lX,lY,32,shield,"AUTH","PORTAL");
            healthBar(g2,lX-50,lY+46,100,8,shield);
            for(int i=0;i<Math.min(bfAttempt+1,9);i++){
                float t=(progress+i*0.11f)%1.0f;
                float px=aX+(lX-aX)*t,py=aY-32+i*9f;
                float a=t<0.1f?t*10f:t>0.85f?(1f-t)*6.7f:1f;
                boolean hit=i==bfAttempt&&breached&&progress>0.8f;
                g2.setColor(new Color(hit?0:255,hit?200:90,hit?80:55,(int)(a*200)));
                g2.fillOval((int)px-4,(int)py-4,8,8);
            }
            String[] pwds={"password123","Welcome1!","Summer2024","Qwerty@2024","Admin@corp","LetMeIn1","Root@2024","CrackMe!!"};
            g2.setFont(FONT_MONO_SM);g2.setColor(WARN_YELLOW);
            g2.drawString(String.format("ATTEMPT #%03d",bfAttempt+1),aX-18,aY+52);
            g2.setFont(FONT_MONO_XS);g2.setColor(new Color(255,210,0,175));
            g2.drawString("TRY: "+pwds[bfAttempt%pwds.length],(lX+aX)/2-42,aY-44);
            if(breached&&progress>0.84f){g2.setFont(new Font("Monospaced",Font.BOLD,13));g2.setColor(NEON_GREEN);
                g2.drawString("MATCH FOUND — AUTHENTICATED",lX-145,lY-54);}
        }

        private void simpleNode(Graphics2D g2,int cx,int cy,int r,Color col,String l1,String l2){
            g2.setColor(new Color(col.getRed(),col.getGreen(),col.getBlue(),30));g2.fillOval(cx-r-8,cy-r-8,(r+8)*2,(r+8)*2);
            g2.setColor(new Color(col.getRed(),col.getGreen(),col.getBlue(),65));g2.fillOval(cx-r,cy-r,r*2,r*2);
            g2.setColor(col);g2.setStroke(new BasicStroke(2f));g2.drawOval(cx-r,cy-r,r*2,r*2);
            g2.setFont(FONT_MONO_XS);g2.setColor(col);
            if(!l1.isEmpty()){FontMetrics fm=g2.getFontMetrics();g2.drawString(l1,cx-fm.stringWidth(l1)/2,cy+(l2.isEmpty()?4:-2));}
            if(!l2.isEmpty()){FontMetrics fm=g2.getFontMetrics();g2.drawString(l2,cx-fm.stringWidth(l2)/2,cy+11);}
        }

        private void nodeLabel(Graphics2D g2,int cx,int cy,String l1,String l2,Color col){
            g2.setFont(FONT_MONO_XS);g2.setColor(col);
            FontMetrics fm=g2.getFontMetrics();
            g2.drawString(l1,cx-fm.stringWidth(l1)/2,cy-6);g2.drawString(l2,cx-fm.stringWidth(l2)/2,cy+8);
        }

        private void shieldNode(Graphics2D g2,int cx,int cy,int r,float health,String l1,String l2){
            Color sc=health>0.6f?NEON_GREEN:health>0.3f?WARN_YELLOW:ALERT_RED;
            for(int i=4;i>=0;i--){g2.setColor(new Color(sc.getRed(),sc.getGreen(),sc.getBlue(),11));
                int ex=i*9;g2.fillOval(cx-r-ex,cy-r-ex,(r+ex)*2,(r+ex)*2);}
            g2.setColor(new Color(sc.getRed(),sc.getGreen(),sc.getBlue(),52));g2.fillOval(cx-r,cy-r,r*2,r*2);
            g2.setColor(sc);g2.setStroke(new BasicStroke(2f));g2.drawOval(cx-r,cy-r,r*2,r*2);
            Path2D hex=new Path2D.Float();int hr=r+14;
            for(int i=0;i<6;i++){double a=Math.PI/3*i-Math.PI/6;hex.moveTo(cx+(float)(hr*Math.cos(a)),cy+(float)(hr*Math.sin(a)));
                if(i>0){double ap=Math.PI/3*(i-1)-Math.PI/6;hex.lineTo(cx+(float)(hr*Math.cos(ap)),cy+(float)(hr*Math.sin(ap)));}}
            hex.closePath();
            g2.setColor(new Color(sc.getRed(),sc.getGreen(),sc.getBlue(),(int)(health*88)));
            g2.setStroke(new BasicStroke(1.5f));g2.draw(hex);
            g2.setFont(FONT_MONO_XS);g2.setColor(sc);
            if(!l1.isEmpty()){FontMetrics fm=g2.getFontMetrics();g2.drawString(l1,cx-fm.stringWidth(l1)/2,cy+(l2.isEmpty()?4:-2));}
            if(!l2.isEmpty()){FontMetrics fm=g2.getFontMetrics();g2.drawString(l2,cx-fm.stringWidth(l2)/2,cy+11);}
        }

        private void healthBar(Graphics2D g2,int x,int y,int w,int h,float health){
            g2.setColor(new Color(28,36,52));g2.fillRoundRect(x,y,w,h,4,4);
            Color bc=health>0.6f?NEON_GREEN:health>0.3f?WARN_YELLOW:ALERT_RED;
            g2.setColor(bc);g2.fillRoundRect(x,y,(int)(w*health),h,4,4);
        }

        private void drawStatusBar(Graphics2D g2,int w,int h){
            String status=active?(tick<30?"[ INITIATING ATTACK SEQUENCE ]":tick<70?"[ ATTACK IN PROGRESS — FIREWALL ENGAGING ]":"[ RESOLVING... ]")
                :(breached?"!! SYSTEM BREACHED !!":">> ATTACK NEUTRALIZED <<");
            Color sc=active?WARN_YELLOW:(breached?ALERT_RED:NEON_GREEN);
            g2.setFont(FONT_MONO_SM);g2.setColor(sc);
            FontMetrics fm=g2.getFontMetrics();g2.drawString(status,(w-fm.stringWidth(status))/2,h-10);
            g2.setFont(FONT_MONO_XS);g2.setColor(TEXT_DIM);g2.drawString(String.format("SHIELD: %d%%",(int)(shield*100)),10,h-10);
            g2.setColor(new Color(28,36,52));g2.fillRect(w-112,h-17,102,6);
            g2.setColor(NEON_BLUE);g2.fillRect(w-112,h-17,(int)(102*progress),6);
        }
    }

    // ═══════════════════════════════════════════════════════════
    // LOGIN PANEL
    // ═══════════════════════════════════════════════════════════
    public static class LoginPanel extends JPanel {
        private final CyberDashboardViewer viewer;
        private JTextField userField;
        private JPasswordField passField;
        private JLabel statusLabel;
        private MatrixRain rain;
        private int loginAttempts=0;

        LoginPanel(CyberDashboardViewer v){
            this.viewer=v;setLayout(new GridBagLayout());setBackground(BG_DEEP);rain=new MatrixRain(this);buildUI();}

        @Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setColor(BG_DEEP);g2.fillRect(0,0,getWidth(),getHeight());
            rain.paint(g2,getWidth(),getHeight());
            g2.setColor(new Color(0,0,0,110));g2.fillRect(0,0,getWidth(),getHeight());g2.dispose();}

        private void buildUI(){
            JPanel box=new JPanel(new GridBagLayout());
            box.setBackground(new Color(16,21,34));box.setOpaque(true);
            box.setBorder(new CompoundBorder(new GlowBorder(NEON_BLUE,2),new EmptyBorder(32,38,28,38)));
            box.setPreferredSize(new Dimension(490,570));
            GridBagConstraints gc=new GridBagConstraints();
            gc.fill=GridBagConstraints.HORIZONTAL;gc.gridx=0;gc.weightx=1.0;

            gc.gridy=0;gc.insets=new Insets(0,0,2,0);
            JLabel logo=new JLabel("[ CTTMS ]",SwingConstants.CENTER);
            logo.setFont(new Font("Monospaced",Font.BOLD,34));logo.setForeground(NEON_BLUE);box.add(logo,gc);

            gc.gridy=1;gc.insets=new Insets(0,0,1,0);
            JLabel t1=new JLabel("CYBERSECURITY TRAINING & THREAT MONITORING",SwingConstants.CENTER);
            t1.setFont(new Font("Monospaced",Font.BOLD,12));t1.setForeground(TEXT_PRIMARY);box.add(t1,gc);

            gc.gridy=2;gc.insets=new Insets(0,0,22,0);
            JLabel t2=new JLabel("SYSTEM  v"+BackendEngine.VERSION+"  |  NUTECH AI 2025-B",SwingConstants.CENTER);
            t2.setFont(new Font("Monospaced",Font.PLAIN,10));t2.setForeground(TEXT_DIM);box.add(t2,gc);

            gc.gridy=3;gc.insets=new Insets(0,0,14,0);
            JLabel div=new JLabel("──────────────────────────────────────────",SwingConstants.CENTER);
            div.setFont(new Font("Monospaced",Font.PLAIN,9));div.setForeground(new Color(32,48,72));box.add(div,gc);

            gc.gridy=4;gc.insets=new Insets(8,0,3,0);
            JLabel ul=new JLabel("▸  USERNAME");ul.setFont(new Font("Monospaced",Font.BOLD,11));ul.setForeground(NEON_BLUE);box.add(ul,gc);

            gc.gridy=5;gc.insets=new Insets(0,0,10,0);
            userField=styledField(NEON_BLUE);userField.setPreferredSize(new Dimension(410,40));box.add(userField,gc);

            gc.gridy=6;gc.insets=new Insets(4,0,3,0);
            JLabel pl=new JLabel("▸  PASSWORD");pl.setFont(new Font("Monospaced",Font.BOLD,11));pl.setForeground(NEON_BLUE);box.add(pl,gc);

            gc.gridy=7;gc.insets=new Insets(0,0,20,0);
            passField=styledPass(NEON_BLUE);passField.setPreferredSize(new Dimension(410,40));box.add(passField,gc);

            gc.gridy=8;gc.insets=new Insets(0,0,8,0);
            JButton loginBtn=new JButton("[ AUTHENTICATE ]"){
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    Color bg2=getModel().isPressed()?new Color(0,120,60):getModel().isRollover()?new Color(0,200,100):new Color(0,160,75);
                    g2.setColor(bg2);g2.fillRoundRect(0,0,getWidth(),getHeight(),6,6);
                    g2.setColor(Color.BLACK);g2.setFont(getFont());FontMetrics fm=g2.getFontMetrics();
                    g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);g2.dispose();}};
            loginBtn.setFont(new Font("Monospaced",Font.BOLD,14));loginBtn.setForeground(Color.BLACK);
            loginBtn.setBorderPainted(false);loginBtn.setFocusPainted(false);loginBtn.setContentAreaFilled(false);
            loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));loginBtn.setPreferredSize(new Dimension(410,44));
            loginBtn.addActionListener(e->doLogin());box.add(loginBtn,gc);

            gc.gridy=9;gc.insets=new Insets(0,0,12,0);
            statusLabel=new JLabel("  ",SwingConstants.CENTER);statusLabel.setFont(new Font("Monospaced",Font.BOLD,12));
            statusLabel.setForeground(ALERT_RED);statusLabel.setOpaque(true);statusLabel.setBackground(new Color(16,21,34));box.add(statusLabel,gc);

            gc.gridy=10;gc.insets=new Insets(0,0,10,0);
            JLabel div2=new JLabel("──────────────────────────────────────────",SwingConstants.CENTER);
            div2.setFont(new Font("Monospaced",Font.PLAIN,9));div2.setForeground(new Color(32,48,72));box.add(div2,gc);

            gc.gridy=11;gc.insets=new Insets(4,0,2,0);
            JLabel ct=new JLabel("DEMO CREDENTIALS",SwingConstants.CENTER);
            ct.setFont(new Font("Monospaced",Font.BOLD,9));ct.setForeground(MUTED_GRAY);box.add(ct,gc);

            gc.gridy=12;gc.insets=new Insets(4,0,6,0);
            JPanel creds=new JPanel(new GridLayout(3,1,2,3));creds.setBackground(new Color(12,16,26));
            creds.setBorder(new CompoundBorder(new GlowBorder(new Color(32,48,72),1),new EmptyBorder(7,12,7,12)));
            String[][] rows={{"admin","Admin@2024","ADMINISTRATOR"},{"analyst","Analyst@2024","SEC. ANALYST"},{"trainee","Train@2024","TRAINEE"}};
            Color[] rc={ALERT_RED,NEON_CYAN,NEON_GREEN};
            for(int i=0;i<rows.length;i++){
                JLabel cl=new JLabel(String.format("  %-10s / %-16s  [%s]",rows[i][0],rows[i][1],rows[i][2]));
                cl.setFont(new Font("Monospaced",Font.PLAIN,11));cl.setForeground(rc[i]);creds.add(cl);}
            box.add(creds,gc);

            gc.gridy=13;gc.insets=new Insets(10,0,0,0);
            JLabel ver=new JLabel("QuadSquad  |  "+BackendEngine.timestamp().substring(0,10),SwingConstants.CENTER);
            ver.setFont(new Font("Monospaced",Font.PLAIN,9));ver.setForeground(new Color(38,52,72));box.add(ver,gc);

            userField.addActionListener(e->doLogin());passField.addActionListener(e->doLogin());
            add(box);
        }

        private void doLogin(){
            String u=userField.getText().trim(),p=new String(passField.getPassword());
            if(u.isEmpty()||p.isEmpty()){statusLabel.setForeground(WARN_YELLOW);statusLabel.setText("  ⚠  Fields cannot be empty  ");return;}
            BackendEngine.User user=viewer.getBackend().getAuthManager().authenticate(u,p);
            if(user!=null){rain.stop();statusLabel.setForeground(NEON_GREEN);statusLabel.setText("  ✔  Access granted — initializing...  ");
                Timer t=new Timer(700,e->viewer.onLoginSuccess(user));t.setRepeats(false);t.start();}
            else{loginAttempts++;statusLabel.setForeground(ALERT_RED);
                statusLabel.setText("  ✘  Authentication failed  (attempt "+loginAttempts+")  ");passField.setText("");
                viewer.getBackend().getSecurityLog().writeLog("WARNING","Failed login: user="+u);}
        }

        void reset(){userField.setText("");passField.setText("");statusLabel.setText("  ");statusLabel.setForeground(ALERT_RED);
            loginAttempts=0;rain.stop();rain=new MatrixRain(this);}
    }

    // ═══════════════════════════════════════════════════════════
    // DASHBOARD PANEL
    // ═══════════════════════════════════════════════════════════
    public static class DashboardPanel extends JPanel {
        private final CyberDashboardViewer viewer;
        JPanel contentArea; CardLayout contentLayout;
        StatCard statSims,statBreaches,statAlerts,statLogs,statUsers;
        SimulationPanel simPanel; LogViewerPanel logPanel; FirewallPanel fwPanel;
        AnalystPanel analystPanel; ReportPanel reportPanel; AdminPanel adminPanel;
        TraineePanel traineePanel; AlertsPanel alertsPanel;

        DashboardPanel(CyberDashboardViewer v){this.viewer=v;setLayout(new BorderLayout());setBackground(BG_DEEP);}

        void initForUser(BackendEngine.User user){
            removeAll();add(buildHeader(user),BorderLayout.NORTH);add(buildSidebar(user),BorderLayout.WEST);
            contentLayout=new CardLayout();contentArea=new JPanel(contentLayout);contentArea.setBackground(BG_DEEP);
            simPanel=new SimulationPanel(viewer,this);logPanel=new LogViewerPanel(viewer,this);
            fwPanel=new FirewallPanel(viewer);analystPanel=new AnalystPanel(viewer,this);
            reportPanel=new ReportPanel(viewer,this);adminPanel=new AdminPanel(viewer,this);
            traineePanel=new TraineePanel(viewer);alertsPanel=new AlertsPanel(viewer);
            contentArea.add(simPanel,"SIM");contentArea.add(logPanel,"LOGS");contentArea.add(fwPanel,"FW");
            contentArea.add(analystPanel,"ANALYST");contentArea.add(reportPanel,"REPORT");
            contentArea.add(adminPanel,"ADMIN");contentArea.add(traineePanel,"LEARN");contentArea.add(alertsPanel,"ALERTS");
            add(contentArea,BorderLayout.CENTER);contentLayout.show(contentArea,"SIM");revalidate();repaint();
        }

        private JPanel buildHeader(BackendEngine.User user){
            JPanel outer=new JPanel(new BorderLayout());outer.setBackground(BG_DEEP);
            JPanel hdr=new JPanel(new BorderLayout()){
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setPaint(new GradientPaint(0,0,BG_HEADER,getWidth(),0,new Color(14,20,34)));
                    g2.fillRect(0,0,getWidth(),getHeight());
                    g2.setColor(new Color(NEON_BLUE.getRed(),NEON_BLUE.getGreen(),NEON_BLUE.getBlue(),45));
                    g2.drawLine(0,getHeight()-1,getWidth(),getHeight()-1);g2.dispose();}};
            hdr.setOpaque(false);hdr.setPreferredSize(new Dimension(0,52));hdr.setBorder(new EmptyBorder(0,16,0,16));
            JPanel left=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));left.setOpaque(false);left.setBorder(new EmptyBorder(12,0,0,0));
            JLabel logo=new JLabel("⬡ CTTMS");logo.setFont(new Font("Monospaced",Font.BOLD,18));logo.setForeground(NEON_BLUE);
            JLabel sep=new JLabel("|");sep.setFont(FONT_LABEL);sep.setForeground(MUTED_GRAY);
            JLabel sub=new JLabel("Cybersecurity Training & Threat Monitoring System");
            sub.setFont(new Font("Monospaced",Font.PLAIN,10));sub.setForeground(TEXT_DIM);
            left.add(logo);left.add(sep);left.add(sub);
            Color roleCol=user.getRole()==BackendEngine.UserRole.ADMIN?ALERT_RED:user.getRole()==BackendEngine.UserRole.ANALYST?NEON_CYAN:NEON_GREEN;
            JPanel right=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));right.setOpaque(false);right.setBorder(new EmptyBorder(10,0,0,0));
            JLabel roleLbl=new JLabel("["+user.getRole()+"]");roleLbl.setFont(FONT_LABEL);roleLbl.setForeground(roleCol);
            JLabel userLbl=new JLabel("◉  "+user.getUsername().toUpperCase());userLbl.setFont(FONT_MONO_MD);userLbl.setForeground(TEXT_PRIMARY);
            JButton logout=cyberBtn("LOGOUT",ALERT_RED,new Color(55,18,22));logout.setPreferredSize(new Dimension(90,28));
            logout.addActionListener(e->viewer.onLogout());
            right.add(new PulsingDot(roleCol));right.add(roleLbl);right.add(userLbl);right.add(logout);
            hdr.add(left,BorderLayout.WEST);hdr.add(right,BorderLayout.EAST);
            JPanel statsRow=new JPanel(new GridLayout(1,5,6,0));statsRow.setBackground(BG_DEEP);statsRow.setBorder(new EmptyBorder(5,12,5,12));
            statSims=new StatCard("SIMULATIONS","0",NEON_BLUE);statBreaches=new StatCard("BREACHES","0",ALERT_RED);
            statAlerts=new StatCard("IDS ALERTS","0",WARN_YELLOW);statLogs=new StatCard("LOG ENTRIES","0",NEON_CYAN);
            statUsers=new StatCard("USERS",String.valueOf(viewer.getBackend().getAuthManager().getUserCount()),NEON_GREEN);
            statsRow.add(statSims);statsRow.add(statBreaches);statsRow.add(statAlerts);statsRow.add(statLogs);statsRow.add(statUsers);
            outer.add(hdr,BorderLayout.NORTH);outer.add(statsRow,BorderLayout.SOUTH);return outer;
        }

        private JScrollPane buildSidebar(BackendEngine.User user){
            JPanel sb=new JPanel(){
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();g2.setColor(BG_PANEL);g2.fillRect(0,0,getWidth(),getHeight());
                    g2.setColor(new Color(NEON_BLUE.getRed(),NEON_BLUE.getGreen(),NEON_BLUE.getBlue(),32));
                    g2.drawLine(getWidth()-1,0,getWidth()-1,getHeight());g2.dispose();}};
            sb.setLayout(new BoxLayout(sb,BoxLayout.Y_AXIS));sb.setBorder(new EmptyBorder(14,0,14,0));
            Color roleCol=user.getRole()==BackendEngine.UserRole.ADMIN?ALERT_RED:user.getRole()==BackendEngine.UserRole.ANALYST?NEON_CYAN:NEON_GREEN;
            addNavSection(sb,"GENERAL");
            addNavBtn(sb,"⚡  Simulation Lab","SIM",NEON_GREEN);
            addNavBtn(sb,"🔔  IDS Alerts","ALERTS",WARN_YELLOW);
            addNavBtn(sb,"📋  Security Logs","LOGS",NEON_CYAN);
            addNavBtn(sb,"🛡   Firewall","FW",NEON_BLUE);
            if(user.getRole()==BackendEngine.UserRole.TRAINEE){addNavSection(sb,"LEARNING");addNavBtn(sb,"📖  Learning Module","LEARN",NEON_PURPLE);}
            if(user.getRole()==BackendEngine.UserRole.ANALYST||user.getRole()==BackendEngine.UserRole.ADMIN){
                addNavSection(sb,"ANALYST");addNavBtn(sb,"🔍  Threat Analysis","ANALYST",NEON_CYAN);addNavBtn(sb,"📊  Compliance Report","REPORT",WARN_YELLOW);}
            if(user.getRole()==BackendEngine.UserRole.ADMIN){addNavSection(sb,"ADMINISTRATOR");addNavBtn(sb,"⚙   Admin Console","ADMIN",ALERT_RED);}
            sb.add(Box.createVerticalGlue());
            JPanel permBox=new JPanel();permBox.setLayout(new BoxLayout(permBox,BoxLayout.Y_AXIS));
            permBox.setBackground(new Color(14,18,28));
            permBox.setBorder(new CompoundBorder(new GlowBorder(roleCol,1),new EmptyBorder(8,10,8,10)));
            permBox.setMaximumSize(new Dimension(195,999));permBox.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel pt=new JLabel("  PERMISSIONS");pt.setFont(new Font("Monospaced",Font.BOLD,9));pt.setForeground(roleCol);permBox.add(pt);
            permBox.add(Box.createVerticalStrut(4));
            for(String perm:user.getPermissions()){JLabel pl=new JLabel("  ✓ "+perm);pl.setFont(new Font("Monospaced",Font.PLAIN,9));pl.setForeground(new Color(80,100,130));permBox.add(pl);}
            JPanel pw=new JPanel(new BorderLayout());pw.setOpaque(false);pw.setBorder(new EmptyBorder(8,8,8,8));pw.add(permBox);
            pw.setAlignmentX(Component.LEFT_ALIGNMENT);sb.add(pw);
            JScrollPane scroll=new JScrollPane(sb);scroll.setPreferredSize(new Dimension(202,0));
            scroll.setBorder(BorderFactory.createEmptyBorder());scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.getVerticalScrollBar().setUnitIncrement(12);return scroll;
        }

        private void addNavSection(JPanel p,String title){
            p.add(Box.createVerticalStrut(8));JLabel l=new JLabel("  "+title);
            l.setFont(new Font("Monospaced",Font.BOLD,9));l.setForeground(new Color(55,72,100));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(l);p.add(Box.createVerticalStrut(2));}

        private void addNavBtn(JPanel parent,String label,String card,Color accent){
            JButton btn=new JButton(label){
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    if(getModel().isRollover()){g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),18));g2.fillRect(0,0,getWidth(),getHeight());
                        g2.setColor(accent);g2.setStroke(new BasicStroke(2.5f));g2.drawLine(0,0,0,getHeight());}
                    g2.setColor(getModel().isRollover()?accent:TEXT_DIM);g2.setFont(getFont());g2.drawString(getText(),14,getHeight()/2+5);g2.dispose();}};
            btn.setFont(FONT_MONO_SM);btn.setForeground(TEXT_DIM);btn.setBorderPainted(false);btn.setFocusPainted(false);btn.setContentAreaFilled(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            Dimension d=new Dimension(202,34);btn.setMaximumSize(d);btn.setPreferredSize(d);btn.setMinimumSize(d);
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);btn.addActionListener(e->contentLayout.show(contentArea,card));parent.add(btn);}

        void refreshStats(){
            BackendEngine.SimulationController sc=viewer.getBackend().getSimulationController();
            long breaches=sc.getResultHistory().stream().filter(r->r.breached).count();
            statSims.set(String.valueOf(sc.getResultHistory().size()));statBreaches.set(String.valueOf(breaches));
            statAlerts.set(String.valueOf(sc.getDetector().getAlertCount()));
            statLogs.set(String.valueOf(viewer.getBackend().getSecurityLog().getLogCount()));
            statUsers.set(String.valueOf(viewer.getBackend().getAuthManager().getUserCount()));
            logPanel.refresh();alertsPanel.refresh();}
    }

    // ═══════════════════════════════════════════════════════════
    // SIMULATION PANEL
    // ═══════════════════════════════════════════════════════════
    public static class SimulationPanel extends JPanel {
        private final CyberDashboardViewer viewer; private final DashboardPanel dash;
        private JComboBox<BackendEngine.AttackType> typeBox;
        private JSlider severitySlider; private JLabel severityLabel,attackDescLabel,resultBadge;
        private JButton launchBtn,clearBtn;
        private AttackAnimPanel animPanel; private TerminalPane terminal;
        private JPanel strongPanel,weakPanel; private JTextArea summaryArea;
        private boolean running=false;

        SimulationPanel(CyberDashboardViewer v,DashboardPanel d){
            this.viewer=v;this.dash=d;setBackground(BG_DEEP);setLayout(new BorderLayout(8,8));
            setBorder(new EmptyBorder(10,12,10,12));buildUI();}

        private void buildUI(){
            JPanel configCard=card("SIMULATION CONFIGURATION",NEON_GREEN);
            configCard.setLayout(new GridBagLayout());
            GridBagConstraints gc=new GridBagConstraints();gc.insets=new Insets(4,8,4,8);gc.fill=GridBagConstraints.HORIZONTAL;

            gc.gridx=0;gc.gridy=0;gc.weightx=0;
            JLabel tl=new JLabel("ATTACK VECTOR");tl.setFont(FONT_MONO_XS);tl.setForeground(NEON_GREEN);configCard.add(tl,gc);
            gc.gridx=1;gc.weightx=1.0;
            typeBox=new JComboBox<>(BackendEngine.AttackType.values());
            typeBox.setBackground(BG_INPUT);typeBox.setForeground(NEON_GREEN);typeBox.setFont(FONT_MONO_MD);typeBox.setBorder(new GlowBorder(NEON_GREEN,1));
            typeBox.setRenderer((list,val,idx,sel,focus)->{JLabel lbl=new JLabel(val==null?"":val.displayName);
                lbl.setFont(FONT_MONO_SM);lbl.setForeground(sel?BG_DEEP:NEON_GREEN);lbl.setBackground(sel?NEON_GREEN:BG_CARD);
                lbl.setOpaque(true);lbl.setBorder(new EmptyBorder(3,8,3,8));return lbl;});
            typeBox.addActionListener(e->updateAttackInfo());configCard.add(typeBox,gc);

            gc.gridx=2;gc.weightx=0;
            JLabel sl=new JLabel("SEVERITY (1–10)");sl.setFont(FONT_MONO_XS);sl.setForeground(WARN_YELLOW);configCard.add(sl,gc);
            gc.gridx=3;gc.weightx=0.4;
            severitySlider=new JSlider(1,10,7);severitySlider.setBackground(BG_CARD);severitySlider.setForeground(WARN_YELLOW);
            severitySlider.setPaintTicks(true);severitySlider.setMajorTickSpacing(3);severitySlider.setMinorTickSpacing(1);
            severitySlider.addChangeListener(e->severityLabel.setText(String.valueOf(severitySlider.getValue())));configCard.add(severitySlider,gc);
            gc.gridx=4;gc.weightx=0;
            severityLabel=new JLabel("7");severityLabel.setFont(FONT_MONO_LG);severityLabel.setForeground(WARN_YELLOW);configCard.add(severityLabel,gc);
            gc.gridx=5;
            launchBtn=cyberBtn("▶  LAUNCH",BG_DEEP,NEON_GREEN);launchBtn.setPreferredSize(new Dimension(130,34));launchBtn.addActionListener(e->launchSim());configCard.add(launchBtn,gc);
            gc.gridx=6;
            clearBtn=cyberBtn("✕  CLEAR",TEXT_DIM,new Color(30,36,50));clearBtn.setPreferredSize(new Dimension(100,34));
            clearBtn.addActionListener(e->{terminal.clear();clearResults();});configCard.add(clearBtn,gc);

            gc.gridx=0;gc.gridy=1;gc.gridwidth=7;gc.weightx=1.0;
            attackDescLabel=new JLabel();attackDescLabel.setFont(FONT_MONO_XS);attackDescLabel.setForeground(TEXT_DIM);
            attackDescLabel.setBorder(new EmptyBorder(2,8,4,8));configCard.add(attackDescLabel,gc);
            updateAttackInfo();

            animPanel=new AttackAnimPanel();
            JPanel animCard=card("LIVE ATTACK ANIMATION",NEON_BLUE);animCard.add(animPanel,BorderLayout.CENTER);

            terminal=new TerminalPane();
            JScrollPane termScroll=new JScrollPane(terminal);termScroll.setBackground(new Color(6,9,15));
            termScroll.setBorder(BorderFactory.createEmptyBorder());styleScrollBar(termScroll,NEON_GREEN);
            JPanel termCard=card("SIMULATION TERMINAL",NEON_GREEN);termCard.add(termScroll,BorderLayout.CENTER);

            JSplitPane centerSplit=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,animCard,termCard);
            centerSplit.setBackground(BG_DEEP);centerSplit.setBorder(null);centerSplit.setDividerSize(5);centerSplit.setResizeWeight(0.58);

            strongPanel=card("STRONG POINTS — Active Defenses",NEON_GREEN);strongPanel.setLayout(new BoxLayout(strongPanel,BoxLayout.Y_AXIS));
            weakPanel=card("WEAK POINTS — Exploitable Vulnerabilities",ALERT_RED);weakPanel.setLayout(new BoxLayout(weakPanel,BoxLayout.Y_AXIS));
            JPanel swRow=new JPanel(new GridLayout(1,2,8,0));swRow.setOpaque(false);swRow.add(strongPanel);swRow.add(weakPanel);

            summaryArea=new JTextArea(3,0);summaryArea.setBackground(new Color(12,16,24));summaryArea.setForeground(WARN_YELLOW);
            summaryArea.setFont(FONT_MONO_MD);summaryArea.setEditable(false);summaryArea.setLineWrap(true);summaryArea.setWrapStyleWord(true);
            summaryArea.setBorder(new EmptyBorder(8,10,8,10));summaryArea.setText("▸  Run a simulation to see the verdict and analysis here.");
            JPanel summaryCard=card("SIMULATION VERDICT",WARN_YELLOW);summaryCard.add(new JScrollPane(summaryArea),BorderLayout.CENTER);
            resultBadge=new JLabel("",SwingConstants.CENTER);resultBadge.setFont(new Font("Monospaced",Font.BOLD,14));
            resultBadge.setOpaque(true);resultBadge.setBackground(BG_CARD);resultBadge.setBorder(new EmptyBorder(6,16,6,16));
            JPanel bw=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));bw.setOpaque(false);bw.add(resultBadge);summaryCard.add(bw,BorderLayout.SOUTH);

            JPanel bottomPanel=new JPanel(new BorderLayout(0,6));bottomPanel.setOpaque(false);
            bottomPanel.add(swRow,BorderLayout.CENTER);bottomPanel.add(summaryCard,BorderLayout.SOUTH);

            add(configCard,BorderLayout.NORTH);add(centerSplit,BorderLayout.CENTER);add(bottomPanel,BorderLayout.SOUTH);

            terminal.appendLine("[ CTTMS Simulation Engine v"+BackendEngine.VERSION+" initialized ]",NEON_BLUE);
            terminal.appendLine("[ Select attack vector, set severity (1-10), press LAUNCH ]",TEXT_DIM);
        }

        private void updateAttackInfo(){
            BackendEngine.AttackType t=(BackendEngine.AttackType)typeBox.getSelectedItem();
            if(t!=null){attackDescLabel.setText("  ▸  "+t.description);severitySlider.setValue(t.defaultSeverity);severityLabel.setText(String.valueOf(t.defaultSeverity));}
        }

        private void launchSim(){
            if(running)return;running=true;launchBtn.setEnabled(false);typeBox.setEnabled(false);severitySlider.setEnabled(false);
            BackendEngine.AttackType type=(BackendEngine.AttackType)typeBox.getSelectedItem();int severity=severitySlider.getValue();
            clearResults();
            terminal.appendLine("\n"+"═".repeat(58),MUTED_GRAY);
            terminal.appendLine("["+BackendEngine.timestamp()+"] SIMULATION STARTED",NEON_BLUE);
            terminal.appendLine("[ATTACK]   "+type.displayName,ALERT_ORANGE);
            terminal.appendLine("[SEVERITY] "+severity+"/10  "+( severity>=8?"[CRITICAL]":severity>=5?"[HIGH]":"[MEDIUM]"),severity>=8?ALERT_RED:severity>=5?WARN_YELLOW:NEON_GREEN);
            terminal.appendLine("[OPERATOR] "+viewer.getCurrentUser().getUsername().toUpperCase()+"  ["+viewer.getCurrentUser().getRole()+"]",TEXT_DIM);
            terminal.appendLine("─".repeat(58),MUTED_GRAY);

            SwingWorker<BackendEngine.AttackResult,String[]> worker=new SwingWorker<>(){
                @Override protected BackendEngine.AttackResult doInBackground() throws Exception{
                    BackendEngine.AttackResult result=viewer.getBackend().getSimulationController()
                        .simulate(type,severity,viewer.getCurrentUser().getUsername());
                    // Stream event log lines with delay so they appear during animation
                    for(String ev:result.eventLog){publish(new String[]{ev});Thread.sleep(140);}
                    return result;
                }
                @Override protected void process(List<String[]> chunks){
                    for(String[] chunk:chunks){String ev=chunk[0];
                        Color c=ev.contains("BREACH")||ev.contains("CRITICAL")||ev.contains("PWNED")?ALERT_RED
                            :ev.contains("BLOCKED")||ev.contains("MITIGATED")||ev.contains("RECOVERY")?NEON_GREEN
                            :ev.contains("FIREWALL")||ev.contains("IDS")||ev.contains("EDR")||ev.contains("WAF")||ev.contains("GATEWAY")?NEON_BLUE
                            :ev.contains("EXFIL")||ev.contains("ESCALATION")||ev.contains("LATERAL")||ev.contains("C2")?ALERT_ORANGE
                            :ev.contains("ENCRYPT")||ev.contains("PROGRESS")?NEON_PURPLE
                            :ev.contains("ALERT")?WARN_YELLOW:TEXT_PRIMARY;
                        terminal.appendLine(ev,c);}
                }
                @Override protected void done(){
                    try{BackendEngine.AttackResult result=get();
                        terminal.appendLine("─".repeat(58),MUTED_GRAY);
                        terminal.appendLine("[RESULT]  "+(result.breached?"!! BREACH CONFIRMED !!":">> ATTACK NEUTRALIZED <<"),result.breached?ALERT_RED:NEON_GREEN);
                        terminal.appendLine("[HEALTH]  System B: "+result.finalHealth+"% shield remaining",result.finalHealth>50?NEON_GREEN:result.finalHealth>25?WARN_YELLOW:ALERT_RED);
                        terminal.appendLine("[LOGGED]  "+viewer.getBackend().getSecurityLog().getLogPath(),TEXT_DIM);
                        animPanel.start(type,result.breached,()->{
                            showResults(result);running=false;launchBtn.setEnabled(true);typeBox.setEnabled(true);severitySlider.setEnabled(true);dash.refreshStats();
                        });
                    }catch(Exception ex){running=false;launchBtn.setEnabled(true);typeBox.setEnabled(true);severitySlider.setEnabled(true);}
                }
            };
            worker.execute();
        }

        private void clearResults(){
            SwingUtilities.invokeLater(()->{
                strongPanel.removeAll();JLabel sh=new JLabel("▸  STRONG POINTS — Active Defenses");sh.setFont(FONT_LABEL);sh.setForeground(NEON_GREEN);sh.setBorder(new EmptyBorder(0,0,6,0));strongPanel.add(sh);
                weakPanel.removeAll();JLabel wh=new JLabel("▸  WEAK POINTS — Exploitable Vulnerabilities");wh.setFont(FONT_LABEL);wh.setForeground(ALERT_RED);wh.setBorder(new EmptyBorder(0,0,6,0));weakPanel.add(wh);
                summaryArea.setText("▸  Simulation in progress...");resultBadge.setText("");resultBadge.setBackground(BG_CARD);
                revalidate();repaint();});
        }

        private void showResults(BackendEngine.AttackResult result){
            SwingUtilities.invokeLater(()->{
                strongPanel.removeAll();JLabel sh=new JLabel("▸  STRONG POINTS");sh.setFont(FONT_LABEL);sh.setForeground(NEON_GREEN);sh.setBorder(new EmptyBorder(0,0,6,0));strongPanel.add(sh);
                for(String s:result.strongPoints){JLabel l=new JLabel("  ✔  "+s);l.setFont(FONT_MONO_SM);l.setForeground(NEON_GREEN);l.setBorder(new EmptyBorder(2,4,2,4));strongPanel.add(l);}
                strongPanel.add(Box.createVerticalGlue());
                weakPanel.removeAll();JLabel wh=new JLabel("▸  WEAK POINTS");wh.setFont(FONT_LABEL);wh.setForeground(ALERT_RED);wh.setBorder(new EmptyBorder(0,0,6,0));weakPanel.add(wh);
                for(String w:result.weakPoints){JLabel l=new JLabel("  ✘  "+w);l.setFont(FONT_MONO_SM);l.setForeground(ALERT_ORANGE);l.setBorder(new EmptyBorder(2,4,2,4));weakPanel.add(l);}
                weakPanel.add(Box.createVerticalGlue());
                summaryArea.setText(result.summary);
                if(result.breached){resultBadge.setText("  !! BREACH  —  SEVERITY "+result.severityUsed+"/10  !!");resultBadge.setForeground(Color.WHITE);resultBadge.setBackground(new Color(118,18,28));}
                else{resultBadge.setText("  ✔  NEUTRALIZED  —  SHIELD: "+result.finalHealth+"%  ");resultBadge.setForeground(Color.BLACK);resultBadge.setBackground(new Color(0,158,72));}
                revalidate();repaint();});
        }
    }

    // LOG VIEWER
    public static class LogViewerPanel extends JPanel {
        private final CyberDashboardViewer viewer; private final DashboardPanel dash;
        private JTextArea logArea; private JLabel countLabel; private JTextField filterField;
        LogViewerPanel(CyberDashboardViewer v,DashboardPanel d){
            this.viewer=v;this.dash=d;setBackground(BG_DEEP);setLayout(new BorderLayout(0,8));setBorder(new EmptyBorder(10,12,10,12));buildUI();}
        private void buildUI(){
            JLabel title=new JLabel("▸  SECURITY AUDIT LOG");title.setFont(FONT_MONO_LG);title.setForeground(NEON_CYAN);
            filterField=styledField(NEON_CYAN);filterField.setPreferredSize(new Dimension(180,28));filterField.setToolTipText("Filter keyword");
            filterField.addActionListener(e->refresh());
            JButton rb=cyberBtn("⟳ REFRESH",NEON_CYAN,new Color(0,36,46));rb.setPreferredSize(new Dimension(108,28));rb.addActionListener(e->refresh());
            JButton fb=cyberBtn("FILTER",NEON_CYAN,new Color(0,36,46));fb.setPreferredSize(new Dimension(84,28));fb.addActionListener(e->refresh());
            countLabel=new JLabel("0 entries");countLabel.setFont(FONT_MONO_XS);countLabel.setForeground(TEXT_DIM);
            JPanel controls=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));controls.setOpaque(false);
            JLabel fl=new JLabel("Filter:");fl.setFont(FONT_MONO_XS);fl.setForeground(TEXT_DIM);
            controls.add(fl);controls.add(filterField);controls.add(fb);controls.add(rb);controls.add(countLabel);
            JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);top.add(title,BorderLayout.WEST);top.add(controls,BorderLayout.EAST);
            logArea=new JTextArea();logArea.setBackground(new Color(6,9,15));logArea.setForeground(NEON_CYAN);
            logArea.setFont(FONT_MONO_SM);logArea.setEditable(false);logArea.setLineWrap(false);
            JScrollPane scroll=new JScrollPane(logArea);scroll.setBorder(new GlowBorder(NEON_CYAN,1));styleScrollBar(scroll,NEON_CYAN);
            JPanel legend=new JPanel(new FlowLayout(FlowLayout.LEFT,16,4));legend.setBackground(BG_CARD);
            legend.setBorder(new CompoundBorder(new GlowBorder(MUTED_GRAY,1),new EmptyBorder(4,10,4,10)));
            for(Object[] e:new Object[][]{{"[CRITICAL]",ALERT_RED},{"[WARNING]",WARN_YELLOW},{"[INFO]",NEON_CYAN}}){
                JLabel l=new JLabel((String)e[0]);l.setFont(FONT_MONO_XS);l.setForeground((Color)e[1]);legend.add(l);}
            add(top,BorderLayout.NORTH);add(scroll,BorderLayout.CENTER);add(legend,BorderLayout.SOUTH);}
        void refresh(){
            List<String> logs=viewer.getBackend().getSecurityLog().readLogs();
            String filter=filterField!=null?filterField.getText().trim().toLowerCase():"";
            StringBuilder sb=new StringBuilder();int count=0;
            for(String log:logs)if(filter.isEmpty()||log.toLowerCase().contains(filter)){sb.append(log).append("\n");count++;}
            logArea.setText(sb.toString());logArea.setCaretPosition(logArea.getDocument().getLength());
            countLabel.setText(count+" entries");}
    }

    // ALERTS PANEL
    public static class AlertsPanel extends JPanel {
        private final CyberDashboardViewer viewer; private TerminalPane alertPane;
        AlertsPanel(CyberDashboardViewer v){this.viewer=v;setBackground(BG_DEEP);setLayout(new BorderLayout(0,8));setBorder(new EmptyBorder(10,12,10,12));buildUI();}
        private void buildUI(){
            JLabel title=new JLabel("▸  IDS / THREAT DETECTOR LIVE ALERTS");title.setFont(FONT_MONO_LG);title.setForeground(WARN_YELLOW);
            JButton clr=cyberBtn("CLEAR",WARN_YELLOW,new Color(44,36,0));clr.setPreferredSize(new Dimension(90,28));
            clr.addActionListener(e->{alertPane.clear();alertPane.appendLine("[ Feed cleared ]",TEXT_DIM);});
            JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);top.add(title,BorderLayout.WEST);top.add(clr,BorderLayout.EAST);
            alertPane=new TerminalPane();alertPane.setForeground(WARN_YELLOW);
            JScrollPane scroll=new JScrollPane(alertPane);scroll.setBorder(new GlowBorder(WARN_YELLOW,1));styleScrollBar(scroll,WARN_YELLOW);
            BackendEngine.ThreatDetector det=viewer.getBackend().getSimulationController().getDetector();
            JPanel stats=new JPanel(new GridLayout(1,3,8,0));stats.setOpaque(false);
            JPanel m=card("DETECTION MODE",NEON_BLUE);JLabel ml=new JLabel(det.getDetectionMode());ml.setFont(FONT_MONO_LG);ml.setForeground(NEON_BLUE);m.add(ml,BorderLayout.CENTER);
            JPanel s=card("IDS STATUS",det.isActive()?NEON_GREEN:ALERT_RED);JLabel sl=new JLabel(det.isActive()?"ACTIVE":"DISABLED");sl.setFont(FONT_MONO_LG);sl.setForeground(det.isActive()?NEON_GREEN:ALERT_RED);s.add(sl,BorderLayout.CENTER);
            JPanel c=card("TOTAL ALERTS",ALERT_ORANGE);JLabel cl=new JLabel(String.valueOf(det.getAlertCount()));cl.setFont(FONT_MONO_LG);cl.setForeground(ALERT_ORANGE);c.add(cl,BorderLayout.CENTER);
            stats.add(m);stats.add(s);stats.add(c);
            add(top,BorderLayout.NORTH);add(scroll,BorderLayout.CENTER);add(stats,BorderLayout.SOUTH);refresh();}
        void refresh(){alertPane.clear();List<String> alerts=viewer.getBackend().getSimulationController().getDetector().getAlertHistory();
            if(alerts.isEmpty()){alertPane.appendLine("[ No IDS alerts recorded this session ]",TEXT_DIM);return;}
            for(String a:alerts)alertPane.appendLine(a,WARN_YELLOW);}
    }

    // FIREWALL PANEL
    public static class FirewallPanel extends JPanel {
        private final CyberDashboardViewer viewer; private JTextArea rulesArea;
        private JTextField newRuleField; private JSlider threshSlider; private JLabel threshLabel,statsLabel;
        FirewallPanel(CyberDashboardViewer v){this.viewer=v;setBackground(BG_DEEP);setLayout(new BorderLayout(0,8));setBorder(new EmptyBorder(10,12,10,12));buildUI();}
        private void buildUI(){
            BackendEngine.Firewall fw=viewer.getBackend().getSimulationController().getFirewall();
            JLabel title=new JLabel("▸  FIREWALL RULE INSPECTOR & CONFIGURATION");title.setFont(FONT_MONO_LG);title.setForeground(NEON_BLUE);
            JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,14,0));controls.setBackground(BG_CARD);
            controls.setBorder(new CompoundBorder(new GlowBorder(NEON_BLUE,1),new EmptyBorder(8,10,8,10)));
            JLabel tl=new JLabel("Severity Threshold:");tl.setFont(FONT_LABEL);tl.setForeground(TEXT_DIM);
            threshSlider=new JSlider(1,10,fw.getThresholdSeverity());threshSlider.setBackground(BG_CARD);threshSlider.setForeground(NEON_BLUE);
            threshSlider.setPaintTicks(true);threshSlider.setMajorTickSpacing(3);
            threshLabel=new JLabel(String.valueOf(fw.getThresholdSeverity()));threshLabel.setFont(FONT_MONO_LG);threshLabel.setForeground(NEON_BLUE);
            threshSlider.addChangeListener(e->{fw.setThresholdSeverity(threshSlider.getValue());threshLabel.setText(String.valueOf(threshSlider.getValue()));refreshRules();});
            JLabel enl=new JLabel("  Enabled:");enl.setFont(FONT_LABEL);enl.setForeground(TEXT_DIM);
            JCheckBox enBox=new JCheckBox("",fw.isEnabled());enBox.setBackground(BG_CARD);
            enBox.addActionListener(e->{fw.setEnabled(enBox.isSelected());refreshRules();});
            statsLabel=new JLabel();statsLabel.setFont(FONT_MONO_XS);statsLabel.setForeground(TEXT_DIM);
            controls.add(tl);controls.add(threshSlider);controls.add(threshLabel);controls.add(enl);controls.add(enBox);controls.add(statsLabel);
            JPanel top=new JPanel(new BorderLayout(0,6));top.setOpaque(false);top.add(title,BorderLayout.NORTH);top.add(controls,BorderLayout.SOUTH);
            rulesArea=new JTextArea();rulesArea.setBackground(new Color(6,9,15));rulesArea.setForeground(NEON_BLUE);
            rulesArea.setFont(FONT_MONO_MD);rulesArea.setEditable(false);
            JScrollPane scroll=new JScrollPane(rulesArea);scroll.setBorder(new GlowBorder(NEON_BLUE,1));styleScrollBar(scroll,NEON_BLUE);refreshRules();
            JPanel addRow=new JPanel(new BorderLayout(8,0));addRow.setBackground(BG_CARD);
            addRow.setBorder(new CompoundBorder(new GlowBorder(NEON_BLUE,1),new EmptyBorder(8,10,8,10)));
            JLabel addLbl=new JLabel("New Rule (BLOCK:SIGNATURE:severity>N):");addLbl.setFont(FONT_LABEL);addLbl.setForeground(TEXT_DIM);
            newRuleField=styledField(NEON_BLUE);JButton addBtn=cyberBtn("ADD RULE",NEON_BLUE,new Color(0,26,54));
            addBtn.addActionListener(e->{String rule=newRuleField.getText().trim();if(!rule.isEmpty()){fw.addRule(rule);viewer.getBackend().getSecurityLog().writeLog("INFO","FW rule: "+rule);newRuleField.setText("");refreshRules();}});
            newRuleField.addActionListener(e->addBtn.doClick());
            JPanel ar=new JPanel(new BorderLayout(6,0));ar.setOpaque(false);ar.add(newRuleField,BorderLayout.CENTER);ar.add(addBtn,BorderLayout.EAST);
            addRow.add(addLbl,BorderLayout.WEST);addRow.add(ar,BorderLayout.CENTER);
            add(top,BorderLayout.NORTH);add(scroll,BorderLayout.CENTER);add(addRow,BorderLayout.SOUTH);}
        private void refreshRules(){
            BackendEngine.Firewall fw=viewer.getBackend().getSimulationController().getFirewall();
            statsLabel.setText("  Inspected: "+fw.getPacketsInspected()+"  Blocked: "+fw.getPacketsBlocked());
            StringBuilder sb=new StringBuilder();
            sb.append("# FIREWALL  Threshold=").append(fw.getThresholdSeverity()).append("  Status=").append(fw.isEnabled()?"ENABLED":"DISABLED").append("\n\n");
            List<String> rules=fw.getRules();
            for(int i=0;i<rules.size();i++)sb.append(String.format("  [%02d]  %s\n",i+1,rules.get(i)));
            sb.append("\n# HIT STATISTICS:\n");
            fw.getHitCounts().forEach((k,v)->sb.append(String.format("  %-42s %d hits\n",k,v)));
            rulesArea.setText(sb.toString());}
    }

    // ANALYST PANEL
    public static class AnalystPanel extends JPanel {
        private final CyberDashboardViewer viewer; private final DashboardPanel dash;
        private DefaultTableModel tableModel; private JTable table; private JTextArea detailArea;
        AnalystPanel(CyberDashboardViewer v,DashboardPanel d){this.viewer=v;this.dash=d;setBackground(BG_DEEP);setLayout(new BorderLayout(0,8));setBorder(new EmptyBorder(10,12,10,12));buildUI();}
        private void buildUI(){
            JLabel title=new JLabel("▸  THREAT ANALYSIS — SIMULATION HISTORY");title.setFont(FONT_MONO_LG);title.setForeground(NEON_CYAN);
            JButton rb=cyberBtn("⟳ REFRESH",NEON_CYAN,new Color(0,36,46));rb.setPreferredSize(new Dimension(110,28));rb.addActionListener(e->refresh());
            JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);top.add(title,BorderLayout.WEST);top.add(rb,BorderLayout.EAST);
            String[] cols={"#","TIMESTAMP","ATTACK TYPE","SEVERITY","RESULT","SHIELD %","INITIATOR"};
            tableModel=new DefaultTableModel(cols,0){@Override public boolean isCellEditable(int r,int c){return false;}};
            table=new JTable(tableModel);table.setBackground(BG_CARD);table.setForeground(TEXT_PRIMARY);table.setFont(FONT_MONO_SM);
            table.setRowHeight(22);table.setGridColor(new Color(26,34,52));table.setSelectionBackground(new Color(0,75,135));
            table.getTableHeader().setBackground(BG_PANEL);table.getTableHeader().setForeground(NEON_CYAN);table.getTableHeader().setFont(FONT_LABEL);
            table.setDefaultRenderer(Object.class,(t,val,sel,foc,row,col)->{
                JLabel lbl=new JLabel(val==null?"":val.toString());lbl.setFont(FONT_MONO_SM);
                lbl.setBackground(sel?new Color(0,60,110):row%2==0?BG_CARD:new Color(17,23,36));lbl.setOpaque(true);lbl.setBorder(new EmptyBorder(2,6,2,6));
                if(col==4)lbl.setForeground(val!=null&&val.toString().contains("BREACH")?ALERT_RED:NEON_GREEN);
                else lbl.setForeground(sel?TEXT_BRIGHT:TEXT_PRIMARY);return lbl;});
            table.getSelectionModel().addListSelectionListener(e->showDetail());
            JScrollPane ts=new JScrollPane(table);ts.setBorder(new GlowBorder(NEON_CYAN,1));styleScrollBar(ts,NEON_CYAN);
            detailArea=new JTextArea(8,0);detailArea.setBackground(new Color(6,9,15));detailArea.setForeground(NEON_CYAN);
            detailArea.setFont(FONT_MONO_SM);detailArea.setEditable(false);detailArea.setLineWrap(true);detailArea.setWrapStyleWord(true);
            detailArea.setText("[ Select a simulation run above to view full event details ]");
            JScrollPane ds=new JScrollPane(detailArea);ds.setBorder(new GlowBorder(NEON_CYAN,1));styleScrollBar(ds,NEON_CYAN);
            JPanel dc=card("SELECTED RUN — FULL EVENT LOG",NEON_CYAN);dc.add(ds,BorderLayout.CENTER);
            JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT,ts,dc);split.setBorder(null);split.setDividerSize(5);split.setResizeWeight(0.55);
            add(top,BorderLayout.NORTH);add(split,BorderLayout.CENTER);refresh();}
        void refresh(){
            tableModel.setRowCount(0);List<BackendEngine.AttackResult> h=viewer.getBackend().getSimulationController().getResultHistory();
            for(int i=0;i<h.size();i++){BackendEngine.AttackResult r=h.get(i);
                tableModel.addRow(new Object[]{i+1,r.timestamp,r.attackType,r.severityUsed+"/10",r.breached?"!! BREACH":"✔ BLOCKED",r.finalHealth+"%",r.initiator});}}
        private void showDetail(){
            int row=table.getSelectedRow();List<BackendEngine.AttackResult> h=viewer.getBackend().getSimulationController().getResultHistory();
            if(row<0||row>=h.size())return;BackendEngine.AttackResult r=h.get(row);
            StringBuilder sb=new StringBuilder();sb.append("=== RUN #").append(row+1).append(" — ").append(r.attackType).append(" ===\n");
            sb.append("Result: ").append(r.breached?"BREACH":"NEUTRALIZED").append("  |  Shield: ").append(r.finalHealth).append("%  |  Severity: ").append(r.severityUsed).append("/10\n\n");
            sb.append("--- EVENT LOG ---\n");for(String ev:r.eventLog)sb.append(ev).append("\n");
            sb.append("\n--- VERDICT ---\n").append(r.summary).append("\n\n");
            sb.append("--- STRONG POINTS ---\n");for(String s:r.strongPoints)sb.append("  ✔ ").append(s).append("\n");
            sb.append("\n--- WEAK POINTS ---\n");for(String w:r.weakPoints)sb.append("  ✘ ").append(w).append("\n");
            detailArea.setText(sb.toString());detailArea.setCaretPosition(0);}
    }

    // REPORT PANEL
    public static class ReportPanel extends JPanel {
        private final CyberDashboardViewer viewer; private final DashboardPanel dash;
        private JTextArea reportArea; private StatCard sc1,sc2,sc3,sc4;
        ReportPanel(CyberDashboardViewer v,DashboardPanel d){this.viewer=v;this.dash=d;setBackground(BG_DEEP);setLayout(new BorderLayout(0,8));setBorder(new EmptyBorder(10,12,10,12));buildUI();}
        private void buildUI(){
            JLabel title=new JLabel("▸  SECURITY COMPLIANCE REPORT GENERATOR");title.setFont(FONT_MONO_LG);title.setForeground(WARN_YELLOW);
            JButton gen=cyberBtn("⚙  GENERATE",WARN_YELLOW,new Color(42,34,0));gen.setPreferredSize(new Dimension(138,30));gen.addActionListener(e->generate());
            JButton exp=cyberBtn("📁  EXPORT",NEON_CYAN,new Color(0,30,42));exp.setPreferredSize(new Dimension(116,30));exp.addActionListener(e->exportReport());
            JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));btns.setOpaque(false);btns.add(gen);btns.add(exp);
            JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);top.add(title,BorderLayout.WEST);top.add(btns,BorderLayout.EAST);
            reportArea=new JTextArea();reportArea.setBackground(new Color(6,9,15));reportArea.setForeground(WARN_YELLOW);
            reportArea.setFont(FONT_MONO_SM);reportArea.setEditable(false);reportArea.setText("[ Click GENERATE to compile the security compliance report ]");
            JScrollPane scroll=new JScrollPane(reportArea);scroll.setBorder(new GlowBorder(WARN_YELLOW,1));styleScrollBar(scroll,WARN_YELLOW);
            JPanel sr=new JPanel(new GridLayout(1,4,8,0));sr.setOpaque(false);sr.setBorder(new EmptyBorder(6,0,0,0));
            sc1=new StatCard("SIMULATIONS","0",NEON_BLUE);sc2=new StatCard("BREACHES","0",ALERT_RED);
            sc3=new StatCard("NEUTRALIZED","0",NEON_GREEN);sc4=new StatCard("BREACH RATE","0%",ALERT_ORANGE);
            sr.add(sc1);sr.add(sc2);sr.add(sc3);sr.add(sc4);
            add(top,BorderLayout.NORTH);add(scroll,BorderLayout.CENTER);add(sr,BorderLayout.SOUTH);}
        private void generate(){
            BackendEngine.User u=viewer.getCurrentUser();
            List<BackendEngine.AttackResult> history=viewer.getBackend().getSimulationController().getResultHistory();
            String report;
            if(u instanceof BackendEngine.SecurityAnalyst)
                report=((BackendEngine.SecurityAnalyst)u).generateSecurityReport(viewer.getBackend().getSecurityLog(),history);
            else{BackendEngine.SecurityAnalyst proxy=new BackendEngine.SecurityAnalyst("PROXY","admin_proxy","","","ADMIN-LEVEL");
                report=proxy.generateSecurityReport(viewer.getBackend().getSecurityLog(),history);}
            reportArea.setText(report);reportArea.setCaretPosition(0);
            long breaches=history.stream().filter(r->r.breached).count();long blocked=history.size()-breaches;
            sc1.set(String.valueOf(history.size()));sc2.set(String.valueOf(breaches));sc3.set(String.valueOf(blocked));
            sc4.set(history.size()>0?String.format("%.0f%%",breaches*100.0/history.size()):"0%");}
        private void exportReport(){
            String content=reportArea.getText();if(content.startsWith("[")){ JOptionPane.showMessageDialog(this,"Generate a report first.","Export",JOptionPane.WARNING_MESSAGE);return;}
            try{java.io.File f=new java.io.File("logs/compliance_report_"+System.currentTimeMillis()+".txt");f.getParentFile().mkdirs();
                try(java.io.FileWriter fw=new java.io.FileWriter(f)){fw.write(content);}
                JOptionPane.showMessageDialog(this,"Saved:\n"+f.getAbsolutePath(),"Export OK",JOptionPane.INFORMATION_MESSAGE);
            }catch(Exception ex){JOptionPane.showMessageDialog(this,"Export failed: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}}
    }

    // ADMIN PANEL
    public static class AdminPanel extends JPanel {
        private final CyberDashboardViewer viewer; private final DashboardPanel dash;
        private JTextArea outputArea; private DefaultTableModel userTableModel; private JTable userTable;
        AdminPanel(CyberDashboardViewer v,DashboardPanel d){this.viewer=v;this.dash=d;setBackground(BG_DEEP);setLayout(new BorderLayout(0,8));setBorder(new EmptyBorder(10,12,10,12));buildUI();}
        private void buildUI(){
            JLabel title=new JLabel("▸  ADMINISTRATOR CONTROL PANEL");title.setFont(FONT_MONO_LG);title.setForeground(ALERT_RED);
            String[] cols={"ID","USERNAME","ROLE","EMAIL","LOGINS","ACTIVE"};
            userTableModel=new DefaultTableModel(cols,0){@Override public boolean isCellEditable(int r,int c){return false;}};
            userTable=new JTable(userTableModel);userTable.setBackground(BG_CARD);userTable.setForeground(TEXT_PRIMARY);
            userTable.setFont(FONT_MONO_SM);userTable.setRowHeight(22);userTable.setGridColor(new Color(26,34,52));userTable.setSelectionBackground(new Color(75,18,24));
            userTable.getTableHeader().setBackground(BG_PANEL);userTable.getTableHeader().setForeground(ALERT_RED);userTable.getTableHeader().setFont(FONT_LABEL);
            userTable.setDefaultRenderer(Object.class,(t,val,sel,foc,row,col)->{
                JLabel lbl=new JLabel(val==null?"":val.toString());lbl.setFont(FONT_MONO_SM);
                lbl.setBackground(sel?new Color(75,18,24):row%2==0?BG_CARD:new Color(17,23,36));lbl.setOpaque(true);lbl.setBorder(new EmptyBorder(2,6,2,6));
                if(col==2){String role=val==null?"":val.toString();lbl.setForeground(role.contains("ADMIN")?ALERT_RED:role.contains("ANALYST")?NEON_CYAN:NEON_GREEN);}
                else lbl.setForeground(sel?TEXT_BRIGHT:TEXT_PRIMARY);return lbl;});
            refreshUserTable();
            JScrollPane us=new JScrollPane(userTable);us.setBorder(new GlowBorder(ALERT_RED,1));styleScrollBar(us,ALERT_RED);
            JPanel uc=card("USER REGISTRY — ACCOUNT MANAGEMENT",ALERT_RED);uc.add(us,BorderLayout.CENTER);

            JPanel btnRow=new JPanel(new FlowLayout(FlowLayout.LEFT,8,6));btnRow.setBackground(BG_CARD);
            btnRow.setBorder(new CompoundBorder(new GlowBorder(ALERT_RED,1),new EmptyBorder(6,8,6,8)));
            JButton addUser=cyberBtn("➕  ADD USER",NEON_GREEN,new Color(0,34,16));
            JButton delUser=cyberBtn("🗑  DELETE",ALERT_RED,new Color(50,14,18));
            JButton chgPw=cyberBtn("🔑  CHANGE PW",NEON_BLUE,new Color(0,24,50));
            JButton clrLogs=cyberBtn("✕  CLEAR LOGS",WARN_YELLOW,new Color(40,32,0));
            JButton rstIDS=cyberBtn("⟳  RESET IDS",NEON_CYAN,new Color(0,30,38));
            JButton sysInfo=cyberBtn("ℹ  SYS INFO",NEON_GREEN,new Color(0,28,14));
            JButton tglFW=cyberBtn("🛡  TOGGLE FW",NEON_BLUE,new Color(0,20,46));
            JButton audit=cyberBtn("📋  AUDIT TRAIL",NEON_PURPLE,new Color(24,8,44));
            addUser.addActionListener(e->showAddUserDlg());delUser.addActionListener(e->doDeleteUser());
            chgPw.addActionListener(e->showChangePwDlg());clrLogs.addActionListener(e->doClearLogs());
            rstIDS.addActionListener(e->doResetIDS());sysInfo.addActionListener(e->doSysInfo());
            tglFW.addActionListener(e->doToggleFW());audit.addActionListener(e->doAuditTrail());
            for(JButton b:new JButton[]{addUser,delUser,chgPw,clrLogs,rstIDS,sysInfo,tglFW,audit}){b.setPreferredSize(new Dimension(142,34));btnRow.add(b);}

            outputArea=new JTextArea(8,0);outputArea.setBackground(new Color(6,9,15));outputArea.setForeground(NEON_GREEN);
            outputArea.setFont(FONT_MONO_SM);outputArea.setEditable(false);outputArea.setText("[ Admin console ready ]");
            JScrollPane os=new JScrollPane(outputArea);os.setBorder(new GlowBorder(ALERT_RED,1));styleScrollBar(os,ALERT_RED);
            JPanel oc=card("ADMIN CONSOLE OUTPUT",ALERT_RED);oc.add(os,BorderLayout.CENTER);
            JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT,uc,oc);split.setBorder(null);split.setDividerSize(5);split.setResizeWeight(0.5);split.setPreferredSize(new Dimension(0,500));
            add(title,BorderLayout.NORTH);add(btnRow,BorderLayout.CENTER);add(split,BorderLayout.SOUTH);}

        private void refreshUserTable(){
            userTableModel.setRowCount(0);
            for(BackendEngine.User u:viewer.getBackend().getAuthManager().getAllUsers())
                userTableModel.addRow(new Object[]{u.getUserId(),u.getUsername(),u.getRole().name(),u.getEmail(),u.getLoginCount(),u.isLoggedIn()?"● YES":"○ NO"});}
        private void out(String text,Color c){outputArea.setForeground(c);outputArea.setText(text);}
        private JLabel dl(String t){JLabel l=new JLabel(t);l.setFont(FONT_LABEL);l.setForeground(TEXT_DIM);return l;}

        private void showAddUserDlg(){
            JDialog dlg=new JDialog(viewer.getMainFrame(),"Add New User",true);dlg.setSize(420,360);
            dlg.setLocationRelativeTo(viewer.getMainFrame());dlg.getContentPane().setBackground(BG_PANEL);dlg.setLayout(new GridBagLayout());
            GridBagConstraints gc=new GridBagConstraints();gc.insets=new Insets(5,12,5,12);gc.fill=GridBagConstraints.HORIZONTAL;gc.gridx=0;gc.weightx=1.0;
            JTextField unF=styledField(NEON_BLUE);JPasswordField pwF=styledPass(NEON_BLUE);JTextField emF=styledField(NEON_BLUE);
            JComboBox<BackendEngine.UserRole> rb=new JComboBox<>(BackendEngine.UserRole.values());rb.setBackground(BG_CARD);rb.setForeground(NEON_GREEN);rb.setFont(FONT_MONO_MD);
            JLabel stl=new JLabel(" ");stl.setFont(FONT_MONO_SM);stl.setForeground(ALERT_RED);
            gc.gridy=0;dlg.add(dl("Username:"),gc);gc.gridy=1;dlg.add(unF,gc);
            gc.gridy=2;dlg.add(dl("Password (min 8 chars):"),gc);gc.gridy=3;dlg.add(pwF,gc);
            gc.gridy=4;dlg.add(dl("Email (optional):"),gc);gc.gridy=5;dlg.add(emF,gc);
            gc.gridy=6;dlg.add(dl("Role:"),gc);gc.gridy=7;dlg.add(rb,gc);gc.gridy=8;dlg.add(stl,gc);
            gc.gridy=9;JButton create=cyberBtn("CREATE USER",NEON_GREEN,new Color(0,36,18));
            create.addActionListener(e->{String un=unF.getText().trim(),pw=new String(pwF.getPassword()),em=emF.getText().trim();
                BackendEngine.UserRole role=(BackendEngine.UserRole)rb.getSelectedItem();
                boolean ok=viewer.getBackend().getAuthManager().registerUser(un,pw,role,em);
                if(ok){out("User '"+un+"' created — Role: "+role,NEON_GREEN);refreshUserTable();dash.refreshStats();dlg.dispose();}
                else stl.setText(" ✘  Failed: user exists or password < 8 chars");});
            dlg.add(create,gc);dlg.setVisible(true);}

        private void doDeleteUser(){
            int row=userTable.getSelectedRow();if(row<0){out("Select a user in the table first.",WARN_YELLOW);return;}
            String username=(String)userTableModel.getValueAt(row,1);
            int c=JOptionPane.showConfirmDialog(this,"Delete user '"+username+"'?","Confirm",JOptionPane.YES_NO_OPTION);
            if(c==JOptionPane.YES_OPTION){boolean ok=viewer.getBackend().getAuthManager().deleteUser(username);
                out(ok?"User '"+username+"' deleted.":"Cannot delete: protected or currently active.",ok?NEON_GREEN:ALERT_RED);
                if(ok){refreshUserTable();dash.refreshStats();}}}

        private void showChangePwDlg(){
            int row=userTable.getSelectedRow();if(row<0){out("Select a user first.",WARN_YELLOW);return;}
            String username=(String)userTableModel.getValueAt(row,1);
            JPasswordField oldPw=styledPass(NEON_BLUE),newPw=styledPass(NEON_BLUE);
            Object[] msg={"Old Password:",oldPw,"New Password (min 8 chars):",newPw};
            int opt=JOptionPane.showConfirmDialog(this,msg,"Change Password: "+username,JOptionPane.OK_CANCEL_OPTION);
            if(opt==JOptionPane.OK_OPTION){boolean ok=viewer.getBackend().getAuthManager().changePassword(username,new String(oldPw.getPassword()),new String(newPw.getPassword()));
                out(ok?"Password changed for '"+username+"'.":"Failed: wrong current password or new password too short.",ok?NEON_GREEN:ALERT_RED);}}

        private void doClearLogs(){BackendEngine.User u=viewer.getCurrentUser();
            if(u instanceof BackendEngine.Admin){List<String> arc=((BackendEngine.Admin)u).clearLogs(viewer.getBackend().getSecurityLog());
                out("Logs cleared. "+arc.size()+" entries archived.",WARN_YELLOW);dash.refreshStats();}}

        private void doResetIDS(){viewer.getBackend().getSimulationController().getDetector().reset();out("IDS reset. Alert count and history cleared.",NEON_CYAN);dash.refreshStats();}

        private void doSysInfo(){Runtime rt=Runtime.getRuntime();
            long used=(rt.totalMemory()-rt.freeMemory())/1024/1024,total=rt.totalMemory()/1024/1024;
            out(String.format("=== SYSTEM INFO ===\nJVM     : %s\nJava    : %s\nOS      : %s %s\nMemory  : %dMB / %dMB\nCPUs    : %d\nVersion : %s\nLog     : %s\nUsers   : %d\nSims    : %d\nFW Rules: %d\nAlerts  : %d",
                System.getProperty("java.vm.name"),System.getProperty("java.version"),System.getProperty("os.name"),System.getProperty("os.arch"),
                used,total,rt.availableProcessors(),BackendEngine.VERSION,viewer.getBackend().getSecurityLog().getLogPath(),
                viewer.getBackend().getAuthManager().getUserCount(),viewer.getBackend().getSimulationController().getResultHistory().size(),
                viewer.getBackend().getSimulationController().getFirewall().getRules().size(),
                viewer.getBackend().getSimulationController().getDetector().getAlertCount()),NEON_GREEN);}

        private void doToggleFW(){BackendEngine.Firewall fw=viewer.getBackend().getSimulationController().getFirewall();
            fw.setEnabled(!fw.isEnabled());out("Firewall "+(fw.isEnabled()?"ENABLED":"DISABLED")+".",fw.isEnabled()?NEON_GREEN:ALERT_RED);
            viewer.getBackend().getSecurityLog().writeLog("WARNING","Firewall toggled: "+(fw.isEnabled()?"ENABLED":"DISABLED"));}

        private void doAuditTrail(){List<String> trail=viewer.getBackend().getAuthManager().getAuditTrail();
            StringBuilder sb=new StringBuilder("=== ADMIN AUDIT TRAIL ===\n\n");
            if(trail.isEmpty())sb.append("No events.\n");else for(String e:trail)sb.append(e).append("\n");
            out(sb.toString(),NEON_PURPLE);}
    }

    // TRAINEE PANEL
    public static class TraineePanel extends JPanel {
        private final CyberDashboardViewer viewer;
        TraineePanel(CyberDashboardViewer v){this.viewer=v;setBackground(BG_DEEP);setLayout(new BorderLayout(0,10));setBorder(new EmptyBorder(10,12,10,12));buildUI();}
        private void buildUI(){
            JLabel title=new JLabel("▸  CYBERSECURITY LEARNING MODULE");title.setFont(FONT_MONO_LG);title.setForeground(NEON_PURPLE);
            JPanel grid=new JPanel(new GridLayout(2,3,10,10));grid.setOpaque(false);
            Object[][] topics={
                {"DDoS Attacks",ALERT_RED,"Floods a target with massive traffic from botnets.\n\nGoal: Exhaust bandwidth/CPU so legitimate users can't connect.\n\nStages: Recon → Botnet assembly → UDP/SYN/HTTP flood → Service down\n\nDefense: CDN scrubbing, anycast routing, BGP blackholing, rate limiting."},
                {"Man-in-the-Middle",NEON_CYAN,"Attacker intercepts traffic between two parties.\n\nTechnique: ARP poisoning routes victim traffic through attacker. TLS stripping downgrades HTTPS.\n\nDefense: Dynamic ARP inspection, TLS 1.3, HSTS, certificate pinning, 802.1X."},
                {"SQL Injection",WARN_YELLOW,"Malicious SQL code injected into unvalidated input fields.\n\nPayload: ' OR '1'='1 — UNION SELECT — time-based blind\n\nImpact: Auth bypass, data dump, DB destruction.\n\nDefense: Parameterized queries, WAF, least-privilege DB accounts."},
                {"Ransomware",ALERT_ORANGE,"Encrypts victim filesystem, demands BTC for key.\n\nDelivery: Phishing macro → dropper → AES-256 loop → shadow copy deletion → C2 beacon\n\nDefense: EDR, offline backups, SMB signing, macro blocking, egress filtering."},
                {"Phishing",new Color(180,100,255),"Deceptive emails harvest credentials via fake portals.\n\nSpear phishing uses OSINT to craft personalized lures.\n\nReal-time proxy (Evilginx) bypasses SMS MFA.\n\nDefense: DMARC/DKIM/SPF, time-of-click URL analysis, FIDO2 MFA, awareness training."},
                {"Brute Force",NEON_GREEN,"Automates password guesses using leaked credential dumps.\n\nCredential stuffing: reuses HaveIBeenPwned pairs across services.\n\nSlow-and-low: distributes attempts across IPs to evade lockout.\n\nDefense: Account lockout, CAPTCHA, MFA, HIBP integration, per-account rate limiting."}
            };
            for(Object[] topic:topics){
                String name=(String)topic[0];Color col=(Color)topic[1];String content=(String)topic[2];
                JPanel tc=card(name,col);tc.setLayout(new BorderLayout());
                JTextArea ta=new JTextArea(content);ta.setFont(FONT_MONO_XS);ta.setForeground(TEXT_PRIMARY);
                ta.setBackground(BG_CARD);ta.setEditable(false);ta.setLineWrap(true);ta.setWrapStyleWord(true);ta.setBorder(new EmptyBorder(4,4,4,4));
                tc.add(new JScrollPane(ta){{setBorder(null);}},BorderLayout.CENTER);grid.add(tc);}
            BackendEngine.Trainee t=(viewer.getCurrentUser() instanceof BackendEngine.Trainee)?(BackendEngine.Trainee)viewer.getCurrentUser():null;
            JPanel statsPanel=new JPanel(new GridLayout(1,3,8,0));statsPanel.setOpaque(false);
            statsPanel.add(new StatCard("YOUR SIMULATIONS",t!=null?String.valueOf(t.getSimulationsRun()):"0",NEON_BLUE));
            statsPanel.add(new StatCard("QUIZ SCORE",t!=null?t.getQuizScore()+"%":"N/A",WARN_YELLOW));
            statsPanel.add(new StatCard("CURRENT RANK","JUNIOR ANALYST",NEON_GREEN));
            add(title,BorderLayout.NORTH);add(grid,BorderLayout.CENTER);add(statsPanel,BorderLayout.SOUTH);}
    }
}
