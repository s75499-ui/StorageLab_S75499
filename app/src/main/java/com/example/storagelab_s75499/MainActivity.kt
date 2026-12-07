package com.example.storagelab_s75499

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75499.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        val routes = mapOf(
            b.btnTask2 to Task2Activity::class.java,
            b.btnTask3 to Task3Activity::class.java,
            b.btnTask4 to Task4Activity::class.java,
            b.btnTask5 to Task5Activity::class.java,
            b.btnTask6 to Task6Activity::class.java,
            b.btnTask7 to Task7Activity::class.java,
            b.btnTask8 to Task8Activity::class.java,
            b.btnTask9 to Task9Activity::class.java,
            b.btnTask10 to Task10Activity::class.java,
            b.btnTask11 to Task11Activity::class.java
        )

        routes.forEach { (button, target) ->
            button.setOnClickListener {
                startActivity(Intent(this, target))
            }
        }
    }
}
