package com.zhouquan.jishiben

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import com.zhouquan.jishiben.databinding.ActivityMainBinding
import com.zhouquan.jishiben.ui.notelist.NoteListFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var searchView: SearchView? = null
    // 用 WeakReference 或 null-safe 回调代替脆弱的 childFragmentManager 遍历
    private var noteListFragment: NoteListFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.title_notes)

        setupFab()
        setupNavListener()
    }

    private fun setupFab() {
        binding.fab.setImageResource(android.R.drawable.ic_input_add)
        binding.fab.setOnClickListener {
            val navController = getNavController() ?: return@setOnClickListener
            navController.navigate(R.id.action_noteList_to_addEdit)
        }
    }

    private fun setupNavListener() {
        val navController = getNavController() ?: return

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.noteListFragment -> {
                    binding.fab.show()
                    supportActionBar?.setDisplayHomeAsUpEnabled(false)
                }
                else -> {
                    binding.fab.hide()
                    supportActionBar?.setDisplayHomeAsUpEnabled(true)
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)

        val searchItem = menu.findItem(R.id.action_search)

        searchView = searchItem.actionView as? SearchView
        searchView?.apply {
            queryHint = getString(R.string.search_hint)
            setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    noteListFragment?.onSearchQueryChanged(query ?: "")
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    noteListFragment?.onSearchQueryChanged(newText ?: "")
                    return true
                }
            })
        }

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = getNavController()
        return navController?.navigateUp() == true
                || super.onSupportNavigateUp()
    }

    private fun getNavController() =
        (supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_content_main) as? NavHostFragment)
            ?.navController

    /** 由 NoteListFragment.onViewCreated 调用，把自己注册到 Activity */
    fun registerNoteListFragment(fragment: NoteListFragment) {
        noteListFragment = fragment
    }

    /** 由 NoteListFragment.onDestroyView 调用，避免持有已销毁的引用 */
    fun unregisterNoteListFragment() {
        noteListFragment = null
    }
}
