package com.example.fitlifecoach

import android.os.Bundle
import com.google.android.material.appbar.MaterialToolbar


class PrivacyPolicyActivity :
    BaseActivity() {


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_privacy_policy
        )


        findViewById<MaterialToolbar>(
            R.id.privacyToolbar
        )
            .setNavigationOnClickListener {

                finish()
            }
    }
}