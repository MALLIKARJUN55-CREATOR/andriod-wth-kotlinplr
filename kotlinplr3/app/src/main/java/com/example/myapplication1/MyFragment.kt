package com.example.myapplication1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class MyFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_my, container, false)
        val numTxt = view.findViewById<TextView>(R.id.fragment_num_txt)
        val number = arguments?.getInt("num", -1) ?: -1
        if (number != -1) {
            numTxt.text = "Fragment number: $number"
        } else {
            numTxt.text = "Fragment number: NULL"
        }
        return view
    }

    companion object {
        fun newInstance(num: Int): MyFragment {
            val fragment = MyFragment()
            val args = Bundle()
            args.putInt("num", num)
            fragment.arguments = args
            return fragment
        }
    }
}