<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";


$data = json_decode(
    file_get_contents("php://input"),
    true
);


$userId = isset($data["user_id"])
    ? intval($data["user_id"])
    : 0;


$historyType = isset($data["history_type"])
    ? trim($data["history_type"])
    : "";


$itemId = isset($data["item_id"])
    ? intval($data["item_id"])
    : 0;


if (
    $userId <= 0 ||
    $itemId <= 0 ||
    $historyType === ""
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid delete request"
    ]);

    exit;
}


switch ($historyType) {

    case "workout":

        $table = "workout_sessions";
        $idColumn = "session_id";

        break;


    case "weight":

        $table = "weight_history";
        $idColumn = "weight_id";

        break;


    case "steps":

        $table = "step_history";
        $idColumn = "step_id";

        break;


    default:

        http_response_code(400);

        echo json_encode([
            "success" => false,
            "message" => "Invalid history type"
        ]);

        exit;
}


try {

    $sql =
        "
        DELETE FROM {$table}
        WHERE {$idColumn} = :item_id
        AND user_id = :user_id
        LIMIT 1
        ";


    $statement =
        $pdo->prepare(
            $sql
        );


    $statement->execute([
        ":item_id" => $itemId,
        ":user_id" => $userId
    ]);


    if (
        $statement->rowCount() > 0
    ) {

        echo json_encode([
            "success" => true,
            "message" => "History removed successfully"
        ]);
    } else {

        http_response_code(404);

        echo json_encode([
            "success" => false,
            "message" => "History record not found"
        ]);
    }
} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to remove history"
    ]);
}
