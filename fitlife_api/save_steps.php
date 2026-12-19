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

$steps = intval(
    $data["steps"] ?? -1
);

$stepDate = trim(
    $data["step_date"] ?? ""
);

if (
    $userId <= 0 ||
    $steps < 0 ||
    $steps > 100000 ||
    $stepDate === ""
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid step information"
    ]);

    exit;
}

$date =
    DateTime::createFromFormat(
        "Y-m-d",
        $stepDate
    );

if (
    !$date ||
    $date->format("Y-m-d") !== $stepDate
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid step date"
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
        INSERT INTO step_history
        (
            user_id,
            steps,
            step_date
        )
        VALUES
        (
            :user_id,
            :steps,
            :step_date
        )

        ON DUPLICATE KEY UPDATE
            steps = VALUES(steps)
    ";

    $statement =
        $pdo->prepare($sql);

    $statement->execute([
        ":user_id" => $userId,
        ":steps" => $steps,
        ":step_date" => $stepDate
    ]);

    echo json_encode([
        "success" => true,
        "message" => "Steps saved successfully"
    ]);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to save steps"
    ]);
}