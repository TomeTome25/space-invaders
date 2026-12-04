import pt.isel.canvas.*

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

fun squidRow(y: Int): List<Alien> {

    return (0..21).map {i -> Alien(
        x = 50 + i * 56,
        y = y,
        type = AlienType.SQUID
    )}

}

fun crabRow(y: Int): List<Alien> {

    return (0..21).map {i -> Alien(
        x = 50 + i * 56,
        y = y,
        type = AlienType.CRAB
    )}

}

fun octopusRow(y: Int): List<Alien> {

    return (0..10).map {i -> Alien(
        x = 50 + i * 56,
        y = y,
        type = AlienType.OCTOPUS
    )}

}

fun createAliens(): List<Alien> {

    return squidRow(50) + squidRow(110) + crabRow(170) + crabRow(230) + octopusRow(290)


}

fun drawAlien(canvas: Canvas, alien: Alien) {

    when (alien.type) {
        AlienType.SQUID ->
        canvas.drawImage("invaders.png|0,0,112,80",
        alien.x, alien.y, 56, 50)

        AlienType.CRAB ->
        canvas.drawImage(
        "invaders.png|0,80,112,80",
        alien.x, alien.y, 56, 50
        )

        AlienType.OCTOPUS ->
        canvas.drawImage(
        "invaders.png|0,160,112,80",
        alien.x, alien.y, 56, 50
        )
    }
}

fun drawAllAliens(canvas: Canvas, aliens: List<Alien>) {

    // Desenhar alien
    aliens.forEach { alien -> drawAlien(canvas, alien) }


}