<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";

$data = json_decode(
    file_get_contents("php://input"),
    true
);

if (!is_array($data)) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid JSON request"
    ]);

    exit;
}

$userId = intval(
    $data["user_id"] ?? 0
);

$weightKg = floatval(
    $data["weight_kg"] ?? 0
);

$clientTimestamp = intval(
    $data["client_timestamp"] ?? 0
);

if (
    $userId <= 0 ||
    $weightKg <= 0 ||
    $weightKg > 500 ||
    $clientTimestamp <= 0
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid weight information"
    ]);

    exit;
}

try {

    $userStatement =
        $pdo->prepare(
            "
            SELECT id
            FROM users
            WHERE id = :user_id
            LIMIT 1
            "
        );

    $userStatement->execute([
        ":user_id" => $userId
    ]);

    if (!$userStatement->fetch()) {

        http_response_code(404);

        echo json_encode([
            "success" => false,
            "message" => "User not found"
        ]);

        exit;
    }

    $sql = "
        INSERT INTO weight_history
        (
            user_id,
            weight_kg,
            client_timestamp,
            recorded_at
        )
        VALUES
        (
            :user_id,
            :weight_kg,
            :client_timestamp,
            NOW()
        )

        ON DUPLICATE KEY UPDATE
            weight_kg = VALUES(weight_kg)
    ";

    $statement =
        $pdo->prepare($sql);

    $statement->execute([
        ":user_id" => $userId,
        ":weight_kg" => $weightKg,
        ":client_timestamp" => $clientTimestamp
    ]);

    echo json_encode([
        "success" => true,
        "message" => "Weight saved successfully"
    ]);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to save weight"
    ]);
}