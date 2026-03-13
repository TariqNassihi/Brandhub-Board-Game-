package Mouse
import Game.game
import Drawing.Drawing
import pieces.*
import gameSettings.gameSize
import Grid.beetleGrid

/**
 * The MouseClick object handles mouse click events during the game.
 * 
 */
object MouseClick {

  /**
   * Handles mouse click events. It processes the click based on the x and y coordinates
   *
   * @param x The x-coordinate of the mouse click
   * @param y The y-coordinate of the mouse click
   * @param beetlegrid The current game grid (beetleGrid) for the game
   * @param drawing The Drawing object that manages the drawing of the grid and pieces
   */
  def onClick(x: Int, y: Int, beetlegrid: beetleGrid, drawing: Drawing): Unit = {
    // Calculate the grid position from the mouse click (in terms of grid rows and columns)
    val row = x / gameSize.cellWidth
    val column = y / gameSize.cellHeight
    // check if it's a powerup selection
    if (column == gameSize.rows && row < 5) { // Last row (power-ups)
     game.handlePowerUpClick(beetlegrid, row) match {
        case Some(pieces) => drawing.drawPiece(pieces)
        case None =>
      }
      // Check if the position is valid and if the king piece is a Defender (if not the attackers won the game)
    } else if (beetlegrid.isValidPosition(row, column) && gamePiece.king.isInstanceOf[Defender]) {
      val piece = beetlegrid.grid(row)(column)
      val pieces = game.handleTurn(piece, row, column, beetlegrid)
      drawing.drawPiece(pieces)
    }

    // Check if the game is won by the attackers or defenders
    if (gamePiece.king.isInstanceOf[empty]) {
      println("Attackers Won!!")
    } else if (gamePiece.king.isInstanceOf[throne]) {
      println("Defenders Won!!")
    }
  }

}
