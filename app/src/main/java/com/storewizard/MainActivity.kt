package com.storewizard

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.storewizard.databinding.ActivityMainBinding
import com.storewizard.presentation.VisitsFragment
import com.storewizard.presentation.LogVisitFragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.pager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = 2
            override fun createFragment(position: Int): Fragment =
                if (position == 0) VisitsFragment() else LogVisitFragment()
        }
        binding.pager.offscreenPageLimit = 1
        binding.todayTab.setOnClickListener { binding.pager.currentItem = 0 }
        binding.logTab.setOnClickListener { binding.pager.currentItem = 1 }
        binding.pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.todayTab.isSelected = position == 0
                binding.logTab.isSelected = position == 1
            }
        })
    }

    fun showVisits() { binding.pager.currentItem = 0 }
}
