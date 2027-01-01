# chess-software

Sistema de salas para jugar al ajedrez entre dos personas. Un jugador crea una sala, comparte su código de cuatro
letras y el otro se une para jugar. Las partidas quedan registradas y se pueden reproducir después jugada a jugada.

Son dos aplicaciones Java independientes que se comunican por HTTP: un backend con las salas, las reglas y la
persistencia, y un frontend de escritorio con el tablero.

- [Cómo ejecutar](#cómo-ejecutar)
- [Capturas](#capturas)
- [Arquitectura de sistemas](#arquitectura-de-sistemas)
- [Contrato de comunicación](#contrato-de-comunicación)
- [Arquitectura hexagonal del backend](#arquitectura-hexagonal-del-backend)
- [Arquitectura hexagonal del frontend](#arquitectura-hexagonal-del-frontend)
- [Modelo de datos](#modelo-de-datos)
- [Cómo se conectan los usuarios](#cómo-se-conectan-los-usuarios)
- [Reglas de ajedrez](#reglas-de-ajedrez)
- [Idea propia: reproductor de partidas](#idea-propia-reproductor-de-partidas)
- [Verificación](#verificación)
- [Límites conocidos](#límites-conocidos)

## Cómo ejecutar

### Requisitos

- JDK 25
- Maven, o IntelliJ IDEA, que ya lo incluye
- Conexión a Internet la primera vez, para descargar las dependencias

| Aplicación | Dependencias |
|---|---|
| Backend | Javalin (servidor HTTP), Gson (JSON), sqlite-jdbc (base de datos), SLF4J (registro) |
| Frontend | Gson (JSON). La interfaz usa Swing y las peticiones `java.net.http`, incluidos en el JDK |
| Pruebas | JUnit y AssertJ |

### Con IntelliJ IDEA

1. Abre la carpeta del repositorio. El `pom.xml` de la raíz carga los dos módulos.
2. Ejecuta el backend: `software.ulpgc.chess.architecture.Main`.
3. Ejecuta el frontend: `software.ulpgc.chess.frontend.Main`.

Cada ventana del frontend es un jugador. Para jugar en un solo equipo, ejecútalo dos veces activando
*Modify options > Allow multiple instances* en su configuración de ejecución.

### Con Maven

Desde la raíz del repositorio, y cada orden en una terminal:

```
mvn compile
mvn -f backend/pom.xml exec:java "-Dexec.mainClass=software.ulpgc.chess.architecture.Main"
mvn -f frontend/pom.xml exec:java
```

### Configuración

| Qué | Valor | Dónde se cambia |
|---|---|---|
| Puerto del backend | `7070` | `Main` del backend |
| Base de datos | SQLite, en `data/chess.db`. Se crea sola al arrancar, en la carpeta desde la que se ejecuta | `Main` del backend |
| Dirección del backend para el frontend | `http://localhost:7070` | Opción de la máquina virtual `-Dbackend.url=...` |

La base de datos no se sube al repositorio.

## Capturas
**Tablero durante una partida**

![Tablero durante una partida](docs/captura-tablero.png)

**Sala creada, esperando rival**

![Sala creada con su código](docs/captura-sala.png)

**Partida registrada en el reproductor**

![Reproductor de partidas](docs/captura-reproductor.png)

## Arquitectura de sistemas

![Arquitectura de sistemas](docs/sistema.png)

| Parte | Responsabilidad |
|---|---|
| Frontend | Mostrar el tablero y las salas, recoger los movimientos y reproducir partidas |
| Backend | Coordinar jugadores y salas, validar las reglas del ajedrez y registrar las partidas |
| Base de datos | Guardar jugadores, salas y partidas |

El frontend nunca accede a la base de datos: solo conoce el contrato HTTP. El backend no sabe nada de la interfaz,
así que se podría sustituir por otra sin cambiarlo.

## Contrato de comunicación

HTTP con cuerpos JSON.

| Método y ruta | Cuerpo | Respuesta |
|---|---|---|
| `POST /players` | `{name}` | 201, el jugador con su `id` |
| `GET /players` | | 200, lista de jugadores |
| `POST /rooms` | `{name, playerId}` | 201, la sala con su `code` |
| `GET /rooms` | | 200, lista de salas |
| `GET /rooms/{code}` | | 200, la sala con su partida |
| `POST /rooms/{code}/join` | `{playerId}` | 200 |
| `POST /rooms/{code}/play` | `{playerId, from, to, promotion?}` | 200 |
| `POST /rooms/{code}/resign` | `{playerId}` | 200 |

`GET /rooms/{code}` sirve tanto para seguir una partida en curso como para consultar una terminada:

```json
{
  "name": "Final de torneo",
  "code": "KQRB",
  "status": "PLAYING",
  "whitePlayer": { "name": "Ana", "id": "..." },
  "blackPlayer": { "name": "Luis", "id": "..." },
  "game": {
    "turn": "BLACK",
    "status": "ACTIVE",
    "fenPosition": "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
    "moves": [{ "from": { "file": "E", "rank": "R2" }, "to": { "file": "E", "rank": "R4" } }],
    "winner": ""
  }
}
```

- Las casillas se envían como `"e2"`. `promotion` es el símbolo FEN de la pieza elegida al coronar (`"Q"`, `"n"`...).
- `blackPlayer` no aparece mientras la sala espera rival.
- Estados de la sala: `WAITING`, `PLAYING` y `FINISHED`.
- Estados de la partida: `ACTIVE`, `CHECK`, `CHECKMATE`, `STALEMATE` y `RESIGNED`.

### Errores

Los errores previstos devuelven `{"error": "motivo"}`, y el frontend muestra ese motivo al usuario.

| Código | Cuándo |
|---|---|
| 400 | Datos incompletos, JSON mal formado, o unirse a una sala que no existe |
| 404 | Consultar una sala que no existe |
| 409 | Movimiento inválido, jugar fuera de turno o unirse a una sala que ya está completa |

Si se pierde la conexión con el backend, el frontend avisa, sigue reintentando y se recupera solo cuando vuelve.

## Arquitectura hexagonal del backend

![Arquitectura hexagonal del backend](docs/backend-hexagonal.png)

Todo está en `backend/`, bajo el paquete `software.ulpgc.chess`.

| Capa | Paquete | Clases principales |
|---|---|---|
| Modelo | `architecture.model` | `Board`, `Position`, `Game`, `Move`, `Room`, `Player` |
| Dominio | `architecture.domain` | `GameEngine`, `RoomEngine`, `MoveValidator`, `PositionUpdater` y las reglas (`Rule`) |
| Casos de uso | `architecture.usecase` | `CreatePlayerUseCase`, `CreateRoomUseCase`, `JoinRoomUseCase`, `PlayUseCase`, `ResignUseCase` |
| Puertos de entrada | `architecture.usecase` | `UseCase` |
| Puertos de salida | `architecture.ports` | `Store`, `Mapper`, `GenericSerializer`, `ClassSerializer` y sus inversos |
| Adaptadores de entrada | `infrastructure.adapters.api` y `command` | `ChessServer` y un `Command` por ruta |
| Adaptadores de salida | `infrastructure.adapters.persistance`, `mapping` y `serialization` | `SqliteRoomStore`, `SqlitePlayerStore`, los mappers y los serializadores JSON y FEN |

Una petición recorre este camino:

```
ChessServer → PlayCommand → PlayUseCase → RoomEngine → GameEngine
                                 │
                                 └→ Store ← SqliteRoomStore → SQLite
```

- Los casos de uso no conocen Javalin ni SQLite. Reciben sus datos en un `record` y trabajan contra el puerto `Store`.
- Cada `Command` traduce la petición HTTP a la entrada de un caso de uso, y nada más.
- Los DTO (`RoomDto`, `GameDto`, `MoveDto`) separan el modelo de lo que se envía y se guarda, de modo que cambiar el
  dominio no cambia el contrato sin querer.
- `Main` es el único sitio donde se eligen los adaptadores.

## Arquitectura hexagonal del frontend

![Arquitectura hexagonal del frontend](docs/frontend-hexagonal.png)

Todo está en `frontend/`, bajo el paquete `software.ulpgc.chess.frontend`.

| Capa | Paquete | Clases principales |
|---|---|---|
| Modelo | `architecture.model` | `Position`, `Room`, `Game`, `Replay`, `Notation` |
| Casos de uso | `architecture.usecase` | `RegisterPlayer`, `CreateRoom`, `JoinRoom`, `ListRooms`, `FindRoom`, `PlayMove`, `Resign` |
| Puerto de servicio | `architecture.ports` | `ChessService` |
| Adaptador de entrada | `infrastructure.adapters.swing` | `MainFrame`, las vistas y los componentes, como `BoardPanel` |
| Adaptador de salida | `infrastructure.adapters.http` | `HttpChessService`, `RoomDtoMapper` |

Las vistas solo llaman a casos de uso: ninguna construye peticiones. El adaptador HTTP es sustituible, y las pruebas lo
demuestran al usar `InMemoryChessService`, que implementa el mismo puerto sin red.

Otras decisiones:

- Las vistas y los componentes no heredan de clases de Swing: las contienen y las exponen con `component()`. Para dibujar
  y escuchar eventos implementan interfaces como `Icon` o `MouseInputListener`.
- Las llamadas al backend se hacen fuera del hilo de Swing (`Background`), para que la ventana no se congele.
- `ChessService` avisa de los fallos con excepciones del JDK: `IllegalStateException` si la operación se rechaza y
  `UncheckedIOException` si no hay conexión.

## Modelo de datos

![Modelo de datos](docs/datos.png)

**`players`**: `id` (UUID) y `name`.

**`rooms`**: `code`, `name`, `status`, `white_player_id`, `black_player_id` y `game`.

Cada sala tiene una única partida, por eso se guarda en la misma fila, en la columna `game`, como JSON con la posición en
FEN, la lista completa de movimientos, el estado y el ganador. Se guarda tras cada movimiento, así que una partida a
medias sobrevive a un reinicio del backend.

## Cómo se conectan los usuarios

1. Un jugador crea una sala y recibe un código de cuatro letras. Juega con blancas.
2. Comparte el código, o la otra persona encuentra la sala en la lista de salas que esperan rival.
3. Al unirse el segundo jugador, la sala pasa de `WAITING` a `PLAYING` y empieza la partida.

El frontend consulta la sala cada segundo para enterarse del movimiento del rival.

## Reglas de ajedrez

Las valida todas el backend. `MoveValidator` aplica una lista de reglas independientes que implementan `Rule`; un
movimiento es legal si las cumple todas.

**Implementadas:** movimiento de cada pieza, capturas, enroque corto y largo, captura al paso, coronación a elegir entre
dama, torre, alfil y caballo, jaque, prohibición de dejar al propio rey en jaque, jaque mate, rey ahogado y abandono.

**No implementadas:** tablas por acuerdo, por repetición, por la regla de los 50 movimientos o por material
insuficiente.

El frontend solo comprueba que sea tu turno y que muevas una pieza tuya, para responder al instante.

## Idea propia: reproductor de partidas

Las partidas terminadas aparecen en la pantalla principal y se pueden ver jugada a jugada: avanzar, retroceder, saltar a
cualquier movimiento o reproducirlas solas a tres velocidades.

Encaja con el proyecto porque da utilidad al registro de partidas, que sin él solo serían datos guardados. Además, no
necesitó cambiar el backend ni el contrato: `Replay` reconstruye cada posición a partir de los movimientos que ya se
guardaban. Es una clase inmutable del modelo, sin nada de Swing, así que se prueba sin abrir ninguna ventana.

## Verificación

### Pruebas automatizadas

Se ejecutan con `mvn test`: 80 en el backend y 13 en el frontend.

| Qué se comprueba | Dónde |
|---|---|
| Crear una sala, unir a dos usuarios y rechazar a un tercero | `RoomTest` |
| La partida se conserva al reiniciar con la misma base de datos SQLite | `RoomTest` |
| Un movimiento ilegal se rechaza y no altera lo guardado | `RoomTest` |
| Salas y jugadores inexistentes, y jugar fuera de turno | `RoomTest` |
| Movimiento de las piezas, enroque, captura al paso, coronación y jaque | `GameMovementTest`, `GameRulesEdgeCasesTest` |
| El frontend envía y lee el JSON del contrato, y distingue un rechazo de una desconexión | `HttpChessServiceTest` |
| Los casos de uso del frontend funcionan con un doble en lugar del adaptador HTTP | `FrontendUseCasesTest` |
| El reproductor avanza, retrocede y reconstruye las posiciones | `FrontendModelTest` |

### Comprobaciones manuales

Cubren lo que las pruebas no alcanzan: las dos aplicaciones reales comunicándose.

| Comprobación | Resultado                                                                                                                                                                                                                                                            |
|---|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Clonar el repositorio en una carpeta nueva y ejecutar backend y frontend siguiendo este README | Las dos aplicaciones se ejecutan correctamente.                                                                                                                                                                                                                      |
| Jugar varios movimientos entre dos ventanas, intentar uno ilegal y reiniciar el backend a mitad | Los movimientos se registran y los turnos se alternan. Ante un movimiento ilegal sale un mensaje: "El movimiento no es válido". Si se reinicia el backend sale un mensaje temporalmente: "No hay conexión con el servidor (http://localhost:7070). Reintentando...". |
| Abrir en el reproductor la partida terminada | Todos los movimientos válidos de la partida quedan registrados, se puede observar manualmente cada uno y reproducir la secuencia de forma automática.                                                                                                                |

## Límites conocidos

- **Comunicación:** el frontend pregunta cada segundo en lugar de usar WebSocket, así que el movimiento del rival puede
  tardar ese tiempo en aparecer.
- **Seguridad:** no hay autenticación. El identificador del jugador es lo único que lo acredita, y las listas de salas y
  jugadores lo muestran.
- **Sesión:** el jugador vive mientras la ventana está abierta. Al cerrarla no se puede volver a entrar como ese jugador,
  aunque la partida siga guardada.
- **Desconexiones:** no se avisa de que el rival ha cerrado la aplicación. La partida queda en curso.
- **Concurrencia:** no se bloquea la sala mientras se procesa un movimiento, así que dos peticiones simultáneas sobre la
  misma sala podrían pisarse.
- **Reglas:** faltan las formas de tablas indicadas en [Reglas de ajedrez](#reglas-de-ajedrez).