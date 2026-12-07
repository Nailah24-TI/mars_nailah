
package com.example.mars_nailah.Home.pertemuan_13

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.mars_nailah.Home.pertemuan_13.fragment.TabCaptureFragment
import com.example.mars_nailah.Home.pertemuan_13.fragment.TabQrcodeFragment
import com.example.mars_nailah.Home.pertemuan_13.fragment.TabScanFragment

class ThirteenthTabsAdapter(
    activity: ThirteenthActivity
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TabCaptureFragment()
            1 -> TabScanFragment()
            2 -> TabQrcodeFragment()
            else -> TabCaptureFragment()
        }
    }
}
