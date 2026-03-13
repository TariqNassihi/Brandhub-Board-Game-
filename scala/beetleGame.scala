import Drawing.Drawing
import Grid.beetleGrid
import Game.game


object beetleGame {

  val beetleGrid = new beetleGrid()
  val drawing = new Drawing()
  drawing.presslistener(beetleGrid)

  def main(args: Array[String]): Unit = {
    
    beetleGrid.initializeGrid()
    drawing.drawGrid(beetleGrid)
    drawing.drawPowerUps(game.defenderPowerUps)

  }
}





