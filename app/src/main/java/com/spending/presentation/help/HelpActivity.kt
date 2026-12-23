package com.spending.presentation.help

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.spending.R
import com.spending.presentation.utils.applyEdgeToEdge

class HelpActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help)
        applyEdgeToEdge()

        findViewById<MaterialButton>(R.id.back_button).setOnClickListener {
            finish()
        }
    }
}