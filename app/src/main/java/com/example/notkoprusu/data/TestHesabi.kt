package com.example.notkoprusu.data

import com.example.notkoprusu.BuildConfig

/**
 * YALNIZCA DEBUG derlemede (Android Studio'dan Run) kayıt denemesi için: batirayr+<etiket>@gmail.com
 * adresleri .edu.tr kuralına takılmaz. Release derlemede (Play'e giden AAB) BuildConfig.DEBUG false'tur,
 * bu istisna hiç çalışmaz. Sunucu tarafı ayrıca izinli_epostalar listesini ister.
 */
object TestHesabi {
    private val DESEN = Regex("^batirayr\\+[a-z0-9]+@gmail\\.com$")
    fun izinli(eposta: String): Boolean = BuildConfig.DEBUG && DESEN.matches(eposta.trim().lowercase())
}
