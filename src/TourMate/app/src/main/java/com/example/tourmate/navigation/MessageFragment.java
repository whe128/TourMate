package com.example.tourmate.navigation;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.example.tourmate.R;

import adaptors.MessageAdaptor;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import control.CallBack;
import control.MessageSystem;
import control.UserSystem;
import control.impl.MessageSystemConcrete;
import control.impl.UserSystemConcrete;
import dataBase.DataBaseContext;
import model.InMessage;
import model.Message;
import model.OutMessage;

/**
 * MessageFragment is responsible for displaying a list of users in a chat/message format.
 * This fragment is used as part of the HomePageActivity and is activated when the user selects
 * the 'message' icon from the navigation bar.
 */
public class MessageFragment extends Fragment {
    //UI component
    RecyclerView messageRecyclerView;
    private Button inboxButton, outboxButton;

    //system component
    MessageSystem messageSystem;
    DataBaseContext dataBaseContext;
    UserSystem userSystem;

    // List to store all available Message, for MessageAdaptor
    ArrayList<Message> adaptorList = new ArrayList<>();

    //to ensure which message should get, in or our
    boolean isInbox = true;

    //to control whether we should stop or pause for the flush thread
    boolean isRunning = false;
    volatile boolean isPaused = false;
    Thread flushMessageThread;


    /**
     * Called to have the fragment instantiate its user interface view.
     * It sets up a RecyclerView with a linear layout to display users that can send the message to.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_message, container, false);
        initUI(view);
        initSystem();
        initRecyclerView();
        //default is inbox message
        getInboxMessage();
        setupButtons();
        //init the flush thread
        initThreadFlush();

        return view;
    }

    /**
     * flush the message box, when return to the fragment
     */
    @Override
    public void onResume() {
        super.onResume();
        //flush the box to get the new message
        DataBaseContext context = DataBaseContext.getInstance();
        //only the context is ready then can query in the resume
        if (context.isReady()) {
            if (isInbox) {
                getInboxMessage();
            } else {
                getOutBoxMessage();
            }
        }
        //cancel the pause
        isPaused = false;

        //if thread has died, init again
        if (flushMessageThread == null || !flushMessageThread.isAlive()) {
            initThreadFlush();
        }
    }

    /**
     * mainly set the thread pause
     */
    @Override
    public void onPause() {
        super.onPause();
        isPaused = true;
    }

    /**
     * mainly stop the thread
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //set the while flag be false，stop the thread
        isRunning = false;
    }

    /**
     * Initialises the UI components from the layout.
     *
     * @param view The root view of the fragment.
     */
    private void initUI(View view) {
        messageRecyclerView = view.findViewById(R.id.frag_message_recyclerview);
        inboxButton = view.findViewById(R.id.frag_message_in_box);
        outboxButton = view.findViewById(R.id.frag_message_out_box);
    }

    /**
     * Sets up button click listeners to toggle between inbox and outbox views.
     */
    private void setupButtons() {
        inboxButton.setOnClickListener(v -> {
            getInboxMessage();
            isInbox = true;
        });

        outboxButton.setOnClickListener(v -> {
            getOutBoxMessage();
            isInbox = false;
        });
    }

    /**
     * init the system for messageSystem, userSystem, and dataBaseContext
     */
    private void initSystem(){
        messageSystem = MessageSystemConcrete.getInstance();
        dataBaseContext = DataBaseContext.getInstance();
        userSystem = UserSystemConcrete.getInstance();
    }

    /**
     * Sets up the RecyclerView with a linear layout and binds the message adapter.
     */
    private void initRecyclerView(){
        // Setting up the comments
        messageRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL,false));
        messageRecyclerView.setAdapter(new MessageAdaptor(adaptorList));
    }

    /**
     * Update the message List to show the new message on the RecyclerView, also notify the adapter
     * @param list The new list of messages to display in the RecyclerView.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void updateRecyclerList(List<Message> list){
        adaptorList.clear();
        adaptorList.addAll(list);
        Objects.requireNonNull(messageRecyclerView.getAdapter()).notifyDataSetChanged();
    }

    /**
     * Retrieves the user's outbox messages and updates the RecyclerView with the retrieved messages.
     * This method first registers success and failure callbacks for the message retrieval process,
     * then run the method to get message
     */
    private void getOutBoxMessage(){
        fetchMessages(OutMessage.class);
    }

    /**
     * Retrieves the user's inBox messages and updates the RecyclerView with the retrieved messages.
     * This method first registers success and failure callbacks for the message retrieval process,
     * then run the method to get message
     */
    private void getInboxMessage() {
        fetchMessages(InMessage.class);
    }

    /**
     * Fetches and filters messages based on the provided message type.
     *
     * @param messageType The type of messages to filter (inbox or outbox).
     */
    @SuppressLint("NotifyDataSetChanged")
    private void fetchMessages(Class<? extends Message> messageType) {
        CallBack success = result -> {
            dataBaseContext.completeQuery();
            List<Message> filteredMessages = filterMessagesByType((List<Message>) result, messageType);
            updateRecyclerList(filteredMessages);
            dataBaseContext.getQueryResult();
        };

        CallBack fail = result -> {
            dataBaseContext.completeQuery();
            requireActivity().runOnUiThread(() -> showToast(R.string.retrieval_message_fail));
            dataBaseContext.getQueryResult();
        };

        messageSystem.registerGetMessagesCallBack(success, fail);
        fetchMessagesFromDatabase();
    }

    /**
     * Filters messages by type (inbox or outbox) and removes messages from blocked users.
     *
     * @param messages    The original list of messages.
     * @param messageType The type of message to filter (inbox or outbox).
     * @return A filtered list of messages.
     */
    private List<Message> filterMessagesByType(List<Message> messages, Class<? extends Message> messageType) {
        List<Message> filteredMessages = new ArrayList<>();
        for (Message message : messages) {
            if (messageType.isInstance(message) && !isUserBlocked(message.getOtherUserID())) {
                filteredMessages.add(message);
            }
        }
        return filteredMessages;
    }

    /**
     * Checks if the user is blocked.
     *
     * @param userId The ID of the user.
     * @return True if the user is blocked, otherwise false.
     */
    private boolean isUserBlocked(int userId) {
        return userSystem.getBlockUserList().contains(userId);
    }

    /**
     * Retrieves messages from the database if the context is ready.
     */
    private void fetchMessagesFromDatabase() {
        if (dataBaseContext.isReady()) {
            int userId = userSystem.getLoggedUser().getUid();
            dataBaseContext.startQuery();
            messageSystem.getMessages(userId);
        } else {
            requireActivity().runOnUiThread(() -> showToast(R.string.busy_dataBase));
        }
    }


    /**
     * Displays a toast message with the provided string resource ID.
     *
     * @param messageResId The resource ID of the message to display.
     */
    private void showToast(int messageResId) {
        Toast.makeText(getContext(), messageResId, Toast.LENGTH_SHORT).show();
    }

    /**
     * use the thread to implement the data stream, flush the message
     */
    public void initThreadFlush(){
        isRunning = true;
        Runnable flushMessageRunnable = () -> {
            while (isRunning) {

                if (isPaused) {
                    sleepThread(1000);
                    //if pause continue the pause
                    continue;
                }

                //time cycle of the task
                sleepThread(5000);
                //avoid the activity is null and effect the android activity process
                if (getActivity() != null) {
                    //the main part of thread task
                    requireActivity().runOnUiThread(() ->  showToast(R.string.flush));

                    if (isInbox) {
                        getInboxMessage();
                    } else {
                        getOutBoxMessage();
                    }
                }
            }
        };
        flushMessageThread = new Thread(flushMessageRunnable);
        flushMessageThread.start();
    }

    /**
     * Puts the thread to sleep for the specified duration.
     *
     * @param millis The sleep duration in milliseconds.
     */
    private void sleepThread(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
