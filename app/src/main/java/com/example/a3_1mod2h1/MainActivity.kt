package com.example.a3_1mod2h1

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.a3_1mod2h1.databinding.ActivityMainBinding

class MainActivity :
    AppCompatActivity() {

    private lateinit var binding:
            ActivityMainBinding


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        binding =
            ActivityMainBinding
                .inflate(layoutInflater)


        setContentView(binding.root)


        if (
            savedInstanceState == null
        ) {

            supportFragmentManager
                .beginTransaction()
                .replace(
                    R.id.fragmentContainer,
                    FirstFragment()
                )
                .commit()
        }
    }
}