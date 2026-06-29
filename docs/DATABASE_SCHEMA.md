# Database Schema

## users

| Column | Type | Notes |
| --- | --- | --- |
| `id` | BIGINT | Primary key |
| `name` | VARCHAR(120) | Required |
| `email` | VARCHAR(180) | Required, unique |
| `password` | VARCHAR(255) | BCrypt hash |
| `role` | VARCHAR(30) | `USER` or `ADMIN` |
| `created_at` | DATETIME | Creation timestamp |
| `updated_at` | DATETIME | Update timestamp |

## generated_images

| Column | Type | Notes |
| --- | --- | --- |
| `id` | BIGINT | Primary key |
| `positive_prompt` | TEXT | Required |
| `negative_prompt` | TEXT | Optional |
| `style` | VARCHAR(40) | Style enum |
| `size` | VARCHAR(20) | Requested image size |
| `quality` | VARCHAR(30) | Quality enum |
| `image_url` | VARCHAR(1000) | Public image URL |
| `provider` | VARCHAR(80) | Generation provider |
| `metadata_json` | TEXT | Provider metadata |
| `created_at` | DATETIME | Creation timestamp |
| `user_id` | BIGINT | FK to users |

Relationship: one user has many generated images.
