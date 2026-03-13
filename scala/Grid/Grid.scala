package Grid
import scala.reflect.ClassTag

/**
 * Represents a generic grid for a game.
 *
 * @param rows the number of rows in the grid
 * @param columns the number of columns in the grid
 */
abstract class Grid[T: ClassTag](val rows: Int, val columns: Int) {

  /**
   * The 2D array representing the grid.
   * Each cell may contain an element of type `T`.
   */
  var grid: Array[Array[T]]= Array.ofDim[T](rows, columns)

  /**
   * Initializes the grid. Subclasse define how the grid is set up.
   */
  def initializeGrid(): Unit

  /**
   * Adds a piece to the grid.
   *
   * @param piece the piece to add
   * @param row the row index where the piece should be placed
   * @param column the column index where the piece should be placed
   */
  def addPiece(piece: T, row: Int, column: Int): Unit=
    grid(row)(column) = piece


  /**
   * checks if a move is valid a perform the move
   *
   * @param piece the piece to move
   * @param newRow the target row index
   * @param newColumn the target column index
   * @return Boolean that indicates whether a move is done.
   */
  def movePiece(piece: T, newRow: Int, newColumn: Int): Boolean


  /**
   * Checks whether a specified position is valid within the grid's dimensions.
   *
   * @param row the row index to check
   * @param column the column index to check
   * @return true if the position is valid, false otherwise
   */
  def isValidPosition(row: Int, column: Int): Boolean =
    row >= 0 && row < rows && column >= 0 && column < columns

  /**
   * Prints the current state of the grid to the console
   */
  def printBoard(): Unit = {
    for (r <- grid.indices) {
      for (c <- grid(r).indices) {
        print(grid(r)(c))
      }
      println()
    }
  }
}
