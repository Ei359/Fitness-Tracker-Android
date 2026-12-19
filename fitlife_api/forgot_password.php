<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";


if ($_SERVER["REQUEST_METHOD"] !== "POST") {

    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Only POST requests are allowed"
    ]);

    exit;
}


$data =
    json_decode(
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


$email =
    trim(
        $data["email"] ?? ""
    );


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


try {


    $statement =
        $pdo->prepare(
            "SELECT id, email
             FROM users
             WHERE email = ?
             LIMIT 1"
        );


    $statement->execute([
        $email
    ]);


    $user =
        $statement->fetch(
            PDO::FETCH_ASSOC
        );


    if (!$user) {

        http_response_code(404);

        echo json_encode([
            "success" => false,
            "message" =>
                "No account found with this email"
        ]);

        exit;
    }


    $userId =
        (int)$user["id"];


    // Remove previous reset requests.
    $delete =
        $pdo->prepare(
            "DELETE FROM password_reset_otps
             WHERE user_id = ?"
        );


    $delete->execute([
        $userId
    ]);


    // Six digit OTP.
    $otp =
        str_pad(
            (string)random_int(
                0,
                999999
            ),
            6,
            "0",
            STR_PAD_LEFT
        );


    // Never store the real OTP.
    $otpHash =
        password_hash(
            $otp,
            PASSWORD_DEFAULT
        );


    $expiresAt =
        date(
            "Y-m-d H:i:s",
            time() + 600
        );


    $insert =
        $pdo->prepare(
            "INSERT INTO password_reset_otps
             (
                user_id,
                otp_hash,
                otp_expires_at
             )
             VALUES (?, ?, ?)"
        );


    $insert->execute([

        $userId,

        $otpHash,

        $expiresAt
    ]);


    /*
     * ======================================================
     * DEVELOPMENT / ASSIGNMENT TEST MODE
     * ======================================================
     *
     * This lets you test the entire feature locally
     * without configuring SMTP/email yet.
     *
     * IMPORTANT:
     * Remove debug_otp when using a real email service.
     */


    echo json_encode([
        "success" => true,
        "message" =>
            "Verification code created successfully",
        "debug_otp" =>
            $otp
    ]);


} catch (PDOException $e) {


    http_response_code(500);


    echo json_encode([
        "success" => false,
        "message" =>
            "Unable to create reset request"
    ]);
}