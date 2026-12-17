# HANDSHAKE · Cirugía de urgencia 🩺

> **Tres jugadores. Un protocolo. Ninguno puede hacerlo solo.**
> Juego cooperativo en red para el **Interciclo (23/12/2026)** de *Programación de Servicios y Procesos*, 2.º DAM · MEDAC.

Ha llegado un paciente a urgencias con varios **cuerpos extraños** dentro. Hay que sacar los correctos, **en el orden correcto**, sin tocar los **órganos vitales** ni los **bordes de la herida**… y antes de que se acabe el tiempo.

---

## 1. Integrantes y roles en el grupo

| Integrante | Rol en el grupo | Parte del código |
| --- | --- | --- |
| _Nombre 1_ | Diseño de objetos / interfaz | `comun/Objeto.java`, `cliente/PanelJuego.java`, `PanelCuadricula.java` e `ImagenesObjetos.java` |
| _Nombre 2_ | Gráficos y sonido del Sordo | Imágenes de `src/main/resources/objetos/`, `cliente/PanelCuerpo.java` (pantalla del Sordo), canción y `cliente/ReproductorCancion.java` |
| _Nombre 3_ | Mapa / pantalla del Mudo | `servidor/Cuerpo.java`, `cliente/PanelOrden.java` |
| _Nombre 4_ | Lógica del juego | `servidor/JuegoCirugia.java`, clientes Sordo y Mudo |
| _Nombre 5_ | Servidor / Ciego / Marcador | `servidor/Servidor.java`, configuraciones de IntelliJ, `cliente/ClienteCiego.java`, `cliente/ClienteMarcador.java` |
| _Nombre 6_ | Protocolo / documentación / tests | `servidor/Partida.java`, README y tests |

En la mesa el día 23: un integrante maneja el **Marcador** (registra equipos y lanza partidas) y otro explica las reglas a los visitantes.

## 2. Temática: Cirugía de urgencia

| Rol | En la mesa | En el juego |
| --- | --- | --- |
| **CIEGO** | No mira ninguna pantalla (antifaz o biombo). Habla y oye. | Es **el cirujano**: mueve la **pinza** y **extrae**. Su pantalla está en negro; solo oye sonidos. |
| **SORDO** | Lleva **auriculares** conectados al PC 2: durante la partida suena la canción del juego. Ve y habla. | Ve **el cuerpo, los órganos, los bordes, los objetos y la pinza**, pero **no sabe qué hay que sacar ni en qué orden**. Guía al Ciego con la voz. |
| **MUDO** | No puede hablar. Ve y oye. | Tiene la **hoja de intervención**: qué objetos extraer y **en qué orden**. **No ve el cuerpo.** Se lo explica al Sordo con gestos. |

### Reglas del juego

- En el cuerpo hay **10 cuerpos extraños**, elegidos al azar entre 22 posibles (tabla de abajo). Cada uno se ve como un **dibujo** (imagen sin fondo) en el cuerpo y en la hoja del Mudo.
- Solo **4** hay que extraerlos, en un orden concreto. Los otros 6 son **señuelos**: el Sordo no sabe cuáles son.
- La pinza empieza en el **cuello** del paciente.
- **Cuenta atrás: 3:00.** Cada error **resta 10 segundos**. Si el reloj llega a 0, el paciente se pierde (derrota).
- **Son errores** (zumbido para el Ciego y aviso en rojo para el Sordo):
  - tocar el **borde** del cuerpo (la pinza no se mueve);
  - tocar un **órgano vital**: cerebro, pulmones, corazón, hígado, estómago o intestino (la pinza no se mueve);
  - extraer un objeto que **no toca** (un señuelo o uno que va más tarde);
  - **cortar en vacío** (extraer donde no hay nada).
- Se gana al extraer los 4 objetos en orden. Cuenta el tiempo empleado (con penalizaciones). En el podio, a igual tiempo gana quien tuvo menos errores.

### Cuerpos extraños

En cada partida salen 10 de estos 22 (4 a extraer + 6 señuelos). Están en `comun/Objeto.java` y sus imágenes en `src/main/resources/objetos/`.

| Imagen | Objeto | Gesto sugerido para el Mudo |
| :---: | --- | --- |
| <img src="src/main/resources/objetos/bala.png" alt="Bala" width="40"> | Bala | Haz una pistola con la mano |
| <img src="src/main/resources/objetos/cristal.png" alt="Cristal" width="40"> | Cristal | Limpia una ventana con la mano |
| <img src="src/main/resources/objetos/aguja.png" alt="Aguja" width="40"> | Aguja | Ponte una inyección en el brazo |
| <img src="src/main/resources/objetos/tornillo.png" alt="Tornillo" width="40"> | Tornillo | Gira un destornillador |
| <img src="src/main/resources/objetos/moneda.png" alt="Moneda" width="40"> | Moneda | Lanza una moneda al aire |
| <img src="src/main/resources/objetos/pila.png" alt="Pila" width="40"> | Pila | Cambia las pilas del mando de la tele |
| <img src="src/main/resources/objetos/llave.png" alt="Llave" width="40"> | Llave | Gira una llave en una cerradura |
| <img src="src/main/resources/objetos/cuchara.png" alt="Cuchara" width="40"> | Cuchara | Come sopa con una cuchara |
| <img src="src/main/resources/objetos/dado.png" alt="Dado" width="40"> | Dado | Agita y lanza un dado |
| <img src="src/main/resources/objetos/espejo.png" alt="Espejo" width="40"> | Espejo | Mírate en un espejo y péinate |
| <img src="src/main/resources/objetos/flor.png" alt="Flor" width="40"> | Flor | Huele una flor |
| <img src="src/main/resources/objetos/gafas.png" alt="Gafas" width="40"> | Gafas | Haz unas gafas con los dedos |
| <img src="src/main/resources/objetos/huevo.png" alt="Huevo" width="40"> | Huevo | Casca un huevo en una sartén |
| <img src="src/main/resources/objetos/iman.png" alt="Imán" width="40"> | Imán | Acerca las manos como si se atrajeran |
| <img src="src/main/resources/objetos/jabon.png" alt="Jabón" width="40"> | Jabón | Frótate las manos con jabón |
| <img src="src/main/resources/objetos/queso.png" alt="Queso" width="40"> | Queso | Ralla queso |
| <img src="src/main/resources/objetos/reloj.png" alt="Reloj" width="40"> | Reloj | Señálate la muñeca como pidiendo la hora |
| <img src="src/main/resources/objetos/silbato.png" alt="Silbato" width="40"> | Silbato | Sopla un silbato como un árbitro |
| <img src="src/main/resources/objetos/uva.png" alt="Uva" width="40"> | Uva | Come uvas de un racimo |
| <img src="src/main/resources/objetos/walkie.png" alt="Walkie-talkie" width="40"> | Walkie-talkie | Acerca un walkie a la boca y pulsa el botón |
| <img src="src/main/resources/objetos/yoyo.png" alt="Yoyó" width="40"> | Yoyó | Juega con un yoyó |
| <img src="src/main/resources/objetos/zapatilla.png" alt="Zapatilla" width="40"> | Zapatilla | Átate los cordones |

Imágenes: [Fluent Emoji](https://github.com/microsoft/fluentui-emoji) 3D de Microsoft (licencia MIT, copia en `src/main/resources/objetos/LICENSE-fluentui-emoji.txt`). La bala, el silbato y el walkie-talkie son dibujos propios.

### Controles del Ciego

| Tecla | Acción |
| --- | --- |
| Flechas o `W` `A` `S` `D` | Mover la pinza una casilla |
| `ESPACIO` o `ENTER` | Extraer |

Sonidos: **tono agudo** = extracción correcta · **zumbido grave** = error · **melodía** al ganar o perder.

### Reglas de mesa

1. El **Ciego** se pone el antifaz (o se sienta tras el biombo) y solo toca el teclado del PC 1. No puede mirar ninguna pantalla.
2. El **Sordo** se pone los **auriculares** del PC 2. Su programa reproduce la canción *«Sordo, que no un gordo»* desde que empieza la partida hasta que se gana o se pierde (si la partida durase más que la canción, vuelve a empezar). En cada partida nueva suena otra vez desde el principio. Volumen moderado: que no oiga la mesa, pero sin hacerse daño. No puede mirar la pantalla del Mudo.
3. El **Mudo** no puede hablar, ni susurrar, ni escribir: solo gestos. Cada objeto tiene un **gesto sugerido** en su pantalla (p. ej. *Bala* → pistola con la mano). Lista completa en «Cuerpos extraños». No puede mirar la pantalla del Sordo.
4. El Sordo y el Ciego sí pueden hablar entre ellos. El Ciego puede preguntar.
5. Entre partida y partida se limpian los auriculares con toallitas o se cambia la funda desechable.
6. Si alguien rompe una regla, la partida se reinicia y cuenta como derrota.

## 3. Montaje de la mesa

| PC | Programas | Quién lo usa |
| --- | --- | --- |
| **PC 1** | Servidor + **Ciego** + **Marcador** (con el podio a la vista del público) | Ciego (teclado) y el grupo (Marcador) |
| **PC 2** | **Sordo** | Sordo |
| **PC 3** | **Mudo** | Mudo |

Material: auriculares (de diadema, que tapen bien) para el Sordo conectados al PC 2, antifaz o biombo para el Ciego, toallitas o fundas desechables.

## 4. Cómo lanzarlo

Requisitos: **JDK 17** o superior e **IntelliJ IDEA** (Maven integrado). La base de datos es **SQLite**: el fichero `podio.db` se crea solo. Maven descarga solo las librerías (SQLite, JLayer para el MP3 del Sordo y JUnit para los tests).

### En un solo ordenador (pruebas)

En IntelliJ elige la configuración **Partida local completa** y pulsa ▶. En el Marcador escribe el nombre del equipo, el ciclo y pulsa **Empezar partida**. Haz clic en la ventana negra (Ciego) y juega.

### En red, con 3 ordenadores (el día 23)

Todos en la **misma red** (router o hotspot del móvil; las Wi-Fi de invitados suelen bloquear el tráfico entre equipos).

1. **PC 1**: lanza **1 Servidor**. En la consola salen sus IPs, p. ej. `192.168.1.34`. Lanza también **2 Marcador** y **3 Ciego** (`localhost 5000`).
2. **PC 2**: edita *Program arguments* de **4 Sordo** → `192.168.1.34 5000` y lánzalo.
3. **PC 3**: edita *Program arguments* de **5 Mudo** → `192.168.1.34 5000` y lánzalo.

**IP y puerto configurables**: los clientes reciben `[ip] [puerto]` y el servidor `[puerto] [temática] [segundos] [ficheroBD]`.

Sin IntelliJ, con el jar:

```bash
mvn package
```

```bash
java -cp target/handshake.jar es.medac.handshake.servidor.Servidor 5000 Cirugia 180 podio.db
```

```bash
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteMarcador localhost 5000
```

```bash
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteCiego localhost 5000
```

```bash
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteSordo 192.168.1.34 5000
```

```bash
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteMudo 192.168.1.34 5000
```

Tests de la lógica del juego (sin red): `mvn test`.

## 5. Protocolo

Mensajes de texto sobre TCP, **una línea por mensaje**: `TIPO datos`.

| Dirección | Mensaje | Quién | Significado |
| --- | --- | --- | --- |
| C → S | `HELLO <ROL>` | Todos | Me presento: `CIEGO`, `SORDO`, `MUDO` o `MARCADOR` |
| S → C | `WELCOME <ROL>` / `ERROR <motivo>` | Todos | Aceptado o rechazado (p. ej. rol ocupado) |
| S → C | `WAIT <n>/3` | Todos | Jugadores conectados |
| S → C | `STATE <estado>` | Todos | Cambio de estado de la partida |
| S → C | `THEME <temática>` | Marcador | Temática de la mesa (`Cirugia`) |
| C → S | `START <equipo>;<ciclo>` | Marcador | Registra al equipo visitante y empieza |
| S → C | `STARTED <segundos>` | Todos | Empieza la partida |
| S → C | `TIME <segundos>` | Todos | Tiempo restante (cada segundo y tras cada error) |
| C → S | `ACTION UP\|DOWN\|LEFT\|RIGHT` | Ciego | Mover la pinza |
| C → S | `ACTION PRESS` | Ciego | Extraer en la casilla de la pinza |
| S → C | `BOARD <f>,<c>,<evento>;<mapa>` | **Solo Sordo** | Posición de la pinza, último evento y cuerpo (ver abajo) |
| S → C | `GOAL <letras>;<n>` | **Solo Mudo** | Orden de extracción y cuántos van extraídos |
| S → C | `FEEDBACK OK` / `FEEDBACK FAIL` | **Solo Ciego** | Sonido de acierto o de error |
| S → C | `END WIN\|LOSE <segundos>` | Todos | Fin y tiempo empleado |
| S → C | `PODIUM pos;equipo;ciclo;seg;err\|…` | Marcador | Los 5 mejores tiempos |
| C → S | `RESTART` | Marcador | Nueva partida sin reiniciar el servidor |

**Formato de `BOARD`** (ejemplo: `9,7,ORGANO;######.A.######/#####.....#####/…`)

- `f,c`: fila y columna de la pinza.
- `evento`: `NADA`, `OK` (extraído), `BORDE`, `ORGANO`, `EQUIVOCADO` (objeto que no toca) o `VACIO` (corte en vacío).
- `mapa`: filas separadas por `/`, un carácter por casilla: `#` fuera del cuerpo · `.` tejido · minúscula = órgano (`b` cerebro, `p` pulmón, `c` corazón, `h` hígado, `e` estómago, `i` intestino) · mayúscula = cuerpo extraño (la letra de cada uno está en `comun/Objeto.java`; en pantalla se ve su imagen).

**Formato de `GOAL`** (ejemplo: `E,M,A,V;1`): letras en orden de extracción y número de objetos ya extraídos (el Mudo lo recibe al empezar y tras cada acierto).

### Asimetría de información (la impone el servidor)

`Partida.enviarInformacionDeRol()` manda `BOARD` **solo** al Sordo y `GOAL` **solo** al Mudo. El Ciego no recibe ninguno de los dos: solo `FEEDBACK`. El Sordo ve los 10 objetos pero no sabe cuáles son señuelos ni el orden; el Mudo sabe el orden pero no dónde está nada.

## 6. Diagrama de estados

### Servidor (partida)

```mermaid
stateDiagram-v2
    [*] --> ESPERANDO_JUGADORES
    ESPERANDO_JUGADORES --> LISTOS: 3 jugadores conectados
    LISTOS --> ESPERANDO_JUGADORES: se va un jugador
    LISTOS --> EN_JUEGO: START (marcador)
    EN_JUEGO --> EN_JUEGO: ACTION / TIME
    EN_JUEGO --> PAUSA: se cae un jugador
    PAUSA --> EN_JUEGO: vuelve el jugador
    EN_JUEGO --> VICTORIA: 4 objetos extraídos en orden
    EN_JUEGO --> DERROTA: el tiempo llega a 0
    VICTORIA --> LISTOS: RESTART
    DERROTA --> LISTOS: RESTART
```

### Dentro de EN_JUEGO: la operación

```mermaid
stateDiagram-v2
    [*] --> Buscando
    Buscando --> Buscando: mover a tejido (NADA)
    Buscando --> Error: tocar borde / órgano
    Buscando --> Error: extraer señuelo, objeto fuera de orden o vacío
    Error --> Buscando: -10 s (si queda tiempo)
    Error --> [*]: tiempo = 0 → DERROTA
    Buscando --> Extraido: extraer el objeto que toca
    Extraido --> Buscando: quedan objetos (siguiente de la lista)
    Extraido --> [*]: era el 4.º → VICTORIA
```

## 7. ¿Por qué cliente-servidor y no peer-to-peer?

Porque el juego **depende de que cada jugador sepa solo una parte**. Con un servidor central, el tablero y el objetivo viven únicamente en él y cada cliente recibe solo lo que le toca: el Mudo nunca recibe el cuerpo y el Sordo nunca recibe el orden, así que nadie puede "hacer trampa" mirando datos que no debería tener. En peer-to-peer cada nodo tendría que tener el estado completo (o fiarse de los demás), y la asimetría dependería de la buena fe de cada programa. Además, el servidor es **la única autoridad**: lleva el reloj, decide qué es un error, aplica la penalización y guarda el resultado en la base de datos, de modo que no hay conflictos entre copias del estado ni varios relojes desincronizados. Por último, simplifica la red: los tres clientes solo necesitan conocer una IP y un puerto, y el servidor puede empezar partidas nuevas sin que nadie se reconecte.

## 8. Base de datos y podio

- Fichero `podio.db` (SQLite) en la carpeta desde la que se lanza el servidor. No se sube a GitHub (`.gitignore`).
- Cada partida terminada se guarda, gane o pierda. **Solo las victorias entran en el podio**: 5 mejores tiempos; a igual tiempo, menos errores.
- Al cierre del Interciclo: **Exportar podio (CSV)** en el Marcador y se entrega al profesor.

```sql
CREATE TABLE resultados (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    tematica  TEXT    NOT NULL,
    equipo    TEXT    NOT NULL,
    ciclo     TEXT    NOT NULL,
    segundos  INTEGER NOT NULL,
    errores   INTEGER NOT NULL,
    victoria  INTEGER NOT NULL,   -- 1 ganó, 0 perdió
    fecha     TEXT    NOT NULL
);
```

## 9. Estructura del proyecto

```
src/main/java/es/medac/handshake/
├── comun/
│   ├── Protocolo.java          Mensajes y utilidades compartidas
│   ├── Conexion.java           Conexión TCP de los clientes
│   └── Objeto.java             Cuerpos extraños (letra, nombre, color, gesto e imagen)
├── servidor/
│   ├── Servidor.java           main: ServerSocket + temporizador
│   ├── ManejadorCliente.java   Un hilo por cliente
│   ├── Partida.java            Estados, reloj, penalizaciones y asimetría
│   ├── Podio.java              SQLite y top 5
│   ├── Juego.java              Interfaz de una temática
│   ├── Cuerpo.java             Silueta del paciente, órganos y bordes
│   ├── JuegoCirugia.java       ← Nuestro juego
│   └── JuegoDemo.java          Juego de ejemplo (plan B)
└── cliente/
    ├── ClienteBase.java        Ventana común: conectar y recibir
    ├── ClienteVisual.java      Parte común de Sordo y Mudo (reloj + panel)
    ├── PanelJuego.java         Panel central genérico
    ├── ImagenesObjetos.java    Carga y dibuja las imágenes de los objetos
    ├── ReproductorCancion.java Canción del Sordo (MP3 con JLayer) durante la partida
    ├── PanelCuerpo.java        Panel del Sordo: paciente, órganos, objetos y pinza
    ├── PanelOrden.java         Panel del Mudo: hoja de intervención
    ├── PanelCuadricula.java    Panel del juego de ejemplo
    ├── ClienteCiego.java       Pantalla negra + teclado + sonidos
    ├── ClienteSordo.java       Pinta BOARD
    ├── ClienteMudo.java        Pinta GOAL
    └── ClienteMarcador.java    Equipos (nombre y ciclo escritos a mano), partidas y podio
src/main/resources/objetos/       Imágenes PNG sin fondo de los 22 objetos
src/main/resources/audio/sordo.mp3 Canción que oye el Sordo durante la partida
src/test/java/es/medac/handshake/servidor/
└── JuegoCirugiaTest.java       Pruebas de reglas, asimetría y de que siempre se puede ganar
```

## 10. Problemas frecuentes

| Problema | Solución |
| --- | --- |
| El cliente se queda en «Conectando…» | IP o puerto mal puestos, o no estáis en la misma red. Probad `ping` a la IP del servidor. |
| Funciona en local pero no en red | Cortafuegos de Windows: permite Java en redes privadas **y públicas**. |
| `Address already in use` | Ya hay un servidor abierto. Ciérralo o usa otro puerto. |
| «El rol X ya está ocupado» | Cada rol solo puede abrirse una vez. |
| El Ciego no responde a las teclas | Haz clic en la ventana negra para darle el foco. |
| El Ciego no oye el zumbido | Revisa el volumen del PC 1. Si no hay salida de audio, suena el pitido del sistema. |
| El Sordo no oye la canción | Conecta los auriculares **antes** de abrir el programa del Sordo y ponlos como dispositivo de salida predeterminado de Windows. La canción empieza al pulsar *Empezar partida*, no antes. Si sale `[cancion] ...` en la consola, mira el mensaje. |
| IntelliJ marca en rojo SQLite, JLayer o JUnit | *Reload All Maven Projects*. |

## 11. Lista de comprobación antes del 23

- [ ] Partida completa en red con 3 ordenadores.
- [ ] El Mudo nunca ve el cuerpo y el Sordo nunca ve el orden.
- [ ] El tiempo se agota y la partida termina en derrota.
- [ ] *Nueva partida* funciona sin reiniciar el servidor.
- [ ] El podio guarda los resultados y se exporta a CSV.
- [ ] Etiqueta `v1.0` creada en GitHub.
