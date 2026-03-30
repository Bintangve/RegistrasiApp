package com.example.registrasiapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.app.ProgressDialog
class MainActivity : AppCompatActivity() {

    // Views
    private lateinit var tilNama: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilConfirmPassword: TextInputLayout
    private lateinit var rgJenisKelamin: RadioGroup
    private lateinit var cbMembaca: CheckBox
    private lateinit var cbOlahraga: CheckBox
    private lateinit var cbMusik: CheckBox
    private lateinit var cbGaming: CheckBox
    private lateinit var cbMasak: CheckBox
    private lateinit var spinnerKota: Spinner
    private lateinit var btnSubmit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupSpinner()
        setupRealTimeValidation()
        setupButtons()
    }

    private fun initViews() {
        tilNama = findViewById(R.id.tilNama)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword)
        rgJenisKelamin = findViewById(R.id.rgJenisKelamin)
        cbMembaca = findViewById(R.id.cbMembaca)
        cbOlahraga = findViewById(R.id.cbOlahraga)
        cbMusik = findViewById(R.id.cbMusik)
        cbGaming = findViewById(R.id.cbGaming)
        cbMasak = findViewById(R.id.cbMasak)
        spinnerKota = findViewById(R.id.spinnerKota)
        btnSubmit = findViewById(R.id.btnSubmit)
    }

    // ── SPINNER SETUP ──────────────────────────────────────────────
    private fun setupSpinner() {
        val kotaList = listOf(
            "-- Pilih Kota --", "Jakarta", "Bandung", "Surabaya",
            "Yogyakarta", "Medan", "Makassar", "Semarang", "Bali"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, kotaList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerKota.adapter = adapter

        // === TAMBAHAN: spinner loading saat klik ===
        spinnerKota.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val progressDialog = ProgressDialog(this).apply {
                    setMessage("Memuat daftar kota...")
                    setCancelable(false)
                    show()
                }
                Handler(Looper.getMainLooper()).postDelayed({
                    progressDialog.dismiss()
                    spinnerKota.performClick()
                }, 800)
            }
            true // intercept touch supaya tidak langsung buka
        }
    }

    // ── REAL-TIME VALIDATION ───────────────────────────────────────
    private fun setupRealTimeValidation() {
        // Validasi Nama
        tilNama.editText?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s.toString().trim().isEmpty()) {
                    tilNama.error = "Nama tidak boleh kosong"
                } else {
                    tilNama.error = null
                    tilNama.isErrorEnabled = false
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Validasi Email
        tilEmail.editText?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val email = s.toString().trim()
                when {
                    email.isEmpty() -> tilEmail.error = "Email tidak boleh kosong"
                    !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                        tilEmail.error = "Format email tidak valid"
                    else -> {
                        tilEmail.error = null
                        tilEmail.isErrorEnabled = false
                    }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Validasi Password
        tilPassword.editText?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val pass = s.toString()
                when {
                    pass.isEmpty() -> tilPassword.error = "Password tidak boleh kosong"
                    pass.length < 8 -> tilPassword.error = "Password minimal 8 karakter"
                    else -> {
                        tilPassword.error = null
                        tilPassword.isErrorEnabled = false
                    }
                }
                // Cek ulang confirm password
                val confirm = tilConfirmPassword.editText?.text.toString()
                if (confirm.isNotEmpty() && pass != confirm) {
                    tilConfirmPassword.error = "Password tidak cocok"
                } else if (confirm.isNotEmpty()) {
                    tilConfirmPassword.error = null
                    tilConfirmPassword.isErrorEnabled = false
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Validasi Confirm Password
        tilConfirmPassword.editText?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val confirmPass = s.toString()
                val pass = tilPassword.editText?.text.toString()
                when {
                    confirmPass.isEmpty() -> tilConfirmPassword.error = "Konfirmasi password tidak boleh kosong"
                    confirmPass != pass -> tilConfirmPassword.error = "Password tidak cocok"
                    else -> {
                        tilConfirmPassword.error = null
                        tilConfirmPassword.isErrorEnabled = false
                    }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    // ── BUTTONS ────────────────────────────────────────────────────
    private fun setupButtons() {
        // Normal Click → Submit dengan validasi + AlertDialog
        btnSubmit.setOnClickListener {
            if (validateAll()) {
                showConfirmationDialog()
            }
        }

        // Long Press → Info tambahan (Gesture Interaction)
        btnSubmit.setOnLongClickListener {
            AlertDialog.Builder(this)
                .setTitle("ℹ️ Info Tambahan")
                .setMessage(
                    "Pastikan semua data yang Anda masukkan sudah benar.\n\n" +
                            "• Nama: nama lengkap sesuai KTP\n" +
                            "• Email: akan digunakan untuk login\n" +
                            "• Password: minimal 8 karakter\n" +
                            "• Hobi: pilih minimal 3 hobi"
                )
                .setPositiveButton("Mengerti") { dialog, _ -> dialog.dismiss() }
                .show()
            true // consume event
        }
    }

    // ── VALIDASI LENGKAP ───────────────────────────────────────────
    private fun validateAll(): Boolean {
        var isValid = true

        // Cek Nama
        val nama = tilNama.editText?.text.toString().trim()
        if (nama.isEmpty()) {
            tilNama.error = "Nama tidak boleh kosong"
            isValid = false
        }

        // Cek Email
        val email = tilEmail.editText?.text.toString().trim()
        if (email.isEmpty()) {
            tilEmail.error = "Email tidak boleh kosong"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Format email tidak valid"
            isValid = false
        }

        // Cek Password
        val password = tilPassword.editText?.text.toString()
        if (password.isEmpty()) {
            tilPassword.error = "Password tidak boleh kosong"
            isValid = false
        } else if (password.length < 8) {
            tilPassword.error = "Password minimal 8 karakter"
            isValid = false
        }

        // Cek Confirm Password
        val confirmPassword = tilConfirmPassword.editText?.text.toString()
        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.error = "Konfirmasi password tidak boleh kosong"
            isValid = false
        } else if (confirmPassword != password) {
            tilConfirmPassword.error = "Password tidak cocok"
            isValid = false
        }

        // Cek Jenis Kelamin
        if (rgJenisKelamin.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Pilih jenis kelamin!", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        // Cek Hobi minimal 3
        val hobis = listOf(cbMembaca, cbOlahraga, cbMusik, cbGaming, cbMasak)
        val checkedCount = hobis.count { it.isChecked }
        if (checkedCount < 3) {
            Toast.makeText(this, "Pilih minimal 3 hobi! (Terpilih: $checkedCount)", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        // Cek Spinner
        if (spinnerKota.selectedItemPosition == 0) {
            Toast.makeText(this, "Pilih kota asal!", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        return isValid
    }

    // ── ALERT DIALOG KONFIRMASI ────────────────────────────────────
    private fun showConfirmationDialog() {
        val nama = tilNama.editText?.text.toString()
        val email = tilEmail.editText?.text.toString()
        val jenisKelamin = if (rgJenisKelamin.checkedRadioButtonId == R.id.rbLakilaki) "Laki-laki" else "Perempuan"
        val kota = spinnerKota.selectedItem.toString()

        val hobis = buildString {
            if (cbMembaca.isChecked) append("Membaca, ")
            if (cbOlahraga.isChecked) append("Olahraga, ")
            if (cbMusik.isChecked) append("Musik, ")
            if (cbGaming.isChecked) append("Gaming, ")
            if (cbMasak.isChecked) append("Memasak, ")
        }.trimEnd(',', ' ')

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Registrasi")
            .setMessage(
                "Pastikan data berikut sudah benar:\n\n" +
                        "👤 Nama       : $nama\n" +
                        "📧 Email      : $email\n" +
                        "⚧ Kelamin    : $jenisKelamin\n" +
                        "🏙 Kota       : $kota\n" +
                        "🎯 Hobi       : $hobis\n\n" +
                        "Lanjutkan pendaftaran?"
            )
            .setPositiveButton("Ya, Daftar") { _, _ ->
                Toast.makeText(this, "✅ Registrasi berhasil! Selamat datang, $nama", Toast.LENGTH_LONG).show()
                resetForm()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    // ── RESET FORM ─────────────────────────────────────────────────
    private fun resetForm() {
        tilNama.editText?.text?.clear()
        tilEmail.editText?.text?.clear()
        tilPassword.editText?.text?.clear()
        tilConfirmPassword.editText?.text?.clear()
        rgJenisKelamin.clearCheck()
        listOf(cbMembaca, cbOlahraga, cbMusik, cbGaming, cbMasak).forEach { it.isChecked = false }
        spinnerKota.setSelection(0)
    }
}