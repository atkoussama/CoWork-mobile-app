package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.myapplication.adapter.ConversationAdapter;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Conversation;

import java.util.ArrayList;
import java.util.List;

public class MessagesFragment extends Fragment {

    private ListView lvConversations;
    private EditText searchView;
    private DBHelper dbHelper;
    private ConversationAdapter adapter;
    private List<Conversation> allConversations;
    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            loadConversations();
            refreshHandler.postDelayed(this, 1000);
        }
    };

    public MessagesFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_messages, container, false);

        try {
            if (getContext() == null) {
                return view;
            }

            lvConversations = view.findViewById(R.id.lv_conversations);
            searchView = view.findViewById(R.id.search_conversations);
            dbHelper = new DBHelper(getContext());

            if (lvConversations == null || searchView == null || dbHelper == null) {
                Toast.makeText(getContext(), "Erreur: éléments d'interface non trouvés", Toast.LENGTH_SHORT).show();
                return view;
            }

            // Initialize empty list
            allConversations = new ArrayList<>();
            adapter = new ConversationAdapter(getContext(), new ArrayList<>(allConversations));
            lvConversations.setAdapter(adapter);

            // Load conversations
            loadConversations();

            // Setup search with TextWatcher
            searchView.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterConversations(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            if (getContext() != null) {
                Toast.makeText(getContext(), "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }

        return view;
    }

    private void loadConversations() {
        try {
            if (getContext() == null || dbHelper == null) {
                return;
            }

            SharedPreferences prefs = getContext().getSharedPreferences("CoworkingApp", 0);
            int userId = prefs.getInt("userId", -1);

            if (userId != -1 && dbHelper != null) {
                // Load conversations on background thread
                new Thread(() -> {
                    final List<Conversation> conversations = dbHelper.getConversationsForUser(userId);
                    
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            allConversations = conversations;
                            if (allConversations == null) {
                                allConversations = new ArrayList<>();
                            }
                            if (adapter == null) {
                                adapter = new ConversationAdapter(getContext(), new ArrayList<>());
                                lvConversations.setAdapter(adapter);
                            }
                            adapter.replaceConversations(allConversations);
                        });
                    }
                }).start();
            } else {
                Toast.makeText(getContext(), "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (getContext() != null) {
                Toast.makeText(getContext(), "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void filterConversations(String query) {
        try {
            List<Conversation> filtered = new ArrayList<>();
            if (allConversations != null) {
                for (Conversation c : allConversations) {
                    if (c.getUserName() != null && c.getUserName().toLowerCase().contains(query.toLowerCase())) {
                        filtered.add(c);
                    }
                }
            }
            if (adapter == null) {
                adapter = new ConversationAdapter(getContext(), new ArrayList<>());
                lvConversations.setAdapter(adapter);
            }
            adapter.replaceConversations(filtered);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadConversations();
        refreshHandler.postDelayed(refreshRunnable, 1000);
    }

    @Override
    public void onPause() {
        super.onPause();
        refreshHandler.removeCallbacks(refreshRunnable);
    }
}



