// Estrutura dos Aliens
enum class AlienType {
    SQUID,
    CRAB,
    OCTOPUS
}

data class Alien (
    val x: Int,
    val y: Int,
    val type: AlienType
)

fun startGame(): Game {
    return Game(
        area = Area(width = 700, height = 500),
        ship = SpaceShip(x = 350),
        shipShot = null,
        over = false,
        alienShots = listOf()
    )
}