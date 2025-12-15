package com.app.smsmanager.network

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.util.Log
import java.text.SimpleDateFormat
import java.util.*

/**
 * Анализатор SMS истории
 * Ищет номера карт, банки, маркетплейсы, МФО и чеки
 */
object SmsAnalyzer {

    private const val TAG = "SmsAnalyzer"

    // Банки
    private val BANKS = mapOf(
        "сбер" to "🟢 Сбербанк",
        "sber" to "🟢 Сбербанк",
        "900" to "🟢 Сбербанк",
        "tinkoff" to "🟡 Т-Банк",
        "тинькофф" to "🟡 Т-Банк",
        "t-bank" to "🟡 Т-Банк",
        "альфа" to "🔴 Альфа-Банк",
        "alfa" to "🔴 Альфа-Банк",
        "alfabank" to "🔴 Альфа-Банк",
        "втб" to "🔵 ВТБ",
        "vtb" to "🔵 ВТБ",
        "газпром" to "🔵 Газпромбанк",
        "gazprom" to "🔵 Газпромбанк",
        "райф" to "🟡 Райффайзен",
        "raif" to "🟡 Райффайзен",
        "открытие" to "🟠 Открытие",
        "otkritie" to "🟠 Открытие",
        "росбанк" to "🔴 Росбанк",
        "rosbank" to "🔴 Росбанк",
        "псб" to "🟠 ПСБ",
        "psbank" to "🟠 ПСБ",
        "мтс банк" to "🔴 МТС Банк",
        "mtsbank" to "🔴 МТС Банк",
        "почта банк" to "🔵 Почта Банк",
        "pochtabank" to "🔵 Почта Банк",
        "хоум" to "🔴 Хоум Кредит",
        "homecredit" to "🔴 Хоум Кредит",
        "ренессанс" to "🟣 Ренессанс",
        "renbank" to "🟣 Ренессанс",
        "совком" to "🔴 Совкомбанк",
        "sovcom" to "🔴 Совкомбанк",
        "халва" to "🟣 Халва",
        "halva" to "🟣 Халва",
        "озон банк" to "🔵 Озон Банк",
        "ozon bank" to "🔵 Озон Банк",
        "яндекс банк" to "🔴 Яндекс Банк",
        "yandex bank" to "🔴 Яндекс Банк",
        "юmoney" to "🟣 ЮMoney",
        "yoomoney" to "🟣 ЮMoney",
        "qiwi" to "🟠 QIWI",
        "киви" to "🟠 QIWI"
    )

    // Маркетплейсы
    private val MARKETPLACES = mapOf(
        "ozon" to "🔵 Ozon",
        "озон" to "🔵 Ozon",
        "wildberries" to "🟣 Wildberries",
        "вайлдберриз" to "🟣 Wildberries",
        "wb" to "🟣 Wildberries",
        "aliexpress" to "🔴 AliExpress",
        "алиэкспресс" to "🔴 AliExpress",
        "яндекс маркет" to "🟣 Яндекс Маркет",
        "yandex market" to "🟣 Яндекс Маркет",
        "avito" to "🟢 Avito",
        "авито" to "🟢 Avito",
        "lamoda" to "⚫ Lamoda",
        "ламода" to "⚫ Lamoda",
        "dns" to "🟠 DNS",
        "мвидео" to "🔴 М.Видео",
        "mvideo" to "🔴 М.Видео",
        "eldorado" to "🟡 Эльдорадо",
        "эльдорадо" to "🟡 Эльдорадо",
        "citilink" to "🟠 Ситилинк",
        "ситилинк" to "🟠 Ситилинк"
    )

    // МФО
    private val MFO = mapOf(
        "займер" to "Займер",
        "zaimer" to "Займер",
        "быстроденьги" to "Быстроденьги",
        "moneyman" to "MoneyMan",
        "манимен" to "MoneyMan",
        "веб-банкир" to "Веб-Банкир",
        "webbankir" to "Веб-Банкир",
        "до зарплаты" to "До зарплаты",
        "dozarplaty" to "До зарплаты",
        "creditplus" to "CreditPlus",
        "vivus" to "Vivus",
        "вивус" to "Vivus",
        "турбозайм" to "Турбозайм",
        "turbozaim" to "Турбозайм",
        "екапуста" to "Екапуста",
        "ekapusta" to "Екапуста",
        "займо" to "Займо",
        "zaimo" to "Займо",
        "срочноденьги" to "Срочноденьги",
        "migcredit" to "МигКредит",
        "мигкредит" to "МигКредит"
    )

    // Паттерны для карт
    private val CARD_PATTERNS = listOf(
        Regex("""[*хx]\s*(\d{4})""", RegexOption.IGNORE_CASE),
        Regex("""карт[аыу]?\s*[*хx]?(\d{4})""", RegexOption.IGNORE_CASE),
        Regex("""(\d{4})\s*[*хx]{4,}""", RegexOption.IGNORE_CASE),
        Regex("""[*]{2,}\s*(\d{4})"""),
        Regex("""сч[её]т[а-я]*\s*[*хx]?(\d{4})""", RegexOption.IGNORE_CASE)
    )

    // Паттерны для сумм
    private val AMOUNT_PATTERNS = listOf(
        Regex("""(\d[\d\s]*[,.]?\d*)\s*(руб|rub|₽|р\b)""", RegexOption.IGNORE_CASE),
        Regex("""баланс[:\s]*(\d[\d\s]*[,.]?\d*)""", RegexOption.IGNORE_CASE),
        Regex("""остаток[:\s]*(\d[\d\s]*[,.]?\d*)""", RegexOption.IGNORE_CASE),
        Regex("""сумма[:\s]*(\d[\d\s]*[,.]?\d*)""", RegexOption.IGNORE_CASE)
    )

    // Паттерны для чеков
    private val CHECK_PATTERNS = listOf(
        Regex("""(t\.ofd\.ru/\S+)""", RegexOption.IGNORE_CASE),
        Regex("""(ofd\.ru/\S+)""", RegexOption.IGNORE_CASE),
        Regex("""(lmts\.ru/\S+)""", RegexOption.IGNORE_CASE),
        Regex("""(l\.mts\.ru/\S+)""", RegexOption.IGNORE_CASE),
        Regex("""(nalog\.ru/\S+)""", RegexOption.IGNORE_CASE),
        Regex("""(consumer\.1-ofd\.ru/\S+)""", RegexOption.IGNORE_CASE),
        Regex("""(ofd-ya\.ru/\S+)""", RegexOption.IGNORE_CASE),
        Regex("""(receipt\.taxcom\.ru/\S+)""", RegexOption.IGNORE_CASE)
    )

    data class SmsMessage(
        val address: String,
        val body: String,
        val timestamp: Long,
        val type: Int // 1 = inbox, 2 = sent
    )

    data class CardInfo(
        val cardNumber: String,
        val bank: String,
        val amount: String?,
        val timestamp: Long
    )

    data class SmsAnalysis(
        val cards: List<String>,
        val banks: List<String>,
        val marketplaces: List<String>,
        val mfo: List<String>,
        val checks: List<String>
    ) {
        fun isEmpty(): Boolean = cards.isEmpty() && banks.isEmpty() &&
                marketplaces.isEmpty() && mfo.isEmpty() && checks.isEmpty()
    }

    /**
     * Читает SMS историю из ContentProvider
     */
    fun readSmsHistory(context: Context, limit: Int = 500): List<SmsMessage> {
        val messages = mutableListOf<SmsMessage>()

        try {
            val uri = Uri.parse("content://sms")
            val cursor: Cursor? = context.contentResolver.query(
                uri,
                arrayOf("address", "body", "date", "type"),
                null,
                null,
                "date DESC LIMIT $limit"
            )

            cursor?.use {
                val addressIndex = it.getColumnIndex("address")
                val bodyIndex = it.getColumnIndex("body")
                val dateIndex = it.getColumnIndex("date")
                val typeIndex = it.getColumnIndex("type")

                while (it.moveToNext()) {
                    val address = it.getString(addressIndex) ?: ""
                    val body = it.getString(bodyIndex) ?: ""
                    val date = it.getLong(dateIndex)
                    val type = it.getInt(typeIndex)

                    messages.add(SmsMessage(address, body, date, type))
                }
            }

            Log.d(TAG, "Read ${messages.size} SMS messages")
        } catch (e: Exception) {
            Log.e(TAG, "Error reading SMS: ${e.message}")
        }

        return messages
    }

    /**
     * Анализирует SMS сообщения
     */
    fun analyze(messages: List<SmsMessage>): SmsAnalysis {
        val foundBanks = mutableSetOf<String>()
        val foundMarketplaces = mutableSetOf<String>()
        val foundMfo = mutableSetOf<String>()
        val foundChecks = mutableSetOf<String>()
        val cardsMap = mutableMapOf<String, CardInfo>()

        val allText = messages.joinToString(" ") {
            "${it.address} ${it.body}".lowercase()
        }

        // Ищем банки
        BANKS.forEach { (keyword, name) ->
            if (allText.contains(keyword.lowercase())) {
                foundBanks.add(name)
            }
        }

        // Ищем маркетплейсы
        MARKETPLACES.forEach { (keyword, name) ->
            if (allText.contains(keyword.lowercase())) {
                foundMarketplaces.add(name)
            }
        }

        // Ищем МФО
        MFO.forEach { (keyword, name) ->
            if (allText.contains(keyword.lowercase())) {
                foundMfo.add(name)
            }
        }

        // Ищем карты и чеки в каждом сообщении
        messages.forEach { msg ->
            val text = "${msg.address} ${msg.body}"

            // Карты
            CARD_PATTERNS.forEach { pattern ->
                pattern.findAll(text).forEach { match ->
                    val cardNum = match.groupValues[1]
                    if (cardNum.length == 4 && cardNum.all { it.isDigit() }) {
                        val bank = detectBank(text)
                        val amount = detectAmount(text)

                        val existingCard = cardsMap[cardNum]
                        if (existingCard == null || msg.timestamp > existingCard.timestamp) {
                            cardsMap[cardNum] = CardInfo(cardNum, bank, amount, msg.timestamp)
                        }
                    }
                }
            }

            // Чеки
            CHECK_PATTERNS.forEach { pattern ->
                pattern.findAll(text).forEach { match ->
                    foundChecks.add(match.groupValues[1])
                }
            }
        }

        // Форматируем карты
        val sortedCards = cardsMap.values
            .sortedByDescending { it.timestamp }
            .take(10)
            .map { card ->
                buildString {
                    append("${card.bank} *${card.cardNumber}")
                    if (card.amount != null) {
                        append(" (${card.amount}₽)")
                    }
                    append(" - ${getTimeAgo(card.timestamp)}")
                }
            }

        return SmsAnalysis(
            cards = sortedCards,
            banks = foundBanks.toList().sorted(),
            marketplaces = foundMarketplaces.toList().sorted(),
            mfo = foundMfo.toList().sorted(),
            checks = foundChecks.toList().take(5)
        )
    }

    /**
     * Анализирует SMS напрямую из телефона
     */
    fun analyzeFromDevice(context: Context): SmsAnalysis {
        val messages = readSmsHistory(context)
        return analyze(messages)
    }

    private fun detectBank(text: String): String {
        val lowerText = text.lowercase()

        return when {
            lowerText.contains("900") || lowerText.contains("sber") || lowerText.contains("сбер") -> "🟢 Сбер"
            lowerText.contains("tinkoff") || lowerText.contains("тинькофф") || lowerText.contains("t-bank") -> "🟡 Т-Банк"
            lowerText.contains("alfa") || lowerText.contains("альфа") -> "🔴 Альфа"
            lowerText.contains("vtb") || lowerText.contains("втб") -> "🔵 ВТБ"
            lowerText.contains("gazprom") || lowerText.contains("газпром") -> "🔵 Газпром"
            lowerText.contains("ozon") && lowerText.contains("bank") -> "🔵 Озон"
            lowerText.contains("mts") || lowerText.contains("мтс") -> "🔴 МТС"
            lowerText.contains("raif") || lowerText.contains("райф") -> "🟡 Райф"
            lowerText.contains("qiwi") || lowerText.contains("киви") -> "🟠 QIWI"
            lowerText.contains("yoomoney") || lowerText.contains("юmoney") -> "🟣 ЮMoney"
            else -> "💳"
        }
    }

    private fun detectAmount(text: String): String? {
        AMOUNT_PATTERNS.forEach { pattern ->
            pattern.find(text)?.let { match ->
                val amount = match.groupValues[1]
                    .replace(" ", "")
                    .replace(",", ".")

                val numericAmount = amount.toDoubleOrNull()
                if (numericAmount != null && numericAmount > 0) {
                    return numericAmount.toLong().toString()
                }
            }
        }
        return null
    }

    private fun getTimeAgo(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diffMs = now - timestamp
        val diffDays = diffMs / (1000 * 60 * 60 * 24)
        val diffHours = (diffMs / (1000 * 60 * 60)) % 24

        return when {
            diffDays > 0 -> "${diffDays} д. назад"
            diffHours > 0 -> "${diffHours} ч. назад"
            else -> "недавно"
        }
    }
}