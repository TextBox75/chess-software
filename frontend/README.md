# Frontend de chess-software

Aplicación de escritorio en Java con Swing. Es independiente del backend: tiene su propio `pom.xml` y se comunica
con él solo por HTTP.

## Ejecutar

Necesita JDK 25 y el backend arrancado en el puerto 7070.

- **IntelliJ IDEA:** abre la carpeta del repositorio, que carga el backend y el frontend a la vez, y ejecuta
  `software.ulpgc.chess.frontend.Main`.
- **Terminal:** `mvn -f frontend/pom.xml compile exec:java`

Cada ventana es un jugador. Para jugar en un solo equipo, ejecuta `Main` dos veces (en IntelliJ, activa
*Modify options > Allow multiple instances* en la configuración de ejecución).

Si el backend está en otra dirección, indícala con la opción de la máquina virtual
`-Dbackend.url=http://servidor:7070`.

Dependencias: Gson para el JSON y JUnit para las pruebas. Las peticiones usan `java.net.http`, incluido en el JDK.

## Arquitectura hexagonal

```
 swing (entrada) ──> architecture/usecase ──> architecture/ports <── http (salida)
                              │                 ChessService          HttpChessService
                              v
                     architecture/model
```

Paquetes dentro de `software.ulpgc.chess.frontend`:

| Paquete | Contenido |
|---|---|
| `architecture.model` | `Position`, `Room`, `Game`, `Replay`, `Notation`... No conoce ni Swing ni la red |
| `architecture.usecase` | `RegisterPlayer`, `CreateRoom`, `JoinRoom`, `ListRooms`, `FindRoom`, `PlayMove`, `Resign` |
| `architecture.ports` | `ChessService`, el puerto hacia el backend |
| `infrastructure.adapters.http` | `HttpChessService`, los DTO y `RoomDtoMapper`, que traduce el JSON |
| `infrastructure.adapters.swing` | Ventana, vistas y componentes. Solo llaman a casos de uso, nunca hacen peticiones |
| `Main` | Único sitio donde se elige el adaptador |

`ChessService` avisa de los fallos con excepciones del JDK: `IllegalStateException` si la operación se rechaza y
`UncheckedIOException` si no hay conexión.

Las vistas y los componentes no heredan de clases de Swing: las contienen y las exponen con `component()`. Para
dibujar y escuchar eventos implementan interfaces (`Icon`, `MouseInputListener`, `FocusListener`...).

Las llamadas al backend se hacen fuera del hilo de Swing (`Background`), para que la ventana no se congele.

### Quién valida qué

- **Frontend:** campos vacíos, formato del código, que sea tu turno y que muevas una pieza tuya.
- **Backend:** todas las reglas del ajedrez. Es quien decide si un movimiento es legal.

`Position.apply` coloca las piezas de un movimiento ya aceptado (con enroque, captura al paso y coronación) para
poder reproducir la partida. No decide si es legal.

## Contrato con el backend

| Método y ruta | Cuerpo | Respuesta |
|---|---|---|
| `POST /players` | `{name}` | 201 `{id, name}` |
| `POST /rooms` | `{name, playerId}` | 201 sala |
| `GET /rooms` | | 200 lista de salas |
| `GET /rooms/{code}` | | 200 sala |
| `POST /rooms/{code}/join` | `{playerId}` | 200 |
| `POST /rooms/{code}/play` | `{playerId, from, to, promotion?}` | 200 |
| `POST /rooms/{code}/resign` | `{playerId}` | 200 |

Sala:

```json
{
  "name": "Final de torneo",
  "code": "KQRB",
  "status": "WAITING | PLAYING | FINISHED",
  "whitePlayer": { "id": "...", "name": "Ana" },
  "blackPlayer": { "id": "...", "name": "Luis" },
  "game": {
    "turn": "WHITE | BLACK",
    "status": "ACTIVE | CHECK | CHECKMATE | STALEMATE | RESIGNED",
    "fenPosition": "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
    "moves": [{ "from": { "file": "E", "rank": "R2" }, "to": { "file": "E", "rank": "R4" } }],
    "winner": "WHITE | BLACK | (vacío)"
  }
}
```

- `blackPlayer` no aparece mientras la sala espera rival.
- `from` y `to` se envían como `"e2"`. `promotion` es el símbolo FEN de la pieza (`"Q"`, `"n"`...).
- Los errores son `{"error": "motivo"}` con código 4xx, y ese motivo es el que ve el usuario.

## Idea propia: reproductor de partidas

Las partidas terminadas aparecen en la pantalla principal y se recorren jugada a jugada, con reproducción
automática, pulsando un movimiento de la planilla o con las flechas del teclado. `Replay` reconstruye
cada posición a partir de los movimientos registrados, así que no necesita nada nuevo del backend.

## Pruebas

`mvn -f frontend/pom.xml test`, o desde IntelliJ sobre `src/test/java`.

Cubren el modelo, los casos de uso y el adaptador HTTP contra un servidor local de prueba. `InMemoryChessService`
implementa el mismo puerto que `HttpChessService`: demuestra que el adaptador se puede sustituir por un doble sin
tocar los casos de uso.

## Límites conocidos

- El movimiento del rival llega por consulta periódica (1 segundo), no por WebSocket.
- El jugador vive mientras la ventana está abierta: al cerrarla no se puede volver a entrar como ese jugador.
- No hay autenticación. El identificador del jugador es lo único que lo acredita.
