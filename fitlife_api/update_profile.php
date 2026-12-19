<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";


// Only allow POST
if ($_SERVER["REQUEST_METHOD"] !== "POST") {

    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Only POST requests are allowed"
    ]);

    exit;
}


// Read JSON
$rawData =
    file_get_contents("php://input");

$data =
    json_decode(
        $rawData,
        true
    );


if (!is_array($data)) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid request data"
    ]);

    exit;
}


// =========================================================
// INPUT
// =========================================================

$userId =
    isset($data["user_id"])
        ? (int)$data["user_id"]
        : 0;


$fullName =
    trim(
        $data["full_name"] ?? ""
    );


$email =
    trim(
        $data["email"] ?? ""
    );


$heightCm =
    isset($data["height_cm"]) &&
    $data["height_cm"] !== null
        ? (int)$data["height_cm"]
        : null;


$weightKg =
    isset($data["weight_kg"]) &&
    $data["weight_kg"] !== null
        ? (float)$data["weight_kg"]
        : null;


$fitnessGoal =
    trim(
        $data["fitness_goal"] ?? ""
    );


if ($fitnessGoal === "") {

    $fitnessGoal = null;
}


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


if (strlen($fullName) < 2) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Enter a valid full name"
    ]);

    exit;
}


if (
    $email === "" ||
    !filter_var(
        $email,
        FILTER_VALIDATE_EMAIL
    )
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Enter a valid email address"
    ]);

    exit;
}


if (
    $heightCm !== null &&
    (
        $heightCm < 80 ||
        $heightCm > 250
    )
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Height must be between 80 and 250 cm"
    ]);

    exit;
}


if (
    $weightKg !== null &&
    (
        $weightKg <= 0 ||
        $weightKg > 500
    )
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Enter a valid weight"
    ]);

    exit;
}


// =========================================================
// DATABASE
// =========================================================

try {


    // Check user exists
    $userStatement =
        $pdo->prepare(
            "SELECT id
             FROM users
             WHERE id = ?
             LIMIT 1"
        );


    $userStatement->execute([
        $userId
    ]);


    if (!$userStatement->fetch()) {

        http_response_code(404);

        echo json_encode([
            "success" => false,
            "message" => "User account not found"
        ]);

        exit;
    }


    // Check email is not used by another account
    $emailStatement =
        $pdo->prepare(
            "SELECT id
             FROM users
             WHERE email = ?
               AND id <> ?
             LIMIT 1"
        );


    $emailStatement->execute([
        $email,
        $userId
    ]);


    if ($emailStatement->fetch()) {

        http_response_code(409);

        echo json_encode([
            "success" => false,
            "message" =>
                "This email is already used by another account"
        ]);

        exit;
    }


    // Update database
    $updateStatement =
        $pdo->prepare(
            "UPDATE users
             SET full_name = ?,
                 email = ?,
                 height_cm = ?,
                 weight_kg = ?,
                 fitness_goal = ?
             WHERE id = ?"
        );


    $updateStatement->execute([

        $fullName,

        $email,

        $heightCm,

        $weightKg,

        $fitnessGoal,

        $userId
    ]);


    echo json_encode([

        "success" => true,

        "message" =>
            "Profile updated successfully",

        "user" => [

            "id" =>
                $userId,

            "full_name" =>
                $fullName,

            "email" =>
                $email,

            "height_cm" =>
                $heightCm,

            "weight_kg" =>
                $weightKg,

            "fitness_goal" =>
                $fitnessGoal
        ]
    ]);


} catch (PDOException $e) {


    http_response_code(500);


    echo json_encode([
        "success" => false,
        "message" => "Unable to update profile"
    ]);
}