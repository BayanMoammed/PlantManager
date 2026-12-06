package com.example.plantmanager

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AddPlantActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_plant)

        val plantName = findViewById<EditText>(R.id.plantNameInput)
        val plantType = findViewById<EditText>(R.id.plantTypeInput)
        val wateringFrequency = findViewById<EditText>(R.id.wateringFrequencyInput)
        val saveButton = findViewById<Button>(R.id.savePlantButton)
        val viewPlantsButton = findViewById<Button>(R.id.viewPlantsButton)

        viewPlantsButton.setOnClickListener {
            startActivity(Intent(this, PlantListActivity::class.java))
        }

        saveButton.setOnClickListener {

            val name = plantName.text.toString().trim()
            val type = plantType.text.toString().trim()
            val watering = wateringFrequency.text.toString().trim()

            if (name.isEmpty() || type.isEmpty() || watering.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val wateringDays = watering.toIntOrNull()

            if (wateringDays == null || wateringDays <= 0) {
                Toast.makeText(this, "Please enter a valid watering frequency greater than 0", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val userId = FirebaseAuth.getInstance().currentUser?.uid

            if (userId == null) {
                Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val database = FirebaseDatabase.getInstance(
                "https://plantmanager-463d0-default-rtdb.asia-southeast1.firebasedatabase.app"
            )
                .getReference("plants")
                .child(userId)

            val plantId = database.push().key ?: return@setOnClickListener

            val plant = mapOf(
                "name" to name,
                "type" to type,
                "wateringFrequency" to watering
            )

            database.child(plantId).setValue(plant)
                .addOnSuccessListener {
                    Toast.makeText(this, "Plant saved!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}