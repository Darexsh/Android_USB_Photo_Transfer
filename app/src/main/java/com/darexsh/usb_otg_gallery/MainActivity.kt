package com.darexsh.usb_otg_gallery

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.darexsh.usb_otg_gallery.data.AppPreferences
import com.darexsh.usb_otg_gallery.data.withAppLanguage
import com.darexsh.usb_otg_gallery.ui.GalleryViewModel
import com.darexsh.usb_otg_gallery.ui.PhotoTransferApp

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withAppLanguage(AppPreferences(newBase).readSettings().language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GalleryViewModel = viewModel()
            PhotoTransferApp(viewModel)
        }
    }
}
