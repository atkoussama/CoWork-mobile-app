package com.example.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Booking;
import com.example.myapplication.model.Conversation;
import com.example.myapplication.utils.NotificationHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_NOTIFICATIONS_PERMISSION = 1001;
    private static final long NOTIFICATION_POLL_INTERVAL_MS = 5000;

    private BottomNavigationView bottomNav;
    private FragmentManager fragmentManager;
    private DBHelper dbHelper;
    private NotificationHelper notificationHelper;
    private final Handler notificationHandler = new Handler(Looper.getMainLooper());
    private final Runnable notificationRunnable = new Runnable() {
        @Override
        public void run() {
            checkAndNotify();
            notificationHandler.postDelayed(this, NOTIFICATION_POLL_INTERVAL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved language
        SharedPreferences prefs = getSharedPreferences("CoworkingApp", MODE_PRIVATE);
        String appLanguage = prefs.getString("appLanguage", "fr");
        setAppLanguage(appLanguage);

        // Check for login status
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (!isLoggedIn) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        notificationHelper = new NotificationHelper(this);
        requestNotificationPermissionIfNeeded();

        bottomNav = findViewById(R.id.bottom_navigation);
        fragmentManager = getSupportFragmentManager();

        // Load home fragment by default
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        // Handle bottom navigation item selection
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            
            if (item.getItemId() == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (item.getItemId() == R.id.nav_listings) {
                selectedFragment = new MyListingsFragment();
            } else if (item.getItemId() == R.id.nav_messages) {
                selectedFragment = new MessagesFragment();
            } else if (item.getItemId() == R.id.nav_bookings) {
                selectedFragment = new ReservationsFragment();
            } else if (item.getItemId() == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });
    }

    private void setAppLanguage(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);
        
        Configuration config = getResources().getConfiguration();
        config.setLocale(locale);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            createConfigurationContext(config);
        }
        
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }

    private void loadFragment(Fragment fragment) {
        fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkAndNotify();
        notificationHandler.postDelayed(notificationRunnable, NOTIFICATION_POLL_INTERVAL_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        notificationHandler.removeCallbacks(notificationRunnable);
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_NOTIFICATIONS_PERMISSION);
            }
        }
    }

    private void checkAndNotify() {
        SharedPreferences prefs = getSharedPreferences("CoworkingApp", MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);
        if (userId == -1) {
            return;
        }

        new Thread(() -> {
            List<Conversation> conversations = dbHelper.getConversationsForUser(userId);
            List<Booking> bookingRequests = dbHelper.getBookingRequestsForProvider(userId);

            SharedPreferences localPrefs = getSharedPreferences("CoworkingApp", MODE_PRIVATE);
            SharedPreferences.Editor editor = localPrefs.edit();

            long lastBookingId = localPrefs.getLong("notif_booking_request_max_id", 0);
            long maxBookingId = lastBookingId;

            if (bookingRequests != null) {
                for (Booking booking : bookingRequests) {
                    if (booking.getId() > lastBookingId) {
                        notificationHelper.notifyBookingRequest(
                                booking.getSpaceName(),
                                booking.getClientName(),
                                booking.getDate(),
                                booking.getStartTime()
                        );
                        if (booking.getId() > maxBookingId) {
                            maxBookingId = booking.getId();
                        }
                    }
                }
            }

            if (maxBookingId != lastBookingId) {
                editor.putLong("notif_booking_request_max_id", maxBookingId);
            }

            if (conversations != null) {
                for (Conversation conversation : conversations) {
                    if (conversation.getUnreadCount() <= 0) {
                        continue;
                    }
                    String key = "notif_msg_ts_" + conversation.getUserId();
                    long lastTs = localPrefs.getLong(key, 0);
                    long ts = conversation.getLastTimestamp();
                    if (ts > lastTs) {
                        notificationHelper.notifyNewMessage(
                                conversation.getUserName(),
                                conversation.getLastMessage()
                        );
                        editor.putLong(key, ts);
                    }
                }
            }

            editor.apply();
        }).start();
    }
}
