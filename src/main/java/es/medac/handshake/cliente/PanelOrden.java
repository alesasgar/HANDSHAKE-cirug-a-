package es.medac.handshake.cliente;

import es.medac.handshake.comun.Objeto;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel del MUDO en «Cirugía de urgencia»: el orden de extracción.
 * No sabe dónde está cada objeto (no recibe el cuerpo), solo cuál toca sacar.
 *
 * Datos (mensaje GOAL): B,V,A,M;n   (letras en orden ; cuántos van extraídos)
 */
public class PanelOrden extends PanelJuego {

    private static final Color FONDO = new Color(0xF4F7FA);
    private static final Color HECHO = new Color(0x2E9E5B);
    private static final Color SIGUIENTE = new Color(0x1E5BB8);

    private final List<Objeto> orden = new ArrayList<>();
    private int extraidos;

    public PanelOrden() {
        setPreferredSize(new Dimension(560, 640));
        setBackground(FONDO);
    }

    @Override
    public void setDatos(String datos) {
        orden.clear();
        extraidos = 0;
        if (datos != null && !datos.isBlank()) {
            String[] partes = datos.split(";");
            for (String letra : partes[0].split(",")) {
                Objeto o = letra.isEmpty() ? null : Objeto.deLetra(letra.charAt(0));
                if (o != null) {
                    orden.add(o);
                }
            }
            extraidos = partes.length > 1 ? Integer.parseInt(partes[1].trim()) : 0;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (orden.isEmpty()) {
            g2.setColor(Color.GRAY);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
            centrar(g2, "Esperando la hoja de intervención...", getWidth() / 2, getHeight() / 2);
            return;
        }

        int margen = 16;
        int cabecera = 44;
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        centrar(g2, "Hoja de intervención · extraer en este orden", getWidth() / 2, cabecera / 2 + 4);

        int alto = (getHeight() - cabecera - margen * (orden.size() + 1)) / orden.size();
        int ancho = getWidth() - 2 * margen;
        for (int i = 0; i < orden.size(); i++) {
            Objeto o = orden.get(i);
            int x = margen;
            int y = cabecera + margen + i * (alto + margen);
            boolean hecho = i < extraidos;
            boolean siguiente = i == extraidos;

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, ancho, alto, 24, 24);
            g2.setStroke(new BasicStroke(siguiente ? 6 : 2));
            g2.setColor(siguiente ? SIGUIENTE : new Color(0xC5CCD6));
            g2.drawRoundRect(x, y, ancho, alto, 24, 24);

            // número de orden
            int anchoNumero = 80;
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.min(44, Math.max(18, alto / 3))));
            g2.setColor(hecho ? HECHO : Color.DARK_GRAY);
            centrar(g2, (i + 1) + "º", x + anchoNumero / 2 + 4, y + alto / 2);

            // imagen del objeto (la misma que ve el Sordo en el cuerpo)
            int d = Math.min(alto - 24, 110);
            int cx = x + anchoNumero;
            int cy = y + (alto - d) / 2;
            if (!ImagenesObjetos.dibujar(g2, o, cx, cy, d)) {
                // sin imagen: círculo de color con la letra
                g2.setColor(new Color(o.color()));
                g2.fillOval(cx, cy, d, d);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(14, d / 2)));
                centrar(g2, String.valueOf(o.letra()), cx + d / 2, cy + d / 2);
            }

            // nombre y gesto sugerido
            int tx = cx + d + 20;
            g2.setColor(hecho ? Color.GRAY : Color.BLACK);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.min(38, Math.max(18, alto / 4))));
            g2.drawString(o.nombre().toUpperCase(), tx, y + alto / 2 + 8);
            if (!hecho) {
                g2.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 15));
                g2.setColor(Color.GRAY);
                g2.drawString(recortar(g2, "Gesto: " + o.gesto(), x + ancho - tx - 12), tx, y + alto / 2 + 34);
            }

            // marcas: AHORA arriba a la derecha, EXTRAÍDO tachado
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
            if (hecho) {
                g2.setColor(HECHO);
                g2.setStroke(new BasicStroke(4));
                g2.drawLine(x + 12, y + alto / 2, x + ancho - 12, y + alto / 2);
                etiqueta(g2, "✔ EXTRAÍDO", HECHO, x + ancho, y);
            } else if (siguiente) {
                etiqueta(g2, "AHORA", SIGUIENTE, x + ancho, y);
            }
        }
    }

    /** Pastilla de color en la esquina superior derecha de la tarjeta. */
    private static void etiqueta(Graphics2D g2, String texto, Color color, int derecha, int arriba) {
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(texto) + 20;
        g2.setColor(color);
        g2.fillRoundRect(derecha - w - 12, arriba + 10, w, 26, 14, 14);
        g2.setColor(Color.WHITE);
        g2.drawString(texto, derecha - w - 2, arriba + 10 + 13 + (fm.getAscent() - fm.getDescent()) / 2);
    }

    /** Corta el texto con "…" si no cabe en el ancho dado. */
    private static String recortar(Graphics2D g2, String texto, int ancho) {
        FontMetrics fm = g2.getFontMetrics();
        if (fm.stringWidth(texto) <= ancho) {
            return texto;
        }
        String t = texto;
        while (t.length() > 1 && fm.stringWidth(t + "…") > ancho) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "…";
    }

    private static void centrar(Graphics2D g2, String texto, int cx, int cy) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, cx - fm.stringWidth(texto) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);
    }
}
