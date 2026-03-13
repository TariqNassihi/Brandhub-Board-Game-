package Drawing
import gamelib.*
import scala.jdk.CollectionConverters.*
import gameSettings.gameSize
import Grid.beetleGrid
import Mouse.MouseClick
import pieces.*
import PowerUps.*


/**
 * The Drawing class handles the GUI and interaction with the game grid.
 * It is responsible for setting up the grid, drawing pieces, and handling input.
 */
class Drawing (){

  // Create an instance of the GUI with the specified window dimensions
  val gui = new GUI(gameSize.windowWidth, gameSize.windowHeight, gameSize.rows + 1 , gameSize.columns , 0)
  val panel = gui.getGridPanel()




  /**
   * Sets up the mouse press listener on the grid panel.
   * This listens for mouse clicks on the grid and triggers actions.
   *
   * @param beetlegrid The beetleGrid to interact with when a click occurs
   */

  def presslistener(beetlegrid: beetleGrid)=
    panel.setPressListener(MouseClick.onClick(_,_,beetlegrid,this))

  /**
   * Draws the entire grid of pieces by iterating through each cell in the beetleGrid.
   *
   * @param beetleGrid The grid containing the game pieces to be drawn
   */
  def drawGrid(beetleGrid:beetleGrid) =

    var draw: List[Drawable] = List()
    // Loop through each row and column of the grid to collect the drawable pieces
    for (r <- 0 until gameSize.rows) {
      for (c <- 0 until gameSize.columns) {
        draw = beetleGrid.grid(r)(c):: draw // add to the drawing list
      }
    }
    panel.addDrawables(draw.asJava)

  /**
   * Draws a specific list of game pieces onto the grid.
   *
   * @param piece The list of game pieces to be drawn on the grid
   */
  def drawPiece(piece:List[gamePiece])=
    panel.addDrawables(piece.asJava)

  /**
   * Draws power ups onto the grid.
   *
   * @param playerPowerUps The list of power ups to be drawn on the grid
   */
  def drawPowerUps(playerPowerUps: List[PowerUp]) = {
    var draw: List[Drawable] = List()
    for (powerUp <- playerPowerUps) {
      draw = powerUp :: draw
    }
    panel.addDrawables(draw.asJava)
  }

}
