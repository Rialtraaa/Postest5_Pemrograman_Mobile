package com.fakhri.pertemuan5

import android.view.*
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.widget.PopupMenu

class AdapterTl(
    private val tlList: MutableList<ItemTl>,
    private val onEdit: (ItemTl) -> Unit,
    private val onDelete: (ItemTl) -> Unit
) : RecyclerView.Adapter<AdapterTl.TlViewHolder>() {

    inner class TlViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProfile: ImageView = itemView.findViewById(R.id.imgProfile)
        val tvUsername: TextView = itemView.findViewById(R.id.tvUsername)
        val imgPost: ImageView = itemView.findViewById(R.id.imgPost)
        val tvCaption: TextView = itemView.findViewById(R.id.tvCaption)
        val btnMenu: ImageView = itemView.findViewById(R.id.btnMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TlViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.tl_item, parent, false)
        return TlViewHolder(view)
    }

    override fun onBindViewHolder(holder: TlViewHolder, position: Int) {
        val item = tlList[position]
        holder.imgProfile.setImageResource(item.profileImage)
        holder.tvUsername.text = item.username
        holder.imgPost.apply {
            if (item.postImageUri != null) {
                setImageURI(item.postImageUri)
            } else {
                setImageResource(item.postImage)
            }
        }
        holder.tvCaption.text = item.caption

        holder.btnMenu.setOnClickListener {
            val popup = PopupMenu(holder.itemView.context, it)
            popup.menuInflater.inflate(R.menu.menu, popup.menu)
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_edit -> onEdit(item)
                    R.id.action_delete -> onDelete(item)
                }
                true
            }
            popup.show()
        }
    }

    override fun getItemCount(): Int = tlList.size
}