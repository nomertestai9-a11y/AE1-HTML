package com.example.engine

object HtmlAnalyzer {

    val VOID_ELEMENTS = setOf(
        "area", "base", "br", "col", "embed", "hr", "img",
        "input", "link", "meta", "param", "source", "track", "wbr"
    )

    val HEAD_ONLY_ELEMENTS = setOf("title", "meta", "link", "base")

    val VISIBLE_BODY_ELEMENTS = setOf(
        "h1", "h2", "h3", "h4", "h5", "h6", "p", "div", "span",
        "a", "img", "ul", "ol", "li", "button", "table", "form",
        "header", "footer", "main", "section", "article", "nav"
    )

    private val KNOWN_TAGS = setOf(
        "html", "head", "body", "title", "meta", "link", "style", "script",
        "h1", "h2", "h3", "h4", "h5", "h6", "p", "br", "hr", "div", "span",
        "a", "img", "figure", "figcaption", "picture", "source", "svg", "circle", "rect",
        "audio", "video", "ul", "ol", "li", "dl", "dt", "dd",
        "strong", "b", "em", "i", "u", "mark", "del", "small", "sub", "sup", "cite", "q",
        "header", "footer", "main", "section", "article", "nav", "aside", "details", "summary",
        "table", "caption", "thead", "tbody", "tfoot", "tr", "th", "td",
        "form", "fieldset", "legend", "label", "input", "textarea", "button",
        "select", "option", "blockquote", "code", "pre"
    )

    private val KNOWN_ATTRS = setOf(
        "href", "src", "srcset", "alt", "class", "id", "style", "type", "name",
        "value", "placeholder", "target", "rel", "width", "height", "media",
        "charset", "content", "lang", "title", "action", "method", "for",
        "colspan", "rowspan", "scope", "min", "max", "rows", "start", "border",
        "controls", "reversed", "required", "download"
    )

    fun analyze(source: String): HtmlAnalysisResult {
        val issues = mutableListOf<HtmlIssue>()
        val tokens = mutableListOf<HtmlToken>()

        if (source.isBlank()) {
            return HtmlAnalysisResult(tokens = emptyList(), issues = emptyList(), domRoots = emptyList())
        }

        val lineStarts = computeLineStarts(source)
        var i = 0
        val n = source.length
        var insideRawTag: String? = null
        var issueCounter = 0

        fun nextId(prefix: String): String {
            issueCounter++
            return "${prefix}_$issueCounter"
        }

        while (i < n) {
            if (insideRawTag != null) {
                val closePattern = "</$insideRawTag"
                val closeIdx = source.indexOf(closePattern, i, ignoreCase = true)
                if (closeIdx == -1) {
                    val text = source.substring(i)
                    if (text.isNotBlank()) {
                        tokens.add(HtmlToken.Text(text.trim(), lineAt(lineStarts, i)))
                    }
                    break
                } else {
                    if (closeIdx > i) {
                        val content = source.substring(i, closeIdx)
                        if (content.isNotBlank()) {
                            tokens.add(HtmlToken.Text(content.trim(), lineAt(lineStarts, i)))
                        }
                    }
                    insideRawTag = null
                    i = closeIdx
                    continue
                }
            }

            val ch = source[i]
            if (ch == '<') {
                val line = lineAt(lineStarts, i)
                val col = columnAt(lineStarts, i)

                // HTML comment <!-- ... -->
                if (source.startsWith("<!--", i)) {
                    val endComment = source.indexOf("-->", i + 4)
                    if (endComment == -1) {
                        tokens.add(HtmlToken.BrokenTag(source.substring(i), "Komentar belum ditutup dengan -->", line))
                        issues.add(
                            HtmlIssue(
                                id = nextId("comment"),
                                line = line,
                                column = col,
                                severity = Severity.ERROR,
                                category = IssueCategory.BRACKETS,
                                title = "Komentar HTML belum ditutup",
                                explanation = "Kamu membuka komentar dengan <!-- tetapi lupa menutupnya dengan -->.",
                                howBrowserReadsIt = "Semua kode setelah <!-- akan dianggap komentar dan disembunyikan dari layar.",
                                badSnippet = source.substring(i, minOf(n, i + 28)),
                                fixedSnippet = "${source.substring(i, minOf(n, i + 20))} -->",
                                fixOperation = FixOperation.InsertAt(n, " -->")
                            )
                        )
                        break
                    } else {
                        tokens.add(HtmlToken.Comment(source.substring(i + 4, endComment).trim(), line))
                        i = endComment + 3
                        continue
                    }
                }

                // Space immediately after '<' or '</'
                if (i + 1 < n && source[i + 1].isWhitespace()) {
                    val afterWs = skipWhitespace(source, i + 1)
                    val endWord = scanTagNameEnd(source, afterWs)
                    val candidate = if (endWord > afterWs) source.substring(afterWs, endWord).lowercase() else ""
                    if (candidate in KNOWN_TAGS) {
                        val closeGt = source.indexOf('>', afterWs)
                        val rawSample = if (closeGt != -1 && closeGt - i < 40) source.substring(i, closeGt + 1) else "< $candidate..."
                        tokens.add(HtmlToken.BrokenTag(rawSample, "Ada spasi setelah '<'", line))
                        issues.add(
                            HtmlIssue(
                                id = nextId("space_open"),
                                line = line,
                                column = col,
                                severity = Severity.ERROR,
                                category = IssueCategory.SPACING,
                                title = "Spasi setelah tanda '<' pada < $candidate>",
                                explanation = "Ada spasi tepat setelah tanda '<'. Nama tag harus langsung menempel dengan '<'.",
                                howBrowserReadsIt = "Saat parser melihat '<' lalu spasi, sistem membatalkan pembacaan tag dan menganggap '< $candidate>' sebagai teks biasa di layar!",
                                badSnippet = "< $candidate>",
                                fixedSnippet = "<$candidate>",
                                fixOperation = FixOperation.ReplaceRange(i + 1, afterWs, "")
                            )
                        )
                        i = if (closeGt != -1) closeGt + 1 else endWord
                        continue
                    }
                }

                if (source.startsWith("</", i) && i + 2 < n && source[i + 2].isWhitespace()) {
                    val afterWs = skipWhitespace(source, i + 2)
                    val endWord = scanTagNameEnd(source, afterWs)
                    val candidate = if (endWord > afterWs) source.substring(afterWs, endWord).lowercase() else ""
                    if (candidate in KNOWN_TAGS) {
                        val closeGt = source.indexOf('>', afterWs)
                        tokens.add(HtmlToken.BrokenTag("</ $candidate>", "Ada spasi setelah '</'", line))
                        issues.add(
                            HtmlIssue(
                                id = nextId("space_close"),
                                line = line,
                                column = col,
                                severity = Severity.ERROR,
                                category = IssueCategory.SPACING,
                                title = "Spasi setelah '</' pada </ $candidate>",
                                explanation = "Tanda '</' tidak boleh diberi spasi sebelum nama tag '$candidate'.",
                                howBrowserReadsIt = "Browser tidak mengenali '</ $candidate>' sebagai tag penutup sehingga elemen sebelumnya tetap terbuka.",
                                badSnippet = "</ $candidate>",
                                fixedSnippet = "</$candidate>",
                                fixOperation = FixOperation.ReplaceRange(i + 2, afterWs, "")
                            )
                        )
                        i = if (closeGt != -1) closeGt + 1 else endWord
                        continue
                    }
                }

                // Scan tag up to '>' while tracking quotes
                val scan = scanUntilClosingBracket(source, i + 1)
                if (!scan.foundGt) {
                    val rawSnippet = source.substring(i, minOf(n, scan.stopOffset)).trim()
                    tokens.add(HtmlToken.BrokenTag(rawSnippet, "Kurang tanda '>' atau tanda kutip belum ditutup", line))
                    if (scan.unclosedQuoteOffset != null) {
                        val insertPos = guessQuoteCloseOffset(source, scan.unclosedQuoteOffset, scan.stopOffset)
                        issues.add(
                            HtmlIssue(
                                id = nextId("unclosed_quote"),
                                line = line,
                                column = col,
                                severity = Severity.ERROR,
                                category = IssueCategory.QUOTES,
                                title = "Tanda kutip atribut belum ditutup",
                                explanation = "Ada tanda kutip pembuka (${scan.unclosedQuoteChar}) pada atribut yang lupa ditutup.",
                                howBrowserReadsIt = "Sistem terus membaca semua kode berikutnya sebagai isi atribut sampai menemukan tanda kutip penutup—akibatnya tanda '>' dan tag di bawahnya ikut tertelan!",
                                badSnippet = rawSnippet.take(36),
                                fixedSnippet = "Tambahkan ${scan.unclosedQuoteChar} sebelum '>'",
                                fixOperation = FixOperation.InsertAt(insertPos, scan.unclosedQuoteChar.toString())
                            )
                        )
                    } else {
                        val tagNameEnd = scanTagNameEnd(source, if (source.startsWith("</", i)) i + 2 else i + 1)
                        val tagGuess = source.substring(i + 1, tagNameEnd).trimStart('/')
                        val trimmedBeforeStop = source.substring(i + 1, scan.stopOffset).trimEnd()
                        val insertPos = i + 1 + trimmedBeforeStop.length
                        issues.add(
                            HtmlIssue(
                                id = nextId("missing_gt"),
                                line = line,
                                column = col,
                                severity = Severity.ERROR,
                                category = IssueCategory.BRACKETS,
                                title = "Tag <$tagGuess belum ditutup dengan '>'",
                                explanation = "Kamu menulis pembuka '<$tagGuess' tetapi lupa menambahkan tanda '>' di akhir tag.",
                                howBrowserReadsIt = "Browser bingung kapan definisi tag berakhir, sehingga teks atau tag berikutnya rusak atau tidak dirender.",
                                badSnippet = rawSnippet.take(28),
                                fixedSnippet = "<$tagGuess>",
                                fixOperation = FixOperation.InsertAt(insertPos, ">")
                            )
                        )
                    }
                    i = maxOf(i + 1, scan.stopOffset)
                    continue
                }

                val gtIndex = scan.gtIndex
                val rawTag = source.substring(i, gtIndex + 1)
                val inner = source.substring(i + 1, gtIndex)

                // Check unclosed quote detected before '>'
                if (scan.unclosedQuoteOffset != null) {
                    tokens.add(HtmlToken.BrokenTag(rawTag, "Tanda kutip atribut belum ditutup sebelum '>'", line))
                    val insertPos = guessQuoteCloseOffset(source, scan.unclosedQuoteOffset, gtIndex)
                    issues.add(
                        HtmlIssue(
                            id = nextId("unclosed_quote_gt"),
                            line = line,
                            column = col,
                            severity = Severity.ERROR,
                            category = IssueCategory.QUOTES,
                            title = "Lupa menutup tanda kutip atribut",
                            explanation = "Tanda kutip (${scan.unclosedQuoteChar}) dibuka di dalam tag ini tapi belum ditutup sebelum tanda '>'.",
                            howBrowserReadsIt = "Parser menganggap tanda '>' masih bagian dari nilai atribut, sehingga tag tidak tertutup pada tempatnya dan tampilan halaman berantakan.",
                            badSnippet = rawTag,
                            fixedSnippet = rawTag.replaceRange(
                                insertPos - i,
                                insertPos - i,
                                scan.unclosedQuoteChar.toString()
                            ),
                            fixOperation = FixOperation.InsertAt(insertPos, scan.unclosedQuoteChar.toString())
                        )
                    )
                    i = gtIndex + 1
                    continue
                }

                // DOCTYPE
                if (inner.trimStart().startsWith("!DOCTYPE", ignoreCase = true)) {
                    tokens.add(HtmlToken.Doctype(rawTag, line))
                    i = gtIndex + 1
                    continue
                }

                // Closing tag </...>
                if (inner.startsWith("/")) {
                    val afterSlash = inner.substring(1)
                    val trimmedName = afterSlash.trim().lowercase()
                    val hasTrailingSpace = afterSlash.isNotEmpty() && afterSlash.last().isWhitespace()
                    if (hasTrailingSpace && trimmedName in KNOWN_TAGS) {
                        issues.add(
                            HtmlIssue(
                                id = nextId("close_trailing_space"),
                                line = line,
                                column = col,
                                severity = Severity.WARNING,
                                category = IssueCategory.SPACING,
                                title = "Spasi berlebih di dalam </$trimmedName >",
                                explanation = "Tag penutup </$trimmedName > sebaiknya ditulis rapat tanpa spasi sebelum '>'.",
                                howBrowserReadsIt = "Walau beberapa browser menoleransi spasi sebelum '>', kebiasaan ini tidak rapi dan berisiko salah penulisan pada tag lain.",
                                badSnippet = rawTag,
                                fixedSnippet = "</$trimmedName>",
                                fixOperation = FixOperation.ReplaceRange(i, gtIndex + 1, "</$trimmedName>")
                            )
                        )
                    }
                    tokens.add(HtmlToken.CloseTag(trimmedName, rawTag, line, i, gtIndex + 1))
                    i = gtIndex + 1
                    continue
                }

                // Opening tag <tag ...>
                val isSelfClosing = inner.trimEnd().endsWith("/")
                val cleanInner = if (isSelfClosing) inner.trimEnd().dropLast(1) else inner
                val firstSpaceIdx = cleanInner.indexOfFirst { it.isWhitespace() }
                val rawTagName = if (firstSpaceIdx == -1) cleanInner else cleanInner.substring(0, firstSpaceIdx)
                val lowerTagName = rawTagName.lowercase()
                val attrPart = if (firstSpaceIdx == -1) "" else cleanInner.substring(firstSpaceIdx)

                // Check concatenated tag+attr like <ahref="x"> or <divclass="x">
                val smashedMatch = Regex("^([a-zA-Z0-9]+?)(" + KNOWN_ATTRS.joinToString("|") + ")=").find(rawTagName)
                if (smashedMatch != null && smashedMatch.groupValues[1].lowercase() in KNOWN_TAGS) {
                    val realTag = smashedMatch.groupValues[1].lowercase()
                    val realAttr = smashedMatch.groupValues[2]
                    val splitPos = i + 1 + realTag.length
                    tokens.add(HtmlToken.BrokenTag(rawTag, "Lupa spasi antara <$realTag dan $realAttr=", line))
                    issues.add(
                        HtmlIssue(
                            id = nextId("tag_attr_space"),
                            line = line,
                            column = col,
                            severity = Severity.ERROR,
                            category = IssueCategory.SPACING,
                            title = "Lupa spasi antara tag <$realTag> dan atribut $realAttr",
                            explanation = "Nama tag '$realTag' menempel langsung dengan atribut '$realAttr='. Harus dipisahkan dengan satu spasi.",
                            howBrowserReadsIt = "Sistem mengira nama tag-nya adalah '$realTag$realAttr'—tag yang tidak pernah ada! Akibatnya elemen gagal dirender.",
                            badSnippet = rawTag,
                            fixedSnippet = rawTag.replaceFirst("<${smashedMatch.groupValues[1]}$realAttr", "<$realTag $realAttr"),
                            fixOperation = FixOperation.InsertAt(splitPos, " ")
                        )
                    )
                    i = gtIndex + 1
                    continue
                }

                // Check trailing space with no attributes: e.g. <head > or <p >
                if (firstSpaceIdx != -1 && attrPart.isBlank() && lowerTagName in KNOWN_TAGS && !isSelfClosing) {
                    issues.add(
                        HtmlIssue(
                            id = nextId("open_trailing_space"),
                            line = line,
                            column = col,
                            severity = Severity.WARNING,
                            category = IssueCategory.SPACING,
                            title = "Spasi kosong di dalam tag <$lowerTagName >",
                            explanation = "Kamu memberi spasi sebelum tanda '>' pada <$lowerTagName > padahal tidak ada atribut.",
                            howBrowserReadsIt = "Setelah nama tag '$lowerTagName', spasi memberi sinyal ke parser bahwa akan ada atribut (seperti class/id). Spasi kosong tanpa atribut membuat penulisan rawan salah baca saat kamu mengedit atribut.",
                            badSnippet = rawTag,
                            fixedSnippet = "<$lowerTagName>",
                            fixOperation = FixOperation.ReplaceRange(i, gtIndex + 1, "<$lowerTagName>")
                        )
                    )
                }

                // Check missing space between two attributes: e.g. href="x"target="_blank"
                val missingAttrSpaceRegex = Regex("""(["'])([a-zA-Z_-]+\s*=)""")
                val missingAttrSpaceMatch = missingAttrSpaceRegex.find(attrPart)
                if (missingAttrSpaceMatch != null) {
                    val matchGlobalStart = i + 1 + firstSpaceIdx + missingAttrSpaceMatch.range.first + 1
                    tokens.add(HtmlToken.BrokenTag(rawTag, "Lupa spasi antar atribut", line))
                    issues.add(
                        HtmlIssue(
                            id = nextId("between_attr_space"),
                            line = line,
                            column = col,
                            severity = Severity.ERROR,
                            category = IssueCategory.SPACING,
                            title = "Lupa spasi antar atribut di <$lowerTagName>",
                            explanation = "Setelah tanda kutip penutup, langsung ada atribut baru (${missingAttrSpaceMatch.groupValues[2]}) tanpa spasi pemisah.",
                            howBrowserReadsIt = "Parser membutuhkan spasi untuk membedakan akhir nilai atribut pertama dan awal atribut kedua.",
                            badSnippet = rawTag,
                            fixedSnippet = rawTag.replace(missingAttrSpaceMatch.value, "${missingAttrSpaceMatch.groupValues[1]} ${missingAttrSpaceMatch.groupValues[2]}"),
                            fixOperation = FixOperation.InsertAt(matchGlobalStart, " ")
                        )
                    )
                }

                // Check unquoted attribute value with equals: e.g. href=https://... or class=merah
                val unquotedAttrRegex = Regex("""\s([a-zA-Z_-]+)=([^"'\s>]+)""")
                val unquotedMatch = unquotedAttrRegex.find(attrPart)
                if (unquotedMatch != null) {
                    val attrName = unquotedMatch.groupValues[1]
                    val attrVal = unquotedMatch.groupValues[2]
                    val valStartGlobal = i + 1 + firstSpaceIdx + unquotedMatch.groups[2]!!.range.first
                    val valEndGlobal = i + 1 + firstSpaceIdx + unquotedMatch.groups[2]!!.range.last + 1
                    issues.add(
                        HtmlIssue(
                            id = nextId("unquoted_attr"),
                            line = line,
                            column = col,
                            severity = Severity.WARNING,
                            category = IssueCategory.QUOTES,
                            title = "Atribut $attrName= tanpa tanda kutip",
                            explanation = "Nilai atribut '$attrVal' pada $attrName=$attrVal sebaiknya dibungkus tanda kutip ganda (\"...\").",
                            howBrowserReadsIt = "Jika nilai atribut mengandung spasi atau karakter khusus (seperti teks alt atau URL), sistem akan memotong nilainya tepat di spasi pertama!",
                            badSnippet = "$attrName=$attrVal",
                            fixedSnippet = "$attrName=\"$attrVal\"",
                            fixOperation = FixOperation.ReplaceRange(valStartGlobal, valEndGlobal, "\"$attrVal\"")
                        )
                    )
                }

                val parsedAttrs = parseAttributes(attrPart)

                // Missing required/important attributes
                if (lowerTagName == "img") {
                    if (parsedAttrs.none { it.name.equals("src", ignoreCase = true) }) {
                        issues.add(
                            HtmlIssue(
                                id = nextId("img_src"),
                                line = line,
                                column = col,
                                severity = Severity.ERROR,
                                category = IssueCategory.ATTRIBUTES,
                                title = "Tag <img> wajib punya atribut src",
                                explanation = "Tag <img> tidak memiliki atribut src=\"...\" sehingga browser tidak tahu gambar mana yang harus ditampilkan.",
                                howBrowserReadsIt = "Tanpa src, browser hanya menampilkan ikon gambar rusak.",
                                badSnippet = rawTag,
                                fixedSnippet = "<img src=\"https://picsum.photos/320/160\" alt=\"Gambar\">",
                                fixOperation = FixOperation.InsertAt(
                                    i + 1 + rawTagName.length,
                                    " src=\"https://picsum.photos/320/160\""
                                )
                            )
                        )
                    } else if (parsedAttrs.none { it.name.equals("alt", ignoreCase = true) }) {
                        issues.add(
                            HtmlIssue(
                                id = nextId("img_alt"),
                                line = line,
                                column = col,
                                severity = Severity.TIP,
                                category = IssueCategory.ATTRIBUTES,
                                title = "Tambahkan atribut alt pada <img>",
                                explanation = "Atribut alt menjelaskan isi gambar jika gagal dimuat dan membantu pembaca layar.",
                                howBrowserReadsIt = "Jika gambar gagal dimuat, browser menampilkan teks dari atribut alt.",
                                badSnippet = rawTag,
                                fixedSnippet = rawTag.dropLast(1) + " alt=\"Deskripsi gambar\">",
                                fixOperation = FixOperation.InsertAt(gtIndex, " alt=\"Deskripsi gambar\"")
                            )
                        )
                    }
                }
                if (lowerTagName == "a" && parsedAttrs.none { it.name.equals("href", ignoreCase = true) }) {
                    issues.add(
                        HtmlIssue(
                            id = nextId("a_href"),
                            line = line,
                            column = col,
                            severity = Severity.WARNING,
                            category = IssueCategory.ATTRIBUTES,
                            title = "Tag <a> belum punya atribut href",
                            explanation = "Tag tautan <a> membutuhkan atribut href=\"...\" agar bisa diklik menuju halaman tujuan.",
                            howBrowserReadsIt = "Tanpa href, browser menganggap <a> hanya teks biasa yang tidak bisa diklik.",
                            badSnippet = rawTag,
                            fixedSnippet = "<a href=\"https://example.com\">",
                            fixOperation = FixOperation.InsertAt(i + 1 + rawTagName.length, " href=\"https://example.com\"")
                        )
                    )
                }

                if (lowerTagName.isNotBlank()) {
                    tokens.add(
                        HtmlToken.OpenTag(
                            name = lowerTagName,
                            raw = rawTag,
                            attributes = parsedAttrs,
                            selfClosing = isSelfClosing || lowerTagName in VOID_ELEMENTS,
                            line = line,
                            startOffset = i,
                            endOffset = gtIndex + 1
                        )
                    )
                    if (lowerTagName == "style" || lowerTagName == "script") {
                        insideRawTag = lowerTagName
                    }
                }
                i = gtIndex + 1
            } else {
                // Text chunk — check for stray missing '<' like `h1>Halo` or `/p>`
                val nextLt = source.indexOf('<', i)
                val endText = if (nextLt == -1) n else nextLt
                val textSlice = source.substring(i, endText)

                val missingOpenMatch = Regex("""(?m)(^|\s)(/?(${KNOWN_TAGS.joinToString("|")}))>""").find(textSlice)
                if (missingOpenMatch != null) {
                    val tagWord = missingOpenMatch.groupValues[2]
                    val matchGlobalStart = i + missingOpenMatch.groups[2]!!.range.first
                    val line = lineAt(lineStarts, matchGlobalStart)
                    val col = columnAt(lineStarts, matchGlobalStart)
                    tokens.add(HtmlToken.BrokenTag("$tagWord>", "Kurang tanda '<' di depan", line))
                    issues.add(
                        HtmlIssue(
                            id = nextId("missing_lt"),
                            line = line,
                            column = col,
                            severity = Severity.ERROR,
                            category = IssueCategory.BRACKETS,
                            title = "Lupa tanda '<' sebelum $tagWord>",
                            explanation = "Kamu menulis '$tagWord>' tanpa tanda pembuka '<' di depannya.",
                            howBrowserReadsIt = "Tanpa tanda '<', sistem tidak pernah masuk ke mode pembacaan tag dan mencetak '$tagWord>' mentah-mentah sebagai teks biasa!",
                            badSnippet = "$tagWord>",
                            fixedSnippet = "<$tagWord>",
                            fixOperation = FixOperation.InsertAt(matchGlobalStart, "<")
                        )
                    )
                } else if (textSlice.isNotBlank()) {
                    tokens.add(HtmlToken.Text(textSlice.trim(), lineAt(lineStarts, i)))
                }
                i = endText
            }
        }

        // Second pass: Tag matching, nesting, structure checks, and DOM tree building
        val stack = ArrayDeque<HtmlToken.OpenTag>()
        val openHeadingOrBlockDuplicateCheck = mutableMapOf<String, Int>()
        val domStack = ArrayDeque<MutableDomNode>()
        val roots = mutableListOf<MutableDomNode>()

        fun currentParentTag(): String? = stack.lastOrNull()?.name

        val hasHtmlTag = tokens.any { it is HtmlToken.OpenTag && it.name == "html" }
        val hasDoctype = tokens.any { it is HtmlToken.Doctype }
        if (hasHtmlTag && !hasDoctype) {
            issues.add(
                HtmlIssue(
                    id = nextId("doctype"),
                    line = 1,
                    column = 1,
                    severity = Severity.TIP,
                    category = IssueCategory.STRUCTURE,
                    title = "Tambahkan <!DOCTYPE html> di baris paling atas",
                    explanation = "Dokumen HTML modern sebaiknya diawali dengan <!DOCTYPE html>.",
                    howBrowserReadsIt = "Deklarasi ini memberi tahu browser agar merender halaman dalam mode standar HTML5, bukan mode lama (quirks mode).",
                    badSnippet = "<html>",
                    fixedSnippet = "<!DOCTYPE html>\n<html>",
                    fixOperation = FixOperation.InsertAt(0, "<!DOCTYPE html>\n")
                )
            )
        }

        for (tokenIdx in tokens.indices) {
            when (val token = tokens[tokenIdx]) {
                is HtmlToken.OpenTag -> {
                    val tag = token.name
                    val parent = currentParentTag()

                    // Structural placement checks
                    if (tag in HEAD_ONLY_ELEMENTS && parent == "body") {
                        issues.add(
                            HtmlIssue(
                                id = nextId("head_only_in_body"),
                                line = token.line,
                                column = 1,
                                severity = Severity.WARNING,
                                category = IssueCategory.STRUCTURE,
                                title = "Tag <$tag> diletakkan di dalam <body>",
                                explanation = "Tag <$tag> seharusnya berada di dalam <head>, bukan <body>.",
                                howBrowserReadsIt = "Bagian <head> bertugas menyimpan identitas & metadata halaman (seperti judul tab <title>), sedangkan <body> khusus untuk konten yang tampil di layar.",
                                badSnippet = "<body>\n  <$tag>...</$tag>\n</body>",
                                fixedSnippet = "<head>\n  <$tag>...</$tag>\n</head>"
                            )
                        )
                    }
                    if (tag in VISIBLE_BODY_ELEMENTS && parent == "head") {
                        issues.add(
                            HtmlIssue(
                                id = nextId("visible_in_head"),
                                line = token.line,
                                column = 1,
                                severity = Severity.ERROR,
                                category = IssueCategory.STRUCTURE,
                                title = "Tag tampilan <$tag> berada di dalam <head>",
                                explanation = "Konten visual seperti <$tag> harus ditulis di dalam <body>, bukan di <head>.",
                                howBrowserReadsIt = "Segala sesuatu di dalam <head> tidak dirancang tampil sebagai isi halaman utama. Letakkan konten visual di dalam <body>.",
                                badSnippet = "<head>\n  <$tag>...</$tag>\n</head>",
                                fixedSnippet = "<body>\n  <$tag>...</$tag>\n</body>"
                            )
                        )
                    }

                    // Detect likely forgotten slash on closing tag for inline/heading tags: e.g. <h1>Halo<h1>
                    if (tag in setOf("h1", "h2", "h3", "h4", "h5", "h6", "p", "title", "strong", "em", "a", "li", "button") &&
                        stack.lastOrNull()?.name == tag
                    ) {
                        val nextClosingExists = tokens.drop(tokenIdx + 1).any { it is HtmlToken.CloseTag && it.name == tag }
                        if (!nextClosingExists) {
                            issues.add(
                                HtmlIssue(
                                    id = nextId("forgot_slash"),
                                    line = token.line,
                                    column = 1,
                                    severity = Severity.ERROR,
                                    category = IssueCategory.CLOSING_TAG,
                                    title = "Lupa garis miring '/' pada penutup <$tag>",
                                    explanation = "Kamu membuka <$tag> lagi di baris ${token.line} padahal <$tag> sebelumnya belum ditutup. Kemungkinan maksudmu adalah </$tag>.",
                                    howBrowserReadsIt = "Tanpa '/', sistem menganggap kamu membuka elemen <$tag> baru lagi instead of menutupnya!",
                                    badSnippet = "<$tag>Teks<$tag>",
                                    fixedSnippet = "<$tag>Teks</$tag>",
                                    fixOperation = FixOperation.ReplaceRange(token.startOffset, token.endOffset, "</$tag>")
                                )
                            )
                        }
                    }

                    val attrsText = token.attributes.joinToString(" ") {
                        if (it.value != null) "${it.name}=\"${it.value}\"" else it.name
                    }
                    val node = MutableDomNode(tagName = tag, attrsSummary = attrsText, line = token.line)
                    if (domStack.isNotEmpty()) {
                        domStack.last().children.add(node)
                    } else {
                        roots.add(node)
                    }

                    if (!token.selfClosing && tag !in VOID_ELEMENTS) {
                        stack.addLast(token)
                        domStack.addLast(node)
                        openHeadingOrBlockDuplicateCheck[tag] = token.line
                    }
                }

                is HtmlToken.CloseTag -> {
                    val tag = token.name
                    if (tag in VOID_ELEMENTS) {
                        issues.add(
                            HtmlIssue(
                                id = nextId("void_close"),
                                line = token.line,
                                column = 1,
                                severity = Severity.WARNING,
                                category = IssueCategory.CLOSING_TAG,
                                title = "Tag <$tag> tidak perlu penutup </$tag>",
                                explanation = "<$tag> adalah void element (tag tunggal tanpa isi) sehingga tidak memakai </$tag>.",
                                howBrowserReadsIt = "Browser mengabaikan </$tag> karena elemen seperti <br>, <hr>, dan <img> sudah langsung selesai saat dibuka.",
                                badSnippet = "<$tag></$tag>",
                                fixedSnippet = "<$tag>",
                                fixOperation = FixOperation.ReplaceRange(token.startOffset, token.endOffset, "")
                            )
                        )
                        continue
                    }

                    val top = stack.lastOrNull()
                    if (top == null) {
                        issues.add(
                            HtmlIssue(
                                id = nextId("stray_close"),
                                line = token.line,
                                column = 1,
                                severity = Severity.ERROR,
                                category = IssueCategory.CLOSING_TAG,
                                title = "Tag penutup </$tag> tanpa tag pembuka",
                                explanation = "Ada </$tag> di baris ${token.line}, padahal sebelumnya tidak ada <$tag> yang terbuka.",
                                howBrowserReadsIt = "Parser menemukan penutup untuk elemen yang tidak pernah dibuka dan membuangnya.",
                                badSnippet = "</$tag>",
                                fixedSnippet = "(hapus </$tag>)",
                                fixOperation = FixOperation.ReplaceRange(token.startOffset, token.endOffset, "")
                            )
                        )
                    } else if (top.name == tag) {
                        stack.removeLast()
                        if (domStack.isNotEmpty()) domStack.removeLast()
                    } else {
                        // Check if matching opener exists deeper in stack (nesting swap / missing inner close)
                        val matchIdx = stack.indexOfLast { it.name == tag }
                        if (matchIdx == -1) {
                            issues.add(
                                HtmlIssue(
                                    id = nextId("mismatch_close"),
                                    line = token.line,
                                    column = 1,
                                    severity = Severity.ERROR,
                                    category = IssueCategory.CLOSING_TAG,
                                    title = "Tag penutup </$tag> tidak cocok dengan <${top.name}>",
                                    explanation = "Di baris ${top.line} kamu membuka <${top.name}>, tetapi menutupnya dengan </$tag> di baris ${token.line}.",
                                    howBrowserReadsIt = "Sistem mencari pasangan </${top.name}>. Karena yang muncul malah </$tag>, elemen <${top.name}> gagal ditutup dengan benar.",
                                    badSnippet = "<${top.name}>...</$tag>",
                                    fixedSnippet = "<${top.name}>...</${top.name}>",
                                    fixOperation = FixOperation.ReplaceRange(token.startOffset, token.endOffset, "</${top.name}>")
                                )
                            )
                        } else {
                            // Unclosed inner tag(s) before closing outer tag
                            val unclosedInner = stack.last()
                            domStack.lastOrNull()?.hasError = true
                            issues.add(
                                HtmlIssue(
                                    id = nextId("nesting_order"),
                                    line = token.line,
                                    column = 1,
                                    severity = Severity.ERROR,
                                    category = IssueCategory.NESTING,
                                    title = "Urutan penutup salah: <${unclosedInner.name}> belum ditutup sebelum </$tag>",
                                    explanation = "Tag <${unclosedInner.name}> (baris ${unclosedInner.line}) dibuka di dalam <$tag>, jadi harus ditutup dengan </${unclosedInner.name}> lebih dulu sebelum </$tag>.",
                                    howBrowserReadsIt = "HTML bekerja seperti kotak bersarang: kotak yang paling akhir dibuka harus ditutup paling awal (prinsip LIFO).",
                                    badSnippet = "<$tag><${unclosedInner.name}>...</$tag>",
                                    fixedSnippet = "<$tag><${unclosedInner.name}>...</${unclosedInner.name}></$tag>",
                                    fixOperation = FixOperation.InsertAt(token.startOffset, "</${unclosedInner.name}>")
                                )
                            )
                            while (stack.size > matchIdx) {
                                stack.removeLast()
                                if (domStack.isNotEmpty()) domStack.removeLast()
                            }
                        }
                    }
                }

                is HtmlToken.Text -> {
                    val parent = domStack.lastOrNull()
                    if (parent != null && parent.textPreview.isBlank()) {
                        parent.textPreview = token.content.replace("\n", " ").take(40)
                    }
                }

                is HtmlToken.BrokenTag -> {
                    domStack.lastOrNull()?.hasError = true
                }

                else -> Unit
            }
        }

        // Remaining unclosed tags at EOF
        val unclosedReversed = stack.reversed()
        for (unclosed in unclosedReversed) {
            issues.add(
                HtmlIssue(
                    id = nextId("unclosed_eof"),
                    line = unclosed.line,
                    column = 1,
                    severity = Severity.ERROR,
                    category = IssueCategory.CLOSING_TAG,
                    title = "Tag <${unclosed.name}> belum ditutup",
                    explanation = "Kamu membuka <${unclosed.name}> di baris ${unclosed.line}, tetapi lupa menulis penutupnya </${unclosed.name}>.",
                    howBrowserReadsIt = "Semua elemen di bawahnya bisa ikut terbawa masuk ke dalam <${unclosed.name}> (misal seluruh halaman jadi besar jika <h1> lupa ditutup!).",
                    badSnippet = "<${unclosed.name}>...",
                    fixedSnippet = "... </${unclosed.name}>",
                    fixOperation = FixOperation.InsertAt(source.length, "\n</${unclosed.name}>")
                )
            )
        }

        val sortedIssues = issues.sortedWith(compareBy<HtmlIssue> { it.severity.ordinal }.thenBy { it.line })
        return HtmlAnalysisResult(
            tokens = tokens,
            issues = sortedIssues,
            domRoots = roots.map { it.toImmutable() }
        )
    }

    fun applyFix(source: String, issue: HtmlIssue): String {
        val op = issue.fixOperation ?: return source
        return when (op) {
            is FixOperation.InsertAt -> {
                val safeOffset = op.offset.coerceIn(0, source.length)
                source.substring(0, safeOffset) + op.text + source.substring(safeOffset)
            }
            is FixOperation.ReplaceRange -> {
                val safeStart = op.startOffset.coerceIn(0, source.length)
                val safeEnd = op.endOffset.coerceIn(safeStart, source.length)
                source.substring(0, safeStart) + op.replacement + source.substring(safeEnd)
            }
        }
    }

    fun applyAllFixes(source: String): String {
        var current = source
        repeat(30) {
            val result = analyze(current)
            val nextFix = result.issues.firstOrNull { it.canAutoFix } ?: return current
            val updated = applyFix(current, nextFix)
            if (updated == current) return current
            current = updated
        }
        return current
    }

    private data class ScanBracketResult(
        val foundGt: Boolean,
        val gtIndex: Int,
        val stopOffset: Int,
        val unclosedQuoteOffset: Int?,
        val unclosedQuoteChar: Char?
    )

    private fun scanUntilClosingBracket(source: String, start: Int): ScanBracketResult {
        var j = start
        var activeQuote: Char? = null
        var quoteStartOffset: Int? = null
        val n = source.length

        while (j < n) {
            val c = source[j]
            if (activeQuote != null) {
                if (c == activeQuote) {
                    activeQuote = null
                    quoteStartOffset = null
                } else if (c == '>' && (j + 1 >= n || source[j + 1] == '\n' || source[j + 1] == '<' || source.indexOf(activeQuote, j + 1) == -1)) {
                    // Likely forgot closing quote right before '>'
                    return ScanBracketResult(
                        foundGt = true,
                        gtIndex = j,
                        stopOffset = j + 1,
                        unclosedQuoteOffset = quoteStartOffset,
                        unclosedQuoteChar = activeQuote
                    )
                } else if (c == '\n') {
                    return ScanBracketResult(
                        foundGt = false,
                        gtIndex = -1,
                        stopOffset = j,
                        unclosedQuoteOffset = quoteStartOffset,
                        unclosedQuoteChar = activeQuote
                    )
                }
            } else {
                if (c == '"' || c == '\'') {
                    activeQuote = c
                    quoteStartOffset = j
                } else if (c == '>') {
                    return ScanBracketResult(
                        foundGt = true,
                        gtIndex = j,
                        stopOffset = j + 1,
                        unclosedQuoteOffset = null,
                        unclosedQuoteChar = null
                    )
                } else if (c == '<') {
                    return ScanBracketResult(
                        foundGt = false,
                        gtIndex = -1,
                        stopOffset = j,
                        unclosedQuoteOffset = null,
                        unclosedQuoteChar = null
                    )
                }
            }
            j++
        }

        return ScanBracketResult(
            foundGt = false,
            gtIndex = -1,
            stopOffset = n,
            unclosedQuoteOffset = quoteStartOffset,
            unclosedQuoteChar = activeQuote
        )
    }

    private fun guessQuoteCloseOffset(source: String, quoteStartOffset: Int, limitOffset: Int): Int {
        var k = quoteStartOffset + 1
        while (k < limitOffset) {
            val c = source[k]
            if (c == '>') return k
            k++
        }
        return limitOffset
    }

    private fun parseAttributes(attrPart: String): List<HtmlAttr> {
        if (attrPart.isBlank()) return emptyList()
        val attrs = mutableListOf<HtmlAttr>()
        val regex = Regex("""([a-zA-Z_-]+)(?:\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s>]+)))?""")
        for (match in regex.findAll(attrPart)) {
            val name = match.groupValues[1]
            val value = match.groupValues[2].ifEmpty {
                match.groupValues[3].ifEmpty { match.groupValues[4].ifEmpty { null } }
            }
            attrs.add(HtmlAttr(name = name, value = value))
        }
        return attrs
    }

    private fun skipWhitespace(source: String, start: Int): Int {
        var idx = start
        while (idx < source.length && source[idx].isWhitespace()) idx++
        return idx
    }

    private fun scanTagNameEnd(source: String, start: Int): Int {
        var idx = start
        while (idx < source.length && (source[idx].isLetterOrDigit() || source[idx] == '-' || source[idx] == '_')) {
            idx++
        }
        return idx
    }

    private fun computeLineStarts(source: String): List<Int> {
        val starts = mutableListOf(0)
        for (idx in source.indices) {
            if (source[idx] == '\n') starts.add(idx + 1)
        }
        return starts
    }

    private fun lineAt(lineStarts: List<Int>, offset: Int): Int {
        var lo = 0
        var hi = lineStarts.size - 1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            if (lineStarts[mid] <= offset) lo = mid + 1 else hi = mid - 1
        }
        return hi + 1
    }

    private fun columnAt(lineStarts: List<Int>, offset: Int): Int {
        val lineIdx = lineAt(lineStarts, offset) - 1
        return offset - lineStarts[lineIdx] + 1
    }

    private class MutableDomNode(
        val tagName: String,
        val attrsSummary: String,
        var textPreview: String = "",
        val children: MutableList<MutableDomNode> = mutableListOf(),
        val line: Int,
        var hasError: Boolean = false
    ) {
        fun toImmutable(): DomNode = DomNode(
            tagName = tagName,
            attrsSummary = attrsSummary,
            textPreview = textPreview,
            children = children.map { it.toImmutable() },
            line = line,
            hasError = hasError
        )
    }
}
