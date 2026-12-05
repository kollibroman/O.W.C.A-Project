package com.example.antyprokrastynoinator_2000.ui.theme

import android.app.Activity
import android.os.Build
import android.view.View

// Kolory aplikacji są dobrane ręcznie pod jasne tło – systemowe automatyczne przyciemnianie
// (ciemny motyw) psuje kontrast tekstu, więc je wyłączamy (dodatkowo do wpisu w themes.xml).
fun Activity.disableForceDark() {
    window.decorView.disableForceDark()
}

fun View.disableForceDark() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        isForceDarkAllowed = false
    }
}
