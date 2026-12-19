<?php

// ============================================================
// FITLIFE COACH - COMMON API CONFIGURATION
// ============================================================

// Return JSON
header("Content-Type: application/json; charset=UTF-8");

// CORS
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

// Handle browser/API preflight request
if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {

    http_response_code(200);
    exit;
}


// ============================================================
// DATABASE CONFIGURATION
// ============================================================

define("DB_HOST", "localhost");
define("DB_NAME", "fitlife_coach");
define("DB_USER", "root");
define("DB_PASS", "FitLife@123");


// ============================================================
// DATABASE CONNECTION
// ============================================================

function getDB(): PDO
{
    static $pdo = null;

    if ($pdo === null) {

        try {

            $dsn =
                "mysql:host=" .
                DB_HOST .
                ";dbname=" .
                DB_NAME .
                ";charset=utf8mb4";


            $pdo = new PDO(
                $dsn,
                DB_USER,
                DB_PASS,
                [
                    PDO::ATTR_ERRMODE =>
                        PDO::ERRMODE_EXCEPTION,

                    PDO::ATTR_DEFAULT_FETCH_MODE =>
                        PDO::FETCH_ASSOC,

                    PDO::ATTR_EMULATE_PREPARES =>
                        false
                ]
            );

        } catch (PDOException $e) {

            http_response_code(500);

            echo json_encode([
                "success" => false,
                "message" => "Database connection failed"
            ]);

            exit;
        }
    }


    return $pdo;
}


// ============================================================
// KEEP $pdo AVAILABLE
// ============================================================
//
// This is useful because your existing PHP files probably use:
//
// $pdo->prepare(...)
//
// Therefore you do NOT need to rewrite all SQL code.
//

$pdo = getDB();


// ============================================================
// READ JSON BODY
// ============================================================

function getPostData(): array
{
    $rawData =
        file_get_contents(
            "php://input"
        );


    if (
        $rawData === false ||
        trim($rawData) === ""
    ) {

        return [];
    }


    $data =
        json_decode(
            $rawData,
            true
        );


    if (
        !is_array($data)
    ) {

        return [];
    }


    return $data;
}


// ============================================================
// STANDARD JSON RESPONSE
// ============================================================

function respond(
    bool $success,
    $data = null,
    string $message = "",
    int $statusCode = 200
): void
{
    http_response_code(
        $statusCode
    );


    $response = [
        "success" => $success,
        "message" => $message
    ];


    if (
        $data !== null
    ) {

        $response["data"] =
            $data;
    }


    echo json_encode(
        $response,
        JSON_UNESCAPED_UNICODE
    );


    exit;
}


// ============================================================
// GET USER ID FROM REQUEST DATA
// ============================================================
//
// Your current Android app sends user_id in JSON or GET query,
// so keep that architecture for now.
//

function getUserId(
    ?array $data = null
): int
{
    // JSON / POST
    if (
        $data !== null &&
        isset($data["user_id"])
    ) {

        return intval(
            $data["user_id"]
        );
    }


    // GET
    if (
        isset($_GET["user_id"])
    ) {

        return intval(
            $_GET["user_id"]
        );
    }


    return 0;
}


// ============================================================
// REQUIRE VALID USER ID
// ============================================================

function requireUserId(
    ?array $data = null
): int
{
    $userId =
        getUserId(
            $data
        );


    if (
        $userId <= 0
    ) {

        respond(
            false,
            null,
            "Invalid or missing user_id",
            400
        );
    }


    return $userId;
}

?>