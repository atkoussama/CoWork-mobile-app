<?php
header("Content-Type: application/json; charset=UTF-8");
require_once __DIR__ . "/db.php";

function respond($success, $data = null, $error = null) {
    $resp = ["success" => $success];
    if ($data !== null) {
        $resp["data"] = $data;
    }
    if ($error !== null) {
        $resp["error"] = $error;
    }
    echo json_encode($resp);
    exit;
}

$input = json_decode(file_get_contents("php://input"), true);
if (!is_array($input)) {
    respond(false, null, "Invalid JSON");
}

$action = $input["action"] ?? "";
if ($action === "") {
    respond(false, null, "Missing action");
}

try {
    switch ($action) {
        case "register_user": {
            $name = trim($input["name"] ?? "");
            $email = trim($input["email"] ?? "");
            $phone = trim($input["phone"] ?? "");
            $password = $input["password"] ?? "";
            $role = trim($input["role"] ?? "");

            if ($name === "" || $email === "" || $password === "" || $role === "") {
                respond(false, null, "Missing fields");
            }

            $stmt = $pdo->prepare("INSERT INTO users (name, email, phone, password, role) VALUES (?, ?, ?, ?, ?)");
            $stmt->execute([$name, $email, $phone, $password, $role]);
            respond(true, ["id" => (int)$pdo->lastInsertId()]);
        }

        case "login_user": {
            $email = trim($input["email"] ?? "");
            $password = $input["password"] ?? "";

            $stmt = $pdo->prepare("SELECT id, name, email, phone, password, role, profile_pic FROM users WHERE email = ? AND password = ? LIMIT 1");
            $stmt->execute([$email, $password]);
            $user = $stmt->fetch();
            respond(true, $user ?: null);
        }

        case "email_exists": {
            $email = trim($input["email"] ?? "");
            $stmt = $pdo->prepare("SELECT id FROM users WHERE email = ? LIMIT 1");
            $stmt->execute([$email]);
            $exists = $stmt->fetch() ? true : false;
            respond(true, ["exists" => $exists]);
        }

        case "get_user_by_email": {
            $email = trim($input["email"] ?? "");
            $stmt = $pdo->prepare("SELECT id, name, email, phone, password, role, profile_pic FROM users WHERE email = ? LIMIT 1");
            $stmt->execute([$email]);
            $user = $stmt->fetch();
            respond(true, $user ?: null);
        }

        case "update_user_profile": {
            $email = trim($input["email"] ?? "");
            $name = trim($input["name"] ?? "");
            $phone = trim($input["phone"] ?? "");

            $stmt = $pdo->prepare("UPDATE users SET name = ?, phone = ? WHERE email = ?");
            $stmt->execute([$name, $phone, $email]);
            respond(true, ["updated" => $stmt->rowCount()]);
        }

        case "add_space": {
            $name = trim($input["name"] ?? "");
            $type = trim($input["type"] ?? "");
            $price = trim($input["price"] ?? "");
            $location = trim($input["location"] ?? "");
            $userId = (int)($input["user_id"] ?? 0);
            $description = trim($input["description"] ?? "");
            $maxPersons = (int)($input["max_persons"] ?? 0);

            $stmt = $pdo->prepare("INSERT INTO spaces (name, type, price, location, user_id, description, max_persons) VALUES (?, ?, ?, ?, ?, ?, ?)");
            $stmt->execute([$name, $type, $price, $location, $userId, $description, $maxPersons]);
            respond(true, ["id" => (int)$pdo->lastInsertId()]);
        }

        case "update_space": {
            $spaceId = (int)($input["space_id"] ?? 0);
            $name = trim($input["name"] ?? "");
            $location = trim($input["location"] ?? "");
            $description = trim($input["description"] ?? "");
            $price = trim($input["price"] ?? "");
            $type = trim($input["type"] ?? "");
            $maxPersons = (int)($input["max_persons"] ?? 0);

            $stmt = $pdo->prepare("UPDATE spaces SET name = ?, location = ?, description = ?, price = ?, type = ?, max_persons = ? WHERE id = ?");
            $stmt->execute([$name, $location, $description, $price, $type, $maxPersons, $spaceId]);
            respond(true, ["updated" => $stmt->rowCount()]);
        }

        case "delete_space": {
            $spaceId = (int)($input["space_id"] ?? 0);
            $stmt = $pdo->prepare("DELETE FROM spaces WHERE id = ?");
            $stmt->execute([$spaceId]);
            respond(true, ["deleted" => $stmt->rowCount()]);
        }

        case "get_all_spaces": {
            $stmt = $pdo->query("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces ORDER BY id DESC");
            $spaces = $stmt->fetchAll();
            respond(true, $spaces);
        }

        case "get_space_by_id": {
            $spaceId = (int)($input["space_id"] ?? 0);
            $stmt = $pdo->prepare("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces WHERE id = ? LIMIT 1");
            $stmt->execute([$spaceId]);
            $space = $stmt->fetch();
            respond(true, $space ?: null);
        }

        case "get_spaces_by_user_id": {
            $userId = (int)($input["user_id"] ?? 0);
            $stmt = $pdo->prepare("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces WHERE user_id = ? ORDER BY id DESC");
            $stmt->execute([$userId]);
            $spaces = $stmt->fetchAll();
            respond(true, $spaces);
        }

        case "search_spaces": {
            $query = trim($input["query"] ?? "");
            if ($query === "") {
                $stmt = $pdo->query("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces ORDER BY id DESC");
                $spaces = $stmt->fetchAll();
            } else {
                $like = "%" . $query . "%";
                $stmt = $pdo->prepare("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces WHERE name LIKE ? OR location LIKE ? ORDER BY id DESC");
                $stmt->execute([$like, $like]);
                $spaces = $stmt->fetchAll();
            }
            respond(true, $spaces);
        }

        case "get_spaces_by_type": {
            $type = trim($input["type"] ?? "");
            if ($type === "") {
                $stmt = $pdo->query("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces ORDER BY id DESC");
                $spaces = $stmt->fetchAll();
            } else {
                $stmt = $pdo->prepare("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces WHERE type = ? ORDER BY id DESC");
                $stmt->execute([$type]);
                $spaces = $stmt->fetchAll();
            }
            respond(true, $spaces);
        }

        case "filter_spaces": {
            $query = trim($input["query"] ?? "");
            $type = trim($input["type"] ?? "");

            if ($query === "" && $type === "") {
                $stmt = $pdo->query("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces ORDER BY id DESC");
                $spaces = $stmt->fetchAll();
                respond(true, $spaces);
            }

            if ($query === "") {
                $stmt = $pdo->prepare("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces WHERE type = ? ORDER BY id DESC");
                $stmt->execute([$type]);
                $spaces = $stmt->fetchAll();
                respond(true, $spaces);
            }

            if ($type === "") {
                $like = "%" . $query . "%";
                $stmt = $pdo->prepare("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces WHERE name LIKE ? OR location LIKE ? ORDER BY id DESC");
                $stmt->execute([$like, $like]);
                $spaces = $stmt->fetchAll();
                respond(true, $spaces);
            }

            $like = "%" . $query . "%";
            $stmt = $pdo->prepare("SELECT id, name, type, price, location, user_id, description, max_persons FROM spaces WHERE (name LIKE ? OR location LIKE ?) AND type = ? ORDER BY id DESC");
            $stmt->execute([$like, $like, $type]);
            $spaces = $stmt->fetchAll();
            respond(true, $spaces);
        }

        case "add_booking": {
            $spaceId = (int)($input["space_id"] ?? 0);
            $clientId = (int)($input["client_id"] ?? 0);
            $providerId = (int)($input["provider_id"] ?? 0);
            $status = trim($input["status"] ?? "en_attente");
            $date = trim($input["date"] ?? "");
            $startTime = trim($input["start_time"] ?? "");
            $endTime = trim($input["end_time"] ?? "");
            $description = trim($input["description"] ?? "");

            $stmt = $pdo->prepare("INSERT INTO bookings (space_id, client_id, provider_id, status, date, start_time, end_time, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
            $stmt->execute([$spaceId, $clientId, $providerId, $status, $date, $startTime, $endTime, $description]);
            respond(true, ["id" => (int)$pdo->lastInsertId()]);
        }

        case "get_bookings_for_client": {
            $clientId = (int)($input["client_id"] ?? 0);
            $stmt = $pdo->prepare(
                "SELECT b.id, b.space_id, b.client_id, b.provider_id, b.status, b.date, b.start_time, b.end_time, b.description, " .
                "s.name AS space_name, u.name AS client_name " .
                "FROM bookings b " .
                "JOIN spaces s ON s.id = b.space_id " .
                "JOIN users u ON u.id = b.client_id " .
                "WHERE b.client_id = ? ORDER BY b.id DESC"
            );
            $stmt->execute([$clientId]);
            $bookings = $stmt->fetchAll();
            respond(true, $bookings);
        }

        case "get_booking_requests_for_provider": {
            $providerId = (int)($input["provider_id"] ?? 0);
            $stmt = $pdo->prepare(
                "SELECT b.id, b.space_id, b.client_id, b.provider_id, b.status, b.date, b.start_time, b.end_time, b.description, " .
                "s.name AS space_name, u.name AS client_name " .
                "FROM bookings b " .
                "JOIN spaces s ON s.id = b.space_id " .
                "JOIN users u ON u.id = b.client_id " .
                "WHERE b.provider_id = ? ORDER BY b.id DESC"
            );
            $stmt->execute([$providerId]);
            $bookings = $stmt->fetchAll();
            respond(true, $bookings);
        }

        case "get_bookings_for_space": {
            $spaceId = (int)($input["space_id"] ?? 0);
            $stmt = $pdo->prepare(
                "SELECT b.id, b.space_id, b.client_id, b.provider_id, b.status, b.date, b.start_time, b.end_time, b.description, " .
                "s.name AS space_name, u.name AS client_name " .
                "FROM bookings b " .
                "JOIN spaces s ON s.id = b.space_id " .
                "JOIN users u ON u.id = b.client_id " .
                "WHERE b.space_id = ? ORDER BY b.id DESC"
            );
            $stmt->execute([$spaceId]);
            $bookings = $stmt->fetchAll();
            respond(true, $bookings);
        }

        case "get_booking_by_id": {
            $bookingId = (int)($input["booking_id"] ?? 0);
            $stmt = $pdo->prepare(
                "SELECT b.id, b.space_id, b.client_id, b.provider_id, b.status, b.date, b.start_time, b.end_time, b.description, " .
                "s.name AS space_name, u.name AS client_name " .
                "FROM bookings b " .
                "JOIN spaces s ON s.id = b.space_id " .
                "JOIN users u ON u.id = b.client_id " .
                "WHERE b.id = ? LIMIT 1"
            );
            $stmt->execute([$bookingId]);
            $booking = $stmt->fetch();
            respond(true, $booking ?: null);
        }

        case "get_space_name_by_id": {
            $spaceId = (int)($input["space_id"] ?? 0);
            $stmt = $pdo->prepare("SELECT name FROM spaces WHERE id = ? LIMIT 1");
            $stmt->execute([$spaceId]);
            $row = $stmt->fetch();
            respond(true, ["name" => $row["name"] ?? ""]);
        }

        case "get_user_name_by_id": {
            $userId = (int)($input["user_id"] ?? 0);
            $stmt = $pdo->prepare("SELECT name, profile_pic FROM users WHERE id = ? LIMIT 1");
            $stmt->execute([$userId]);
            $row = $stmt->fetch();
            respond(true, ["name" => $row["name"] ?? ""]);
        }

        case "update_booking_status": {
            $bookingId = (int)($input["booking_id"] ?? 0);
            $status = trim($input["status"] ?? "");
            $stmt = $pdo->prepare("UPDATE bookings SET status = ? WHERE id = ?");
            $stmt->execute([$status, $bookingId]);
            respond(true, ["updated" => $stmt->rowCount()]);
        }

        case "delete_booking": {
            $bookingId = (int)($input["booking_id"] ?? 0);
            $stmt = $pdo->prepare("DELETE FROM bookings WHERE id = ?");
            $stmt->execute([$bookingId]);
            respond(true, ["deleted" => $stmt->rowCount()]);
        }

        case "add_message": {
            $senderId = (int)($input["sender_id"] ?? 0);
            $receiverId = (int)($input["receiver_id"] ?? 0);
            $content = trim($input["content"] ?? "");
            $timestamp = (int)($input["timestamp"] ?? 0);
            $isRead = (int)($input["is_read"] ?? 0);

            $stmt = $pdo->prepare("INSERT INTO messages (sender_id, receiver_id, content, timestamp, is_read) VALUES (?, ?, ?, ?, ?)");
            $stmt->execute([$senderId, $receiverId, $content, $timestamp, $isRead]);
            respond(true, ["id" => (int)$pdo->lastInsertId()]);
        }

        case "get_conversations_for_user": {
            $userId = (int)($input["user_id"] ?? 0);
            $stmt = $pdo->prepare(
                "SELECT CASE WHEN sender_id = ? THEN receiver_id ELSE sender_id END AS other_user_id, " .
                "MAX(timestamp) AS last_time " .
                "FROM messages " .
                "WHERE sender_id = ? OR receiver_id = ? " .
                "GROUP BY other_user_id " .
                "ORDER BY last_time DESC"
            );
            $stmt->execute([$userId, $userId, $userId]);
            $rows = $stmt->fetchAll();

            $conversations = [];
            foreach ($rows as $row) {
                $otherUserId = (int)$row["other_user_id"];

                $stmtUser = $pdo->prepare("SELECT name, profile_pic FROM users WHERE id = ? LIMIT 1");
                $stmtUser->execute([$otherUserId]);
                $userRow = $stmtUser->fetch();
                $userName = $userRow["name"] ?? "";
                $userProfilePic = $userRow["profile_pic"] ?? "";

                $stmtLast = $pdo->prepare(
                    "SELECT content FROM messages " .
                    "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) " .
                    "ORDER BY timestamp DESC LIMIT 1"
                );
                $stmtLast->execute([$userId, $otherUserId, $otherUserId, $userId]);
                $lastRow = $stmtLast->fetch();
                $lastMessage = $lastRow["content"] ?? "";

                $stmtUnread = $pdo->prepare("SELECT COUNT(*) AS unread_count FROM messages WHERE receiver_id = ? AND sender_id = ? AND is_read = 0");
                $stmtUnread->execute([$userId, $otherUserId]);
                $unreadRow = $stmtUnread->fetch();
                $unreadCount = (int)($unreadRow["unread_count"] ?? 0);

                $conversations[] = [
                    "other_user_id" => $otherUserId,
                    "user_name" => $userName,
                    "profile_pic" => $userProfilePic,
                    "last_message" => $lastMessage,
                    "last_timestamp" => (int)($row["last_time"] ?? 0),
                    "unread_count" => $unreadCount
                ];
            }

            respond(true, $conversations);
        }

        case "get_messages_between_users": {
            $userId1 = (int)($input["user_id_1"] ?? 0);
            $userId2 = (int)($input["user_id_2"] ?? 0);

            $stmt = $pdo->prepare(
                "SELECT m.id, m.sender_id, m.receiver_id, m.content, m.timestamp, m.is_read, " .
                "us.name AS sender_name, ur.name AS receiver_name " .
                "FROM messages m " .
                "JOIN users us ON us.id = m.sender_id " .
                "JOIN users ur ON ur.id = m.receiver_id " .
                "WHERE (m.sender_id = ? AND m.receiver_id = ?) OR (m.sender_id = ? AND m.receiver_id = ?) " .
                "ORDER BY m.timestamp ASC"
            );
            $stmt->execute([$userId1, $userId2, $userId2, $userId1]);
            $messages = $stmt->fetchAll();
            respond(true, $messages);
        }

        case "mark_messages_as_read": {
            $receiverId = (int)($input["receiver_id"] ?? 0);
            $senderId = (int)($input["sender_id"] ?? 0);
            $stmt = $pdo->prepare("UPDATE messages SET is_read = 1 WHERE receiver_id = ? AND sender_id = ?");
            $stmt->execute([$receiverId, $senderId]);
            respond(true, ["updated" => $stmt->rowCount()]);
        }

        case "delete_messages_between_users": {
            $userId1 = (int)($input["user_id_1"] ?? 0);
            $userId2 = (int)($input["user_id_2"] ?? 0);
            $stmt = $pdo->prepare("DELETE FROM messages WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)");
            $stmt->execute([$userId1, $userId2, $userId2, $userId1]);
            respond(true, ["deleted" => $stmt->rowCount()]);
        }

        case "add_space_image": {
            $spaceId = (int)($input["space_id"] ?? 0);
            $imageUri = trim($input["image_uri"] ?? "");
            $stmt = $pdo->prepare("INSERT INTO space_images (space_id, image_uri) VALUES (?, ?)");
            $stmt->execute([$spaceId, $imageUri]);
            respond(true, ["id" => (int)$pdo->lastInsertId()]);
        }

        case "get_space_images": {
            $spaceId = (int)($input["space_id"] ?? 0);
            $stmt = $pdo->prepare("SELECT image_uri FROM space_images WHERE space_id = ? ORDER BY id ASC");
            $stmt->execute([$spaceId]);
            $images = $stmt->fetchAll();
            $result = [];
            foreach ($images as $row) {
                $result[] = $row["image_uri"];
            }
            respond(true, $result);
        }

        case "delete_space_images": {
            $spaceId = (int)($input["space_id"] ?? 0);
            $stmt = $pdo->prepare("DELETE FROM space_images WHERE space_id = ?");
            $stmt->execute([$spaceId]);
            respond(true, ["deleted" => $stmt->rowCount()]);
        }

        case "get_all_space_images": {
            $stmt = $pdo->query("SELECT id, space_id, image_uri FROM space_images ORDER BY id DESC");
            $images = $stmt->fetchAll();
            respond(true, $images);
        }
        case "get_user_by_id": {
            $userId = (int)($input["user_id"] ?? 0);
            $stmt = $pdo->prepare("SELECT id, name, email, phone, password, role, profile_pic FROM users WHERE id = ? LIMIT 1");
            $stmt->execute([$userId]);
            $user = $stmt->fetch();
            respond(true, $user ?: null);
        }

        case "update_user_profile_pic": {
            $userId = (int)($input["user_id"] ?? 0);
            $imageBase64 = $input["image_base64"] ?? "";

            if ($userId <= 0 || $imageBase64 === "") {
                respond(false, null, "Missing fields: user_id or image_base64");
            }

            // Strip data URL prefix if present
            if (strpos($imageBase64, ",") !== false) {
                $parts = explode(",", $imageBase64, 2);
                $imageBase64 = $parts[1];
            }

            if (strlen($imageBase64) < 100) {
                respond(false, null, "Image data too short");
            }

            $imageData = base64_decode($imageBase64, true);
            if ($imageData === false) {
                respond(false, null, "Invalid base64 image data");
            }

            $uploadDir = __DIR__ . "/uploads";
            if (!is_dir($uploadDir)) {
                if (!mkdir($uploadDir, 0777, true)) {
                    respond(false, null, "Failed to create uploads directory: " . $uploadDir);
                }
            }

            if (!is_writable($uploadDir)) {
                respond(false, null, "Uploads directory not writable: " . $uploadDir);
            }

            $fileName = "profile_" . $userId . "_" . time() . ".jpg";
            $filePath = $uploadDir . "/" . $fileName;
            if (file_put_contents($filePath, $imageData) === false) {
                respond(false, null, "Failed to save image to: " . $filePath);
            }

            $relativePath = "uploads/" . $fileName;
            $stmt = $pdo->prepare("UPDATE users SET profile_pic = ? WHERE id = ?");
            $stmt->execute([$relativePath, $userId]);

            respond(true, ["profile_pic" => $relativePath]);
        }
        default:
            respond(false, null, "Unknown action");
    }
} catch (Exception $e) {
    respond(false, null, "Server error");
}




