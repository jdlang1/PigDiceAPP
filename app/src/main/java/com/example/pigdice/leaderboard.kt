package com.example.pigdice

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

const val DICE_LEADERBOARD_FILE = "leaderboard.txt"

class PigDiceLeaderBoard : AppCompatActivity() {

    private var leaderBoardList = ArrayList<LeaderBoardItem>()
    private lateinit var leaderBoardListAdapter: LeaderBoardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pig_dice_leader_board)

        val recyclerView: RecyclerView = findViewById(R.id.leaderBoardRecycler)
        leaderBoardListAdapter = LeaderBoardAdapter(leaderBoardList)

        recyclerView.layoutManager = LinearLayoutManager(applicationContext)
        recyclerView.itemAnimator = DefaultItemAnimator()
        recyclerView.adapter = leaderBoardListAdapter

        val extras = intent.extras

        if (extras != null){
            val leaderBoardData: ArrayList<String>? = extras.getStringArrayList("Leader_Board_Data")
            //Create date
            val formatter = DateTimeFormatter.ofPattern("dd-MMMM-yyyy")
            val formattedDate = LocalDateTime.now().format( formatter )
            //Open file to write data to it
            val fileOutputStream: FileOutputStream = openFileOutput( DICE_LEADERBOARD_FILE, MODE_APPEND )
            val leaderBoardFile = OutputStreamWriter( fileOutputStream )
            //For each string in array
            if (leaderBoardData != null){
                for(i in leaderBoardData){
                    val record = "$i,$formattedDate\n"
                    //Write data to file
                    leaderBoardFile.write( record )
                }
            }
            leaderBoardFile.close()
        }
        //Read the data in reverse order to show the last leader first
        readLeaderBoardDataReverse()
        //remove intent.extras to prevent from duplicating data onRestore
        intent = Intent()
    }

    private fun readLeaderBoardDataReverse() {
        //Read data from file and display
        val leaderBoardStringList = ArrayList<String>()
        val file = File(filesDir, DICE_LEADERBOARD_FILE)
        if ( file.exists() ) {
            File( filesDir, DICE_LEADERBOARD_FILE ).forEachLine {
                leaderBoardStringList.add( it )
            }
                //add to database to display
            for( i in leaderBoardStringList.indices) {
                val stringToAdd = leaderBoardStringList[ leaderBoardStringList.size - (1 + i)]
                val parts = stringToAdd.split( ",")
                val leaderBoardItem = LeaderBoardItem(parts[0], parts[1].toInt(), parts[2])
                leaderBoardList.add(leaderBoardItem)
            }
            leaderBoardListAdapter.notifyDataSetChanged()
        }
    }

    fun btnPlayGameOnClick(v: View){
        val intent = Intent(this, MainActivity::class.java)
        startActivity( intent )
    }
}