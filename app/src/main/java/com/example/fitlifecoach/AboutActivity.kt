package com.example.fitlifecoach

import android.os.Bundle
import android.widget.TextView
import com.google.android.material.appbar.MaterialToolbar


class AboutActivity :
    BaseActivity() {


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_about
        )


        findViewById<MaterialToolbar>(
            R.id.aboutToolbar
        )
            .setNavigationOnClickListener {

                finish()
            }


        val versionName =

            try {

                packageManager
                    .getPackageInfo(
                        packageName,
                        0
                    )
                    .versionName
                    ?: "1.0"

            } catch (
                _: Exception
            ) {

                "1.0"
            }


        findViewById<TextView>(
            R.id.aboutVersionText
        ).text =
            "Version $versionName"
    }
}