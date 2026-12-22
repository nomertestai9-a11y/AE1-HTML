package com.example.data.event

data class ExamBugCheck(
    val number: Int,
    val title: String,
    val passed: Boolean
)

data class ExamGradeResult(
    val checks: List<ExamBugCheck>,
    val fixedCount: Int,
    val totalBugs: Int,
    val score: Int
)

object EventExamData {

    val BAB1_BROKEN_HTML: String = """<!DOCTIPE html>
<html lng="id">
<hed>
  <meta charst="UTF-8">
  <title>Ujian AE1 HTML<title>
</hed>
<bdy>
  <!-- Header halaman utama -!>
  <h1 id=judul>Asisten Editor 1</h1>
  <h2>Profil Belajar Dasar</h1>
  <p class"intro">Selamat datang di ujian bab 1.</p>
  <p>Baris satu</br>Baris dua</p>
  </hr>
  <p>Teks <strong>penting dan <em>seru</strong></em>.</p>
  <ahref="https://youtube.com/@AsistenEditor1">Buka YouTube</a>
  <img src="logo.png">
  <p>Paragraf penutup tanpa tag tutup
  <footer class="kaki">AE1 HTML</foter>
<body>
<html>"""

    val BAB1_REFERENCE_HTML: String = """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8">
  <title>Ujian AE1 HTML</title>
</head>
<body>
  <!-- Header halaman utama -->
  <h1 id="judul">Asisten Editor 1</h1>
  <h2>Profil Belajar Dasar</h2>
  <p class="intro">Selamat datang di ujian bab 1.</p>
  <p>Baris satu<br>Baris dua</p>
  <hr>
  <p>Teks <strong>penting dan <em>seru</em></strong>.</p>
  <a href="https://youtube.com/@AsistenEditor1">Buka YouTube</a>
  <img src="logo.png" alt="Logo Asisten Editor 1">
  <p>Paragraf penutup tanpa tag tutup</p>
  <footer class="kaki">AE1 HTML</footer>
</body>
</html>"""

    fun gradeBab1Exam(rawCode: String): ExamGradeResult {
        val code = rawCode.replace("\r\n", "\n")

        val checks = listOf(
            ExamBugCheck(
                number = 1,
                title = "Deklarasi <!DOCTYPE html>",
                passed = Regex("""<!DOCTYPE\s+html>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 2,
                title = "Atribut bahasa <html lang=\"id\">",
                passed = Regex("""<html\s+[^>]*lang\s*=\s*"id"[^>]*>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 3,
                title = "Tag pembuka <head>",
                passed = Regex("""<head>""", RegexOption.IGNORE_CASE).containsMatchIn(code) &&
                    !Regex("""<hed>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 4,
                title = "Atribut <meta charset=\"UTF-8\">",
                passed = Regex("""<meta\s+[^>]*charset\s*=\s*"UTF-8"[^>]*>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 5,
                title = "Tag penutup </title>",
                passed = Regex("""<title>[^<]+</title>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 6,
                title = "Tag penutup </head>",
                passed = Regex("""</head>""", RegexOption.IGNORE_CASE).containsMatchIn(code) &&
                    !Regex("""</hed>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 7,
                title = "Tag pembuka <body>",
                passed = Regex("""<body>""", RegexOption.IGNORE_CASE).containsMatchIn(code) &&
                    !Regex("""<bdy>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 8,
                title = "Komentar HTML ditutup dengan -->",
                passed = Regex("""<!--(?:(?!-->).)*-->""", setOf(RegexOption.DOT_MATCHES_ALL)).containsMatchIn(code) &&
                    !code.contains("-!>")
            ),
            ExamBugCheck(
                number = 9,
                title = "Tanda kutip pada atribut id=\"judul\"",
                passed = Regex("""<h1\s+[^>]*id\s*=\s*"judul"[^>]*>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 10,
                title = "Pasangan tag <h2>...</h2> sesuai",
                passed = Regex("""<h2(?:\s[^>]*)?>\s*Profil Belajar Dasar\s*</h2>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 11,
                title = "Tanda '=' pada class=\"intro\"",
                passed = Regex("""<p\s+[^>]*class\s*=\s*"intro"[^>]*>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 12,
                title = "Tag pindah baris <br> benar (bukan </br>)",
                passed = Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE).containsMatchIn(code) &&
                    !Regex("""</br\s*>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 13,
                title = "Tag garis pemisah <hr> benar (bukan </hr>)",
                passed = Regex("""<hr\s*/?>""", RegexOption.IGNORE_CASE).containsMatchIn(code) &&
                    !Regex("""</hr\s*>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 14,
                title = "Urutan sarang <strong><em>...</em></strong>",
                passed = Regex("""<strong>[^<]*<em>[^<]*</em>[^<]*</strong>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 15,
                title = "Spasi tag tautan <a href=\"...\">",
                passed = Regex("""<a\s+[^>]*href\s*=\s*"https://youtube\.com/@AsistenEditor1"[^>]*>""", RegexOption.IGNORE_CASE).containsMatchIn(code) &&
                    !Regex("""<ahref=""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 16,
                title = "Atribut alt=\"...\" pada <img>",
                passed = Regex("""<img\s+[^>]*src\s*=\s*"logo\.png"[^>]*alt\s*=\s*"[^"]+"[^>]*>|<img\s+[^>]*alt\s*=\s*"[^"]+"[^>]*src\s*=\s*"logo\.png"[^>]*>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 17,
                title = "Tag penutup </p> paragraf penutup",
                passed = Regex("""<p>\s*Paragraf penutup tanpa tag tutup\s*</p>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 18,
                title = "Ejaan tag penutup </footer>",
                passed = Regex("""<footer\s+[^>]*class\s*=\s*"kaki"[^>]*>.*?</footer>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).containsMatchIn(code) &&
                    !Regex("""</foter>""", RegexOption.IGNORE_CASE).containsMatchIn(code)
            ),
            ExamBugCheck(
                number = 19,
                title = "Tag penutup </body> di akhir dokumen",
                passed = Regex("""</body>""", RegexOption.IGNORE_CASE).containsMatchIn(code) &&
                    Regex("""<body\b""", RegexOption.IGNORE_CASE).findAll(code).count() == 1
            ),
            ExamBugCheck(
                number = 20,
                title = "Tag penutup </html> di akhir dokumen",
                passed = Regex("""</html>""", RegexOption.IGNORE_CASE).containsMatchIn(code) &&
                    Regex("""<html\b""", RegexOption.IGNORE_CASE).findAll(code).count() == 1
            )
        )

        val fixed = checks.count { it.passed }
        return ExamGradeResult(
            checks = checks,
            fixedCount = fixed,
            totalBugs = TOTAL_EXAM_BUGS,
            score = fixed * 5
        )
    }
}
