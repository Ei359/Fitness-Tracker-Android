package com.example.fitlifecoach

import android.content.res.Configuration
import android.os.Bundle
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat


open class BaseActivity :
    AppCompatActivity() {


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        // Apply saved dark/light theme BEFORE
        ThemeManager.applySavedTheme(
            this
        )

        super.onCreate(
            savedInstanceState
        )

        WindowCompat
            .setDecorFitsSystemWindows(
                window,
                false
            )


        updateSystemBarAppearance()
    }


    // =====================================================
    // AUTOMATICALLY APPLIED TO EVERY ACTIVITY
    // =====================================================

    override fun setContentView(
        layoutResID: Int
    ) {

        super.setContentView(
            layoutResID
        )


        applySystemBarInsets()
    }


    // =====================================================
    // SYSTEM BAR INSETS
    // =====================================================

    private fun applySystemBarInsets() {

        val content =
            findViewById<ViewGroup>(
                android.R.id.content
            )


        val root =
            content.getChildAt(
                0
            )
                ?: return


        /*
         * Prevent old fitsSystemWindows settings from
         * adding another status-bar inset.
         */
        root.fitsSystemWindows =
            false


        val originalLeft =
            root.paddingLeft


        val originalTop =
            root.paddingTop


        val originalRight =
            root.paddingRight


        val originalBottom =
            root.paddingBottom


        val extraTopSpace =
            dp(
                8
            )


        ViewCompat
            .setOnApplyWindowInsetsListener(
                root
            ) { view, insets ->


                val systemBars =
                    insets.getInsets(
                        WindowInsetsCompat
                            .Type
                            .systemBars()
                    )


                view.setPadding(

                    originalLeft,

                    originalTop +
                            systemBars.top +
                            extraTopSpace,

                    originalRight,

                    originalBottom +
                            systemBars.bottom
                )


                updateSystemBarAppearance()


                insets
            }


        ViewCompat
            .requestApplyInsets(
                root
            )
    }


    // =====================================================
    // STATUS BAR COLORS
    // =====================================================

    private fun updateSystemBarAppearance() {

        val nightMode =
            resources
                .configuration
                .uiMode and
                    Configuration.UI_MODE_NIGHT_MASK


        val isDarkMode =
            nightMode ==
                    Configuration.UI_MODE_NIGHT_YES


        window.statusBarColor =
            ContextCompat.getColor(
                this,
                R.color.background
            )


        window.navigationBarColor =
            ContextCompat.getColor(
                this,
                R.color.card_background
            )


        val controller =
            WindowInsetsControllerCompat(
                window,
                window.decorView
            )


        // Dark icons on light background.
        controller.isAppearanceLightStatusBars =
            !isDarkMode


        controller.isAppearanceLightNavigationBars =
            !isDarkMode
    }


    // =====================================================
    // DP HELPER
    // =====================================================

    private fun dp(
        value: Int
    ): Int {

        return (
                value *
                        resources
                            .displayMetrics
                            .density
                )
            .toInt()
    }
}