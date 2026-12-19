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


$otp =
    trim(
        $data["otp"] ?? ""
    );


if (
    $email === "" ||
    $otp === ""
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" =>
            "Email and verification code are required"
    ]);

    exit;
}


if (
    !preg_match(
        "/^[0-9]{6}$/",
        $otp
    )
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" =>
            "Verification code must contain 6 digits"
    ]);

    exit;
}


try {


    $userStatement =
        $pdo->prepare(
            "SELECT id
             FROM users
             WHERE email = ?
             LIMIT 1"
        );


    $userStatement->execute([
        $email
    ]);


    $user =
        $userStatement->fetch(
            PDO::FETCH_ASSOC
        );


    if (!$user) {

        http_response_code(400);

        echo json_encode([
            "success" => false,
            "message" =>
                "Invalid verification request"
        ]);

        exit;
    }


    $userId =
        (int)$user["id"];


    $otpStatement =
        $pdo->prepare(
            "SELECT id,
                    otp_hash,
                    otp_expires_at
             FROM password_reset_otps
             WHERE user_id = ?
             ORDER BY id DESC
             LIMIT 1"
        );


    $otpStatement->execute([
        $userId
    ]);


    $reset =
        $otpStatement->fetch(
            PDO::FETCH_ASSOC
        );


    if (!$reset) {

        http_response_code(400);

        echo json_encode([
            "success" => false,
            "message" =>
                "No password reset request found"
        ]);

        exit;
    }


    if (
        strtotime(
            $reset["otp_expires_at"]
        ) < time()
    ) {

        http_response_code(400);

        echo json_encode([
            "success" => false,
            "message" =>
                "Verification code has expired"
        ]);

        exit;
    }


    if (
        !password_verify(
            $otp,
            $reset["otp_hash"]
        )
    ) {

        http_response_code(400);

        echo json_encode([
            "success" => false,
            "message" =>
                "Verification code is incorrect"
        ]);

        exit;
    }


    /*
     * Create one-time reset token.
     */

    $resetToken =
        bin2hex(
            random_bytes(32)
        );


    /*
     * Only the hash goes into MySQL.
     */

    $resetTokenHash =
        hash(
            "sha256",
            $resetToken
        );


    $tokenExpiresAt =
        date(
            "Y-m-d H:i:s",
            time() + 600
        );


    $update =
        $pdo->prepare(
            "UPDATE password_reset_otps
             SET reset_token_hash = ?,
                 reset_token_expires_at = ?
             WHERE id = ?"
        );


    $update->execute([

        $resetTokenHash,

        $tokenExpiresAt,

        $reset["id"]
    ]);


    echo json_encode([
        "success" => true,
        "message" =>
            "Verification successful",
        "reset_token" =>
            $resetToken
    ]);


} catch (PDOException $e) {


    http_response_code(500);


    echo json_encode([
        "success" => false,
        "message" =>
            "Unable to verify code"
    ]);
}