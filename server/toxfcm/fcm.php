<?php
declare(strict_types=1);

/**
 * Nodexa FCM wake gateway.
 *
 * Expected Android-side URL:
 *   https://nodexa.42web.io/toxfcm/fcm.php?id=<FCM_DEVICE_TOKEN>
 *
 * Expected request:
 *   POST body: ping=1
 *
 * This endpoint sends a data-only FCM wake message. It must never receive
 * or forward chat content.
 */

const DEFAULT_RATE_LIMIT_WINDOW_SECONDS = 60;
const DEFAULT_RATE_LIMIT_MAX_REQUESTS = 8;
const DEFAULT_SERVICE_ACCOUNT_FILE = __DIR__ . '/service-account.json';
const DEFAULT_STORAGE_DIR = __DIR__ . '/storage';
const FCM_SCOPE = 'https://www.googleapis.com/auth/firebase.messaging';
const GOOGLE_OAUTH_TOKEN_URL = 'https://oauth2.googleapis.com/token';

main();

function main(): void
{
    send_security_headers();

    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        json_response(405, ['ok' => false, 'error' => 'method_not_allowed']);
    }

    $token = isset($_GET['id']) ? trim((string) $_GET['id']) : '';
    if (!is_valid_fcm_token($token)) {
        json_response(400, ['ok' => false, 'error' => 'invalid_token']);
    }

    $ping = isset($_POST['ping']) ? trim((string) $_POST['ping']) : '';
    if ($ping !== '1') {
        json_response(400, ['ok' => false, 'error' => 'invalid_ping']);
    }

    $config = load_config();
    $storageDir = ensure_storage_dir((string) ($config['storage_dir'] ?? (__DIR__ . '/storage')));

    enforce_rate_limit(
        $storageDir,
        $token,
        (int) ($config['rate_limit_window_seconds'] ?? DEFAULT_RATE_LIMIT_WINDOW_SECONDS),
        (int) ($config['rate_limit_max_requests'] ?? DEFAULT_RATE_LIMIT_MAX_REQUESTS)
    );

    $serviceAccount = load_service_account((string) ($config['service_account_file'] ?? ''));
    $projectId = trim((string) ($config['project_id'] ?? ''));
    if ($projectId === '') {
        $projectId = trim((string) ($serviceAccount['project_id'] ?? ''));
    }
    if ($projectId === '') {
        json_response(500, ['ok' => false, 'error' => 'missing_project_id']);
    }

    $accessToken = get_access_token($serviceAccount, $storageDir);
    $wakeType = trim((string) ($config['wake_type'] ?? 'nodexa_wake'));
    if ($wakeType === '') {
        $wakeType = 'nodexa_wake';
    }

    send_fcm_wake($projectId, $accessToken, $token, $wakeType);
    json_response(200, ['ok' => true]);
}

function send_security_headers(): void
{
    header('Content-Type: application/json; charset=utf-8');
    header('Cache-Control: no-store');
    header('X-Content-Type-Options: nosniff');
    header('Referrer-Policy: no-referrer');
}

function load_config(): array
{
    $defaultConfig = [
        'service_account_file' => DEFAULT_SERVICE_ACCOUNT_FILE,
        'project_id' => '',
        'storage_dir' => DEFAULT_STORAGE_DIR,
        'rate_limit_window_seconds' => DEFAULT_RATE_LIMIT_WINDOW_SECONDS,
        'rate_limit_max_requests' => DEFAULT_RATE_LIMIT_MAX_REQUESTS,
        'wake_type' => 'nodexa_wake',
    ];

    $configFile = __DIR__ . '/config.php';
    if (!is_file($configFile)) {
        return $defaultConfig;
    }

    $config = require $configFile;
    if (!is_array($config)) {
        json_response(500, ['ok' => false, 'error' => 'invalid_config']);
    }

    return array_merge($defaultConfig, $config);
}

function ensure_storage_dir(string $storageDir): string
{
    if ($storageDir === '') {
        $storageDir = __DIR__ . '/storage';
    }

    if (!is_dir($storageDir) && !mkdir($storageDir, 0750, true) && !is_dir($storageDir)) {
        $storageDir = rtrim(sys_get_temp_dir(), '/') . '/nodexa-toxfcm';
        if (!is_dir($storageDir) && !mkdir($storageDir, 0750, true) && !is_dir($storageDir)) {
            json_response(500, ['ok' => false, 'error' => 'storage_unavailable']);
        }
    }

    $rateDir = $storageDir . '/rate-limit';
    if (!is_dir($rateDir) && !mkdir($rateDir, 0750, true) && !is_dir($rateDir)) {
        json_response(500, ['ok' => false, 'error' => 'rate_storage_unavailable']);
    }

    return rtrim($storageDir, '/');
}

function is_valid_fcm_token(string $token): bool
{
    if (strlen($token) < 20 || strlen($token) > 4096) {
        return false;
    }

    return preg_match('/^[A-Za-z0-9_:\-.]+$/', $token) === 1;
}

function enforce_rate_limit(string $storageDir, string $token, int $windowSeconds, int $maxRequests): void
{
    $windowSeconds = max(10, $windowSeconds);
    $maxRequests = max(1, $maxRequests);

    $ip = (string) ($_SERVER['REMOTE_ADDR'] ?? 'unknown');
    $key = hash('sha256', $ip . '|' . hash('sha256', $token));
    $file = $storageDir . '/rate-limit/' . $key . '.json';
    $now = time();

    $state = ['window_start' => $now, 'count' => 0];
    if (is_file($file)) {
        $loaded = json_decode((string) file_get_contents($file), true);
        if (is_array($loaded)) {
            $state = $loaded;
        }
    }

    $windowStart = (int) ($state['window_start'] ?? $now);
    $count = (int) ($state['count'] ?? 0);

    if (($windowStart + $windowSeconds) <= $now) {
        $windowStart = $now;
        $count = 0;
    }

    $count++;
    file_put_contents($file, json_encode(['window_start' => $windowStart, 'count' => $count]), LOCK_EX);

    if ($count > $maxRequests) {
        json_response(429, ['ok' => false, 'error' => 'rate_limited']);
    }
}

function load_service_account(string $path): array
{
    if ($path === '' || !is_file($path)) {
        json_response(500, ['ok' => false, 'error' => 'missing_service_account']);
    }

    $json = json_decode((string) file_get_contents($path), true);
    if (!is_array($json)) {
        json_response(500, ['ok' => false, 'error' => 'invalid_service_account']);
    }

    foreach (['client_email', 'private_key'] as $field) {
        if (empty($json[$field]) || !is_string($json[$field])) {
            json_response(500, ['ok' => false, 'error' => 'invalid_service_account']);
        }
    }

    return $json;
}

function get_access_token(array $serviceAccount, string $storageDir): string
{
    $cacheFile = $storageDir . '/oauth-token-cache.json';
    if (is_file($cacheFile)) {
        $cache = json_decode((string) file_get_contents($cacheFile), true);
        if (is_array($cache) && !empty($cache['access_token']) && ((int) ($cache['expires_at'] ?? 0) > time() + 60)) {
            return (string) $cache['access_token'];
        }
    }

    $now = time();
    $jwtHeader = ['alg' => 'RS256', 'typ' => 'JWT'];
    $jwtClaims = [
        'iss' => $serviceAccount['client_email'],
        'scope' => FCM_SCOPE,
        'aud' => GOOGLE_OAUTH_TOKEN_URL,
        'iat' => $now,
        'exp' => $now + 3600,
    ];

    $signingInput = base64url(json_encode($jwtHeader)) . '.' . base64url(json_encode($jwtClaims));
    $signature = '';
    $ok = openssl_sign($signingInput, $signature, (string) $serviceAccount['private_key'], OPENSSL_ALGO_SHA256);
    if (!$ok) {
        json_response(500, ['ok' => false, 'error' => 'jwt_sign_failed']);
    }

    $assertion = $signingInput . '.' . base64url($signature);
    $response = http_post_form(GOOGLE_OAUTH_TOKEN_URL, [
        'grant_type' => 'urn:ietf:params:oauth:grant-type:jwt-bearer',
        'assertion' => $assertion,
    ]);

    if ($response['status'] < 200 || $response['status'] >= 300) {
        json_response(502, ['ok' => false, 'error' => 'oauth_failed']);
    }

    $body = json_decode($response['body'], true);
    if (!is_array($body) || empty($body['access_token'])) {
        json_response(502, ['ok' => false, 'error' => 'oauth_invalid_response']);
    }

    $expiresIn = (int) ($body['expires_in'] ?? 3600);
    file_put_contents($cacheFile, json_encode([
        'access_token' => $body['access_token'],
        'expires_at' => time() + max(60, $expiresIn),
    ]), LOCK_EX);

    return (string) $body['access_token'];
}

function send_fcm_wake(string $projectId, string $accessToken, string $targetToken, string $wakeType): void
{
    $url = 'https://fcm.googleapis.com/v1/projects/' . rawurlencode($projectId) . '/messages:send';
    $payload = [
        'message' => [
            'token' => $targetToken,
            'android' => [
                'priority' => 'HIGH',
            ],
            'data' => [
                'type' => $wakeType,
                'ping' => '1',
                'ts' => (string) time(),
            ],
        ],
    ];

    $response = http_post_json($url, $payload, [
        'Authorization: Bearer ' . $accessToken,
    ]);

    if ($response['status'] === 404 || $response['status'] === 400) {
        json_response(410, ['ok' => false, 'error' => 'fcm_token_rejected']);
    }

    if ($response['status'] < 200 || $response['status'] >= 300) {
        json_response(502, ['ok' => false, 'error' => 'fcm_send_failed']);
    }
}

function http_post_form(string $url, array $fields): array
{
    return curl_request($url, [
        CURLOPT_POST => true,
        CURLOPT_POSTFIELDS => http_build_query($fields),
        CURLOPT_HTTPHEADER => ['Content-Type: application/x-www-form-urlencoded'],
    ]);
}

function http_post_json(string $url, array $payload, array $extraHeaders = []): array
{
    $headers = array_merge(['Content-Type: application/json; charset=utf-8'], $extraHeaders);
    return curl_request($url, [
        CURLOPT_POST => true,
        CURLOPT_POSTFIELDS => json_encode($payload),
        CURLOPT_HTTPHEADER => $headers,
    ]);
}

function curl_request(string $url, array $options): array
{
    $curl = curl_init($url);
    if ($curl === false) {
        json_response(500, ['ok' => false, 'error' => 'curl_init_failed']);
    }

    $baseOptions = [
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HEADER => false,
        CURLOPT_CONNECTTIMEOUT => 8,
        CURLOPT_TIMEOUT => 12,
        CURLOPT_USERAGENT => 'Nodexa-FCM-Wake-Gateway/1.0',
    ];

    curl_setopt_array($curl, $baseOptions + $options);
    $body = curl_exec($curl);
    $status = (int) curl_getinfo($curl, CURLINFO_HTTP_CODE);

    if ($body === false) {
        curl_close($curl);
        json_response(502, ['ok' => false, 'error' => 'network_error']);
    }

    curl_close($curl);
    return ['status' => $status, 'body' => (string) $body];
}

function base64url(string|false $data): string
{
    if ($data === false) {
        $data = '';
    }

    return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
}

function json_response(int $status, array $body): never
{
    http_response_code($status);
    echo json_encode($body, JSON_UNESCAPED_SLASHES);
    exit;
}
