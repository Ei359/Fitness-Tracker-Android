<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";

$userId =
    isset($_GET["user_id"])
        ? intval($_GET["user_id"])
        : 0;

if ($userId <= 0) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid user ID",
        "workouts" => [],
        "weights" => [],
        "steps" => []
    ]);

    exit;
}

try {

    /*
     * WORKOUT HISTORY
     */

    $workoutStatement =
        $pdo->prepare(
            "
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

            ORDER BY
                completed_at DESC,
                session_id DESC
            "
        );

    $workoutStatement->execute([
        ":user_id" => $userId
    ]);

    $workouts = [];

    foreach (
        $workoutStatement->fetchAll(
            PDO::FETCH_ASSOC
        ) as $row
    ) {

        $workouts[] = [

            "session_id" =>
                intval(
                    $row["session_id"]
                ),

            "user_id" =>
                intval(
                    $row["user_id"]
                ),

            "workout_name" =>
                $row["workout_name"],

            "workout_type" =>
                $row["workout_type"],

            "duration_minutes" =>
                intval(
                    $row["duration_minutes"]
                ),

            "calories_burned" =>
                intval(
                    $row["calories_burned"]
                ),

            "difficulty" =>
                $row["difficulty"],

            "distance_km" =>
                floatval(
                    $row["distance_km"]
                ),

            "completed_at" =>
                $row["completed_at"]
        ];
    }


    /*
     * WEIGHT HISTORY
     */

    $weightStatement =
        $pdo->prepare(
            "
            SELECT
                weight_id,
                user_id,
                weight_kg,
                client_timestamp,
                recorded_at

            FROM weight_history

            WHERE user_id = :user_id

            ORDER BY
                client_timestamp DESC,
                weight_id DESC
            "
        );

    $weightStatement->execute([
        ":user_id" => $userId
    ]);

    $weights = [];

    foreach (
        $weightStatement->fetchAll(
            PDO::FETCH_ASSOC
        ) as $row
    ) {

        $weights[] = [

            "weight_id" =>
                intval(
                    $row["weight_id"]
                ),

            "user_id" =>
                intval(
                    $row["user_id"]
                ),

            "weight_kg" =>
                floatval(
                    $row["weight_kg"]
                ),

            "client_timestamp" =>
                intval(
                    $row["client_timestamp"]
                ),

            "recorded_at" =>
                $row["recorded_at"]
        ];
    }


    /*
     * STEP HISTORY
     */

    $stepStatement =
        $pdo->prepare(
            "
            SELECT
                step_id,
                user_id,
                steps,
                step_date

            FROM step_history

            WHERE user_id = :user_id

            ORDER BY
                step_date DESC,
                step_id DESC
            "
        );

    $stepStatement->execute([
        ":user_id" => $userId
    ]);

    $steps = [];

    foreach (
        $stepStatement->fetchAll(
            PDO::FETCH_ASSOC
        ) as $row
    ) {

        $steps[] = [

            "step_id" =>
                intval(
                    $row["step_id"]
                ),

            "user_id" =>
                intval(
                    $row["user_id"]
                ),

            "steps" =>
                intval(
                    $row["steps"]
                ),

            "step_date" =>
                $row["step_date"]
        ];
    }


    echo json_encode([
        "success" => true,
        "message" => "History loaded successfully",
        "workouts" => $workouts,
        "weights" => $weights,
        "steps" => $steps
    ]);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to load history",
        "workouts" => [],
        "weights" => [],
        "steps" => []
    ]);
}