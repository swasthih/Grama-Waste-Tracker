package com.gramawaste.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.gramawaste.databinding.ActivitySplashBinding
import com.gramawaste.utils.LocaleHelper
import com.gramawaste.utils.PreferenceHelper

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // If language already selected, go straight to MainActivity
        val savedLang = PreferenceHelper.getLanguage(this)
        if (savedLang.isNotEmpty()) {
            LocaleHelper.setLocale(this, savedLang)
            startMain()
            return
        }

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEnglish.setOnClickListener {
            selectLanguage("en")
        }
        binding.btnKannada.setOnClickListener {
            selectLanguage("kn")
        }
    }

    private fun selectLanguage(lang: String) {
        PreferenceHelper.saveLanguage(this, lang)
        LocaleHelper.setLocale(this, lang)
        startMain()
    }

    private fun startMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
