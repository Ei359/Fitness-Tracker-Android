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

$clientTimestamp = intval(
    $data["client_timestamp"] ?? 0
);

if (
    $userId <= 0 ||
    $clientTimestamp <= 0
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid weight record"
    ]);

    exit;
}

try {

    $statement =
        $pdo->prepare(
            "
            DELETE FROM weight_history
            WHERE user_id = :user_id
            AND client_timestamp = :client_timestamp
            "
        );

    $statement->execute([
        ":user_id" => $userId,
        ":client_timestamp" => $clientTimestamp
    ]);

    echo json_encode([
        "success" => true,
        "message" => "Weight record removed"
    ]);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to remove weight"
    ]);
}