# API Documentation

Base URL: `http://localhost:8080/api`

All protected endpoints require:

```http
Authorization: Bearer <jwt>
```

## Auth

### Register

`POST /auth/register`

```json
{
  "name": "Avi",
  "email": "avi@example.com",
  "password": "Password123!"
}
```

### Login

`POST /auth/login`

```json
{
  "email": "avi@example.com",
  "password": "Password123!"
}
```

Response:

```json
{
  "token": "jwt",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "name": "Avi",
    "email": "avi@example.com",
    "role": "USER"
  }
}
```

## Images

### Generate Image

`POST /images/generate`

```json
{
  "positivePrompt": "A futuristic city at sunset",
  "negativePrompt": "blurry, low quality",
  "style": "CINEMATIC",
  "size": "1024x1024",
  "quality": "HIGH"
}
```

### Regenerate Image

`POST /images/{id}/regenerate`

Creates a new image using the selected image metadata.

### History

`GET /images`

Returns the authenticated user's generated images.

### Delete Image

`DELETE /images/{id}`

Deletes one image owned by the authenticated user.

### Profile

`GET /users/me`

Returns current user profile and total generated image count.

## Admin

### Stats

`GET /admin/stats`

Requires `ROLE_ADMIN`. Returns total users and total generated images.

## Enums

Styles: `REALISTIC`, `CARTOON`, `ANIME`, `THREE_D`, `DIGITAL_ART`, `CINEMATIC`, `SKETCH`, `LANDSCAPE`, `PORTRAIT`, `FANTASY`, `CUSTOM`

Qualities: `STANDARD`, `HIGH`, `ULTRA`

Sizes: `512x512`, `768x768`, `1024x1024`, `1024x768`, `768x1024`
