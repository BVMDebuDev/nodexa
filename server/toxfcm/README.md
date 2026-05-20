# Nodexa FCM Wake Gateway

This folder contains the small HTTPS endpoint expected by the Android app:

```text
https://nodexa.42web.io/toxfcm/fcm.php?id=<FCM_DEVICE_TOKEN>
```

It does not carry chat messages. It only receives a `POST` wake ping from another Nodexa client and forwards a data-only Firebase Cloud Messaging wake message to the target device.

## Files

- `fcm.php` - public endpoint.
- `config.php` - drop-in config using `service-account.json`.
- `config.php.example` - optional advanced config template.
- `.htaccess` - Apache protection for config/storage files.
- `storage/` - optional local rate-limit/cache storage.

## Server Requirements

- PHP 8.0 or newer.
- PHP `curl` extension.
- PHP `openssl` extension.
- HTTPS enabled. The Android app can fall back to HTTP for `nodexa.42web.io`.
- A Firebase service-account JSON file for the same Firebase project used by the Android app.

## InfinityFree / 42web Quick Upload

1. Upload this whole `toxfcm` folder into your hosting `htdocs` folder so this file exists:

```text
/htdocs/toxfcm/fcm.php
```

2. Download your Firebase service-account JSON from Firebase Console and rename it exactly:

```text
service-account.json
```

3. Upload it here:

```text
/htdocs/toxfcm/service-account.json
```

That is all the PHP needs. The project ID is read automatically from `service-account.json`.

The Android app should use:

```text
https://nodexa.42web.io/toxfcm/fcm.php?id=
```

with fallback:

```text
http://nodexa.42web.io/toxfcm/fcm.php?id=
```

## VPS / Advanced Install

For better security, put the Firebase service-account JSON outside the public web root, then edit `config.php`:

```php
'service_account_file' => '/var/www/nodexa-private/firebase-service-account.json',
```

Make storage writable by PHP if needed:

```bash
mkdir -p /var/www/html/toxfcm/storage/rate-limit
chown -R www-data:www-data /var/www/html/toxfcm/storage
chmod -R 750 /var/www/html/toxfcm/storage
```

## Test

Test with a real FCM device token:

```bash
curl -i -X POST "https://nodexa.42web.io/toxfcm/fcm.php?id=FCM_DEVICE_TOKEN" -d "ping=1"
```

Expected success response:

```json
{"ok":true}
```

## Security Notes

- Never put the Firebase service-account JSON in the Android app.
- Do not put secrets in `config.php`. The provided `config.php` contains no secret.
- Never commit or share `service-account.json`.
- Prefer HTTPS. HTTP fallback exists only because some free hosts have SSL trouble.
- `.htaccess` blocks direct browser access to `config.php`, `service-account.json`, and `storage/`.
- The endpoint intentionally sends only:
  - `type=nodexa_wake`
  - `ping=1`
  - `ts=<timestamp>`
- It does not send message text, filenames, call content, or friend IDs.
- The script rate-limits per caller/token pair and does not log FCM tokens.

## Nginx Note

If you use Nginx, block direct access to config/storage files:

```nginx
location ~ ^/toxfcm/(config\.php|storage/) {
    deny all;
}
```
