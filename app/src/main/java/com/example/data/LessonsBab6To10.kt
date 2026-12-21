package com.example.data

import com.example.data.LessonRequirementHelpers.cleanSyntax
import com.example.data.LessonRequirementHelpers.hasDoctype
import com.example.data.LessonRequirementHelpers.regexMatch
import com.example.data.LessonRequirementHelpers.tagCountAtLeast
import com.example.data.LessonRequirementHelpers.tagInside
import com.example.data.LessonRequirementHelpers.tagPair
import com.example.data.LessonRequirementHelpers.tagWithAttr
import com.example.data.LessonRequirementHelpers.voidTag

object LessonsBab6To10 {

    val lessons: List<HtmlLesson> = listOf(
        // ==================== BAB 6: TABEL DATA TERSTRUKTUR (51-60) ====================
        HtmlLesson(
            id = "lesson_051",
            number = 51,
            chapter = 6,
            title = "Kerangka Tabel <table>, <tr>, <td>",
            subtitle = "Membuat baris dan sel tabel dasar",
            durationLabel = "4 mnt",
            conceptSummary = "Tabel HTML disusun oleh pembungkus <table>, baris <tr> (Table Row), dan sel data <td> (Table Data).",
            howSystemReadsIt = "Browser membaca tiap <tr> sebagai satu baris mendatar, lalu membagi kolom berdasarkan jumlah <td> di dalamnya.",
            watchOutTip = "Pastikan setiap <td> ditutup sebelum </tr>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <table border=\"1\">\n    <tr>\n      <td>Senin</td>\n      <td>HTML Dasar\n    </tr>\n  </table>\n</body>\n</html>",
            hint = "Tutup sel kedua dengan </td> setelah 'HTML Dasar'.",
            requirements = listOf(cleanSyntax(), tagPair("table"), tagPair("tr"), tagCountAtLeast("td", 2))
        ),
        HtmlLesson(
            id = "lesson_052",
            number = 52,
            chapter = 6,
            title = "Judul Kolom Tabel <th>",
            subtitle = "Membedakan kepala kolom dengan data isi",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <th> (Table Header) dipakai di baris pertama untuk memberi nama kolom (tebal & rata tengah otomatis).",
            howSystemReadsIt = "Pembaca layar menghubungkan isi <td> dengan nama kolom <th> di atasnya.",
            watchOutTip = "Gunakan <th> pada baris judul, bukan <td>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <table border=\"1\">\n    <tr>\n      <!-- Ubah baris ini memakai <th> -->\n      <td>Nama</td>\n      <td>Nilai</td>\n    </tr>\n    <tr>\n      <td>Budi</td>\n      <td>95</td>\n    </tr>\n  </table>\n</body>\n</html>",
            hint = "Ubah <td>Nama</td> dan <td>Nilai</td> di baris pertama menjadi <th>Nama</th> dan <th>Nilai</th>.",
            requirements = listOf(cleanSyntax(), tagPair("table"), tagCountAtLeast("th", 2), tagCountAtLeast("td", 2))
        ),
        HtmlLesson(
            id = "lesson_053",
            number = 53,
            chapter = 6,
            title = "Judul Tabel dengan <caption>",
            subtitle = "Memberi keterangan tabel yang terikat",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <caption> diletakkan tepat setelah pembuka <table> untuk memberi judul resmi tabel.",
            howSystemReadsIt = "Browser memusatkan teks <caption> tepat di atas bingkai tabel.",
            watchOutTip = "Hapus spasi berlebih di <caption >.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <table border=\"1\">\n    <caption >Jadwal Piket</caption>\n    <tr><th>Hari</th><th>Petugas</th></tr>\n    <tr><td>Selasa</td><td>Rani</td></tr>\n  </table>\n</body>\n</html>",
            hint = "Rapikan <caption > menjadi <caption>.",
            requirements = listOf(cleanSyntax(), tagInside("table", "caption"))
        ),
        HtmlLesson(
            id = "lesson_054",
            number = 54,
            chapter = 6,
            title = "Kepala & Isi: <thead> dan <tbody>",
            subtitle = "Mengelompokkan struktur tabel besar",
            durationLabel = "4 mnt",
            conceptSummary = "Gunakan <thead> untuk membungkus baris judul kolom dan <tbody> untuk membungkus baris data.",
            howSystemReadsIt = "Saat mencetak tabel panjang, browser bisa mengulang bagian <thead> di setiap halaman baru!",
            watchOutTip = "Tutup </thead> sebelum membuka <tbody>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <table border=\"1\">\n    <thead>\n      <tr><th>Menu</th><th>Harga</th></tr>\n    <!-- Tutup thead di sini -->\n    <tbody>\n      <tr><td>Bakso</td><td>15.000</td></tr>\n    </tbody>\n  </table>\n</body>\n</html>",
            hint = "Tambahkan </thead> sebelum <tbody>.",
            requirements = listOf(cleanSyntax(), tagInside("table", "thead"), tagInside("table", "tbody"))
        ),
        HtmlLesson(
            id = "lesson_055",
            number = 55,
            chapter = 6,
            title = "Ringkasan Bawah Tabel <tfoot>",
            subtitle = "Menampilkan baris total di bagian akhir",
            durationLabel = "3 mnt",
            conceptSummary = "Elemen <tfoot> menampung baris ringkasan atau jumlah total di bagian bawah tabel.",
            howSystemReadsIt = "Browser memisahkan <tfoot> sebagai penutup logis dari isi <tbody>.",
            watchOutTip = "Letakkan <tfoot> setelah <tbody> di dalam <table>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <table border=\"1\">\n    <tbody>\n      <tr><td>Buku</td><td>20.000</td></tr>\n    </tbody>\n    <!-- Tambah <tfoot> berisi baris Total -->\n  </table>\n</body>\n</html>",
            hint = "Tambahkan <tfoot><tr><td>Total</td><td>20.000</td></tr></tfoot> sebelum </table>.",
            requirements = listOf(cleanSyntax(), tagInside("table", "tbody"), tagInside("table", "tfoot"))
        ),
        HtmlLesson(
            id = "lesson_056",
            number = 56,
            chapter = 6,
            title = "Gabung Kolom: colspan=\"2\"",
            subtitle = "Melebarkan satu sel ke beberapa kolom",
            durationLabel = "4 mnt",
            conceptSummary = "Atribut colspan=\"2\" membuat satu sel <th> atau <td> melebar menempati 2 kolom sekaligus.",
            howSystemReadsIt = "Jika baris lain punya 2 kolom, sel dengan colspan=\"2\" cukup ditulis 1 kali pada barisnya.",
            watchOutTip = "Bungkus angka dengan tanda kutip ganda.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <table border=\"1\">\n    <tr><th colspan=2>Laporan Penjualan</th></tr>\n    <tr><td>Januari</td><td>50</td></tr>\n  </table>\n</body>\n</html>",
            hint = "Ubah colspan=2 menjadi colspan=\"2\".",
            requirements = listOf(cleanSyntax(), tagWithAttr("th", "colspan", label = "Atribut colspan=\"2\" valid"))
        ),
        HtmlLesson(
            id = "lesson_057",
            number = 57,
            chapter = 6,
            title = "Gabung Baris: rowspan=\"2\"",
            subtitle = "Menggabungkan sel secara vertikal",
            durationLabel = "4 mnt",
            conceptSummary = "Atribut rowspan=\"2\" membuat satu sel memanjang ke bawah melintasi 2 baris.",
            howSystemReadsIt = "Baris kedua otomatis mengurangi 1 sel karena tempatnya sudah diisi sel rowspan dari baris pertama.",
            watchOutTip = "Jangan lupa menutup tag <td> dengan </td>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <table border=\"1\">\n    <tr><td rowspan=\"2\">Pagi</td><td>Matematika</td></tr>\n    <tr><td>Bahasa Indonesia</td></tr>\n  </table>\n</body>\n</html>",
            hint = "Tambahkan satu baris lagi atau pastikan rowspan=\"2\" dan seluruh tag rapi.",
            requirements = listOf(cleanSyntax(), tagWithAttr("td", "rowspan"), tagCountAtLeast("tr", 2))
        ),
        HtmlLesson(
            id = "lesson_058",
            number = 58,
            chapter = 6,
            title = "Aksesibilitas Tabel: scope",
            subtitle = "Menentukan arah judul kolom/baris",
            durationLabel = "3 mnt",
            conceptSummary = "Atribut scope=\"col\" pada <th> menjelaskan bahwa judul itu berlaku untuk satu kolom ke bawah.",
            howSystemReadsIt = "Membantu alat bantu baca menyebutkan nama kolom sebelum membaca angka tiap sel.",
            watchOutTip = "Sisipkan spasi rapi antara 'th' dan 'scope'.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <table border=\"1\">\n    <tr>\n      <thscope=\"col\">Kota</th>\n      <th scope=\"col\">Suhu</th>\n    </tr>\n    <tr><td>Bandung</td><td>23°C</td></tr>\n  </table>\n</body>\n</html>",
            hint = "Tambahkan spasi pada <thscope=\"col\"> menjadi <th scope=\"col\">.",
            requirements = listOf(cleanSyntax(), tagWithAttr("th", "scope", "col"))
        ),
        HtmlLesson(
            id = "lesson_059",
            number = 59,
            chapter = 6,
            title = "Tabel dengan Tautan Aksi",
            subtitle = "Menaruh elemen interaktif di dalam <td>",
            durationLabel = "4 mnt",
            conceptSummary = "Di dalam sel <td> kamu boleh menaruh tag lain seperti <strong> atau <a href=\"...\">.",
            howSystemReadsIt = "Selama tag <a> dibuka dan ditutup di dalam <td>...</td>, struktur tabel tetap sah.",
            watchOutTip = "Jangan lupa atribut href pada tautan.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <table border=\"1\">\n    <tr><th>Kursus</th><th>Aksi</th></tr>\n    <tr><td>HTML</td><td><a>Buka</a></td></tr>\n  </table>\n</body>\n</html>",
            hint = "Tambahkan href=\"#html\" pada tag <a> di dalam <td>.",
            requirements = listOf(cleanSyntax(), tagInside("td", "a"), tagWithAttr("a", "href"))
        ),
        HtmlLesson(
            id = "lesson_060",
            number = 60,
            chapter = 6,
            title = "Ujian Bab 6: Audit Tabel Jadwal",
            subtitle = "Perbaiki 3 kesalahan struktur tabel",
            durationLabel = "4 mnt",
            conceptSummary = "Periksa tag pembuka/penutup <table>, <thead>, <tbody>, <tr>, dan spasi di dalam tag.",
            howSystemReadsIt = "Satu </tr> yang hilang membuat seluruh baris berikutnya bertabrakan ke kanan.",
            watchOutTip = "Cek setiap pasangan buka-tutup baris & sel.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <table border=\"1\">\n    <thead>\n      <tr><th>Hari<th>Topik</th></tr>\n    </thead>\n    <tbody>\n      <tr><td>Rabu</td><td>Tabel Data</td>\n    </tbody>\n  </table>\n</body>\n</html>",
            hint = "Tambahkan </th> setelah 'Hari' dan </tr> setelah '<td>Tabel Data</td>'.",
            requirements = listOf(cleanSyntax(), tagInside("table", "thead"), tagInside("table", "tbody"), tagCountAtLeast("tr", 2))
        ),

        // ==================== BAB 7: FORMULIR & INPUT PENGGUNA (61-70) ====================
        HtmlLesson(
            id = "lesson_061",
            number = 61,
            chapter = 7,
            title = "Kerangka Formulir <form> & <button>",
            subtitle = "Membuat area input dan tombol kirim",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <form> membungkus seluruh isian pengguna, dan <button type=\"submit\"> mengirim data tersebut.",
            howSystemReadsIt = "Saat tombol di dalam <form> ditekan, browser mengumpulkan semua input yang ada di dalamnya.",
            watchOutTip = "Jangan lupa menutup </button> dan </form>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <form>\n    <button type=\"submit\">Kirim Data\n  </form>\n</body>\n</html>",
            hint = "Tutup tombol dengan </button> sebelum </form>.",
            requirements = listOf(cleanSyntax(), tagPair("form"), tagInside("form", "button"))
        ),
        HtmlLesson(
            id = "lesson_062",
            number = 62,
            chapter = 7,
            title = "Pasangan <label> & <input>",
            subtitle = "Menghubungkan label dengan kotak isian",
            durationLabel = "4 mnt",
            conceptSummary = "Atribut for=\"nama\" pada <label> menghubungkannya dengan <input id=\"nama\"> sehingga mengetuk label langsung memfokuskan kotak input.",
            howSystemReadsIt = "<input> adalah void element (tanpa </input>), sementara <label> wajib ditutup </label>.",
            watchOutTip = "Pastikan nilai for dan id sama persis.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <form>\n    <label for=\"nama\">Nama Lengkap:</label>\n    <!-- Tambah <input id=\"nama\" type=\"text\"> -->\n  </form>\n</body>\n</html>",
            hint = "Tambahkan <input id=\"nama\" type=\"text\"> di dalam <form>.",
            requirements = listOf(
                cleanSyntax(),
                tagPair("label"),
                voidTag("input"),
                tagWithAttr("label", "for"),
                tagWithAttr("input", "id")
            )
        ),
        HtmlLesson(
            id = "lesson_063",
            number = 63,
            chapter = 7,
            title = "Input Teks & Placeholder",
            subtitle = "Memberi petunjuk bayangan di kotak ketik",
            durationLabel = "3 mnt",
            conceptSummary = "Atribut placeholder=\"...\" menampilkan teks contoh samar di dalam kotak input sebelum pengguna mengetik.",
            howSystemReadsIt = "Begitu pengguna mengetik satu huruf, placeholder otomatis hilang.",
            watchOutTip = "Bungkus teks placeholder berspasi dengan tanda kutip ganda.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <form>\n    <input type=\"text\" placeholder=\"Ketik namamu...>\n  </form>\n</body>\n</html>",
            hint = "Tutup tanda kutip ganda setelah '...' sebelum '>'.",
            requirements = listOf(cleanSyntax(), tagWithAttr("input", "type", "text"), tagWithAttr("input", "placeholder"))
        ),
        HtmlLesson(
            id = "lesson_064",
            number = 64,
            chapter = 7,
            title = "Input Email & Atribut required",
            subtitle = "Validasi format email otomatis oleh browser",
            durationLabel = "4 mnt",
            conceptSummary = "type=\"email\" memunculkan keyboard '@' di HP, dan atribut required melarang form dikirim jika masih kosong.",
            howSystemReadsIt = "Browser otomatis memeriksa apakah isi kolom mengandung tanda '@' saat form dikirim.",
            watchOutTip = "Pisahkan type=\"email\" dan required dengan spasi.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <form>\n    <label for=\"em\">Email:</label>\n    <input id=\"em\" type=\"email\">\n    <button type=\"submit\">Daftar</button>\n  </form>\n</body>\n</html>",
            hint = "Tambahkan kata 'required' pada tag <input id=\"em\" type=\"email\" required>.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("input", "type", "email"),
                regexMatch("input_req", """<input\b[^>]*\brequired\b[^>]*>""", "Tambahkan atribut required pada <input>")
            )
        ),
        HtmlLesson(
            id = "lesson_065",
            number = 65,
            chapter = 7,
            title = "Input Kata Sandi type=\"password\"",
            subtitle = "Menyembunyikan karakter sandi dengan titik",
            durationLabel = "3 mnt",
            conceptSummary = "Menggunakan type=\"password\" membuat karakter yang diketik otomatis disamarkan menjadi titik atau bintang.",
            howSystemReadsIt = "Browser menjaga privasi tampilan layar sambil tetap mengirim nilai aslinya saat submit.",
            watchOutTip = "Jangan lupa tutup tanda kutip nilai type.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <form>\n    <label for=\"pw\">Kata Sandi:</label>\n    <input id=\"pw\" type=\"text\" placeholder=\"Minimal 8 karakter\">\n  </form>\n</body>\n</html>",
            hint = "Ubah type=\"text\" menjadi type=\"password\".",
            requirements = listOf(cleanSyntax(), tagWithAttr("input", "type", "password"))
        ),
        HtmlLesson(
            id = "lesson_066",
            number = 66,
            chapter = 7,
            title = "Input Angka dengan min & max",
            subtitle = "Membatasi rentang nilai numerik",
            durationLabel = "3 mnt",
            conceptSummary = "type=\"number\" membatasi ketikan ke angka, sementara atribut min dan max menentukan batas bawah & atas.",
            howSystemReadsIt = "Di HP, browser otomatis membuka keypad angka.",
            watchOutTip = "Pastikan ada spasi di antara min=\"1\" dan max=\"10\".",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <form>\n    <label for=\"qty\">Jumlah:</label>\n    <input id=\"qty\" type=\"number\" min=\"1\"max=\"10\" value=\"1\">\n  </form>\n</body>\n</html>",
            hint = "Tambahkan spasi antara min=\"1\" dan max=\"10\".",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("input", "type", "number"),
                tagWithAttr("input", "min"),
                tagWithAttr("input", "max")
            )
        ),
        HtmlLesson(
            id = "lesson_067",
            number = 67,
            chapter = 7,
            title = "Checkbox & Radio Button",
            subtitle = "Membuat kotak centang dan pilihan tunggal",
            durationLabel = "4 mnt",
            conceptSummary = "type=\"checkbox\" untuk pilihan centang ya/tidak, sedangkan type=\"radio\" (dengan name sama) untuk memilih satu dari beberapa opsi.",
            howSystemReadsIt = "Grup radio button saling terkait jika memiliki atribut name=\"...\" yang sama.",
            watchOutTip = "Gunakan spasi rapi antar atribut pada setiap <input>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <form>\n    <label><input type=\"checkbox\"> Setuju syarat</label><br>\n    <label><input type=\"radio\" name=\"level\" value=\"dasar\"> Dasar</label>\n    <!-- Tambah 1 radio lagi dengan name=\"level\" -->\n  </form>\n</body>\n</html>",
            hint = "Tambahkan <label><input type=\"radio\" name=\"level\" value=\"lanjut\"> Lanjut</label>.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("input", "type", "checkbox"),
                tagCountAtLeast("input", 3, "Buat 1 checkbox dan minimal 2 radio button")
            )
        ),
        HtmlLesson(
            id = "lesson_068",
            number = 68,
            chapter = 7,
            title = "Kotak Pesan Panjang <textarea>",
            subtitle = "Kolom komentar multi-baris",
            durationLabel = "3 mnt",
            conceptSummary = "Berbeda dari <input>, <textarea rows=\"4\"> bukan void element—ia wajib punya penutup </textarea>!",
            howSystemReadsIt = "Apa pun yang ditulis di antara <textarea> dan </textarea> menjadi teks awal kotak.",
            watchOutTip = "Selalu tutup </textarea> agar halaman di bawahnya tidak masuk ke dalam kotak teks!",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <form>\n    <label for=\"pesan\">Pesan:</label><br>\n    <textarea id=\"pesan\" rows=\"4\" placeholder=\"Tulis pesan...\">\n    <button type=\"submit\">Kirim</button>\n  </form>\n</body>\n</html>",
            hint = "Tambahkan </textarea> setelah pembuka <textarea ...> sebelum <button>.",
            requirements = listOf(cleanSyntax(), tagPair("textarea"), tagPair("button"))
        ),
        HtmlLesson(
            id = "lesson_069",
            number = 69,
            chapter = 7,
            title = "Dropdown <select> & <option>",
            subtitle = "Membuat daftar pilihan tarik-turun",
            durationLabel = "4 mnt",
            conceptSummary = "Tag <select> membungkus daftar <option value=\"...\"> yang bisa dipilih pengguna.",
            howSystemReadsIt = "Saat diketuk, browser membuka pop-up daftar dari semua <option> di dalamnya.",
            watchOutTip = "Tutup setiap <option> dengan </option>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <form>\n    <label for=\"kota\">Kota:</label>\n    <select id=\"kota\">\n      <option value=\"jkt\">Jakarta</option>\n      <option value=\"bdg\">Bandung</option>\n      <!-- Tambah 1 <option> lagi -->\n    </select>\n  </form>\n</body>\n</html>",
            hint = "Tambahkan <option value=\"sby\">Surabaya</option> sebelum </select>.",
            requirements = listOf(cleanSyntax(), tagPair("select"), tagCountAtLeast("option", 3))
        ),
        HtmlLesson(
            id = "lesson_070",
            number = 70,
            chapter = 7,
            title = "Ujian Bab 7: <fieldset> & <legend>",
            subtitle = "Mengelompokkan form pendaftaran rapi",
            durationLabel = "4 mnt",
            conceptSummary = "<fieldset> memberi garis bingkai kelompok input, dan <legend> memberi judul bingkai tersebut.",
            howSystemReadsIt = "Screen reader membacakan judul <legend> sebelum membaca tiap input di dalam <fieldset>.",
            watchOutTip = "Letakkan <legend> di bagian paling atas di dalam <fieldset>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <form>\n    <fieldset>\n      <legend>Data Akun</legend>\n      <label for=\"u\">Username:</label>\n      <input id=\"u\" type=\"text\" required>\n      <!-- Tambah tombol submit -->\n    </fieldset>\n  </form>\n</body>\n</html>",
            hint = "Tambahkan <button type=\"submit\">Simpan</button> di dalam <fieldset>.",
            requirements = listOf(
                cleanSyntax(),
                tagInside("form", "fieldset"),
                tagInside("fieldset", "legend"),
                tagPair("button")
            )
        ),

        // ==================== BAB 8: HTML SEMANTIK & STRUKTUR MODERN (71-80) ====================
        HtmlLesson(
            id = "lesson_071",
            number = 71,
            chapter = 8,
            title = "Wadah Blok <div>",
            subtitle = "Mengelompokkan elemen untuk tata letak",
            durationLabel = "3 mnt",
            conceptSummary = "<div> (Division) adalah wadah umum berbentuk blok untuk menyatukan beberapa elemen (misal kartu atau banner).",
            howSystemReadsIt = "Setiap <div> otomatis memulai baris baru dan memenuhi lebar wadah induknya.",
            watchOutTip = "Pastikan setiap <div> punya </div> penutupnya.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <div class=\"kartu\">\n    <h2>Pengumuman</h2>\n    <p>Kelas dimulai pukul 09.00.</p>\n  <!-- Tutup div di sini -->\n</body>\n</html>",
            hint = "Tambahkan </div> sebelum </body>.",
            requirements = listOf(cleanSyntax(), tagPair("div"), tagInside("div", "h2"), tagInside("div", "p"))
        ),
        HtmlLesson(
            id = "lesson_072",
            number = 72,
            chapter = 8,
            title = "Penanda Sebaris <span>",
            subtitle = "Memberi tanda bagian kecil di dalam kalimat",
            durationLabel = "3 mnt",
            conceptSummary = "Tidak seperti <div> yang turun baris, <span> membungkus kata di dalam satu baris kalimat agar bisa diwarnai atau ditandai.",
            howSystemReadsIt = "Browser membiarkan aliran teks mengalir normal di kiri dan kanan <span>.",
            watchOutTip = "Tutup </span> sebelum </p>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <p>Status server: <span class=\"ok\">Aktif</p></span>\n</body>\n</html>",
            hint = "Tukar urutan penutup menjadi </span></p>.",
            requirements = listOf(cleanSyntax(), tagInside("p", "span"))
        ),
        HtmlLesson(
            id = "lesson_073",
            number = 73,
            chapter = 8,
            title = "Kepala Halaman <header>",
            subtitle = "Menandai bagian atas halaman atau artikel",
            durationLabel = "3 mnt",
            conceptSummary = "Elemen semantik <header> berisi judul situs, logo, atau menu navigasi pembuka.",
            howSystemReadsIt = "Lebih bermakna daripada sekadar <div class=\"header\"> karena sistem langsung tahu ini area pembuka.",
            watchOutTip = "Jangan tertukar dengan <head>—<header> berada di dalam <body> dan tampil di layar!",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <title>Beranda</title>\n</head>\n<body>\n  <!-- Tambah <header> berisi <h1> -->\n</body>\n</html>",
            hint = "Tambahkan <header><h1>Portal Belajar</h1></header> di dalam <body>.",
            requirements = listOf(cleanSyntax(), tagInside("body", "header"), tagInside("header", "h1"))
        ),
        HtmlLesson(
            id = "lesson_074",
            number = 74,
            chapter = 8,
            title = "Area Navigasi <nav>",
            subtitle = "Menyatukan tautan menu utama",
            durationLabel = "3 mnt",
            conceptSummary = "Elemen <nav> membungkus blok tautan navigasi utama situs agar mudah dilewati atau ditemukan oleh teknologi bantu.",
            howSystemReadsIt = "Browser menandai <nav> sebagai landmark navigasi.",
            watchOutTip = "Pastikan tidak menulis < nav> dengan spasi.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  < nav>\n    <a href=\"#home\">Home</a> |\n    <a href=\"#blog\">Blog</a>\n  </nav>\n</body>\n</html>",
            hint = "Hapus spasi di '< nav>' menjadi '<nav>'.",
            requirements = listOf(cleanSyntax(), tagPair("nav"), tagCountAtLeast("a", 2))
        ),
        HtmlLesson(
            id = "lesson_075",
            number = 75,
            chapter = 8,
            title = "Konten Utama <main>",
            subtitle = "Menandai inti utama halaman",
            durationLabel = "3 mnt",
            conceptSummary = "Satu halaman sebaiknya memiliki satu tag <main> yang membungkus isi paling penting (bukan header/footer).",
            howSystemReadsIt = "Tombol 'Skip to main content' di pembaca layar langsung melompat ke tag <main>.",
            watchOutTip = "Letakkan <main> di dalam <body>, di antara <header> dan <footer>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <header><h1>Situsku</h1></header>\n  <!-- Bungkus <p> di bawah dengan <main> -->\n  <p>Ini adalah konten inti halaman.</p>\n</body>\n</html>",
            hint = "Bungkus <p>...</p> dengan <main>...</main>.",
            requirements = listOf(cleanSyntax(), tagPair("main"), tagInside("main", "p"))
        ),
        HtmlLesson(
            id = "lesson_076",
            number = 76,
            chapter = 8,
            title = "Bagian Topik <section>",
            subtitle = "Membagi halaman menjadi bab-bab tematik",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <section> mengelompokkan konten yang memiliki satu tema jelas, umumnya diawali judul <h2> atau <h3>.",
            howSystemReadsIt = "Membuat struktur dokumen terbagi rapi per topik.",
            watchOutTip = "Sertakan judul di dalam setiap <section>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <main>\n    <section>\n      <h2>Tentang Kami</h2>\n      <p>Belajar coding jadi mudah.</p>\n    </section>\n    <!-- Tambah 1 <section> lagi -->\n  </main>\n</body>\n</html>",
            hint = "Tambahkan <section><h2>Kontak</h2><p>Email kami.</p></section> di dalam <main>.",
            requirements = listOf(cleanSyntax(), tagPair("main"), tagCountAtLeast("section", 2))
        ),
        HtmlLesson(
            id = "lesson_077",
            number = 77,
            chapter = 8,
            title = "Artikel Mandiri <article>",
            subtitle = "Konten berita, postingan blog, atau kartu produk",
            durationLabel = "3 mnt",
            conceptSummary = "<article> dipakai untuk konten mandiri yang tetap masuk akal meskipun dibagikan terpisah (seperti berita atau postingan).",
            howSystemReadsIt = "Mesin pencari dan pembaca feed mengenali <article> sebagai unit tulisan utuh.",
            watchOutTip = "Tutup </article> dengan benar.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <article>\n    <h2>Tips HTML Cepat</h2>\n    <p>Selalu periksa penutup tag.</p>\n  <!-- Tutup article -->\n</body>\n</html>",
            hint = "Tambahkan </article> sebelum </body>.",
            requirements = listOf(cleanSyntax(), tagPair("article"), tagInside("article", "h2"))
        ),
        HtmlLesson(
            id = "lesson_078",
            number = 78,
            chapter = 8,
            title = "Info Sampingan <aside>",
            subtitle = "Menampilkan catatan samping atau sidebar",
            durationLabel = "3 mnt",
            conceptSummary = "Tag <aside> menyimpan konten pelengkap yang berhubungan tidak langsung dengan isi utama, seperti kotak tips atau daftar artikel terkait.",
            howSystemReadsIt = "Sistem memahami <aside> sebagai informasi tambahan, bukan isi pokok.",
            watchOutTip = "Pisahkan isi utama di <main>/<article> dan catatan pelengkap di <aside>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <main>\n    <article><h2>Berita Utama</h2><p>Isi berita.</p></article>\n    <!-- Tambah <aside> berisi <p> -->\n  </main>\n</body>\n</html>",
            hint = "Tambahkan <aside><p>Info terkait: Jadwal rilis.</p></aside> di dalam <main>.",
            requirements = listOf(cleanSyntax(), tagPair("article"), tagPair("aside"))
        ),
        HtmlLesson(
            id = "lesson_079",
            number = 79,
            chapter = 8,
            title = "Kaki Halaman <footer>",
            subtitle = "Menutup halaman dengan hak cipta & kontak",
            durationLabel = "3 mnt",
            conceptSummary = "Elemen <footer> biasanya berisi informasi hak cipta, tahun, dan tautan pendukung di bagian paling bawah.",
            howSystemReadsIt = "Browser mengenali <footer> sebagai landmark penutup halaman.",
            watchOutTip = "Letakkan <footer> di dalam <body>, bukan di luar </html>!",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <main><p>Konten halaman.</p></main>\n</body>\n<footer><p>© 2026 KodingHTML</p></footer>\n</html>",
            hint = "Pindahkan <footer>...</footer> ke atas </body> agar berada di dalam <body>.",
            requirements = listOf(cleanSyntax(), tagInside("body", "footer"), tagInside("body", "main"))
        ),
        HtmlLesson(
            id = "lesson_080",
            number = 80,
            chapter = 8,
            title = "Ujian Bab 8: Akordeon <details> & <summary>",
            subtitle = "Membuat FAQ buka-tutup tanpa JavaScript!",
            durationLabel = "4 mnt",
            conceptSummary = "HTML modern punya tag interaktif bawaan <details> dengan judul klik di dalam <summary>.",
            howSystemReadsIt = "Saat pengguna mengetuk <summary>, browser otomatis membuka dan menutup isi <details> tanpa sebaris JavaScript pun!",
            watchOutTip = "Letakkan <summary> sebagai elemen pertama di dalam <details>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <details>\n    <summary>Kenapa tag &lt;head&gt; tidak tampil di layar?</summary>\n    <!-- Tambah <p> jawaban di sini -->\n  </details>\n</body>\n</html>",
            hint = "Tambahkan <p>Karena &lt;head&gt; berisi metadata untuk browser, bukan konten tampilan.</p> sebelum </details>.",
            requirements = listOf(
                cleanSyntax(),
                tagPair("details"),
                tagInside("details", "summary"),
                tagInside("details", "p")
            )
        ),

        // ==================== BAB 9: CSS DASAR DI DALAM <style> (81-90) ====================
        HtmlLesson(
            id = "lesson_081",
            number = 81,
            chapter = 9,
            title = "Menulis <style> di Dalam <head>",
            subtitle = "Tempat resmi CSS internal halaman",
            durationLabel = "3 mnt",
            conceptSummary = "Aturan warna dan tata letak CSS ditulis di dalam <style>...</style> yang berada di <head>.",
            howSystemReadsIt = "Jika lupa menutup </style>, seluruh tag <body> di bawahnya dianggap teks CSS dan halaman jadi kosong!",
            watchOutTip = "Selalu tutup </style> sebelum </head>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <title>Belajar Style</title>\n  <style>\n    body { background: #fff8f3; }\n  <!-- Tutup style di sini -->\n</head>\n<body>\n  <h1>Halo CSS!</h1>\n</body>\n</html>",
            hint = "Tambahkan </style> sebelum </head>.",
            requirements = listOf(cleanSyntax(), tagInside("head", "style"), tagInside("body", "h1"))
        ),
        HtmlLesson(
            id = "lesson_082",
            number = 82,
            chapter = 9,
            title = "Selektor Tag & Properti color",
            subtitle = "Mewarnai judul <h1> dan paragraf <p>",
            durationLabel = "4 mnt",
            conceptSummary = "Di dalam <style>, menulis h1 { color: #e85d2a; } akan mewarnai semua tag <h1> di <body>.",
            howSystemReadsIt = "Browser mencocokkan nama selektor CSS dengan nama tag pada pohon DOM.",
            watchOutTip = "Jangan lupa titik koma ';' di akhir setiap aturan CSS.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    h1 { color: #e85d2a; }\n    /* Tambah warna untuk p */\n  </style>\n</head>\n<body>\n  <h1>Judul Oranye</h1>\n  <p>Ubah warna paragraf ini lewat CSS.</p>\n</body>\n</html>",
            hint = "Tambahkan 'p { color: #0d9488; }' di dalam <style>.",
            requirements = listOf(
                cleanSyntax(),
                tagInside("head", "style"),
                regexMatch("css_p_color", """\bp\s*\{[^}]*color\s*:""", "Tambahkan aturan CSS 'color' untuk selektor p")
            )
        ),
        HtmlLesson(
            id = "lesson_083",
            number = 83,
            chapter = 9,
            title = "Selektor Kelas (.class)",
            subtitle = "Memberi gaya khusus ke elemen tertentu",
            durationLabel = "4 mnt",
            conceptSummary = "Di HTML tulis class=\"penting\", lalu di CSS panggil dengan awalan titik: .penting { ... }.",
            howSystemReadsIt = "Satu class bisa dipakai ulang di banyak elemen berbeda.",
            watchOutTip = "Di HTML jangan pakai titik (class=\"kartu\"), di CSS wajib pakai titik (.kartu).",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    .sorot { background: #fef3c7; padding: 10px; }\n  </style>\n</head>\n<body>\n  <p>Paragraf biasa.</p>\n  <p>Paragraf ini beri class sorot!</p>\n</body>\n</html>",
            hint = "Tambahkan class=\"sorot\" pada tag <p> kedua.",
            requirements = listOf(cleanSyntax(), tagWithAttr("p", "class", "sorot", "Beri class=\"sorot\" pada salah satu <p>"))
        ),
        HtmlLesson(
            id = "lesson_084",
            number = 84,
            chapter = 9,
            title = "Selektor Unik (#id)",
            subtitle = "Menargetkan satu elemen spesifik",
            durationLabel = "3 mnt",
            conceptSummary = "Atribut id=\"utama\" pada HTML dipanggil di CSS menggunakan tanda pagar: #utama { ... }.",
            howSystemReadsIt = "Berbeda dengan class, satu nilai id sebaiknya unik hanya dimiliki oleh satu elemen di halaman.",
            watchOutTip = "Pastikan tanda '#' hanya dipakai di CSS, tidak di atribut HTML id=\"utama\".",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    #utama { color: #0f766e; }\n  </style>\n</head>\n<body>\n  <h2>Judul Utama</h2>\n</body>\n</html>",
            hint = "Tambahkan id=\"utama\" pada tag <h2>.",
            requirements = listOf(cleanSyntax(), tagWithAttr("h2", "id", "utama", "Tambahkan id=\"utama\" pada <h2>"))
        ),
        HtmlLesson(
            id = "lesson_085",
            number = 85,
            chapter = 9,
            title = "Warna Latar & Ruang Dalam (padding)",
            subtitle = "Membuat kotak tidak mepet teks",
            durationLabel = "4 mnt",
            conceptSummary = "Properti background memberi warna latar kotak, dan padding memberi ruang napas di sebelah dalam garis kotak.",
            howSystemReadsIt = "padding: 16px menambah bantalan 16 piksel di keempat sisi dalam elemen.",
            watchOutTip = "Jangan lupa satuan 'px' setelah angka padding.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    .kotak { background: #e0f2fe; }\n  </style>\n</head>\n<body>\n  <div class=\"kotak\">Beri padding agar teks lega!</div>\n</body>\n</html>",
            hint = "Tambahkan 'padding: 16px;' di dalam aturan .kotak { ... }.",
            requirements = listOf(
                cleanSyntax(),
                regexMatch("has_padding", """padding\s*:\s*\d+""", "Tambahkan properti padding pada CSS")
            )
        ),
        HtmlLesson(
            id = "lesson_086",
            number = 86,
            chapter = 9,
            title = "Jarak Luar (margin) & Garis (border)",
            subtitle = "Memberi bingkai dan jarak antar kartu",
            durationLabel = "4 mnt",
            conceptSummary = "border menggambar garis tepi elemen, sementara margin mengatur jarak kosong di sebelah luar garis tersebut.",
            howSystemReadsIt = "Urutan model kotak CSS dari dalam ke luar: Konten -> Padding -> Border -> Margin.",
            watchOutTip = "Format singkat border: '2px solid #0d9488'.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    .box { padding: 12px; margin-bottom: 12px; }\n  </style>\n</head>\n<body>\n  <div class=\"box\">Kotak 1 (tambahkan border)</div>\n  <div class=\"box\">Kotak 2</div>\n</body>\n</html>",
            hint = "Tambahkan 'border: 2px solid #e85d2a;' di dalam .box { ... }.",
            requirements = listOf(
                cleanSyntax(),
                regexMatch("has_border", """border\s*:""", "Tambahkan properti border pada .box"),
                tagCountAtLeast("div", 2)
            )
        ),
        HtmlLesson(
            id = "lesson_087",
            number = 87,
            chapter = 9,
            title = "Sudut Membulat border-radius",
            subtitle = "Membuat tampilan kartu modern",
            durationLabel = "3 mnt",
            conceptSummary = "Properti border-radius: 14px melengkungkan sudut kotak agar terlihat halus dan modern.",
            howSystemReadsIt = "Semakin besar piksel border-radius, semakin membulat sudutnya (50% membuat lingkaran).",
            watchOutTip = "Kombinasikan dengan background atau border agar lengkungan terlihat jelas.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    .kartu { background: #1e293b; color: white; padding: 16px; }\n  </style>\n</head>\n<body>\n  <div class=\"kartu\">Sudut masih tajam—buat membulat!</div>\n</body>\n</html>",
            hint = "Tambahkan 'border-radius: 14px;' di dalam .kartu.",
            requirements = listOf(
                cleanSyntax(),
                regexMatch("has_radius", """border-radius\s*:""", "Tambahkan properti border-radius pada .kartu")
            )
        ),
        HtmlLesson(
            id = "lesson_088",
            number = 88,
            chapter = 9,
            title = "Tipografi: font-size & text-align",
            subtitle = "Mengatur ukuran teks dan perataan",
            durationLabel = "3 mnt",
            conceptSummary = "font-size mengubah besar huruf dan text-align: center memusatkan teks ke tengah wadah.",
            howSystemReadsIt = "Browser menghitung lebar kotak lalu menempatkan baris teks di tengah secara horizontal.",
            watchOutTip = "Akhiri setiap baris CSS dengan titik koma ';'.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    .judul { font-family: sans-serif; color: #e85d2a; }\n  </style>\n</head>\n<body>\n  <h1 class=\"judul\">Teks Tengah</h1>\n</body>\n</html>",
            hint = "Tambahkan 'text-align: center; font-size: 28px;' di dalam .judul.",
            requirements = listOf(
                cleanSyntax(),
                regexMatch("has_align", """text-align\s*:\s*center""", "Tambahkan text-align: center"),
                regexMatch("has_fsize", """font-size\s*:""", "Tambahkan font-size pada CSS")
            )
        ),
        HtmlLesson(
            id = "lesson_089",
            number = 89,
            chapter = 9,
            title = "Menyulap Tautan Jadi Tombol",
            subtitle = "Memakai display: inline-block pada <a>",
            durationLabel = "4 mnt",
            conceptSummary = "Tag <a> secara bawaan bersifat inline sehingga padding atas-bawah tidak penuh. Ubah dengan display: inline-block.",
            howSystemReadsIt = "inline-block membuat <a> bisa menerima padding, background, dan border-radius layaknya tombol.",
            watchOutTip = "Tambahkan text-decoration: none; untuk menghilangkan garis bawah link.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    .btn { background: #0d9488; color: white; padding: 10px 18px; border-radius: 10px; text-decoration: none; }\n  </style>\n</head>\n<body>\n  <a class=\"btn\" href=\"#mulai\">Mulai Sekarang</a>\n</body>\n</html>",
            hint = "Tambahkan 'display: inline-block;' di dalam aturan .btn { ... }.",
            requirements = listOf(
                cleanSyntax(),
                tagWithAttr("a", "class", "btn"),
                regexMatch("has_ib", """display\s*:\s*inline-block""", "Tambahkan display: inline-block pada .btn")
            )
        ),
        HtmlLesson(
            id = "lesson_090",
            number = 90,
            chapter = 9,
            title = "Ujian Bab 9: Efek Interaktif :hover",
            subtitle = "Mengubah warna tombol saat disentuh",
            durationLabel = "4 mnt",
            conceptSummary = "Menulis .btn:hover { background: ...; } memberi warna baru ketika kursor atau jari menyentuh elemen.",
            howSystemReadsIt = "Pseudo-class ':hover' aktif otomatis saat pointer berada di atas elemen.",
            watchOutTip = "Jangan beri spasi antara .btn dan :hover.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    .btn { display: inline-block; background: #e85d2a; color: white; padding: 10px 16px; border-radius: 8px; text-decoration: none; }\n    /* Tambah .btn:hover di bawah ini */\n  </style>\n</head>\n<body>\n  <a class=\"btn\" href=\"#coba\">Sentuh Saya</a>\n</body>\n</html>",
            hint = "Tambahkan '.btn:hover { background: #b93815; }' di dalam <style>.",
            requirements = listOf(
                cleanSyntax(),
                regexMatch("has_hover", """\.btn:hover\s*\{""", "Tambahkan selektor .btn:hover di dalam <style>")
            )
        ),

        // ==================== BAB 10: PROYEK MINI & MASTER DEBUGGING (91-100) ====================
        HtmlLesson(
            id = "lesson_091",
            number = 91,
            chapter = 10,
            title = "Sejajar dengan Flexbox",
            subtitle = "Menyusun kartu berdampingan memakai display: flex",
            durationLabel = "4 mnt",
            conceptSummary = "Memberi display: flex; gap: 10px; pada wadah <div> langsung menyusun elemen-elemen di dalamnya sejajar ke samping.",
            howSystemReadsIt = "Flexbox mengatur anak langsung dari wadah flex secara horizontal otomatis.",
            watchOutTip = "Pastikan wadah luar memiliki minimal 2 elemen anak di dalamnya.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    .baris { gap: 10px; }\n    .item { background: #e2e8f0; padding: 12px; border-radius: 8px; flex: 1; }\n  </style>\n</head>\n<body>\n  <div class=\"baris\">\n    <div class=\"item\">Kolom A</div>\n    <div class=\"item\">Kolom B</div>\n  </div>\n</body>\n</html>",
            hint = "Tambahkan 'display: flex;' di dalam aturan .baris { ... }.",
            requirements = listOf(
                cleanSyntax(),
                regexMatch("has_flex", """display\s*:\s*flex""", "Tambahkan display: flex pada .baris"),
                tagCountAtLeast("div", 3)
            )
        ),
        HtmlLesson(
            id = "lesson_092",
            number = 92,
            chapter = 10,
            title = "Proyek Mini: Kartu Profil Bio",
            subtitle = "Gabungkan gambar, judul, deskripsi, dan tombol",
            durationLabel = "5 mnt",
            conceptSummary = "Bangun kartu profil lengkap dengan foto <img>, nama <h1>, bio <p>, dan tombol tautan <a> di dalam <div class=\"kartu\">.",
            howSystemReadsIt = "Setiap elemen tampil rapi di dalam satu wadah terstruktur.",
            watchOutTip = "Periksa atribut src & alt pada <img> serta href pada <a>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    body { font-family: sans-serif; padding: 16px; background: #f8fafc; }\n    .kartu { background: white; padding: 16px; border-radius: 14px; border: 1px solid #cbd5e1; }\n  </style>\n</head>\n<body>\n  <div class=\"kartu\">\n    <img src=\"https://picsum.photos/100/100\" alt=\"Avatar\">\n    <h1>Nama Kamu</h1>\n    <!-- Tambah <p> bio dan <a href=\"...\"> -->\n  </div>\n</body>\n</html>",
            hint = "Tambahkan <p>Belajar Web HTML</p> dan <a href=\"#follow\">Ikuti</a> di dalam .kartu.",
            requirements = listOf(
                cleanSyntax(),
                tagInside("div", "img"),
                tagInside("div", "h1"),
                tagInside("div", "p"),
                tagInside("div", "a")
            )
        ),
        HtmlLesson(
            id = "lesson_093",
            number = 93,
            chapter = 10,
            title = "Proyek Mini: Kartu Produk",
            subtitle = "Menampilkan harga coret, harga promo & tombol beli",
            durationLabel = "5 mnt",
            conceptSummary = "Gabungkan <article>, <img>, <h2>, harga coret <del>, harga baru <strong>, dan tombol <a>.",
            howSystemReadsIt = "Menggunakan tag semantik dan pemformatan teks membuat kartu mudah dibaca mesin pencari.",
            watchOutTip = "Jangan lupa penutup </article> dan </img> tidak dipakai.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <article>\n    <img src=\"https://picsum.photos/280/140\" alt=\"Produk\">\n    <h2>Headphone Studio</h2>\n    <p><del>Rp 500.000</del> <strong>Rp 349.000</strong></p>\n    <!-- Tambah tautan Beli Sekarang -->\n  </article>\n</body>\n</html>",
            hint = "Tambahkan <a href=\"#beli\">Beli Sekarang</a> sebelum </article>.",
            requirements = listOf(
                cleanSyntax(),
                tagPair("article"),
                tagInside("article", "del"),
                tagInside("article", "strong"),
                tagInside("article", "a")
            )
        ),
        HtmlLesson(
            id = "lesson_094",
            number = 94,
            chapter = 10,
            title = "Proyek Mini: Bar Navigasi Atas",
            subtitle = "Membuat header situs dengan menu sejajar",
            durationLabel = "4 mnt",
            conceptSummary = "Susun <header> berisi judul brand <strong> dan <nav> berisi minimal 3 tautan <a> yang sejajar.",
            howSystemReadsIt = "display: flex pada <header> membuat brand di kiri dan menu di kanan.",
            watchOutTip = "Periksa spasi antar atribut href.",
            starterCode = "<!DOCTYPE html>\n<html>\n<head>\n  <style>\n    header { display: flex; justify-content: space-between; align-items: center; background: #0f172a; color: white; padding: 12px; border-radius: 10px; }\n    nav a { color: #5eead4; margin-left: 10px; text-decoration: none; }\n  </style>\n</head>\n<body>\n  <header>\n    <strong>KodingKu</strong>\n    <nav>\n      <a href=\"#beranda\">Beranda</a>\n      <a href=\"#kelas\">Kelas</a>\n      <!-- Tambah 1 link lagi -->\n    </nav>\n  </header>\n</body>\n</html>",
            hint = "Tambahkan <a href=\"#kontak\">Kontak</a> di dalam <nav>.",
            requirements = listOf(cleanSyntax(), tagInside("header", "nav"), tagCountAtLeast("a", 3))
        ),
        HtmlLesson(
            id = "lesson_095",
            number = 95,
            chapter = 10,
            title = "Proyek Mini: Formulir Kontak",
            subtitle = "Form bergaya dengan label, input, dan textarea",
            durationLabel = "5 mnt",
            conceptSummary = "Buat form kontak lengkap berisi input email, kotak pesan <textarea>, dan tombol kirim.",
            howSystemReadsIt = "Setiap elemen terhubung lewat atribut for/id dan dibungkus rapi dalam <form>.",
            watchOutTip = "Jangan lupa tutup </textarea> dan </form>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h2>Hubungi Kami</h2>\n  <form>\n    <label for=\"email\">Email:</label><br>\n    <input id=\"email\" type=\"email\" required><br><br>\n    <label for=\"msg\">Pesan:</label><br>\n    <textarea id=\"msg\" rows=\"3\"></textarea><br>\n    <!-- Tambah tombol Kirim -->\n  </form>\n</body>\n</html>",
            hint = "Tambahkan <button type=\"submit\">Kirim Pesan</button> sebelum </form>.",
            requirements = listOf(
                cleanSyntax(),
                tagInside("form", "input"),
                tagInside("form", "textarea"),
                tagInside("form", "button")
            )
        ),
        HtmlLesson(
            id = "lesson_096",
            number = 96,
            chapter = 10,
            title = "Proyek Mini: Artikel Blog",
            subtitle = "Menyusun berita dengan gambar, kutipan, & daftar",
            durationLabel = "5 mnt",
            conceptSummary = "Gabungkan <article>, <h1>, <figure>, <p>, <blockquote>, dan <ul> menjadi satu halaman bacaan.",
            howSystemReadsIt = "Kombinasi elemen teks dan media memberi pengalaman membaca yang kaya.",
            watchOutTip = "Pastikan tidak ada </img> atau tag yang tertinggal.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <article>\n    <h1>Mengapa Belajar HTML?</h1>\n    <p>HTML adalah fondasi dari semua situs web.</p>\n    <blockquote>Setiap halaman hebat dimulai dari struktur rapi.</blockquote>\n    <!-- Tambah daftar <ul> berisi 2 <li> -->\n  </article>\n</body>\n</html>",
            hint = "Tambahkan <ul><li>Mudah dipelajari</li><li>Dipakai semua browser</li></ul> sebelum </article>.",
            requirements = listOf(
                cleanSyntax(),
                tagPair("article"),
                tagInside("article", "blockquote"),
                tagInside("article", "ul"),
                tagCountAtLeast("li", 2)
            )
        ),
        HtmlLesson(
            id = "lesson_097",
            number = 97,
            chapter = 10,
            title = "Master Debug #1: Badai Spasi",
            subtitle = "Basmi seluruh kesalahan spasi tag & atribut",
            durationLabel = "4 mnt",
            conceptSummary = "Tantangan perbaikan: dokumen ini penuh dengan spasi nyasar di < head>, </body >, <ahref=..., dan antar atribut.",
            howSystemReadsIt = "Setiap kesalahan spasi mengacaukan mode tokenizer browser!",
            watchOutTip = "Coba temukan sendiri atau lihat rincian di panel Cek.",
            starterCode = "<!DOCTYPE html>\n<html>\n< head>\n  <title>Debug Spasi</title>\n</head >\n<body>\n  < h1>Audit Spasi</h1>\n  <ahref=\"https://example.com\"target=\"_blank\">Tautan</a>\n</body >\n</html>",
            hint = "Hapus spasi di < head>, </head >, < h1>, </body >, dan beri spasi di <a href=...\" target=...",
            requirements = listOf(cleanSyntax(), tagInside("head", "title"), tagInside("body", "h1"), tagInside("body", "a"))
        ),
        HtmlLesson(
            id = "lesson_098",
            number = 98,
            chapter = 10,
            title = "Master Debug #2: Kutip & Kurung",
            subtitle = "Perbaiki tanda kutip dan kurung sudut yang hilang",
            durationLabel = "4 mnt",
            conceptSummary = "Tantangan perbaikan: beberapa atribut kehilangan kutip penutup dan satu tag kehilangan '<' atau '>'.",
            howSystemReadsIt = "Satu tanda kutip yang lupa ditutup bisa menelan kode di baris berikutnya.",
            watchOutTip = "Periksa warna penyorotan sintaks di editor untuk melihat kutip yang belum tertutup!",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h2>Galeri Debug</h2>\n  <p class=\"lead>Paragraf pembuka yang kutipnya hilang.</p>\n  <a href=\"https://example.com>Link Rusak</a>\n  <img src=\"https://picsum.photos/240/120\" alt=\"Foto\">\n</body>\n</html>",
            hint = "Tutup tanda kutip pada class=\"lead\" dan href=\"https://example.com\".",
            requirements = listOf(cleanSyntax(), tagPair("p"), tagWithAttr("a", "href"), tagWithAttr("img", "alt"))
        ),
        HtmlLesson(
            id = "lesson_099",
            number = 99,
            chapter = 10,
            title = "Master Debug #3: Nesting & Penutup",
            subtitle = "Luruskan urutan buka-tutup tag yang kacau",
            durationLabel = "4 mnt",
            conceptSummary = "Tantangan perbaikan: ada tag yang lupa garis miring '/', void element yang ditutup paksa, dan urutan penutup terbalik.",
            howSystemReadsIt = "Struktur pohon DOM hanya bersih jika setiap elemen ditutup sesuai urutan LIFO.",
            watchOutTip = "Cek garis miring '/' pada penutup dan hapus </img>.",
            starterCode = "<!DOCTYPE html>\n<html>\n<body>\n  <h1>Judul Besar<h1>\n  <p><strong><em>Teks Penting</strong></em></p>\n  <ul>\n    <li>Satu</li>\n    <li>Dua\n  </ul>\n  <img src=\"https://picsum.photos/200/100\" alt=\"Tes\"></img>\n</body>\n</html>",
            hint = "Perbaiki <h1>Judul Besar</h1>, tukar </strong></em> menjadi </em></strong>, tutup </li>, dan hapus </img>.",
            requirements = listOf(cleanSyntax(), tagPair("h1"), tagPair("ul"), tagCountAtLeast("li", 2), voidTag("img"))
        ),
        HtmlLesson(
            id = "lesson_100",
            number = 100,
            chapter = 10,
            title = "Proyek Akhir #100: Portofolio Web!",
            subtitle = "Lulus 100 pelajaran dengan halaman lengkap",
            durationLabel = "6 mnt",
            conceptSummary = "Selamat tiba di pelajaran ke-100! Bangun halaman portofolio utuh dengan <!DOCTYPE html>, <head>+<style>, <header>, <main>+<section>, daftar keahlian <ul>, dan <footer>.",
            howSystemReadsIt = "Seluruh struktur HTML5, semantik, atribut, dan CSS bergabung menjadi satu halaman web profesional yang bersih.",
            watchOutTip = "Pastikan 0 kesalahan sintaks dan semua elemen semantik lengkap!",
            starterCode = "<!DOCTYPE html>\n<html lang=\"id\">\n<head>\n  <meta charset=\"UTF-8\">\n  <title>Portofolio Saya</title>\n  <style>\n    body { font-family: sans-serif; margin: 0; padding: 16px; background: #fff8f3; color: #0f172a; }\n    header { background: #0f172a; color: white; padding: 16px; border-radius: 14px; }\n    section { background: white; padding: 14px; border-radius: 12px; margin-top: 12px; }\n  </style>\n</head>\n<body>\n  <header>\n    <h1>Portofolio Web Saya</h1>\n    <p>Lulusan 100 Tantangan KodingHTML</p>\n  </header>\n  <main>\n    <section>\n      <h2>Keahlian HTML5</h2>\n      <ul>\n        <li>Struktur Semantik</li>\n        <li>Formulir & Tabel</li>\n      </ul>\n    </section>\n  </main>\n  <!-- Tambah <footer> berisi <p> dan tautan <a href=\"...\"> -->\n</body>\n</html>",
            hint = "Tambahkan <footer><p>Kontak: <a href=\"mailto:halo@contoh.id\">Email Saya</a></p></footer> sebelum </body>.",
            requirements = listOf(
                cleanSyntax(),
                hasDoctype(),
                tagInside("head", "style"),
                tagInside("body", "header"),
                tagInside("body", "main"),
                tagInside("main", "section"),
                tagInside("body", "footer"),
                tagWithAttr("a", "href")
            )
        )
    )
}
