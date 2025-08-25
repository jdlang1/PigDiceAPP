package com.example.pigdice

import android.content.Intent
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import java.util.ArrayList

const val WIN_SCORE = 50
const val NO_ONES = true

const val PLAYER_TURN_SCORE = "PLAYER_TURN_SCORE"
const val PLAYER_TOTAL_SCORE = "PLAYER_TOTAL_SCORE"
const val PLAYER_WINS = "PLAYER_WINS"

const val COMPUTER_TURN_SCORE = "COMPUTER_TURN_SCORE"
const val COMPUTER_TOTAL_SCORE = "COMPUTER_TOTAL_SCORE"
const val COMPUTER_WINS = "COMPUTER_WINS"

const val DICE_ROLL_ONE = "DICE_ROLL_ONE"
const val DICE_ROLL_TWO = "DICE_ROLL_TWO"

const val PLAYER_TURN = "PLAYER_TURN"
const val PLAYER_HAS_ROLLED = "PLAYER_HAS_ROLLED"

const val COMPUTER_ROLLS_LEFT = "COMPUTER_ROLLS_LEFT"

const val PLAYER_TURN_TEXT = "PLAYER_TURN_TEXT"

class MainActivity : AppCompatActivity() {
    private lateinit var imgDice1: ImageView
    private lateinit var imgDice2: ImageView

    private lateinit var imgLoser: ImageView
    private lateinit var imgWinner: ImageView

    lateinit var btnRoll: Button
    lateinit var btnHold: Button
    private lateinit var btnSwitchToLeaderBoard: Button

    private lateinit var txtDiceTotal: TextView
    private lateinit var txtPlayerTurnScore: TextView
    lateinit var txtComputerTurnScore: TextView
    private lateinit var txtPlayerTotalScore: TextView
    private lateinit var txtComputerTotalScore: TextView
    private lateinit var txtPlayerWins: TextView
    private lateinit var txtComputerWins: TextView
    lateinit var txtPlayer: TextView
    lateinit var txtComputer: TextView

    private lateinit var txtRollInfo: TextView

    private var playerTurnScore = 0
    var computerTurnScore = 0
    private var playerTotalScore = 0
    var computerTotalScore = 0
    private var playerWins = 0
    private var compWins = 0
    var playerTurn = true
    private var diceRollOne = 0
    private var diceRollTwo = 0
    private var playerHasRolled = false
    var computerRollsLeft = -1
    private var diceRollText = ""
    private var playerTurnText = true

    private var leaderBoardData = mutableListOf<String>()
    private var leaderBoardWinner: String? = null
    private var leaderBoardScore: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initApplication()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        //Save player state
        outState.putInt(PLAYER_TURN_SCORE, playerTurnScore)
        outState.putInt(PLAYER_TOTAL_SCORE, playerTotalScore)
        outState.putInt(PLAYER_WINS, playerWins)
        //Save computer state
        outState.putInt(COMPUTER_TURN_SCORE, computerTurnScore)
        outState.putInt(COMPUTER_TOTAL_SCORE, computerTotalScore)
        outState.putInt(COMPUTER_WINS, compWins)
        //Save Dice state
        outState.putInt(DICE_ROLL_ONE, diceRollOne)
        outState.putInt(DICE_ROLL_TWO, diceRollTwo)
        //Save turn state
        outState.putBoolean(PLAYER_TURN, playerTurn)
        outState.putBoolean(PLAYER_HAS_ROLLED, playerHasRolled)
        //Save computerRollsLeft
        outState.putInt(COMPUTER_ROLLS_LEFT, computerRollsLeft)
        //Save text roll info
        outState.putBoolean(PLAYER_TURN_TEXT, playerTurnText)

    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
//        Log.i("DICE_EVENTS", " Inside onRestoreInstanceState")
//        Log.i("DICE_EVENTS", savedInstanceState.getInt("PLAYER_TURN_SCORE").toString())
//        Log.i("DICE_EVENTS", "computer turns left = " + savedInstanceState.getInt(COMPUTER_ROLLS_LEFT).toString())
        //Restore player state
        playerTurnScore = savedInstanceState.getInt(PLAYER_TURN_SCORE)
        txtPlayerTurnScore.text = playerTurnScore.toString()
        playerTotalScore = savedInstanceState.getInt(PLAYER_TOTAL_SCORE)
        txtPlayerTotalScore.text = playerTotalScore.toString()
        playerWins = savedInstanceState.getInt(PLAYER_WINS)
        txtPlayerWins.text = playerWins.toString()
        //Restore computer state
        computerTurnScore = savedInstanceState.getInt(COMPUTER_TURN_SCORE)
        txtComputerTurnScore.text = computerTurnScore.toString()
        computerTotalScore = savedInstanceState.getInt(COMPUTER_TOTAL_SCORE)
        txtComputerTotalScore.text = computerTotalScore.toString()
        compWins = savedInstanceState.getInt(COMPUTER_WINS)
        txtComputerWins.text = compWins.toString()
        //Restore Dice state
        diceRollOne = savedInstanceState.getInt(DICE_ROLL_ONE)
        diceRollTwo = savedInstanceState.getInt(DICE_ROLL_TWO)
        val diceTotal = (diceRollOne + diceRollTwo)
        txtDiceTotal.text = diceTotal.toString()
        imgDiceRoll(diceRollOne, imgDice1)
        imgDiceRoll(diceRollTwo, imgDice2)
        //Restore turn state
        playerTurn = savedInstanceState.getBoolean(PLAYER_TURN)
        playerHasRolled = savedInstanceState.getBoolean(PLAYER_HAS_ROLLED)
        //Restore computerRollsLeft
        computerRollsLeft = savedInstanceState.getInt(COMPUTER_ROLLS_LEFT)
        //Restore txtRollInfo
        playerTurnText = savedInstanceState.getBoolean(PLAYER_TURN_TEXT)
        diceRollText(diceRollOne, diceRollTwo, playerTurnText)

        //disable hold button for first roll
        if (playerHasRolled){
            btnHold.isEnabled = true
        }
        //Set background color to turn
        if (playerTurn) {
            txtPlayer.setBackgroundColor(Color.CYAN)
            txtComputer.setBackgroundColor(Color.TRANSPARENT)
        } else {
            txtPlayer.setBackgroundColor(Color.TRANSPARENT)
            txtComputer.setBackgroundColor(Color.CYAN)
        }
        //Set game over image
        if (playerTotalScore >= 50 || computerTotalScore >= 50){
            gameOver()
        }
        if (computerRollsLeft >= 0 && computerTotalScore < 50) {
            btnRoll.isEnabled = false
            btnHold.isEnabled = false
            onRestoreTimer()
            computerTurn()
        }

    }

    private fun initApplication() {
        imgDice1 = findViewById(R.id.imgDice1)
        imgDice2 = findViewById(R.id.imgDice2)

        imgLoser = findViewById(R.id.imgLoser)
        imgLoser.setImageResource(R.drawable.loser_image)
        imgLoser.isVisible = false

        imgWinner = findViewById(R.id.imgWinner)
        imgWinner.setImageResource(R.drawable.winner_image)
        imgWinner.isVisible = false

        btnRoll = findViewById(R.id.btnRoll)
        btnHold = findViewById(R.id.btnHold)
        btnSwitchToLeaderBoard = findViewById(R.id.btnSwitchToLeaderBoard)

        txtDiceTotal = findViewById(R.id.txtDiceTotal)
        txtPlayerTurnScore = findViewById(R.id.txtPlayerTurnScore)
        txtComputerTurnScore = findViewById(R.id.txtComputerTurnScore)
        txtPlayerTotalScore = findViewById(R.id.txtPlayerTotalScore)
        txtComputerTotalScore = findViewById(R.id.txtComputerTotalScore)
        txtPlayerWins = findViewById(R.id.txtPlayerWIns)
        txtComputerWins = findViewById(R.id.txtComputerWins)
        txtPlayer = findViewById(R.id.txtYou)
        txtComputer = findViewById(R.id.txtComputer)

        txtRollInfo = findViewById(R.id.txtRollInfo)

        rollDice()
        txtPlayer.setBackgroundColor(Color.CYAN)
        if (!playerHasRolled){
            btnHold.isEnabled = false
        }
    }

    fun btnSwitchToLeaderBoard(v: View){
        val intent = Intent(this, PigDiceLeaderBoard::class.java)
        intent.putStringArrayListExtra("Leader_Board_Data", leaderBoardData?.let { ArrayList(it) })
        startActivity( intent )
    }

    private fun rollDice(): Pair<Int, Int> {
        val dice1 = Dice(6)
        val dice2 = Dice(6)
        diceRollOne = dice1.roll()
        diceRollTwo = dice2.roll()
        val diceTotal = diceRollOne + diceRollTwo
        txtDiceTotal.text = diceTotal.toString()
        //diceRollText = ""
        imgDiceRoll(diceRollOne, imgDice1)
        imgDiceRoll(diceRollTwo, imgDice2)

        diceRollText(diceRollOne, diceRollTwo, playerTurn)

        return Pair(diceRollOne, diceRollTwo)
    }

    private fun diceRollText(diceRollOne: Int, diceRollTwo: Int, playerTurn: Boolean) {
        val diceTotal = diceRollOne + diceRollTwo
        playerTurnText = playerTurn
        if(!playerHasRolled) {
            diceRollText = ""
        }
        else if(playerTurn) {
            diceRollText = if (diceRollOne == 1 && diceRollTwo == 1) {
                getString(R.string.player_rolls_snake_eyes)
            } else if (diceRollOne == 1 || diceRollTwo == 1) {
                getString(R.string.player_rolls_a_1)
            } else {
                getString(R.string.player_rolls, diceTotal.toString())
            }
            txtRollInfo.text = diceRollText
        } else {
            diceRollText = if (diceRollOne == 1 && diceRollTwo == 1){
                getString(R.string.computer_rolls_snake_eyes)
            } else if(diceRollOne == 1 || diceRollTwo == 1){
                getString(R.string.computer_rolls_a_1)
            } else {
                getString(R.string.computer_rolls, diceTotal.toString())
            }
            txtRollInfo.text = diceRollText
        }
    }

    private fun imgDiceRoll(roll: Int, diceImage: ImageView) {
        val drawableResource = when (roll) {
            1 -> R.drawable.dice_1
            2 -> R.drawable.dice_2
            3 -> R.drawable.dice_3
            4 -> R.drawable.dice_4
            5 -> R.drawable.dice_5
            else -> R.drawable.dice_6
        }
        diceImage.setImageResource(drawableResource)
    }

    fun playerTurn(v: View) {
        //Roll for player
        playerHasRolled = true
        playerRoll()
        if ((playerTotalScore + playerTurnScore) >= WIN_SCORE) {
            //Player Wins
            calcTotalScore()
            gameOver()
        }
        if (!playerTurn) {
            //Switch to computer turn
            computerRollsLeft = 3
            turnSwitchTimer()
        }
        //update turn score
        txtPlayerTurnScore.text = playerTurnScore.toString()
    }

    private fun playerRoll() {
        val diceRoll = rollDice()
        val diceRoll1 = diceRoll.first
        val diceRoll2 = diceRoll.second
        val diceTotal = diceRoll1 + diceRoll2
        if ((playerTotalScore + playerTurnScore) < WIN_SCORE) {
            if (diceRoll1 != 1 && diceRoll2 != 1) {
                //Add score to turnScore
                playerTurnScore = (diceTotal + playerTurnScore)
            } else if (diceRoll1 == 1 && diceRoll2 == 1) {
                //lose Total Score & lose turn
                playerTurnScore = 0
                playerTotalScore = 0
                calcTotalScore()
                playerTurn = false
            } else {
                //lose turn
                playerTurnScore = 0
                playerTurn = false
            }
        }
        btnHold.isEnabled = true
    }

    fun hold(v: View) {
        computerRollsLeft = 3
        calcTotalScore()
        playerTurn = false
        turnSwitchTimer()
    }

    fun computerTurn() {
        object : CountDownTimer(((computerRollsLeft * 1250).toLong()), 1250) {
            override fun onTick(millisUntilFinished: Long) {
                //Roll dice
                computerRoll()
                //Computer Wins
                if ((computerTotalScore + computerTurnScore) >= WIN_SCORE) {
                    calcTotalScore()
                    gameOver()
                    //set comp turns to negative so onRestore stops rolling
                    computerRollsLeft = -1
                    cancel()
                }
                //Switch to player turn
                if (playerTurn) {
                    turnSwitchTimer()
                    //set comp turns to negative so onRestore stops rolling
                    computerRollsLeft = -1
                    cancel()
                }
                //update computer turn score
                txtComputerTurnScore.text = computerTurnScore.toString()
                computerRollsLeft -= 1
            }
            override fun onFinish() {
                computerHold()
            }
        }.start()
    }

    fun computerRoll() {
        if (!playerTurn && (computerTotalScore + computerTurnScore) < WIN_SCORE) {
            val diceRoll = rollDice()
            val diceRoll1 = diceRoll.first
            val diceRoll2 = diceRoll.second
            val diceTotal = diceRoll1 + diceRoll2
            if (diceRoll1 != 1 && diceRoll2 != 1) {
                computerTurnScore = (diceTotal + computerTurnScore)
            } else if (diceRoll1 == 1 && diceRoll2 == 1) {
                //lose Total Score & lose turn
                computerTurnScore = 0
                computerTotalScore = 0
                calcTotalScore()
                playerTurn = true
            } else {
                //lose turn
                computerTurnScore = 0
                playerTurn = true
            }
        }
    }

    fun computerHold() {
        calcTotalScore()
        playerTurn = true
        turnSwitchTimer()
        //set comp turns to negative so onRestore stops rolling
        computerRollsLeft = -1
    }

    fun turnSwitchTimer() {
        object : CountDownTimer(1250, 625) {
            override fun onTick(millisUntilFinished: Long) {
                //Highlight Computer, disable btns first so user cant click
                if (!playerTurn) {
                    btnRoll.isEnabled = false
                    btnHold.isEnabled = false
                    txtPlayer.setBackgroundColor(Color.TRANSPARENT)
                    txtComputer.setBackgroundColor(Color.CYAN)
                }
            }

            override fun onFinish() {
                if (!playerTurn) {
                    //Switch to computer turn
                    computerTurn()
                } else {
                    //Enable buttons and Highlight player
                    btnRoll.isEnabled = true
                    btnHold.isEnabled = true
                    txtPlayer.setBackgroundColor(Color.CYAN)
                    txtComputer.setBackgroundColor(Color.TRANSPARENT)
                }
            }
        }.start()
    }

    fun calcTotalScore() {
        if (playerTurn) {
            //add turnScore to totalScore
            playerTotalScore += playerTurnScore
            playerTurnScore = 0
            //set turnScore to 0
            txtPlayerTotalScore.text = playerTotalScore.toString()
            txtPlayerTurnScore.text = "0"
        } else {
            //add turnScore to totalScore
            computerTotalScore += computerTurnScore
            computerTurnScore = 0
            //set turnScore to 0
            txtComputerTotalScore.text = computerTotalScore.toString()
            txtComputerTurnScore.text = "0"
        }
    }

    private fun leaderBoardData() {
        leaderBoardData.add("$leaderBoardWinner,$leaderBoardScore")
    }

    fun gameOver() {
        if (playerTurn) {
            //Player wins
            imgWinner.isVisible = true
            leaderBoardWinner = getString(R.string.you)
            leaderBoardScore = playerTotalScore
            leaderBoardData()
        } else {
            //Computer Wins
            imgLoser.isVisible = true
            leaderBoardWinner = getString(R.string.computer)
            leaderBoardScore = computerTotalScore
            leaderBoardData()
        }
        //show gameOver image disable buttons
        btnRoll.isEnabled = false
        btnHold.isEnabled = false
    }

    fun onGameOverClick(v: View) {
        //Enable buttons, hide gameOver image, highlight player
        playerHasRolled = false
        if (playerTurn) {
            playerWins++
            txtPlayerWins.text = playerWins.toString()
        } else {
            compWins++
            txtComputerWins.text = compWins.toString()
        }
        btnRoll.isEnabled = true
        imgLoser.isVisible = false
        imgWinner.isVisible = false
        playerTurn = true
        txtPlayer.setBackgroundColor(Color.CYAN)
        txtComputer.setBackgroundColor(Color.TRANSPARENT)
        //set turnScore and totalScore to 0s
        txtPlayerTurnScore.text = "0"
        txtPlayerTotalScore.text = "0"
        txtComputerTurnScore.text = "0"
        txtComputerTotalScore.text = "0"
        playerTurnScore = 0
        playerTotalScore = 0
        computerTurnScore = 0
        computerTotalScore = 0
    }

    private fun onRestoreTimer(){
        //Timer so delay computer rolls onRestore
        object : CountDownTimer(2000,2000){
            override fun onTick(p0: Long) {
            }

            override fun onFinish() {
            }
        }
    }
}

class Dice(private val numSides: Int) {
    fun roll(): Int {
        val lowDiceNumber: Int = if (NO_ONES) 2
        else 1
        return (lowDiceNumber..numSides).random()
    }
}