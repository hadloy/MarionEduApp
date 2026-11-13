package com.example.marioneduapp.data.repository

import android.content.Context
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.model.PuzzleType

// Repository responsible for loading image-based puzzles
// stored locally in the application's assets folder.
class PuzzleAssetRepository(
    private val context: Context
) {

    // Defines the expected filename format.
    // Example: level01_pict01_2.png
    //
    // Group 1: Level number (01)
    // Group 2: Picture number (01)
    // Group 3: Correct answer (2)
    private val filenamePattern =
        Regex("""level(\d{2})_pict(\d{2})_(\d+)\.png""")

    // Retrieves all image puzzles for the selected level.
    fun getPuzzlesForLevel(level: Int): List<Puzzle> {

        // Select the folder corresponding to the level.
        // Example: level 1 -> assets/1/
        val folder = level.toString()

        // Retrieve the image filenames in that folder.
        val filenames = context.assets.list(folder)?.toList()
            ?: emptyList()

        // Convert valid filenames into Puzzle objects.
        return filenames.mapNotNull { filename ->

            // Check whether the filename follows our convention.
            // Skip any file that does not match.
            val match = filenamePattern.matchEntire(filename)
                ?: return@mapNotNull null

            // Extract the puzzle information from the filename.
            val imageLevel = match.groupValues[1].toInt()
            val pictureNumber = match.groupValues[2].toInt()
            val correctAnswer = match.groupValues[3].toInt()

            // Ignore images that do not match the selected level.
            if (imageLevel != level) {
                return@mapNotNull null
            }

            // Create a Puzzle object using the extracted information.
            Puzzle(
                id = "image_${imageLevel}_$pictureNumber",
                level = imageLevel,
                type = PuzzleType.IMAGE,
                instruction = "Find the missing number",
                correctAnswer = correctAnswer,

                // Store the full relative path inside assets.
                // Example: 1/level01_pict01_2.png
                imageName = "$folder/$filename"
            )
        }
    }
}
