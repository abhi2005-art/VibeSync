package com.example.vibesync

import android.app.Activity
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.vibesync.databinding.ActivityProfileBinding
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream

class ProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val profileDataList = mutableListOf<String>()
    private lateinit var listAdapter: ArrayAdapter<String>

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        bitmap?.let {
            val file = saveBitmapToInternalStorage(it)
            val uri = Uri.fromFile(file)
            binding.profileImageView.setImageBitmap(it)
            saveProfileImageUri(uri)
            Toast.makeText(this, "Image captured!", Toast.LENGTH_SHORT).show()
        }
    }

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
            contentResolver.takePersistableUriPermission(it, takeFlags)
            binding.profileImageView.setImageURI(it)
            saveProfileImageUri(it)
            Toast.makeText(this, "Image selected!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupListView()
        setupClickListeners()
        loadProfileImage()
        loadProfileDetails()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        // Handle the back arrow click
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.profile_options_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_home -> {
                // Finish this activity to go back to the Home screen
                finish()
                true
            }
            R.id.menu_about -> {
                startActivity(Intent(this, AboutActivity::class.java))
                true
            }
            R.id.menu_exit -> {
                finishAffinity() // Close all activities and exit
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupListView() {
        listAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, profileDataList)
        binding.profileDataListView.adapter = listAdapter
    }

    private fun setupClickListeners() {
        binding.profileImageView.setOnClickListener { showImagePickerOptions() }
        binding.editDetailsButton.setOnClickListener { showEditProfileDialog() }
    }

    private fun showEditProfileDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.editNameEditText)
        val genreSpinner = dialogView.findViewById<Spinner>(R.id.genreSpinner)
        val genderRadioGroup = dialogView.findViewById<RadioGroup>(R.id.genderRadioGroup)

        val genres = arrayOf("Select Genre", "Pop", "Rock", "Hip-Hop", "Electronic")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, genres)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genreSpinner.adapter = spinnerAdapter

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                if (nameEditText.text.isEmpty() || genreSpinner.selectedItemPosition == 0 || genderRadioGroup.checkedRadioButtonId == -1) {
                    Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val newName = nameEditText.text.toString()
                val selectedGenre = genreSpinner.selectedItem.toString()
                val selectedGenderId = genderRadioGroup.checkedRadioButtonId
                val gender = dialogView.findViewById<RadioButton>(selectedGenderId).text.toString()

                saveProfileDetails(newName, selectedGenre, gender)
                loadProfileDetails()

                val resultIntent = Intent()
                resultIntent.putExtra("details_updated", true)
                setResult(Activity.RESULT_OK, resultIntent)

                Toast.makeText(this, "Profile Updated!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()
    }

    private fun saveProfileDetails(name: String, genre: String, gender: String) {
        val prefs = getSharedPreferences("VibeSyncPrefs", MODE_PRIVATE).edit()
        prefs.putString("user_name", name)
        prefs.putString("user_genre", genre)
        prefs.putString("user_gender", gender)
        prefs.apply()
    }

    private fun loadProfileDetails() {
        val prefs = getSharedPreferences("VibeSyncPrefs", MODE_PRIVATE)
        val name = prefs.getString("user_name", "Bobby")
        val genre = prefs.getString("user_genre", null)
        val gender = prefs.getString("user_gender", null)

        binding.userNameTextView.text = name
        binding.userBioTextView.text = genre ?: "Premium Member"

        if (genre != null && gender != null) {
            binding.summaryLayout.visibility = View.VISIBLE
            updateGenreImage(genre)
            profileDataList.clear()
            profileDataList.add("Name: $name")
            profileDataList.add("Favourite Genre: $genre")
            profileDataList.add("Gender: $gender")
            listAdapter.notifyDataSetChanged()
        } else {
            binding.summaryLayout.visibility = View.GONE
        }
    }

    private fun updateGenreImage(genre: String) {
        val imageRes = when (genre) {
            "Pop" -> R.drawable.vemvem; "Rock" -> R.drawable.miserlou
            "Hip-Hop" -> R.drawable.humble; "Electronic" -> R.drawable.f1
            else -> 0
        }
        if (imageRes != 0) {
            binding.genreImageView.setImageResource(imageRes)
            binding.genreImageView.visibility = View.VISIBLE
        } else {
            binding.genreImageView.visibility = View.GONE
        }
    }

    private fun showImagePickerOptions() {
        val options = arrayOf<CharSequence>("Take Photo", "Choose from Gallery", "Cancel")
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Choose your profile picture")
        builder.setItems(options) { dialog, item ->
            when {
                options[item] == "Take Photo" -> takePictureLauncher.launch(null)
                options[item] == "Choose from Gallery" -> selectImageLauncher.launch("image/*")
                else -> dialog.dismiss()
            }
        }
        builder.show()
    }

    private fun saveProfileImageUri(uri: Uri) {
        val prefs = getSharedPreferences("VibeSyncPrefs", MODE_PRIVATE).edit()
        prefs.putString("profile_image_uri", uri.toString())
        prefs.apply()
    }

    private fun loadProfileImage() {
        val prefs = getSharedPreferences("VibeSyncPrefs", MODE_PRIVATE)
        val uriString = prefs.getString("profile_image_uri", null)
        if (uriString != null) {
            binding.profileImageView.setImageURI(Uri.parse(uriString))
        } else {
            binding.profileImageView.setImageResource(R.drawable.ic_default_profile)
        }
    }

    private fun saveBitmapToInternalStorage(bitmap: Bitmap): File {
        val wrapper = ContextWrapper(applicationContext)
        var file = wrapper.getDir("images", MODE_PRIVATE)
        file = File(file, "profile_image.jpg")
        try {
            val stream: OutputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
            stream.flush()
            stream.close()
        } catch (e: IOException) { e.printStackTrace() }
        return file
    }
}