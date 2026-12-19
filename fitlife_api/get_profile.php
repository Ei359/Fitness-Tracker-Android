<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";


// =========================================================
// ONLY GET
// =========================================================

if ($_SERVER["REQUEST_METHOD"] !== "GET") {

    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Only GET requests are allowed"
    ]);

    exit;
}


// =========================================================
// USER ID
// =========================================================

$userId =
    isset($_GET["user_id"])
        ? (int)$_GET["user_id"]
        : 0;


if ($userId <= 0) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid user account"
    ]);

    exit;
}


// =========================================================
// DATABASE
// =========================================================

try {


    $statement =
        $pdo->prepare(
            "SELECT
                id,
                full_name,
                email,
                height_cm,
                weight_kg,
                fitness_goal
             FROM users
             WHERE id = ?
             LIMIT 1"
        );


    $statement->execute([
        $userId
    ]);


    $user =
        $statement->fetch(
            PDO::FETCH_ASSOC
        );


    if (!$user) {

        http_response_code(404);

        echo json_encode([
            "success" => false,
            "message" => "User account not found"
        ]);

        exit;
    }


    echo json_encode([
        "success" => true,
        "message" => "Profile loaded successfully",
        "user" => [
            "id" =>
                (int)$user["id"],

            "full_name" =>
                $user["full_name"],

            "email" =>
                $user["email"],

            "height_cm" =>
                $user["height_cm"] !== null
                    ? (int)$user["height_cm"]
                    : null,

            "weight_kg" =>
                $user["weight_kg"] !== null
                    ? (float)$user["weight_kg"]
                    : null,

            "fitness_goal" =>
                $user["fitness_goal"]
        ]
    ]);


} catch (PDOException $e) {


    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to load profile"
    ]);
}
