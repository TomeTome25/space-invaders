// Define o estado do jogo a cada instante
data class Game(
    val area: Area,
    val alienShots: List<Shot>,
    val shipShot: Shot?,
    val ship: SpaceShip,
    val over: Boolean,
    val aliens: List<Alien>,
    val score: Int
)

fun startGame(): Game {
    return Game(
        area = Area(width = 700, height = 500),
        ship = SpaceShip(x = 350),
        shipShot = null,
        over = false,
        alienShots = listOf(),
        aliens = createAliens(),
        score = 0
    )
}
