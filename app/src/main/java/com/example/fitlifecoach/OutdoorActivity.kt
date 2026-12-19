@file:Suppress("DEPRECATION")

package com.example.fitlifecoach

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.InputType
import android.util.Log
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.Polyline
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt


@Suppress("DEPRECATION")
class OutdoorActivity : BaseActivity() {

    // =========================================================
    // MAP
    // =========================================================

    private lateinit var mapView: MapView

    private var mapLibreMap: MapLibreMap? = null

    private var mapStyleReady = false

    private var routePolyline: Polyline? = null

    private var currentLocationMarker: Marker? = null

    private val routePoints =
        mutableListOf<LatLng>()

    private var pendingLocation: Location? = null

    private var singleLocationCallback:
            LocationCallback? = null


    // =========================================================
    // VIEWS
    // =========================================================

    private lateinit var activityPickerButton:
            MaterialButton

    private lateinit var addActivityButton:
            MaterialButton

    private lateinit var startStopButton:
            MaterialButton

    private lateinit var backButton:
            MaterialButton

    private lateinit var activityTypeText:
            TextView

    private lateinit var durationText:
            TextView

    private lateinit var distanceText:
            TextView

    private lateinit var caloriesText:
            TextView


    // =========================================================
    // PREFERENCES
    // =========================================================

    private val preferences by lazy {

        getSharedPreferences(
            ActivitiesActivity.PREFS_NAME,
            MODE_PRIVATE
        )
    }


    // =========================================================
    // LOCATION
    // =========================================================

    private val fusedLocationClient by lazy {

        LocationServices
            .getFusedLocationProviderClient(
                this
            )
    }


    private val locationRequest by lazy {

        LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            LOCATION_INTERVAL
        )
            .setMinUpdateDistanceMeters(
                MIN_DISTANCE_METERS
            )
            .build()
    }


    // =========================================================
    // TRACKING
    // =========================================================

    private var selectedActivity =
        ACTIVITY_WALKING

    private var isTracking =
        false

    private var startTimeMillis =
        0L

    private var elapsedSeconds =
        0L

    private var totalDistanceMeters =
        0f

    private var previousLocation:
            Location? = null


    // =========================================================
    // TIMER
    // =========================================================

    private val handler =
        Handler(
            Looper.getMainLooper()
        )


    private val timerRunnable =
        object : Runnable {

            override fun run() {

                if (!isTracking) {
                    return
                }

                elapsedSeconds =
                    (
                            System.currentTimeMillis() -
                                    startTimeMillis
                            ) / 1000L

                updateSummary()

                handler.postDelayed(
                    this,
                    1000L
                )
            }
        }


    // =========================================================
    // CONTINUOUS GPS CALLBACK
    // =========================================================

    private val locationCallback =
        object : LocationCallback() {

            override fun onLocationResult(
                result: LocationResult
            ) {

                result.locations
                    .forEach { location ->

                        processLocation(
                            location
                        )
                    }
            }
        }


    // =========================================================
    // PERMISSION RESULT
    // =========================================================

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts
                .RequestMultiplePermissions()
        ) { permissions ->

            val fineGranted =
                permissions[
                    Manifest.permission
                        .ACCESS_FINE_LOCATION
                ] == true

            val coarseGranted =
                permissions[
                    Manifest.permission
                        .ACCESS_COARSE_LOCATION
                ] == true

            if (
                fineGranted ||
                coarseGranted
            ) {

                ensureLocationAvailable()

            } else {

                if (isTracking) {

                    stopTrackingWithoutSaving()
                }

                Toast.makeText(
                    this,
                    "Location permission is required for GPS tracking.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }


    // =========================================================
    // LOCATION SETTINGS RESULT
    // =========================================================

    private val locationSettingsLauncher =
        registerForActivityResult(
            ActivityResultContracts
                .StartActivityForResult()
        ) {

            if (
                hasLocationPermission() &&
                isLocationEnabled()
            ) {

                moveToLastKnownLocation()

                if (isTracking) {

                    startLocationUpdates()
                }
            }
        }


    // =========================================================
    // CREATE
    // =========================================================

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        /*
         * MapLibre must be initialized
         * before the MapView is inflated.
         */
        MapLibre.getInstance(
            this
        )


        setContentView(
            R.layout.activity_outdoor
        )


        bindViews()


        mapView.onCreate(
            savedInstanceState
        )


        setupMap()

        setupActivityControls()

        setupMainButtons()

        updateActivityUi()

        updateSummary()


        if (
            hasLocationPermission()
        ) {

            /*
             * FIX:
             * Check GPS and obtain the
             * current location immediately.
             */
            ensureLocationAvailable()

        } else {

            requestLocationPermission()
        }
    }


    // =========================================================
    // BIND VIEWS
    // =========================================================

    private fun bindViews() {

        mapView =
            findViewById(
                R.id.mapView
            )


        activityPickerButton =
            findViewById(
                R.id.activityPickerButton
            )


        addActivityButton =
            findViewById(
                R.id.addActivityButton
            )


        startStopButton =
            findViewById(
                R.id.startStopButton
            )


        backButton =
            findViewById(
                R.id.outdoorBackButton
            )


        activityTypeText =
            findViewById(
                R.id.activityTypeText
            )


        durationText =
            findViewById(
                R.id.durationText
            )


        distanceText =
            findViewById(
                R.id.distanceText
            )


        caloriesText =
            findViewById(
                R.id.outdoorCaloriesText
            )
    }


    // =========================================================
    // MAP SETUP
    // =========================================================

    private fun setupMap() {

        mapView.getMapAsync { map ->

            mapLibreMap =
                map


            /*
             * IMPORTANT FIX:
             *
             * Do NOT force the map to:
             *
             * LatLng(0.0, 0.0)
             *
             * because that is the Gulf of Guinea /
             * West Africa.
             *
             * The map now waits for the device's
             * real location.
             */


            map.setStyle(

                Style.Builder()
                    .fromUri(
                        OPEN_FREE_MAP_STYLE
                    )

            ) {

                mapStyleReady =
                    true


                /*
                 * GPS may have arrived while
                 * the map style was loading.
                 */
                pendingLocation
                    ?.let { location ->

                        showLocationOnMap(
                            location
                        )

                        pendingLocation =
                            null
                    }


                if (
                    hasLocationPermission()
                ) {

                    ensureLocationAvailable()
                }


                if (
                    routePoints.size >= 2
                ) {

                    updateRoutePolyline()
                }
            }
        }
    }


    // =========================================================
    // CHECK WHETHER DEVICE LOCATION IS ENABLED
    // =========================================================

    private fun isLocationEnabled():
            Boolean {

        val locationManager =
            getSystemService(
                LOCATION_SERVICE
            ) as LocationManager


        val gpsEnabled =
            try {

                locationManager
                    .isProviderEnabled(
                        LocationManager.GPS_PROVIDER
                    )

            } catch (_: Exception) {

                false
            }


        val networkEnabled =
            try {

                locationManager
                    .isProviderEnabled(
                        LocationManager.NETWORK_PROVIDER
                    )

            } catch (_: Exception) {

                false
            }


        return (
                gpsEnabled ||
                        networkEnabled
                )
    }


    // =========================================================
    // ENSURE LOCATION IS AVAILABLE
    // =========================================================

    private fun ensureLocationAvailable() {

        if (
            !hasLocationPermission()
        ) {

            requestLocationPermission()

            return
        }


        if (
            !isLocationEnabled()
        ) {

            showEnableLocationDialog()

            return
        }


        moveToLastKnownLocation()
    }


    // =========================================================
    // ASK USER TO ENABLE PHONE LOCATION
    // =========================================================

    private fun showEnableLocationDialog() {

        MaterialAlertDialogBuilder(
            this
        )
            .setTitle(
                "Turn on location"
            )
            .setMessage(
                "FitLife Coach needs your phone's location service to show your current GPS position."
            )
            .setNegativeButton(
                "Cancel",
                null
            )
            .setPositiveButton(
                "Open Settings"
            ) { _, _ ->

                val intent =
                    Intent(
                        Settings
                            .ACTION_LOCATION_SOURCE_SETTINGS
                    )

                locationSettingsLauncher
                    .launch(
                        intent
                    )
            }
            .show()
    }


    // =========================================================
    // ACTIVITY CONTROLS
    // =========================================================

    private fun setupActivityControls() {

        activityPickerButton
            .setOnClickListener {

                showActivityPicker()
            }


        addActivityButton
            .setOnClickListener {

                showAddActivityDialog()
            }
    }


    // =========================================================
    // GET ACTIVITIES
    // =========================================================

    private fun getAllActivities():
            List<String> {

        val customActivities =
            preferences
                .getStringSet(
                    KEY_CUSTOM_ACTIVITIES,
                    emptySet()
                )
                ?.toList()
                ?.sortedBy {

                    it.lowercase(
                        Locale.getDefault()
                    )
                }
                ?: emptyList()


        return (
                DEFAULT_ACTIVITIES +
                        customActivities
                )
            .distinctBy {

                it.lowercase(
                    Locale.getDefault()
                )
            }
    }


    // =========================================================
    // ACTIVITY PICKER
    // =========================================================

    private fun showActivityPicker() {

        if (isTracking) {

            Toast.makeText(
                this,
                "Finish the current activity first.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }


        val activities =
            getAllActivities()


        val currentIndex =
            activities.indexOf(
                selectedActivity
            )


        MaterialAlertDialogBuilder(
            this
        )
            .setTitle(
                "Choose activity"
            )
            .setSingleChoiceItems(
                activities.toTypedArray(),
                currentIndex
            ) { dialog, which ->

                selectedActivity =
                    activities[
                        which
                    ]

                updateActivityUi()

                updateSummary()

                dialog.dismiss()
            }
            .setNegativeButton(
                "Cancel",
                null
            )
            .show()
    }


    // =========================================================
    // ADD CUSTOM ACTIVITY
    // =========================================================

    private fun showAddActivityDialog() {

        if (isTracking) {

            Toast.makeText(
                this,
                "Finish the current activity first.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }


        val input =
            EditText(
                this
            ).apply {

                hint =
                    "Example: Skating"

                inputType =
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_FLAG_CAP_SENTENCES

                isSingleLine =
                    true

                setPadding(
                    dp(20),
                    dp(12),
                    dp(20),
                    dp(12)
                )
            }


        val dialog =
            MaterialAlertDialogBuilder(
                this
            )
                .setTitle(
                    "Add activity"
                )
                .setMessage(
                    "Enter another outdoor activity."
                )
                .setView(
                    input
                )
                .setNegativeButton(
                    "Cancel",
                    null
                )
                .setPositiveButton(
                    "Add",
                    null
                )
                .create()


        dialog.setOnShowListener {

            dialog
                .getButton(
                    android.app.AlertDialog
                        .BUTTON_POSITIVE
                )
                .setOnClickListener {

                    val activityName =
                        input
                            .text
                            .toString()
                            .trim()


                    if (
                        activityName.isBlank()
                    ) {

                        input.error =
                            "Enter an activity name"

                        return@setOnClickListener
                    }


                    if (
                        activityName.length > 30
                    ) {

                        input.error =
                            "Use 30 characters or less"

                        return@setOnClickListener
                    }


                    val alreadyExists =
                        getAllActivities()
                            .any {

                                it.equals(
                                    activityName,
                                    ignoreCase = true
                                )
                            }


                    if (
                        alreadyExists
                    ) {

                        Toast.makeText(
                            this,
                            "Activity already exists",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@setOnClickListener
                    }


                    val customActivities =
                        preferences
                            .getStringSet(
                                KEY_CUSTOM_ACTIVITIES,
                                emptySet()
                            )
                            ?.toMutableSet()
                            ?: mutableSetOf()


                    customActivities.add(
                        activityName
                    )


                    preferences.edit {

                        putStringSet(
                            KEY_CUSTOM_ACTIVITIES,
                            customActivities
                        )
                    }


                    selectedActivity =
                        activityName


                    updateActivityUi()

                    updateSummary()


                    Toast.makeText(
                        this,
                        "$activityName added",
                        Toast.LENGTH_SHORT
                    ).show()


                    dialog.dismiss()
                }
        }


        dialog.show()
    }


    // =========================================================
    // UPDATE ACTIVITY UI
    // =========================================================

    private fun updateActivityUi() {

        activityPickerButton.text =
            selectedActivity

        activityTypeText.text =
            selectedActivity
    }


    // =========================================================
    // MAIN BUTTONS
    // =========================================================

    private fun setupMainButtons() {

        backButton
            .setOnClickListener {

                if (isTracking) {

                    Toast.makeText(
                        this,
                        "Finish the current activity first.",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    finish()
                }
            }


        startStopButton
            .setOnClickListener {

                if (isTracking) {

                    finishTracking()

                } else {

                    startTracking()
                }
            }
    }


    // =========================================================
    // START TRACKING
    // =========================================================

    private fun startTracking() {

        if (
            !hasLocationPermission()
        ) {

            requestLocationPermission()

            return
        }


        if (
            !isLocationEnabled()
        ) {

            showEnableLocationDialog()

            return
        }


        elapsedSeconds =
            0L

        totalDistanceMeters =
            0f

        previousLocation =
            null

        routePoints.clear()


        routePolyline
            ?.let { polyline ->

                mapLibreMap
                    ?.removeAnnotation(
                        polyline
                    )
            }


        routePolyline =
            null


        startTimeMillis =
            System.currentTimeMillis()

        isTracking =
            true


        activityPickerButton.isEnabled =
            false

        addActivityButton.isEnabled =
            false


        startStopButton.text =
            "Finish & Save"


        startStopButton.backgroundTintList =
            ColorStateList.valueOf(

                ContextCompat.getColor(
                    this,
                    R.color.fire_color
                )
            )


        updateSummary()


        handler.removeCallbacks(
            timerRunnable
        )

        handler.post(
            timerRunnable
        )


        /*
         * Get immediate current position.
         */
        moveToLastKnownLocation()


        /*
         * Start continuous GPS.
         */
        startLocationUpdates()
    }


    // =========================================================
    // FINISH TRACKING
    // =========================================================

    private fun finishTracking() {

        isTracking =
            false


        handler.removeCallbacks(
            timerRunnable
        )


        fusedLocationClient
            .removeLocationUpdates(
                locationCallback
            )


        activityPickerButton.isEnabled =
            true

        addActivityButton.isEnabled =
            true


        startStopButton.text =
            "Start Activity"


        startStopButton.backgroundTintList =
            ColorStateList.valueOf(

                ContextCompat.getColor(
                    this,
                    R.color.primary
                )
            )


        if (
            elapsedSeconds <= 0L
        ) {

            return
        }


        saveActivityLocally()

        saveOutdoorActivityToDatabase()


        Toast.makeText(
            this,
            "$selectedActivity saved.",
            Toast.LENGTH_SHORT
        ).show()
    }


    // =========================================================
    // STOP WITHOUT SAVE
    // =========================================================

    private fun stopTrackingWithoutSaving() {

        isTracking =
            false


        handler.removeCallbacks(
            timerRunnable
        )


        fusedLocationClient
            .removeLocationUpdates(
                locationCallback
            )


        activityPickerButton.isEnabled =
            true

        addActivityButton.isEnabled =
            true


        startStopButton.text =
            "Start Activity"


        startStopButton.backgroundTintList =
            ColorStateList.valueOf(

                ContextCompat.getColor(
                    this,
                    R.color.primary
                )
            )
    }


    // =========================================================
    // CONTINUOUS GPS UPDATES
    // =========================================================

    @SuppressLint(
        "MissingPermission"
    )
    private fun startLocationUpdates() {

        if (
            !hasLocationPermission()
        ) {

            return
        }


        if (
            !isLocationEnabled()
        ) {

            return
        }


        fusedLocationClient
            .requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
    }


    // =========================================================
    // LAST KNOWN LOCATION
    // =========================================================

    @SuppressLint(
        "MissingPermission"
    )
    private fun moveToLastKnownLocation() {

        if (
            !hasLocationPermission()
        ) {

            return
        }


        if (
            !isLocationEnabled()
        ) {

            showEnableLocationDialog()

            return
        }


        fusedLocationClient
            .lastLocation
            .addOnSuccessListener { location ->

                if (
                    location != null
                ) {

                    showLocationOnMap(
                        location
                    )

                } else {

                    /*
                     * No cached location.
                     * Request a real fresh fix.
                     */
                    requestFreshLocationUpdate()
                }
            }
            .addOnFailureListener { error ->

                Log.e(
                    TAG,
                    "Unable to obtain cached location",
                    error
                )


                requestFreshLocationUpdate()
            }
    }


    // =========================================================
    // FRESH GPS FIX
    // =========================================================

    @SuppressLint(
        "MissingPermission"
    )
    private fun requestFreshLocationUpdate() {

        if (
            !hasLocationPermission()
        ) {

            return
        }


        if (
            !isLocationEnabled()
        ) {

            return
        }


        /*
         * First attempt using getCurrentLocation().
         */
        fusedLocationClient
            .getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            )
            .addOnSuccessListener { location ->

                if (
                    location != null
                ) {

                    showLocationOnMap(
                        location
                    )

                } else {

                    /*
                     * Some devices return null from
                     * getCurrentLocation().
                     *
                     * Use a one-shot location request
                     * as a second fallback.
                     */
                    requestOneShotLocation()
                }
            }
            .addOnFailureListener {

                requestOneShotLocation()
            }
    }


    // =========================================================
    // ONE-SHOT GPS FALLBACK
    // =========================================================

    @SuppressLint(
        "MissingPermission"
    )
    private fun requestOneShotLocation() {

        if (
            !hasLocationPermission()
        ) {

            return
        }


        singleLocationCallback
            ?.let {

                fusedLocationClient
                    .removeLocationUpdates(
                        it
                    )
            }


        val oneShotRequest =
            LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                1000L
            )
                .setMinUpdateDistanceMeters(
                    0f
                )
                .setMaxUpdates(
                    1
                )
                .setDurationMillis(
                    15000L
                )
                .build()


        val callback =
            object : LocationCallback() {

                override fun onLocationResult(
                    result: LocationResult
                ) {

                    val location =
                        result.locations
                            .lastOrNull()


                    if (
                        location != null
                    ) {

                        showLocationOnMap(
                            location
                        )
                    }


                    singleLocationCallback
                        ?.let {

                            fusedLocationClient
                                .removeLocationUpdates(
                                    it
                                )
                        }


                    singleLocationCallback =
                        null
                }
            }


        singleLocationCallback =
            callback


        fusedLocationClient
            .requestLocationUpdates(
                oneShotRequest,
                callback,
                Looper.getMainLooper()
            )
    }


    // =========================================================
    // SHOW LOCATION ON MAP
    // =========================================================

    private fun showLocationOnMap(
        location: Location
    ) {

        val map =
            mapLibreMap


        /*
         * Map/style may still be loading.
         */
        if (
            map == null ||
            !mapStyleReady
        ) {

            pendingLocation =
                location

            return
        }


        val point =
            LatLng(
                location.latitude,
                location.longitude
            )


        if (
            currentLocationMarker == null
        ) {

            currentLocationMarker =
                map.addMarker(

                    MarkerOptions()
                        .position(
                            point
                        )
                        .title(
                            "Current location"
                        )
                )

        } else {

            currentLocationMarker
                ?.position =
                point


            currentLocationMarker
                ?.let { marker ->

                    map.updateMarker(
                        marker
                    )
                }
        }


        /*
         * THIS IS THE IMPORTANT PART:
         * move camera to real phone GPS.
         */
        map.animateCamera(

            CameraUpdateFactory
                .newLatLngZoom(
                    point,
                    CURRENT_LOCATION_ZOOM
                ),

            1000
        )
    }


    // =========================================================
    // PROCESS TRACKING LOCATION
    // =========================================================

    private fun processLocation(
        location: Location
    ) {

        showLocationOnMap(
            location
        )


        if (
            !isTracking
        ) {

            return
        }


        previousLocation
            ?.let { previous ->

                val distance =
                    previous.distanceTo(
                        location
                    )


                /*
                 * Ignore tiny GPS noise
                 * and unrealistic jumps.
                 */
                if (
                    distance in
                    MIN_ROUTE_DISTANCE..
                    MAX_ROUTE_DISTANCE
                ) {

                    totalDistanceMeters +=
                        distance
                }
            }


        previousLocation =
            location


        val point =
            LatLng(
                location.latitude,
                location.longitude
            )


        routePoints.add(
            point
        )


        updateRoutePolyline()

        updateSummary()
    }


    // =========================================================
    // ROUTE POLYLINE
    // =========================================================

    private fun updateRoutePolyline() {

        if (
            routePoints.size < 2
        ) {

            return
        }


        val map =
            mapLibreMap
                ?: return


        if (
            !mapStyleReady
        ) {

            return
        }


        if (
            routePolyline == null
        ) {

            routePolyline =
                map.addPolyline(

                    PolylineOptions()
                        .addAll(
                            routePoints
                        )
                        .color(
                            ContextCompat.getColor(
                                this,
                                R.color.primary
                            )
                        )
                        .width(
                            dp(
                                ROUTE_WIDTH_DP
                            ).toFloat()
                        )
                )

        } else {

            routePolyline
                ?.points =
                routePoints.toList()


            routePolyline
                ?.let { polyline ->

                    map.updatePolyline(
                        polyline
                    )
                }
        }
    }


    // =========================================================
    // SUMMARY
    // =========================================================

    private fun updateSummary() {

        activityTypeText.text =
            selectedActivity


        durationText.text =
            formatDuration(
                elapsedSeconds
            )


        val distanceKm =
            totalDistanceMeters /
                    1000f


        distanceText.text =
            String.format(
                Locale.getDefault(),
                "%.2f km",
                distanceKm
            )


        caloriesText.text =
            "${calculateCalories()} kcal"
    }


    // =========================================================
    // TIMER FORMAT
    // =========================================================

    private fun formatDuration(
        totalSeconds: Long
    ): String {

        val hours =
            totalSeconds /
                    3600L


        val minutes =
            (
                    totalSeconds %
                            3600L
                    ) / 60L


        val seconds =
            totalSeconds %
                    60L


        return String.format(
            Locale.getDefault(),
            "%02d:%02d:%02d",
            hours,
            minutes,
            seconds
        )
    }


    // =========================================================
    // CALORIES
    // =========================================================

    private fun calculateCalories():
            Int {

        val minutes =
            elapsedSeconds /
                    60f


        val caloriesPerMinute =
            when (
                selectedActivity
                    .lowercase(
                        Locale.getDefault()
                    )
            ) {

                "walking" ->
                    4f

                "running" ->
                    9f

                "cycling" ->
                    7f

                "hiking" ->
                    6f

                "jogging" ->
                    8f

                else ->
                    5f
            }


        return (
                minutes *
                        caloriesPerMinute
                )
            .roundToInt()
    }


    // =========================================================
    // SAVE LOCALLY
    // =========================================================

    private fun saveActivityLocally() {

        resetDailyTotalsIfNeeded()


        val durationMinutes =
            maxOf(
                1,
                (
                        elapsedSeconds /
                                60L
                        ).toInt()
            )


        val calories =
            calculateCalories()


        val distanceKm =
            totalDistanceMeters /
                    1000f


        val currentMinutes =
            preferences.getInt(

                ActivitiesActivity
                    .PREF_TODAY_WORKOUT_MINUTES,

                0
            )


        val currentCalories =
            preferences.getInt(

                ActivitiesActivity
                    .PREF_TODAY_CALORIES_BURNED,

                0
            )


        preferences.edit {

            putString(
                KEY_LAST_OUTDOOR_TYPE,
                selectedActivity
            )


            putFloat(
                KEY_LAST_OUTDOOR_DISTANCE,
                distanceKm
            )


            putInt(
                KEY_LAST_OUTDOOR_MINUTES,
                durationMinutes
            )


            putInt(
                KEY_LAST_OUTDOOR_CALORIES,
                calories
            )


            putString(
                KEY_LAST_OUTDOOR_DATE,
                LocalDate
                    .now()
                    .toString()
            )


            putInt(

                ActivitiesActivity
                    .PREF_TODAY_WORKOUT_MINUTES,

                currentMinutes +
                        durationMinutes
            )


            putInt(

                ActivitiesActivity
                    .PREF_TODAY_CALORIES_BURNED,

                currentCalories +
                        calories
            )


            putString(

                ActivitiesActivity
                    .PREF_TODAY_WORKOUT_NAME,

                selectedActivity
            )


            putString(

                ActivitiesActivity
                    .PREF_TODAY_WORKOUT_DIFFICULTY,

                "Outdoor"
            )


            putString(

                ActivitiesActivity
                    .PREF_TODAY_DATE,

                LocalDate
                    .now()
                    .toString()
            )
        }
    }


    // =========================================================
    // SAVE TO MYSQL
    // =========================================================

    private fun saveOutdoorActivityToDatabase() {

        val userId =
            preferences.getInt(
                "user_id",
                0
            )


        if (
            userId <= 0
        ) {

            Log.e(
                TAG,
                "Outdoor workout not saved: user_id missing"
            )

            return
        }


        val durationMinutes =
            maxOf(
                1,
                (
                        elapsedSeconds /
                                60L
                        ).toInt()
            )


        val calories =
            calculateCalories()


        val distanceKm =
            totalDistanceMeters /
                    1000.0


        val request =
            WorkoutRequest(

                userId =
                    userId,

                workoutName =
                    selectedActivity,

                workoutType =
                    "Outdoor",

                durationMinutes =
                    durationMinutes,

                caloriesBurned =
                    calories,

                difficulty =
                    "Outdoor",

                distanceKm =
                    distanceKm
            )


        RetrofitClient
            .apiService
            .saveWorkout(
                request
            )
            .enqueue(

                object :
                    Callback<WorkoutResponse> {


                    override fun onResponse(
                        call:
                        Call<WorkoutResponse>,

                        response:
                        Response<WorkoutResponse>
                    ) {

                        if (
                            !response.isSuccessful
                        ) {

                            Log.e(
                                TAG,
                                "Outdoor workout HTTP error: ${response.code()}"
                            )

                            return
                        }


                        val result =
                            response.body()


                        if (
                            result?.success == true
                        ) {

                            Log.d(
                                TAG,
                                "Outdoor workout saved: ${result.sessionId}"
                            )

                        } else {

                            Log.e(
                                TAG,
                                result?.message
                                    ?: "Outdoor workout save failed"
                            )
                        }
                    }


                    override fun onFailure(
                        call:
                        Call<WorkoutResponse>,
                        t:
                        Throwable
                    ) {

                        Log.e(
                            TAG,
                            "Outdoor connection error",
                            t
                        )
                    }
                }
            )
    }


    // =========================================================
    // RESET DAILY TOTALS
    // =========================================================

    private fun resetDailyTotalsIfNeeded() {

        val today =
            LocalDate
                .now()
                .toString()


        val savedDate =
            preferences.getString(

                ActivitiesActivity
                    .PREF_TODAY_DATE,

                null
            )


        if (
            savedDate != today
        ) {

            preferences.edit {

                putString(

                    ActivitiesActivity
                        .PREF_TODAY_DATE,

                    today
                )


                putInt(

                    ActivitiesActivity
                        .PREF_TODAY_WORKOUT_MINUTES,

                    0
                )


                putInt(

                    ActivitiesActivity
                        .PREF_TODAY_CALORIES_BURNED,

                    0
                )


                remove(

                    ActivitiesActivity
                        .PREF_TODAY_WORKOUT_NAME
                )


                remove(

                    ActivitiesActivity
                        .PREF_TODAY_WORKOUT_DIFFICULTY
                )
            }
        }
    }


    // =========================================================
    // PERMISSION CHECK
    // =========================================================

    private fun hasLocationPermission():
            Boolean {

        val fine =
            ContextCompat
                .checkSelfPermission(
                    this,
                    Manifest.permission
                        .ACCESS_FINE_LOCATION
                ) ==
                    PackageManager
                        .PERMISSION_GRANTED


        val coarse =
            ContextCompat
                .checkSelfPermission(
                    this,
                    Manifest.permission
                        .ACCESS_COARSE_LOCATION
                ) ==
                    PackageManager
                        .PERMISSION_GRANTED


        return (
                fine ||
                        coarse
                )
    }


    // =========================================================
    // REQUEST PERMISSION
    // =========================================================

    private fun requestLocationPermission() {

        permissionLauncher.launch(

            arrayOf(

                Manifest.permission
                    .ACCESS_FINE_LOCATION,

                Manifest.permission
                    .ACCESS_COARSE_LOCATION
            )
        )
    }


    // =========================================================
    // MAP LIFECYCLE
    // =========================================================

    override fun onStart() {

        super.onStart()

        if (
            ::mapView.isInitialized
        ) {

            mapView.onStart()
        }
    }


    override fun onResume() {

        super.onResume()

        if (
            ::mapView.isInitialized
        ) {

            mapView.onResume()
        }


        /*
         * Important:
         * If user returned from Android
         * Location Settings, try again.
         */
        if (
            hasLocationPermission() &&
            isLocationEnabled()
        ) {

            moveToLastKnownLocation()
        }
    }


    override fun onPause() {

        super.onPause()

        if (
            ::mapView.isInitialized
        ) {

            mapView.onPause()
        }
    }


    override fun onStop() {

        super.onStop()

        if (
            ::mapView.isInitialized
        ) {

            mapView.onStop()
        }
    }


    override fun onLowMemory() {

        super.onLowMemory()

        if (
            ::mapView.isInitialized
        ) {

            mapView.onLowMemory()
        }
    }


    override fun onSaveInstanceState(
        outState: Bundle
    ) {

        super.onSaveInstanceState(
            outState
        )

        if (
            ::mapView.isInitialized
        ) {

            mapView.onSaveInstanceState(
                outState
            )
        }
    }


    override fun onDestroy() {

        handler.removeCallbacks(
            timerRunnable
        )


        fusedLocationClient
            .removeLocationUpdates(
                locationCallback
            )


        singleLocationCallback
            ?.let {

                fusedLocationClient
                    .removeLocationUpdates(
                        it
                    )
            }


        singleLocationCallback =
            null


        if (
            ::mapView.isInitialized
        ) {

            mapView.onDestroy()
        }


        super.onDestroy()
    }


    // =========================================================
    // DP
    // =========================================================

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


    // =========================================================
    // CONSTANTS
    // =========================================================

    companion object {

        private const val TAG =
            "OUTDOOR_MAPLIBRE"


        private const val OPEN_FREE_MAP_STYLE =
            "https://tiles.openfreemap.org/styles/liberty"


        private const val ACTIVITY_WALKING =
            "Walking"


        private const val LOCATION_INTERVAL =
            3000L


        private const val MIN_DISTANCE_METERS =
            3f


        private const val MIN_ROUTE_DISTANCE =
            1f


        private const val MAX_ROUTE_DISTANCE =
            100f


        private const val CURRENT_LOCATION_ZOOM =
            16.5


        private const val ROUTE_WIDTH_DP =
            5


        private const val KEY_CUSTOM_ACTIVITIES =
            "custom_outdoor_activities"


        private const val KEY_LAST_OUTDOOR_TYPE =
            "last_outdoor_type"


        private const val KEY_LAST_OUTDOOR_DISTANCE =
            "last_outdoor_distance"


        private const val KEY_LAST_OUTDOOR_MINUTES =
            "last_outdoor_minutes"


        private const val KEY_LAST_OUTDOOR_CALORIES =
            "last_outdoor_calories"


        private const val KEY_LAST_OUTDOOR_DATE =
            "last_outdoor_date"


        private val DEFAULT_ACTIVITIES =
            listOf(
                "Walking",
                "Running",
                "Cycling",
                "Hiking",
                "Jogging"
            )
    }
}