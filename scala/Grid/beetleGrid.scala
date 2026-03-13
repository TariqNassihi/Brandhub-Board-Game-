package Grid
import gamelib.GridPanel
import gameSettings.gameSize
import pieces.*


/**
 * A specialized grid implementation for the Beetle game.
 */
class beetleGrid ()
  extends Grid[gamePiece](gameSize.rows,gameSize.columns) {


  override def initializeGrid(): Unit =
    val rowMid = rows / 2
    val columnMid = columns / 2

    // Fill the entire grid with empty pieces
    for (r <- 0 until rows) {
      for (c <- 0 until columns) {
          addPiece(new empty(r,c), r, c)
      }
    }

    // Place the game-specific pieces
    putTrones()
    putSoldiers()
    putDefenders()
    gamePiece.king = this.grid(rowMid)(columnMid)


    /**
     * Places throne pieces at the four corners of the grid.
     */
    def putTrones(): Unit =
      val thrones: Array[throne] = Array(
        new throne(0, 0),
        new throne(0, columns - 1),
        new throne(rows - 1, 0),
        new throne(rows - 1, columns - 1))

      for (t <- thrones) {
        addPiece(t, t.row, t.column)
      }

    /**
     * Places soldier pieces at specific positions
     */
    def putSoldiers(): Unit =
      val soldiers: Array[Soldier] = Array(
        new Soldier(rowMid, columnMid-2),
        new Soldier(rowMid, columnMid-3),
        new Soldier(rowMid - 2, columnMid),
        new Soldier(rowMid - 3, columnMid),
        new Soldier(rowMid + 2, columnMid),
        new Soldier(rowMid + 3, columnMid),
        new Soldier(rowMid, columnMid + 2),
        new Soldier(rowMid, columnMid + 3))

      for (t <- soldiers) {
        addPiece(t, t.row, t.column)
      }

    /**
     * Places defender pieces around the central king piece.
     */
    def putDefenders(): Unit =
      val defenders: Array[Defender] = Array(
        new Defender(rowMid, columnMid + 1,false),
        new Defender(rowMid, columnMid - 1,false),
        new Defender(rowMid + 1, columnMid,false),
        new Defender(rowMid - 1, columnMid,false),
        new Defender(rowMid , columnMid,true))

      for (t <- defenders) {
        addPiece(t, t.row, t.column)
      }



  override def movePiece(piece: gamePiece, row: Int, column: Int): Boolean = {
    val isDiagonalMove = math.abs(piece.row - row) == math.abs(piece.column - column)
    val isHorizontalOrVertical = column == piece.column || row == piece.row

    // Determine whether the move is vertical or horizontal
    if (isHorizontalOrVertical || (piece.moveDiagonally && isDiagonalMove)) 

      val pathClear =
      if (column == piece.column || row == piece.row)
        // Vertical or horizontal movement
        val (start, end, isVertical) =
          if (column == piece.column) (math.min(piece.row, row), math.max(piece.row, row), true)
          else (math.min(piece.column, column), math.max(piece.column, column), false)

        (start + 1 until end).forall { i =>
          if (isVertical) this.grid(i)(column).isInstanceOf[empty]
          else this.grid(row)(i).isInstanceOf[empty]
        }
      else 
        // Diagonal movement
        val rowStep = if (row > piece.row) 1 else -1 // Up or Down
        val colStep = if (column > piece.column) 1 else -1 // Left or right
        val steps = math.abs(row - piece.row)

        (1 until steps).forall { step =>
          val checkRow = piece.row + step * rowStep
          val checkCol = piece.column + step * colStep
          this.grid(checkRow)(checkCol).isInstanceOf[empty]
        }
        
      // Perform the move if the path is clear
      if (pathClear || piece.jump) {
        val removed = new empty(piece.row, piece.column)
        addPiece(removed, piece.row, piece.column)
        piece.row = row
        piece.column = column
        addPiece(piece, row, column)

        // Check if the move results in a win
        if (checkWinn(piece)) gamePiece.king = new throne(0, 0)
        true
      } else {
        // there is a piece between
        false
      }

    else {
      // Invalid move direction
      false
    }
  }

  /**
   * Checks whether the game has been won by moving the king to a throne.
   *
   * @param piece the piece being checked
   * @return true if the king has reached a throne, false otherwise
   */

  def checkWinn(piece: gamePiece): Boolean =
    val towerPositions = List(
      (0, 0),
      (0, gameSize.columns - 1),
      (gameSize.rows - 1, 0),
      (gameSize.rows - 1, gameSize.columns - 1))

    val position = (piece.row, piece.column)
    
    (piece.king && towerPositions.contains(position))


  /**
   * Checks whether any pieces can be killed based on the current move.
   *
   * @param piece  the piece initiating the check
   * @param row    the row of the piece
   * @param column the column of the piece
   * @return a list of pieces that were killed
   */

  def checkKill(piece: gamePiece, row: Int, column: Int): List[gamePiece] = {
    val pieceType = piece.getClass
    // Define possible positions to check for kills.
    // Each tuple contains:
    // (Row, Column, function to calculate the next position)
    val positions = List(
      (row - 1, column, (a: Int, b: Int) => (a - 1, b),false),
      (row + 1, column, (a: Int, b: Int) => (a + 1, b),false),
      (row, column + 1, (a: Int, b: Int) => (a, b + 1),false),
      (row, column - 1, (a: Int, b: Int) => (a, b - 1),false),
      (row - 1, column, (a: Int, b: Int) => (a + 2, b),true),
      (row, column - 1, (a: Int, b: Int) => (a, b + 2),true)
    )

    // List of killed pieces, initialized with a dummy piece
    var killed = List[gamePiece]()
    var removedPiece = gamePiece.dummy

    /**
     * Tries to remove a piece from the grid
     *
     * @param a       the current row
     * @param b       the current column
     * @param next    a function to calculate the next position in the direction
     * @param midKill indicates whether this is a mid-kill scenario
     * @return true if a piece was removed, false otherwise
     */

    def tryRemove(a: Int, b: Int, next: (Int, Int) => (Int, Int), midKill:Boolean): Boolean = {
      // Check if the position is valid and contains a piece of a different type
      if (isValidPosition(a, b) && pieceType != grid(a)(b).getClass && !grid(a)(b).isInstanceOf[empty]) {
        // Calculate the next position
        val (nextA, nextB) = next(a, b)

        // Check if the next position is valid and satisfies the kill conditions
        if (isValidPosition(nextA, nextB) && ((grid(nextA)(nextB).getClass == pieceType && !midKill) ||
          (grid(nextA)(nextB).getClass != pieceType && midKill  && grid(a)(b).getClass == grid(nextA)(nextB).getClass))) {

          // Determine which position to clear based on the kill type
          val (rowx,columny) = if (midKill) (row,column) else (a,b)
          val removed = new empty(rowx, columny)
          removedPiece = grid(rowx)(columny)
          addPiece(removed, rowx, columny)
          killed = removed :: killed
          return true
        }
      }
      false // No piece was removed
    }

    // Iterate through the defined positions and attempt to remove pieces
    positions.foreach {case (a, b, next, midKill) =>
      if (tryRemove(a, b, next,midKill)) {
        // extra check: If the removed piece is the king, game is over
        if (removedPiece == gamePiece.king) gamePiece.king = gamePiece.dummy
      }
    }

    killed
  }

}





