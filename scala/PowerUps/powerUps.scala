package PowerUps

import pieces._


/**
 * Trait for enabling diagonal movement as a power-up.
 */
trait DiagonalMove extends PowerUp {
  imagePath = "diagonal_move.png"
  
  override def usePowerUp(turn: String, piece: gamePiece): gamePiece =
    piece.moveDiagonally = true
    piece

  override def end(piece: gamePiece): gamePiece =
    piece.moveDiagonally = false
    piece
}

/**
 * Trait for the "Verdelgen" power-up that marks a piece for removal.
 */
trait Verdelgen extends PowerUp {
  imagePath = "verdelgen.png"
  duration = 3
  
  override def usePowerUp(turn: String, piece: gamePiece): gamePiece=
    piece.remove = true
    piece

  override def end(piece: gamePiece): gamePiece =
    piece.remove = false
    new empty(piece.row,piece.column)
}


/**
 * Trait for enabling jumping as a power-up.
 */
trait Jumping extends PowerUp {
  imagePath = "jumping.png"
  duration = 1
  
  override def usePowerUp(turn: String, piece: gamePiece): gamePiece =
    piece.jump = true
    piece

  override def end(piece: gamePiece): gamePiece =
    piece.jump = false
    piece
}


/**
 * Trait for adding an extra temporary piece as a power-up.
 */
trait ExtraPiece extends PowerUp {
  imagePath = "extra_piece.png"
  duration = 3

  override def usePowerUp(turn: String, piece: gamePiece): gamePiece =
    extra = piece.addTemporaryPiece(turn, piece.row, piece.column)
    extra

  override def end(piece: gamePiece): gamePiece =
    new empty(piece.row,piece.column)
}

/**
 * Trait for enabling both jumping and diagonal movement as a power-up.use this only for image, 
 */
trait JumpAndDiagonalMove extends PowerUp {
  imagePath = "JumpAndDiagonalMove.png"

  override def usePowerUp(turn: String, piece: gamePiece) =
    piece
   

  override def end(piece: gamePiece): gamePiece =
    piece
}



  
