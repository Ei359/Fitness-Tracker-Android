<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";


// Only POST requests
if ($_SERVER["REQUEST_METHOD"] !== "POST") {

    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Only POST requests are allowed"
    ]);

    exit;
}


// Read JSON
$rawData = file_get_contents("php://input");
$data = json_decode($rawData, true);


if (!is_array($data)) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid request data"
    ]);

    exit;
}


$email = trim($data["email"] ?? "");
$password = $data["password"] ?? "";


// ================= VALIDATION =================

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


// ================= FIND USER =================

try {

    $statement = $pdo->prepare(
        "SELECT id, full_name, email, password_hash
         FROM users
         WHERE email = ?
         LIMIT 1"
    );

    $statement->execute([
        $email
    ]);


    $user = $statement->fetch();


    // Same message for wrong email/password
    if (
        !$user ||
        !password_verify(
            $password,
            $user["password_hash"]
        )
    ) {

        http_response_code(401);

        echo json_encode([
            "success" => false,
            "message" => "Invalid email or password"
        ]);

        exit;
    }


    // ================= SUCCESS =================

    echo json_encode([
        "success" => true,
        "message" => "Login successful",
        "user" => [
            "id" => (int)$user["id"],
            "full_name" => $user["full_name"],
            "email" => $user["email"]
        ]
    ]);


} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to log in"
    ]);
}