package com.example.pigdice

//Single Log Item - String
class LeaderBoardItem(var player: String, var score: Int, var date: String ) {
    fun toCSV(): String {
       return "$player,$score,$date\n"
    }

    override fun toString(): String {
        return "${player.padEnd(11)}: ${score.toString().padEnd(4)}$date"
    }
}