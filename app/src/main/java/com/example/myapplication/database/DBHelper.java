package com.example.myapplication.database;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import com.example.myapplication.model.Booking;
import com.example.myapplication.model.Conversation;
import com.example.myapplication.model.Message;
import com.example.myapplication.model.Space;
import com.example.myapplication.model.User;
import com.example.myapplication.network.ApiClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class DBHelper {

    private static final String TAG = "DBHelper";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    public DBHelper(Context context) {
        // No local database. All operations are remote.
    }

    private JSONObject callApi(JSONObject payload) {
        try {
            Future<JSONObject> future = EXECUTOR.submit(() -> {
                String response = ApiClient.post("index.php", payload.toString());
                if (response == null || response.isEmpty()) {
                    return null;
                }
                return new JSONObject(response);
            });
            return future.get();
        } catch (Exception e) {
            Log.e(TAG, "API call failed", e);
            return null;
        }
    }

    private boolean isSuccess(JSONObject response) {
        return response != null && response.optBoolean("success", false);
    }

    private JSONObject getDataObject(JSONObject response) {
        return response != null ? response.optJSONObject("data") : null;
    }

    private JSONArray getDataArray(JSONObject response) {
        return response != null ? response.optJSONArray("data") : null;
    }

    private Space spaceFromJson(JSONObject obj) {
        if (obj == null) return null;
        int id = obj.optInt("id", 0);
        String name = obj.optString("name", "");
        String type = obj.optString("type", "");
        String price = obj.optString("price", "");
        String location = obj.optString("location", "");
        String description = obj.optString("description", "");
        int maxPersons = obj.optInt("max_persons", 0);
        int userId = obj.optInt("user_id", 0);
        return new Space(id, name, type, price, location, description, maxPersons, userId);
    }

    private Booking bookingFromJson(JSONObject obj) {
        if (obj == null) return null;
        int id = obj.optInt("id", 0);
        int spaceId = obj.optInt("space_id", 0);
        int clientId = obj.optInt("client_id", 0);
        int providerId = obj.optInt("provider_id", 0);
        String status = obj.optString("status", "");
        String date = obj.optString("date", "");
        String startTime = obj.optString("start_time", "");
        String endTime = obj.optString("end_time", "");
        String description = obj.optString("description", "");
        String spaceName = obj.optString("space_name", "");
        String clientName = obj.optString("client_name", "");

        return new Booking(
                id,
                spaceId,
                clientId,
                providerId,
                spaceName,
                clientName,
                status,
                date,
                startTime,
                endTime,
                description
        );
    }

    private Message messageFromJson(JSONObject obj) {
        if (obj == null) return null;
        int id = obj.optInt("id", 0);
        int senderId = obj.optInt("sender_id", 0);
        int receiverId = obj.optInt("receiver_id", 0);
        String senderName = obj.optString("sender_name", "");
        String receiverName = obj.optString("receiver_name", "");
        String content = obj.optString("content", "");
        long timestamp = obj.optLong("timestamp", 0L);
        boolean isRead = obj.optInt("is_read", 0) == 1;

        return new Message(id, senderId, receiverId, senderName, receiverName, content, timestamp, isRead);
    }

    // Register a new user
    public boolean registerUser(User user) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "register_user");
            payload.put("name", user.getName());
            payload.put("email", user.getEmail());
            payload.put("phone", user.getPhone());
            payload.put("password", user.getPassword());
            payload.put("role", user.getRole());

            JSONObject response = callApi(payload);
            return isSuccess(response);
        } catch (Exception e) {
            Log.e(TAG, "registerUser failed", e);
            return false;
        }
    }

    // Login user (check email and password)
    public User loginUser(String email, String password) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "login_user");
            payload.put("email", email);
            payload.put("password", password);

            JSONObject response = callApi(payload);
            if (!isSuccess(response)) return null;
            JSONObject data = getDataObject(response);
            if (data == null) return null;

            return new User(
                    data.optInt("id", 0),
                    data.optString("name", ""),
                    data.optString("email", ""),
                    data.optString("phone", ""),
                    data.optString("password", ""),
                    data.optString("role", ""),
                    buildProfilePicUrl(data.optString("profile_pic", ""))
            );
        } catch (Exception e) {
            Log.e(TAG, "loginUser failed", e);
            return null;
        }
    }

    // Check if email already exists
    public boolean emailExists(String email) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "email_exists");
            payload.put("email", email);

            JSONObject response = callApi(payload);
            JSONObject data = getDataObject(response);
            return data != null && data.optBoolean("exists", false);
        } catch (Exception e) {
            Log.e(TAG, "emailExists failed", e);
            return false;
        }
    }

    // Get user by email
    public User getUserByEmail(String email) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_user_by_email");
            payload.put("email", email);

            JSONObject response = callApi(payload);
            if (!isSuccess(response)) return null;
            JSONObject data = getDataObject(response);
            if (data == null) return null;

            return new User(
                    data.optInt("id", 0),
                    data.optString("name", ""),
                    data.optString("email", ""),
                    data.optString("phone", ""),
                    data.optString("password", ""),
                    data.optString("role", ""),
                    buildProfilePicUrl(data.optString("profile_pic", ""))
            );
        } catch (Exception e) {
            Log.e(TAG, "getUserByEmail failed", e);
            return null;
        }
    }

    public void updateUserProfile(String email, String name, String phone) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "update_user_profile");
            payload.put("email", email);
            payload.put("name", name);
            payload.put("phone", phone);
            callApi(payload);
        } catch (Exception e) {
            Log.e(TAG, "updateUserProfile failed", e);
        }
    }

    // Add a new space/listing
    public long addSpace(String name, String type, String price, String location, int userId, String description, int maxPersons) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "add_space");
            payload.put("name", name);
            payload.put("type", type);
            payload.put("price", price);
            payload.put("location", location);
            payload.put("user_id", userId);
            payload.put("description", description);
            payload.put("max_persons", maxPersons);

            JSONObject response = callApi(payload);
            JSONObject data = getDataObject(response);
            return data != null ? data.optInt("id", -1) : -1;
        } catch (Exception e) {
            Log.e(TAG, "addSpace failed", e);
            return -1;
        }
    }

    public void updateSpace(int spaceId, String name, String location, String description, String price, String type, int maxPersons) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "update_space");
            payload.put("space_id", spaceId);
            payload.put("name", name);
            payload.put("location", location);
            payload.put("description", description);
            payload.put("price", price);
            payload.put("type", type);
            payload.put("max_persons", maxPersons);
            callApi(payload);
        } catch (Exception e) {
            Log.e(TAG, "updateSpace failed", e);
        }
    }

    public void deleteSpace(int spaceId) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "delete_space");
            payload.put("space_id", spaceId);
            callApi(payload);
        } catch (Exception e) {
            Log.e(TAG, "deleteSpace failed", e);
        }
    }

    // Unused with remote API
    public Cursor getAllSpaces() {
        return null;
    }

    // Unused with remote API
    public Cursor getSpaceById(int spaceId) {
        return null;
    }

    // Get space as Space object by ID
    public Space getSpaceObjectById(int spaceId) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_space_by_id");
            payload.put("space_id", spaceId);

            JSONObject response = callApi(payload);
            if (!isSuccess(response)) return null;
            return spaceFromJson(getDataObject(response));
        } catch (Exception e) {
            Log.e(TAG, "getSpaceObjectById failed", e);
            return null;
        }
    }

    // Get all spaces as List
    public List<Space> getAllSpacesAsList() {
        List<Space> spaces = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_all_spaces");

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return spaces;

            for (int i = 0; i < data.length(); i++) {
                Space space = spaceFromJson(data.optJSONObject(i));
                if (space != null) spaces.add(space);
            }
        } catch (Exception e) {
            Log.e(TAG, "getAllSpacesAsList failed", e);
        }
        return spaces;
    }

    // Get spaces by user ID
    public List<Space> getSpacesByUserId(int userId) {
        List<Space> spaces = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_spaces_by_user_id");
            payload.put("user_id", userId);

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return spaces;

            for (int i = 0; i < data.length(); i++) {
                Space space = spaceFromJson(data.optJSONObject(i));
                if (space != null) spaces.add(space);
            }
        } catch (Exception e) {
            Log.e(TAG, "getSpacesByUserId failed", e);
        }
        return spaces;
    }

    // Add a new booking
    public long addBooking(int spaceId, int clientId, int providerId, String date, String startTime, String endTime, String description) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "add_booking");
            payload.put("space_id", spaceId);
            payload.put("client_id", clientId);
            payload.put("provider_id", providerId);
            payload.put("status", "en_attente");
            payload.put("date", date);
            payload.put("start_time", startTime);
            payload.put("end_time", endTime);
            payload.put("description", description);

            JSONObject response = callApi(payload);
            JSONObject data = getDataObject(response);
            return data != null ? data.optInt("id", -1) : -1;
        } catch (Exception e) {
            Log.e(TAG, "addBooking failed", e);
            return -1;
        }
    }

    // Get bookings for a client
    public List<Booking> getBookingsForClient(int clientId) {
        List<Booking> bookings = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_bookings_for_client");
            payload.put("client_id", clientId);

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return bookings;

            for (int i = 0; i < data.length(); i++) {
                Booking booking = bookingFromJson(data.optJSONObject(i));
                if (booking != null) bookings.add(booking);
            }
        } catch (Exception e) {
            Log.e(TAG, "getBookingsForClient failed", e);
        }
        return bookings;
    }

    // Get booking requests for a provider
    public List<Booking> getBookingRequestsForProvider(int providerId) {
        List<Booking> bookings = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_booking_requests_for_provider");
            payload.put("provider_id", providerId);

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return bookings;

            for (int i = 0; i < data.length(); i++) {
                Booking booking = bookingFromJson(data.optJSONObject(i));
                if (booking != null) bookings.add(booking);
            }
        } catch (Exception e) {
            Log.e(TAG, "getBookingRequestsForProvider failed", e);
        }
        return bookings;
    }

    // Get bookings for a space
    public List<Booking> getBookingsForSpace(int spaceId) {
        List<Booking> bookings = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_bookings_for_space");
            payload.put("space_id", spaceId);

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return bookings;

            for (int i = 0; i < data.length(); i++) {
                Booking booking = bookingFromJson(data.optJSONObject(i));
                if (booking != null) bookings.add(booking);
            }
        } catch (Exception e) {
            Log.e(TAG, "getBookingsForSpace failed", e);
        }
        return bookings;
    }

    // Get single booking by ID
    public Booking getBookingById(int bookingId) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_booking_by_id");
            payload.put("booking_id", bookingId);

            JSONObject response = callApi(payload);
            if (!isSuccess(response)) return null;
            return bookingFromJson(getDataObject(response));
        } catch (Exception e) {
            Log.e(TAG, "getBookingById failed", e);
            return null;
        }
    }

    // Get space name by ID
    public String getSpaceNameById(int spaceId) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_space_name_by_id");
            payload.put("space_id", spaceId);

            JSONObject response = callApi(payload);
            JSONObject data = getDataObject(response);
            return data != null ? data.optString("name", "") : "";
        } catch (Exception e) {
            Log.e(TAG, "getSpaceNameById failed", e);
            return "";
        }
    }

    // Get user name by ID
    public String getUserNameById(int userId) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_user_name_by_id");
            payload.put("user_id", userId);

            JSONObject response = callApi(payload);
            JSONObject data = getDataObject(response);
            return data != null ? data.optString("name", "") : "";
        } catch (Exception e) {
            Log.e(TAG, "getUserNameById failed", e);
            return "";
        }
    }

    // Update booking status
    public boolean updateBookingStatus(int bookingId, String status) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "update_booking_status");
            payload.put("booking_id", bookingId);
            payload.put("status", status);

            JSONObject response = callApi(payload);
            return isSuccess(response);
        } catch (Exception e) {
            Log.e(TAG, "updateBookingStatus failed", e);
            return false;
        }
    }

    // Delete a booking
    public boolean deleteBooking(int bookingId) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "delete_booking");
            payload.put("booking_id", bookingId);

            JSONObject response = callApi(payload);
            return isSuccess(response);
        } catch (Exception e) {
            Log.e(TAG, "deleteBooking failed", e);
            return false;
        }
    }

    // Add a new message
    public long addMessage(int senderId, int receiverId, String content) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "add_message");
            payload.put("sender_id", senderId);
            payload.put("receiver_id", receiverId);
            payload.put("content", content);
            payload.put("timestamp", System.currentTimeMillis());
            payload.put("is_read", 0);

            JSONObject response = callApi(payload);
            JSONObject data = getDataObject(response);
            return data != null ? data.optInt("id", -1) : -1;
        } catch (Exception e) {
            Log.e(TAG, "addMessage failed", e);
            return -1;
        }
    }

    // Get conversations for a user (unique conversations with last message)
    public List<Conversation> getConversationsForUser(int userId) {
        List<Conversation> conversations = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_conversations_for_user");
            payload.put("user_id", userId);

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return conversations;

            for (int i = 0; i < data.length(); i++) {
                JSONObject obj = data.optJSONObject(i);
                if (obj == null) continue;

                int otherUserId = obj.optInt("other_user_id", 0);
                String userName = obj.optString("user_name", "");
                String profilePicUrl = buildProfilePicUrl(obj.optString("profile_pic", ""));
                String lastMessage = obj.optString("last_message", "");
                long timestamp = obj.optLong("last_timestamp", 0L);
                int unreadCount = obj.optInt("unread_count", 0);

                conversations.add(new Conversation(otherUserId, userName, profilePicUrl, lastMessage, timestamp, unreadCount));
            }
        } catch (Exception e) {
            Log.e(TAG, "getConversationsForUser failed", e);
        }
        return conversations;
    }

    // Get messages between two users
    public List<Message> getMessagesBetweenUsers(int userId1, int userId2) {
        List<Message> messages = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_messages_between_users");
            payload.put("user_id_1", userId1);
            payload.put("user_id_2", userId2);

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return messages;

            for (int i = 0; i < data.length(); i++) {
                Message message = messageFromJson(data.optJSONObject(i));
                if (message != null) messages.add(message);
            }
        } catch (Exception e) {
            Log.e(TAG, "getMessagesBetweenUsers failed", e);
        }
        return messages;
    }

    // Mark messages as read
    public boolean markMessagesAsRead(int receiverId, int senderId) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "mark_messages_as_read");
            payload.put("receiver_id", receiverId);
            payload.put("sender_id", senderId);

            JSONObject response = callApi(payload);
            return isSuccess(response);
        } catch (Exception e) {
            Log.e(TAG, "markMessagesAsRead failed", e);
            return false;
        }
    }

    // Delete all messages between two users
    public boolean deleteMessagesBetweenUsers(int userId1, int userId2) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "delete_messages_between_users");
            payload.put("user_id_1", userId1);
            payload.put("user_id_2", userId2);

            JSONObject response = callApi(payload);
            return isSuccess(response);
        } catch (Exception e) {
            Log.e(TAG, "deleteMessagesBetweenUsers failed", e);
            return false;
        }
    }

    // Add image for a space
    public long addSpaceImage(int spaceId, String imageUri) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "add_space_image");
            payload.put("space_id", spaceId);
            payload.put("image_uri", imageUri);

            JSONObject response = callApi(payload);
            JSONObject data = getDataObject(response);
            return data != null ? data.optInt("id", -1) : -1;
        } catch (Exception e) {
            Log.e(TAG, "addSpaceImage failed", e);
            return -1;
        }
    }

    // Get images for a space
    public List<String> getSpaceImages(int spaceId) {
        List<String> images = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_space_images");
            payload.put("space_id", spaceId);

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return images;

            for (int i = 0; i < data.length(); i++) {
                images.add(data.optString(i, ""));
            }
        } catch (Exception e) {
            Log.e(TAG, "getSpaceImages failed", e);
        }
        return images;
    }

    // Delete images for a space
    public boolean deleteSpaceImages(int spaceId) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "delete_space_images");
            payload.put("space_id", spaceId);

            JSONObject response = callApi(payload);
            return isSuccess(response);
        } catch (Exception e) {
            Log.e(TAG, "deleteSpaceImages failed", e);
            return false;
        }
    }

    // Search spaces by name or location
    public List<Space> searchSpaces(String query) {
        List<Space> spaces = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "search_spaces");
            payload.put("query", query);

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return spaces;

            for (int i = 0; i < data.length(); i++) {
                Space space = spaceFromJson(data.optJSONObject(i));
                if (space != null) spaces.add(space);
            }
        } catch (Exception e) {
            Log.e(TAG, "searchSpaces failed", e);
        }
        return spaces;
    }

    // Filter spaces by type
    public List<Space> getSpacesByType(String type) {
        List<Space> spaces = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_spaces_by_type");
            payload.put("type", type);

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return spaces;

            for (int i = 0; i < data.length(); i++) {
                Space space = spaceFromJson(data.optJSONObject(i));
                if (space != null) spaces.add(space);
            }
        } catch (Exception e) {
            Log.e(TAG, "getSpacesByType failed", e);
        }
        return spaces;
    }

    // Filter spaces by type and search query
    public List<Space> filterSpaces(String query, String type) {
        List<Space> spaces = new ArrayList<>();
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "filter_spaces");
            payload.put("query", query);
            payload.put("type", type);

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);
            if (data == null) return spaces;

            for (int i = 0; i < data.length(); i++) {
                Space space = spaceFromJson(data.optJSONObject(i));
                if (space != null) spaces.add(space);
            }
        } catch (Exception e) {
            Log.e(TAG, "filterSpaces failed", e);
        }
        return spaces;
    }

    // DEBUG: Log all images in database
    public void debugLogAllImages() {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_all_space_images");

            JSONObject response = callApi(payload);
            JSONArray data = getDataArray(response);

            if (data == null || data.length() == 0) {
                Log.d(TAG, "No images found in database!");
            } else {
                Log.d(TAG, "Total images in database: " + data.length());
                for (int i = 0; i < data.length(); i++) {
                    JSONObject obj = data.optJSONObject(i);
                    if (obj == null) continue;
                    int id = obj.optInt("id", 0);
                    int spaceId = obj.optInt("space_id", 0);
                    String uri = obj.optString("image_uri", "");
                    Log.d(TAG, "Image ID: " + id + ", Space ID: " + spaceId + ", URI: " + uri);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "debugLogAllImages failed", e);
        }
    }

    private String buildProfilePicUrl(String path) {
        if (path == null || path.isEmpty()) return "";
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
        return ApiClient.getBaseUrl() + path;
    }

    public User getUserById(int userId) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "get_user_by_id");
            payload.put("user_id", userId);

            JSONObject response = callApi(payload);
            if (!isSuccess(response)) return null;
            JSONObject data = getDataObject(response);
            if (data == null) return null;

            return new User(
                    data.optInt("id", 0),
                    data.optString("name", ""),
                    data.optString("email", ""),
                    data.optString("phone", ""),
                    data.optString("password", ""),
                    data.optString("role", ""),
                    buildProfilePicUrl(data.optString("profile_pic", ""))
            );
        } catch (Exception e) {
            Log.e(TAG, "getUserById failed", e);
            return null;
        }
    }

    public String updateUserProfilePicture(int userId, String imageBase64) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "update_user_profile_pic");
            payload.put("user_id", userId);
            payload.put("image_base64", imageBase64);

            JSONObject response = callApi(payload);
            if (!isSuccess(response)) {
                String error = response != null ? response.optString("error", "") : "null";
                Log.e(TAG, "updateUserProfilePicture failed: " + error);
                return "ERROR: " + (error.isEmpty() ? "Upload failed" : error);
            }
            JSONObject data = getDataObject(response);
            if (data == null) {
                return "ERROR: Missing response data";
            }
            String url = buildProfilePicUrl(data.optString("profile_pic", ""));
            return url == null ? "ERROR: Empty profile_pic" : url;
        } catch (Exception e) {
            Log.e(TAG, "updateUserProfilePicture failed", e);
            return "ERROR: " + e.getMessage();
        }
    }
}

