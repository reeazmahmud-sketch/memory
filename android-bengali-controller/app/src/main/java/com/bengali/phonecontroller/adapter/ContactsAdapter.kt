package com.bengali.phonecontroller.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bengali.phonecontroller.ContactItem
import com.bengali.phonecontroller.R

class ContactsAdapter(
    private val contacts: MutableList<ContactItem>,
    private val onCall: (ContactItem) -> Unit,
    private val onSMS: (ContactItem) -> Unit,
    private val onSpeak: (ContactItem) -> Unit
) : RecyclerView.Adapter<ContactsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvPhone: TextView = view.findViewById(R.id.tvPhone)
        val btnCall: ImageButton = view.findViewById(R.id.btnCall)
        val btnSMS: ImageButton = view.findViewById(R.id.btnSMS)
        val btnSpeak: ImageButton = view.findViewById(R.id.btnSpeak)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val contact = contacts[position]
        holder.tvName.text = contact.name
        holder.tvPhone.text = contact.phone
        holder.btnCall.setOnClickListener { onCall(contact) }
        holder.btnSMS.setOnClickListener { onSMS(contact) }
        holder.btnSpeak.setOnClickListener { onSpeak(contact) }
    }

    override fun getItemCount() = contacts.size

    fun updateList(newList: List<ContactItem>) {
        contacts.clear()
        contacts.addAll(newList)
        notifyDataSetChanged()
    }
}
