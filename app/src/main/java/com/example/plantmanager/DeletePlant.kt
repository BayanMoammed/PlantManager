

package com.example.plantmanager

import android.content.Context
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.firebase.database.DatabaseReference

object DeletePlant {

    fun showConfirmation(
        context: Context,
        plantName: String,
        plantReference: DatabaseReference?
    ) {

        if (plantReference == null) {
            Toast.makeText(
                context,
                "Database unavailable",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        AlertDialog.Builder(context)
            .setTitle("Delete Plant")
            .setMessage("Are you sure you want to delete $plantName?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->

                plantReference.removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(
                            context,
                            "Plant deleted successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            context,
                            "Unable to delete plant. Please try again.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .show()
    }
}

