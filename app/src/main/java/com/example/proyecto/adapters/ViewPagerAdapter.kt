package com.example.proyecto.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.proyecto.fragments.ClientesFragment
import com.example.proyecto.fragments.ComprasFragment
import com.example.proyecto.fragments.InicioFragment

class ViewPagerAdapter(fragmentActivity: FragmentActivity) :
    FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> InicioFragment()
            1 -> ClientesFragment()
            2 -> ComprasFragment()
            else -> InicioFragment()
        }
    }
}