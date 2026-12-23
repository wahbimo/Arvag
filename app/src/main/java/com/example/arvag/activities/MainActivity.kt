package com.example.arvag.activities

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.arvag.R
import com.example.arvag.databinding.ActivityMainBinding
import com.example.arvag.fragments.AccueilFragment
import com.example.arvag.fragments.DirectoryFragment
import com.example.arvag.fragments.ProjetFragment
import com.example.arvag.fragments.RechercheFragment
import com.example.arvag.fragments.WishlistFragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var selectedTab = R.id.accueil
    private var doubleBackToExitPressedOnce = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selectedTab = savedInstanceState?.getInt("selected_tab", R.id.accueil) ?: R.id.accueil
        binding.bottomNavigationView.selectedItemId = selectedTab
        showTab(selectedTab)
        binding.bottomNavigationView.setOnItemSelectedListener { showTab(it.itemId) }
    }

    private fun showTab(id: Int): Boolean {
        val tag = when (id) {
            R.id.accueil -> "tab_home"
            R.id.recherche -> "tab_catalog"
            R.id.voisinage -> "tab_directory"
            R.id.projet -> "tab_project"
            R.id.wishlist -> "tab_wishlist"
            else -> return false
        }
        val manager = supportFragmentManager
        if (manager.isStateSaved) return false
        val current = manager.findFragmentByTag(tag)
        val transaction = manager.beginTransaction()
        manager.fragments.filter { it.id == R.id.frame_layout && it !== current }
            .forEach { transaction.hide(it) }
        if (current != null) {
            transaction.show(current)
        } else {
            val screen: Fragment = when (id) {
                R.id.accueil -> AccueilFragment()
                R.id.recherche -> RechercheFragment()
                R.id.voisinage -> DirectoryFragment()
                R.id.projet -> ProjetFragment()
                else -> WishlistFragment()
            }
            transaction.add(R.id.frame_layout, screen, tag)
        }
        transaction.commitNow()
        selectedTab = id
        return true
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("selected_tab", selectedTab)
        super.onSaveInstanceState(outState)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            super.onBackPressed()
            return
        }
        doubleBackToExitPressedOnce = true
        Toast.makeText(this, R.string.double_click_to_exit, Toast.LENGTH_SHORT).show()
        handler.postDelayed({ doubleBackToExitPressedOnce = false }, 2000)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
