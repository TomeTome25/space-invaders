import pt.isel.canvas.*

//Atualiza o estado do jogo, ou seja, faz um novo 'render'
fun renderGame(arena: Canvas, game: Game) {
    arena.erase()
    drawAllAliens(arena, game.aliens)
    //arena.drawRect(game.ship.x - 25, 450, 50, 10, GREEN)
    //arena.drawRect(game.ship.x - 2, 445, 4, 5, YELLOW)
    arena.drawImage("spaceship.png", game.ship.x - 25, 450, 50, 30)
    arena.drawText(10, 480, game.score.toString(), WHITE)

    val shot = game.shipShot
    if (shot != null) {
        arena.drawRect(shot.x - 2, shot.y, 4, 7, WHITE)
    }

    for (i in game.alienShots) {
        arena.drawRect(i.x - 2, i.y, 4, 7, RED)
    }

    if (game.over && !game.aliens.isEmpty()) {
        arena.drawText(220, 250, "GAME OVER", RED, 40)
    }else if (game.over && game.aliens.isEmpty()) {
        arena.drawText(220, 250, "YOU WIN!", GREEN, 40)
    }
}


//Definir colisoes de disparos com base nos limites do tiro
fun shotCollision(shipShot: Shot, alienShot: Shot): Boolean {
    val shipShotLeft = shipShot.x - 2
    val shipShotRight = shipShot.x + 2
    val shipShotTop = shipShot.y
    val shipShotBottom = shipShot.y + 7

    val alienShotLeft = alienShot.x -2
    val alienShotRight = alienShot.x + 2
    val alienShotTop = alienShot.y
    val alienShotBottom = alienShot.y + 7

    return shipShotLeft <= alienShotRight &&
            shipShotRight >= alienShotLeft &&
            shipShotTop <= alienShotBottom &&
            shipShotBottom >= alienShotTop
}

//Definir colisoes de disparos com a nave terrestre
fun shipCollision(ship: SpaceShip, alienShot: Shot): Boolean {
    val shipLeft = ship.x - 25
    val shipRight = ship.x + 25
    val shipTop = 450
    val shipBottom = 460

    val alienShotLeft = alienShot.x - 2
    val alienShotRight = alienShot.x + 2
    val alienShotTop = alienShot.y
    val alienShotBottom = alienShot.y + 7

    return shipLeft <= alienShotRight &&
            shipRight >= alienShotLeft &&
            shipTop <= alienShotBottom &&
            shipBottom >= alienShotTop
}

fun alienCollision(alien: Alien, shipShot: Shot): Boolean {

    val shipShotLeft = shipShot.x - 2
    val shipShotRight = shipShot.x + 2
    val shipShotTop = shipShot.y
    val shipShotBottom = shipShot.y + 7

    if (shipShotRight >= alien.x && shipShotLeft <= alien.x + 56 && shipShotBottom >= alien.y && shipShotTop <= alien.y + 50) {
        return true

    }
    return false
}

fun alienPoints(alien : Alien): Int {
    return when (alien.type) {
        AlienType.SQUID -> 30
        AlienType.CRAB -> 20
        AlienType.OCTOPUS -> 10
    }
}

fun main() {
    print("Jogo a carregar...")

    onStart {
        var game = startGame()
        val arena = Canvas(700, 500, BLACK)

        renderGame(arena, game)


        //Permite controlar a nave usando o onMouseMove
        arena.onMouseMove { mouse ->
            if (!game.over) {

                val shipHalfWidth = 25
                val spaceShipX =
                    if (mouse.x < shipHalfWidth) {shipHalfWidth}
                    else if (mouse.x > arena.width - shipHalfWidth) {arena.width - shipHalfWidth}
                    else {mouse.x}

                game = game.copy(ship = SpaceShip(x = spaceShipX))
                renderGame(arena, game)
            }}


        //Disparo da nave utilizando onMouseDown
        arena.onMouseDown {
            if (!game.over) {

                if (game.shipShot == null) {
                    game = game.copy(shipShot = Shot(game.ship.x, 438, 4))
                    renderGame(arena, game)
                }}
        }


        //Disparo da nave com a tecla 'Espaco'
        arena.onKeyPressed { key ->
            if (!game.over) {

                if (game.shipShot == null && key.char == ' ') {
                    game = game.copy(shipShot = Shot(game.ship.x, 438, 4))
                    renderGame(arena, game)
                }}
        }


        //Definicao de 70fps = 14ms
        arena.onTimeProgress(14) {
            if (!game.over) {

                //Disparo da nave terrestre
                val shot = game.shipShot
                if (shot != null) {
                    val nextY = shot.y - shot.speed
                    if (nextY + 7 <= 0) {
                        game = game.copy(shipShot = null)
                    } else game = game.copy(shipShot = Shot(shot.x, nextY, shot.speed))
                }

                // Colisão do disparo da nave com os aliens
                val shipShot = game.shipShot

                if (shipShot != null) {
                    val remainingAliens = game.aliens.filter { alien ->
                        !alienCollision(alien, shipShot)
                    }

                    val hitAliens = game.aliens.filter { alien ->
                        alienCollision(alien, shipShot)
                    }
                    val pointsEarned = hitAliens.map { alien ->
                        alienPoints(alien)
                    }.sum()

                    if (remainingAliens.size < game.aliens.size) {
                        game = game.copy(
                            aliens = remainingAliens,
                            shipShot = null,
                            score = game.score + pointsEarned
                        )
                    }
                }


                //Disparo das naves Aliens
                game = game.copy(alienShots = game.alienShots.map { alienShot ->
                    alienShot.copy(y = alienShot.y + alienShot.speed)
                }
                    .filter { alienShot ->
                        alienShot.y < arena.height
                    }
                )


                //Validacao e comportamento da colisao entre disparos
                val currentShot = game.shipShot
                val currentAlienShot = game.alienShots.size

                if (currentShot != null) {
                    game = game.copy(alienShots = game.alienShots.filter { alienShot ->
                        !shotCollision(currentShot, alienShot)
                    }

                    )

                    if (game.alienShots.size < currentAlienShot) {
                        game = game.copy(
                            shipShot = null,
                            score = game.score + (currentAlienShot - game.alienShots.size)
                        )
                    }
                }


                //Validacao da colisao de disparos com a nave terrestre
                for (alienShot in game.alienShots) {
                    if (shipCollision(game.ship, alienShot)) {
                        game = game.copy(over = true)
                    }
                }

                if (game.aliens.isEmpty()) {
                    game = game.copy(over = true)
                }

                if (game.aliens.any { alien ->
                        alien.y + 50 >= 450
                    }) {
                    game = game.copy(over = true)
                }
                renderGame(arena, game)
            }
        }


        //Criar novo disparo aleatorio das naves alien a cada 250ms
        arena.onTimeProgress(period = 250) {
            if (!game.over) {

                if ((0..1).random() == 1) {
                    val newAlienShot = Shot(
                        x = (0..699).random(),
                        y = 0,
                        speed = (1..4).random()
                    )

                    game = game.copy(alienShots = game.alienShots + newAlienShot)
                }}
        }
    }

}

