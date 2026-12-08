package com.apurva.messagereader

data class Transaction(
    val isDebit: Boolean,
    val amount: Double,
    val account: String?,
    val sender: String,
    val date: Long,
    val body: String,
)

/** Picks bank, UPI and card transaction alerts out of SMS. Everything else returns null. */
object TransactionParser {
    private val AMOUNT = Regex("""(?:rs\.?|inr|₹)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE)
    private val DEBIT = Regex("""\b(debited|spent|withdrawn|paid|sent|purchase|dr\.?)\b""", RegexOption.IGNORE_CASE)
    private val CREDIT = Regex("""\b(credited|received|deposited|refund(?:ed)?|cr\.?)\b""", RegexOption.IGNORE_CASE)
    // OTPs, payment requests, reminders and offers mention amounts but are not transactions.
    private val SKIP = Regex(
        """\b(otp|one time password|will be debited|requested|request|due|offer|pre-?approved|loan up to|win)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val ACCOUNT = Regex(
        """(?:a/c|acct|account|card|ac)\s*(?:no\.?)?\s*(?:ending\s*(?:with)?\s*)?[x*]*\s*([0-9]{3,6})""",
        RegexOption.IGNORE_CASE,
    )
    // Bank alerts come from short codes like "VM-HDFCBK", not from personal phone numbers.
    private val PERSONAL_NUMBER = Regex("""^\+?[0-9]{10,13}$""")

    fun parse(sender: String, body: String, date: Long): Transaction? {
        if (PERSONAL_NUMBER.matches(sender.replace(" ", ""))) return null
        if (SKIP.containsMatchIn(body)) return null
        val amount = AMOUNT.find(body)?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull() ?: return null
        val debit = DEBIT.find(body)
        val credit = CREDIT.find(body)
        if (debit == null && credit == null) return null
        val isDebit = debit != null && (credit == null || debit.range.first < credit.range.first)
        val account = ACCOUNT.find(body)?.groupValues?.get(1)
        return Transaction(isDebit, amount, account, sender, date, body)
    }
}
