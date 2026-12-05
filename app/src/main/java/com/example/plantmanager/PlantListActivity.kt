package com.example.plantmanager

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class PlantListActivity : AppCompatActivity() {

    private var reference: DatabaseReference? = null
    private var listener: ValueEventListener? = null

    private data class Plant(
        val id: String,
        val name: String,
        val type: String,
        val watering: String
    )

    private val plants = mutableListOf<Plant>()
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plant_list)

        status = findViewById(R.id.plantStatus)

        val list = findViewById<ListView>(R.id.plantList)

        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            mutableListOf<String>()
        )

        list.adapter = adapter

        findViewById<Button>(R.id.addPlant).setOnClickListener {
            startActivity(
                Intent(this, AddPlantActivity::class.java)
            )
        }

        findViewById<Button>(R.id.logout).setOnClickListener {
            FirebaseAuth.getInstance().signOut()

            startActivity(
                Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            )

            finish()
        }

        list.setOnItemClickListener { _, _, position, _ ->
            val plant = plants[position]

            AlertDialog.Builder(this)
                .setTitle(plant.name)
                .setMessage(
                    "Type: ${plant.type}\n" +
                            "Watering frequency: ${plant.watering}"
                )
                .setPositiveButton("Close", null)
                .show()
        }
    }

    override fun onStart() {
        super.onStart()

        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            finish()
            return
        }

        reference = FirebaseDatabase.getInstance(
            "https://plantmanager-463d0-default-rtdb.asia-southeast1.firebasedatabase.app"
        ).getReference("plants").child(uid)

        status.text = "Loading plants..."

        listener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                plants.clear()

                for (child in snapshot.children) {
                    plants.add(
                        Plant(
                            child.key.orEmpty(),
                            child.child("name")
                                .getValue(String::class.java).orEmpty(),
                            child.child("type")
                                .getValue(String::class.java).orEmpty(),
                            child.child("wateringFrequency")
                                .getValue(String::class.java).orEmpty()
                        )
                    )
                }

                adapter.clear()

                adapter.addAll(
                    plants.map { "${it.name} — ${it.type}" }
                )

                status.text = if (plants.isEmpty()) {
                    "No plants yet. Add your first plant!"
                } else {
                    "${plants.size} plant(s)"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                status.text = "Unable to load plants: ${error.message}"
            }
        }

        reference?.addValueEventListener(listener!!)
    }

    override fun onStop() {
        listener?.let {
            reference?.removeEventListener(it)
        }

        listener = null
        super.onStop()
    }
}
