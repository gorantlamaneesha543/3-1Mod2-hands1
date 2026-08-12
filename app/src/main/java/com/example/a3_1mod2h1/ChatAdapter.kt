package com.example.a3_1mod2h1

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(
    private val messages: MutableList<ChatMessage>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {

        private const val TYPE_USER = 1

        private const val TYPE_BOT = 2

        private const val TYPE_TYPING = 3
    }

    override fun getItemViewType(
        position: Int
    ): Int {

        val message =
            messages[position]

        return when {

            message.isTyping ->
                TYPE_TYPING

            message.isUser ->
                TYPE_USER

            else ->
                TYPE_BOT
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {

        val inflater =
            LayoutInflater.from(
                parent.context
            )

        return when (viewType) {

            TYPE_USER -> {

                val view =
                    inflater.inflate(
                        R.layout.item_message_user,
                        parent,
                        false
                    )

                UserViewHolder(view)
            }

            TYPE_TYPING -> {

                val view =
                    inflater.inflate(
                        R.layout.item_typing,
                        parent,
                        false
                    )

                BotViewHolder(view)
            }

            else -> {

                val view =
                    inflater.inflate(
                        R.layout.item_message_bot,
                        parent,
                        false
                    )

                BotViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {

        val message =
            messages[position]

        when (holder) {

            is UserViewHolder -> {

                holder.message.text =
                    message.text
            }

            is BotViewHolder -> {

                holder.message.text =
                    message.text
            }
        }
    }

    override fun getItemCount(): Int =
        messages.size


    class UserViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(
        itemView
    ) {

        val message: TextView =
            itemView.findViewById(
                R.id.tvUserMessage
            )
    }


    class BotViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(
        itemView
    ) {

        val message: TextView =
            itemView.findViewById(
                R.id.tvBotMessage
            )
    }
}