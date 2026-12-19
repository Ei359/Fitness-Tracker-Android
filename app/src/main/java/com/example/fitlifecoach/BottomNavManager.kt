package com.example.fitlifecoach

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

object BottomNavManager {
    fun setup(
        activity: AppCompatActivity,
        bottomNavigation: BottomNavigationView,
        currentItemId: Int
    ) {

        // Highlight the page that is currently open.
        bottomNavigation.selectedItemId =
            currentItemId


        bottomNavigation.setOnItemSelectedListener { item ->

            if (
                item.itemId ==
                currentItemId
            ) {

                return@setOnItemSelectedListener true
            }


            when (item.itemId) {

                R.id.navHome -> {

                    openActivity(
                        currentActivity = activity,
                        destination =
                            HomeActivity::class.java
                    )

                    true
                }


                R.id.navActivities -> {

                    openActivity(
                        currentActivity = activity,
                        destination =
                            ActivitiesActivity::class.java
                    )

                    true
                }


                R.id.navProgress -> {

                    openActivity(
                        currentActivity = activity,
                        destination =
                            ProgressActivity::class.java
                    )

                    true
                }


                R.id.navProfile -> {

                    openActivity(
                        currentActivity = activity,
                        destination =
                            ProfileActivity::class.java
                    )

                    true
                }


                else -> {

                    false
                }
            }
        }
    }


    /**
     * Re-selects the current tab.
     *
     * This is useful inside onResume()
     * because the user may return from
     * another Activity such as HistoryActivity.
     */
    fun selectCurrentTab(
        bottomNavigation: BottomNavigationView,
        currentItemId: Int
    ) {

        if (
            bottomNavigation.selectedItemId !=
            currentItemId
        ) {

            bottomNavigation.selectedItemId =
                currentItemId
        }
    }


    /**
     * Opens another main page.
     */
    private fun openActivity(
        currentActivity: AppCompatActivity,
        destination: Class<out AppCompatActivity>
    ) {

        val intent =
            Intent(
                currentActivity,
                destination
            )


        /*
         * If an Activity already exists,
         * Android can bring it forward instead
         * of creating many duplicate copies.
         */
        intent.addFlags(
            Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        )


        currentActivity.startActivity(
            intent
        )
    }
}