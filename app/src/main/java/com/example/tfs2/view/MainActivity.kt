package com.example.tfs2.view

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.ExperimentalGetImage
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.example.tfs2.R
import com.example.tfs2.databinding.ActivityMainBinding
import com.example.tfs2.notification.NotificationScheduler
import androidx.core.content.edit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                NotificationScheduler(this).scheduleDailyExpirationCheck(runImmediately = true)
            }
        }

    @ExperimentalGetImage
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        applyContentInsets()
        setContentView(binding.root)

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                //R.id.menu_catalog -> replaceFragment(CatalogFragment())
                R.id.menu_products -> replaceFragment(ProductsFragment())
                R.id.menu_recipes -> replaceFragment(RecipesFragment())
                else -> false
            }
        }

        requestNotificationPermissionOnce()
    }

    private fun applyContentInsets() {
        val content = binding.navHostFragment
        val initialTop = binding.root.paddingTop
        val initialLeft = content.paddingLeft
        val initialRight = content.paddingRight

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            root.updatePadding(top = initialTop + safeArea.top)
            content.updatePadding(
                left = initialLeft + safeArea.left,
                right = initialRight + safeArea.right
            )
            insets
        }
    }

    private fun replaceFragment(fragment: Fragment): Boolean {
        supportFragmentManager.beginTransaction().replace(R.id.nav_host_fragment, fragment)
            .commit()
        return true
    }

    private fun requestNotificationPermissionOnce() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val preferences = getPreferences(MODE_PRIVATE)
        if (preferences.getBoolean(KEY_NOTIFICATION_PERMISSION_REQUESTED, false)) return

        preferences.edit { putBoolean(KEY_NOTIFICATION_PERMISSION_REQUESTED, true) }
        val permission = Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(permission)
        }
    }

    private companion object {
        const val KEY_NOTIFICATION_PERMISSION_REQUESTED = "notification_permission_requested"
    }
}
