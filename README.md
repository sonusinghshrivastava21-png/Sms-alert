# Transactions (Android)

Reads the SMS inbox on your phone and shows only transaction messages: bank debits and
credits, UPI payments and card spends. Everything else (personal texts, OTPs, payment
requests, due-date reminders, loan offers) is left out.

At the top you see what you spent and received this month. Below is every transaction,
newest first, with the amount (red for money out, green for money in), the bank, the last
digits of the account or card, the date, and the original message.

Nothing leaves your phone. The app has no internet permission.

## Install
1. Install Android Studio (free) and open this `message-reader` folder.
2. Plug in your phone with USB debugging on (Settings > About phone > tap Build number 7 times,
   then Developer options > USB debugging).
3. Press Run. The app opens on your phone.
4. Tap Allow when it asks for SMS access.

## Limits
- Messages are recognised by wording ("debited", "credited", "spent", "Rs", "INR", "₹").
  A bank that words its alerts unusually may be missed; send an example and it can be added.
- The app reads SMS only. Transactions that arrive only by email or app notification are not included.
