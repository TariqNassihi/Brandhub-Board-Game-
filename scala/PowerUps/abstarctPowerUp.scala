package PowerUps

import Grid.beetleGrid
import pieces.*
import gameSettings.gameSize
import gamelib.*

import java.awt.Graphics2D

/**
 * Abstract class representing a power-up in the game.
 *
 * @param name   The name of the power-up.
 * @param column The column in the grid where the power-up is displayed.
 */

abstract class PowerUp(val name: String, column:Int) extends Drawable {
  var imagePath: String = "empty"
  // The duration of the power-up in turns.
  var duration: Int = -1

  /**
   * Draws the power-up at the specified grid position.
   *
   * @param g The graphics context used to draw the power-up.
   */
  override def draw(g: Graphics2D): Unit = {
    g.drawImage(
      AssetsLoader.loadImage(imagePath),
      gameSize.cellHeight * column,
      gameSize.cellWidth * gameSize.rows ,
      gameSize.cellWidth,
      gameSize.cellHeight - 30 ,
      null
    )
  }
  var extra: gamePiece = gamePiece.dummy

  /**
   * Applies the power-up to a game piece.
   *
   * @param turn  The current player's turn.
   * @param piece The game piece to modify.
   * @return The modified game piece.
   */
  def usePowerUp(turn: String, piece: gamePiece): gamePiece

  /**
   * Ends the effect of the power-up on a game piece.
   *
   * @param piece The game piece to revert.
   * @return The reverted game piece.
   */
  def end(piece: gamePiece): gamePiece
}



/**
 * Companion object for managing power-ups in the game.
 */
object PowerUp {
  private var usedPowerUps: List[(gamePiece, PowerUp)] = List()

  /**
   * Add a power-up to the list of used power-ups
   *
   * @param piece   The game piece
   * @param powerUp The power-up to associate
   */
  def addPowerUp(piece: gamePiece, powerUp: PowerUp): Unit = {
    usedPowerUps = (piece, powerUp) :: usedPowerUps
  }


  /**
   * Remove a specific power-up from a piece
   *
   * @param piece   The game piece
   * @param powerUp The power-up to remove
   */
  def removePowerUp(piece: gamePiece, powerUp: PowerUp): Unit = {
    usedPowerUps = usedPowerUps.filterNot { case (p, pu) => p == piece && pu == powerUp }
  }

  /**
   * Updates the durations of active power-ups and ends them when necessary.
   *
   * @return The updated game piece, if a power-up's duration has expired, otherwise `gamePiece.dummy`.
   */
  def update(): gamePiece = {
    var updatedPiece: gamePiece = gamePiece.dummy
    val pw = usedPowerUps

    // Iterate over all used power-ups.
    pw.foreach { case (piece, powerUp) =>
      powerUp.duration -= 1
      // If the power-up duration has expired:
      if (powerUp.duration == 0) {
        val newPiece =  powerUp.end(piece)
        removePowerUp(piece, powerUp)
        println(s"Power-up ended: ${powerUp.name}")
        updatedPiece = newPiece
      }
    }
    updatedPiece
  }

}



