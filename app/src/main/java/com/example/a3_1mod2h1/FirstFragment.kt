package com.example.a3_1mod2h1

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a3_1mod2h1.databinding.FragmentFirstBinding
import kotlinx.coroutines.launch

class FirstFragment : Fragment() {

    private var _binding:
            FragmentFirstBinding? = null

    private val binding
        get() = _binding!!


    private val messages =
        mutableListOf<ChatMessage>()


    private lateinit var chatAdapter:
            ChatAdapter


    private val apiAdapter =
        ApiAdapter()


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            FragmentFirstBinding.inflate(
                inflater,
                container,
                false
            )

        return binding.root
    }


    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(
            view,
            savedInstanceState
        )

        setupRecyclerView()

        setupListeners()

        showWelcomeMessage()
    }


    private fun setupRecyclerView() {

        chatAdapter =
            ChatAdapter(messages)

        binding.recyclerChat.layoutManager =
            LinearLayoutManager(
                requireContext()
            )

        binding.recyclerChat.adapter =
            chatAdapter
    }


    private fun setupListeners() {

        binding.btnSend.isEnabled = false


        binding.etMessage
            .doAfterTextChanged { text ->

                binding.btnSend.isEnabled =
                    !text.isNullOrBlank()
            }


        binding.btnSend.setOnClickListener {

            sendMessage()
        }


        binding.etMessage
            .setOnEditorActionListener {

                    _, _, _ ->

                sendMessage()

                true
            }


        binding.btnClear.setOnClickListener {

            clearConversation()
        }
    }


    private fun showWelcomeMessage() {

        if (messages.isEmpty()) {

            addBotMessage(
                "Hi! I'm Grok AI 👋\n\n" +
                        "Ask me anything. I can help " +
                        "with coding, explanations, " +
                        "ideas and general questions."
            )
        }
    }


    private fun sendMessage() {

        val message =
            binding.etMessage
                .text
                ?.toString()
                ?.trim()
                .orEmpty()


        if (message.isEmpty()) {

            return
        }


        // Add user message
        addUserMessage(message)


        // Clear input
        binding.etMessage.setText("")


        // Hide keyboard
        hideKeyboard()


        // Show typing
        addTypingMessage()


        // Disable send
        binding.btnSend.isEnabled =
            false


        binding.progressBar.visibility =
            View.VISIBLE


        // Prepare history
        val history =
            messages
                .filter {
                    !it.isTyping
                }
                .dropLast(1)
                .takeLast(20)
                .map {

                    HistoryItem(

                        role =
                            if (it.isUser)
                                "user"
                            else
                                "assistant",

                        content =
                            it.text
                    )
                }


        viewLifecycleOwner
            .lifecycleScope
            .launch {

                val result =
                    apiAdapter.sendMessage(
                        message,
                        history
                    )


                removeTypingMessage()


                binding.progressBar.visibility =
                    View.GONE


                result.onSuccess { reply ->

                    addBotMessage(reply)
                }


                result.onFailure { error ->

                    addBotMessage(

                        "Sorry, I couldn't connect " +
                                "to the AI server.\n\n" +

                                "Please make sure Flask " +
                                "is running.\n\n" +

                                "Error: " +
                                (
                                        error.message
                                            ?: "Unknown error"
                                        )
                    )
                }


                binding.btnSend.isEnabled =
                    !binding.etMessage
                        .text
                        .isNullOrBlank()
            }
    }


    private fun addUserMessage(
        text: String
    ) {

        messages.add(

            ChatMessage(

                text = text,

                isUser = true
            )
        )

        chatAdapter.notifyItemInserted(
            messages.lastIndex
        )

        scrollToBottom()
    }


    private fun addBotMessage(
        text: String
    ) {

        messages.add(

            ChatMessage(

                text = text,

                isUser = false
            )
        )

        chatAdapter.notifyItemInserted(
            messages.lastIndex
        )

        scrollToBottom()
    }


    private fun addTypingMessage() {

        messages.add(

            ChatMessage(

                text = "Grok is typing...",

                isUser = false,

                isTyping = true
            )
        )

        chatAdapter.notifyItemInserted(
            messages.lastIndex
        )

        scrollToBottom()
    }


    private fun removeTypingMessage() {

        val index =
            messages.indexOfFirst {

                it.isTyping
            }


        if (index >= 0) {

            messages.removeAt(index)

            chatAdapter.notifyItemRemoved(
                index
            )
        }
    }


    private fun clearConversation() {

        messages.clear()

        chatAdapter.notifyDataSetChanged()

        showWelcomeMessage()

        Toast.makeText(

            requireContext(),

            "Conversation cleared",

            Toast.LENGTH_SHORT

        ).show()
    }


    private fun scrollToBottom() {

        binding.recyclerChat.post {

            if (
                chatAdapter.itemCount > 0
            ) {

                binding.recyclerChat
                    .scrollToPosition(
                        chatAdapter.itemCount - 1
                    )
            }
        }
    }


    private fun hideKeyboard() {

        val inputMethodManager =
            requireContext()
                .getSystemService(
                    Context.INPUT_METHOD_SERVICE
                ) as InputMethodManager


        inputMethodManager
            .hideSoftInputFromWindow(

                binding
                    .etMessage
                    .windowToken,

                0
            )
    }


    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }
}