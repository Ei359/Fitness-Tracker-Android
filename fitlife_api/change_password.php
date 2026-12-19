<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";


// =========================================================
// ONLY ALLOW POST
// =========================================================

if ($_SERVER["REQUEST_METHOD"] !== "POST") {

    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Only POST requests are allowed"
    ]);

    exit;
}


// =========================================================
// READ JSON FROM ANDROID
// =========================================================

$rawData = file_get_contents("php://input");

$data = json_decode($rawData, true);


// =========================================================
// CHECK JSON
// =========================================================

if (!is_array($data)) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid request data"
    ]);

    exit;
}


// =========================================================
// GET INPUT
// =========================================================

$userId = isset($data["user_id"])
    ? (int)$data["user_id"]
    : 0;


$currentPassword =
    $data["current_password"] ?? "";


$newPassword =
    $data["new_password"] ?? "";


// =========================================================
// VALIDATION
// =========================================================

if ($userId <= 0) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid user account"
    ]);

    exit;
}


if ($currentPassword === "") {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Current password is required"
    ]);

    exit;
}


if ($newPassword === "") {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "New password is required"
    ]);

    exit;
}


if (strlen($newPassword) < 6) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "New password must be at least 6 characters"
    ]);

    exit;
}


if ($currentPassword === $newPassword) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "New password must be different from current password"
    ]);

    exit;
}


// =========================================================
// DATABASE
// =========================================================

try {


    // =====================================================
    // GET USER
    // =====================================================

    $selectStatement = $pdo->prepare(
        "SELECT id, password_hash
         FROM users
         WHERE id = ?
         LIMIT 1"
    );


    $selectStatement->execute([
        $userId
    ]);


    $user =
        $selectStatement->fetch(
            PDO::FETCH_ASSOC
        );


    // =====================================================
    // USER NOT FOUND
    // =====================================================

    if (!$user) {

        http_response_code(404);

        echo json_encode([
            "success" => false,
            "message" => "User account not found"
        ]);

        exit;
    }


    // =====================================================
    // VERIFY CURRENT PASSWORD
    // =====================================================

    if (
        !password_verify(
            $currentPassword,
            $user["password_hash"]
        )
    ) {

        http_response_code(401);

        echo json_encode([
            "success" => false,
            "message" => "Current password is incorrect"
        ]);

        exit;
    }


    // =====================================================
    // HASH NEW PASSWORD
    // =====================================================

    $newPasswordHash =
        password_hash(
            $newPassword,
            PASSWORD_DEFAULT
        );


    if ($newPasswordHash === false) {

        http_response_code(500);

        echo json_encode([
            "success" => false,
            "message" => "Unable to secure new password"
        ]);

        exit;
    }


    // =====================================================
    // UPDATE PASSWORD
    // =====================================================

    $updateStatement = $pdo->prepare(
        "UPDATE users
         SET password_hash = ?
         WHERE id = ?"
    );


    $updateStatement->execute([

        $newPasswordHash,

        $userId
    ]);


    // =====================================================
    // SUCCESS
    // =====================================================

    echo json_encode([
        "success" => true,
        "message" => "Password changed successfully"
    ]);


} catch (PDOException $e) {


    http_response_code(500);


    echo json_encode([
        "success" => false,
        "message" => "Unable to change password"
    ]);
}