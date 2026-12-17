package es.medac.handshake.comun;

/**
 * Cirugía de urgencia: cuerpos extraños que pueden aparecer dentro del paciente.
 *
 * Lo comparten servidor y clientes para que el SORDO (que los ve en el cuerpo) y el
 * MUDO (que los ve en la lista de extracción) los pinten con la misma letra y el mismo color.
 * Cada objeto tiene además una pista de gesto para que el Mudo pueda explicarlo sin hablar
 * y una imagen sin fondo (src/main/resources/objetos/&lt;nombre del enum en minúsculas&gt;.png).
 *
 * La letra solo se usa dentro del protocolo (mensajes BOARD y GOAL); en pantalla se ve la imagen.
 */
public enum Objeto {

    BALA('B', "Bala", 0xC9A227, "Haz una pistola con la mano"),
    CRISTAL('V', "Cristal", 0x2FB4E0, "Limpia una ventana con la mano"),
    AGUJA('A', "Aguja", 0x6E7A86, "Ponte una inyección en el brazo"),
    TORNILLO('T', "Tornillo", 0x2F4DA8, "Gira un destornillador"),
    MONEDA('M', "Moneda", 0xE07B1F, "Lanza una moneda al aire"),
    PILA('P', "Pila", 0x2E9E5B, "Cambia las pilas del mando de la tele"),
    LLAVE('L', "Llave", 0xD63384, "Gira una llave en una cerradura"),
    CUCHARA('C', "Cuchara", 0x8D6E63, "Come sopa con una cuchara"),
    DADO('D', "Dado", 0x37474F, "Agita y lanza un dado"),
    ESPEJO('E', "Espejo", 0x00897B, "Mírate en un espejo y péinate"),
    FLOR('F', "Flor", 0xEC407A, "Huele una flor"),
    GAFAS('G', "Gafas", 0x5D4037, "Haz unas gafas con los dedos"),
    HUEVO('H', "Huevo", 0xBF8F00, "Casca un huevo en una sartén"),
    IMAN('I', "Imán", 0xC62828, "Acerca las manos como si se atrajeran"),
    JABON('J', "Jabón", 0x0097A7, "Frótate las manos con jabón"),
    QUESO('Q', "Queso", 0xF57F17, "Ralla queso"),
    RELOJ('R', "Reloj", 0x455A64, "Señálate la muñeca como pidiendo la hora"),
    SILBATO('S', "Silbato", 0x7CB342, "Sopla un silbato como un árbitro"),
    UVA('U', "Uva", 0x6A1B9A, "Come uvas de un racimo"),
    WALKIE('W', "Walkie-talkie", 0x424242, "Acerca un walkie a la boca y pulsa el botón"),
    YOYO('Y', "Yoyó", 0xEF6C00, "Juega con un yoyó"),
    ZAPATILLA('Z', "Zapatilla", 0x00695C, "Átate los cordones");

    private final char letra;
    private final String nombre;
    private final int color;
    private final String gesto;

    Objeto(char letra, String nombre, int color, String gesto) {
        this.letra = letra;
        this.nombre = nombre;
        this.color = color;
        this.gesto = gesto;
    }

    public char letra() {
        return letra;
    }

    public String nombre() {
        return nombre;
    }

    /** Color RGB (0xRRGGBB) con el que se pinta en el Sordo y en el Mudo. */
    public int color() {
        return color;
    }

    public String gesto() {
        return gesto;
    }

    /** Ruta de la imagen dentro del classpath, p. ej. "/objetos/moneda.png". */
    public String imagen() {
        return "/objetos/" + name().toLowerCase() + ".png";
    }

    /** Busca el objeto por su letra. Devuelve null si la letra no es de ningún objeto. */
    public static Objeto deLetra(char letra) {
        for (Objeto o : values()) {
            if (o.letra == letra) {
                return o;
            }
        }
        return null;
    }
}
