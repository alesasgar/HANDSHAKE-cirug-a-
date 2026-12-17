package es.medac.handshake.cliente;

import es.medac.handshake.comun.Objeto;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

/**
 * Carga (una sola vez) las imágenes sin fondo de los cuerpos extraños desde
 * src/main/resources/objetos/ y las dibuja escaladas.
 *
 * Imágenes: Fluent Emoji 3D de Microsoft (licencia MIT, ver objetos/LICENSE-fluentui-emoji.txt),
 * salvo bala, silbato y walkie, que son dibujos propios.
 */
public final class ImagenesObjetos {

    private static final Map<Objeto, BufferedImage> CACHE = new EnumMap<>(Objeto.class);

    private ImagenesObjetos() {
    }

    /** Imagen del objeto, o null si no se encuentra el fichero (entonces se pinta la letra). */
    public static synchronized BufferedImage de(Objeto objeto) {
        if (!CACHE.containsKey(objeto)) {
            BufferedImage img = null;
            try (InputStream in = ImagenesObjetos.class.getResourceAsStream(objeto.imagen())) {
                if (in != null) {
                    img = ImageIO.read(in);
                }
            } catch (IOException e) {
                System.err.println("No se pudo cargar " + objeto.imagen() + ": " + e.getMessage());
            }
            CACHE.put(objeto, img);
        }
        return CACHE.get(objeto);
    }

    /** Dibuja la imagen del objeto dentro del cuadrado (x, y, lado). Devuelve false si no hay imagen. */
    public static boolean dibujar(Graphics2D g2, Objeto objeto, int x, int y, int lado) {
        BufferedImage img = de(objeto);
        if (img == null) {
            return false;
        }
        Object antes = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(img, x, y, lado, lado, null);
        if (antes != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, antes);
        }
        return true;
    }
}
