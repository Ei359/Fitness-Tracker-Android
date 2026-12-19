<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";


// Only allow POST requests
if ($_SERVER["REQUEST_METHOD"] !== "POST") {

    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Only POST requests are allowed"
    ]);

    exit;
}


// Read JSON sent by Android
$rawData = file_get_contents("php://input");

$data = json_decode($rawData, true);


// Check valid JSON
if (!is_array($data)) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid request data"
    ]);

    exit;
}


// Get input values
$fullName = trim($data["full_name"] ?? "");
$email = trim($data["email"] ?? "");
$password = $data["password"] ?? "";


// ================= VALIDATION =================

if ($fullName === "") {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Full name is required"
    ]);

    exit;
}


if ($email === "") {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Email address is required"
    ]);

    exit;
}


if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid email address"
    ]);

    exit;
}


if ($password === "") {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Password is required"
    ]);

    exit;
}


if (strlen($password) < 6) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Password must be at least 6 characters"
    ]);

    exit;
}


// ================= CHECK EMAIL =================

try {

    $checkStatement = $pdo->prepare(
        "SELECT id FROM users WHERE email = ?"
    );

    $checkStatement->execute([
        $email
    ]);


    if ($checkStatement->fetch()) {

        http_response_code(409);

        echo json_encode([
            "success" => false,
            "message" => "An account with this email already exists"
        ]);

        exit;
    }


    // ================= HASH PASSWORD =================

    $passwordHash = password_hash(
        $password,
        PASSWORD_DEFAULT
    );


    // ================= INSERT USER =================

    $insertStatement = $pdo->prepare(
        "INSERT INTO users
        (full_name, email, password_hash)
        VALUES (?, ?, ?)"
    );


    $insertStatement->execute([
        $fullName,
        $email,
        $passwordHash
    ]);


    $userId = $pdo->lastInsertId();


    http_response_code(201);

    echo json_encode([
        "success" => true,
        "message" => "Account created successfully",
        "user" => [
            "id" => (int)$userId,
            "full_name" => $fullName,
            "email" => $email
        ]
    ]);


} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to create account"
    ]);
}