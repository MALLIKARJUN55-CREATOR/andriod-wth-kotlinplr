package com.example.myapplication1

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.PopupMenu
import androidx.appcompat.app.AppCompatActivity

class FragmentsActivity : AppCompatActivity() {

    private var fragmentCount = 0
    private val fragmentNumbers = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fragments)

        val addFragmentBtn = findViewById<Button>(R.id.add_fragment_btn)
        val decreaseFragmentArrow = findViewById<ImageView>(R.id.decrease_fragment_btn)
        val backBtn = findViewById<Button>(R.id.back_to_dashboard_btn)
        
        // Initial state
        updateFragment(0)

        addFragmentBtn.setOnClickListener {
            fragmentCount++
            fragmentNumbers.add(fragmentCount)
            updateFragment(fragmentCount)
        }

        decreaseFragmentArrow.setOnClickListener {
            val popup = PopupMenu(this, decreaseFragmentArrow)
            
            if (fragmentNumbers.isEmpty()) {
                popup.menu.add("List: NULL")
            } else {
                // Show only the full list of fragment numbers
                fragmentNumbers.forEach { num ->
                    popup.menu.add("Fragment $num")
                }
            }
            
            popup.setOnMenuItemClickListener { item ->
                val title = item.title.toString()
                if (title != "List: NULL") {
                    // Handle clicking a specific fragment number (e.g. "Fragment 3")
                    val selectedNum = title.replace("Fragment ", "").toIntOrNull()
                    if (selectedNum != null) {
                        // Decrease the count to this number and trim the list
                        fragmentCount = selectedNum
                        while (fragmentNumbers.isNotEmpty() && fragmentNumbers.last() > selectedNum) {
                            fragmentNumbers.removeAt(fragmentNumbers.size - 1)
                        }
                        updateFragment(fragmentCount)
                    }
                }
                true
            }
            popup.show()
        }

        backBtn.setOnClickListener {
            finish()
        }
    }

    private fun updateFragment(count: Int) {
        val fragment = if (count == 0) {
            MyFragment() // Shows "NULL"
        } else {
            MyFragment.newInstance(count)
        }
        
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}