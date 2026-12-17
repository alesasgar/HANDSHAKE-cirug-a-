package es.medac.handshake.cliente;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * CIEGO (Cirugía de urgencia): maneja la pinza, pero no ve nada. Pantalla en negro.
 *
 * Flechas o WASD = mover la pinza · ESPACIO o ENTER = extraer.
 * Sonidos: tono agudo = extracción correcta · zumbido grave = error (borde, órgano,
 * objeto equivocado o corte en vacío) · melodía al ganar o perder.
 */
public class ClienteCiego extends ClienteBase {

    private static final String AYUDA = "CIEGO · flechas/WASD mueven la pinza · ESPACIO extrae";
    private static final float MUESTREO = 44100f;

    private final JPanel negro = new JPanel(new BorderLayout());
    private final JLabel aviso = new JLabel(AYUDA, SwingConstants.CENTER);
    /** Un solo hilo para los sonidos: suenan en orden y no bloquean la ventana. */
    private final ExecutorService altavoz = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sonido");
        t.setDaemon(true);
        return t;
    });

    public ClienteCiego(String[] args) {
        super(Rol.CIEGO, args);
        negro.setBackground(Color.BLACK);
        aviso.setForeground(new Color(0x333333));
        aviso.setFont(FUENTE_NORMAL);
        negro.add(aviso, BorderLayout.SOUTH);
        add(negro, BorderLayout.CENTER);
        barraEstado().setForeground(new Color(0x555555));
        barraEstado().setBackground(Color.BLACK);
        barraEstado().setOpaque(true);

        negro.setFocusable(true);
        negro.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                String orden = ordenDe(e.getKeyCode());
                if (orden != null) {
                    enviar(Protocolo.ACTION + " " + orden);
                }
            }
        });

        setSize(700, 500);
        setLocationRelativeTo(null);
        conectar();
        SwingUtilities.invokeLater(negro::requestFocusInWindow);
    }

    /** Teclas -> órdenes del protocolo. */
    private static String ordenDe(int tecla) {
        switch (tecla) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                return "UP";
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                return "DOWN";
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                return "LEFT";
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                return "RIGHT";
            case KeyEvent.VK_SPACE:
            case KeyEvent.VK_ENTER:
                return "PRESS";
            default:
                return null;
        }
    }

    @Override
    protected void recibir(String tipo, String datos) {
        if (Protocolo.FEEDBACK.equals(tipo)) {
            if ("FAIL".equals(datos)) {
                sonar(new int[]{140}, 450, true);      // zumbido: ¡has tocado algo!
            } else {
                sonar(new int[]{1046}, 140, false);    // tono agudo: extraído
            }
        } else if (Protocolo.END.equals(tipo)) {
            boolean victoria = datos.startsWith("WIN");
            aviso.setText(victoria ? "¡Paciente salvado!" : "Se acabó el tiempo");
            sonar(victoria ? new int[]{523, 659, 784, 1046} : new int[]{392, 330, 262, 196}, 200, false);
        } else if (Protocolo.STARTED.equals(tipo)) {
            aviso.setText(AYUDA);
            sonar(new int[]{660, 880}, 120, false);
        }
        negro.requestFocusInWindow();
    }

    /**
     * Toca una secuencia de notas (Hz), cada una de 'ms' milisegundos.
     * Onda cuadrada para el zumbido, senoidal para el resto. Si el equipo no tiene
     * salida de audio, usa el pitido del sistema.
     */
    private void sonar(int[] notas, int ms, boolean cuadrada) {
        altavoz.submit(() -> {
            AudioFormat formato = new AudioFormat(MUESTREO, 8, 1, true, false);
            try (SourceDataLine linea = AudioSystem.getSourceDataLine(formato)) {
                linea.open(formato);
                linea.start();
                for (int hz : notas) {
                    byte[] buffer = new byte[(int) (MUESTREO * ms / 1000)];
                    for (int i = 0; i < buffer.length; i++) {
                        double fase = 2 * Math.PI * hz * i / MUESTREO;
                        double v = cuadrada ? Math.signum(Math.sin(fase)) * 0.6 : Math.sin(fase);
                        double envolvente = Math.min(1.0, (buffer.length - i) / 400.0); // sin chasquido final
                        buffer[i] = (byte) (v * envolvente * 90);
                    }
                    linea.write(buffer, 0, buffer.length);
                }
                linea.drain();
            } catch (Exception | LinkageError sinAudio) {
                for (int i = 0; i < notas.length; i++) {
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteCiego(args).setVisible(true));
    }
}
