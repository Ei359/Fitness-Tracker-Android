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


$resetToken =
    $data["reset_token"] ?? "";


$newPassword =
    $data["new_password"] ?? "";


if (
    $email === "" ||
    $resetToken === ""
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" =>
            "Invalid password reset session"
    ]);

    exit;
}


if (
    strlen(
        $newPassword
    ) < 6
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" =>
            "Password must be at least 6 characters"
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
                "Invalid reset session"
        ]);

        exit;
    }


    $userId =
        (int)$user["id"];


    $resetStatement =
        $pdo->prepare(
            "SELECT id,
                    reset_token_hash,
                    reset_token_expires_at
             FROM password_reset_otps
             WHERE user_id = ?
               AND reset_token_hash IS NOT NULL
             ORDER BY id DESC
             LIMIT 1"
        );


    $resetStatement->execute([
        $userId
    ]);


    $reset =
        $resetStatement->fetch(
            PDO::FETCH_ASSOC
        );


    if (!$reset) {

        http_response_code(400);

        echo json_encode([
            "success" => false,
            "message" =>
                "Reset authorization not found"
        ]);

        exit;
    }


    if (
        empty(
            $reset["reset_token_expires_at"]
        ) ||
        strtotime(
            $reset["reset_token_expires_at"]
        ) < time()
    ) {

        http_response_code(400);

        echo json_encode([
            "success" => false,
            "message" =>
                "Password reset session has expired"
        ]);

        exit;
    }


    $incomingTokenHash =
        hash(
            "sha256",
            $resetToken
        );


    if (
        !hash_equals(
            $reset["reset_token_hash"],
            $incomingTokenHash
        )
    ) {

        http_response_code(401);

        echo json_encode([
            "success" => false,
            "message" =>
                "Invalid password reset token"
        ]);

        exit;
    }


    $newPasswordHash =
        password_hash(
            $newPassword,
            PASSWORD_DEFAULT
        );


    if (
        $newPasswordHash === false
    ) {

        throw new Exception(
            "Password hash failed"
        );
    }


    /*
     * Use a transaction so both operations happen together.
     */

    $pdo->beginTransaction();


    $updatePassword =
        $pdo->prepare(
            "UPDATE users
             SET password_hash = ?
             WHERE id = ?"
        );


    $updatePassword->execute([

        $newPasswordHash,

        $userId
    ]);


    /*
     * Delete reset tokens after successful use.
     */

    $deleteReset =
        $pdo->prepare(
            "DELETE FROM password_reset_otps
             WHERE user_id = ?"
        );


    $deleteReset->execute([
        $userId
    ]);


    $pdo->commit();


    echo json_encode([
        "success" => true,
        "message" =>
            "Password reset successfully. You can now log in."
    ]);


} catch (Throwable $e) {


    if (
        $pdo->inTransaction()
    ) {

        $pdo->rollBack();
    }


    http_response_code(500);


    echo json_encode([
        "success" => false,
        "message" =>
            "Unable to reset password"
    ]);
}