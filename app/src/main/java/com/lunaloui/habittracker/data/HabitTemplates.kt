package com.lunaloui.habittracker.data

import com.lunaloui.habittracker.model.Habit

object HabitTemplates {

    val ROLES = listOf(
        "Pelajar",
        "Mahasiswa",
        "Pekerja Kantoran",
        "Freelancer",
        "Ibu Rumah Tangga",
        "Lainnya"
    )

    /** Membuat daftar habit baru (streak & status selalu nol/kosong) sesuai role. */
    fun generateFor(role: String): List<Habit> {
        val names: List<Pair<String, String>> = when (role) {
            "Pelajar" -> listOf(
                "Sarapan sebelum berangkat" to "Pagi",
                "Belajar mandiri 30 menit" to "Sore",
                "Kerjakan & cek PR" to "Sore",
                "Baca buku 15 menit" to "Malam",
                "Siapkan tas & alat sekolah besok" to "Malam",
                "Tidur sebelum jam 22.00" to "Malam"
            )
            "Mahasiswa" -> listOf(
                "Review materi kuliah hari ini" to "Sore",
                "Kerjakan tugas / baca jurnal" to "Sore",
                "Olahraga ringan 20 menit" to "Pagi",
                "Atur pengeluaran harian" to "Malam",
                "Baca buku non-kuliah 15 menit" to "Malam",
                "Tidur cukup 7 jam" to "Malam"
            )
            "Pekerja Kantoran" -> listOf(
                "Stretching / pemanasan pagi" to "Pagi",
                "Deep work fokus 1-2 jam" to "Kerja",
                "Jalan kaki / olahraga sore" to "Sore",
                "Journaling 5 menit" to "Malam",
                "Siapkan rencana kerja besok" to "Malam",
                "Tidur sebelum jam 23.00" to "Malam"
            )
            "Freelancer" -> listOf(
                "Buat to-do list & time blocking" to "Pagi",
                "Cek & balas chat klien" to "Pagi",
                "Fokus kerja tanpa distraksi 90 menit" to "Siang",
                "Catat jam kerja & invoice" to "Sore",
                "Istirahat layar / olahraga ringan" to "Sore",
                "Matikan kerja & istirahat malam" to "Malam"
            )
            "Ibu Rumah Tangga" -> listOf(
                "Susun rencana menu & belanja" to "Pagi",
                "Bersih-bersih rumah" to "Pagi",
                "Waktu khusus untuk diri sendiri" to "Siang",
                "Minum air putih cukup" to "Sepanjang hari",
                "Quality time dengan keluarga" to "Sore",
                "Tidur cukup & teratur" to "Malam"
            )
            else -> listOf(
                "Bangun pagi tepat waktu" to "Pagi",
                "Minum air putih 8 gelas" to "Sepanjang hari",
                "Olahraga ringan 15 menit" to "Pagi",
                "Fokus kerjakan 1 hal penting" to "Siang",
                "Baca buku 15 menit" to "Malam",
                "Tidur cukup & teratur" to "Malam"
            )
        }
        return names.map { (name, time) -> Habit(name = name, timeLabel = time) }
    }

    val QUOTES = listOf(
        "Konsistensi kecil hari ini adalah hasil besar di masa depan.",
        "Kamu tidak perlu sempurna, cukup tidak berhenti.",
        "Habit dibentuk dari pengulangan, bukan motivasi sesaat.",
        "Satu langkah kecil hari ini, jauh lebih baik dari nol.",
        "Jangan tunggu mood bagus untuk mulai, mulai dulu baru mood ikut.",
        "Progress kecil yang konsisten mengalahkan usaha besar yang putus-putus.",
        "Hari ini adalah kesempatan baru untuk jadi versi lebih baik dari kemarin.",
        "Disiplin adalah memilih apa yang paling kamu inginkan di atas apa yang kamu inginkan sekarang."
    )

    fun quoteOfTheDay(): String {
        val dayOfYear = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        return QUOTES[dayOfYear % QUOTES.size]
    }
}
