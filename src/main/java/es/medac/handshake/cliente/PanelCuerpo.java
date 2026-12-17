package es.medac.handshake.cliente;

import es.medac.handshake.comun.Objeto;

import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Panel del SORDO en «Cirugía de urgencia»: el paciente, sus órganos, los bordes,
 * los cuerpos extraños y la pinza del Ciego.
 *
 * Datos (mensaje BOARD): fila,col,EVENTO;fila/fila/.../fila
 */
public class PanelCuerpo extends PanelJuego {

    private static final Color FONDO = new Color(0x1F4E3D);      // paño quirúrgico
    private static final Color PIEL = new Color(0xF3CDAA);
    private static final Color REJILLA = new Color(0xE2B58F);
    private static final Color BORDE = new Color(0x8B1A1A);
    private static final Color PINZA = new Color(0x1E5BB8);
    private static final Color ERROR = new Color(0xD32F2F);
    private static final Color BIEN = new Color(0x2E9E5B);

    /** Órganos vitales: letra del mapa -> nombre. Colores en colorOrgano(). */
    private static final Map<Character, String> ORGANOS = new LinkedHashMap<>();

    static {
        ORGANOS.put('b', "Cerebro");
        ORGANOS.put('p', "Pulmón");
        ORGANOS.put('c', "Corazón");
        ORGANOS.put('h', "Hígado");
        ORGANOS.put('e', "Estómago");
        ORGANOS.put('i', "Intestino");
    }

    private String[] filas = new String[0];
    private int pinzaFila = -1;
    private int pinzaCol = -1;
    private String evento = "NADA";
    private float destello;           // 1 = destello completo, 0 = nada
    private final Timer apagar;

    public PanelCuerpo() {
        setPreferredSize(new Dimension(560, 760));
        setBackground(FONDO);
        apagar = new Timer(40, e -> {
            destello = Math.max(0f, destello - 0.06f);
            if (destello == 0f) {
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
    }

    @Override
    public void setDatos(String datos) {
        if (datos == null || datos.isBlank() || !datos.contains(";")) {
            filas = new String[0];
            pinzaFila = -1;
            evento = "NADA";
            repaint();
            return;
        }
        String[] partes = datos.split(";", 2);
        String[] cabecera = partes[0].split(",");
        pinzaFila = Integer.parseInt(cabecera[0]);
        pinzaCol = Integer.parseInt(cabecera[1]);
        evento = cabecera.length > 2 ? cabecera[2] : "NADA";
        filas = partes[1].split("/");
        if (!"NADA".equals(evento)) {
            destello = 1f;
            apagar.restart();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (filas.length == 0) {
            g2.setColor(new Color(255, 255, 255, 140));
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
            centrar(g2, "Quirófano preparado. Esperando al paciente...", getWidth() / 2, getHeight() / 2);
            return;
        }

        int alturaAviso = 48;
        int alturaLeyenda = 56;
        int columnas = filas[0].length();
        int lado = Math.min((getWidth() - 20) / columnas,
                (getHeight() - alturaAviso - alturaLeyenda - 10) / filas.length);
        int x0 = (getWidth() - lado * columnas) / 2;
        int y0 = alturaAviso + (getHeight() - alturaAviso - alturaLeyenda - lado * filas.length) / 2;

        // 1) casillas
        for (int f = 0; f < filas.length; f++) {
            for (int c = 0; c < filas[f].length(); c++) {
                char ch = filas[f].charAt(c);
                if (ch == '#') {
                    continue;
                }
                int x = x0 + c * lado;
                int y = y0 + f * lado;
                Color organo = colorOrgano(ch);
                g2.setColor(organo != null ? organo : PIEL);
                g2.fillRect(x, y, lado, lado);
                if (organo == null) {
                    g2.setColor(REJILLA);
                    g2.drawRect(x, y, lado, lado);
                }
            }
        }

        // 2) bordes del cuerpo: línea gruesa entre tejido/órgano y el exterior
        g2.setColor(BORDE);
        g2.setStroke(new BasicStroke(Math.max(3, lado / 8f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int f = 0; f < filas.length; f++) {
            for (int c = 0; c < filas[f].length(); c++) {
                if (fuera(f, c)) {
                    continue;
                }
                int x = x0 + c * lado;
                int y = y0 + f * lado;
                if (fuera(f - 1, c)) {
                    g2.drawLine(x, y, x + lado, y);
                }
                if (fuera(f + 1, c)) {
                    g2.drawLine(x, y + lado, x + lado, y + lado);
                }
                if (fuera(f, c - 1)) {
                    g2.drawLine(x, y, x, y + lado);
                }
                if (fuera(f, c + 1)) {
                    g2.drawLine(x + lado, y, x + lado, y + lado);
                }
            }
        }

        // 3) nombres de los órganos (en la casilla central de cada uno)
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, lado / 3)));
        for (Map.Entry<Character, String> organo : ORGANOS.entrySet()) {
            int sumaF = 0;
            int sumaC = 0;
            int n = 0;
            for (int f = 0; f < filas.length; f++) {
                for (int c = 0; c < filas[f].length(); c++) {
                    if (filas[f].charAt(c) == organo.getKey()) {
                        sumaF += f;
                        sumaC += c;
                        n++;
                    }
                }
            }
            if (n >= 3 && organo.getKey() != 'p') { // corazón (1 casilla) y pulmones (son 2): solo leyenda
                g2.setColor(new Color(255, 255, 255, 200));
                centrar(g2, organo.getValue(), x0 + (int) ((sumaC / (double) n + 0.5) * lado),
                        y0 + (int) ((sumaF / (double) n + 0.5) * lado));
            }
        }

        // 4) cuerpos extraños
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(12, lado / 2)));
        for (int f = 0; f < filas.length; f++) {
            for (int c = 0; c < filas[f].length(); c++) {
                Objeto o = Objeto.deLetra(filas[f].charAt(c));
                if (o != null) {
                    int x = x0 + c * lado;
                    int y = y0 + f * lado;
                    // halo blanco suave para que la imagen destaque sobre la piel
                    g2.setColor(new Color(255, 255, 255, 150));
                    g2.fillOval(x + 1, y + 1, lado - 2, lado - 2);
                    // la imagen sobresale un poco de la casilla para que se vea mejor
                    int extra = lado / 6;
                    if (!ImagenesObjetos.dibujar(g2, o, x - extra, y - extra, lado + 2 * extra)) {
                        // sin imagen: círculo de color con la letra
                        g2.setColor(new Color(o.color()));
                        g2.fillOval(x + 3, y + 3, lado - 6, lado - 6);
                        g2.setColor(Color.WHITE);
                        g2.setStroke(new BasicStroke(2));
                        g2.drawOval(x + 3, y + 3, lado - 6, lado - 6);
                        centrar(g2, String.valueOf(o.letra()), x + lado / 2, y + lado / 2);
                    }
                }
            }
        }

        // 5) pinza
        if (pinzaFila >= 0) {
            int x = x0 + pinzaCol * lado;
            int y = y0 + pinzaFila * lado;
            boolean error = esError(evento) && destello > 0;
            g2.setColor(error ? ERROR : PINZA);
            g2.setStroke(new BasicStroke(Math.max(3, lado / 7f)));
            g2.drawRoundRect(x + 1, y + 1, lado - 2, lado - 2, lado / 3, lado / 3);
            // dos patas de la pinza
            g2.drawLine(x + lado / 2, y + lado / 2, x + lado + lado / 3, y - lado / 2);
            g2.drawLine(x + lado / 2 + lado / 6, y + lado / 2, x + lado + lado / 2, y - lado / 3);
        }

        // 6) aviso del último evento
        String texto = textoEvento(evento);
        if (!texto.isEmpty()) {
            Color base = esError(evento) ? ERROR : BIEN;
            g2.setColor(base);
            g2.fillRoundRect(10, 6, getWidth() - 20, alturaAviso - 12, 16, 16);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
            centrar(g2, texto, getWidth() / 2, alturaAviso / 2);
        }

        // 7) leyenda
        int yLeyenda = getHeight() - alturaLeyenda + 8;
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        int xLeyenda = 12;
        for (Map.Entry<Character, String> organo : ORGANOS.entrySet()) {
            g2.setColor(colorOrgano(organo.getKey()));
            g2.fillRect(xLeyenda, yLeyenda, 14, 14);
            g2.setColor(Color.WHITE);
            g2.drawString(organo.getValue(), xLeyenda + 18, yLeyenda + 12);
            xLeyenda += 22 + g2.getFontMetrics().stringWidth(organo.getValue()) + 10;
        }
        g2.setColor(new Color(255, 255, 255, 200));
        g2.drawString("Órganos y bordes rojos: ¡no tocar!  ·  Dibujos: cuerpos extraños",
                12, yLeyenda + 34);

        // destello rojo alrededor del panel en cada error
        if (esError(evento) && destello > 0) {
            g2.setColor(new Color(211, 47, 47, (int) (200 * destello)));
            g2.setStroke(new BasicStroke(14));
            g2.drawRect(7, 7, getWidth() - 14, getHeight() - 14);
        }
    }

    private boolean fuera(int f, int c) {
        return f < 0 || f >= filas.length || c < 0 || c >= filas[f].length() || filas[f].charAt(c) == '#';
    }

    private static boolean esError(String evento) {
        return !"NADA".equals(evento) && !"OK".equals(evento);
    }

    private static String textoEvento(String evento) {
        switch (evento) {
            case "OK":
                return "¡Extraído correctamente!";
            case "BORDE":
                return "¡Ha tocado el BORDE! Penalización";
            case "ORGANO":
                return "¡Ha tocado un ÓRGANO! Penalización";
            case "EQUIVOCADO":
                return "¡Ese objeto NO tocaba! Penalización";
            case "VACIO":
                return "Corte en vacío. Penalización";
            default:
                return "";
        }
    }

    private static Color colorOrgano(char ch) {
        switch (ch) {
            case 'b':
                return new Color(0xD98BA3);
            case 'p':
                return new Color(0xE57373);
            case 'c':
                return new Color(0xB71C1C);
            case 'h':
                return new Color(0x7B3F2A);
            case 'e':
                return new Color(0xE69A4C);
            case 'i':
                return new Color(0xC97B8C);
            default:
                return null;
        }
    }

    private static void centrar(Graphics2D g2, String texto, int cx, int cy) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, cx - fm.stringWidth(texto) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);
    }
}
