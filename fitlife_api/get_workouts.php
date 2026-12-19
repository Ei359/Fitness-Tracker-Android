<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";

$userId = isset($_GET["user_id"])
    ? intval($_GET["user_id"])
    : 0;

if ($userId <= 0) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid user ID",
        "workouts" => []
    ]);

    exit;
}

try {

    $sql = "
        SELECT
            session_id,
            user_id,
            workout_name,
            workout_type,
            duration_minutes,
            calories_burned,
            difficulty,
            distance_km,
            completed_at
        FROM workout_sessions
        WHERE user_id = :user_id
        ORDER BY completed_at DESC, session_id DESC
    ";

    $statement = $pdo->prepare($sql);

    $statement->execute([
        ":user_id" => $userId
    ]);

    $rows = $statement->fetchAll(PDO::FETCH_ASSOC);

    $workouts = [];

    foreach ($rows as $row) {

        $workouts[] = [
            "session_id" => intval($row["session_id"]),
            "user_id" => intval($row["user_id"]),
            "workout_name" => $row["workout_name"],
            "workout_type" => $row["workout_type"],
            "duration_minutes" =>
                intval($row["duration_minutes"]),
            "calories_burned" =>
                intval($row["calories_burned"]),
            "difficulty" => $row["difficulty"],
            "distance_km" =>
                floatval($row["distance_km"]),
            "completed_at" => $row["completed_at"]
        ];
    }

    echo json_encode([
        "success" => true,
        "message" => "Workout history loaded",
        "workouts" => $workouts
    ]);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to load workout history",
        "workouts" => []
    ]);
}