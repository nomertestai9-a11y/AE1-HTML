package com.example.data

import com.example.engine.IssueCategory

object LearningContent {

    val chapters: List<LessonChapter> = listOf(
        LessonChapter(1, "Bab 1: Fondasi Tag & Struktur", "Bab 1: Fondasi", "Mengenal tag, <head>, <body>, <!DOCTYPE>, komentar, dan tag tunggal."),
        LessonChapter(2, "Bab 2: Teks & Pemformatan", "Bab 2: Teks", "Judul h1–h6, paragraf, penekanan, kutipan, dan penulisan rumus."),
        LessonChapter(3, "Bab 3: Tautan & Navigasi", "Bab 3: Tautan", "Membuat link, atribut href, target, mailto, tel, dan anchor #id."),
        LessonChapter(4, "Bab 4: Gambar, Figur & Media", "Bab 4: Media", "Menampilkan gambar, alt, figure, grafik SVG, audio, dan video."),
        LessonChapter(5, "Bab 5: Daftar (List) & Nesting", "Bab 5: Daftar", "Menyusun ul, ol, dl, dan urutan buka-tutup bersarang yang tepat."),
        LessonChapter(6, "Bab 6: Tabel Data Terstruktur", "Bab 6: Tabel", "Membuat table, thead, tbody, tfoot, colspan, rowspan, dan scope."),
        LessonChapter(7, "Bab 7: Formulir & Input", "Bab 7: Formulir", "Membangun form, label, input tipe teks/email/sandi, select, dan textarea."),
        LessonChapter(8, "Bab 8: HTML Semantik Modern", "Bab 8: Semantik", "Memakai header, nav, main, section, article, aside, footer, dan details."),
        LessonChapter(9, "Bab 9: CSS Dasar di <style>", "Bab 9: CSS Dasar", "Memberi warna, class, id, padding, border, sudut bulat, dan :hover."),
        LessonChapter(10, "Bab 10: Proyek & Master Debug", "Bab 10: Proyek", "Proyek mini flexbox, profil, produk, serta audit kode HTML rusak.")
    )

    // Urutan kurikulum 1..100 bersifat tetap/statis (tidak diacak dan tidak bergantung data lokal).
    // Jangan ubah ID atau nomor pelajaran lama agar urutan dan progres pengguna tetap konsisten saat update.
    val lessons: List<HtmlLesson> = (LessonsBab1To5.lessons + LessonsBab6To10.lessons)
        .sortedBy { it.number }

    fun isLessonUnlocked(lessonNumber: Int, completedIds: Set<String>): Boolean {
        if (lessonNumber <= 1) return true
        val prevLesson = lessons.find { it.number == lessonNumber - 1 } ?: return true
        return prevLesson.id in completedIds
    }

    fun getNextFrontierLesson(completedIds: Set<String>): HtmlLesson {
        return lessons.firstOrNull { it.id !in completedIds && isLessonUnlocked(it.number, completedIds) }
            ?: lessons.last()
    }

    val defaultPlaygroundCode = """<!DOCTYPE html>
<html>
<head>
  <title>Halaman Pertamaku</title>
  <style>
    body {
      font-family: sans-serif;
      padding: 20px;
      background: #fff9f5;
      color: #1e293b;
    }
    .kartu {
      background: #ffffff;
      border-left: 5px solid #e85d2a;
      padding: 16px;
      border-radius: 12px;
      box-shadow: 0 2px 8px rgba(0,0,0,0.06);
    }
    .tombol {
      display: inline-block;
      margin-top: 10px;
      padding: 10px 16px;
      background: #0d9488;
      color: white;
      text-decoration: none;
      border-radius: 8px;
    }
  </style>
</head>
<body>
  <div class="kartu">
    <h1>Halo, Dunia HTML!</h1>
    <p>Ubah kode di editor ini dan lihat hasilnya langsung di preview.</p>
    <a class="tombol" href="#belajar">Mulai Eksperimen</a>
  </div>
</body>
</html>"""

    val playgroundTemplates: List<PlaygroundTemplate> = listOf(
        PlaygroundTemplate(
            id = "starter",
            title = "Kartu Sambutan",
            description = "Template rapi HTML5 + CSS dasar untuk mulai bereksperimen.",
            code = defaultPlaygroundCode
        ),
        PlaygroundTemplate(
            id = "broken_practice",
            title = "Kode Rusak (Latihan Koreksi!)",
            description = "Sengaja berisi 5 kesalahan klasik pemula—coba deteksi & perbaiki otomatis!",
            isBrokenDemo = true,
            code = """<!DOCTYPE html>
<html>
< head>
  <title>Latihan Memperbaiki Kode</title>
</head >
<body>
  <h1>Selamat Datang di Web Saya<h1>
  <p class="teks>Paragraf ini tanda kutipnya lupa ditutup.</p>
  <a href="https://example.com"target="_blank">Kunjungi Tautan</a>
  <img alt="Foto profil">
</body>
</html>"""
        ),
        PlaygroundTemplate(
            id = "profile",
            title = "Profil Bio Mini",
            description = "Contoh halaman profil dengan daftar keahlian dan badge.",
            code = """<!DOCTYPE html>
<html>
<head>
  <title>Profil Raka</title>
  <style>
    body { font-family: sans-serif; padding: 20px; background: #f8fafc; color: #0f172a; }
    .badge { display: inline-block; background: #e0f2fe; color: #0369a1; padding: 4px 10px; border-radius: 99px; font-size: 13px; }
    ul { padding-left: 20px; }
  </style>
</head>
<body>
  <span class="badge">Pelajar Web</span>
  <h1>Raka Pratama</h1>
  <p>Sedang belajar membangun website dari dasar menggunakan HTML.</p>
  <h2>Minat Belajar</h2>
  <ul>
    <li>Struktur Semantik HTML</li>
    <li>Tata Letak CSS</li>
    <li>Aksesibilitas Web</li>
  </ul>
</body>
</html>"""
        ),
        PlaygroundTemplate(
            id = "table",
            title = "Tabel Jadwal",
            description = "Contoh menyusun baris dan kolom rapi dengan <table>, <tr>, <th>, <td>.",
            code = """<!DOCTYPE html>
<html>
<head>
  <title>Jadwal Belajar</title>
  <style>
    body { font-family: sans-serif; padding: 16px; }
    table { width: 100%; border-collapse: collapse; }
    th, td { border: 1px solid #cbd5e1; padding: 10px; text-align: left; }
    th { background: #0f172a; color: white; }
  </style>
</head>
<body>
  <h2>Jadwal Mingguan</h2>
  <table>
    <tr>
      <th>Hari</th>
      <th>Materi</th>
    </tr>
    <tr>
      <td>Senin</td>
      <td>Tag Dasar & Paragraf</td>
    </tr>
    <tr>
      <td>Rabu</td>
      <td>Atribut Link & Gambar</td>
    </tr>
  </table>
</body>
</html>"""
        )
    )

    val pitfalls: List<PitfallItem> = listOf(
        PitfallItem(
            id = "pitfall_space_after_lt",
            number = 1,
            title = "Spasi Setelah Tanda '<': < head> atau < p>",
            category = IssueCategory.SPACING,
            summary = "Menulis spasi tepat setelah kurung sudut pembuka '<' membuat tag mati total.",
            whySystemFails = "Menurut spesifikasi parser HTML5, tepat setelah karakter '<', sistem HARUS bertemu huruf tag (a–z) atau '/'. Begitu melihat spasi, browser membatalkan pembacaan tag dan mencetak '< head>' mentah sebagai teks biasa di layar!",
            badCode = "< head>\n  <title>Judul</title>\n</ head>",
            goodCode = "<head>\n  <title>Judul</title>\n</head>",
            ruleShortcut = "Tanda '<' dan '</' HARUS langsung menempel dengan nama tag tanpa spasi."
        ),
        PitfallItem(
            id = "pitfall_trailing_space_in_tag",
            number = 2,
            title = "Spasi Kosong Sebelum '>': <head > atau <p >",
            category = IssueCategory.SPACING,
            summary = "Menambahkan spasi kosong di ujung nama tag sebelum '>' padahal tidak ada atribut.",
            whySystemFails = "Di dalam tag, spasi berfungsi sebagai sinyal bagi parser: 'bersiaplah, setelah ini ada nama atribut!' Memberi spasi di <head > membuat kode tidak konsisten dan memicu kebiasaan salah saat menambahkan atribut atau menyalin potongan kode.",
            badCode = "<head >\n  <title>Web Saya</title>\n</head >",
            goodCode = "<head>\n  <title>Web Saya</title>\n</head>",
            ruleShortcut = "Gunakan spasi di dalam tag HANYA untuk memisahkan nama tag dengan atribut."
        ),
        PitfallItem(
            id = "pitfall_missing_space_attr",
            number = 3,
            title = "Lupa Spasi antara Tag dan Atribut / Antar Atribut",
            category = IssueCategory.SPACING,
            summary = "Menulis <aclass=\"btn\"> atau href=\"url\"target=\"_blank\" menempel tanpa spasi.",
            whySystemFails = "Sistem memotong nama tag pertama kali saat bertemu spasi atau '>'. Jika kamu menulis <aclass=\"btn\">, parser mengira kamu memanggil tag bernama 'aclass', bukan tag 'a' dengan atribut 'class'!",
            badCode = "<ahref=\"https://example.com\"target=\"_blank\">Buka</a>",
            goodCode = "<a href=\"https://example.com\" target=\"_blank\">Buka</a>",
            ruleShortcut = "Wajib beri 1 spasi sebelum setiap atribut baru."
        ),
        PitfallItem(
            id = "pitfall_unclosed_quote",
            number = 4,
            title = "Lupa Menutup Tanda Kutip Atribut",
            category = IssueCategory.QUOTES,
            summary = "Membuka tanda kutip href=\"https://... tapi lupa menulis \" penutup.",
            whySystemFails = "Saat parser melihat tanda kutip pembuka \", ia terus memakan semua karakter—termasuk tanda '>' dan tag HTML di baris bawahnya—sebagai nilai teks atribut itu sampai ketemu tanda kutip lagi! Satu kutip hilang bisa merusak setengah halaman.",
            badCode = "<a href=\"https://example.com>Klik di sini</a>\n<p>Teks di bawah ikut rusak!</p>",
            goodCode = "<a href=\"https://example.com\">Klik di sini</a>\n<p>Teks tampil normal.</p>",
            ruleShortcut = "Setiap tanda kutip pembuka \" wajib langsung punya pasangan \" sebelum '>'."
        ),
        PitfallItem(
            id = "pitfall_forgot_slash",
            number = 5,
            title = "Lupa Garis Miring '/' pada Tag Penutup",
            category = IssueCategory.CLOSING_TAG,
            summary = "Menulis <h1>Judul<h1> alih-alih <h1>Judul</h1>.",
            whySystemFails = "Tanpa tanda '/', sistem mengira kamu membuka elemen <h1> baru di dalam <h1>! Akibatnya elemen judul tetap terbuka dan teks di bawahnya ikut membesar.",
            badCode = "<h1>Selamat Datang<h1>\n<p>Kenapa teks ini ikut besar?</p>",
            goodCode = "<h1>Selamat Datang</h1>\n<p>Sekarang ukuran normal.</p>",
            ruleShortcut = "Tag penutup selalu diawali garis miring: </nama_tag>."
        ),
        PitfallItem(
            id = "pitfall_wrong_nesting",
            number = 6,
            title = "Urutan Penutup Tag Terbalik (Salah Nesting)",
            category = IssueCategory.NESTING,
            summary = "Menulis <b><i>Teks</b></i> — menutup tag luar sebelum tag dalam ditutup.",
            whySystemFails = "HTML membaca struktur pohon seperti tumpukan kotak (LIFO: Last-In, First-Out). Kotak yang paling akhir dibuka (<i>) harus ditutup paling awal (</i>) sebelum menutup kotak luarnya (</b>).",
            badCode = "<p><strong><em>Teks Penting</strong></em></p>",
            goodCode = "<p><strong><em>Teks Penting</em></strong></p>",
            ruleShortcut = "Tutup tag dari yang paling dalam dulu menuju yang paling luar."
        ),
        PitfallItem(
            id = "pitfall_head_vs_body_mixup",
            number = 7,
            title = "Menaruh Konten Tampilan di dalam <head>",
            category = IssueCategory.STRUCTURE,
            summary = "Menulis <h1> atau <p> di dalam <head>, atau menaruh <title> di <body>.",
            whySystemFails = "<head> adalah ruangan metadata (pengaturan untuk browser & mesin pencari), bukan kanvas tampilan. Sebaliknya, <title> di dalam <body> tidak akan mengubah nama tab browser.",
            badCode = "<head>\n  <h1>Judul di Head</h1>\n</head>\n<body>\n  <title>Salah Tempat</title>\n</body>",
            goodCode = "<head>\n  <title>Judul Tab Browser</title>\n</head>\n<body>\n  <h1>Judul di Layar</h1>\n</body>",
            ruleShortcut = "Pengaturan & <title> di <head>; semua yang dilihat pengguna di <body>."
        ),
        PitfallItem(
            id = "pitfall_unquoted_space_attr",
            number = 8,
            title = "Nilai Atribut Berspasi Tanpa Tanda Kutip",
            category = IssueCategory.QUOTES,
            summary = "Menulis <img src=foto.jpg alt=Foto Profil Saya> tanpa tanda kutip.",
            whySystemFails = "Tanpa tanda kutip, parser berhenti membaca nilai atribut begitu bertemu spasi pertama! Jadi alt hanya terbaca 'Foto', sedangkan 'Profil' dan 'Saya' dianggap atribut baru yang tidak dikenal.",
            badCode = "<img src=\"https://picsum.photos/200\" alt=Foto Liburan Pantai>",
            goodCode = "<img src=\"https://picsum.photos/200\" alt=\"Foto Liburan Pantai\">",
            ruleShortcut = "Biasakan selalu membungkus semua nilai atribut dengan tanda kutip ganda \"...\"."
        )
    )
}
