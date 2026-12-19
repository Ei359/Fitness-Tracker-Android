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
        "message" => "Invalid request data"
    ]);

    exit;
}


$userId =
    intval(
        $data["user_id"] ?? 0
    );


$workoutName =
    trim(
        $data["workout_name"] ?? ""
    );


$workoutType =
    trim(
        $data["workout_type"] ?? ""
    );


$durationMinutes =
    intval(
        $data["duration_minutes"] ?? 0
    );


$caloriesBurned =
    intval(
        $data["calories_burned"] ?? 0
    );


$difficulty =
    trim(
        $data["difficulty"] ?? ""
    );


$distanceKm =
    floatval(
        $data["distance_km"] ?? 0
    );


if ($userId <= 0) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid user ID"
    ]);

    exit;
}


if ($workoutName === "") {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Workout name is required"
    ]);

    exit;
}


if ($workoutType === "") {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Workout type is required"
    ]);

    exit;
}


if ($durationMinutes < 0) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid workout duration"
    ]);

    exit;
}


if ($caloriesBurned < 0) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid calorie value"
    ]);

    exit;
}


try {

    // =========================================================
    // CHECK USER
    // =========================================================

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


    // =========================================================
    // INSERT WORKOUT
    // =========================================================

    $sql = "
        INSERT INTO workout_sessions
        (
            user_id,
            workout_name,
            workout_type,
            duration_minutes,
            calories_burned,
            difficulty,
            distance_km
        )

        VALUES
        (
            :user_id,
            :workout_name,
            :workout_type,
            :duration_minutes,
            :calories_burned,
            :difficulty,
            :distance_km
        )
    ";


    $statement =
        $pdo->prepare(
            $sql
        );


    $statement->execute([

        ":user_id" =>
            $userId,

        ":workout_name" =>
            $workoutName,

        ":workout_type" =>
            $workoutType,

        ":duration_minutes" =>
            $durationMinutes,

        ":calories_burned" =>
            $caloriesBurned,

        ":difficulty" =>
            $difficulty,

        ":distance_km" =>
            $distanceKm
    ]);


    echo json_encode([

        "success" =>
            true,

        "message" =>
            "Workout saved successfully",

        "session_id" =>
            intval(
                $pdo->lastInsertId()
            )
    ]);


} catch (PDOException $e) {

    http_response_code(500);


    echo json_encode([
        "success" => false,
        "message" => "Unable to save workout"
    ]);
}