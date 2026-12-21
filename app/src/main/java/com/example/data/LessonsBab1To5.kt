package com.example.data

import com.example.data.LessonRequirementHelpers.anyTagPair
import com.example.data.LessonRequirementHelpers.cleanSyntax
import com.example.data.LessonRequirementHelpers.hasComment
import com.example.data.LessonRequirementHelpers.hasDoctype
import com.example.data.LessonRequirementHelpers.regexMatch
import com.example.data.LessonRequirementHelpers.tagCountAtLeast
import com.example.data.LessonRequirementHelpers.tagInside
import com.example.data.LessonRequirementHelpers.tagPair
import com.example.data.LessonRequirementHelpers.tagWithAttr
import com.example.data.LessonRequirementHelpers.voidTag

object LessonsBab1To5 {

    val lessons: List<HtmlLesson> = listOf(
        // ==================== BAB 1: FONDASI TAG & STRUKTUR DASAR (1-10) ====================
        HtmlLesson(
            id = "lesson_001",
            number = 1,
            chapter = 1,
            title = "Anatomi Tag HTML",
            subtitle = "Mengenal <tag>, isi teks, dan </tag>",
            durationLabel = "3 mnt",
            conceptSummary = "HTML bekerja dengan membungkus teks memakai 'tag'. Tag pembuka seperti <h1> berpasangan dengan tag penutup </h1> tanpa spasi.",
            howSystemReadsIt = "Saat melihat '<' langsung diikuti huruf tanpa spasi, parser masuk ke mode tag. Jika ada spasi setelah '<' seperti '< h1>', sistem membatalkannya dan menganggapnya teks biasa!",
            watchOutTip = "Jangan pernah memberi spasi tepat setelah tanda '<' atau '</'.",
            starterCode = "< h1>Halo Dunia</h1>\n<p>Ini adalah paragraf pertamaku.</p>",
            hint = "Hapus spasi di '< h1>' menjadi '<h1>'.",
            requirements = listOf(cleanSyntax(), tagPair("h1"), tagPair("p"))
        ),
        HtmlLesson(
            id = "lesson_002",
            number = 2,
            chapter = 1,
            title = "Rahasia <head> vs <body>",
            subtitle = "Kenapa isi <head> tidak muncul di layar?",
            durationLabel = "3 mnt",
            conceptSummary = "Di dalam <html> ada 2 bagian: <head> untuk identitas & pengaturan halaman, dan <body> untuk semua konten yang tampil di layar.",
            howSystemReadsIt = "Browser membaca <head> dulu untuk judul tab dan gaya sebelum menggambar isi <body>. Menulis <head > dengan spasi sebelum '>' adalah kebiasaan kurang rapi.",
            watchOutTip = "Rapikan <head > menjadi <head>, dan tulis konten visual di dalam <body>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head >\n  <title>Belajar Struktur</title>\n</head>\n<body>\n  <!-- Tambah <h2> dan <p> di sini -->\n</body>\n</html>",
            hint = "Hapus spasi pada <head > dan tambahkan <h2>Judul</h2> serta <p>Teks</p> di dalam <body>.",
            requirements = listOf(
                cleanSyntax("Penulisan tag rapi (termasuk <head> tanpa spasi)"),
                tagInside("head", "title"),
                tagInside("body", "h2"),
                tagInside("body", "p")
            )
        ),
        HtmlLesson(
            id = "lesson_003",
            number = 3,
            chapter = 1,
            title = "Deklarasi <!DOCTYPE html>",
            subtitle = "Menentukan standar HTML5 untuk browser",
            durationLabel = "2 mnt",
            conceptSummary = "Baris paling atas dokumen HTML modern wajib diawali <!DOCTYPE html> agar browser memakai aturan standar terbaru.",
            howSystemReadsIt = "Tanpa <!DOCTYPE html>, browser bisa masuk ke 'quirks mode' (mode kompatibilitas jadul) sehingga ukuran dan jarak elemen bisa bergeser.",
            watchOutTip = "Tulis <!DOCTYPE html> di baris 1, di atas tag <html>.",
            starterCode = "<html>\n<head>\n  <title>HTML5</title>\n</head>\n<body>\n  <h1>Standar HTML5</h1>\n</body>\n</html>",
            hint = "Tambahkan <!DOCTYPE html> di baris paling atas sebelum <html>.",
            requirements = listOf(cleanSyntax(), hasDoctype(), tagPair("html"))
        ),
        HtmlLesson(
            id = "lesson_004",
            number = 4,
            chapter = 1,
            title = "Judul Tab dengan <title>",
            subtitle = "Memberi nama halaman di tab browser",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <title> ditulis di dalam <head> untuk menentukan judul halaman yang tampil di tab browser dan hasil pencarian.",
            howSystemReadsIt = "Jika kamu menaruh <title> di dalam <body>, browser tidak menjadikannya judul tab dengan benar. Tempat resminya selalu di <head>.",
            watchOutTip = "Pastikan <title>...</title> berada di dalam <head>, bukan di <body>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n</head>\n<body>\n  <title>Web Pertamaku</title>\n  <h1>Selamat Datang</h1>\n</body>\n</html>",
            hint = "Pindahkan <title>Web Pertamaku</title> ke dalam <head>...</head>.",
            requirements = listOf(cleanSyntax(), tagInside("head", "title"), tagInside("body", "h1"))
        ),
        HtmlLesson(
            id = "lesson_005",
            number = 5,
            chapter = 1,
            title = "Atribut Bahasa <html lang=\"id\">",
            subtitle = "Memberi tahu bahasa utama halaman",
            durationLabel = "3 mnt",
            conceptSummary = "Atribut lang=\"id\" pada tag <html> membantu pembaca layar dan mesin pencari mengetahui halaman ini berbahasa Indonesia.",
            howSystemReadsIt = "Atribut ditulis di dalam tag pembuka setelah satu spasi: <html lang=\"id\">. Nilai atribut diapit tanda kutip.",
            watchOutTip = "Jangan lupa spasi antara html dan lang=\"id\".",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <title>Bahasa Halaman</title>\n</head>\n<body>\n  <p>Halo Indonesia!</p>\n</body>\n</html>",
            hint = "Ubah <html> menjadi <html lang=\"id\">.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("html", "lang", label = "Tag <html> memiliki atribut lang=\"id\"")
            )
        ),
        HtmlLesson(
            id = "lesson_006",
            number = 6,
            chapter = 1,
            title = "Karakter UTF-8 dengan <meta>",
            subtitle = "Agar simbol dan emoji tampil sempurna",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <meta charset=\"UTF-8\"> di dalam <head> mengatur pengkodean huruf sehingga simbol, aksen, dan emoji tidak rusak.",
            howSystemReadsIt = "<meta> adalah void element (tidak perlu </meta>). Browser membacanya langsung saat memproses <head>.",
            watchOutTip = "Jangan tambahkan </meta>, dan pastikan <meta> ada di dalam <head>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <title>UTF-8</title>\n</head>\n<body>\n  <p>Simbol: © ★ 🚀</p>\n</body>\n</html>",
            hint = "Tambahkan <meta charset=\"UTF-8\"> di dalam <head>.",
            requirements = listOf(
                cleanSyntax(),
                tagInside("head", "meta", "Letakkan <meta> di dalam <head>"),
                tagWithAttr("meta", "charset", label = "Tag <meta> punya atribut charset=\"UTF-8\"")
            )
        ),
        HtmlLesson(
            id = "lesson_007",
            number = 7,
            chapter = 1,
            title = "Komentar Kode <!-- ... -->",
            subtitle = "Menulis catatan yang diabaikan browser",
            durationLabel = "3 mnt",
            conceptSummary = "Komentar HTML ditulis dengan <!-- catatan -->. Berguna untuk memberi catatan bagi diri sendiri tanpa muncul di layar.",
            howSystemReadsIt = "Saat melihat <!--, browser melewati semua teks sampai menemukan -->. Jika lupa menulis --> penutup, semua kode di bawahnya hilang!",
            watchOutTip = "Selalu tutup komentar dengan -->.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <!-- Ini catatan yang lupa ditutup\n  <h1>Judul Rahasia</h1>\n</body>\n</html>",
            hint = "Tutup komentar di baris ke-4 dengan --> di akhir baris.",
            requirements = listOf(cleanSyntax(), hasComment(), tagPair("h1"))
        ),
        HtmlLesson(
            id = "lesson_008",
            number = 8,
            chapter = 1,
            title = "Pindah Baris dengan <br>",
            subtitle = "Memecah baris dalam satu paragraf",
            durationLabel = "3 mnt",
            conceptSummary = "Tekan Enter di kode HTML tidak otomatis membuat baris baru di layar. Gunakan tag tunggal <br> untuk turun baris.",
            howSystemReadsIt = "Parser menggabungkan spasi dan Enter berulang menjadi satu spasi. Tag <br> memberi perintah paksa turun baris tanpa menutup <p>.",
            watchOutTip = "<br> tidak memiliki tag penutup </br>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <p>Jalan Merdeka No. 10</br>Jakarta Pusat</p>\n</body>\n</html>",
            hint = "Ubah </br> menjadi <br>.",
            requirements = listOf(cleanSyntax(), voidTag("br"), tagPair("p"))
        ),
        HtmlLesson(
            id = "lesson_009",
            number = 9,
            chapter = 1,
            title = "Garis Pemisah <hr>",
            subtitle = "Memisahkan topik dengan garis horizontal",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <hr> (Horizontal Rule) menggambar garis mendatar untuk memisahkan dua topik atau bagian konten.",
            howSystemReadsIt = "Sama seperti <br>, <hr> adalah tag tunggal tanpa isi di tengahnya sehingga tidak boleh memakai </hr>.",
            watchOutTip = "Letakkan <hr> di antara dua elemen di dalam <body>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h1>Bagian Satu</h1>\n  <p>Pembukaan artikel.</p>\n  <!-- Tambahkan <hr> di sini -->\n  <h2>Bagian Dua</h2>\n  <p>Lanjutan cerita.</p>\n</body>\n</html>",
            hint = "Tambahkan <hr> di antara </p> dan <h2>.",
            requirements = listOf(cleanSyntax(), voidTag("hr"), tagPair("h1"), tagPair("h2"))
        ),
        HtmlLesson(
            id = "lesson_010",
            number = 10,
            chapter = 1,
            title = "Ujian Bab 1: Struktur Lengkap",
            subtitle = "Perbaiki dokumen HTML dasar yang rusak",
            durationLabel = "4 mnt",
            conceptSummary = "Gabungkan semua fondasi Bab 1: <!DOCTYPE html>, <html lang>, <head> tanpa spasi, <title>, dan <body>.",
            howSystemReadsIt = "Kesalahan kecil seperti < head> dan </body > merusak struktur dokumen. Mari bersihkan semuanya!",
            watchOutTip = "Periksa spasi di dalam kurung sudut dan tag penutup.",
            starterCode = "<html>\n< head>\n  <title>Profil Dasar</title>\n</head >\n<body>\n  <h1>Halo Belajar HTML\n  <p>Struktur dasar berhasil!</p>\n</ body>\n</html>",
            hint = "Tambahkan <!DOCTYPE html>, hapus spasi di < head>, </head >, </ body>, dan tutup </h1>.",
            requirements = listOf(
                cleanSyntax(),
                hasDoctype(),
                tagInside("head", "title"),
                tagInside("body", "h1"),
                tagInside("body", "p")
            )
        ),

        // ==================== BAB 2: PEMFORMATAN TEKS & TIPOGRAFI (11-20) ====================
        HtmlLesson(
            id = "lesson_011",
            number = 11,
            chapter = 2,
            title = "Judul Utama <h1> dan <h2>",
            subtitle = "Membuat hirarki judul artikel",
            durationLabel = "3 mnt",
            conceptSummary = "<h1> dipakai untuk judul utama halaman, sedangkan <h2> untuk subjudul bagian di bawahnya.",
            howSystemReadsIt = "Mesin pencari dan pembaca layar membaca urutan <h1> lalu <h2> sebagai daftar isi halaman.",
            watchOutTip = "Jangan lupa menutup <h1> dengan </h1> sebelum membuka <h2>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h1>Panduan Belajar Web\n  <h2>Mengenal Judul</h2>\n  <p>Hirarki judul membuat tulisan mudah dipindai.</p>\n</body>\n</html>",
            hint = "Tambahkan </h1> di akhir baris <h1>.",
            requirements = listOf(cleanSyntax(), tagPair("h1"), tagPair("h2"), tagPair("p"))
        ),
        HtmlLesson(
            id = "lesson_012",
            number = 12,
            chapter = 2,
            title = "Subjudul <h3> sampai <h6>",
            subtitle = "Menyusun rincian topik bertingkat",
            durationLabel = "3 mnt",
            conceptSummary = "HTML menyediakan enam tingkat judul dari <h1> (terbesar) hingga <h6> (terkecil) untuk membagi bab dan subbab.",
            howSystemReadsIt = "Setiap tag heading memiliki ukuran font dan ketebalan bawaan yang semakin kecil dari h1 ke h6.",
            watchOutTip = "Gunakan <h3> atau <h4> di bawah <h2>, jangan melompat acak hanya demi ukuran huruf.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h1>Ensiklopedia</h1>\n  <h2>Hewan Darat</h2>\n  <!-- Tambah <h3> dan <h4> -->\n</body>\n</html>",
            hint = "Tambahkan <h3>Mamalia</h3> dan <h4>Kucing</h4> di dalam <body>.",
            requirements = listOf(cleanSyntax(), tagPair("h2"), tagPair("h3"), tagPair("h4"))
        ),
        HtmlLesson(
            id = "lesson_013",
            number = 13,
            chapter = 2,
            title = "Multi-Paragraf dengan <p>",
            subtitle = "Memisahkan alinea secara rapi",
            durationLabel = "3 mnt",
            conceptSummary = "Setiap alinea tulisan dibungkus tag <p>...</p> terpisah agar browser otomatis memberi jarak antar paragraf.",
            howSystemReadsIt = "Browser memberi margin atas dan bawah pada setiap elemen <p>.",
            watchOutTip = "Pastikan paragraf pertama ditutup </p> sebelum membuka <p> kedua.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h2>Cerita Pagi</h2>\n  <p>Matahari terbit di timur.\n  <p>Udara terasa sangat segar.</p>\n</body>\n</html>",
            hint = "Tutup paragraf pertama dengan </p> setelah kata 'timur.'.",
            requirements = listOf(cleanSyntax(), tagCountAtLeast("p", 2, "Buat minimal 2 paragraf <p>"))
        ),
        HtmlLesson(
            id = "lesson_014",
            number = 14,
            chapter = 2,
            title = "Teks Penting <strong>",
            subtitle = "Menebalkan teks bermakna penting",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <strong> membuat teks tebal sekaligus memberi tahu sistem bahwa kata tersebut sangat penting.",
            howSystemReadsIt = "Berbeda dari <b> yang hanya gaya visual, <strong> punya makna semantik (penekanan kuat) bagi pembaca layar.",
            watchOutTip = "Tutup </strong> sebelum menutup </p> agar urutan tag tidak terbalik.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <p>Peringatan: <!-- Bungkus kata ini dengan strong --> Jangan bagikan sandi!</p>\n</body>\n</html>",
            hint = "Bungkus teks 'Jangan bagikan sandi!' dengan <strong>...</strong>.",
            requirements = listOf(cleanSyntax(), tagPair("p"), tagPair("strong"))
        ),
        HtmlLesson(
            id = "lesson_015",
            number = 15,
            chapter = 2,
            title = "Penekanan Miring <em>",
            subtitle = "Memberi tekanan nada baca pada kata",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <em> (Emphasis) memiringkan teks dan memberi penekanan intonasi saat dibacakan screen reader.",
            howSystemReadsIt = "Tag <em> adalah elemen inline—ia tetap menyatu dalam satu baris paragraf tanpa turun baris.",
            watchOutTip = "Pastikan tidak menulis < em> dengan spasi.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <p>Kamu < em>harus</em> mencoba menulis kode setiap hari.</p>\n</body>\n</html>",
            hint = "Hapus spasi pada '< em>' menjadi '<em>'.",
            requirements = listOf(cleanSyntax(), tagPair("p"), tagPair("em"))
        ),
        HtmlLesson(
            id = "lesson_016",
            number = 16,
            chapter = 2,
            title = "Sorotan Stabilo <mark>",
            subtitle = "Menandai kata kunci penting",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <mark> menyorot teks dengan latar kuning seperti stabilo untuk menarik perhatian pembaca.",
            howSystemReadsIt = "Browser otomatis memberi background kuning cerah dan teks hitam pada elemen <mark>.",
            watchOutTip = "Jangan lupa menutup </mark> di kata yang disorot saja.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <p>Diskon spesial berlaku hanya hari ini!</p>\n</body>\n</html>",
            hint = "Bungkus 'hari ini' dengan <mark>hari ini</mark>.",
            requirements = listOf(cleanSyntax(), tagPair("p"), tagPair("mark"))
        ),
        HtmlLesson(
            id = "lesson_017",
            number = 17,
            chapter = 2,
            title = "Catatan Kecil <small> & <del>",
            subtitle = "Teks catatan kaki dan harga coret",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <small> mengecilkan ukuran teks catatan samping, sementara <del> memberi garis coret (misal harga lama).",
            howSystemReadsIt = "Browser merender <del> dengan garis tengah (strikethrough) sebagai tanda konten yang dihapus atau diganti.",
            watchOutTip = "Gunakan <del> untuk teks tercoret dan <small> untuk catatan hak cipta.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <p>Harga: Rp 100.000 menjadi <strong>Rp 75.000</strong></p>\n  <p>Syarat dan ketentuan berlaku.</p>\n</body>\n</html>",
            hint = "Bungkus Rp 100.000 dengan <del>...</del> dan bungkus teks syarat dengan <small>...</small>.",
            requirements = listOf(cleanSyntax(), tagPair("del"), tagPair("small"))
        ),
        HtmlLesson(
            id = "lesson_018",
            number = 18,
            chapter = 2,
            title = "Pangkat & Indeks <sup> / <sub>",
            subtitle = "Menulis rumus matematika & kimia",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <sup> menaikkan teks ke atas (seperti pangkat E = mc²), dan <sub> menurunkannya ke bawah (seperti H₂O).",
            howSystemReadsIt = "Browser menggeser posisi vertikal (vertical-align) dan mengecilkan font di dalam <sup> dan <sub>.",
            watchOutTip = "Jangan tertukar: sup = atas (superscript), sub = bawah (subscript).",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <p>Rumus air adalah H2O dan luas persegi adalah s2.</p>\n</body>\n</html>",
            hint = "Ubah H2O menjadi H<sub>2</sub>O dan s2 menjadi s<sup>2</sup>.",
            requirements = listOf(cleanSyntax(), tagPair("sub"), tagPair("sup"))
        ),
        HtmlLesson(
            id = "lesson_019",
            number = 19,
            chapter = 2,
            title = "Kutipan <blockquote> & <cite>",
            subtitle = "Menampilkan kutipan tokoh secara rapi",
            durationLabel = "3 mnt",
            conceptSummary = "Gunakan <blockquote> untuk kutipan panjang yang menjorok ke dalam, dan <cite> untuk nama sumber atau karya.",
            howSystemReadsIt = "Browser otomatis memberi indentasi kiri dan kanan pada <blockquote>.",
            watchOutTip = "Selalu tutup </blockquote> agar teks sesudahnya tidak ikut menjorok.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <blockquote>Belajar kode itu seperti belajar bersepeda: jatuh sebentar lalu lancar.\n  <p>— <cite>Catatan Developer</cite></p>\n</body>\n</html>",
            hint = "Tutup </blockquote> di akhir kalimat kutipan sebelum <p>.",
            requirements = listOf(cleanSyntax(), tagPair("blockquote"), tagPair("cite"))
        ),
        HtmlLesson(
            id = "lesson_020",
            number = 20,
            chapter = 2,
            title = "Menulis Kode <code> & <pre>",
            subtitle = "Menjaga spasi tetap utuh",
            durationLabel = "4 mnt",
            conceptSummary = "Tag <code> menampilkan font monospace untuk cuplikan kode, sedangkan <pre> mempertahankan seluruh spasi dan Enter apa adanya.",
            howSystemReadsIt = "Di dalam <pre>, parser tidak menggabungkan spasi atau baris baru.",
            watchOutTip = "Letakkan <code> di dalam <pre> untuk blok kode multi-baris.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <p>Gunakan tag <code>&lt;p&gt;</code> untuk paragraf.</p>\n  <!-- Tambah <pre> berisi teks dua baris -->\n</body>\n</html>",
            hint = "Tambahkan <pre>Baris 1\n  Baris 2</pre> di dalam <body>.",
            requirements = listOf(cleanSyntax(), tagPair("code"), tagPair("pre"))
        ),

        // ==================== BAB 3: TAUTAN (LINK) & NAVIGASI (21-30) ====================
        HtmlLesson(
            id = "lesson_021",
            number = 21,
            chapter = 3,
            title = "Tautan Dasar <a href=\"...\">",
            subtitle = "Menghubungkan halaman dengan atribut href",
            durationLabel = "4 mnt",
            conceptSummary = "Tag <a> (anchor) membuat teks dapat diklik menggunakan atribut href=\"alamat\".",
            howSystemReadsIt = "Jika tanda kutip penutup pada href=\"... hilang, parser menelan tanda '>' dan teks di belakangnya sebagai bagian dari URL!",
            watchOutTip = "Pastikan pembuka dan penutup tanda kutip lengkap sebelum '>'.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <a href=\"https://example.com>Buka Situs Contoh</a>\n</body>\n</html>",
            hint = "Tambahkan '\"' setelah example.com sebelum '>'.",
            requirements = listOf(cleanSyntax(), tagPair("a"), tagWithAttr("a", "href"))
        ),
        HtmlLesson(
            id = "lesson_022",
            number = 22,
            chapter = 3,
            title = "Spasi Tag & Atribut <a>",
            subtitle = "Menghindari jebakan <ahref=\"...\">",
            durationLabel = "3 mnt",
            conceptSummary = "Nama tag 'a' dan atribut 'href' wajib dipisahkan oleh satu spasi.",
            howSystemReadsIt = "Tanpa spasi, browser membaca nama tag sebagai 'ahref' yang tidak dikenal, sehingga tautan mati.",
            watchOutTip = "Periksa spasi tepat setelah huruf 'a'.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <ahref=\"https://example.com\">Klik Tautan</a>\n</body>\n</html>",
            hint = "Sisipkan spasi menjadi <a href=\"https://example.com\">.",
            requirements = listOf(cleanSyntax(), tagPair("a"), tagWithAttr("a", "href"))
        ),
        HtmlLesson(
            id = "lesson_023",
            number = 23,
            chapter = 3,
            title = "Buka di Tab Baru: target=\"_blank\"",
            subtitle = "Membuka link eksternal tanpa menutup halaman ini",
            durationLabel = "3 mnt",
            conceptSummary = "Tambahkan atribut target=\"_blank\" pada <a> agar tautan terbuka di tab browser baru.",
            howSystemReadsIt = "Setiap atribut dipisahkan spasi: <a href=\"...\" target=\"_blank\">.",
            watchOutTip = "Jangan menulis tanpa spasi antara kutip penutup href dan kata target.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <a href=\"https://example.com\"target=\"_blank\">Buka Tab Baru</a>\n</body>\n</html>",
            hint = "Tambahkan satu spasi di antara '\"' dan 'target'.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("a", "href"),
                tagWithAttr("a", "target", "_blank", "Atribut target=\"_blank\" aktif")
            )
        ),
        HtmlLesson(
            id = "lesson_024",
            number = 24,
            chapter = 3,
            title = "Keamanan Link rel=\"noopener\"",
            subtitle = "Melindungi tab asal saat memakai _blank",
            durationLabel = "3 mnt",
            conceptSummary = "Menambahkan rel=\"noopener\" mencegah tab baru mengakses atau memanipulasi jendela tab asal.",
            howSystemReadsIt = "Browser membaca ketiga atribut (href, target, rel) secara terpisah selama dibatasi spasi.",
            watchOutTip = "Bungkus nilai noopener dengan tanda kutip ganda.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <a href=\"https://example.com\" target=\"_blank\">Tautan Aman</a>\n</body>\n</html>",
            hint = "Tambahkan rel=\"noopener\" di dalam tag <a> sebelum '>'.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("a", "target"),
                tagWithAttr("a", "rel", "noopener", "Tambahkan atribut rel=\"noopener\"")
            )
        ),
        HtmlLesson(
            id = "lesson_025",
            number = 25,
            chapter = 3,
            title = "Tautan Email mailto:",
            subtitle = "Membuka aplikasi email dari tautan",
            durationLabel = "3 mnt",
            conceptSummary = "Awalan mailto: di dalam href membuat tombol langsung membuka aplikasi email tujuan.",
            howSystemReadsIt = "Browser mengenali protokol mailto: pada nilai href dan memanggil aplikasi email sistem.",
            watchOutTip = "Pastikan tidak ada spasi di antara mailto: dan alamat email.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <p>Hubungi kami: <a>Kirim Email</a></p>\n</body>\n</html>",
            hint = "Tambahkan href=\"mailto:halo@contoh.id\" pada tag <a>.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("a", "href", "mailto:", "Atribut href dimulai dengan mailto:")
            )
        ),
        HtmlLesson(
            id = "lesson_026",
            number = 26,
            chapter = 3,
            title = "Tautan Telepon tel:",
            subtitle = "Membuat tombol panggilan langsung di HP",
            durationLabel = "3 mnt",
            conceptSummary = "Gunakan awalan tel: di dalam href agar pengguna ponsel bisa langsung menghubungi nomor tersebut.",
            howSystemReadsIt = "Skema tel: memberi sinyal ke perangkat seluler untuk membuka dialer telepon.",
            watchOutTip = "Tulis nomor tanpa spasi berlebih atau bungkus rapat dalam tanda kutip.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <a>Telepon Layanan</a>\n</body>\n</html>",
            hint = "Tambahkan href=\"tel:+628123456789\" pada tag <a>.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("a", "href", "tel:", "Atribut href dimulai dengan tel:")
            )
        ),
        HtmlLesson(
            id = "lesson_027",
            number = 27,
            chapter = 3,
            title = "Lompat Bagian dengan Anchor #id",
            subtitle = "Navigasi cepat dalam satu halaman panjang",
            durationLabel = "4 mnt",
            conceptSummary = "Dengan memberi id=\"bawah\" pada elemen tujuan, tautan <a href=\"#bawah\"> akan menggulir halaman ke elemen tersebut.",
            howSystemReadsIt = "Tanda '#' memberi tahu browser untuk mencari elemen dengan id yang sama di halaman aktif.",
            watchOutTip = "Nama id pada elemen tujuan tidak memakai '#', hanya href yang memakai '#'.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <a href=\"#kontak\">Ke Bagian Kontak</a>\n  <h2 >Kontak Kami</h2>\n</body>\n</html>",
            hint = "Hapus spasi di <h2 > dan tambahkan id=\"kontak\" pada <h2>.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("a", "href", "#"),
                tagWithAttr("h2", "id", label = "Tag <h2> punya atribut id=\"kontak\"")
            )
        ),
        HtmlLesson(
            id = "lesson_028",
            number = 28,
            chapter = 3,
            title = "Tooltip Penjelas dengan title",
            subtitle = "Menampilkan info tambahan saat diarahkan",
            durationLabel = "3 mnt",
            conceptSummary = "Atribut title=\"...\" pada <a> memberi penjelasan singkat tentang tujuan tautan.",
            howSystemReadsIt = "Atribut title tidak menggantikan teks di dalam <a>...</a>, tetapi menjadi metadata bantu untuk pembaca layar dan desktop tooltip.",
            watchOutTip = "Wajib bungkus teks title yang berspasi dengan tanda kutip!",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <a href=\"https://example.com\" title=Kunjungi Situs Resmi>Buka Web</a>\n</body>\n</html>",
            hint = "Bungkus nilai title dengan tanda kutip: title=\"Kunjungi Situs Resmi\".",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("a", "href"),
                tagWithAttr("a", "title", label = "Atribut title dibungkus tanda kutip rapi")
            )
        ),
        HtmlLesson(
            id = "lesson_029",
            number = 29,
            chapter = 3,
            title = "Tautan Unduhan dengan download",
            subtitle = "Menandai link agar mengunduh berkas",
            durationLabel = "3 mnt",
            conceptSummary = "Atribut boolean download pada <a> memberi tahu browser agar mengunduh file alih-alih menampilkannya.",
            howSystemReadsIt = "Atribut boolean seperti download boleh ditulis tanpa '=...' atau download=\"nama.pdf\".",
            watchOutTip = "Pastikan ada spasi antara href=\"...\" dan download.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <a href=\"brosur.pdf\">Unduh Brosur</a>\n</body>\n</html>",
            hint = "Tambahkan kata 'download' di dalam pembuka <a href=\"brosur.pdf\" download>.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("a", "href"),
                regexMatch("has_download", """<a\b[^>]*\bdownload\b[^>]*>""", "Tambahkan atribut download pada <a>")
            )
        ),
        HtmlLesson(
            id = "lesson_030",
            number = 30,
            chapter = 3,
            title = "Ujian Bab 3: Menu Navigasi Mini",
            subtitle = "Menyusun 3 tautan di dalam <nav>",
            durationLabel = "4 mnt",
            conceptSummary = "Menu atas situs web umumnya membungkus beberapa tautan <a> di dalam elemen semantik <nav>.",
            howSystemReadsIt = "Pembaca layar langsung mengenali blok <nav> sebagai area navigasi utama.",
            watchOutTip = "Pastikan semua <a> memiliki href dan tertutup </a>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <nav>\n    <a href=\"#beranda\">Beranda</a>\n    <a href=\"#materi\">Materi</a>\n    <!-- Tambah 1 tautan lagi -->\n  </nav>\n</body>\n</html>",
            hint = "Tambahkan <a href=\"#kontak\">Kontak</a> sebelum </nav>.",
            requirements = listOf(
                cleanSyntax(),
                tagPair("nav"),
                tagCountAtLeast("a", 3, "Minimal 3 tautan <a> di dalam <nav>")
            )
        ),

        // ==================== BAB 4: GAMBAR, FIGUR & MEDIA (31-40) ====================
        HtmlLesson(
            id = "lesson_031",
            number = 31,
            chapter = 4,
            title = "Gambar Dasar <img>",
            subtitle = "Menampilkan gambar tanpa tag penutup",
            durationLabel = "4 mnt",
            conceptSummary = "Tag <img> memakai atribut src=\"...\" untuk sumber gambar dan alt=\"...\" untuk teks deskripsi. <img> adalah void element.",
            howSystemReadsIt = "<img> tidak punya isi teks di dalamnya sehingga tidak memakai </img>.",
            watchOutTip = "Hapus </img> dan pisahkan setiap atribut dengan spasi.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <img src=\"https://picsum.photos/320/160\"alt=\"Pemandangan\"></img>\n</body>\n</html>",
            hint = "Tambahkan spasi sebelum alt= dan hapus </img>.",
            requirements = listOf(
                cleanSyntax(),
                voidTag("img"),
                tagWithAttr("img", "src"),
                tagWithAttr("img", "alt")
            )
        ),
        HtmlLesson(
            id = "lesson_032",
            number = 32,
            chapter = 4,
            title = "Wajib Atribut alt pada <img>",
            subtitle = "Aksesibilitas & teks cadangan saat offline",
            durationLabel = "3 mnt",
            conceptSummary = "Atribut alt menjelaskan isi gambar jika gambar gagal dimuat dan dibacakan untuk pengguna tunanetra.",
            howSystemReadsIt = "Saat jaringan mati atau URL salah, browser menampilkan nilai teks alt di kotak gambar.",
            watchOutTip = "Jangan biarkan nilai alt berspasi tanpa tanda kutip!",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <img src=\"https://picsum.photos/300/150\">\n</body>\n</html>",
            hint = "Tambahkan alt=\"Foto pemandangan gunung\" di dalam tag <img>.",
            requirements = listOf(cleanSyntax(), tagWithAttr("img", "src"), tagWithAttr("img", "alt"))
        ),
        HtmlLesson(
            id = "lesson_033",
            number = 33,
            chapter = 4,
            title = "Ukuran width & height Gambar",
            subtitle = "Mencegah tata letak melompat saat loading",
            durationLabel = "3 mnt",
            conceptSummary = "Menentukan width dan height memberi tahu browser ruang yang harus disiapkan sebelum file gambar selesai diunduh.",
            howSystemReadsIt = "Nilai atribut width=\"240\" ditulis dalam angka piksel tanpa huruf 'px'.",
            watchOutTip = "Bungkus angka dengan tanda kutip dan beri spasi antar atribut.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <img src=\"https://picsum.photos/240/140\" alt=\"Sampel\">\n</body>\n</html>",
            hint = "Tambahkan width=\"240\" height=\"140\" pada tag <img>.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("img", "width"),
                tagWithAttr("img", "height")
            )
        ),
        HtmlLesson(
            id = "lesson_034",
            number = 34,
            chapter = 4,
            title = "Gambar yang Bisa Diklik",
            subtitle = "Membungkus <img> di dalam <a>",
            durationLabel = "4 mnt",
            conceptSummary = "Kamu bisa meletakkan <img> di dalam <a>...</a> agar gambar berfungsi sebagai tombol tautan.",
            howSystemReadsIt = "Karena <img> berada di dalam pohon DOM anak dari <a>, seluruh area gambar menerima ketukan link.",
            watchOutTip = "Jangan lupa menutup </a> setelah <img>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <a href=\"https://example.com\">\n    <img src=\"https://picsum.photos/280/140\" alt=\"Klik gambar ini\">\n</body>\n</html>",
            hint = "Tambahkan </a> setelah tag <img>.",
            requirements = listOf(cleanSyntax(), tagPair("a"), tagInside("a", "img"))
        ),
        HtmlLesson(
            id = "lesson_035",
            number = 35,
            chapter = 4,
            title = "Keterangan Gambar <figure> & <figcaption>",
            subtitle = "Mengikat gambar dan caption secara semantik",
            durationLabel = "4 mnt",
            conceptSummary = "Elemen <figure> membungkus gambar beserta teks penjelasannya di dalam <figcaption>.",
            howSystemReadsIt = "Sistem mengerti bahwa teks di <figcaption> adalah keterangan resmi milik gambar di dalam <figure>.",
            watchOutTip = "Letakkan <img> dan <figcaption> keduanya di dalam <figure>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <figure>\n    <img src=\"https://picsum.photos/300/150\" alt=\"Senja\">\n    <!-- Tambah <figcaption> -->\n  </figure>\n</body>\n</html>",
            hint = "Tambahkan <figcaption>Foto matahari terbenam</figcaption> sebelum </figure>.",
            requirements = listOf(
                cleanSyntax(),
                tagPair("figure"),
                tagInside("figure", "img"),
                tagInside("figure", "figcaption")
            )
        ),
        HtmlLesson(
            id = "lesson_036",
            number = 36,
            chapter = 4,
            title = "Gambar Adaptif <picture>",
            subtitle = "Menyiapkan sumber gambar cadangan",
            durationLabel = "4 mnt",
            conceptSummary = "Elemen <picture> membungkus <source> dan satu tag cadangan <img> untuk memilih gambar sesuai ukuran layar.",
            howSystemReadsIt = "Browser memeriksa <source> dari atas ke bawah, lalu memakai <img> jika tidak ada yang cocok.",
            watchOutTip = "<source> juga void element—tidak perlu </source>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <picture>\n    <source media=\"(min-width: 600px)\" srcset=\"https://picsum.photos/400/180\">\n    <!-- Wajib ada <img> cadangan di sini -->\n  </picture>\n</body>\n</html>",
            hint = "Tambahkan <img src=\"https://picsum.photos/260/140\" alt=\"Adaptif\"> sebelum </picture>.",
            requirements = listOf(cleanSyntax(), tagPair("picture"), tagInside("picture", "img"))
        ),
        HtmlLesson(
            id = "lesson_037",
            number = 37,
            chapter = 4,
            title = "Grafik Vektor <svg> Dasar",
            subtitle = "Menggambar bentuk langsung dengan kode",
            durationLabel = "4 mnt",
            conceptSummary = "HTML mendukung grafik vektor <svg> di mana kamu bisa menggambar bentuk seperti <circle> atau <rect> yang tajam di semua layar.",
            howSystemReadsIt = "Browser menghitung garis matematis di dalam <svg width=\"120\" height=\"120\"> langsung tanpa mengunduh gambar.",
            watchOutTip = "Tutup </svg> setelah elemen bentuk di dalamnya.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <svg width=\"120\" height=\"120\">\n    <circle cx=\"60\" cy=\"60\" r=\"45\" fill=\"#e85d2a\" />\n  <!-- Tutup svg di sini -->\n</body>\n</html>",
            hint = "Tambahkan </svg> sebelum </body>.",
            requirements = listOf(cleanSyntax(), tagPair("svg"), tagInside("svg", "circle"))
        ),
        HtmlLesson(
            id = "lesson_038",
            number = 38,
            chapter = 4,
            title = "Pemutar Audio <audio controls>",
            subtitle = "Menyematkan pemutar suara HTML5",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <audio controls> menampilkan tombol putar dan jeda untuk berkas suara.",
            howSystemReadsIt = "Tanpa atribut controls, pemutar audio tidak tampak di layar!",
            watchOutTip = "Sertakan teks cadangan di antara <audio> dan </audio>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <audio src=\"musik.mp3\">\n    Browser tidak mendukung audio.\n  </audio>\n</body>\n</html>",
            hint = "Tambahkan atribut controls pada tag pembuka <audio controls src=\"musik.mp3\">.",
            requirements = listOf(
                cleanSyntax(),
                tagPair("audio"),
                regexMatch("audio_controls", """<audio\b[^>]*\bcontrols\b[^>]*>""", "Tambahkan atribut controls pada <audio>")
            )
        ),
        HtmlLesson(
            id = "lesson_039",
            number = 39,
            chapter = 4,
            title = "Pemutar Video <video controls>",
            subtitle = "Menampilkan bingkai pemutar video",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <video controls width=\"300\"> menyiapkan pemutar video bawaan browser.",
            howSystemReadsIt = "Atribut width menjaga agar bingkai video pas dengan lebar layar ponsel.",
            watchOutTip = "Jangan lupa tutup </video>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <video controls width=\"280\">\n    <source src=\"klip.mp4\" type=\"video/mp4\">\n  <!-- Tutup video -->\n</body>\n</html>",
            hint = "Tambahkan </video> sebelum </body>.",
            requirements = listOf(cleanSyntax(), tagPair("video"), tagInside("video", "source"))
        ),
        HtmlLesson(
            id = "lesson_040",
            number = 40,
            chapter = 4,
            title = "Ujian Bab 4: Kartu Galeri Foto",
            subtitle = "Audit kesalahan atribut & void tag gambar",
            durationLabel = "4 mnt",
            conceptSummary = "Gabungkan <figure>, <img> tanpa penutup, atribut src & alt bertanda kutip, dan <figcaption>.",
            howSystemReadsIt = "Memastikan spasi antar atribut dan tanda kutip lengkap mencegah gambar gagal dirender.",
            watchOutTip = "Cek kutip pada src dan alt!",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <figure>\n    <img src=\"https://picsum.photos/300/160 alt=\"Galeri Kota\"></img>\n    <figcaption>Suasana Kota</figcaption>\n  </figure>\n</body>\n</html>",
            hint = "Tutup kutip setelah 160 pada src=\"...\" dan hapus </img>.",
            requirements = listOf(
                cleanSyntax(),
                tagPair("figure"),
                voidTag("img"),
                tagWithAttr("img", "src"),
                tagWithAttr("img", "alt"),
                tagInside("figure", "figcaption")
            )
        ),

        // ==================== BAB 5: DAFTAR (LIST) & NESTING (41-50) ====================
        HtmlLesson(
            id = "lesson_041",
            number = 41,
            chapter = 5,
            title = "Daftar Berpoin <ul> & <li>",
            subtitle = "Membuat poin-poin daftar acak",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <ul> (Unordered List) menampung daftar bertitik, dan setiap butirnya wajib dibungkus <li>...</li>.",
            howSystemReadsIt = "Browser otomatis memberi titik (bullet) di sebelah kiri setiap <li>.",
            watchOutTip = "Tutup setiap <li> dengan </li> sebelum item berikutnya atau </ul>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h2>Buah Favorit</h2>\n  <ul>\n    <li>Apel</li>\n    <li>Mangga\n  </ul>\n</body>\n</html>",
            hint = "Tambahkan </li> setelah 'Mangga'.",
            requirements = listOf(cleanSyntax(), tagPair("ul"), tagCountAtLeast("li", 2))
        ),
        HtmlLesson(
            id = "lesson_042",
            number = 42,
            chapter = 5,
            title = "Daftar Bernomor <ol> & <li>",
            subtitle = "Menyusun langkah berurutan 1, 2, 3",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <ol> (Ordered List) otomatis memberi nomor urut pada setiap item <li> di dalamnya.",
            howSystemReadsIt = "Kamu tidak perlu menulis angka '1.', '2.' manual—browser menghitungnya otomatis!",
            watchOutTip = "Gunakan <ol> saat urutan langkah memang penting.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h2>Cara Seduh Teh</h2>\n  <ol>\n    <li>Didihkan air</li>\n    <!-- Tambah 2 langkah <li> lagi -->\n  </ol>\n</body>\n</html>",
            hint = "Tambahkan dua baris <li>...</li> lagi di dalam <ol>.",
            requirements = listOf(cleanSyntax(), tagPair("ol"), tagCountAtLeast("li", 3))
        ),
        HtmlLesson(
            id = "lesson_043",
            number = 43,
            chapter = 5,
            title = "Huruf & Romawi: <ol type=\"A\">",
            subtitle = "Mengubah format penomoran daftar",
            durationLabel = "3 mnt",
            conceptSummary = "Atribut type pada <ol> mengubah angka 1,2,3 menjadi huruf A,B,C (type=\"A\") atau romawi (type=\"I\").",
            howSystemReadsIt = "Browser mengganti penghitung numerik menjadi abjad sesuai atribut type.",
            watchOutTip = "Bungkus nilai type dengan tanda kutip ganda.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <ol type=A>\n    <li>Pilihan Pertama</li>\n    <li>Pilihan Kedua</li>\n  </ol>\n</body>\n</html>",
            hint = "Ubah type=A menjadi type=\"A\".",
            requirements = listOf(cleanSyntax(), tagPair("ol"), tagWithAttr("ol", "type"))
        ),
        HtmlLesson(
            id = "lesson_044",
            number = 44,
            chapter = 5,
            title = "Mulai dari Angka Tertentu: start",
            subtitle = "Melanjutkan nomor daftar dengan <ol start=\"...\">",
            durationLabel = "3 mnt",
            conceptSummary = "Atribut start=\"5\" membuat daftar bernomor dimulai dari angka 5 alih-alih 1.",
            howSystemReadsIt = "Berguna ketika daftar terpecah oleh paragraf penjelasan di tengahnya.",
            watchOutTip = "Nilai start harus selalu berupa angka walaupun memakai huruf.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <ol>\n    <li>Langkah Kelima</li>\n    <li>Langkah Keenam</li>\n  </ol>\n</body>\n</html>",
            hint = "Tambahkan start=\"5\" pada tag pembuka <ol start=\"5\">.",
            requirements = listOf(cleanSyntax(), tagPair("ol"), tagWithAttr("ol", "start"))
        ),
        HtmlLesson(
            id = "lesson_045",
            number = 45,
            chapter = 5,
            title = "Urutan Hitung Mundur: reversed",
            subtitle = "Membalik penomoran peringkat",
            durationLabel = "3 mnt",
            conceptSummary = "Atribut boolean reversed membalik penomoran daftar menjadi hitung mundur (3, 2, 1).",
            howSystemReadsIt = "Browser menghitung jumlah <li> terlebih dahulu lalu memberi nomor menurun.",
            watchOutTip = "Tulis <ol reversed> dengan spasi setelah 'ol'.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h3>Hitung Mundur</h3>\n  <ol>\n    <li>Tiga</li>\n    <li>Dua</li>\n    <li>Satu</li>\n  </ol>\n</body>\n</html>",
            hint = "Ubah <ol> menjadi <ol reversed>.",
            requirements = listOf(
                cleanSyntax(),
                tagPair("ol"),
                regexMatch("ol_rev", """<ol\b[^>]*\breversed\b[^>]*>""", "Tambahkan atribut reversed pada <ol>")
            )
        ),
        HtmlLesson(
            id = "lesson_046",
            number = 46,
            chapter = 5,
            title = "Daftar Bersarang (Nested List)",
            subtitle = "Membuat sub-daftar di dalam <li>",
            durationLabel = "4 mnt",
            conceptSummary = "Sub-daftar diletakkan di dalam elemen <li> induk, tepat sebelum penutup </li>.",
            howSystemReadsIt = "Browser otomatis menggeser indentasi dan mengganti bentuk titik untuk sub-daftar.",
            watchOutTip = "Jangan menaruh <ul> baru langsung di dalam <ul> tanpa membungkusnya dalam <li>!",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <ul>\n    <li>Minuman\n      <ul>\n        <li>Kopi</li>\n        <li>Teh</li>\n      </ul>\n    <!-- Tutup li induk di sini -->\n  </ul>\n</body>\n</html>",
            hint = "Tambahkan </li> setelah </ul> sub-daftar.",
            requirements = listOf(cleanSyntax(), tagInside("li", "ul", "Letakkan sub-<ul> di dalam <li>"))
        ),
        HtmlLesson(
            id = "lesson_047",
            number = 47,
            chapter = 5,
            title = "Daftar Istilah <dl>, <dt>, <dd>",
            subtitle = "Membuat kamus istilah & definisi",
            durationLabel = "4 mnt",
            conceptSummary = "<dl> (Description List) memasangkan istilah (<dt>) dengan penjelasannya (<dd>).",
            howSystemReadsIt = "Browser menampilkan <dt> rata kiri dan <dd> sedikit menjorok ke dalam di bawahnya.",
            watchOutTip = "Pastikan <dt> dan <dd> keduanya ditutup rapi.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <dl>\n    <dt>HTML</dt>\n    <dd>Bahasa penyusun struktur halaman web.</dd>\n    <dt>Tag</dt>\n    <!-- Tambah <dd> untuk Tag -->\n  </dl>\n</body>\n</html>",
            hint = "Tambahkan <dd>Penanda elemen di dalam HTML.</dd> sebelum </dl>.",
            requirements = listOf(cleanSyntax(), tagPair("dl"), tagCountAtLeast("dt", 2), tagCountAtLeast("dd", 2))
        ),
        HtmlLesson(
            id = "lesson_048",
            number = 48,
            chapter = 5,
            title = "Daftar Menu Tautan",
            subtitle = "Menggabungkan <ul>, <li>, dan <a>",
            durationLabel = "4 mnt",
            conceptSummary = "Hampir semua menu navigasi profesional dibuat dari <ul> berisi beberapa <li><a>...</a></li>.",
            howSystemReadsIt = "Daftar terstruktur membuat pembaca layar tahu jumlah item menu secara pasti.",
            watchOutTip = "Urutan tutup: tutup </a> dulu baru </li>!",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <ul>\n    <li><a href=\"#home\">Beranda</li></a>\n    <li><a href=\"#about\">Tentang</a></li>\n  </ul>\n</body>\n</html>",
            hint = "Tukar </li></a> pada baris pertama menjadi </a></li>.",
            requirements = listOf(cleanSyntax(), tagPair("ul"), tagInside("li", "a"), tagCountAtLeast("a", 2))
        ),
        HtmlLesson(
            id = "lesson_049",
            number = 49,
            chapter = 5,
            title = "Jebakan Nesting Daftar",
            subtitle = "Memperbaiki urutan penutup tag terbalik",
            durationLabel = "3 mnt",
            conceptSummary = "HTML menggunakan aturan LIFO (Last-In, First-Out): tag paling dalam wajib ditutup paling awal.",
            howSystemReadsIt = "Jika kamu menutup </ul> sebelum </li>, pohon DOM rusak dan item terakhir bisa keluar dari daftar.",
            watchOutTip = "Periksa baris penutup dengan teliti.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <ol>\n    <li><strong>Persiapan</li></strong>\n    <li>Eksekusi</ol></li>\n</body>\n</html>",
            hint = "Perbaiki baris 1 menjadi </li> dan baris 2 tutup </li> dulu baru </ol>.",
            requirements = listOf(cleanSyntax(), tagPair("ol"), tagPair("strong"), tagCountAtLeast("li", 2))
        ),
        HtmlLesson(
            id = "lesson_050",
            number = 50,
            chapter = 5,
            title = "Ujian Bab 5: Rencana Belajar",
            subtitle = "Buat daftar target dengan sub-poin",
            durationLabel = "4 mnt",
            conceptSummary = "Susun rencana belajar berisi judul, daftar bernomor <ol>, dan minimal satu sub-daftar <ul> di dalam <li>.",
            howSystemReadsIt = "Memastikan seluruh pohon list terbuka dan tertutup seimbang.",
            watchOutTip = "Cek semua pasangan tag.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h2>Target Mingguan</h2>\n  <ol>\n    <li>Fondasi HTML\n      <ul>\n        <li>Tag dasar</li>\n      </ul>\n    </li>\n    <!-- Tambah 1 <li> lagi di ol -->\n  </ol>\n</body>\n</html>",
            hint = "Tambahkan <li>Praktik di Lab HTML</li> sebelum </ol>.",
            requirements = listOf(
                cleanSyntax(),
                tagPair("ol"),
                tagInside("li", "ul"),
                tagCountAtLeast("li", 3)
            )
        )
    )
}
