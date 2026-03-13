package Game

import pieces.*
import Grid.beetleGrid
import PowerUps.*

object game {

  // A variable to track whose turn it is
  var turn = "atackers"

  var defenderPowerUps: List[PowerUp] = List(
    new PowerUp("Verdelgen", 0) with Verdelgen,
    new PowerUp("Verdelgen", 0) with Verdelgen,
    new PowerUp("DiagonalMov", 1) with DiagonalMove,
    new PowerUp("DiagonalMov",1) with DiagonalMove,
    new PowerUp("DiagonalMov",1) with DiagonalMove,
    new PowerUp("Jumping",2) with Jumping,
    new PowerUp("Jumping",2) with Jumping,
    new PowerUp("ExtraPiece",3) with ExtraPiece,
    new PowerUp("JumpAndDiagonalMove",4) with JumpAndDiagonalMove
  )

  var attackersPowerUps: List[PowerUp] = defenderPowerUps


  /**
   * Handles the turn logic when a piece is selected or moved
   *
   * @param piece      The piece currently being clicked
   * @param row        The row the piece is moving to
   * @param column     The column the piece is moving to
   * @param beetlegrid The current game grid (beetleGrid)
   * @param drawing    The Drawing object that will update the visual state
   */
  def handleTurn(piece: gamePiece, row: Int, column: Int, beetlegrid: beetleGrid): List[gamePiece] = {

    val pieceType = if (turn == "atackers") new Soldier(0,0) else new Defender(0,0,false)

    // If the selected piece is the same as the clicked piece, reset the selection
    if (piece == gamePiece.piece) {
      gamePiece.reset()
      List(piece)

    //Legal moves are: moving to an empty square, allowing the king to move to a throne,
      // ensuring the player moves their own piece, and verifying that the move direction is valid.
    } else if ((piece.isInstanceOf[empty] || (piece.isInstanceOf[throne] && gamePiece.piece.king))
      && gamePiece.piece.getClass == pieceType.getClass
      && beetlegrid.movePiece(gamePiece.piece, row, column)) {
      
      var lst = List(beetlegrid.grid(row)(column), beetlegrid.grid(gamePiece.row)(gamePiece.column))
      // Check for kills after the move
      val killed = beetlegrid.checkKill(gamePiece.piece, row, column)
      gamePiece.reset()
      // Switch turns
      if (turn == "atackers") turn = "defender" else turn = "atackers"
      //update duration of powerUps
      val newPiece = PowerUp.update()
      if newPiece != gamePiece.dummy then // if needed to remove an added piece
        beetlegrid.addPiece(newPiece, newPiece.row, newPiece.column)
        lst = newPiece :: lst
      print("Turn : ")
      println(turn)
      
      (killed  ++ lst)
    } else {// else select the piece
      gamePiece.select(piece)
      List(gamePiece.piece, piece)
    }
  }


  /**
   * Handles the action when a power-up is selected by clicking on it.
   *
   * @param beetlegrid The game board/grid where the action takes place.
   * @param column The column of the board being clicked.
   * @return An optional list of updated game pieces after applying the power-up.
   */

  def handlePowerUpClick(beetlegrid: beetleGrid,column: Int): Option[List[gamePiece]] = {

    if (gamePiece.piece != gamePiece.dummy) then{

      // Determine the piece type based on the current turn.
      val pieceType = if (turn == "atackers") new Soldier(0, 0) else new Defender(0, 0, false)

      // Match the column number to the corresponding power-up name + check if valid selection
      val powerUpName = column match {
      case 1 if gamePiece.piece.getClass == pieceType.getClass  && !gamePiece.piece.king => "DiagonalMov"
      case 2 if gamePiece.piece.getClass == pieceType.getClass => "Jumping"
      case 3 if gamePiece.piece.isInstanceOf[empty] => "ExtraPiece"
      case 0 if gamePiece.piece.getClass != pieceType.getClass && !gamePiece.piece.isInstanceOf[empty] && !gamePiece.piece.king
        => "Verdelgen"
      case 4 if gamePiece.piece.getClass == pieceType.getClass  && !gamePiece.piece.king => "JumpAndDiagonalMove"
      case _ => ""
    }

      // Try to retrieve the player's selected power-up.
    getPlayerPowerUp(powerUpName) match {
      case Some(power) =>
        // Create a unique instance of the power-up for the selected piece
        val newPowerUp = power match {
          case p if p.name == "DiagonalMov" => List(new PowerUp("DiagonalMov", 1) with DiagonalMove)
          case p if p.name == "Jumping" => List(new PowerUp("Jumping", 2) with Jumping)
          case p if p.name == "Verdelgen" => List(new PowerUp("Verdelgen", 0) with Verdelgen)
          case p if p.name == "ExtraPiece" => List(new PowerUp("ExtraPiece", 3) with ExtraPiece)
          case p if p.name == "JumpAndDiagonalMove" => List(new PowerUp("Jumping", 2) with Jumping, new PowerUp("DiagonalMov", 1) with DiagonalMove)
          case _ => List(power)
        }
        val newPieces = scala.collection.mutable.ListBuffer[gamePiece]()

        // Apply each power-up effect.
        newPowerUp.foreach( pw =>
          println(s"Power-up selected: ${powerUpName}")
          val newPiece = pw.usePowerUp(turn, gamePiece.piece)
          PowerUp.addPowerUp(gamePiece.piece, pw)
          if pw.name == "ExtraPiece" then {
              gamePiece.select(newPiece)
              beetlegrid.addPiece(newPiece,newPiece.row, newPiece.column)
              val killed = beetlegrid.checkKill(newPiece,newPiece.row, newPiece.column)
              killed.foreach(kill =>  newPieces +=kill)
          }
          newPieces += newPiece
        )
        Some(newPieces.toList)

      case None =>
        println(s"Power-up $powerUpName not available!")
        None
    }}
    else {
      println("Select a piece !!")
      None
    }
  }


  /**
   * Get a power-up for the current player based on the given name.
   *
   * @param powerUpName The name of the power-up to retrieve.
   * @return An optional power-up object if available for the player.
   */

  def getPlayerPowerUp(powerUpName: String): Option[PowerUp] = {
    // Fetch the available power-ups for the current player
    val powerUps = turn match {
      case "atackers" => attackersPowerUps
      case "defender" => defenderPowerUps
    }
    // Check if the desired power-up is available.
    powerUps.find(powerUp => powerUp.name == powerUpName) match {
      case Some(powerUp) =>
        if (turn == "atackers") then
          attackersPowerUps = attackersPowerUps.filterNot(_ == powerUp)
        else
          defenderPowerUps = defenderPowerUps.filterNot(_ == powerUp)
        Some(powerUp)
      case None =>
        None
    }
  }
} 

