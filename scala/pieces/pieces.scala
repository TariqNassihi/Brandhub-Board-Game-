package pieces


class Soldier(row:Int,column:Int) extends gamePiece("soldier.png",row,column) {
  override val string: String = "S-"
}


class Defender(row:Int,column:Int,isKing:Boolean)extends gamePiece(if (isKing) "king.png" else "defender.png",row, column){
  override  val string: String = "D-"
  king = isKing

}

class throne(row:Int,column:Int)extends gamePiece("throne.png",row, column){
  override val string: String = "T-"
}

class empty(row:Int,column:Int)extends gamePiece("empty.png",row, column){
  override val string: String = "E-"
  
}
