package pieces

import gamelib.*
import java.awt.Graphics2D
import scala.jdk.CollectionConverters.*
import gameSettings.gameSize


abstract class gamePiece(val imagePath: String, var row: Int, var column: Int) extends Drawable {
  val string = "empty"
  var king = false

  private val selectedPath = "choose" +"-"+ imagePath

  override def draw(g: Graphics2D): Unit =
    g.drawImage(
      AssetsLoader.loadImage(if (this == gamePiece.piece) selectedPath else imagePath),  // Load specific image
      gameSize.cellWidth * row,             // Column position based on `w`
      gameSize.cellHeight * column,        // Row position based on `h`
      gameSize.cellWidth,                 // Cell width
      gameSize.cellHeight,                // Cell height
      null                               // Ignored 
    )

  var moveDiagonally  = false
  var jump = false
  var remove = false


  def addTemporaryPiece(turn: String, row: Int, column: Int): gamePiece = {
    if turn == "atackers" then new Soldier(row, column) else Defender(row, column,false)
  }

}

object gamePiece {

  val dummy:gamePiece = new empty(-1,-1)

  var piece: gamePiece = dummy

  var row: Int = piece.row

  var column: Int = piece.column

  def reset(): Unit =
    piece = dummy
    row = piece.row
    var column = piece.column

  def select(newPiece :gamePiece): Unit =
    piece = newPiece
    row = newPiece.row
    column = newPiece.column

  var king: gamePiece = dummy
}



