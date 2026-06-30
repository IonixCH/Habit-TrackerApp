package com.lunaloui.habittracker

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.lunaloui.habittracker.data.HabitTemplates
import com.lunaloui.habittracker.data.PrefsRepository
import com.lunaloui.habittracker.databinding.ActivityMainBinding
import com.lunaloui.habittracker.model.BusyBlock
import com.lunaloui.habittracker.model.Habit
import com.lunaloui.habittracker.model.UserProfile
import com.lunaloui.habittracker.ui.BusyBlockAdapter
import com.lunaloui.habittracker.ui.HabitAdapter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding: ActivityMainBinding
        get() = checkNotNull(_binding) { "Activity has been destroyed" }

    private lateinit var repo: PrefsRepository

    private var profile = UserProfile()
    private var habits = mutableListOf<Habit>()
    private var pendingBusyBlocks = mutableListOf<BusyBlock>()
    private var selectedRole: String? = null
    private var pickedStartHour = -1
    private var pickedStartMinute = -1
    private var pickedEndHour = -1
    private var pickedEndMinute = -1
    private var editingBusyOnly = false

    private lateinit var habitAdapter: HabitAdapter
    private lateinit var busyAdapter: BusyBlockAdapter

    private val todayKey: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        repo = PrefsRepository(this)

        habitAdapter = HabitAdapter(
            todayKey = todayKey,
            onToggle = { habit -> onToggleHabit(habit) },
            onDelete = { habit -> onDeleteHabit(habit) }
        )
        binding.rvHabits.layoutManager = LinearLayoutManager(this)
        binding.rvHabits.adapter = habitAdapter

        busyAdapter = BusyBlockAdapter { block ->
            pendingBusyBlocks.remove(block)
            busyAdapter.submitList(pendingBusyBlocks)
        }
        binding.rvBusyBlocks.layoutManager = LinearLayoutManager(this)
        binding.rvBusyBlocks.adapter = busyAdapter

        buildRoleOptions()
        setupOnboardingListeners()
        setupDashboardListeners()

        val savedProfile = repo.loadProfile()
        if (savedProfile != null && savedProfile.onboarded) {
            profile = savedProfile
            habits = repo.loadHabits()
            showDashboard()
        } else {
            showOnly(binding.stepWelcome)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    // ===================== MENU =====================

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_edit_busy -> {
                editingBusyOnly = true
                pendingBusyBlocks = profile.busyBlocks.toMutableList()
                busyAdapter.submitList(pendingBusyBlocks)
                binding.tvBusyTitle.text = "Ubah jam sibukmu"
                binding.btnFinishOnboarding.text = "Simpan perubahan"
                showOnly(binding.stepBusy)
            }
            R.id.action_reset -> confirmReset()
        }
        return super.onOptionsItemSelected(item)
    }

    private fun confirmReset() {
        AlertDialog.Builder(this)
            .setTitle("Reset semua data?")
            .setMessage("Profil, jam sibuk, dan semua habit beserta streak-nya akan dihapus. Tindakan ini tidak bisa dibatalkan.")
            .setPositiveButton("Reset") { _, _ ->
                repo.clearAll()
                profile = UserProfile()
                habits = mutableListOf()
                pendingBusyBlocks = mutableListOf()
                selectedRole = null
                binding.rgRole.clearCheck()
                binding.btnRoleNext.isEnabled = false
                showOnly(binding.stepWelcome)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ===================== ONBOARDING =====================

    private fun buildRoleOptions() {
        binding.rgRole.removeAllViews()
        HabitTemplates.ROLES.forEach { role ->
            val rb = RadioButton(this)
            rb.text = role
            rb.textSize = 15f
            rb.setPadding(8, 18, 8, 18)
            binding.rgRole.addView(rb)
            rb.setOnClickListener {
                selectedRole = role
                binding.btnRoleNext.isEnabled = true
            }
        }
    }

    private fun setupOnboardingListeners() {
        binding.btnStart.setOnClickListener {
            showOnly(binding.stepRole)
        }

        binding.btnRoleNext.setOnClickListener {
            if (selectedRole == null) return@setOnClickListener
            editingBusyOnly = false
            pendingBusyBlocks = mutableListOf()
            busyAdapter.submitList(pendingBusyBlocks)
            binding.tvBusyTitle.text = "Kapan jam sibukmu?"
            binding.btnFinishOnboarding.text = "Selesai & Buat Habit-ku"
            showOnly(binding.stepBusy)
        }

        binding.btnPickStart.setOnClickListener {
            showTimePicker { h, m ->
                pickedStartHour = h
                pickedStartMinute = m
                binding.btnPickStart.text = String.format("Mulai %02d:%02d", h, m)
            }
        }

        binding.btnPickEnd.setOnClickListener {
            showTimePicker { h, m ->
                pickedEndHour = h
                pickedEndMinute = m
                binding.btnPickEnd.text = String.format("Selesai %02d:%02d", h, m)
            }
        }

        binding.btnAddBlock.setOnClickListener {
            val label = binding.etBusyLabel.text.toString().trim()
            if (label.isEmpty()) {
                Toast.makeText(this, "Isi nama kegiatan dulu, misal: Sekolah", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (pickedStartHour < 0 || pickedEndHour < 0) {
                Toast.makeText(this, "Pilih jam mulai dan jam selesai", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            pendingBusyBlocks.add(
                BusyBlock(label, pickedStartHour, pickedStartMinute, pickedEndHour, pickedEndMinute)
            )
            busyAdapter.submitList(pendingBusyBlocks)
            binding.etBusyLabel.text.clear()
            binding.btnPickStart.text = "Jam mulai"
            binding.btnPickEnd.text = "Jam selesai"
            pickedStartHour = -1; pickedEndHour = -1
        }

        binding.btnFinishOnboarding.setOnClickListener {
            if (editingBusyOnly) {
                profile.busyBlocks = pendingBusyBlocks.toMutableList()
                repo.saveProfile(profile)
                showDashboard()
                Toast.makeText(this, "Jam sibuk diperbarui", Toast.LENGTH_SHORT).show()
            } else {
                val role = selectedRole ?: HabitTemplates.ROLES.last()
                profile = UserProfile(
                    role = role,
                    busyBlocks = pendingBusyBlocks.toMutableList(),
                    onboarded = true
                )
                habits = HabitTemplates.generateFor(role).toMutableList()
                repo.saveProfile(profile)
                repo.saveHabits(habits)
                showDashboard()
            }
        }
    }

    private fun showTimePicker(onPicked: (Int, Int) -> Unit) {
        val now = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hour, minute -> onPicked(hour, minute) },
            now.get(Calendar.HOUR_OF_DAY),
            0,
            true
        ).show()
    }

    // ===================== DASHBOARD =====================

    private fun setupDashboardListeners() {
        binding.btnAddHabit.setOnClickListener { showAddHabitDialog() }
    }

    private fun showAddHabitDialog() {
        val input = EditText(this)
        input.hint = "Nama habit, misal: Minum vitamin"
        AlertDialog.Builder(this)
            .setTitle("Tambah habit sendiri")
            .setView(input)
            .setPositiveButton("Tambah") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    habits.add(Habit(name = name, timeLabel = "Custom", isCustom = true))
                    repo.saveHabits(habits)
                    refreshDashboard()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun onToggleHabit(habit: Habit) {
        val key = todayKey
        if (habit.lastDoneDate == key) {
            // batalkan selesai hari ini, streak mundur 1
            habit.lastDoneDate = null
            if (habit.streak > 0) habit.streak -= 1
        } else {
            val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.time)
            habit.streak = if (habit.lastDoneDate == yesterday) habit.streak + 1 else 1
            habit.lastDoneDate = key
        }
        repo.saveHabits(habits)
        refreshDashboard()
    }

    private fun onDeleteHabit(habit: Habit) {
        habits.remove(habit)
        repo.saveHabits(habits)
        refreshDashboard()
    }

    private fun showDashboard() {
        showOnly(binding.dashboard)
        refreshDashboard()
    }

    private fun refreshDashboard() {
        val hourOfDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when {
            hourOfDay < 11 -> "Selamat pagi! ☀️"
            hourOfDay < 15 -> "Selamat siang! 🌤️"
            hourOfDay < 18 -> "Selamat sore! 🌇"
            else -> "Selamat malam! 🌙"
        }
        binding.tvGreeting.text = greeting
        binding.tvDate.text = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID"))
            .format(Calendar.getInstance().time)

        val key = todayKey
        val doneCount = habits.count { it.isDoneOn(key) }
        binding.tvProgressLabel.text = if (habits.isEmpty()) {
            "Belum ada habit. Tambahkan satu yuk!"
        } else {
            "$doneCount dari ${habits.size} habit selesai hari ini"
        }
        binding.progressBar.progress = if (habits.isEmpty()) 0 else (doneCount * 100 / habits.size)
        binding.tvQuote.text = "“${HabitTemplates.quoteOfTheDay()}”"

        binding.tvBusySummary.text = if (profile.busyBlocks.isEmpty()) {
            "Belum ada jam sibuk yang diatur. Atur lewat menu di pojok kanan atas."
        } else {
            "Jam sibuk: " + profile.busyBlocks.joinToString(" · ") { "${it.label} ${it.displayRange()}" }
        }

        habitAdapter.submitList(habits)
    }

    // ===================== UTIL =====================

    private fun showOnly(target: View) {
        val all = listOf(binding.stepWelcome, binding.stepRole, binding.stepBusy, binding.dashboard)
        all.forEach { it.visibility = if (it == target) View.VISIBLE else View.GONE }
    }
}
