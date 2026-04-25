package com.yourname.smartlockscreen

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.yourname.smartlockscreen.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startLockScreenService()
        } else {
            PermissionUtils.showPermissionDeniedToast(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        checkPermissions()
    }

    private fun setupUI() {
        binding.btnToggleService.setOnClickListener {
            toggleService()
        }

        binding.btnCheckPermission.setOnClickListener {
            checkOverlayPermission()
        }
    }

    private fun checkPermissions() {
        if (!PermissionUtils.hasOverlayPermission(this)) {
            PermissionUtils.requestOverlayPermission(this)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun toggleService() {
        val serviceIntent = Intent(this, LockScreenService::class.java)

        if (!isServiceRunning()) {
            if (PermissionUtils.hasOverlayPermission(this)) {
                startLockScreenService()
                Toast.makeText(this, R.string.service_started, Toast.LENGTH_SHORT).show()
            } else {
                PermissionUtils.requestOverlayPermission(this)
            }
        } else {
            stopLockScreenService()
            Toast.makeText(this, R.string.service_stopped, Toast.LENGTH_SHORT).show()
        }

        updateButtonState()
    }

    private fun startLockScreenService() {
        val serviceIntent = Intent(this, LockScreenService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    private fun stopLockScreenService() {
        val serviceIntent = Intent(this, LockScreenService::class.java)
        stopService(serviceIntent)
    }

    @Suppress("DEPRECATION")
    private fun isServiceRunning(): Boolean {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val runningServices = activityManager.getRunningServices(Integer.MAX_VALUE)
        return runningServices.any { it.service.className == LockScreenService::class.java.name }
    }

    private fun checkOverlayPermission() {
        if (PermissionUtils.hasOverlayPermission(this)) {
            Toast.makeText(this, "悬浮窗权限已开启", Toast.LENGTH_SHORT).show()
        } else {
            PermissionUtils.requestOverlayPermission(this)
        }
    }

    private fun updateButtonState() {
        val isRunning = isServiceRunning()
        binding.btnToggleService.text = if (isRunning) {
            getString(R.string.stop_service)
        } else {
            getString(R.string.start_service)
        }
    }

    override fun onResume() {
        super.onResume()
        updateButtonState()
    }
}