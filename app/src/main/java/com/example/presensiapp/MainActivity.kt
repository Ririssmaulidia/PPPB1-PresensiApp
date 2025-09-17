package com.example.presensiapp

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat.finishAffinity
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var calendarView: CalendarView
    private lateinit var timePicker: TimePicker
    private lateinit var spinnerStatus: Spinner
    private lateinit var etKeterangan: EditText
    private lateinit var btnSubmit: Button

    private var selectedDate: String = ""
    private var selectedTime: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        calendarView = findViewById(R.id.calendarView)
        timePicker = findViewById(R.id.timePicker)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        etKeterangan = findViewById(R.id.etKeterangan)
        btnSubmit = findViewById(R.id.btnSubmit)

        // Spinner data
        val statusOptions = arrayOf("Hadir Tepat Waktu", "Sakit", "Terlambat", "Izin")
        val adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, statusOptions)
        spinnerStatus.adapter = adapter

        // Default tanggal
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        selectedDate = sdf.format(Date(calendarView.date))

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance()
            cal.set(year, month, dayOfMonth)
            selectedDate = sdf.format(cal.time)
        }

        // Default waktu
        timePicker.setIs24HourView(false)
        selectedTime = String.format("%02d:%02d", timePicker.hour, timePicker.minute)

        timePicker.setOnTimeChangedListener { _, hour, minute ->
            selectedTime = String.format("%02d:%02d", hour, minute)
        }

        // Tampilkan keterangan kalau status ≠ Hadir Tepat Waktu
        spinnerStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val status = statusOptions[position]
                etKeterangan.visibility =
                    if (status == "Hadir Tepat Waktu") View.GONE else View.VISIBLE
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Submit → tampilkan Snackbar
        btnSubmit.setOnClickListener {
            val status = spinnerStatus.selectedItem.toString()
            val keterangan =
                if (etKeterangan.visibility == View.VISIBLE) etKeterangan.text.toString() else "-"

            val result = "Presensi berhasil $selectedDate jam $selectedTime"

            Snackbar.make(btnSubmit, result, Snackbar.LENGTH_LONG).show()
        }
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    showExitDialog()
                }
            })
    }

    private fun showExitDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Keluar Aplikasi")
        builder.setMessage("Apakah kamu yakin ingin keluar dari aplikasi presensi?")
        builder.setCancelable(false)

        builder.setPositiveButton("Ya") { _, _ ->
            finishAffinity() // keluar semua activity
        }

        builder.setNegativeButton("Tidak") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }
}



