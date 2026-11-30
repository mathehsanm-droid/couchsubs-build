// SPDX-License-Identifier: AGPL-3.0-only
package com.couchsubs.mobile.core

/**
 * Ekranda zaten Farsî olan satır (PS5'in Farsî arayüzü): hedef dil Farsiyken çevirmene gönderilmez (#289). Yazı
 * tanıma Farsî harfleri bozduğu için çeviriden sonraki "aslıyla aynı" denetimi bu satırları kaçırmıyordu. Ölçüt
 * temkinlidir: Farsî/Arapça harf ve bilinen bir Farsî sözcük birlikte bulunmalı; içinde Farsî ad geçen İngilizce
 * satır ("Price said...") çevrilir.
 */
object PersianText {
    /** Farsî/Arapça harfleri (Farsî özel harfleri پ, چ, ژ, گ, ی ile birlikte). */
    private val letters = setOf('آ', 'ا', 'ب', 'پ', 'ت', 'ث', 'ج', 'چ', 'ح', 'خ', 'د', 'ذ', 'ر', 'ز', 'ژ', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ع', 'غ', 'ف', 'ق', 'ک', 'گ', 'ل', 'م', 'ن', 'و', 'ه', 'ی', 'ئ', 'ء')

    /**
     * Farsî arayüzde sık geçen ve İngilizcede olmayan sözcükler. Ardından oyunun kendi Farsî altyazısında sık geçen
     * konuşma sözcükleri.
     */
    internal val commonWords = listOf(
        "بله", "نه", "تایید", "انصراف", "تنظیمات", "شبکه", "اینترنت", "شما", "من",
        "در", "به", "که", "از", "این", "آن", "با", "برای", "یا", "اگر", "بود", "است", "نمی", "کنم", "می", "هم", "را"
    ).map { PoolFilter.fold(it).joinToString("") }

    private val known by lazy { commonWords }

    /** Tek sözcük, Farsî harfi bozulmuş olsa da bilinen bir Farsî sözcük mü. */
    fun isKnownWord(text: String): Boolean = PoolFilter.fold(text).singleOrNull()?.let { it in known } ?: false

    /** PS5'in Farsî ana ekranı ve oyun kartı menüsünün sözcükleri. */
    internal val menuWords = listOf(
        "تنظیمات", "شبکه", "انصراف", "تایید", "بازنشانی", "بررسی", "به‌روزرسانی"
    ).map { PoolFilter.fold(it).joinToString("") }

    /** Satır denetimlerinin sözcükleri. */
    private val lineWords by lazy { known + menuWords }

    /** Satır yüksek güvenle Farsî mi: en az bir Farsî harf ve en az bir bilinen Farsî sözcük. */
    fun isSure(text: String): Boolean {
        if (text.none { it in letters }) return false
        return PoolFilter.fold(text).any { word -> lineWords.any { PoolFilter.isClose(word, it) } }
    }

    /** Yazı tanımada bozulmuş Farsî satır mı: en az iki bilinen Farsî sözcük, ve iki ya da daha çok harfli sözcüklerin en az yarısı bilinen Farsî sözcük. */
    fun isFolded(text: String): Boolean {
        val words = PoolFilter.fold(text).filter { word -> word.length >= 2 && word.any { it.isLetter() } }
        val hits = words.count { word -> lineWords.any { PoolFilter.isClose(word, it) } }
        return hits >= 2 && hits * 2 >= words.size
    }

    /** Satır Farsî mi ([isSure] ya da [isFolded]). */
    fun looksPersian(text: String): Boolean = isSure(text) || isFolded(text)
}